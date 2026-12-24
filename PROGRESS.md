# Progress: Eaglercraft Online 1.12.2

Plan, in order:
1. PeytonPlayz585's u2 WASM-GC build compiling on Actions, code unchanged.
2. Test it, log what is already broken in `BUGS.md`.
3. Make, save, reopen a world. Keep the storage names of the build that is on the site.
4. Mouse lock and input (Common-Bugs 1 and 2).
5. Servers through our Wisp. 6. Realms, logins, tag, Regions, Top servers. 7. Bug list, then the long test twice.

Milestones: 1 compiles - yes; 2 menu - yes (build 1); 3 world - yes (build 1); 4 online - yes (build 19: Java 1.12.2 protocol server and a hosted realm, both through a local Wisp); 5 ours, everything tested - yes (build 59).

State at build 65: the whole list below was run on the finished HTML of build 65, with pretend accounts and servers only.
- Starts: new profile, old saved settings, damaged settings file, no mouse lock at all: 0 page errors each.
- Sign-in: code, name, skin, still signed in after reopening, "doesn't own Minecraft" and "child account": passed.
- Online-mode server: 10 of 10 (same key, encrypted, chat, leave), kick reason shown.
- Realms: login needed first, /register, /login, three wrong tries, the host's name, kick, ban, unban, close (old code refused), public, Secure Mode off: passed.
- Tag: chat, tab list and over heads; the code of a private realm is never sent.
- Resource pack: imported, used, still there after reopening the page. Mouse tests M1-M8, M10, M12, M13: passed (M9 with the kick; M11 no mouse lock: starts).
- Long test: 56.7 minutes, no crash, 0 errors, memory level; world opened again 5 times with nothing missing.

Build 70 (GitHub counts every run; build 68 is the "build 65" of the list above): slow mouse movement and even frames (B-067). M1 to M13 passed. The rest was not repeated.
Build 72: the Chromium tag works with any chat formatting, in singleplayer and without an account (B-068). Only that was tested.

State at build 59: every bug in `BUGS.md` is fixed and tested again, except B-001 ("not planned") and B-043 ("not ours"). Secure Mode, the launcher's account link and the realm list were checked once more. The long test passed twice in a row on build 59 (21 of 21 checks each, no errors, no frame over 0.7 seconds; memory 0.65 to 0.95 GB in a world, once 1.74 GB for a moment right after switching to Fancy and render distance 8 in run 2, back at 0.9 GB in the next reading).

Tested only by maz_35: Microsoft sign-in, a real online-mode server, real FPS, how the sound is, a real mouse at 125% and 150%.

How it is built: `src/` is his layout. `wasm_gc_teavm/` is the only target. Packing plugin (`gradle/local-libs`), loader and closure compiler are
from our 1.8.8. TeaVM is his version (0.11.0-EAGLER-R1); 1.8.8 is on 0.12.1-EAGLER-R3.
Crash traces read as Java names since build 27 (B-002).
