# Bugs

Format and rules: fixed only when repeated in a new build and gone.

```
B-001 | not planned | small
What happens: resource packs with OptiFine-format custom items (CIT) show the normal items.
How to make it happen: use a pack with assets/minecraft/optifine/cit.
Found in build: from the source, when the OptiFine code was taken out.
Real cause: his source used OptiFine's own classes for it. We don't use OptiFine code.
Fix, and commit: none planned; would need our own implementation. 1.14.4 doesn't have it either.
Tested again in build: -
```
```
B-002 | fixed | small
What happens: a crash trace shows numbers instead of Java names ("Could not load deobfuscator" in the console).
How to make it happen: any start of build 1 or 4, look at the console.
Found in build: 1
Real cause: classes.wasm-deobfuscator.wasm came from 1.8.8, which is on another TeaVM version.
Fix, and commit: the build takes it out of this TeaVM version's own jar.
Tested again in build: 27

B-003 | fixed | visual
What happens: "Import/Export" in Edit Profile does nothing.
How to make it happen: Edit Profile, click it.
Found in build: 1 (from the source: the screen is commented out)
Real cause: u2 has no import/export screen for profiles.
Fix, and commit: the screens from our 1.8.8 (own file type, no relays), and both links open them.
Tested again in build: 7 (exported, changed, imported back)

B-004 | fixed | can't join
What happens: Java servers were asked at ws://java://address, so they never answered.
How to make it happen: Multiplayer with a Top server, look at the console.
Found in build: 4
Real cause: AddressResolver didn't know java://.
Fix, and commit: java:// is kept as it is.
Tested again in build: 18, 19

B-005 | fixed | small
What happens: hosting a realm waited 5 seconds and always went through the region instead of straight to the hub.
How to make it happen: open a realm.
Found in build: 4 (1.8.8 has the same)
Real cause: Wispcraft's WebSocket wrapper never reports the hub's socket as open; our script used the wrapper.
Fix, and commit: our script keeps the browser's own WebSocket.
Tested again in build: 27

B-006 | fixed | small
What happens: "left the game" is shown twice when a guest is kicked, banned or leaves.
How to make it happen: kick a guest in Players & Bans.
Found in build: 4
Real cause: the closed channel reports the player gone a second time.
Fix, and commit: NetHandlerPlayServer.onDisconnect runs once.
Tested again in build: 27

B-007 | fixed | small
What happens: chat hover text is sent as a Java object's name instead of text, so other clients can't read it.
How to make it happen: a guest says something; look at the packet.
Found in build: 4
Real cause: Style's saving put the object into the JSON as it was.
Fix, and commit: saved as a text component.
Tested again in build: 27

B-008 | fixed | crash
What happens: a scoreboard with more than one line in a display slot would send the wrong packets to a joining player (or fail).
How to make it happen: from the source: sendScoreboard used the outer loop's number.
Found in build: from the source
Real cause: packets.get(i) instead of get(i1).
Fix, and commit: ServerConfigurationManager.
Tested again in build: 27

B-009 | fixed | mouse
What happens: a browser without mouse lock would open the pause menu again and again; a refused lock moved the camera with a free mouse.
How to make it happen: from the source.
Found in build: from the source
Real cause: the page script reported "not locked" and passed on movement.
Fix, and commit: platformInput.js from 1.14.4, plus asking again while the click still counts, and "Click to continue".
Tested again in build: 5 and 6 (mouse tests M1 to M7, M10)

B-010 | fixed | crash
What happens: when the browser takes the 3D context away the picture freezes.
How to make it happen: WEBGL_lose_context.
Found in build: from the source
Real cause: the game went on without drawing.
Fix, and commit: the world is saved and a screen says so, as 1.8.8 does. Crash screens got "Copy bug report".
Tested again in build: 5 (WEBGL_lose_context: message, world saved, mouse free, report kept)
```

B-011 | fixed | visual
What happens: the text in a book can't be seen, and the book has a black square around it.
How to make it happen: /give a book and quill, use it, type.
Found in build: 4
Real cause: split text was drawn with a colour that has no alpha; and alpha testing was still off after the HUD picture was drawn.
Fix, and commit: FontRenderer.drawSplitString adds the alpha; EntityRenderer turns alpha testing on again.
Tested again in build: 6 (typed in a book: text shows, no black square)

B-012 | fixed | input
What happens: right-clicking a command block does nothing in your own world with cheats on.
How to make it happen: creative, place a command block, right-click it.
Found in build: 4
Real cause: the client was never told its permission level when joining.
Fix, and commit: ServerConfigurationManager sends it on join, as the original does.
Tested again in build: 6 (screen opens and closes)

B-013 | fixed | mouse
What happens: F11 a second time does not always leave fullscreen. In fullscreen "Click to continue" and the crash screens can't be seen.
How to make it happen: F11, F11. / F11, then refuse the lock.
Found in build: 6
Real cause: the page script asked a media query instead of the page's own fullscreen state, and only the picture went fullscreen, not the box with the messages.
Fix, and commit: platformInput.js.
Tested again in build: 8 (F11 on and off, message box is inside the fullscreen part)

B-014 | fixed | memory
What happens: every time the main menu opens it makes two new picture buffers and never frees the old ones.
How to make it happen: open and close screens on the main menu many times, or resize the window.
Found in build: 6 (from the source)
Real cause: GuiMainMenu.initGui made new ones each time.
Fix, and commit: MenuPanorama makes them once.
Tested again in build: 27

B-015 | fixed | small
What happens: choosing another language changes nothing, the game stays English.
How to make it happen: Options, Language, click any language.
Found in build: 7
Real cause: u2 lists 75 languages but only has the English file, and the codes were written as in 1.8 (es_ES, 1.12 uses es_es).
Fix, and commit: the translations from our 1.8.8, only the lines that are the same in 1.12.2. New 1.12 things stay English.
Tested again in build: 8 (German, Arabic, kept after a reload)

B-016 | fixed | crash
What happens: importing a damaged profile backup crashes the game. Our 1.8.8 has the same code.
How to make it happen: Edit Profile, Import/Export, Import, choose a .epk that was cut off.
Found in build: 7
Real cause: the importer closes a reader that was never made.
Fix, and commit: ProfileImporter checks for it, so the "import failed" screen shows.
Tested again in build: 27

B-017 | fixed | small
What happens: links on Edit Profile, notifications and Options make no click sound, the log says "Unable to play unknown soundEvent".
How to make it happen: Edit Profile, Import/Export.
Found in build: 7
Real cause: they used the 1.8 name gui.button.press, 1.12 has ui.button.click.
Fix, and commit: the new name everywhere.
Tested again in build: 27

B-018 | fixed | worlds
What happens: a world can't be downloaded. Edit World only has "Open Folder", which does nothing.
How to make it happen: Singleplayer, choose a world, Edit.
Found in build: 8
Real cause: u2 has the converters but no button and no server side for them.
Fix, and commit: "Export EPK File" and "Convert to Vanilla" in Edit World. The EPK is marked as a 1.12.2 world so 1.8.8 doesn't open it by mistake.
Tested again in build: 11 (both files made; both open again)

B-019 | fixed | crash
What happens: importing a file without a world in it, or a damaged one, crashes the singleplayer server or leaves half a world in the storage.
How to make it happen: Create New World, import a .zip with only a text file.
Found in build: 8 (from the source)
Real cause: the converter reads the first name of an empty list; written files were never removed.
Fix, and commit: a clear error, and the files of a failed import are removed.
Tested again in build: 15 (clear error, nothing left behind)

B-020 | fixed | worlds
What happens: the same world can be open in two tabs, and both write to it.
How to make it happen: open a world, open the game in a second tab, open the same world.
Found in build: 8
Real cause: nothing checked for it.
Fix, and commit: the page holds a browser lock for the open world (also for deleting one). The second tab says "World already open".
Tested again in build: 10 (second tab refused)

B-021 | fixed | worlds
What happens: importing a world fails with "Accessed Items before Bootstrap!" when no world was opened before it (also in the u3 list: "crash with importing worlds").
How to make it happen: start the game, Singleplayer, export or import right away.
Found in build: 10
Real cause: the server worker loads the game's items only when a world starts.
Fix, and commit: the worker loads them before it converts anything.
Tested again in build: 11

B-022 | fixed | freeze
What happens: importing a zip that was cut off (world or resource pack) hangs for ever. A resource pack made by some zip programs only gets its first file.
How to make it happen: cut an exported world .zip in half, import it.
Found in build: 11
Real cause: the browser's zip reader answers 0 bytes at the end of a damaged file and the loops waited for more; the pack import closed the zip after a file with no size.
Fix, and commit: SafeZipInputStream, used by both imports.
Tested again in build: 15

B-023 | fixed | worlds
What happens: deleting a world also deletes every world whose folder name starts the same way ("New World" also takes "New World 2").
How to make it happen: make "w" and "w2", delete "w", open "w2".
Found in build: 11 (from the source)
Real cause: the page's folder listing compared only the start of the path, without the slash. For the same reason listing one folder without its subfolders gave nothing (vanilla export had no data and playerdata).
Fix, and commit: the slash is added in the page script and the in-memory storage. Our 1.8.8 and 1.14.4 have the same code.
Tested again in build: 15 (all 634 files of "w2" still there after deleting "w")

B-024 | fixed | small
What happens: no advancement can be earned, none are kept, and recipes don't unlock from them.
How to make it happen: get a crafting table, open Advancements.
Found in build: 11
Real cause: loading and saving were commented out in u2, together with the part that starts listening.
Fix, and commit: PlayerAdvancements reads and writes the original's file layout and starts the listeners.
Tested again in build: 15 and 16 (earned, kept after the game was killed)

B-025 | fixed | worlds
What happens: with a full disk a failed save counts as saved.
How to make it happen: fill the browser's storage.
Found in build: 11 (from the source)
Real cause: the page script answered before the browser had really stored the file.
Fix, and commit: it waits for the browser's "complete".
Tested again in build: 21

B-026 | fixed | input
What happens: the recipe book marks every recipe as impossible, and clicking one never fills the grid (u3 list: "Fixed recipe book").
How to make it happen: hold 10 logs, open the inventory and the recipe book.
Found in build: 15
Real cause: a loop with "k < k" never ran, so no ingredient was found; a list entry was removed by value instead of by position.
Fix, and commit: RecipeItemHelper.
Tested again in build: 16 (planks filled in and crafted)

B-027 | fixed | visual
What happens: banners and shields show red as blue and blue as red, depending on how many patterns they have; the pole is blue (u3 list: "Fixed banner colors").
How to make it happen: a blue banner with one pattern, a white one with a red and a blue stripe.
Found in build: 16
Real cause: red and blue were swapped after every pattern instead of once at the end.
Fix, and commit: LayeredColorMaskTexture.
Tested again in build: 18 (three banners and a shield)

B-028 | fixed | can't join
What happens: on a real Java server boats, TNT, polar bears, horses, llamas, end crystals, fishing hooks and potion clouds get wrong or no data (u3 list: "Fixed multiplayer boats, TNT, polar bears, horses, llama's and shields"). In your own world TNT with a long fuse disappears after 4 seconds.
How to make it happen: /summon tnt ~ ~ ~4 {Fuse:32000}, wait 7 seconds.
Found in build: 16
Real cause: 20 of the 115 hand-written data numbers were not the ones of 1.12.2, and two keys with the same number didn't count as equal, so the client missed every change.
Fix, and commit: all numbers checked against the class order; DataParameter compares by number.
Tested again in build: 18 and 19 (long-fuse TNT stays; boat, TNT, polar bear, horse, llama, slime and a blocking player from a Java 1.12.2 protocol server)

B-029 | fixed | visual
What happens: glowing entities have no outline.
How to make it happen: /summon cow ~ ~ ~4 {NoAI:1,Glowing:1}
Found in build: 16
Real cause: never made in u2, the original uses a post-processing shader.
Fix, and commit: GlowOutline draws it with two off-screen pictures.
Tested again in build: 18 (mobs, TNT, the player, a red team)

B-030 | fixed | can't join
What happens: a Java server with its own port, typed without java://, is joined on port 25565 instead.
How to make it happen: Direct Connect, host:25570.
Found in build: 18
Real cause: wispcraft.js kept only the host name when it fell back to Java.
Fix, and commit: it keeps the port.
Tested again in build: 19

B-031 | fixed | can't join
What happens: when a Java server stops or the connection breaks, the game goes on as if nothing happened, for ever.
How to make it happen: join a server, stop the server.
Found in build: 18
Real cause: wispcraft.js stopped reading without telling the game.
Fix, and commit: it closes the game's side too.
Tested again in build: 18 with the new page script ("Connection Lost" within 4 seconds)

B-032 | fixed | small
What happens: joining an offline server or one on another version says "Handshake timed out", "Connection Refused" or "Are you sure this is an eagler 1.12 server?".
How to make it happen: Direct Connect to a closed port.
Found in build: 18
Real cause: the messages are meant for Eaglercraft servers.
Fix, and commit: one clear message; a kick text from the server (such as "Outdated client") is shown as it is.
Tested again in build: 19

B-033 | fixed | worlds
What happens: with a full disk the singleplayer server crashes; the save routine could also delete both copies of level.dat.
How to make it happen: limit the browser's storage to 20 kB more than it uses, fly to new land.
Found in build: 19
Real cause: a failed write ended the server; the original's delete-and-rename isn't safe when writing fails.
Fix, and commit: level.dat and player files are replaced in one step, unsaved chunks are tried again, and a red chat line says that the world can't be saved.
Tested again in build: 21 and 22 (no crash, chat line, a screen after Save and Quit, the last good save opens)

B-034 | fixed | worlds
What happens: a world whose level.dat is damaged disappears from the list without a word.
How to make it happen: overwrite level.dat and level.dat_old with junk.
Found in build: 19
Real cause: the list skipped it.
Fix, and commit: the list names damaged worlds; their files are kept.
Tested again in build: 21

B-035 | fixed | worlds
What happens: in a browser that blocks storage worlds are only kept in memory, and nobody says so.
How to make it happen: block all site data for the page, open Singleplayer.
Found in build: 22
Real cause: the check was commented out in u2.
Fix, and commit: switched on again; a screen warns before the world list.
Tested again in build: 23 (screen shows before the world list)

B-036 | fixed | visual
What happens: at 320x240 the version text runs into "Current Account", and the Realms subtitle, the Controls labels and both resource pack lists are cut off.
How to make it happen: a 320x240 window.
Found in build: 23
Real cause: fixed widths.
Fix, and commit: shorter texts and narrower lists in small windows.
Tested again in build: 25

B-037 | fixed | mouse
What happens: in a browser that can't lock the mouse "Click to continue" stays for ever.
How to make it happen: delete Element.prototype.requestPointerLock before the page starts, open a world.
Found in build: 23
Real cause: the same text was used for "refused" and "not possible".
Fix, and commit: a text that says so and names browsers that work.
Tested again in build: 25

B-038 | fixed | crash
What happens: every reload of the page keeps the whole old game in memory; after a few reloads the tab runs out of memory and crashes.
How to make it happen: open a world, save and quit, reload; repeat 3 to 5 times.
Found in build: 25
Real cause: Chrome never lets go of a wasm call that waits for a promise (the wait for the next frame), also after its page is gone.
Fix, and commit: the waiting calls are ended when the page closes, without saving a crash report for it.
Tested again in build: 27

B-039 | fixed | small
What happens: half see-through parts of your own skin are missing in the world, Edit Profile shows them (u3 list: "transparent skins").
How to make it happen: add a skin with a half see-through hat, open a world, press F5.
Found in build: 27
Real cause: the game compared your skin with the wrong player ID in your own world, so it came back from the server, which only keeps on/off; and players were drawn without blending.
Fix, and commit: ServerSkinCache and ServerCapeCache use the ID from the login; RenderPlayer and TileEntitySkullRenderer blend as vanilla does.
Tested again in build: 28

B-040 | fixed | small
What happens: after one resource pack is added, a second one is ignored until the screen is opened again.
How to make it happen: Options, Resource Packs, add a pack, add another one.
Found in build: 28 (1.8.8's screen has the same code)
Real cause: after an import the screen made its buttons a second time without removing the first ones, so one click opened two file pickers and the chosen file belonged to the wrong one.
Fix, and commit: the old buttons are removed first.
Tested again in build: 29

B-041 | fixed | small
What happens: a broken resource pack (bad pack.mcmeta, or not a zip) is added without any message, never shows in the list, stays stored and fails again at every start.
How to make it happen: Options, Resource Packs, choose a text file named .zip.
Found in build: 29 (1.8.8 has the same code)
Real cause: the import never checked if the pack can be read.
Fix, and commit: it is checked right after the import, removed again if it can't be read, and the "import failed" screen shows.
Tested again in build: 30

B-042 | fixed | mouse
What happens: now and then the pause menu opens by itself after a dimension change.
How to make it happen: in creative, /setblock ~ ~1 ~ end_portal, again and again; about one in four trips.
Found in build: 30
Real cause: the browser's "mouse released" for the loading screen came after the game had asked for the mouse again; the game took it for Escape.
Fix, and commit: a release doesn't count while a new lock is asked for.
Tested again in build: 31

B-043 | not ours | crash (browser)
What happens: the tab crashed once while the game was starting ("Page crashed"). Seen 2 times in about 150 starts.
How to make it happen: not found yet; it was right after the browser had been killed on purpose.
Found in build: 31, Chrome for Testing 159
Real cause: a fault inside Chrome's own memory clean-up (segfault in chrome, not an error from the game).
Fix, and commit: nothing of ours to change so far; watched in the ten-starts test and the long test.
Tested again in build: -

B-044 | fixed | freeze
What happens: when the built-in server crashes in the second world (or later) since the page was opened, you stay in a dead world without any message.
How to make it happen: open a world, leave it, open it again, then make the server fail.
Found in build: 31 (1.8.8 has the same code)
Real cause: the connection object is used for every world, and its "already disconnected" mark was never taken off.
Fix, and commit: the mark is taken off when a world is opened.
Tested again in build: 33

B-045 | fixed | keyboard
What happens: when only the window's focus is lost and the mouse stays locked, a held key stays down and the player keeps walking.
How to make it happen: hold W, send the page a blur event. A normal tab switch also drops the mouse lock and was fine.
Found in build: 33
Real cause: the browser sends no "key up" to a page without focus, and only the list of key states was cleared, not the movement keys.
Fix, and commit: every held key is let go when the focus is lost.
Tested again in build: 34

B-046 | fixed | sound
What happens: a hidden tab keeps playing the sounds of a server or realm. Your own world pauses, so it was quiet.
How to make it happen: join a server, switch to another tab.
Found in build: 34 (from the source; 1.8.8 and 1.14.4 do the same)
Real cause: nothing turned the sound down when the tab is hidden.
Fix, and commit: all sound goes through one volume that is zero while the tab is hidden.
Tested again in build: 36

B-047 | fixed | small
What happens: a browser that is too old gets a text about flags and origin trials that no longer fits, or (without WebAssembly) hangs on the logo for ever.
How to make it happen: delete WebAssembly.Suspending, or window.WebAssembly, before the page starts.
Found in build: 37
Real cause: the old text, and no check before the loader starts.
Fix, and commit: a check that also runs in very old browsers, and one text that says which browser versions work.
Tested again in build: 38

B-048 | fixed | can't join
What happens: a debug world never opens, it stays on "Connecting" (u3 list: "Fixed debug worlds not loading").
How to make it happen: Create New World, More World Options, hold Shift and click World Type until Debug Mode, create.
Found in build: 38
Real cause: the world type's name has 22 letters, the join and respawn messages allowed 16. Java doesn't pack these messages in singleplayer.
Fix, and commit: up to 32 letters.
Tested again in build: 41

B-049 | fixed | lost world
What happens: a chunk (or the player's inventory) can be reset to new (u3 list: "possibly fixed chunk reset bug").
How to make it happen: let one read of the browser's storage fail while a chunk loads, then save.
Found in build: 38 (from the source; 1.8.8 and 1.14.4 have the same code)
Real cause: a failed read was treated as "this file does not exist", and every error while reading a chunk was hidden; both ended with a new chunk that was saved over the old one.
Fix, and commit: a failed read is tried again 5 times, then the game stops with the crash screen instead of overwriting; a chunk or player file that can't be read is logged and a copy is kept.
Tested again in build: 41

B-050 | fixed | small
What happens: F3 shows "1.12.2 (1.12/ Eaglercraft 1.12.2)", and the TPS box counts every chunk lookup as a chunk read (R: 175050 a second).
How to make it happen: open a world, press F3.
Found in build: 38
Real cause: old text; the counter was in the wrong place.
Fix, and commit: new text; only reads from storage count.
Tested again in build: 42

B-051 | fixed | crash
What happens: the tab's memory jumps by 1 to 3 GB and it can crash: after a few reloads in a long session, or after four crashes of the built-in server.
How to make it happen: long test, run 1 on build 49: the fourth reload after 45 minutes of playing. Or make the built-in server fail four times without reloading.
Found in build: 41, 49
Real cause: the compiler puts the setup of all classes into one function of 976 KB; it runs once for every page and every new server. Chrome recognizes the same module after a reload, counts on, and then optimizes that function, which takes gigabytes for that size.
Fix, and commit: every page load and every new server gets a module with a few random bytes in an ignored section, so Chrome starts counting at zero.
Tested again in build: 51 (eight server restarts: 1.2 to 1.7 GB, before that 3.6 GB at the fourth and a crash at the fifth)

B-052 | fixed | crash
What happens: with WebGL 1 (old devices) and Mipmap Levels above 0 the whole world is black (u3 list: "webgl1 crash with mipmaps").
How to make it happen: take away webgl2 from the page, set Mipmap Levels to 1, open a world.
Found in build: 42
Real cause: the block textures' smaller levels are drawn with framebuffers, WebGL 1 can't do that for a texture that isn't complete yet.
Fix, and commit: without WebGL 2 the smaller levels stay off.
Tested again in build: 43

B-053 | fixed | crash
What happens: on a computer that makes less than 50 FPS the tab's memory grows all the time (1.2 GB to 4.7 GB in half an hour) until the tab crashes; the page answers slower and slower.
How to make it happen: long test, first run on build 43: 15 minutes of travelling, then render distance 8 with Fancy graphics.
Found in build: 43 (1.8.8 and 1.14.4 have the same lines)
Real cause: the game waited only 20 ms for the browser's next frame and then drew without it. The browser keeps every frame it couldn't show yet; 1560 full pictures were found in memory.
Fix, and commit: the game waits for the browser (up to a second, hiding the tab ends the wait), and after a slow frame the browser's other work goes first; without VSync it does the same whenever the browser is behind.
Tested again in build: 49 (VSync on and off, render distance 8)

B-054 | fixed | lost world
What happens: the world server stops for up to 5 seconds at every autosave, longer the more you travel; it keeps every chunk ever visited in memory; closing the tab during that autosave can bring back an old copy of a chunk (u3 list: "chunk reset bug").
How to make it happen: travel for 15 minutes, look at the console: "Can't keep up! ... Running 5339ms behind" every 50 seconds.
Found in build: 43
Real cause: unloaded chunks were never taken off a second list, and the autosave writes everything on that list, old copies before newer ones, all in one tick.
Fix, and commit: there is only one list now; the autosave and the unloading store a few chunks per tick; a chunk that can't be stored stays loaded.
Tested again in build: 45

B-055 | fixed | lost items
What happens: a whole row of chunks is missing, from the ground to the horizon. Whoever walks into it sinks through the world.
How to make it happen: render distance 6, stand at x 14, walk to x 17, set render distance 8, go to x -120. The row at x -128 to -113 is not there.
Found in build: 53 (vanilla 1.12.2 has the same lines). In the long test on build 51 the player also "fell out of the world" once, right after render distance 4 to 8. That exact fall never came back in two hours of trying, so it may be this bug, but that is not proven.
Real cause: a new render distance counted the chunks from where the player stands, walking counts from where he was last noted (up to 8 blocks away). When a chunk border is between the two, one row is never loaded.
Fix, and commit: both count from the noted place. Twice a second the server also looks whether the chunks around every player are there, loads them if not and writes it to the log (ChunkWatch).
Tested again in build: 54 (the same steps, the row is there)

B-056 | fixed | crash
What happens: with the game paused (or in any menu over the world) on a computer with a slow graphics card, memory grows until the page stops answering and the tab crashes: 2700 frames and 4.2 GB after a few minutes.
How to make it happen: software graphics, render distance 8, Fancy, open a world, press Escape, wait.
Found in build: 54 (it was there before too)
Real cause: a paused game makes its frames quickly, but the graphics card still has to draw the whole world behind the menu. Nothing made the game wait for the card. B-053 only made it wait for the browser.
Fix, and commit: the game asks the graphics card how far it is, and never lets more than two frames wait.
Tested again in build: 55 (three minutes paused at render distance 8: flat at 0.6 GB; VSync off flat too)

B-057 | fixed | slow
What happens: a single player world keeps one processor core 100 % busy, also while the game is paused. Weak laptops get hot, and the game itself gets less of the processor.
How to make it happen: open any world, press Escape, look at the browser's task manager.
Found in build: 54 (it was there before too, in Peyton's code as well)
Real cause: the world server asked all the time whether it is time for the next tick yet.
Fix, and commit: it sleeps until the next tick is due; a message from the game wakes it up.
Tested again in build: 55 (7 % while playing, 0 % paused, 20 ticks a second)

B-058 | fixed | wrong
What happens: started from the launcher with a Java account, the player gets a random standard skin instead of his own.
How to make it happen: new browser profile, start the game in the launcher's frame with an account that has a skin, press Done on the first screen.
Found in build: 55
Real cause: the first screen opens before the skin arrives and remembers the old choice; Done puts that back. The arrow keys could also change the locked skin.
Fix, and commit: the screen follows the account while it is open, and a locked skin can't be changed there.
Tested again in build: 56

B-059 | fixed | wrong
What happens: "Close Realm" closes the realm and at once opens a new, public one. Everyone can then see and join the world.
How to make it happen: open a private realm, click the upper half of "Close Realm" (or double click it).
Found in build: 58 (every build with Realms; 1.8.8 has the same lines)
Real cause: after the click the screen shows other buttons, with "Public" where "Close Realm" was, and the click loop goes on with those (vanilla's loop does that too).
Fix, and commit: one click presses one button, and Private and Public wait 0.75 seconds after closing.
Tested again in build: 59 (single and double clicks at six spots, the realm just closes)

B-060 | fixed | login
What happens: about 1 in 8 joins to an online-mode Java server fail with "Failed to verify username!".
How to make it happen: sign in with a Java account and join the same online-mode server again and again.
Found in build: 59 (found in 1.8.8 first, same code)
Real cause: `wispcraft.js` made the server id with leading zeros, and lost a carry on negative numbers. Minecraft wants what `new BigInteger(hash).toString(16)` gives.
Fix, and commit: the change from 1.8.8 (958516b). 20,000 random hashes compared with Java's BigInteger.
Tested again in build: 60 (10 of 10 joins to an encrypted online-mode server)

B-061 | fixed | freeze
What happens: "Connecting to the server..." forever. It happens for every Java server and every realm, until the page is loaded again.
How to make it happen: join a server or open Multiplayer once, then let the relay restart (or lose the Wi-Fi for a moment), and join again.
Found in build: 60 (the other versions use the same wispcraft.js)
Real cause: when the relay's connection ends, wispcraft keeps the dead one ("MuxTaskEnded") for everything after. The error was never told to the game, so it waited.
Fix, and commit: it connects again and repeats the join, also when the browser says it is back online. If that fails too, the game gets an error and shows its message after 2 seconds (it waited 25 seconds for a connection that was closed before it opened).
Tested again in build: 63 (relay restarted while in the menu, joined again)

B-062 | fixed | text
What happens: "1 tries left" after two wrong passwords, and the hint on Players & Bans touches the headline under it.
Found in build: 60
Fix, and commit: "1 try left", the hint sits higher.
Tested again in build: 63

B-063 | fixed | wrong
What happens: after leaving a Java server or realm, the server keeps the player for up to 30 seconds. Joining again gives "... is already playing on this world!".
How to make it happen: join a realm as a guest, leave, join again within 15 seconds.
Found in build: 61 (the other versions use the same wispcraft.js)
Real cause: the library that talks to the relay never says that a connection inside it is over.
Fix, and commit: leaving a server closes the relay connection, the next join makes a new one.
Tested again in build: 63 (left and joined again three times, the host sees every leave at once)

B-064 | fixed | text
What happens: "Failed to connect to the server: undefined" when a server refuses the login with plain text or a translated line (white-list, ban, full server).
Found in build: 61 (same file in the other versions)
Real cause: only reasons with a "text" part were read.
Fix, and commit: plain text, lists and Minecraft's own disconnect lines are read too.
Tested again in build: 63 (plain text; the other kinds only in a small script)

B-065 | fixed | wrong
What happens: an unbanned player is banned again after the world is opened the next time.
How to make it happen: Realms > Players & Bans, ban someone, unban, save and quit, open the world and the realm again.
Found in build: 61 (1.8.8, 1.14.4 and 26.3 WASM have the same lines)
Real cause: TeaVM's `TreeSet.remove` always answers "nothing removed" (its `add` stores something else than `remove` looks for), so the change was never marked for saving.
Fix, and commit: ask with `contains` first.
Tested again in build: 63 (unban, save and quit, open again)

B-066 | fixed | wrong
What happens: "Done" covers Private, Public or "Players & Bans" on the Realms screen of the pause menu.
How to make it happen: 1920x1080, GUI scale 2 or 3, Escape, Realms.
Found in build: 64 (1.8.8, 1.14.4 and 26.3 WASM have the same lines)
Real cause: "Done" is placed at a quarter of the height plus 144, the other buttons around the middle. On more than 304 lines they meet.
Fix, and commit: never higher than under the last button.
Tested again in build: 65 (1920x1080 at GUI scale 1, 2 and 3)

B-067 | fixed | wrong
What happens: the mouse feels like it gets stuck while moving.
How to make it happen: turn slowly, or play at a high frame rate.
Found in build: 68 (1.8.8, 1.14.4 and 26.3 Rust had it too)
Real cause: movement was read as whole numbers, and what was below one step was thrown away every frame. The game also waited for the graphics card as soon as more than two frames were on their way, so frames came unevenly.
Fix, and commit: 9c6de1d. The rest is kept for the next frame (`PlatformInput.java`); the game only waits when the card is more than 100 ms behind (`platformInput.js`).
Tested again in build: 70 (200 moves of 0.4: 24.3 to 36.3 degrees; without raw movement 24.1 to 36.2; M1 to M13)

B-068 | fixed | wrong
Chromium tag missing: chat formats other than `<name> hi` and `name: hi`, singleplayer, and every game opened without a signed-in launcher account.
How to make it happen: a server with `name ➜ hi`, a colour on every letter or a nickname; or open the HTML by itself.
Real cause: the sender was only looked for before the first `:` or `>`, among tagged names; the page answered nothing without an account or a server.
Fix, and commit: 925d3e5. The sender is the first player of the tab list in the line, by a clickable name or by its words, with all colours removed (`ChromiumTag.sender`). The player's own name always has the logo, in the colour the account server gave last. The own name shows over the head in F5, and the tab list opens in singleplayer.
Tested again in build: 72 (without an account: seven formats, a stranger naming me and "joined the game" without logo, tab list, F5, none in the inventory; with one: realm with a friend, red and gray)

