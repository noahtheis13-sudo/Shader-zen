package de.noahtheis13.shaderzen.client.fakelag;

import java.util.List;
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
			require(FakeLagState.drainDue(109).isEmpty(), "Packets remain queued before delay");
			List<Packet<?>> firstDue = FakeLagState.drainDue(110);
			require(firstDue.size() == 1 && firstDue.getFirst() == first, "Release first packet at 10 ticks");
			List<Packet<?>> secondDue = FakeLagState.drainDue(111);
			require(secondDue.size() == 1 && secondDue.getFirst() == second, "Release second packet in FIFO order");
			require(FakeLagState.queuedPackets() == 0, "Queue empty after due packets");
			FakeLagState.setEnabled(false, null);
			require(!FakeLagState.shouldDelay(first, 112), "Disabled FakeLag does not queue");

			FakeLagState.setEnabled(true, null);
			FakeLagState.shouldDelay(first, 200);
			FakeLagState.shouldDelay(second, 201);
			List<Packet<?>> all = FakeLagState.drainAll();
			require(all.size() == 2 && all.get(0) == first && all.get(1) == second, "Drain all preserves FIFO order");
			require(FakeLagState.queuedPackets() == 0, "Drain all clears queue");
			FakeLagState.setEnabled(false, null);

			FakeLagState.setEnabled(true, null);
			FakeLagState.shouldDelay(first, 250);
			FakeLagState.shouldDelay(second, 251);
			FakeLagState.flush(null);
			require(FakeLagState.queuedPackets() == 0, "Flush drains packets before immediate combat send");
			require(FakeLagState.shouldDelay(first, 252), "Flush leaves FakeLag enabled for new movement");
			FakeLagState.reset(false);

			FakeLagState.setEnabled(true, null);
			FakeLagState.shouldDelay(first, 300);
			FakeLagState.reset(false);
			require(FakeLagState.queuedPackets() == 0, "Reset clears queued packets");
			require(!FakeLagState.shouldDelay(first, 301), "Reset disables FakeLag");
		} finally {
			FakeLagState.reset(false);
		}
		System.out.println("FakeLag smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
