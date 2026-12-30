# /// script
# requires-python = ">=3.10"
# dependencies = [
#   "google-api-python-client==2.198.0",
#   "google-auth==2.56.3",
# ]
# ///
"""Validate reviewed store listing deltas, publish approved text on Play, or stage it on App Store Connect."""
import argparse
import json
import os
import re
import subprocess
from pathlib import Path

from upload_play_screenshots import PACKAGE_NAME, build_service

APP_ID = "6743101965"
BUNDLE_ID = "com.nexters.bandalart.iosApp"
METADATA = Path(__file__).resolve().parents[1] / "fastlane/metadata/listing"
LIMITS = {
    "android": {"title": 30, "shortDescription": 80, "fullDescription": 4000},
    "ios": {"name": 30, "subtitle": 30, "description": 4000, "keywords": 100},
}


def read_json(path):
    return json.loads(path.read_text(encoding="utf-8"))


def plan(platform, baseline, variant):
    changes = {}
    if not isinstance(variant, dict):
        raise ValueError("Variant must contain locale objects")
    for locale, fields in variant.items():
        if locale not in baseline or not fields:
            raise ValueError("Variant must target a known existing locale")
        for key, value in fields.items():
            if key not in LIMITS[platform] or key not in baseline[locale]:
                raise ValueError("Unsupported listing field")
            if not isinstance(value, str) or not value.strip() or value != value.strip():
                raise ValueError("Listing field must be nonempty and trimmed")
            count = len(value.encode()) if key == "keywords" else len(value)
            if count > LIMITS[platform][key]:
                raise ValueError("Listing field exceeds its allowed length")
            if value != baseline[locale][key]:
                changes.setdefault(locale, {})[key] = value
    return changes


def verify_baseline(remote, baseline, changes):
    for locale, fields in changes.items():
        if not all(remote.get(locale, {}).get(key) == baseline[locale][key] for key in fields):
            raise ValueError("Store baseline changed or locale is missing; recheck before editing")


# 이 앱은 Play가 변경을 자동으로 심사에 보내므로 changesNotSentForReview를 붙이면 400으로 거절된다.
def stage_play(version, baseline, changes):
    service, _ = build_service(Path(os.environ["PLAY_SERVICE_ACCOUNT_PATH"]))
    edits = service.edits()
    edit = edits.insert(packageName=PACKAGE_NAME, body={}).execute()["id"]
    target = {"packageName": PACKAGE_NAME, "editId": edit}
    committed = False
    try:
        track = edits.tracks().get(**target, track="production").execute()
        if not any(r["status"] == "completed" and r.get("name") == version for r in track["releases"]):
            raise ValueError("Expected Play production release name not found")
        listing = edits.listings()
        remote = {row["language"]: row for row in listing.list(**target).execute()["listings"]}
        verify_baseline(remote, baseline, changes)
        for locale, fields in changes.items():
            listing.patch(**target, language=locale, body=fields).execute()
        edits.validate(**target).execute()
        edits.commit(**target, changesInReviewBehavior="ERROR_IF_IN_REVIEW").execute()
        committed = True
    finally:
        if not committed:
            try:
                edits.delete(**target).execute()
            except Exception:
                pass  # Keep the original error; the uncommitted edit will expire.


def asc(*args, read=True):
    output = subprocess.run(["asc", *args], capture_output=True, check=True, timeout=45)
    return json.loads(output.stdout)["data"] if read else None


def unique(items):
    if len(items) != 1:
        raise ValueError("Exactly one editable App Store target is required")
    return items[0]["id"]


def stage_ios(version, baseline, changes):
    listing = ("localizations", "list")
    editable = "PREPARE_FOR_SUBMISSION"
    app = asc("apps", "view", "--id", APP_ID)
    if app.get("attributes", {}).get("bundleId") != BUNDLE_ID:
        raise ValueError("Unexpected App Store bundle")
    version_id = unique([r for r in asc("versions", "list", "--app", APP_ID, "--platform", "IOS", "--version", version, "--state", editable)
                         if r["attributes"].get("versionString") == version and r["attributes"].get("appStoreState") == editable])
    app_info_fields = {"name", "subtitle"}
    info_changes = {loc: {k: v for k, v in fields.items() if k in app_info_fields} for loc, fields in changes.items()}
    version_changes = {loc: {k: v for k, v in fields.items() if k not in app_info_fields} for loc, fields in changes.items()}
    scopes = [(("--version", version_id), {loc: x for loc, x in version_changes.items() if x})]
    if any(info_changes.values()):
        info_id = unique([r for r in asc("apps", "info", "list", "--app", APP_ID)
                          if r["attributes"].get("appStoreState") == editable])
        scopes.append((("--type", "app-info", "--app", APP_ID, "--app-info", info_id),
                       {loc: x for loc, x in info_changes.items() if x}))
    for target, fields in scopes:
        if fields:
            remote = {r["attributes"]["locale"]: r["attributes"] for r in asc(*listing, *target, "--paginate")}
            verify_baseline(remote, baseline, fields)
    for target, fields in scopes:
        for locale, delta in fields.items():
            args = [part for key, value in delta.items() for part in ("--" + key, value)]
            asc("localizations", "update", *target, "--locale", locale, *args, read=False)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("platform", choices=LIMITS)
    parser.add_argument("--variant", default="aso-ko-proposal", choices=["aso-ko-proposal"])
    parser.add_argument("--apply", action="store_true")
    parser.add_argument("--app")
    parser.add_argument("--version")
    args = parser.parse_args()
    baseline = read_json(METADATA / f"{args.platform}.json")
    changes = plan(args.platform, baseline, read_json(METADATA / f"{args.variant}.json")[args.platform])
    for locale, fields in changes.items():
        print(f"{locale}: {', '.join(sorted(fields))}")
    if not args.apply:
        print("Local validation only; no store requests.")
        return
    expected_app = PACKAGE_NAME if args.platform == "android" else APP_ID
    if args.app != expected_app or not re.fullmatch(r"\d+\.\d+\.\d+", args.version or ""):
        parser.error("Explicit Bandalart app and exact version are required")
    if not changes:
        return
    (stage_play if args.platform == "android" else stage_ios)(args.version, baseline, changes)
    if args.platform == "android":
        print("Listing text committed. Google Play sends it for review automatically.")
    else:
        print("Listing text staged. Review in the store console; nothing was submitted by this command.")


if __name__ == "__main__":
    try:
        main()
    except (KeyError, ValueError, OSError, subprocess.SubprocessError) as error:
        # Subprocess/Google exceptions may carry arguments or credentials; never print detail.
        raise SystemExit(f"Listing operation stopped ({type(error).__name__}).")
    except Exception as error:
        raise SystemExit(f"Store request stopped ({type(error).__name__}); inspect the console before retrying.")
