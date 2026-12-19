package de.noahtheis13.shaderzen.client;

public final class ServerAutomationSmoke {
	private ServerAutomationSmoke() {
	}

	public static void main(String[] args) {
		require(!ServerAutomation.hasFullAttackStrength(0.0F), "Reject fresh attack cooldown");
		require(!ServerAutomation.hasFullAttackStrength(0.9F), "Reject vanilla strength boundary");
		require(ServerAutomation.hasFullAttackStrength(0.9001F), "Accept full attack strength");
		require(ServerAutomation.hasFullAttackStrength(1.0F), "Accept maximum attack strength");
		require(!ServerAutomation.hasFullAttackStrength(Float.NaN), "Reject invalid attack strength");
		require(!ServerAutomation.hasFullAttackStrength(Float.POSITIVE_INFINITY), "Reject infinite attack strength");
		System.out.println("Server automation smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
