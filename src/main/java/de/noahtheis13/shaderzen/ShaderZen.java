package de.noahtheis13.shaderzen;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ShaderZen {
	public static final String MOD_ID = "shaderzen";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private ShaderZen() {
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
