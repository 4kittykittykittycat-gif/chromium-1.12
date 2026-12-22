package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.renderer.Tessellator;

/**
 * The Multiplayer screen's list: Top servers (picked by Eaglercraft Online; they can't be edited, moved or deleted)
 * above the player's own, each under a heading, as in 1.14.4. Rows 0 to getTopSize() - 1 are the Top servers.
 */
public class ServerSelectionList extends GuiListExtended {
	private static final int HEADING = 18;

	private final GuiMultiplayer owner;
	private final List<ServerListEntryNormal> serverListInternet = Lists.<ServerListEntryNormal>newArrayList();
	private final List<ServerListEntryNormal> topEntries = Lists.<ServerListEntryNormal>newArrayList();
	private ServerList topServers = null;
	private String topKey = "";
	private int selectedSlotIndex = -1;

	public ServerSelectionList(GuiMultiplayer ownerIn, Minecraft mcIn, int widthIn, int heightIn, int topIn,
			int bottomIn, int slotHeightIn) {
		super(mcIn, widthIn, heightIn, topIn, bottomIn, slotHeightIn);
		this.owner = ownerIn;
	}

	/** How many rows at the start of the list are Top servers. */
	public int getTopSize() {
		return this.topEntries.size();
	}

	/** Loads the Top servers once the site answers, and pings them. Returns true if the rows changed. */
	public boolean updateTopServers() {
		List<String[]> list = eaglercraftonline.EaglercraftOnlineNet.topServers();
		StringBuilder k = new StringBuilder();
		for (String[] t : list) {
			k.append(t[0]).append('\n').append(t[1]).append('\n');
		}
		boolean changed = !k.toString().equals(this.topKey);
		if (changed) {
			this.topKey = k.toString();
			int before = this.topEntries.size();
			this.topEntries.clear();
			this.topServers = ServerList.createTopServers(this.mc, list);
			for (int i = 0; i < this.topServers.countServers(); ++i) {
				this.topEntries.add(new ServerListEntryNormal(this.owner, this.topServers.getServerData(i)));
			}
			this.setHasListHeader(!this.topEntries.isEmpty(), HEADING);
			this.selectedSlotIndex = this.selectedSlotIndex >= before
					? this.selectedSlotIndex + this.topEntries.size() - before
					: -1;
		}
		if (this.topServers != null) {
			this.topServers.updateServerPing();
		}
		return changed;
	}

	/** Room for "Your servers" above the first own row (or under the last Top server when there are none). */
	protected int rowShift(int i) {
		if (this.topEntries.isEmpty() || i < this.topEntries.size()) {
			return 0;
		}
		return HEADING + (this.serverListInternet.isEmpty() ? 14 : 0);
	}

	protected void drawListHeader(int insideLeft, int insideTop, Tessellator tessellatorIn) {
		this.heading(insideLeft, insideTop, "Top servers", 0xFFC54A, "Picked by Eaglercraft Online");
		int y = insideTop + this.headerPadding + this.topEntries.size() * this.slotHeight;
		this.heading(insideLeft, y, "Your servers", 0xFFFFFF, "");
		if (this.serverListInternet.isEmpty()) {
			this.owner.drawString(this.mc.fontRendererObj, "Servers you add show up here.", insideLeft, y + 16, 0xA0A0A0);
		}
	}

	private void heading(int x, int y, String title, int color, String right) {
		int end = x + this.getListWidth() - 4;
		int ty = y + 4;
		this.owner.drawString(this.mc.fontRendererObj, title, x, ty, color);
		if (!right.isEmpty()) {
			end -= this.mc.fontRendererObj.getStringWidth(right);
			this.owner.drawString(this.mc.fontRendererObj, right, end, ty, 0xA0A0A0);
			end -= 5;
		}
		Gui.drawRect(x + this.mc.fontRendererObj.getStringWidth(title) + 5, ty + 4, end, ty + 5, 0x60FFFFFF);
	}

	/**
	 * Gets the IGuiListEntry object for the given index
	 */
	public GuiListExtended.IGuiListEntry getListEntry(int index) {
		int top = this.topEntries.size();
		return index < top ? this.topEntries.get(index) : this.serverListInternet.get(index - top);
	}

	protected int getSize() {
		return this.topEntries.size() + this.serverListInternet.size();
	}

	public void setSelectedSlotIndex(int selectedSlotIndexIn) {
		this.selectedSlotIndex = selectedSlotIndexIn;
	}

	/**
	 * Returns true if the element passed in is currently selected
	 */
	protected boolean isSelected(int slotIndex) {
		return slotIndex == this.selectedSlotIndex;
	}

	public int getSelected() {
		return this.selectedSlotIndex;
	}

	public void updateOnlineServers(ServerList p_148195_1_) {
		this.serverListInternet.clear();

		for (int i = 0; i < p_148195_1_.countServers(); ++i) {
			this.serverListInternet.add(new ServerListEntryNormal(this.owner, p_148195_1_.getServerData(i)));
		}
	}

	protected int getScrollBarX() {
		return super.getScrollBarX() + 30;
	}

	/**
	 * Gets the width of the list
	 */
	public int getListWidth() {
		return super.getListWidth() + 85;
	}
}
