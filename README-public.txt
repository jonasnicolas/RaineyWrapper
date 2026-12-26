RaineyWrapper 1.0
=================

Turn your game backups into standalone Android apps. Each game gets its own icon on
your home screen and starts straight into the game: no frontend, no menus.

Made for Android gaming handhelds (Retroid, AYN Odin, Anbernic and similar) and works
on any 64-bit Android 8.0+ device.

No games are included. You need your own legally obtained game backups or homebrew.


SUPPORTED SYSTEMS
-----------------
<<systems-list:start>>
Built in (nothing else to install):
  - Game Boy Advance                                                      (.gba)
  - Game Boy / Game Boy Color                                             (.gb .gbc .sgb)
  - PlayStation                                                           (.cue .chd .pbp)
  - Super Nintendo                                                        (.sfc .smc .swc .fig)
  - Sega Genesis / Mega Drive                                             (.md .gen .smd .bin)
  - Sega Master System                                                    (.sms)
  - Sega Game Gear                                                        (.gg)
  - Nintendo 64                                                           (.n64 .z64 .v64)
  - Sega Dreamcast                                                        (.chd .cdi .gdi .cue)
  - PlayStation 2 (needs your own BIOS)                                   (.iso .chd .cso .cue)
  - PlayStation Portable                                                  (.iso .cso .pbp .chd)
  - GameCube                                                              (.iso .rvz .gcm .gcz .ciso)
  - Wii                                                                   (.wbfs .iso .rvz .wia .gcz .ciso)
  - NES / Famicom                                                         (.nes .fds .unf .unif)
      Famicom Disk System games need disksys.rom in a bios folder.
  - Nintendo DS                                                           (.nds .dsi .ids)
      Both screens sit side by side; BIOS dumps are optional.
  - Arcade / Neo Geo                                                      (.zip .7z)
      Keep the zip as-is in an arcade, fbneo, neogeo or mame folder; Neo Geo games need neogeo.zip.
  - PC Engine / TurboGrafx-16                                             (.pce .sgx .cue .chd .ccd .iso)
      CD games need syscard3.pce in a bios folder.
  - Sega Saturn                                                           (.cue .chd .iso .ccd .mds)
      A Saturn BIOS named saturn_bios.bin is recommended.
  - DOS                                                                   (.zip .dosz .exe .com .bat .iso .cue .chd .img .ima)
      Put DOS games in a dos folder; zips are opened as-is.

Needs an emulator app installed (the game's icon opens it straight into the game):
  - Xbox: opens in hakuX                                                  (.xiso.iso .iso)
  - PlayStation 3: opens in aPS3e                                         (.iso)
      Install the PS3 firmware in aPS3e first.
  - Nintendo Switch: opens in Eden or Asterwake                           (.nsp .xci .nsz .xcz .nca .nro)
      Install prod.keys in Eden first; Asterwake also needs the game prepared.
  - Nintendo Switch 2: opens in Asterwake                                 (.nup .nsp .xci .nsz .xcz)
      Add the game in Asterwake and tap Prepare first.
  - PC (Windows): opens in Winlator Cmod or Winlator Ludashi or Winlator  (.exe .desktop)
      A .exe opens Winlator; convert a Cmod .desktop shortcut for one-tap launch.
  - Nintendo 3DS: opens in Azahar                                         (.3ds .cci .cxi .cia .3dsx .app)
      Azahar needs a one-time user folder; some games need your 3DS keys or firmware.
  - PlayStation Vita: opens in Vita3K                                     (.vpk .zip)
      Install the game in Vita3K first; Vita3K cannot open a .vpk from another app.
  - Wii U: opens in Cemu                                                  (.wua .wud .wux .wuhb .rpx .iso)
      Cemu needs your Wii U keys for most disc dumps.
<<systems-list:end>>

Games inside .zip, .rar or .7z archives work too, including disc images.
RaineyWrapper unpacks the archive, then continues with the game inside.
Arcade, DOS and Vita zips stay packed when they sit in a matching folder.


INSTALLING
----------
1. Copy the RaineyWrapper .apk to your device and open it.
2. If Android asks, allow your file manager or browser to "install unknown apps".
3. Open RaineyWrapper. On first launch it asks for access to your files so it can
   find your games. Allow it.


CONVERTING A GAME
-----------------
1. Browse to a game and select it (with the d-pad and A, or by touch).
   .zip, .rar and .7z archives are unpacked first, with a progress display.
2. If the game needs a separate emulator and it isn't installed, follow the
   setup screen, install the emulator, then come back.
3. Check the title and icon. A cover image with the same name as the game, in the
   same folder or in an "images" / "covers" / "boxart" folder next to it, is used
   automatically. You can also pick one yourself.
4. Choose where the game lives:
     - Put the game inside the app: works on its own; uses extra storage.
     - Play from where the file is now: small app, but keep the game file where it is.
   Disc-based games (PS1, PSP, PS2, Dreamcast, GameCube, Wii) default to the second option.
5. Press "Convert and install" and confirm Android's install prompt.

The first time, Android asks you to allow RaineyWrapper to install apps.

If Google Play Protect shows "App scan recommended", tap "More details" and then
"Install without scanning". "Scan app" uploads the whole game file to Google.


PLAYING
-------
- Back, or Start+Select, opens the in-game menu: save state, load state, reset,
  screen filter (sharp, smooth, upscale, CRT, LCD), internal resolution for 3D systems,
  Wii controller type, FPS counter, touch controls on/off, and quit.
- In-game saves are kept automatically.
- On-screen touch controls appear automatically on devices without buttons. Systems with
  analog sticks get on-screen sticks (two for N64, GameCube, Wii and PS2).
- Wii games play with a Wii Remote + Nunchuk by default: the left stick is the Nunchuk stick
  and the right stick moves the pointer. Classic Controller and sideways Wii Remote can be
  picked in the menu.
- Games always run at their own speed, even on 90/120 Hz screens.
- Converting a game that's already installed updates it and keeps its saves.

Folder names help tell systems apart: put games in folders named psx, psp, ps2,
ps3, switch, switch2, dreamcast, n64, snes, megadrive, gamegear, nes, nds, arcade,
pce, saturn, dos, 3ds, vita, wiiu and so on. You can also change the system
on the convert screen.

Arcade zips such as mslug.zip stay packed when they sit in an arcade, fbneo,
neogeo or mame folder. DOS zips stay packed in a dos folder. Other archives are
still unpacked. Neo Geo games need neogeo.zip in a bios folder. PC Engine CD
games need syscard3.pce. Saturn play is better with saturn_bios.bin.

Nintendo DS games show both screens side by side. Tap the game screen for the stylus.

3DS games open in Azahar, Vita games in Vita3K, and Wii U games in Cemu for
Android. Install those apps separately. Vita3K cannot open a game file from
another app: install the game in Vita3K first.


PS2
---
PS2 games need a BIOS dumped from your own PS2 (a 4 MB .bin file, e.g. scph39001.bin).
Put it in a "bios" folder, for example next to your games in ps2/bios, and RaineyWrapper
includes it automatically, picking the one that matches the game's region.

PS2, GameCube and Wii need a fast device; on mid-range chips many games run at full speed,
but the most demanding ones may slow down. Dreamcast games run without a BIOS; if a dc_boot.bin is
found in a "bios/dc" folder it's included automatically for better compatibility.


PS3
---
PS3 games open in aPS3e (Google Play; needs Android 10+, a 64-bit device and Vulkan), which
you install separately. Install the PS3 firmware in aPS3e before playing. Only .iso disc
images work so far; PS3 games stored as a folder (PS3_GAME) don't. PS3 discs are recognised
automatically, or put them in a folder named ps3. PS3 emulation on Android is experimental,
so many games won't run well yet.


SWITCH
------
Switch games open in Eden (https://eden-emu.dev/downloads/), which you install separately.
Most handhelds should use the Standard APK. In Eden, install prod.keys and firmware dumped
from your own Switch before playing. Supported files: .nsp, .xci, and the compressed copies
.nsz and .xcz, plus homebrew .nro and .nca. Put games in a folder named switch. Eden is the
default. Asterwake (https://github.com/Link-248/asterwake) is the default only for Switch
games it supports; you can still choose it by hand. Add the game in Asterwake and tap
Prepare first. The game icon then starts that prepared game by title ID.
Switch emulation on Android needs a fast device; many games won't run well
on weaker handhelds.


SWITCH 2
--------
Switch 2 games open in Asterwake (https://github.com/Link-248/asterwake/releases), which you
install separately. Asterwake is GPL-3.0, the same license as RaineyWrapper. It is not a
classic emulator: each game is prepared once into a pack, then plays like an app.

1. Install the Asterwake APK.
2. Open Asterwake and add your own prod.keys (and title.keys if it asks).
3. Tap Add game, pick the dump, then tap Prepare. Keep the handheld charging until it finishes.
4. In RaineyWrapper, convert that same game file. The new icon starts the prepared game in
   Asterwake by title ID. If the file has no title ID, the icon shows the Add game and Prepare
   steps and a button to open Asterwake.

A .exe is never treated as a console game. Setup.exe and other Windows installers are
rejected. Install the PC game first, then pick the game's own .exe.

.nup files are always treated as Switch 2. For .nsp, .xci, .nsz or .xcz dumps, put the file
in a folder named switch2. Asterwake is tuned for Snapdragon handhelds.


PC (WINDOWS)
------------
PC games open in Winlator, which you install separately. RaineyWrapper does not
include Winlator. Pick the game's .exe (browse into the game folder if needed).

Official Winlator cannot be launched straight into a specific .exe from another
app. The game icon therefore opens Winlator and shows the path of the .exe to run.

For one-tap launch, install Winlator Cmod, create a shortcut for the game, use
Export for Frontend, then convert that .desktop file in RaineyWrapper.


LICENSE
-------
RaineyWrapper is free software under the GNU GPL v3.0. See LICENSES.md for every
component and its license. The full source code is in RaineyWrapper-source.zip.
