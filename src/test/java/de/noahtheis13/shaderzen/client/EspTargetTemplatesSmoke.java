package de.noahtheis13.shaderzen.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;

public final class EspTargetTemplatesSmoke {
	private EspTargetTemplatesSmoke() {
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		List<EspTargetTemplates.Template> templates = EspTargetTemplates.templates();
		require(templates.size() == 4, "Four built-in ESP templates");
		for (EspTargetTemplates.Template template : templates) {
			for (String identifier : template.entityIds()) {
				require(BuiltInRegistries.ENTITY_TYPE.get(Identifier.parse(identifier)).isPresent(),
						"Registered template entity: " + identifier);
			}
			for (String identifier : template.blockIds()) {
				require(BuiltInRegistries.BLOCK.get(Identifier.parse(identifier)).isPresent(),
						"Registered template block: " + identifier);
			}
		}
		require(templates.stream().map(EspTargetTemplates.Template::id).toList().equals(
				List.of("chests", "ores", "players", "hostile")), "Stable template order");
		EspTargetTemplates.Template chests = templates.getFirst();
		EspTargetTemplates.Template ores = templates.get(1);
		EspTargetTemplates.Template players = templates.get(2);
		EspTargetTemplates.Template hostile = templates.get(3);
		require(chests.entityIds().isEmpty(), "Chest template only changes blocks");
		require(chests.blockIds().contains("minecraft:chest"), "Chest template includes chests");
		require(chests.blockIds().contains("minecraft:black_shulker_box"), "Chest template includes shulkers");
		require(ores.blockIds().contains("minecraft:deepslate_diamond_ore"), "Ore template includes deepslate");
		require(players.entityIds().equals(List.of("minecraft:player")), "Player template");
		require(hostile.entityIds().contains("minecraft:zombie"), "Hostile template includes zombies");
		require(hostile.blockIds().isEmpty(), "Hostile template only changes entities");

		EspTargetTemplates.Update chestUpdate = EspTargetTemplates.apply(
				List.of("minecraft:player"),
				List.of("minecraft:stone"),
				chests
		);
		require(chestUpdate.entityChanged() == 0, "Chest template adds no entities");
		require(chestUpdate.blockChanged() == chests.blockIds().size(), "Count new chest blocks");
		require(chestUpdate.changed() == chests.blockIds().size(), "Total chest additions");
		require(chestUpdate.entityIds().equals(List.of("minecraft:player")), "Preserve entity list");
		require(chestUpdate.blockIds().getFirst().equals("minecraft:stone"), "Preserve existing block order");
		require(chestUpdate.blockIds().containsAll(chests.blockIds()), "Append all template blocks");
		EspTargetTemplates.Update duplicateChests = EspTargetTemplates.apply(
				chestUpdate.entityIds(),
				chestUpdate.blockIds(),
				chests
		);
		require(duplicateChests.changed() == 0, "Duplicate template application is a no-op");
		require(duplicateChests.blockIds().equals(chestUpdate.blockIds()), "No-op preserves block order");

		EspTargetTemplates.Update playerUpdate = EspTargetTemplates.apply(
				List.of("player"),
				List.of("chest"),
				players
		);
		require(playerUpdate.changed() == 0, "Normalize before counting template additions");
		require(playerUpdate.entityIds().equals(List.of("minecraft:player")), "Normalize current entity IDs");
		require(playerUpdate.blockIds().equals(List.of("minecraft:chest")), "Normalize current block IDs");
		EspTargetTemplates.Update hostileUpdate = EspTargetTemplates.apply(List.of(), List.of(), hostile);
		require(hostileUpdate.entityChanged() == hostile.entityIds().size(), "Add all hostile entities");
		require(hostileUpdate.blockChanged() == 0, "Hostile template adds no blocks");
		require(hostileUpdate.entityIds().equals(hostile.entityIds()), "Apply hostile entity order");

		EspTargetTemplates.Update removedChests = EspTargetTemplates.apply(
				chestUpdate.entityIds(),
				chestUpdate.blockIds(),
				chests,
				false
		);
		require(removedChests.entityChanged() == 0, "Remove template leaves entities unchanged");
		require(removedChests.blockChanged() == chests.blockIds().size(), "Count removed template blocks");
		require(removedChests.blockIds().equals(List.of("minecraft:stone")),
				"Remove only template blocks and preserve other targets");
		EspTargetTemplates.Update repeatedRemoval = EspTargetTemplates.apply(
				removedChests.entityIds(),
				removedChests.blockIds(),
				chests,
				false
		);
		require(repeatedRemoval.changed() == 0, "Repeated template removal is a no-op");
		require(repeatedRemoval.blockIds().equals(removedChests.blockIds()), "No-op removal preserves targets");
		EspTargetTemplates.Update removedHostile = EspTargetTemplates.apply(
				hostileUpdate.entityIds(),
				List.of("minecraft:stone"),
				hostile,
				false
		);
		require(removedHostile.entityIds().isEmpty(), "Remove all hostile template entities");
		require(removedHostile.blockIds().equals(List.of("minecraft:stone")),
				"Entity removal preserves block targets");

		List<String> current = new ArrayList<>(List.of("minecraft:stone"));
		boolean rejected = false;
		try {
			EspTargetTemplates.apply(List.of("not a valid id"), current, players);
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid current template target");
		require(current.equals(List.of("minecraft:stone")), "Template failure does not mutate input");
		rejected = false;
		try {
			new EspTargetTemplates.Template("bad", "bad", List.of("not a valid id"), List.of());
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid template definition");
		System.out.println("ESP target templates smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
