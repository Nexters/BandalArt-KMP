"""Bounded, fresh-device iOS CI smoke. No signing or store operations."""

from __future__ import annotations

import argparse
import json
import os
import plistlib
import re
import subprocess
import time
import uuid
from pathlib import Path

BUNDLE_ID = "com.nexters.bandalart.iosApp"
SURVIVAL_SECONDS = 45


def command(stage: str, args: list[str], timeout: int) -> str:
    print(f"START {stage} timeout={timeout}s", flush=True)
    try:
        result = subprocess.run(args, capture_output=True, text=True, timeout=timeout, check=True)
    except subprocess.TimeoutExpired as exc:
        raise RuntimeError(f"{stage} timed out after {timeout}s") from exc
    except subprocess.CalledProcessError as exc:
        raise RuntimeError(f"{stage} exited {exc.returncode}: {exc.stderr.strip()}") from exc
    print(f"PASS {stage}", flush=True)
    return result.stdout.strip()


def simulator_type(devices: dict) -> tuple[str, str]:
    for runtime, entries in devices.get("devices", {}).items():
        for device in entries:
            if (device.get("isAvailable") and device.get("name", "").startswith("iPhone")
                    and device.get("deviceTypeIdentifier") and runtime.startswith("com.apple.CoreSimulator.SimRuntime.iOS-")):
                return device["deviceTypeIdentifier"], runtime
    raise RuntimeError("No available iPhone device type and iOS runtime")


def validated_uuid(value: str) -> str:
    return str(uuid.UUID(value)).upper()


def launch_pid(output: str) -> int:
    match = re.fullmatch(rf"{re.escape(BUNDLE_ID)}:\s+([1-9]\d*)", output)
    if not match or int(match.group(1)) <= 1:
        raise RuntimeError(f"Unexpected simulator launch output: {output!r}")
    return int(match.group(1))


def boot(github_env: Path) -> None:
    devices = json.loads(command("list devices", ["xcrun", "simctl", "list", "devices", "available", "-j"], 30))
    device_type, runtime = simulator_type(devices)
    udid = validated_uuid(command(
        "create fresh simulator", ["xcrun", "simctl", "create", f"BandalArt CI {uuid.uuid4()}", device_type, runtime], 60,
    ))
    # Record ownership before boot so the always() cleanup can target only this device.
    with github_env.open("a", encoding="utf-8") as env:
        env.write(f"SIMULATOR_UDID={udid}\n")
    command("boot simulator", ["xcrun", "simctl", "boot", udid], 60)
    command("wait for boot", ["xcrun", "simctl", "bootstatus", udid, "-b"], 180)


def smoke(udid: str, app: Path) -> None:
    udid = validated_uuid(udid)
    with (app / "Info.plist").open("rb") as info:
        plist = plistlib.load(info)
    if plist.get("CFBundleIdentifier") != BUNDLE_ID:
        raise RuntimeError("Unexpected host app bundle identifier")
    print(f"Host bundle version={plist.get('CFBundleShortVersionString')} build={plist.get('CFBundleVersion')}", flush=True)
    command("install host app", ["xcrun", "simctl", "install", udid, str(app)], 240)
    pid = launch_pid(command("launch host app", ["xcrun", "simctl", "launch", "--terminate-running-process", udid, BUNDLE_ID], 90))
    print(f"START host survival pid={pid} seconds={SURVIVAL_SECONDS}", flush=True)
    for _ in range(SURVIVAL_SECONDS):
        os.kill(pid, 0)
        time.sleep(1)
    os.kill(pid, 0)
    print(f"PASS host survival {SURVIVAL_SECONDS}s", flush=True)
    command("terminate host app", ["xcrun", "simctl", "terminate", udid, BUNDLE_ID], 30)


def cleanup(udid: str) -> None:
    udid = validated_uuid(udid)
    errors: list[str] = []
    for stage, action in (("shutdown fresh simulator", "shutdown"), ("delete fresh simulator", "delete")):
        try:
            command(stage, ["xcrun", "simctl", action, udid], 90)
        except RuntimeError as exc:
            errors.append(str(exc))
            print(f"WARNING {exc}", flush=True)
    devices = json.loads(command(
        "verify simulator deletion", ["xcrun", "simctl", "list", "devices", "-j"], 60,
    ))
    inventory = devices.get("devices")
    if not isinstance(inventory, dict) or any(not isinstance(entries, list) for entries in inventory.values()):
        raise RuntimeError("Unexpected simulator inventory while verifying deletion")
    if any(device.get("udid", "").upper() == udid
           for entries in inventory.values() for device in entries):
        raise RuntimeError(f"Fresh simulator still present after teardown: {udid}; {errors}")
    print("PASS fresh simulator absent", flush=True)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest="stage", required=True)
    boot_parser = sub.add_parser("boot")
    boot_parser.add_argument("--github-env", type=Path, required=True)
    smoke_parser = sub.add_parser("smoke")
    smoke_parser.add_argument("--udid", required=True)
    smoke_parser.add_argument("--app", type=Path, required=True)
    cleanup_parser = sub.add_parser("cleanup")
    cleanup_parser.add_argument("--udid", required=True)
    arguments = parser.parse_args()
    if arguments.stage == "boot":
        boot(arguments.github_env)
    elif arguments.stage == "smoke":
        smoke(arguments.udid, arguments.app)
    else:
        cleanup(arguments.udid)


if __name__ == "__main__":
    main()
