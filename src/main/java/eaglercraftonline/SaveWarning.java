package eaglercraftonline;

import net.lax1dude.eaglercraft.EagRuntime;
import net.lax1dude.eaglercraft.sp.ipc.IPCPacket1CIssueDetected;
import net.lax1dude.eaglercraft.sp.server.EaglerIntegratedServerWorker;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

/**
 * When the browser refuses to store a file (usually a full disk) the world keeps
 * running, and everyone in it is told, once a minute, that it isn't being saved.
 */
public class SaveWarning {

	public static final int ISSUE_SAVE_FAILED = 0x65;

	private static boolean failed = false;
	private static boolean reported = false;
	private static long lastTold = -1L;

	/** Called where a file could not be stored */
	public static void failed() {
		failed = true;
		if (!reported && EaglerIntegratedServerWorker.getServer() != null) {
			// the client shows a screen about it after "Save and Quit"
			reported = true;
			EaglerIntegratedServerWorker.sendIPCPacket(new IPCPacket1CIssueDetected(ISSUE_SAVE_FAILED));
		}
	}

	/** A world is starting */
	public static void reset() {
		failed = false;
		reported = false;
		lastTold = -1L;
	}

	/** Every tick of the server */
	public static void tick(MinecraftServer server) {
		if (!failed) {
			return;
		}
		long now = EagRuntime.steadyTimeMillis();
		if (server.getPlayerList() == null || server.getPlayerList().getCurrentPlayerCount() == 0
				|| (lastTold != -1L && now - lastTold < 60000L)) {
			return;
		}
		lastTold = now;
		failed = false;
		TextComponentString text = new TextComponentString(
				"This world can't be saved: the browser's storage is full. Free some space on this device, then use Save and Quit.");
		text.getStyle().setColor(TextFormatting.RED);
		server.getPlayerList().sendChatMsg(text);
	}
}
