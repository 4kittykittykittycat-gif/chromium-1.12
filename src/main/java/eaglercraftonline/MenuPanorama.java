package eaglercraftonline;

import net.lax1dude.eaglercraft.internal.PlatformOpenGL;
import net.lax1dude.eaglercraft.minecraft.MainMenuSkyboxTexture;
import net.lax1dude.eaglercraft.opengl.EaglercraftGPU;
import net.lax1dude.eaglercraft.opengl.GlStateManager;
import net.lax1dude.eaglercraft.opengl.RealOpenGLEnums;
import net.lax1dude.eaglercraft.opengl.WorldRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/**
 * The main menu's turning panorama, also behind the other menus outside a world
 * (as in our 1.14.4) and on the loading screens. The drawing is moved here from
 * GuiMainMenu; the two picture buffers are made once, not each time the menu opens.
 */
public class MenuPanorama {

	/** An array of all the paths to the panorama pictures. */
	private static final ResourceLocation[] TITLE_PANORAMA_PATHS = new ResourceLocation[] {
			new ResourceLocation("textures/gui/title/background/panorama_0.png"),
			new ResourceLocation("textures/gui/title/background/panorama_1.png"),
			new ResourceLocation("textures/gui/title/background/panorama_2.png"),
			new ResourceLocation("textures/gui/title/background/panorama_3.png"),
			new ResourceLocation("textures/gui/title/background/panorama_4.png"),
			new ResourceLocation("textures/gui/title/background/panorama_5.png") };

	private static MainMenuSkyboxTexture viewportTexture = null;
	private static MainMenuSkyboxTexture viewportTexture2 = null;
	private static ResourceLocation backgroundTexture = null;
	private static ResourceLocation backgroundTexture2 = null;

	private static float timer = 0.0F;
	private static long lastTime = -1L;
	private static boolean pictureReady = false;

	/** true once the current screen drew the menu background in this frame */
	public static boolean drawn = false;

	/** Called before a screen is drawn */
	public static void nextFrame() {
		pictureReady = false;
		drawn = false;
	}

	/** Background of a menu: panorama with a dark tint */
	public static void drawMenuBackground(Minecraft mc, int width, int height) {
		drawTinted(mc, width, height, 0, width, 0, height);
		drawn = true;
	}

	/** Part of the menu background, to cover list rows above and below the list */
	public static void drawTinted(Minecraft mc, int width, int height, int x0, int x1, int y0, int y1) {
		if (x1 <= x0 || y1 <= y0) {
			return;
		}
		draw(mc, width, height, x0, x1, y0, y1);
		fill(x0, y0, x1, y1, 0x78);
	}

	/** Black with this opacity (0 to 255) */
	public static void fill(int x0, int y0, int x1, int y1, int alpha) {
		Tessellator tessellator = Tessellator.getInstance();
		WorldRenderer bufferbuilder = tessellator.getBuffer();
		GlStateManager.enableBlend();
		GlStateManager.disableTexture2D();
		GlStateManager.disableAlpha();
		GlStateManager.tryBlendFuncSeparate(RealOpenGLEnums.GL_SRC_ALPHA, RealOpenGLEnums.GL_ONE_MINUS_SRC_ALPHA,
				RealOpenGLEnums.GL_ONE, RealOpenGLEnums.GL_ZERO);
		bufferbuilder.begin(7, DefaultVertexFormats.POSITION_COLOR);
		bufferbuilder.pos((double) x0, (double) y1, 0.0D).color(0, 0, 0, alpha).endVertex();
		bufferbuilder.pos((double) x1, (double) y1, 0.0D).color(0, 0, 0, alpha).endVertex();
		bufferbuilder.pos((double) x1, (double) y0, 0.0D).color(0, 0, 0, alpha).endVertex();
		bufferbuilder.pos((double) x0, (double) y0, 0.0D).color(0, 0, 0, alpha).endVertex();
		tessellator.draw();
		GlStateManager.enableTexture2D();
		GlStateManager.enableAlpha();
		GlStateManager.disableBlend();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
	}

	/** The part from x0,y0 to x1,y1 of the panorama that fills width x height */
	public static void draw(Minecraft mc, int width, int height, int x0, int x1, int y0, int y1) {
		GlStateManager.disableLighting();
		GlStateManager.disableFog();
		GlStateManager.enableTexture2D();
		GlStateManager.disableAlpha();
		if (!pictureReady) {
			renderFrame(mc, width, height);
			pictureReady = true;
		}
		mc.getTextureManager().bindTexture(backgroundTexture);
		GlStateManager.disableBlend();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		float f = 120.0F / (float) (width > height ? width : height);
		float f1 = (float) height * f / 256.0F;
		float f2 = (float) width * f / 256.0F;
		// the picture lies on its side: u goes with y, v goes with x
		double u0 = 0.5D + f1 - 2.0D * f1 * y0 / height;
		double u1 = 0.5D + f1 - 2.0D * f1 * y1 / height;
		double v0 = 0.5D + f2 - 2.0D * f2 * x0 / width;
		double v1 = 0.5D + f2 - 2.0D * f2 * x1 / width;
		Tessellator tessellator = Tessellator.getInstance();
		WorldRenderer bufferbuilder = tessellator.getBuffer();
		bufferbuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
		bufferbuilder.pos((double) x0, (double) y1, 0.0D).tex(u1, v0).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
		bufferbuilder.pos((double) x1, (double) y1, 0.0D).tex(u1, v1).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
		bufferbuilder.pos((double) x1, (double) y0, 0.0D).tex(u0, v1).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
		bufferbuilder.pos((double) x0, (double) y0, 0.0D).tex(u0, v0).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
		tessellator.draw();
		GlStateManager.enableAlpha();
	}

	/**
	 * Draws the main menu panorama
	 */
	private static void drawPanorama(Minecraft mc) {
		Tessellator tessellator = Tessellator.getInstance();
		WorldRenderer bufferbuilder = tessellator.getBuffer();
		GlStateManager.matrixMode(5889);
		GlStateManager.pushMatrix();
		GlStateManager.loadIdentity();
		GlStateManager.gluPerspective(120.0F, 1.0F, 0.05F, 10.0F);
		GlStateManager.matrixMode(5888);
		GlStateManager.pushMatrix();
		GlStateManager.loadIdentity();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
		GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
		GlStateManager.enableBlend();
		GlStateManager.disableAlpha();
		GlStateManager.disableCull();
		GlStateManager.depthMask(false);
		GlStateManager.tryBlendFuncSeparate(RealOpenGLEnums.GL_SRC_ALPHA, RealOpenGLEnums.GL_ONE_MINUS_SRC_ALPHA,
				RealOpenGLEnums.GL_ONE, RealOpenGLEnums.GL_ZERO);
		byte b0 = 4;

		for (int i = 0; i < b0 * b0; ++i) {
			GlStateManager.pushMatrix();
			float f = ((float) (i % b0) / (float) b0 - 0.5F) / 64.0F;
			float f1 = ((float) (i / b0) / (float) b0 - 0.5F) / 64.0F;
			float f2 = 0.0F;
			GlStateManager.translate(f, f1, f2);
			GlStateManager.rotate(MathHelper.sin(timer / 400.0F) * 25.0F + 20.0F,
					1.0F, 0.0F, 0.0F);
			GlStateManager.rotate(-timer * 0.1F, 0.0F, 1.0F, 0.0F);

			for (int j = 0; j < 6; ++j) {
				GlStateManager.pushMatrix();
				if (j == 1) {
					GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
				}

				if (j == 2) {
					GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
				}

				if (j == 3) {
					GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
				}

				if (j == 4) {
					GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
				}

				if (j == 5) {
					GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
				}

				mc.getTextureManager().bindTexture(TITLE_PANORAMA_PATHS[j]);

				bufferbuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
				int k = 255 / (i + 1);
				float f3 = 0.0F;
				bufferbuilder.pos(-1.0D, -1.0D, 1.0D).tex(0.0D, 0.0D).color(255, 255, 255, k).endVertex();
				bufferbuilder.pos(1.0D, -1.0D, 1.0D).tex(1.0D, 0.0D).color(255, 255, 255, k).endVertex();
				bufferbuilder.pos(1.0D, 1.0D, 1.0D).tex(1.0D, 1.0D).color(255, 255, 255, k).endVertex();
				bufferbuilder.pos(-1.0D, 1.0D, 1.0D).tex(0.0D, 1.0D).color(255, 255, 255, k).endVertex();
				tessellator.draw();
				GlStateManager.popMatrix();
			}

			GlStateManager.popMatrix();
			GlStateManager.colorMask(true, true, true, false);
		}

		bufferbuilder.setTranslation(0.0D, 0.0D, 0.0D);
		GlStateManager.colorMask(true, true, true, true);
		GlStateManager.matrixMode(5889);
		GlStateManager.popMatrix();
		GlStateManager.matrixMode(5888);
		GlStateManager.popMatrix();
		GlStateManager.depthMask(true);
		GlStateManager.enableCull();
		GlStateManager.enableDepth();
	}

	/**
	 * Rotate and blurs the skybox view in the main menu
	 */
	private static void rotateAndBlurSkybox(int width, int height) {
		EaglercraftGPU.glTexParameteri(3553, 10241, 9729);
		EaglercraftGPU.glTexParameteri(3553, 10240, 9729);
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(RealOpenGLEnums.GL_SRC_ALPHA, RealOpenGLEnums.GL_ONE_MINUS_SRC_ALPHA,
				RealOpenGLEnums.GL_ONE, RealOpenGLEnums.GL_ZERO);
		GlStateManager.colorMask(true, true, true, false);
		Tessellator tessellator = Tessellator.getInstance();
		WorldRenderer bufferbuilder = tessellator.getBuffer();
		bufferbuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
		GlStateManager.disableAlpha();
		int i = 3;

		for (int j = 0; j < 3; ++j) {
			float f = 1.0F / (float) (j + 1);
			int k = width;
			int l = height;
			float f1 = (float) (j - 1) / 256.0F;
			bufferbuilder.pos((double) k, (double) l, 0.0D).tex((double) (0.0F + f1), 1.0D)
					.color(1.0F, 1.0F, 1.0F, f).endVertex();
			bufferbuilder.pos((double) k, 0.0D, 0.0D).tex((double) (1.0F + f1), 1.0D)
					.color(1.0F, 1.0F, 1.0F, f).endVertex();
			bufferbuilder.pos(0.0D, 0.0D, 0.0D).tex((double) (1.0F + f1), 0.0D)
					.color(1.0F, 1.0F, 1.0F, f).endVertex();
			bufferbuilder.pos(0.0D, (double) l, 0.0D).tex((double) (0.0F + f1), 0.0D)
					.color(1.0F, 1.0F, 1.0F, f).endVertex();
		}

		tessellator.draw();
		GlStateManager.enableAlpha();
		GlStateManager.colorMask(true, true, true, true);
	}

	/**
	 * Renders the turned and blurred picture for this frame
	 */
	private static void renderFrame(Minecraft mc, int width, int height) {
		if (viewportTexture == null) {
			viewportTexture = new MainMenuSkyboxTexture(256, 256);
			backgroundTexture = mc.getTextureManager().getDynamicTextureLocation("background", viewportTexture);
			viewportTexture2 = new MainMenuSkyboxTexture(256, 256);
			backgroundTexture2 = mc.getTextureManager().getDynamicTextureLocation("background", viewportTexture2);
		}
		long now = Minecraft.getSystemTime();
		if (lastTime >= 0L) {
			timer += Math.max(0.0F, Math.min(5.0F, (float) (now - lastTime) / 50.0F));
		}
		lastTime = now;
		viewportTexture.bindFramebuffer();
		GlStateManager.viewport(0, 0, 256, 256);
		GlStateManager.clearColor(0.0f, 0.0f, 0.0f, 1.0f);
		GlStateManager.clear(RealOpenGLEnums.GL_COLOR_BUFFER_BIT);
		drawPanorama(mc);
		viewportTexture2.bindFramebuffer();
		GlStateManager.clearColor(0.0f, 0.0f, 0.0f, 1.0f);
		GlStateManager.clear(RealOpenGLEnums.GL_COLOR_BUFFER_BIT);
		mc.getTextureManager().bindTexture(backgroundTexture);
		rotateAndBlurSkybox(width, height);
		viewportTexture.bindFramebuffer();
		mc.getTextureManager().bindTexture(backgroundTexture2);
		rotateAndBlurSkybox(width, height);
		viewportTexture2.bindFramebuffer();
		mc.getTextureManager().bindTexture(backgroundTexture);
		rotateAndBlurSkybox(width, height);
		viewportTexture.bindFramebuffer();
		mc.getTextureManager().bindTexture(backgroundTexture2);
		rotateAndBlurSkybox(width, height);
		viewportTexture2.bindFramebuffer();
		mc.getTextureManager().bindTexture(backgroundTexture);
		rotateAndBlurSkybox(width, height);
		viewportTexture.bindFramebuffer();
		mc.getTextureManager().bindTexture(backgroundTexture2);
		rotateAndBlurSkybox(width, height);

		PlatformOpenGL._wglBindFramebuffer(0x8D40, null);
		GlStateManager.viewport(0, 0, mc.displayWidth, mc.displayHeight);
	}
}
