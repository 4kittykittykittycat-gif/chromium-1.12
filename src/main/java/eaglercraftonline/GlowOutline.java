package eaglercraftonline;

import java.util.List;

import net.lax1dude.eaglercraft.opengl.GameOverlayFramebuffer;
import net.lax1dude.eaglercraft.opengl.GlStateManager;
import net.lax1dude.eaglercraft.opengl.RealOpenGLEnums;
import net.lax1dude.eaglercraft.opengl.WorldRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;

/**
 * The outline of glowing entities. The original uses a post-processing shader; here
 * the entities are drawn in one colour into their own picture, that picture is drawn
 * eight times with a small offset, the middle is cut out, and the rest goes on screen.
 */
public class GlowOutline {

	private static final GameOverlayFramebuffer shapes = new GameOverlayFramebuffer(false);
	private static final GameOverlayFramebuffer edges = new GameOverlayFramebuffer(false);
	private static boolean ready = false;

	/** The colour of the entity being drawn (its team's, or white) */
	public static void begin(int color) {
		GlStateManager.enableShaderBlendAdd();
		GlStateManager.setShaderBlendSrc(0.0F, 0.0F, 0.0F, 1.0F);
		GlStateManager.setShaderBlendAdd((float) (color >> 16 & 255) / 255.0F, (float) (color >> 8 & 255) / 255.0F,
				(float) (color & 255) / 255.0F, 0.0F);
	}

	public static void end() {
		GlStateManager.disableShaderBlendAdd();
	}

	/** While the world is being drawn: the shapes only */
	public static void renderShapes(Minecraft mc, RenderManager manager, List<Entity> entities, float partialTicks) {
		shapes.beginRender(mc.displayWidth, mc.displayHeight);
		GlStateManager.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
		GlStateManager.clear(RealOpenGLEnums.GL_COLOR_BUFFER_BIT);
		GlStateManager.disableFog();
		GlStateManager.disableBlend();
		manager.setRenderOutlines(true);
		try {
			for (int i = 0, l = entities.size(); i < l; ++i) {
				manager.renderEntityStatic(entities.get(i), partialTicks, false);
			}
		} finally {
			end();
			manager.setRenderOutlines(false);
			shapes.endRender();
		}
		GlStateManager.disableBlend();
		GlStateManager.enableAlpha();
		GlStateManager.depthMask(true);
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		ready = true;
	}

	/** After the world is done: the outline over the picture */
	public static void renderOutline(Minecraft mc) {
		if (!ready) {
			return;
		}
		ready = false;

		GlStateManager.matrixMode(RealOpenGLEnums.GL_PROJECTION);
		GlStateManager.pushMatrix();
		GlStateManager.loadIdentity();
		GlStateManager.ortho(0.0D, 1.0D, 0.0D, 1.0D, -1.0D, 1.0D);
		GlStateManager.matrixMode(RealOpenGLEnums.GL_MODELVIEW);
		GlStateManager.pushMatrix();
		GlStateManager.loadIdentity();
		GlStateManager.disableDepth();
		GlStateManager.depthMask(false);
		GlStateManager.disableAlpha();
		GlStateManager.disableLighting();
		GlStateManager.disableFog();
		GlStateManager.disableCull();
		GlStateManager.enableTexture2D();
		GlStateManager.enableBlend();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

		int size = Math.max(1, mc.displayHeight / 400);
		float dx = (float) size / (float) mc.displayWidth;
		float dy = (float) size / (float) mc.displayHeight;

		edges.beginRender(mc.displayWidth, mc.displayHeight);
		GlStateManager.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
		GlStateManager.clear(RealOpenGLEnums.GL_COLOR_BUFFER_BIT);
		GlStateManager.bindTexture(shapes.getTexture());
		blend(RealOpenGLEnums.GL_ONE, RealOpenGLEnums.GL_ONE_MINUS_SRC_ALPHA);
		for (int x = -1; x <= 1; ++x) {
			for (int y = -1; y <= 1; ++y) {
				if (x != 0 || y != 0) {
					quad(dx * x, dy * y);
				}
			}
		}
		blend(RealOpenGLEnums.GL_ZERO, RealOpenGLEnums.GL_ONE_MINUS_SRC_ALPHA);
		quad(0.0F, 0.0F);
		edges.endRender();

		GlStateManager.bindTexture(edges.getTexture());
		blend(RealOpenGLEnums.GL_ONE, RealOpenGLEnums.GL_ONE_MINUS_SRC_ALPHA);
		quad(0.0F, 0.0F);

		GlStateManager.disableBlend();
		GlStateManager.enableAlpha();
		GlStateManager.enableCull();
		GlStateManager.enableDepth();
		GlStateManager.depthMask(true);
		GlStateManager.matrixMode(RealOpenGLEnums.GL_PROJECTION);
		GlStateManager.popMatrix();
		GlStateManager.matrixMode(RealOpenGLEnums.GL_MODELVIEW);
		GlStateManager.popMatrix();
	}

	private static void blend(int src, int dst) {
		GlStateManager.tryBlendFuncSeparate(src, dst, src, dst);
	}

	private static void quad(float x, float y) {
		Tessellator tessellator = Tessellator.getInstance();
		WorldRenderer r = tessellator.getBuffer();
		r.begin(7, DefaultVertexFormats.POSITION_TEX);
		r.pos((double) x, (double) y, 0.0D).tex(0.0D, 0.0D).endVertex();
		r.pos((double) x + 1.0D, (double) y, 0.0D).tex(1.0D, 0.0D).endVertex();
		r.pos((double) x + 1.0D, (double) y + 1.0D, 0.0D).tex(1.0D, 1.0D).endVertex();
		r.pos((double) x, (double) y + 1.0D, 0.0D).tex(0.0D, 1.0D).endVertex();
		tessellator.draw();
	}
}
