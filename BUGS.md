# Bugs

Format and rules: fixed only when repeated in a new build and gone.

```
B-001 | open | small
What happens: resource packs with OptiFine-format custom items (CIT) show the normal items.
How to make it happen: use a pack with assets/minecraft/optifine/cit.
Found in build: from the source, when the OptiFine code was taken out.
Real cause: his source used OptiFine's own classes for it. We don't use OptiFine code.
Fix, and commit: none planned; would need our own implementation. 1.14.4 doesn't have it either.
Tested again in build:
```
```
B-002 | open | small
What happens: a crash trace shows numbers instead of Java names ("Could not load deobfuscator" in the console).
How to make it happen: any start of build 1 or 4, look at the console.
Found in build: 1
Real cause: classes.wasm-deobfuscator.wasm came from 1.8.8, which is on another TeaVM version.
Fix, and commit: the build takes it out of this TeaVM version's own jar.
Tested again in build:

B-003 | open | visual
What happens: "Import/Export" in Edit Profile does nothing.
How to make it happen: Edit Profile, click it.
Found in build: 1 (from the source: the screen is commented out)
Real cause: u2 has no import/export screen for profiles.
Fix, and commit:
Tested again in build:

B-004 | open | can't join
What happens: Java servers were asked at ws://java://address, so they never answered.
How to make it happen: Multiplayer with a Top server, look at the console.
Found in build: 4
Real cause: AddressResolver didn't know java://.
Fix, and commit: java:// is kept as it is.
Tested again in build:

B-005 | open | small
What happens: hosting a realm waited 5 seconds and always went through the region instead of straight to the hub.
How to make it happen: open a realm.
Found in build: 4 (1.8.8 has the same)
Real cause: Wispcraft's WebSocket wrapper never reports the hub's socket as open; our script used the wrapper.
Fix, and commit: our script keeps the browser's own WebSocket.
Tested again in build:

B-006 | open | small
What happens: "left the game" is shown twice when a guest is kicked, banned or leaves.
How to make it happen: kick a guest in Players & Bans.
Found in build: 4
Real cause: the closed channel reports the player gone a second time.
Fix, and commit: NetHandlerPlayServer.onDisconnect runs once.
Tested again in build:

B-007 | open | small
What happens: chat hover text is sent as a Java object's name instead of text, so other clients can't read it.
How to make it happen: a guest says something; look at the packet.
Found in build: 4
Real cause: Style's saving put the object into the JSON as it was.
Fix, and commit: saved as a text component.
Tested again in build:

B-008 | open | crash
What happens: a scoreboard with more than one line in a display slot would send the wrong packets to a joining player (or fail).
How to make it happen: from the source: sendScoreboard used the outer loop's number.
Found in build: from the source
Real cause: packets.get(i) instead of get(i1).
Fix, and commit: ServerConfigurationManager.
Tested again in build:

B-009 | open | mouse
What happens: a browser without mouse lock would open the pause menu again and again; a refused lock moved the camera with a free mouse.
How to make it happen: from the source.
Found in build: from the source
Real cause: the page script reported "not locked" and passed on movement.
Fix, and commit: platformInput.js from 1.14.4, plus asking again while the click still counts, and "Click to continue".
Tested again in build:

B-010 | open | crash
What happens: when the browser takes the 3D context away the picture freezes.
How to make it happen: WEBGL_lose_context.
Found in build: from the source
Real cause: the game went on without drawing.
Fix, and commit: the world is saved and a screen says so, as 1.8.8 does. Crash screens got "Copy bug report".
Tested again in build:
```

B-011 | open | visual
What happens: the text in a book can't be seen, and the book has a black square around it.
How to make it happen: /give a book and quill, use it, type.
Found in build: 4
Real cause: split text was drawn with a colour that has no alpha; and alpha testing was still off after the HUD picture was drawn.
Fix, and commit: FontRenderer.drawSplitString adds the alpha; EntityRenderer turns alpha testing on again.
Tested again in build:

B-012 | open | input
What happens: right-clicking a command block does nothing in your own world with cheats on.
How to make it happen: creative, place a command block, right-click it.
Found in build: 4
Real cause: the client was never told its permission level when joining.
Fix, and commit: ServerConfigurationManager sends it on join, as the original does.
Tested again in build:
