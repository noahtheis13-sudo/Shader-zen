package de.noahtheis13.shaderzen.client.fakelag;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public final class FakeLagState {
	private static final Deque<QueuedPacket> QUEUE = new ArrayDeque<>();
	private static long delayTicks = 10;
	private static boolean enabled;
	private static boolean releasing;
	private static boolean hasDrained;
	private static long lastDrainGameTime;
	private static ClientPacketListener owner;

	private FakeLagState() {
	}

	public static long delayTicks() {
		return delayTicks;
	}

	public static void setDelayTicks(long ticks) {
		delayTicks = Math.max(1, Math.min(100, ticks));
	}

	public static void setEnabled(boolean newEnabled, ClientPacketListener connection) {
		if (enabled == newEnabled) {
			return;
		}
		enabled = newEnabled;
		hasDrained = false;
		if (newEnabled) {
			owner = connection;
			QUEUE.clear();
			return;
		}
		owner = null;
		QUEUE.clear();
	}

	public static void reset() {
		enabled = false;
		owner = null;
		hasDrained = false;
		QUEUE.clear();
	}

	public static boolean shouldDelay(Packet<?> packet, long gameTime) {
		if (!enabled || releasing || !(packet instanceof ServerboundMovePlayerPacket)) {
			return false;
		}
		QUEUE.addLast(new QueuedPacket(packet, gameTime + delayTicks));
		return true;
	}

	public static void flushForAttack(ClientPacketListener connection, long gameTime) {
		if (!enabled || connection == null || (owner != null && connection != owner)) {
			return;
		}
		Packet<?> packet = drainLatestPositionForAttack(gameTime);
		if (packet != null) {
			release(connection, packet);
		}
	}

	public static void tick(ClientPacketListener connection, long gameTime) {
		if (!enabled) {
			return;
		}
		if (owner != null && connection != owner) {
			reset();
			return;
		}
		if (connection == null) {
			return;
		}
		Packet<?> packet = drainNextDue(gameTime);
		if (packet != null) {
			release(connection, packet);
		}
	}

	public static long gameTime() {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.level == null ? 0 : minecraft.level.getGameTime();
	}

	static int queuedPackets() {
		return QUEUE.size();
	}

	static Packet<?> drainNextDue(long gameTime) {
		if ((hasDrained && gameTime == lastDrainGameTime)
				|| QUEUE.isEmpty()
				|| QUEUE.peekFirst().releaseTime() > gameTime) {
			return null;
		}
		Packet<?> packet = QUEUE.removeFirst().packet();
		hasDrained = true;
		lastDrainGameTime = gameTime;
		return packet;
	}

	static Packet<?> drainLatestPositionForAttack(long gameTime) {
		if (hasDrained && gameTime == lastDrainGameTime) {
			return null;
		}
		Packet<?> latestPosition = null;
		for (QueuedPacket queued : QUEUE) {
			if (queued.packet() instanceof ServerboundMovePlayerPacket move && move.hasPosition()) {
				latestPosition = queued.packet();
			}
		}
		if (latestPosition == null) {
			return null;
		}
		QUEUE.clear();
		hasDrained = true;
		lastDrainGameTime = gameTime;
		return latestPosition;
	}

	private static void release(ClientPacketListener connection, Packet<?> packet) {
		boolean previousReleasing = releasing;
		releasing = true;
		try {
			connection.send(packet);
		} finally {
			releasing = previousReleasing;
		}
	}

	private record QueuedPacket(Packet<?> packet, long releaseTime) {
	}
}
