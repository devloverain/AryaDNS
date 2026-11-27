# AryaDNS — Private Encrypted DNS Changer for Android

**AryaDNS** is a modern, open-source Android DNS changer built with **Kotlin & Jetpack Compose** in a sleek **Dark Emerald Glass** theme. It routes DNS queries through Android's local `VpnService` (`10.0.0.1/24`) without requiring root access.

---

## Showcase

<p align="center">
  <img src="docs/arya_dns_main_ui.gif" alt="AryaDNS Home UI" width="280" />
  &nbsp;&nbsp;&nbsp;
  <img src="docs/arya_dns_speedtest_ui.gif" alt="AryaDNS Speed Test UI" width="280" />
</p>

---

## Key Features

- **Rootless Local DNS VPN**: Uses Android `VpnService` to apply custom DNS servers system-wide over Wi-Fi and mobile data.
- **Dark Emerald Glass UI**: Animated **Power Core Orb** with a rotating 12-segment telemetry ring, sonar pulse wave, drifting aurora background, and floating navigation bar.
- **Live Telemetry Strip**: Real-time `DOWN` / `PING` / `UP` (`TrafficStats` KB/s + DNS latency) right on the Home screen.
- **Clean DNS Management (`Manage`)**: Ships with **Google (`8.8.8.8`)** and **Cloudflare (`1.1.1.1`)** out of the box, with a `Manage` dialog to add custom DNS servers or remove any non-default server.
- **Built-in Speed Test**: 270° radial tick speedometer, real-time throughput area waveform, server location selector (`Iran`, `Turkey`, `Google`), and benchmark summary card.
- **Network Tools & Bilingual Support**: Live ping history graph, DNS cache flush, connection info, battery optimization shortcut, and full **English (LTR)** + **Farsi (RTL)** localization.

---

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3 + custom `Canvas` animations
- **Architecture**: MVVM (`MainViewModel` + `StateFlow`)
- **Min SDK**: 26 (Android 8.0+) • **Target SDK**: 36

---

## Download

Grab the latest APK from the [GitHub Releases](../../releases) page.

---

## Building from Source

```bash
git clone https://github.com/devloverain/AryaDNS.git
cd AryaDNS
./gradlew assembleDebug
```
