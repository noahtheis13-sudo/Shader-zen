package de.noahtheis13.shaderzen.client;

final class RecipeTransfer {
	private RecipeTransfer() {
	}

	static String export(CheatConfig config) {
		return config.autoCraftRecipe();
	}

	static Import importRecipe(CheatConfig config, String clipboard) {
		String recipe = CheatConfig.normalizeIdentifier(clipboard);
		boolean changed = !config.autoCraftRecipe().equals(recipe);
		if (changed) {
			config.setAutoCraftRecipe(recipe);
		}
		return new Import(recipe, changed);
	}

	record Import(String recipe, boolean changed) {
	}
}
