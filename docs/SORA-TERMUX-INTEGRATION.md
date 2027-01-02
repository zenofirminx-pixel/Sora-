# Sora Termux runtime integration

This overlay connects Sora's existing Termux terminal emulator UI to a **Sora-specific** Termux userspace. It does not bundle precompiled native bootstrap archives: those archives must be built for `com.sorachat.app`, because official Termux binaries are compiled for the `com.termux` prefix and are not interchangeable.

## What is included

- `TermuxRuntime.kt`: ABI selection, private-prefix layout, safe bootstrap extraction, symlink restoration, and environment variables.
- Updated `TerminalController.kt`: installs the matching bootstrap off the UI thread and starts Bash when the asset is present; otherwise it keeps the Android shell fallback.
- Updated `CommandRunner.kt`: executes AI-approved shell blocks with the Sora Bash environment when installed.
- `.github/workflows/termux-bootstrap.yml`: builds custom-prefix bootstraps for `aarch64` and `arm`, including Bash/APT/DPKG and the additional development tools requested.
- `scripts/install-termux-bootstrap-assets.sh`: copies the generated bootstrap archives into Android assets.

## Build sequence

1. Copy this overlay into the Sora repository.
2. Push the workflow to GitHub.
3. In GitHub Actions, run **Build Sora Termux bootstrap** manually. It can take a long time because packages are built for a nonstandard Android application ID.
4. Download the `sora-termux-bootstrap` artifact from that workflow run and extract its files into `~/storage/downloads/` in Termux.
5. Run `bash scripts/install-termux-bootstrap-assets.sh` from the Sora repository.
6. Build the APK. The bootstrap is extracted into Sora's private `files/usr` on the first opening of the terminal.

## Important limits

- The bootstrap workflow creates a self-contained initial environment with the requested tools. APT is included, but **future package updates require a Sora-specific APT repository**. Do not point Sora at the official Termux repository: its packages use the `com.termux` prefix.
- The bootstrap workflow builds only `aarch64` and `arm` because those are the relevant 64-bit and 32-bit ARM Android ABIs. The app's existing x86 filters are not covered by this runtime.
- The Android shell fallback remains active until the matching bootstrap asset is included in the APK.
- Native package execution is subject to Android's app sandbox and executable-file policies. This is not a root environment and does not provide a full GNU/Linux kernel, systemd, Docker, or root privileges.
- The bootstrap build and resulting APK have not been run in this workspace. Validate the GitHub Actions build before distributing the APK.
