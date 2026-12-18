import unittest
from unittest.mock import MagicMock, patch

import store_listing as listing


class StoreListingTest(unittest.TestCase):
    def test_proposal_validation_and_no_silent_fields(self):
        baseline = {"ko": {"subtitle": "원문"}}
        self.assertEqual(listing.plan("ios", baseline, {"ko": {"subtitle": "제안"}}), {"ko": {"subtitle": "제안"}})
        for invalid in ({"ja": {"subtitle": "모름"}}, {"ko": {"supportUrl": "https://example.invalid"}}, {"ko": {"subtitle": " "}}):
            with self.assertRaises(ValueError):
                listing.plan("ios", baseline, invalid)
        with self.assertRaises(ValueError):
            listing.plan("ios", {"ko": {"keywords": "원문"}}, {"ko": {"keywords": "가" * 34}})

    def test_remote_drift_blocks_apply(self):
        with self.assertRaises(ValueError):
            listing.verify_baseline({"ko": {"subtitle": "수정됨"}}, {"ko": {"subtitle": "원문"}}, {"ko": {"subtitle": "제안"}})

    @patch.dict("os.environ", {"PLAY_SERVICE_ACCOUNT_PATH": "/fixture/unused"})
    @patch("store_listing.build_service")
    def test_play_stages_only_listing_without_sending_for_review(self, builder):
        service = MagicMock()
        builder.return_value = (service, None)
        edits = service.edits.return_value
        edits.insert.return_value.execute.return_value = {"id": "edit"}
        edits.tracks.return_value.get.return_value.execute.return_value = {"releases": [{"status": "completed", "name": "2.9.0"}]}
        edits.listings.return_value.list.return_value.execute.return_value = {"listings": [
            {"language": "ko-KR", "shortDescription": "원문", "fullDescription": "그대로"}
        ]}
        listing.stage_play("2.9.0", {"ko-KR": {"shortDescription": "원문"}}, {"ko-KR": {"shortDescription": "제안"}})
        edits.listings.return_value.patch.assert_called_once_with(
            packageName=listing.PACKAGE_NAME, editId="edit", language="ko-KR", body={"shortDescription": "제안"},
        )
        edits.commit.assert_called_once_with(packageName=listing.PACKAGE_NAME, editId="edit",
                                             changesNotSentForReview=True, changesInReviewBehavior="ERROR_IF_IN_REVIEW")
        edits.delete.assert_not_called()

    @patch("store_listing.asc")
    def test_ios_rejects_live_version(self, asc):
        asc.side_effect = [{"attributes": {"bundleId": listing.BUNDLE_ID}},
                           [{"id": "not-editable", "attributes": {"versionString": "1.10.0", "appStoreState": "READY_FOR_SALE"}}]]
        with self.assertRaises(ValueError):
            listing.stage_ios("1.10.0", {}, {"ko": {"keywords": "일기"}})
        self.assertEqual(asc.call_count, 2)

    @patch("store_listing.asc")
    def test_ios_updates_exact_existing_targets(self, asc):
        asc.side_effect = [{"attributes": {"bundleId": listing.BUNDLE_ID}},
                           [{"id": "v1", "attributes": {"versionString": "1.11.0", "appStoreState": "PREPARE_FOR_SUBMISSION"}}],
                           [{"id": "info1", "attributes": {"appStoreState": "PREPARE_FOR_SUBMISSION"}}],
                           [{"attributes": {"locale": "ko", "keywords": "기존"}}],
                           [{"attributes": {"locale": "ko", "subtitle": "기존"}}], None, None]
        listing.stage_ios("1.11.0", {"ko": {"keywords": "기존", "subtitle": "기존"}},
                          {"ko": {"keywords": "제안", "subtitle": "제안"}})
        asc.assert_any_call("localizations", "update", "--version", "v1", "--locale", "ko", "--keywords", "제안", read=False)
        asc.assert_any_call("localizations", "update", "--type", "app-info", "--app", listing.APP_ID,
                            "--app-info", "info1", "--locale", "ko", "--subtitle", "제안", read=False)


if __name__ == "__main__":
    unittest.main()
