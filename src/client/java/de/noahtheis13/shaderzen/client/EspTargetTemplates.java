package de.noahtheis13.shaderzen.client;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

final class EspTargetTemplates {
	private static final List<Template> TEMPLATES = List.of(
			new Template(
					"chests",
					"menu.shaderzen.esp_template_chests",
					List.of(),
					List.of(
							"minecraft:chest",
							"minecraft:trapped_chest",
							"minecraft:ender_chest",
							"minecraft:barrel",
							"minecraft:shulker_box",
							"minecraft:white_shulker_box",
							"minecraft:orange_shulker_box",
							"minecraft:magenta_shulker_box",
							"minecraft:light_blue_shulker_box",
							"minecraft:yellow_shulker_box",
							"minecraft:lime_shulker_box",
							"minecraft:pink_shulker_box",
							"minecraft:gray_shulker_box",
							"minecraft:light_gray_shulker_box",
							"minecraft:cyan_shulker_box",
							"minecraft:purple_shulker_box",
							"minecraft:blue_shulker_box",
							"minecraft:brown_shulker_box",
							"minecraft:green_shulker_box",
							"minecraft:red_shulker_box",
							"minecraft:black_shulker_box"
					)
			),
			new Template(
					"ores",
					"menu.shaderzen.esp_template_ores",
					List.of(),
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
					"players",
					"menu.shaderzen.esp_template_players",
					List.of("minecraft:player"),
					List.of()
			),
			new Template(
					"hostile",
					"menu.shaderzen.esp_template_hostile",
					List.of(
							"minecraft:zombie",
							"minecraft:husk",
							"minecraft:drowned",
							"minecraft:zombie_villager",
							"minecraft:skeleton",
							"minecraft:stray",
							"minecraft:creeper",
							"minecraft:spider",
							"minecraft:cave_spider",
							"minecraft:witch",
							"minecraft:slime",
							"minecraft:enderman",
							"minecraft:phantom"
					),
					List.of()
			)
	);

	private EspTargetTemplates() {
	}

	static List<Template> templates() {
		return TEMPLATES;
	}

	static Update apply(
			Collection<String> currentEntityIds,
			Collection<String> currentBlockIds,
			Template template
	) {
		Objects.requireNonNull(template, "template");
		Addition entities = add(currentEntityIds, template.entityIds());
		Addition blocks = add(currentBlockIds, template.blockIds());
		return new Update(entities.identifiers(), blocks.identifiers(), entities.added(), blocks.added());
	}

	private static Addition add(Collection<String> currentIds, Collection<String> additionalIds) {
		Set<String> updated = normalize(currentIds);
		int added = 0;
		for (String identifier : additionalIds) {
			if (updated.add(identifier)) {
				added++;
			}
		}
		return new Addition(List.copyOf(updated), added);
	}

	private static Set<String> normalize(Collection<String> identifiers) {
		Objects.requireNonNull(identifiers, "identifiers");
		Set<String> normalized = new LinkedHashSet<>();
		for (String identifier : identifiers) {
			normalized.add(CheatConfig.normalizeIdentifier(identifier));
		}
		return normalized;
	}

	private static List<String> normalizeIds(Collection<String> identifiers) {
		return List.copyOf(normalize(identifiers));
	}

	record Template(String id, String nameKey, List<String> entityIds, List<String> blockIds) {
		Template {
			if (id == null || id.isBlank() || nameKey == null || nameKey.isBlank()) {
				throw new IllegalArgumentException("Template id and name key are required");
			}
			entityIds = normalizeIds(entityIds);
			blockIds = normalizeIds(blockIds);
		}
	}

	record Update(List<String> entityIds, List<String> blockIds, int entityAdded, int blockAdded) {
		Update {
			entityIds = List.copyOf(entityIds);
			blockIds = List.copyOf(blockIds);
			if (entityAdded < 0 || blockAdded < 0) {
				throw new IllegalArgumentException("Added counts cannot be negative");
			}
		}

		int changed() {
			return entityAdded + blockAdded;
		}
	}

	private record Addition(List<String> identifiers, int added) {
	}
}
