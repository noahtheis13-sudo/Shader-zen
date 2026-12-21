package de.noahtheis13.shaderzen.client;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class XrayTemplates {
	private static final List<Template> TEMPLATES = List.of(
			new Template(
					"ores",
					"menu.shaderzen.xray_template_ores",
					List.of(
							"minecraft:coal_ore",
							"minecraft:deepslate_coal_ore",
							"minecraft:iron_ore",
							"minecraft:deepslate_iron_ore",
							"minecraft:copper_ore",
							"minecraft:deepslate_copper_ore",
							"minecraft:gold_ore",
							"minecraft:deepslate_gold_ore",
							"minecraft:redstone_ore",
							"minecraft:deepslate_redstone_ore",
							"minecraft:lapis_ore",
							"minecraft:deepslate_lapis_ore",
							"minecraft:diamond_ore",
							"minecraft:deepslate_diamond_ore",
							"minecraft:emerald_ore",
							"minecraft:deepslate_emerald_ore",
							"minecraft:nether_quartz_ore",
							"minecraft:nether_gold_ore",
							"minecraft:ancient_debris"
					)
			),
			new Template(
					"valuables",
					"menu.shaderzen.xray_template_valuables",
					List.of(
							"minecraft:diamond_ore",
							"minecraft:deepslate_diamond_ore",
							"minecraft:emerald_ore",
							"minecraft:deepslate_emerald_ore",
							"minecraft:ancient_debris",
							"minecraft:raw_gold_block",
							"minecraft:diamond_block",
							"minecraft:emerald_block",
							"minecraft:gold_block",
							"minecraft:netherite_block"
					)
			)
	);

	private XrayTemplates() {
	}

	static List<Template> templates() {
		return TEMPLATES;
	}

	record Template(String id, String nameKey, List<String> blockIds) {
		Template {
			if (id == null || id.isBlank() || nameKey == null || nameKey.isBlank()) {
				throw new IllegalArgumentException("Template id and name key are required");
			}
			Set<String> normalized = new LinkedHashSet<>();
			for (String identifier : blockIds) {
				normalized.add(CheatConfig.normalizeIdentifier(identifier));
			}
			if (normalized.isEmpty()) {
				throw new IllegalArgumentException("Template block IDs are required");
			}
			blockIds = List.copyOf(normalized);
		}
	}
}
