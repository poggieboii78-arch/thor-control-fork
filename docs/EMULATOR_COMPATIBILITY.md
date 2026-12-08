# Emulator controller-profile compatibility

Thor-Control identifies a game when a supported emulator's Android task includes a ROM file URI. It then applies that game's Xbox/Nintendo button layout and trigger mode. If no game file is visible, the emulator's app default applies. The module reads Android task metadata; it does not read ROMs or emulator save data.

## Checked on this Thor

| Emulator | Installed package | Observed game | Result |
|---|---|---|---|
| ARMSX2 Nightly | `com.armsx2.nightly` | Devil May Cry 3 | CocoonFE launched the ISO with an Android `VIEW` file URI. Per-game detection worked in fork.3. |
| AzaharPlus | `io.github.lime3ds.android` | Kirby - Triple Deluxe | CocoonFE launched `EmulationActivity` with a `.3ds` file URI, confirmed again while Kirby was running on 2026-12-08. Fork.5 includes the detector; its menu match still needs checking. |
| Eden Nightly | `dev.eden.eden_emulator.nightly` | Super Mario 3D World + Bowser's Fury | CocoonFE launched `EmulationActivity` with a `.nsp` URI on 2026-12-08. The task used `android.nfc.action.TECH_DISCOVERED`, but its file URI still supports the pending detector. The visible game name is cleaned of the trailing title ID, version, and Base tags. |
| Eden Duo | `dev.igawa6.edenduo` | The Legend of Zelda: Breath of the Wild | CocoonFE launched `EmulationActivity` with a `.nsp` URI on 2026-12-08. The task used `android.nfc.action.TECH_DISCOVERED` and includes title ID, region, and version tags in the filename; the pending detector accepts it and trims those tags from the display name. |

The installed Eden Nightly and Eden Duo manifests both expose a `VIEW` entry point for `content://` game files. WatermelonDS exposes a `LAUNCH_ROM` activity and its source accepts intent data, `uri`, or `PATH`. Those paths still need a real game launch check on this Thor.

Source review confirms the important limit: [melonDS documents](https://github.com/rafaelvcaetano/melonDS-android#integration-with-third-party-frontends) its external `EmulatorActivity` ROM URI contract, but [internal launches pass a resolved Rom object directly](https://github.com/rafaelvcaetano/melonDS-android/pull/1648). Android task metadata can identify externally launched files; it may have no current game URI after an in-app library launch. ADB can validate the installed build, but should not be the first way to discover a documented launch contract.

## Conditional file-launch support in fork.5

These are package and file-format matches, not a claim that every emulator build or launch path has been tested. The installed packages from the user's Obtainium list are in **bold**.

| Family | Packages | Game-file formats |
|---|---|---|
| PS2 | **ARMSX2 Nightly**, ARMSX2, ARMSX3, NetherSX2 variants | ISO, CHD, CSO, BIN, CUE, ZSO, IMG, M3U |
| Switch | **Eden Nightly**, **Eden Duo**, Eden stable, Citron Neo | NSP, XCI, NSZ, XCZ |
| 3DS | **AzaharPlus**, Azahar, Citra | 3DS, CCI, CXI, CIA |
| DS | **WatermelonDS**, melonDS, melonDS Nightly | NDS, DSi, ZIP, 7z |
| PSP | PPSSPP, PPSSPP Gold | ISO, CSO, PBP, CHD |
| GameCube/Wii | Dolphin | ISO, RVZ, GCM, GCZ, CISO, WBFS, WIA, WAD, DOL, ELF |
| PS1 | DuckStation | ISO, CHD, CSO, BIN, CUE, ZSO, IMG, M3U, PBP |
| Dreamcast | Flycast | GDI, CDI, CHD, CUE, BIN, ZIP, 7z |
| N64 | Gopher64 | Z64, N64, V64, ZIP, 7z |
| Wii U | Cemu | WUD, WUX, WUA, RPX |
| Multi-system | RetroArch, RetroArch AArch64 | Common ROM/disc/archive extensions from the rows above |

The detector also reads legacy `uri` and `PATH` intent extras used by melonDS, `AutoStartFile` used by Dolphin, and `ROM` used by RetroArch, when no `Intent.data` is present. It only accepts a `content://` or `file://` URI with a matching extension. Existing ARMSX2 game-profile keys remain unchanged.

## Limits

- Launching a game inside an already-open emulator may keep its old task launch URI. For Eden, Azahar, and melonDS, the rule clears when their library activity replaces the emulation activity; a switch between games inside the same emulation activity can still retain the old URI. The menu shows the detected name so it can be checked; Thor-Control does not guess from a screenshot or game process memory.
- Importing a ROM, firmware, or archive could look like a game launch if the emulator uses the same file URI as its task intent. Use the app default if the shown name is wrong.
- **Vita3KPlus**, Winlator, DroidDeck, RPCSX, aPS3e, ScummVM, and other apps without a supported game-file URI still get app-wide settings. No per-title rule is claimed for them. The installed Vita3KPlus manifest exposes no `VIEW` file launch entry point.
- The new matches require an on-device build and test. Only ARMSX2 DMC3 has been verified in the installed module so far.

References: [melonDS frontend launch format](https://github.com/rafaelvcaetano/melonDS-android/blob/master/README.md#integration-with-third-party-frontends), [Azahar frontend URI example](https://github.com/azahar-emu/azahar/issues/736), [PPSSPP frontend integration](https://www.ppsspp.org/docs/reference/front-end-integration/), [Dolphin Android manifest](https://github.com/dolphin-emu/dolphin/blob/master/Source/Android/app/src/main/AndroidManifest.xml).
