#!/usr/bin/env python3
"""App Store Connect publishing helper for Minkonome (zero third-party dependencies)."""

from __future__ import annotations

import argparse
import base64
import hashlib
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

API_BASE = "https://api.appstoreconnect.apple.com"
BUNDLE_ID = "com.mgechev.minkonome"
PRIMARY_LOCALE = "en-US"

SUBTITLE = "Free Metronome, Beats & Tempo"
PROMOTIONAL_TEXT = (
    "A crisp, sample-accurate metronome with custom accents, subdivisions, focus mode, "
    "presets, and widgets. Absolutely free - no subscriptions, no paywalls, no ads."
)
KEYWORDS = (
    "free metronome,bpm,tempo,rhythm,beat,guitar,practice,subdivision,"
    "time signature,tap tempo,drummer"
)
SUPPORT_URL = "https://github.com/Guitarist-Tools/minkonome"
PRIVACY_URL = "https://github.com/Guitarist-Tools/minkonome/blob/main/PRIVACY.md"
COPYRIGHT = "2026 Minko Gechev"
REVIEW_NOTES = (
    "Background audio (audio mode) is used so the metronome continues ticking reliably "
    "when the device screen locks or while practicing alongside backing tracks. "
    "No account or sign-in is required."
)

DESCRIPTION = """Minkonome is a minimalist, sample-accurate digital metronome built for musicians who want one steady pulse without clutter.

Designed in the Guitarist Tools family, Minkonome is 100% free - every single feature is unlocked from day one with no subscriptions, no paywalls, no in-app purchases, and no ads.

CORE FEATURES

- Precision Tempo (20-300 BPM)
Dial in your exact BPM with the horizontal swipe wheel, fine-tune with repeatable - / + controls, or tap along with Tap Tempo.

- Time Signatures & Subdivisions
Practice in any meter from 1/2 to 16/16 with quick presets (2/4, 3/4, 4/4, 5/4, 6/8, 7/8, 12/8) and 8 subdivisions including eighths, triplets, sixteenths, off-beat eighths, and swing triplets.

- Custom Accents & 16 Synthesized Click Voices
Tap any beat capsule to cycle between strong, regular, soft, and muted beats. Customize colors, per-tier volumes, and click sounds across Classic, Digital, Drum, and Wood families.

- Immersive Focus Mode
Clear the screen down to a hypnotic beat-synced luminous pendulum, slim beat indicators, and your session clock so it is just you, your instrument, and the pulse.

- Practice Timer & Weekly Streaks
Set session limits by time or by bars, choose whether to stop automatically with a gentle chime, and track your daily and weekly practice streak automatically.

- Quick-Start Presets
Save your favorite tempos, meters, subdivisions, and accent patterns in a slide-up Presets drawer for instant recall.

- Home Screen Widgets, Lock Screen Widgets & Live Activities
Launch your current BPM, trigger saved presets, check your weekly streak, and follow your active session on the Dynamic Island and Lock Screen.

- Background Audio & Light/Dark Themes
Keeps ticking cleanly when your screen locks or while playing alongside backing tracks, with adaptive Dark, Light, and System themes.

FREE & PRIVATE FOREVER
Minkonome is completely free with no subscriptions, no ads, no account required, and zero data collection. Everything stays locally on your device."""


def b64url(data: bytes) -> str:
    return base64.urlsafe_b64encode(data).rstrip(b"=").decode("ascii")


class AscClient:
    def __init__(self, key_id: str, issuer_id: str, key_path: str) -> None:
        self.key_id = key_id
        self.issuer_id = issuer_id
        self.key_path = key_path
        self._token = ""
        self._token_exp = 0

    def _get_token(self) -> str:
        now = int(time.time())
        if self._token and now < self._token_exp - 60:
            return self._token
        header = b64url(json.dumps({"alg": "ES256", "kid": self.key_id, "typ": "JWT"}, separators=(",", ":")).encode())
        exp = now + 900
        payload = b64url(
            json.dumps({"iss": self.issuer_id, "iat": now, "exp": exp, "aud": "appstoreconnect-v1"}, separators=(",", ":")).encode()
        )
        signing_input = f"{header}.{payload}".encode("ascii")
        der = subprocess.check_output(["openssl", "dgst", "-sha256", "-sign", self.key_path], input=signing_input)
        r, s = _der_ecdsa_to_rs(der)
        self._token = f"{header}.{payload}.{b64url(r + s)}"
        self._token_exp = exp
        return self._token

    def request(self, method: str, path: str, body: dict | None = None) -> dict:
        url = path if path.startswith("http") else f"{API_BASE}{path}"
        data = json.dumps(body).encode("utf-8") if body is not None else None
        headers = {"Authorization": f"Bearer {self._get_token()}"}
        if data is not None:
            headers["Content-Type"] = "application/json"
        req = urllib.request.Request(url, data=data, headers=headers, method=method)
        try:
            with urllib.request.urlopen(req) as resp:
                raw = resp.read().decode("utf-8")
                return json.loads(raw) if raw else {}
        except urllib.error.HTTPError as err:
            detail = err.read().decode("utf-8", errors="replace")
            raise RuntimeError(f"ASC {method} {path} failed ({err.code}): {detail}") from err


def _der_ecdsa_to_rs(der: bytes) -> tuple[bytes, bytes]:
    if der[0] != 0x30:
        raise ValueError("Invalid DER ECDSA signature")
    idx = 2 if der[1] < 0x80 else 2 + (der[1] & 0x7F)
    r_len = der[idx + 1]
    r = der[idx + 2 : idx + 2 + r_len].lstrip(b"\x00").rjust(32, b"\x00")
    idx = idx + 2 + r_len
    s_len = der[idx + 1]
    s = der[idx + 2 : idx + 2 + s_len].lstrip(b"\x00").rjust(32, b"\x00")
    return r, s


def find_app_id(client: AscClient) -> str:
    query = urllib.parse.urlencode({"filter[bundleId]": BUNDLE_ID})
    data = client.request("GET", f"/v1/apps?{query}").get("data", [])
    if not data:
        raise RuntimeError(f"No app found in App Store Connect for bundleId={BUNDLE_ID}")
    return data[0]["id"]


def ensure_editable_version(client: AscClient, app_id: str, version_string: str) -> str:
    versions = client.request(
        "GET",
        f"/v1/apps/{app_id}/appStoreVersions?filter[platform]=IOS&limit=20",
    ).get("data", [])
    editable_states = {"PREPARE_FOR_SUBMISSION", "DEVELOPER_REJECTED", "REJECTED", "METADATA_REJECTED"}
    for ver in versions:
        if ver["attributes"].get("appStoreState") in editable_states:
            vid = ver["id"]
            if ver["attributes"].get("versionString") != version_string:
                client.request(
                    "PATCH",
                    f"/v1/appStoreVersions/{vid}",
                    {"data": {"type": "appStoreVersions", "id": vid, "attributes": {"versionString": version_string}}},
                )
            return vid

    created = client.request(
        "POST",
        "/v1/appStoreVersions",
        {
            "data": {
                "type": "appStoreVersions",
                "attributes": {"platform": "IOS", "versionString": version_string, "copyright": COPYRIGHT},
                "relationships": {"app": {"data": {"type": "apps", "id": app_id}}},
            }
        },
    )
    return created["data"]["id"]


def update_app_metadata(client: AscClient, app_id: str, version_id: str, whats_new: str | None) -> str:
    # 1. App-level content rights
    client.request(
        "PATCH",
        f"/v1/apps/{app_id}",
        {"data": {"type": "apps", "id": app_id, "attributes": {"contentRightsDeclaration": "DOES_NOT_USE_THIRD_PARTY_CONTENT"}}},
    )

    # 2. AppInfo categories & localization (subtitle + privacy URL) - only patch editable appInfo
    editable_info_states = {"PREPARE_FOR_SUBMISSION", "DEVELOPER_REJECTED", "REJECTED", "METADATA_REJECTED"}
    infos = client.request("GET", f"/v1/apps/{app_id}/appInfos").get("data", [])
    editable_info = next(
        (
            info
            for info in infos
            if (info["attributes"].get("appStoreState") or info["attributes"].get("state")) in editable_info_states
        ),
        None,
    )
    if editable_info:
        info_id = editable_info["id"]
        client.request(
            "PATCH",
            f"/v1/appInfos/{info_id}",
            {
                "data": {
                    "type": "appInfos",
                    "id": info_id,
                    "relationships": {
                        "primaryCategory": {"data": {"type": "appCategories", "id": "MUSIC"}},
                        "secondaryCategory": {"data": {"type": "appCategories", "id": "UTILITIES"}},
                    },
                }
            },
        )
        locs = client.request("GET", f"/v1/appInfos/{info_id}/appInfoLocalizations").get("data", [])
        en_loc = next((x for x in locs if x["attributes"].get("locale") == PRIMARY_LOCALE), locs[0] if locs else None)
        if en_loc:
            client.request(
                "PATCH",
                f"/v1/appInfoLocalizations/{en_loc['id']}",
                {
                    "data": {
                        "type": "appInfoLocalizations",
                        "id": en_loc["id"],
                        "attributes": {"subtitle": SUBTITLE, "privacyPolicyUrl": PRIVACY_URL},
                    }
                },
            )

    # 3. Version copyright
    client.request(
        "PATCH",
        f"/v1/appStoreVersions/{version_id}",
        {"data": {"type": "appStoreVersions", "id": version_id, "attributes": {"copyright": COPYRIGHT}}},
    )

    # 4. Version localization (description, promo text, keywords, support URL)
    vlocs = client.request("GET", f"/v1/appStoreVersions/{version_id}/appStoreVersionLocalizations").get("data", [])
    vloc = next((x for x in vlocs if x["attributes"].get("locale") == PRIMARY_LOCALE), vlocs[0] if vlocs else None)
    attrs = {
        "description": DESCRIPTION,
        "keywords": KEYWORDS,
        "promotionalText": PROMOTIONAL_TEXT,
        "supportUrl": SUPPORT_URL,
    }
    if whats_new:
        attrs["whatsNew"] = whats_new

    if vloc:
        vloc_id = vloc["id"]
        client.request(
            "PATCH",
            f"/v1/appStoreVersionLocalizations/{vloc_id}",
            {"data": {"type": "appStoreVersionLocalizations", "id": vloc_id, "attributes": attrs}},
        )
        return vloc_id

    created = client.request(
        "POST",
        "/v1/appStoreVersionLocalizations",
        {
            "data": {
                "type": "appStoreVersionLocalizations",
                "attributes": {"locale": PRIMARY_LOCALE, **attrs},
                "relationships": {"appStoreVersion": {"data": {"type": "appStoreVersions", "id": version_id}}},
            }
        },
    )
    return created["data"]["id"]


def upload_screenshot_set(client: AscClient, vloc_id: str, display_type: str, files: list[Path]) -> None:
    existing_sets = client.request(
        "GET", f"/v1/appStoreVersionLocalizations/{vloc_id}/appScreenshotSets"
    ).get("data", [])
    ss_set = next((s for s in existing_sets if s["attributes"].get("screenshotDisplayType") == display_type), None)
    if ss_set:
        set_id = ss_set["id"]
        current = client.request("GET", f"/v1/appScreenshotSets/{set_id}/appScreenshots").get("data", [])
        for shot in current:
            client.request("DELETE", f"/v1/appScreenshots/{shot['id']}")
    else:
        created = client.request(
            "POST",
            "/v1/appScreenshotSets",
            {
                "data": {
                    "type": "appScreenshotSets",
                    "attributes": {"screenshotDisplayType": display_type},
                    "relationships": {
                        "appStoreVersionLocalization": {"data": {"type": "appStoreVersionLocalizations", "id": vloc_id}}
                    },
                }
            },
        )
        set_id = created["data"]["id"]

    for path in files:
        raw = path.read_bytes()
        md5 = hashlib.md5(raw).hexdigest()
        reserved = client.request(
            "POST",
            "/v1/appScreenshots",
            {
                "data": {
                    "type": "appScreenshots",
                    "attributes": {"fileSize": len(raw), "fileName": path.name},
                    "relationships": {"appScreenshotSet": {"data": {"type": "appScreenshotSets", "id": set_id}}},
                }
            },
        )["data"]
        shot_id = reserved["id"]
        for op in reserved["attributes"].get("uploadOperations", []):
            chunk = raw[op["offset"] : op["offset"] + op["length"]]
            headers = {h["name"]: h["value"] for h in op.get("requestHeaders", [])}
            req = urllib.request.Request(op["url"], data=chunk, headers=headers, method=op["method"])
            with urllib.request.urlopen(req):
                pass
        client.request(
            "PATCH",
            f"/v1/appScreenshots/{shot_id}",
            {"data": {"type": "appScreenshots", "id": shot_id, "attributes": {"uploaded": True, "sourceFileChecksum": md5}}},
        )
        print(f"Uploaded screenshot {display_type}: {path.name}")


def wait_and_attach_build(client: AscClient, app_id: str, version_id: str, build_number: str | None, timeout_sec: int) -> str:
    deadline = time.time() + timeout_sec
    while time.time() < deadline:
        query = f"/v1/builds?filter[app]={app_id}&sort=-uploadedDate&limit=10"
        if build_number:
            query += f"&filter[version]={urllib.parse.quote(build_number)}"
        builds = client.request("GET", query).get("data", [])
        if builds:
            build = builds[0]
            state = build["attributes"].get("processingState")
            print(f"Build {build['attributes'].get('version')} state: {state}")
            if state == "VALID":
                client.request(
                    "PATCH",
                    f"/v1/appStoreVersions/{version_id}/relationships/build",
                    {"data": {"type": "builds", "id": build["id"]}},
                )
                return build["id"]
            if state in {"FAILED", "INVALID"}:
                raise RuntimeError(f"Build {build['id']} failed processing ({state})")
        time.sleep(20)
    raise TimeoutError("Timed out waiting for App Store Connect build to finish processing")


def submit_version_for_review(client: AscClient, app_id: str, version_id: str) -> None:
    subs = client.request("GET", f"/v1/apps/{app_id}/reviewSubmissions?filter[platform]=IOS").get("data", [])
    existing = next(
        (s for s in subs if s["attributes"].get("state") in {"READY_FOR_REVIEW", "UNRESOLVED_ISSUES"}),
        None,
    )
    if existing:
        sub_id = existing["id"]
        items = client.request("GET", f"/v1/reviewSubmissions/{sub_id}/items").get("data", [])
        already_attached = any(
            it.get("relationships", {}).get("appStoreVersion", {}).get("data", {}).get("id") == version_id
            for it in items
        )
    else:
        created = client.request(
            "POST",
            "/v1/reviewSubmissions",
            {
                "data": {
                    "type": "reviewSubmissions",
                    "attributes": {"platform": "IOS"},
                    "relationships": {"app": {"data": {"type": "apps", "id": app_id}}},
                }
            },
        )["data"]
        sub_id = created["id"]
        already_attached = False

    if not already_attached:
        client.request(
            "POST",
            "/v1/reviewSubmissionItems",
            {
                "data": {
                    "type": "reviewSubmissionItems",
                    "relationships": {
                        "reviewSubmission": {"data": {"type": "reviewSubmissions", "id": sub_id}},
                        "appStoreVersion": {"data": {"type": "appStoreVersions", "id": version_id}},
                    },
                }
            },
        )
    client.request(
        "PATCH",
        f"/v1/reviewSubmissions/{sub_id}",
        {"data": {"type": "reviewSubmissions", "id": sub_id, "attributes": {"submitted": True}}},
    )
    print(f"Submitted reviewSubmission {sub_id} to App Store Review")


def main() -> int:
    parser = argparse.ArgumentParser(description="Publish Minkonome metadata, screenshots, and review submission.")
    parser.add_argument("--key-id", default=os.environ.get("APP_STORE_CONNECT_KEY_ID"))
    parser.add_argument("--issuer-id", default=os.environ.get("APP_STORE_CONNECT_ISSUER_ID"))
    parser.add_argument("--key-path", default=os.environ.get("APP_STORE_CONNECT_KEY_PATH"))
    parser.add_argument("--version", required=True)
    parser.add_argument("--build-number", default=None)
    parser.add_argument("--whats-new", default=None)
    parser.add_argument("--upload-screenshots", action="store_true")
    parser.add_argument("--attach-build", action="store_true")
    parser.add_argument("--submit", action="store_true")
    parser.add_argument("--wait-timeout", type=int, default=900)
    args = parser.parse_args()

    if not all([args.key_id, args.issuer_id, args.key_path]):
        print("Missing App Store Connect API credentials.", file=sys.stderr)
        return 1

    client = AscClient(args.key_id, args.issuer_id, args.key_path)
    app_id = find_app_id(client)
    version_id = ensure_editable_version(client, app_id, args.version)
    vloc_id = update_app_metadata(client, app_id, version_id, args.whats_new)
    print(f"Updated metadata for app={app_id}, version={args.version} ({version_id})")

    if args.upload_screenshots:
        root = Path(__file__).resolve().parent.parent / "docs" / "screenshots"
        iphone_files = [
            root / name
            for name in ["main-dark.png", "rhythm.png", "accents.png", "focus.png", "practice.png", "presets.png", "main-light.png"]
            if (root / name).exists()
        ]
        ipad_files = [
            root / "ipad" / name
            for name in ["main-dark.png", "rhythm.png", "accents.png", "focus.png"]
            if (root / "ipad" / name).exists()
        ]
        if iphone_files:
            upload_screenshot_set(client, vloc_id, "APP_IPHONE_67", iphone_files)
        if ipad_files:
            upload_screenshot_set(client, vloc_id, "APP_IPAD_PRO_3GEN_129", ipad_files)

    if args.attach_build:
        build_id = wait_and_attach_build(client, app_id, version_id, args.build_number, args.wait_timeout)
        print(f"Attached build {build_id} to version {version_id}")

    if args.submit:
        submit_version_for_review(client, app_id, version_id)

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
