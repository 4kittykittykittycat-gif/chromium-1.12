package net.lax1dude.eaglercraft;

public class EaglercraftVersion {

	//////////////////////////////////////////////////////////////////////

	/// Customize these to fit your fork:

	public static final String projectForkName = "Eaglercraft 1.12";
	public static final String projectForkVersion = "u2";
	public static final String projectForkVendor = "PeytonPlayz585";

	public static final String projectForkURL = "https://github.com/Eaglercraft-1-12/1.12";

	//////////////////////////////////////////////////////////////////////

	public static final String projectOriginName = "Eaglercraft 1.12";
	public static final String projectOriginAuthor = "PeytonPlayz585";
	public static final String projectOriginVersion = "u2";

	public static final String projectOriginURL = "https://github.com/Eaglercraft-1-12/1.12";

	// EPK Version Identifier

	public static final String EPKVersionIdentifier = null; // Set to null to disable EPK version check

	// Client brand identification system configuration

	public static final EaglercraftUUID clientBrandUUID = EagUtils.makeClientBrandUUID(projectForkName);

	public static final EaglercraftUUID legacyClientUUIDInSharedWorld = EagUtils
			.makeClientBrandUUIDLegacy(projectOriginName);

	// Eaglercraft Online version: U1, then U2... (the build writes it from the VERSION file)
	public static final String eaglercraftOnlineUpdate = "U1";

	// Miscellaneous variables:

	public static final String mainMenuStringA = "Minecraft 1.12.2";
	public static final String mainMenuStringB = eaglercraftOnlineUpdate + " by maz_35";
	public static final String mainMenuStringC = "";
	public static final String mainMenuStringD = "Resources Copyright Mojang AB";

	public static final String mainMenuStringE = projectForkName + " " + projectForkVersion;
	public static final String mainMenuStringF = "Made by " + projectForkVendor;

	public static final long demoWorldSeed = (long) "North Carolina".hashCode();

	public static final boolean mainMenuEnableGithubButton = false;

	public static final boolean forceDemoMode = false;

	public static final String localStorageNamespace = "_eaglercraft_1.12";

}
