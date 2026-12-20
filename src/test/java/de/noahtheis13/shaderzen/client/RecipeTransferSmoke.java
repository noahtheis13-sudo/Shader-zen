package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;

public final class RecipeTransferSmoke {
	private RecipeTransferSmoke() {
	}

	public static void main(String[] args) throws Exception {
		Path directory = Files.createTempDirectory("shaderzen-recipe-transfer-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			config.setAutoCraftRecipe(" stone_bricks ");
			String clipboard = RecipeTransfer.export(config);
			require(clipboard.equals("minecraft:stone_bricks"), "Export normalized AutoCraft recipe");

			RecipeTransfer.Import imported = RecipeTransfer.importRecipe(config, " example:custom_recipe ");
			require(imported.changed(), "Report changed recipe import");
			require(imported.recipe().equals("example:custom_recipe"), "Normalize imported recipe");
			require(config.autoCraftRecipe().equals("example:custom_recipe"), "Apply imported recipe");
			require(!RecipeTransfer.export(config).equals(clipboard), "Export reflects imported recipe");
			CheatConfig reloaded = new CheatConfig(file, 4);
			require(reloaded.autoCraftRecipe().equals("example:custom_recipe"), "Persist imported recipe");

			long revision = reloaded.revision();
			RecipeTransfer.Import unchanged = RecipeTransfer.importRecipe(reloaded, "example:custom_recipe");
			require(!unchanged.changed(), "Report unchanged recipe import");
			require(reloaded.revision() == revision, "Unchanged import does not save");
			expectInvalid(reloaded, null);
			expectInvalid(reloaded, " ");
			expectInvalid(reloaded, "not a valid recipe");
			require(reloaded.autoCraftRecipe().equals("example:custom_recipe"), "Invalid imports preserve recipe");
			require(reloaded.revision() == revision, "Invalid imports do not save");
			require(reloaded.resetAutoCraftRecipe(), "Reset changed AutoCraft recipe");
			require(reloaded.autoCraftRecipe().equals(CheatConfig.AUTO_CRAFT_RECIPE_DEFAULT),
					"Restore default AutoCraft recipe");
			require(reloaded.revision() == revision + 1, "Recipe reset saves once");
			CheatConfig resetReloaded = new CheatConfig(file, 4);
			require(resetReloaded.autoCraftRecipe().equals(CheatConfig.AUTO_CRAFT_RECIPE_DEFAULT),
					"Persist default AutoCraft recipe");
			long resetRevision = resetReloaded.revision();
			require(!resetReloaded.resetAutoCraftRecipe(), "Repeated recipe reset is a no-op");
			require(resetReloaded.revision() == resetRevision, "Repeated recipe reset does not save");
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
		System.out.println("Recipe transfer smoke test passed.");
	}

	private static void expectInvalid(CheatConfig config, String clipboard) {
		boolean rejected = false;
		try {
			RecipeTransfer.importRecipe(config, clipboard);
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid recipe clipboard input: " + clipboard);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
