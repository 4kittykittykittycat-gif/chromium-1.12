package eaglercraftonline;

import net.lax1dude.eaglercraft.minecraft.GuiScreenGenericErrorMessage;
import net.lax1dude.eaglercraft.sp.SingleplayerServerController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

/**
 * A world can only be open in one tab. Two servers writing the same files would break it, so
 * the page keeps a browser lock for the open world (it goes away by itself when the tab closes
 * or crashes).
 */
public class WorldLock extends GuiScreen {

	private static boolean held = false;

	private final GuiScreen parent;
	private final Runnable action;
	private final String folder;
	private boolean asked = false;

	private WorldLock(GuiScreen parent, String folder, Runnable action) {
		this.parent = parent;
		this.folder = folder;
		this.action = action;
	}

	/** Runs the action once no other tab uses this world, or says that one does */
	public static void run(GuiScreen parent, String folder, Runnable action) {
		Minecraft.getMinecraft().displayGuiScreen(new WorldLock(parent, folder, action));
	}

	/** Every tick: lets go of the world once the server is done with it */
	public static void tick() {
		if (held && SingleplayerServerController.isWorldNotLoaded()) {
			held = false;
			EaglercraftOnlineNet.call("__eaglercraftOnlineWorldUnlock", "");
		}
	}

	public void updateScreen() {
		if (!asked) {
			asked = true;
			EaglercraftOnlineNet.call("__eaglercraftOnlineWorldLock", folder);
		}
		String state = EaglercraftOnlineNet.call("__eaglercraftOnlineWorldLockState", "");
		if ("wait".equals(state)) {
			return;
		}
		if ("busy".equals(state)) {
			this.mc.displayGuiScreen(new GuiScreenGenericErrorMessage("World already open",
					"This world is open in another tab or window. Close it there first.", parent));
			return;
		}
		held = true;
		action.run();
	}

	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		this.drawBackground(0);
		this.drawCenteredString(this.fontRendererObj, I18n.format("menu.loadingLevel"), this.width / 2,
				this.height / 2 - 50, 16777215);
		super.drawScreen(mouseX, mouseY, partialTicks);
	}

	protected void keyTyped(char typedChar, int keyCode) {
	}

	public boolean canCloseGui() {
		return false;
	}
}
