package eaglercraftonline;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Looks twice a second whether the ground under every player is really there. Missing chunks get loaded again, and
 * everything unusual is written to the log.
 */
public class ChunkWatch {

	private static final Logger logger = LogManager.getLogger("ChunkWatch");
	private static int ticks = 0;
	private static int reports = 0;

	public static void tick(MinecraftServer server) {
		if (++ticks % 10 != 0 || server.getPlayerList() == null) {
			return;
		}
		for (EntityPlayerMP player : server.getPlayerList().getPlayerList()) {
			if (!(player.world instanceof WorldServer)) {
				continue;
			}
			WorldServer world = (WorldServer) player.world;
			if (world.getPlayerChunkMap().addMissingChunks(player)) {
				++reports;
				logger.error("A chunk around the player at {}, {} was missing, it is loaded now", (int) player.posX, (int) player.posZ);
			}
			int cx = (int) Math.floor(player.posX / 16.0D);
			int cz = (int) Math.floor(player.posZ / 16.0D);
			for (int x = cx - 1; x <= cx + 1; ++x) {
				for (int z = cz - 1; z <= cz + 1; ++z) {
					Chunk loaded = world.getChunkProvider().peekChunk(x, z);
					PlayerChunkMapEntry entry = world.getPlayerChunkMap().getEntry(x, z);
					Chunk watched = entry == null ? null : entry.getChunk();
					boolean wrong = entry != null && watched != null && loaded != watched;
					boolean empty = world.provider.getDimensionType().getId() == 0 && loaded != null && sections(loaded) == 0;
					if (reports <= 40 && (wrong || empty || (player.posY < -5.0D && x == cx && z == cz))) {
						++reports;
						logger.error("Chunk {}, {} in dimension {}: loaded {}, watched {}, sections {}/{}, y {}, sent {}, dropped {}",
								x, z, world.provider.getDimensionType().getId(), loaded != null,
								watched == null ? "none" : (watched == loaded ? "same" : "OTHER"),
								loaded == null ? -1 : sections(loaded), watched == null ? -1 : sections(watched), (int) player.posY,
								entry != null && entry.isSentToPlayers(), loaded != null && loaded.unloaded);
					}
				}
			}
		}
	}

	private static int sections(Chunk chunk) {
		int n = 0;
		for (ExtendedBlockStorage storage : chunk.getBlockStorageArray()) {
			if (storage != null && !storage.isEmpty()) {
				++n;
			}
		}
		return n;
	}
}
