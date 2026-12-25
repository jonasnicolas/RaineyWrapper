<p align="center"><img src="App image.png" width="180" alt="RaineyWrapper icon"></p>

# RaineyWrapper

Turn your game backups into standalone Android apps. Each game gets its own icon on your
home screen and boots straight into the game: no frontend, no menus.

Made for Android gaming handhelds (Retroid, AYN Odin, Anbernic and similar), and works on any
64-bit Android 8.0+ device. Games are converted **on the device itself** with the RaineyWrapper
app, or on a computer with the command-line builder.

> No games, BIOS files or other copyrighted content are included. Use your own legally
> obtained game backups or homebrew.

## Supported systems

<!-- systems-table:start (generated from builder/systems.json by ./raineywrapper readme) -->
| System | Emulator inside each game app | Files |
|---|---|---|
| Game Boy Advance | mGBA | `.gba` |
| Game Boy / Game Boy Color | mGBA | `.gb .gbc .sgb` |
| PlayStation | PCSX ReARMed | `.cue .chd .pbp` |
| Super Nintendo | bsnes | `.sfc .smc .swc .fig` |
| Sega Genesis / Mega Drive | ClownMDEmu | `.md .gen .smd .bin` |
| Sega Master System | SMS Plus GX | `.sms` |
| Sega Game Gear | SMS Plus GX | `.gg` |
| Nintendo 64 | Mupen64Plus-Next | `.n64 .z64 .v64` |
| Sega Dreamcast | Flycast | `.chd .cdi .gdi .cue` |
| PlayStation 2 (needs your own BIOS) | PCSX2 (parallel-ps2, Vulkan) | `.iso .chd .cso .cue` |
| PlayStation Portable | PPSSPP | `.iso .cso .pbp .chd` |
| GameCube | Dolphin | `.iso .rvz .gcm .gcz .ciso` |
| Wii | Dolphin | `.wbfs .iso .rvz .wia .gcz .ciso` |
| Xbox | opens in [hakuX](https://heldgames.com/guides/hakux-xbox-android-handhelds), installed separately | `.xiso.iso .iso` |
| PlayStation 3 (install the PS3 firmware in aPS3e first) | opens in [aPS3e](https://play.google.com/store/apps/details?id=aenu.aps3e), installed separately | `.iso` |
| Nintendo Switch (install prod.keys in Eden or Asterwake first) | opens in [Eden](https://eden-emu.dev/downloads/) or [Asterwake](https://github.com/Link-248/asterwake/releases), installed separately | `.nsp .xci .nsz .xcz .nca .nro` |
| Nintendo Switch 2 (Prepare the game in Asterwake first) | opens in [Asterwake](https://github.com/Link-248/asterwake/releases), installed separately | `.nup .nsp .xci .nsz .xcz` |
| PC (Windows) (a .exe opens Winlator; convert a Cmod .desktop shortcut for one-tap launch) | opens in [Winlator Cmod](https://github.com/coffincolors/winlator/releases) or [Winlator Ludashi](https://github.com/StevenMXZ/Winlator-Ludashi/releases) or [Winlator](https://github.com/brunodev85/winlator/releases), installed separately | `.exe .desktop` |
<!-- systems-table:end -->

Games can also be inside `.zip`, `.rar` or `.7z` archives, including disc images that used to need unpacking by hand. RaineyWrapper unpacks them, then continues with the game inside.

The emulators listed are the ones in the released APK. Builds made with `./raineywrapper converter`
without `--public` use Snes9x for Super Nintendo and Genesis Plus GX for Genesis, Master System
and Game Gear instead; those two are licensed for non-commercial use only, so they aren't in the
released APK.

## Install

1. Download the APK from the [Releases](../../releases) page and open it on your device.
2. Allow your file manager or browser to install apps if Android asks.
3. Open RaineyWrapper and allow file access so it can find your games.

## Converting a game

1. Browse to a game (d-pad + A, or touch). Archives (`.zip`, `.rar`, `.7z`) are fine: RaineyWrapper
   unpacks them first and shows progress.
2. If the game needs a separate emulator (Switch, Switch 2, PS3, Xbox, PC) and that app isn't
   installed yet, RaineyWrapper shows a short setup screen with a download button. Install the
   emulator, finish its first-run steps, then come back; it checks again automatically.
3. Check the title and icon. A cover image with the same name as the game, next to it or in an
   `images`, `covers` or `boxart` folder, is used automatically.
4. Choose **Put the game inside the app** (works on its own) or **Play from where the file is
   now** (small app; keep the file in place). Disc-based systems default to the second.
5. Tap **Convert and install**.

If Google Play Protect says "App scan recommended", tap **More details → Install without
scanning**. ("Scan app" uploads the whole game file to Google.)

### In-game menu

Press **Back** or **Start + Select** for save/load state, reset, screen filters (sharp, smooth,
upscale, CRT, LCD), internal resolution for 3D systems, the Wii controller type (Wii Remote +
Nunchuk, Classic Controller or sideways Wii Remote), an FPS counter, touch controls and quit.

Touch controls include analog sticks for systems that have them: the left stick for N64, PSP,
Dreamcast, GameCube, Wii and PS2, and a right stick for the N64 C-buttons, GameCube C-stick,
Wii pointer and PS2.

Games always run at their own speed (60 or 50 fps), even on screens that switch between 60, 90
and 120 Hz.

### Tips

- Put games in folders named after their system (`psx`, `ps2`, `dreamcast`, `gamecube`, `switch`,
  `switch2`, …) so shared formats like `.chd`, `.iso` and `.nsp` are detected correctly. (GameCube,
  Wii and PS3 discs are recognised automatically.) You can also pick the system by hand.
- PS3 games open in [aPS3e](https://play.google.com/store/apps/details?id=aenu.aps3e) (Android 10+,
  arm64, Vulkan), which you install separately. Install the PS3 firmware in aPS3e before playing.
  Only `.iso` disc images are supported so far; PS3 games stored as a folder (`PS3_GAME`) aren't.
- Switch games open in [Eden](https://eden-emu.dev/downloads/), which you install separately
  (Standard APK for most handhelds). In Eden, install your own `prod.keys` and firmware before
  playing. [Asterwake](https://github.com/Link-248/asterwake/releases) can also play some Switch
  games after you Prepare them there.
- Switch 2 games open in [Asterwake](https://github.com/Link-248/asterwake/releases), which you
  install separately. Put your own `prod.keys` in Asterwake (and `title.keys` if it asks), add the
  game, tap **Prepare**, then convert it in RaineyWrapper. `.nup` files are always Switch 2; other
  Switch dumps need a folder named `switch2`.
- PS2 needs a BIOS dumped from your own console: put the 4 MB `.bin` in a `bios` folder (for
  example `ps2/bios`) and RaineyWrapper bundles the one matching the game's region.
- A Dreamcast BIOS in `bios/dc/` is used automatically when present (optional).
- PC games open in Winlator, which you install separately. Pick the game's `.exe` (open the game
  folder first if needed). Official Winlator cannot be started straight into a `.exe` from another
  app, so the new icon opens Winlator and shows the path of the game to run. For one-tap launch,
  use Winlator Cmod: create a shortcut, **Export for Frontend**, then convert that `.desktop` file.
- Password-protected archives aren't unpacked. Extract those yourself first.

## Building from source

Requirements: macOS or Linux, JDK 17, Android SDK (platform 37, build-tools 37), NDK
29.0.14206865, CMake 3.22.1, Python 3.

```sh
cores/fetch_cores.sh mgba pcsx_rearmed snes9x genesis_plus_gx mupen64plus_next_gles3 ppsspp dolphin flycast pcsx2
./raineywrapper doctor                 # checks the toolchain and says what's missing
./raineywrapper converter --public     # build the RaineyWrapper app (distributable cores)
./raineywrapper package                # release folder + zip on the Desktop
./raineywrapper readme                 # rewrite the supported-systems tables from builder/systems.json
./raineywrapper build game.gba --install   # convert one game on the computer
```

Experimental: `./raineywrapper build game.gba --target mac --install` makes a standalone macOS app
(RetroArch inside, one game per app). 2D systems work; PS2 doesn't run on Intel Macs yet.

The supported-systems tables in `README.md` and `README-public.txt` are generated: edit
`builder/systems.json`, then run `./raineywrapper readme` (`package` does this too, and
`./raineywrapper readme --check` exits 1 when they're out of date).

No Mac or Linux machine? The **Build APK** workflow builds the app on GitHub: open the repository's
Actions tab, pick **Build APK**, then **Run workflow**, and download the APK from the run's
Artifacts. Leave "side by side" on unless you've added your signing key as repository secrets (see
the top of `.github/workflows/build-apk.yml`): the build then installs as a separate "RaineyWrapper
Test" app instead of replacing your current RaineyWrapper.

The first build creates a signing key in `~/.raineywrapper/`. Keep it: updates only install
over apps signed with the same key.

### Project layout

| Folder | What it is |
|---|---|
| `player-template/` | The game app (Kotlin): loads one game, menu, touch controls, saves |
| `libretrodroid/` | Fork of [LibretroDroid](https://github.com/Swordfish90/LibretroDroid) with Vulkan support, GL state isolation and other fixes for hardware-rendered cores |
| `converter/` | The RaineyWrapper Android app; `patcher/` turns the player into a game APK on the device |
| `builder/` | Python command-line builder and `systems.json`, the list of systems and cores |
| `cores/` | Script that downloads emulator cores from the libretro buildbot |

## License

RaineyWrapper is free software under the [GNU GPL v3.0](LICENSE). It includes LibretroDroid
(GPL-3.0) and the emulator cores listed in [LICENSES-public.md](LICENSES-public.md), each under
its own license.

Game apps you create contain the game you converted. Sharing an app made from a commercial game
is sharing a copy of that game, so only share apps made from homebrew whose license allows it.
