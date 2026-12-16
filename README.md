<div align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="112" alt="Shadowboard icon" />
  <h1>Shadowboard</h1>
  <p><strong>Peer-to-peer chess over I2P</strong></p>
  <p><em>Secure by default. Configurable by choice.</em></p>
  <p><a href="https://github.com/0x44616D69616E/i2p-android">i2p-android</a> · <a href="https://github.com/0x44616D69616E/Shadowboard/releases">Releases</a> · <a href="RELEASE_NOTES.md">Release notes</a></p>
  <p><a href="#getting-started">Getting started</a> · <a href="#recommended-security-settings-and-controls">Security settings</a> · <a href="#faq">FAQ</a> · <a href="#build-from-source">Build from source</a></p>
  <h2>Download</h2>
  <p><a href="https://github.com/0x44616D69616E/Shadowboard/releases/download/v0.3.16/Shadowboard-v0.3.16.apk"><strong>Download Shadowboard v0.3.16 APK</strong></a></p>
  <p>Android 8+ · v0.3.16 · Independent application</p>
</div>

## Overview

Shadowboard is a peer-to-peer chess application using I2P SAM. Create or join matches with invitations, play with independent clocks and configurable time controls, and exchange moves without a central matchmaking service. The current release retains the established chess and invitation protocol.

## Routing and privacy

Umbra is the default routing choice for fresh installations. Shared mode requires strict VPN protection and verifies protected-client membership; protection is monitored during online matches. Explicit embedded i2pd and external SAM modes are available with different trust boundaries. No silent provider fallback. Screenshots remain available, including invitation QR screens.

## Standalone connection lifecycle

The embedded router runs in an Android foreground service, with startup stages for router data, process launch and SAM handshake. The existing connection overlay reports session preparation and peer connection separately. A user-started match foreground service owns the active transport and provides a Disconnect notification. Background connectivity is enabled by default and can be disabled in Network details. Minimizing the activity does not deliberately end an active match; the embedded router remains available when the activity finishes. Use Disconnect in the app or Stop router in the notification to shut it down. Android may still terminate the process. Match state remains activity-owned: destroying the activity ends the match and there is no automatic match recovery.

## Getting started

1. Install Shadowboard and [Umbra](https://github.com/0x44616D69616E/Umbra) from their official releases.
2. Start Umbra with the Shadowboard or Unified profile and complete VPN setup.
3. Open Shadowboard, select the Umbra route, connect to I2P, and create or join a match using an invitation.

See [technical documentation](docs/TECHNICAL.md) for the chess, invitation and transport implementation.

## Recommended security settings and controls

| Control | Recommended | Effect and tradeoff |
|---|---|---|
| Routing | Umbra Shadowboard or Unified profile | Strict shared guard is the default; embedded and external SAM do not inherit it. |
| Invitation | Share privately with the intended opponent | An invitation is a bearer secret; anyone obtaining a valid unused invitation may attempt to join. |
| Invitation expiration | 15 minutes (default), or 5 minutes for quick joins | Limits the time an unused invitation remains useful; too short may prevent slow I2P joins. |
| Time controls | Agree with your opponent; allow for setup delays | Clocks run locally; remote estimates and network latency are not authoritative anti-cheat evidence. |
| QR codes and screenshots | Keep invitations out of public captures | Screenshots are enabled, including QR screens. |
| PGN exports | Share only deliberately | Move history can reveal playing patterns and other contextual information. |

Cancel unused invitations. Do not use public invitation posts as identity verification. Standalone uses a separate embedded router; external SAM delegates trust to that router. Neither inherits Umbra's strict guard. There is no silent direct-peer fallback.

## FAQ

**Is a central account or matchmaking server required?** No. Players create and exchange invitations over a separate channel, then connect over I2P.

**Can a modified client cheat?** Yes. Move legality and position hashes are checked, but locally controlled clocks and other behavior are not a trusted anti-cheat system. Matches are unrated.

**Can I reconnect after Android kills the app?** Session recovery is not implemented. Stream loss or process termination can end a match.

**Does an invitation verify my opponent's real identity?** No. It authorizes joining with a bearer token. Share it through an independently trusted channel.

**Why is my opponent's clock approximate?** Each player runs a local monotonic clock. Remote clock displays are estimates updated by received moves.

**Does Shadowboard use Hush's encryption protocol?** No. It uses its own game protocol over I2P SAM, not Hush's pinned TLS messaging protocol. I2P transport is not an anonymity guarantee.

## Security and trust boundaries

The suite uses signature-protected status/control IPC with package, UID, signer and operation checks. This does not authenticate raw loopback SAM or HTTP proxy sockets. A malicious local app may interfere with these sockets. Shared routing pools resources and policies; embedded routing uses a separate router state where supported, without the shared VPN guard. Neither mode guarantees anonymity. Screenshots are enabled by default.

**Validation status:** This release has not undergone an independent security audit. Live network isolation and full device interoperability have not been independently verified. Do not rely on unvalidated protections for high-risk activity. No runtime post-quantum channel is implemented.

## Verify official APKs

Official APK signing certificate SHA-256:

`8895bcfc9c9883ecd7d36e8b02543a87333940527baf5c3a8fee882316c80847`

Use `apksigner verify --print-certs` on the downloaded APK and compare the certificate SHA-256 digest with a separately trusted fingerprint. This is the certificate digest, not the APK file hash. Self-built APKs use your own signing certificate.

## Build from source

See [build documentation](docs/BUILD.md). Use a single persistent suite signing certificate for all four applications. Existing suite installations signed with that certificate can be updated without uninstalling; differently signed legacy installs require a one-time migration. Back up wanted data, and disable old VPN lockdown before uninstalling an old router. Never regenerate an existing key or publish its private material.

Install Termux from a maintained distribution, run `termux-setup-storage` once and grant access. Use an unrestricted connection for dependency downloads (Umbra lockdown may block Termux). The command clones the exact release tag into a new directory, initializes a signing identity only if both key files are absent, and builds a signed APK. Self-built APKs use your own certificate, not the official release certificate; use the same local key for all four apps. A self-built APK cannot update an official APK signed with a different key.

```bash
bash -ec '
pkg install -y git openjdk-21 aapt d8 apksigner curl unzip zip coreutils
test -w /sdcard/Download || { echo "Run termux-setup-storage and grant access first."; exit 1; }
W=$(mktemp -d "$HOME/i2p-build.XXXXXXXX")
D="$HOME/.local/share/i2p-suite/signing"
if [ ! -e "$D/suite.p12" ] && [ ! -e "$D/certificate.sha256" ]; then
    git clone --branch v0.2.5 --single-branch --depth 1 https://github.com/0x44616D69616E/Umbra.git "$W/signing"
    printf "%s  %s\n" "aa72f82df6639051f82709ee6a3781075850e74ad1eed5f5770fae6d14842722" "$W/signing/scripts/init-signing.sh" | sha256sum -c -
    bash "$W/signing/scripts/init-signing.sh"
fi
test -s "$D/suite.p12" && test -s "$D/certificate.sha256" || { echo "Incomplete signing identity; recover it before building."; exit 1; }
unset SUITE_KEY_PASSWORD
git clone --branch v0.3.16 --single-branch --depth 1 https://github.com/0x44616D69616E/Shadowboard.git "$W/Shadowboard"
cd "$W/Shadowboard"
bash build-termux.sh
'
```

Expected APK: `/sdcard/Download/Shadowboard-v0.3.16.apk`. Verify its signing certificate against the independently trusted suite fingerprint. See [build documentation](docs/BUILD.md) for signing and migration guidance.

## Part of i2p-android

[Umbra](https://github.com/0x44616D69616E/Umbra) · [Hush](https://github.com/0x44616D69616E/Hush) · [Veil](https://github.com/0x44616D69616E/Veil) · [i2p-android](https://github.com/0x44616D69616E/i2p-android)

[Third-party components and notices](THIRD_PARTY.md)
