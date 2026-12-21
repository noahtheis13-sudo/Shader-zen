package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class RecipeTransferSmoke {
	private RecipeTransferSmoke() {
	}

	public static void main(String[] args) throws Exception {
		Path directory = Files.createTempDirectory("shaderzen-recipe-transfer-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			config.setAutoCraftRecipe(" stone_bricks ");
			require(config.autoCraftRecipeHistory().equals(List.of(
					"minecraft:stone_bricks", CheatConfig.AUTO_CRAFT_RECIPE_DEFAULT)),
					"Track initial recipe history");
			String clipboard = RecipeTransfer.export(config);
			require(clipboard.equals("minecraft:stone_bricks"), "Export normalized AutoCraft recipe");

			RecipeTransfer.Import imported = RecipeTransfer.importRecipe(config, " example:custom_recipe ");
			require(imported.changed(), "Report changed recipe import");
			require(imported.recipe().equals("example:custom_recipe"), "Normalize imported recipe");
			require(config.autoCraftRecipe().equals("example:custom_recipe"), "Apply imported recipe");
			require(config.autoCraftRecipeHistory().equals(List.of(
					"example:custom_recipe", "minecraft:stone_bricks", CheatConfig.AUTO_CRAFT_RECIPE_DEFAULT)),
					"Track imported recipe history");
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
			require(reloaded.autoCraftRecipeHistory().equals(List.of(
					CheatConfig.AUTO_CRAFT_RECIPE_DEFAULT,
					"example:custom_recipe",
					"minecraft:stone_bricks")), "Reset moves default recipe to history front");
			require(reloaded.revision() == revision + 1, "Recipe reset saves once");
			CheatConfig resetReloaded = new CheatConfig(file, 4);
			require(resetReloaded.autoCraftRecipe().equals(CheatConfig.AUTO_CRAFT_RECIPE_DEFAULT),
					"Persist default AutoCraft recipe");
			long resetRevision = resetReloaded.revision();
			require(!resetReloaded.resetAutoCraftRecipe(), "Repeated recipe reset is a no-op");
			require(resetReloaded.revision() == resetRevision, "Repeated recipe reset does not save");

			Path historyFile = directory.resolve("history.json");
			CheatConfig history = new CheatConfig(historyFile, 4);
			for (int index = 0; index < 6; index++) {
				history.setAutoCraftRecipe("example:recipe_" + index);
			}
			require(history.autoCraftRecipeHistory().size() == 5, "Limit recipe history to five entries");
			require(history.autoCraftRecipeHistory().getFirst().equals("example:recipe_5"),
					"Newest recipe appears first");
			require(history.autoCraftRecipeHistory().getLast().equals("example:recipe_1"),
					"Oldest excess recipe is dropped");
			history.setAutoCraftRecipe("example:recipe_3");
			require(history.autoCraftRecipeHistory().size() == 5, "Deduplicated history keeps limit");
			require(history.autoCraftRecipeHistory().getFirst().equals("example:recipe_3"),
					"Reused recipe moves to history front");
			require(history.autoCraftRecipeHistory().stream().distinct().count() == 5,
					"Recipe history contains no duplicates");
			CheatConfig historyReloaded = new CheatConfig(historyFile, 4);
			require(historyReloaded.autoCraftRecipeHistory().equals(history.autoCraftRecipeHistory()),
					"Persist recipe history");
			Path clearFile = directory.resolve("clear-history.json");
			CheatConfig clear = new CheatConfig(clearFile, 4);
			clear.setAutoCraftRecipe("example:first");
			clear.setAutoCraftRecipe("example:current");
			long clearRevision = clear.revision();
			require(clear.clearAutoCraftRecipeHistory() == 2, "Count cleared recipe history entries");
			require(clear.autoCraftRecipeHistory().equals(List.of("example:current")),
					"Clear history retains current recipe");
			require(clear.revision() == clearRevision + 1, "Clear history saves once");
			CheatConfig clearReloaded = new CheatConfig(clearFile, 4);
			require(clearReloaded.autoCraftRecipeHistory().equals(List.of("example:current")),
					"Persist cleared recipe history");
			long clearedRevision = clearReloaded.revision();
			require(clearReloaded.clearAutoCraftRecipeHistory() == 0, "Repeated history clear is a no-op");
			require(clearReloaded.revision() == clearedRevision, "Repeated history clear does not save");
			Files.writeString(historyFile, "{\"autoCraftRecipe\":\"stone_bricks\"}");
			CheatConfig legacy = new CheatConfig(historyFile, 4);
			require(legacy.autoCraftRecipeHistory().equals(List.of(
					"minecraft:stone_bricks", CheatConfig.AUTO_CRAFT_RECIPE_DEFAULT)),
					"Legacy config builds recipe history from current and default recipes");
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
