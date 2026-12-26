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
| NES / Famicom (Famicom Disk System games need disksys.rom in a bios folder) | FCEUmm | `.nes .fds .unf .unif` |
| Nintendo DS (both screens sit side by side; BIOS dumps are optional) | melonDS DS | `.nds .dsi .ids` |
| Arcade / Neo Geo (keep the zip as-is in an arcade, fbneo, neogeo or mame folder; Neo Geo games need neogeo.zip) | MAME 2016 | `.zip .7z` |
| PC Engine / TurboGrafx-16 (CD games need syscard3.pce in a bios folder) | Beetle PCE Fast | `.pce .sgx .cue .chd .ccd .iso` |
| Sega Saturn (a Saturn BIOS named saturn_bios.bin is recommended) | Yabause | `.cue .chd .iso .ccd .mds` |
| DOS (put DOS games in a dos folder; zips are opened as-is) | DOSBox Pure | `.zip .dosz .exe .com .bat .iso .cue .chd .img .ima` |
| Xbox | opens in [hakuX](https://heldgames.com/guides/hakux-xbox-android-handhelds), installed separately | `.xiso.iso .iso` |
| PlayStation 3 (install the PS3 firmware in aPS3e first) | opens in [aPS3e](https://play.google.com/store/apps/details?id=aenu.aps3e), installed separately | `.iso` |
| Nintendo Switch (install prod.keys in Eden first; Asterwake also needs the game prepared) | opens in [Eden](https://eden-emu.dev/downloads/) or [Asterwake](https://github.com/Link-248/asterwake/releases), installed separately | `.nsp .xci .nsz .xcz .nca .nro` |
| Nintendo Switch 2 (add the game in Asterwake and tap Prepare first) | opens in [Asterwake](https://github.com/Link-248/asterwake/releases), installed separately | `.nup .nsp .xci .nsz .xcz` |
| PC (Windows) (a .exe opens Winlator; convert a Cmod .desktop shortcut for one-tap launch) | opens in [Winlator Cmod](https://github.com/coffincolors/winlator/releases) or [Winlator Ludashi](https://github.com/StevenMXZ/Winlator-Ludashi/releases) or [Winlator](https://github.com/brunodev85/winlator/releases), installed separately | `.exe .desktop` |
| Nintendo 3DS (Azahar needs a one-time user folder; some games need your 3DS keys or firmware) | opens in [Azahar](https://github.com/azahar-emu/azahar/releases), installed separately | `.3ds .cci .cxi .cia .3dsx .app` |
| PlayStation Vita (install the game in Vita3K first; Vita3K cannot open a .vpk from another app) | opens in [Vita3K](https://github.com/Vita3K/Vita3K/releases/tag/continuous), installed separately | `.vpk .zip` |
| Wii U (Cemu needs your Wii U keys for most disc dumps) | opens in [Cemu](https://github.com/SapphireRhodonite/Cemu/releases), installed separately | `.wua .wud .wux .wuhb .rpx .iso` |
<!-- systems-table:end -->

Games can also be inside `.zip`, `.rar` or `.7z` archives, including disc images that used to need unpacking by hand. RaineyWrapper unpacks them, then continues with the game inside. Arcade, DOS and Vita zips stay packed when they sit in a matching folder.

The emulators listed are the ones in the released APK. Builds made with `./raineywrapper converter`
without `--public` use Snes9x for Super Nintendo, Genesis Plus GX for Genesis, Master System
and Game Gear, and FinalBurn Neo for arcade instead; those cores are licensed for non-commercial
use only, so they aren't in the released APK. The released APK uses MAME 2016 for arcade.

## Install

1. Download the APK from the [Releases](../../releases) page and open it on your device.
2. Allow your file manager or browser to install apps if Android asks.
3. Open RaineyWrapper and allow file access so it can find your games.

## Converting a game

1. Browse to a game (d-pad + A, or touch). Archives (`.zip`, `.rar`, `.7z`) are fine: RaineyWrapper
   unpacks them first and shows progress.
2. If the game needs a separate emulator (Switch, Switch 2, PS3, Xbox, PC, 3DS, Vita, Wii U) and that app isn't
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
  `switch2`, `nes`, `nds`, `arcade`, `pce`, `saturn`, `dos`, `3ds`, `vita`, `wiiu`, …) so shared
  formats like `.chd`, `.iso`, `.cue` and `.nsp` are detected correctly. (GameCube, Wii and PS3
  discs are recognised automatically.) You can also pick the system by hand.
- Arcade games (including Neo Geo) are zip sets such as `mslug.zip`. Keep the zip as-is and put it
  in a folder named `arcade`, `fbneo`, `neogeo` or `mame`. Other zips are still unpacked. Neo Geo
  games need `neogeo.zip` in a `bios` folder.
- DOS games can stay inside a `.zip`. Put them in a folder named `dos` so the zip is not unpacked
  and mistaken for a PC game.
- Nintendo DS games show both screens side by side. Tap the game screen to use the stylus; the
  on-screen buttons still work.
- PC Engine CD games need `syscard3.pce` in a `bios` folder. Saturn play is better with
  `saturn_bios.bin`. Famicom Disk System games need `disksys.rom`.
- PS3 games open in [aPS3e](https://play.google.com/store/apps/details?id=aenu.aps3e) (Android 10+,
  arm64, Vulkan), which you install separately. Install the PS3 firmware in aPS3e before playing.
  Only `.iso` disc images are supported so far; PS3 games stored as a folder (`PS3_GAME`) aren't.
- Switch games open in [Eden](https://eden-emu.dev/downloads/), which you install separately
  (Standard APK for most handhelds). In Eden, install your own `prod.keys` and firmware before
  playing. Eden is the default. [Asterwake](https://github.com/Link-248/asterwake/releases) is
  offered first only for Switch games it has a profile for, and you can still pick it by hand.
  Asterwake plays a game that is already added and prepared there; the new icon starts it by
  title ID. A raw `.xci` or `.nsp` is not handed to Asterwake.
- Switch 2 games open in [Asterwake](https://github.com/Link-248/asterwake/releases), which you
  install separately. Put your own `prod.keys` in Asterwake (and `title.keys` if it asks), add the
  game, tap **Prepare**, then convert it in RaineyWrapper. The icon starts the prepared game by
  title ID. If the dump has no title ID in its name or header, the icon shows the Add game and
  Prepare steps instead. `.nup` files are always Switch 2; other Switch dumps need a folder named
  `switch2`.
- A `.exe` is a PC or DOS program, never a console game. `Setup.exe` and other Windows installers
  are rejected: install the game first, then pick the game's own `.exe`.
- PS2 needs a BIOS dumped from your own console: put the 4 MB `.bin` in a `bios` folder (for
  example `ps2/bios`) and RaineyWrapper bundles the one matching the game's region.
- A Dreamcast BIOS in `bios/dc/` is used automatically when present (optional).
- PC games open in Winlator, which you install separately. Pick the game's `.exe` (open the game
  folder first if needed). Official Winlator cannot be started straight into a `.exe` from another
  app, so the new icon opens Winlator and shows the path of the game to run. For one-tap launch,
  use Winlator Cmod: create a shortcut, **Export for Frontend**, then convert that `.desktop` file.
- 3DS games open in Azahar, Vita games in Vita3K, and Wii U games in Cemu for Android. Install
  those apps separately. Vita3K cannot open a `.vpk` from another app: install the game in Vita3K
  first. If the file name contains the Title ID (for example `PCSE00546`), the game icon tries to
  start that installed title.
- Password-protected archives aren't unpacked. Extract those yourself first.

## Building from source

Requirements: macOS or Linux, JDK 17, Android SDK (platform 37, build-tools 37), NDK
29.0.14206865, CMake 3.22.1, Python 3.

```sh
cores/fetch_cores.sh mgba pcsx_rearmed snes9x genesis_plus_gx mupen64plus_next_gles3 ppsspp dolphin flycast pcsx2 fceumm melondsds fbneo mednafen_pce_fast yabause dosbox_pure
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
