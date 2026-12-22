package net.lax1dude.eaglercraft.internal;

/** The browser took the game's 3D context away (EaglercraftX 1.8 u53 does the same). */
public class ContextLostError extends Error {

	public ContextLostError() {
		super("WebGL context lost! Please refresh the page to continue");
	}
}
