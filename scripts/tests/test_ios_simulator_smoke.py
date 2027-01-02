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
        with patch.object(smoke.subprocess, "run", side_effect=subprocess.TimeoutExpired(["simctl"], 180)):
            with self.assertRaisesRegex(RuntimeError, "install host app timed out after 180s"):
                smoke.command("install host app", ["simctl"], 180)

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
        with patch.object(smoke, "command", side_effect=[RuntimeError("shutdown timeout"), ""]) as cmd:
            with self.assertRaisesRegex(RuntimeError, "shutdown timeout"):
                smoke.cleanup(UDID)
            self.assertEqual(cmd.call_args_list[-1].args[1], ["xcrun", "simctl", "delete", UDID])


if __name__ == "__main__":
    unittest.main()
