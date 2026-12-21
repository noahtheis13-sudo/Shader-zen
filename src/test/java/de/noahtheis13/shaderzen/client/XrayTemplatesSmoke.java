package de.noahtheis13.shaderzen.client;

import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;

public final class XrayTemplatesSmoke {
	private XrayTemplatesSmoke() {
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		List<XrayTemplates.Template> templates = XrayTemplates.templates();
		require(templates.size() == 2, "Two built-in XRay templates");
		require(templates.stream().map(XrayTemplates.Template::id).toList().equals(List.of("ores", "valuables")),
				"Stable XRay template order");
		for (XrayTemplates.Template template : templates) {
			require(!template.blockIds().isEmpty(), "Template has blocks: " + template.id());
			for (String identifier : template.blockIds()) {
				require(BuiltInRegistries.BLOCK.get(Identifier.parse(identifier)).isPresent(),
						"Registered XRay template block: " + identifier);
			}
		}
		XrayTemplates.Template ores = templates.getFirst();
		XrayTemplates.Template valuables = templates.get(1);
		require(ores.blockIds().contains("minecraft:deepslate_diamond_ore"), "Ore template includes deepslate");
		require(ores.blockIds().contains("minecraft:ancient_debris"), "Ore template includes ancient debris");
		require(valuables.blockIds().contains("minecraft:netherite_block"), "Valuable template includes netherite");
		require(valuables.blockIds().contains("minecraft:raw_gold_block"), "Valuable template includes raw blocks");

		EspTargetBulk.Update added = EspTargetBulk.update(
				List.of("minecraft:stone", "minecraft:diamond_ore"),
				String.join("\n", ores.blockIds()),
				true
		);
		require(added.requested() == ores.blockIds().size(), "Request every ore template ID");
		require(added.changed() == ores.blockIds().size() - 1, "Count only missing ore IDs");
		require(added.identifiers().getFirst().equals("minecraft:stone"), "Preserve existing XRay IDs");
		require(added.identifiers().containsAll(ores.blockIds()), "Add every ore template ID");
		EspTargetBulk.Update duplicate = EspTargetBulk.update(
				added.identifiers(),
				String.join("\n", ores.blockIds()),
				true
		);
		require(duplicate.changed() == 0, "Repeated XRay template is a no-op");
		require(duplicate.identifiers().equals(added.identifiers()), "No-op preserves XRay order");

		EspTargetBulk.Update removed = EspTargetBulk.update(
				added.identifiers(),
				String.join("\n", ores.blockIds()),
				false
		);
		require(removed.changed() == ores.blockIds().size(), "Count removed ore template IDs");
		require(removed.identifiers().equals(List.of("minecraft:stone")),
				"Remove only template IDs and preserve other blocks");
		EspTargetBulk.Update repeatedRemoval = EspTargetBulk.update(
				removed.identifiers(),
				String.join("\n", ores.blockIds()),
				false
		);
		require(repeatedRemoval.changed() == 0, "Repeated template removal is a no-op");
		require(repeatedRemoval.identifiers().equals(removed.identifiers()),
				"No-op removal preserves XRay order");

		EspTargetBulk.Update valuableUpdate = EspTargetBulk.update(
				added.identifiers(),
				String.join("\n", valuables.blockIds()),
				true
		);
		require(valuableUpdate.identifiers().containsAll(valuables.blockIds()), "Add valuable blocks to existing list");
		require(valuableUpdate.identifiers().contains("minecraft:stone"), "Valuable template preserves other blocks");

		boolean rejected = false;
		try {
			new XrayTemplates.Template("bad", "bad", List.of("not a valid id"));
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid XRay template definition");
		System.out.println("XRay templates smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
