# Progress: Eaglercraft Online 1.12.2

Plan, in order:
1. PeytonPlayz585's u2 WASM-GC build compiling on Actions, code unchanged.
2. Test it, log what is already broken in `BUGS.md`.
3. Make, save, reopen a world. Keep the storage names of the build that is on the site.
4. Mouse lock and input (Common-Bugs 1 and 2).
5. Servers through our Wisp. 6. Realms, logins, tag, Regions, Top servers. 7. Bug list, then the long test twice.

Milestones: 1 compiles - yes; 2 menu - yes (build 1); 3 world - yes (build 1); 4 online - yes (build 19: Java 1.12.2 protocol server and a hosted realm, both through a local Wisp); 5 ours, everything tested - no.

Next: M9, M11, M12 scaling, storage full/blocked, broken world, background tab, sound, joining a realm by code, tag over heads, 320x240, debug world, memory, then the long test twice.

How it is built: `src/` is his layout. `wasm_gc_teavm/` is the only target. Packing plugin (`gradle/local-libs`), loader and closure compiler are
from our 1.8.8. TeaVM is his version (0.11.0-EAGLER-R1); 1.8.8 is on 0.12.1-EAGLER-R3.
Not verified: `classes.wasm-deobfuscator.wasm` is 1.8.8's (another TeaVM version), so crash traces may not read as Java names.
