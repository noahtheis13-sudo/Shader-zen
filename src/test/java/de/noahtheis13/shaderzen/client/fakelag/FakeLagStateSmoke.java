package de.noahtheis13.shaderzen.client.fakelag;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;

public final class FakeLagStateSmoke {
	private FakeLagStateSmoke() {
	}

	public static void main(String[] args) {
		Packet<?> first = new ServerboundMovePlayerPacket.Pos(1.0, 2.0, 3.0, true, false);
		Packet<?> second = new ServerboundMovePlayerPacket.Pos(4.0, 5.0, 6.0, false, true);
		try {
			FakeLagState.setDelayTicks(0);
			require(FakeLagState.delayTicks() == 1, "Clamp FakeLag minimum delay");
			FakeLagState.setDelayTicks(101);
			require(FakeLagState.delayTicks() == 100, "Clamp FakeLag maximum delay");
			FakeLagState.setDelayTicks(10);
			FakeLagState.setEnabled(true, null);
			require(FakeLagState.shouldDelay(first, 100), "Delay first movement packet");
			require(FakeLagState.shouldDelay(second, 101), "Delay second movement packet");
			require(!FakeLagState.shouldDelay(ServerboundPunchPacket.INSTANCE, 101), "Do not delay non-movement packet");
			require(FakeLagState.queuedPackets() == 2, "Queue only movement packets");
			require(FakeLagState.drainNextDue(109) == null, "Packets remain queued before delay");
			require(FakeLagState.drainNextDue(110) == first, "Release first packet at 10 ticks");
			require(FakeLagState.queuedPackets() == 1, "Release only one packet per game time");
			require(FakeLagState.drainNextDue(110) == null, "Reject repeated release at same game time");
			require(FakeLagState.drainNextDue(111) == second, "Release second packet in FIFO order");
			require(FakeLagState.queuedPackets() == 0, "Queue empty after due packets");
			FakeLagState.setEnabled(false, null);
			require(!FakeLagState.shouldDelay(first, 112), "Disabled FakeLag does not queue");

			FakeLagState.setEnabled(true, null);
			FakeLagState.shouldDelay(first, 200);
			FakeLagState.setEnabled(false, null);
			require(FakeLagState.queuedPackets() == 0, "Disabling discards queued packets instead of bursting");

			FakeLagState.setEnabled(true, null);
			FakeLagState.shouldDelay(first, 200);
			FakeLagState.shouldDelay(second, 201);
			require(FakeLagState.drainNextDue(250) == first, "Backlog releases oldest packet first");
			require(FakeLagState.drainNextDue(250) == null, "Backlog cannot burst at same game time");
			require(FakeLagState.queuedPackets() == 1, "Backlog retains later packet");
			require(FakeLagState.drainNextDue(251) == second, "Backlog releases next packet at next game time");
			FakeLagState.reset();

			FakeLagState.setEnabled(true, null);
			FakeLagState.shouldDelay(first, 400);
			FakeLagState.shouldDelay(second, 401);
			require(FakeLagState.drainLatestPositionForAttack(450) == second,
					"Attack flush releases only the latest position");
			require(FakeLagState.queuedPackets() == 0, "Attack flush discards older queued positions");
			require(FakeLagState.drainLatestPositionForAttack(450) == null,
					"Attack flush cannot send a second position at the same game time");
			FakeLagState.reset();

			FakeLagState.setEnabled(true, null);
			FakeLagState.shouldDelay(first, 300);
			FakeLagState.reset();
			require(FakeLagState.queuedPackets() == 0, "Reset discards queued packets");
			require(!FakeLagState.shouldDelay(first, 301), "Reset disables FakeLag");
		} finally {
			FakeLagState.reset();
		}
		System.out.println("FakeLag smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
