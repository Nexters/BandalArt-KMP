from __future__ import annotations

import plistlib
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

from scripts import ios_simulator_smoke as smoke

UDID = "1D73F32F-DC26-4F51-9DA6-C543B844F1F5"


class IosSimulatorSmokeTest(unittest.TestCase):
    def test_selects_available_iphone_runtime_not_an_existing_device(self):
        data = {"devices": {"com.apple.CoreSimulator.SimRuntime.iOS-27-2": [
            {"name": "iPad", "isAvailable": True, "deviceTypeIdentifier": "ipad"},
            {"name": "iPhone 18 Pro", "isAvailable": True, "deviceTypeIdentifier": "iphone", "udid": UDID},
        ]}}
        self.assertEqual(smoke.simulator_type(data), ("iphone", "com.apple.CoreSimulator.SimRuntime.iOS-27-2"))
        with self.assertRaises(RuntimeError):
            smoke.simulator_type({"devices": {}})

    def test_command_timeout_is_not_success(self):
        with patch.object(smoke.subprocess, "run", side_effect=subprocess.TimeoutExpired(["simctl"], 240)):
            with self.assertRaisesRegex(RuntimeError, "install host app timed out after 240s"):
                smoke.command("install host app", ["simctl"], 240)

    def test_launch_pid_must_match_app_and_real_pid(self):
        self.assertEqual(smoke.launch_pid(f"{smoke.BUNDLE_ID}: 12345"), 12345)
        for invalid in ("", "wrong.bundle: 12345", f"{smoke.BUNDLE_ID}: 0", f"{smoke.BUNDLE_ID}: 1"):
            with self.assertRaises(RuntimeError):
                smoke.launch_pid(invalid)

    def test_fresh_owned_udid_written_before_boot(self):
        with tempfile.TemporaryDirectory() as temp:
            github_env = Path(temp) / "env"
            data = '{"devices":{"com.apple.CoreSimulator.SimRuntime.iOS-27-2":[{"name":"iPhone","isAvailable":true,"deviceTypeIdentifier":"iphone"}]}}'
            def response(stage, args, timeout):
                if stage == "list devices":
                    return data
                if stage == "create fresh simulator":
                    self.assertEqual(args[-2:], ["iphone", "com.apple.CoreSimulator.SimRuntime.iOS-27-2"])
                    return UDID
                self.assertIn(f"SIMULATOR_UDID={UDID}", github_env.read_text())
                return ""
            with patch.object(smoke, "command", side_effect=response) as mock:
                smoke.boot(github_env)
                self.assertEqual([call.args[0] for call in mock.call_args_list], ["list devices", "create fresh simulator", "boot simulator", "wait for boot"])

    def test_smoke_requires_all_45_seconds_and_termination(self):
        with tempfile.TemporaryDirectory() as temp:
            app = Path(temp)
            with (app / "Info.plist").open("wb") as plist:
                plistlib.dump({"CFBundleIdentifier": smoke.BUNDLE_ID, "CFBundleShortVersionString": "1.12.1"}, plist)
            with patch.object(smoke, "command", side_effect=["", f"{smoke.BUNDLE_ID}: 12345", ""]) as cmd, \
                 patch.object(smoke.os, "kill") as alive, patch.object(smoke.time, "sleep") as sleep:
                smoke.smoke(UDID, app)
                self.assertEqual(alive.call_count, 46)
                self.assertEqual(sleep.call_count, 45)
                self.assertEqual([call.args[0] for call in cmd.call_args_list], ["install host app", "launch host app", "terminate host app"])
            with patch.object(smoke, "command", side_effect=["", f"{smoke.BUNDLE_ID}: 12345"]), \
                 patch.object(smoke.os, "kill", side_effect=ProcessLookupError), patch.object(smoke.time, "sleep"):
                with self.assertRaises(ProcessLookupError):
                    smoke.smoke(UDID, app)

    def test_cleanup_attempts_deletion_after_shutdown_timeout(self):
        with patch.object(smoke, "command", side_effect=[RuntimeError("shutdown timeout"), "", '{"devices":{}}']) as cmd:
            smoke.cleanup(UDID)
            self.assertEqual(cmd.call_args_list[1].args[1], ["xcrun", "simctl", "delete", UDID])
            self.assertEqual(cmd.call_args_list[-1].args[0], "verify simulator deletion")

    def test_cleanup_is_idempotent_only_when_absence_verified(self):
        with patch.object(smoke, "command", side_effect=[
            RuntimeError("already shutdown"), RuntimeError("already deleted"), '{"devices":{}}'
        ]):
            smoke.cleanup(UDID)
        inventory = '{"devices":{"runtime":[{"udid":"' + UDID + '"}]}}'
        with patch.object(smoke, "command", side_effect=["", RuntimeError("delete timeout"), inventory]):
            with self.assertRaisesRegex(RuntimeError, "Fresh simulator still present"):
                smoke.cleanup(UDID)
        with patch.object(smoke, "command", side_effect=["", "", RuntimeError("list timeout")]):
            with self.assertRaisesRegex(RuntimeError, "list timeout"):
                smoke.cleanup(UDID)
        with patch.object(smoke, "command", side_effect=["", "", "{}"]):
            with self.assertRaisesRegex(RuntimeError, "Unexpected simulator inventory"):
                smoke.cleanup(UDID)

    def test_workflow_cleanup_warning_does_not_mask_app_smoke_or_save_caches(self):
        workflow = (Path(__file__).parents[2] / ".github/workflows/android-ci.yml").read_text()
        self.assertIn("continue-on-error: ${{ runner.environment == 'github-hosted' }}", workflow)
        self.assertIn("::warning::Simulator teardown did not verify deletion", workflow)
        self.assertEqual(workflow.count("steps.ios-simulator-cleanup.outcome == 'success'"), 3)
        launch = workflow.split("-   name: Launch iOS app", 1)[1].split("-   name: Shutdown iOS simulator", 1)[0]
        self.assertNotIn("continue-on-error", launch)


if __name__ == "__main__":
    unittest.main()
