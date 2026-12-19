package de.noahtheis13.shaderzen;

import net.minecraft.resources.Identifier;

public final class ShaderZen {
	public static final String MOD_ID = "shaderzen";

	private ShaderZen() {
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
