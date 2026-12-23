package eaglercraftonline;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.event.ClickEvent;

/**
 * Chromium tag: the Chromium logo in front of the names of people who play on Chromium Client, in the tab list, in chat
 * and over heads. Same look and same server side as 26.2 Premade Fabric (Chromium Social). Who is on this server comes
 * from the page (eaglercraft-online-net.js, __eaglercraftOnlineTag). Red logo: owner, pink: media, gray: everyone else.
 * The player's own name always has the logo, also in singleplayer and without an account.
 */
public final class ChromiumTag {
	/** Private characters the font draws as the logo (textures/font/chromium_logo.png). */
	public static final char OWNER = '\uEBC0', MEDIA = '\uEBC1', PLAYER = '\uEBC2';
	private static final Map<String, Character> here = new HashMap<>();
	private static String last = "";
	private static int ticks = 0;

	private ChromiumTag() {
	}

	public static boolean isLogo(char c) {
		return c >= OWNER && c <= PLAYER;
	}

	/** Every client tick; asks the page once a second (the page itself asks the server every 30 seconds). */
	public static void tick() {
		if (++ticks % 20 != 0) return;
		String r = EaglercraftOnlineNet.call("__eaglercraftOnlineTag", server() + "\t" + myName());
		if (r == null) r = "";
		if (r.equals(last)) return;
		last = r;
		here.clear();
		for (String line : r.split("\n")) {
			int i = line.indexOf(':');
			if (i <= 0) continue;
			String kind = line.substring(i + 1);
			here.put(line.substring(0, i), "owner".equals(kind) ? OWNER : "media".equals(kind) ? MEDIA : PLAYER);
		}
	}

	private static String server() {
		if (RealmHost.isHosting()) return RealmHost.getCode().isEmpty() ? "" : RealmHost.joinAddress(RealmHost.getCode());
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.world == null || mc.player == null || mc.isSingleplayer()) return "";
		ServerData d = mc.getCurrentServerData();
		return d == null || d.serverIP == null ? "" : d.serverIP;
	}

	private static String myName() {
		Minecraft mc = Minecraft.getMinecraft();
		return mc.player == null ? "" : mc.player.getName();
	}

	private static Character logo(String name) {
		return name == null || here.isEmpty() ? null : here.get(name.toLowerCase(Locale.ROOT));
	}

	/** Logo and a space for this player, or "" (put it before the name; it resets the text style). */
	public static String prefix(String name) {
		Character c = logo(name);
		return c == null ? "" : "\u00a7f" + c + "\u00a7r ";
	}

	/** The logo for a tab list entry: by the player's name, or in a list a server makes up by a name in what it shows. */
	public static String tabPrefix(String name, String shown) {
		String p = prefix(name);
		if (!p.isEmpty() || here.isEmpty() || shown == null) return p;
		String said = plain(shown);
		for (int i = 0, start = -1; i <= said.length(); ++i) {
			if (i < said.length() && isWord(said.charAt(i))) {
				if (start < 0) start = i;
			} else if (start >= 0) {
				p = prefix(said.substring(start, i));
				if (!p.isEmpty()) return p;
				start = -1;
			}
		}
		return "";
	}

	/** Set while a menu draws the player (the inventory): the name shows over the head only in the world. */
	public static boolean inMenu = false;

	/** The player's own name over their head while they look at themselves (F5). */
	public static boolean showsOwn(Entity e) {
		Minecraft mc = Minecraft.getMinecraft();
		return !inMenu && e == mc.player && mc.gameSettings.thirdPersonView > 0 && !mc.player.isSpectator();
	}

	/** Chat formats are long, but the sender is never further in than this. */
	private static final int SEARCHED = 160;
	/** How near after the sender's name the end of the "who" part is, past a level or a title. */
	private static final int NEAR = 40;
	/** The first word after a name in news about a player ("maz_35 joined the game"), which isn't chat. */
	private static final Set<String> NEWS = new HashSet<>(Arrays.asList("joined", "left", "quit", "was", "died", "has",
			"made", "completed", "reached", "fell", "drowned", "burned", "blew", "hit", "tried", "went", "walked",
			"suffocated", "starved", "froze", "withered", "discovered", "experienced", "didn't", "connected",
			"disconnected", "logged", "voted", "earned", "unlocked"));
	private static final Set<String> MESSAGE = new HashSet<>(
			Arrays.asList("tell", "msg", "w", "m", "whisper", "message", "pm", "dm", "t"));

	private static boolean isWord(char c) {
		return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '_';
	}

	private static boolean isName(String s) {
		if (s.length() < 2 || s.length() > 16) return false;
		for (int i = 0; i < s.length(); ++i) {
			if (!isWord(s.charAt(i))) return false;
		}
		return true;
	}

	/** Without colour codes. */
	private static String plain(String s) {
		if (s.indexOf('\u00a7') < 0) return s;
		StringBuilder b = new StringBuilder(s.length());
		for (int i = 0; i < s.length(); ++i) {
			if (s.charAt(i) == '\u00a7') ++i;
			else b.append(s.charAt(i));
		}
		return b.toString();
	}

	/** Whether a sign that ends a sender's name is there: a colon, a bracket, or any arrow or pointer. */
	private static boolean ends(String s, int from, int to) {
		for (int i = from; i < to; ++i) {
			char c = s.charAt(i);
			if (c == ':' || c == '>' || c == '\u00bb' || c == '\u203a' || c >= '\u2190' && c <= '\u21ff'
					|| c >= '\u2794' && c <= '\u27be' || c >= '\u25b6' && c <= '\u25ba') return true;
		}
		return false;
	}

	/** Whether the name there is who sent the line: after the end of somebody else's name, only one with an end too. */
	private static boolean isSender(String s, int start, int end) {
		if (start >= s.length()) return false;
		if (ends(s, end, Math.min(s.length(), end + NEAR))) return true;
		if (ends(s, 0, start)) return false;
		if (end >= s.length() || s.charAt(end) != ' ') return true;
		int i = end + 1;
		while (i < s.length() && (Character.isLetter(s.charAt(i)) || s.charAt(i) == '\'')) ++i;
		return !NEWS.contains(s.substring(end + 1, i).toLowerCase(Locale.ROOT));
	}

	/** The player's name a piece of a line carries: its "/msg name" click, or what Shift-click types. */
	private static String marked(Style style) {
		ClickEvent click = style.getClickEvent();
		if (click != null && click.getValue() != null && (click.getAction() == ClickEvent.Action.SUGGEST_COMMAND
				|| click.getAction() == ClickEvent.Action.RUN_COMMAND)) {
			String[] w = click.getValue().trim().split("\\s+");
			if (w.length > 1 && MESSAGE.contains((w[0].startsWith("/") ? w[0].substring(1) : w[0]).toLowerCase(Locale.ROOT))
					&& isName(w[1])) return w[1];
		}
		String insertion = style.getInsertion();
		return insertion != null && isName(insertion) ? insertion : null;
	}

	/** Lower-case names of the players in the tab list, and everyone with a logo. */
	private static Set<String> online() {
		Set<String> r = new HashSet<>(here.keySet());
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.player != null && mc.player.connection != null) {
			for (NetworkPlayerInfo i : mc.player.connection.getPlayerInfoMap()) {
				if (i.getGameProfile().getName() != null) r.add(i.getGameProfile().getName().toLowerCase(Locale.ROOT));
			}
		}
		return r;
	}

	/** Who sent a chat line, whatever ranks, arrows and colours are around the name, or null if it isn't chat. */
	static String sender(ITextComponent line, Set<String> online) {
		if (line instanceof TextComponentTranslation) {
			String key = ((TextComponentTranslation) line).getKey();
			if (!key.startsWith("chat.type.text") && !key.equals("chat.type.announcement") && !key.equals("chat.type.emote")
					&& !key.equals("commands.message.display.incoming")) return null;
		}
		StringBuilder all = new StringBuilder();
		String mark = null;
		int from = 0, to = 0;
		for (ITextComponent part : line) {
			String t = plain(part.getUnformattedComponentText());
			int at = all.length();
			all.append(t);
			if (mark == null && !t.trim().isEmpty()) {
				String m = marked(part.getStyle());
				if (m != null && online.contains(m.toLowerCase(Locale.ROOT))) {
					mark = m;
					from = at;
					to = all.length();
				}
			}
		}
		String said = all.length() > SEARCHED ? all.substring(0, SEARCHED) : all.toString();
		if (said.startsWith("You whisper")) return null;
		for (int i = 0, start = -1; i <= said.length(); ++i) {
			if (i < said.length() && isWord(said.charAt(i))) {
				if (start < 0) start = i;
			} else if (start >= 0) {
				if (mark != null && from <= start) break;
				String word = said.substring(start, i);
				if (isName(word) && online.contains(word.toLowerCase(Locale.ROOT))) return isSender(said, start, i) ? word : null;
				start = -1;
			}
		}
		return mark != null && isSender(said, from, Math.min(to, said.length())) ? mark : null;
	}

	/** Takes the logo characters out of text from other people, so nobody can fake a tag by typing them. */
	private static String clean(String s) {
		StringBuilder b = new StringBuilder(s.length());
		for (int i = 0; i < s.length(); ++i) {
			if (!isLogo(s.charAt(i))) b.append(s.charAt(i));
		}
		return b.toString();
	}

	private static boolean hasLogo(String s) {
		for (int i = 0; i < s.length(); ++i) {
			if (isLogo(s.charAt(i))) return true;
		}
		return false;
	}

	/** A chat line from the server, with the sender's logo in front when they play on Chromium Client. */
	public static ITextComponent chat(ITextComponent c) {
		if (c == null || here.isEmpty()) return c;
		try {
			String text = c.getUnformattedText();
			if (hasLogo(text)) c = new TextComponentString(clean(c.getFormattedText()));
			Character l = logo(sender(c, online()));
			if (l == null) return c;
			return new TextComponentString("").appendSibling(new TextComponentString(String.valueOf(l.charValue()))).appendText(" ").appendSibling(c);
		} catch (Throwable t) {
			return c;
		}
	}
}
