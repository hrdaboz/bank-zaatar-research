#!/usr/bin/env python3
"""Manual GitHub-only smoke test: render, sign in, capture, and prove run-as leakage."""
from __future__ import annotations

import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

SHOTS = Path("shots")
SHOTS.mkdir(exist_ok=True)
VULNERABLE = "com.zaatar.researchbank.vulnerable"
SECURE = "com.zaatar.researchbank.secure"


def adb(*args: str, check: bool = True) -> subprocess.CompletedProcess:
    print("+ adb", " ".join(args), flush=True)
    result = subprocess.run(["adb", *args], stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    if result.stdout:
        sys.stdout.buffer.write(result.stdout)
        sys.stdout.flush()
    if check and result.returncode != 0:
        raise RuntimeError(f"adb failed ({result.returncode})")
    return result


def screenshot(name: str) -> None:
    result = subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=subprocess.PIPE, check=True)
    (SHOTS / name).write_bytes(result.stdout)
    print(f"captured {name}: {len(result.stdout)} bytes", flush=True)


def dump_nodes() -> list[ET.Element]:
    adb("shell", "uiautomator", "dump", "/sdcard/window.xml", check=False)
    raw = adb("exec-out", "cat", "/sdcard/window.xml", check=False).stdout
    (SHOTS / "last-window.xml").write_bytes(raw)
    try:
        root = ET.fromstring(raw.decode("utf-8", errors="replace"))
        return list(root.iter("node"))
    except ET.ParseError as error:
        print("XML parse failed:", error, flush=True)
        return []


def bounds(node: ET.Element) -> tuple[int, int, int, int] | None:
    match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.get("bounds", ""))
    return tuple(map(int, match.groups())) if match else None


def center(node: ET.Element) -> tuple[int, int] | None:
    box = bounds(node)
    if not box:
        return None
    return ((box[0] + box[2]) // 2, (box[1] + box[3]) // 2)


def wait_for(predicate, timeout: float = 30.0):
    deadline = time.time() + timeout
    while time.time() < deadline:
        nodes = dump_nodes()
        found = predicate(nodes)
        if found:
            return nodes, found
        time.sleep(1.2)
    return dump_nodes(), None


def main() -> int:
    print("device:", adb("shell", "getprop", "ro.build.version.release").stdout, flush=True)
    print("API:", adb("shell", "getprop", "ro.build.version.sdk").stdout, flush=True)
    print("display:", adb("shell", "wm", "size").stdout, flush=True)

    adb("install", "-r", "BankZaatar-Vulnerable.apk")
    adb("shell", "am", "start", "-W", "-n", f"{VULNERABLE}/com.zaatar.researchbank.MainActivity")
    time.sleep(4)
    screenshot("01-login.png")

    nodes = dump_nodes()
    edits = [n for n in nodes if n.get("class", "").endswith("EditText")]
    print("editable fields found:", len(edits), flush=True)
    if len(edits) < 2:
        # Compose merges semantics; fall back to tapping the two field centres from the layout.
        size_out = adb("shell", "wm", "size").stdout.decode("utf-8", errors="replace")
        m = re.search(r"(\d+)x(\d+)", size_out)
        w, h = (int(m.group(1)), int(m.group(2))) if m else (1080, 2400)
        points = [(w // 2, int(h * 0.53)), (w // 2, int(h * 0.68))]
    else:
        points = [center(n) for n in edits[:2]]

    for point, value in zip(points, ["lab.user", "ResearchOnly42"]):
        if point is None:
            raise RuntimeError("Could not locate a login field")
        adb("shell", "input", "tap", str(point[0]), str(point[1]))
        time.sleep(0.7)
        adb("shell", "input", "text", value)
        time.sleep(0.7)
    time.sleep(0.8)
    screenshot("02-login-filled.png")
    # IME action Done is wired to the same submit function as the primary button.
    adb("shell", "input", "keyevent", "66")
    time.sleep(4)
    screenshot("03-home.png")
    nodes = dump_nodes()
    home_text = " ".join((n.get("text") or n.get("content-desc") or "") for n in nodes)
    if "بعودتك" not in home_text:
        # Some IME builds do not translate keyevent 66 to EditorAction.Done. Tap the button.
        adb("shell", "input", "keyevent", "4")
        time.sleep(0.8)
        nodes = dump_nodes()
        login_button = next(
            (n for n in nodes if n.get("clickable") == "true" and "تسجيل الدخول" in (n.get("text", "") + n.get("content-desc", ""))),
            None,
        )
        if login_button and center(login_button):
            x, y = center(login_button)
            adb("shell", "input", "tap", str(x), str(y))
            time.sleep(3.5)
            screenshot("03-home.png")
            nodes = dump_nodes()
            home_text = " ".join((n.get("text") or n.get("content-desc") or "") for n in nodes)
    print("HOME_HAS_WELCOME:", "بعودتك" in home_text, flush=True)
    print("HOME_HAS_BANK:", "بنك زعتر" in home_text, flush=True)
    (SHOTS / "home-visible-text.txt").write_text(home_text, encoding="utf-8")

    # Prove the deliberately vulnerable storage is readable with run-as without root.
    adb("shell", "run-as", VULNERABLE, "id")
    listing = adb("shell", "run-as", VULNERABLE, "ls", "-lR", ".")
    (SHOTS / "vulnerable-run-as-files.txt").write_bytes(listing.stdout)
    auth_xml = adb("exec-out", "run-as", VULNERABLE, "cat", "shared_prefs/zaatar_auth.xml")
    (SHOTS / "vulnerable-zaatar_auth.xml").write_bytes(auth_xml.stdout)
    session_json = adb("exec-out", "run-as", VULNERABLE, "cat", "files/session.json")
    (SHOTS / "vulnerable-session.json").write_bytes(session_json.stdout)

    # The hardened sibling must refuse the same access path.
    adb("install", "-r", "BankZaatar-Secure.apk")
    adb("shell", "am", "start", "-W", "-n", f"{SECURE}/com.zaatar.researchbank.MainActivity")
    time.sleep(4)
    screenshot("04-secure-login.png")
    refused = adb("shell", "run-as", SECURE, "id", check=False)
    (SHOTS / "secure-run-as-refusal.txt").write_bytes(refused.stdout)
    print("SECURE_RUN_AS_EXIT:", refused.returncode, flush=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
