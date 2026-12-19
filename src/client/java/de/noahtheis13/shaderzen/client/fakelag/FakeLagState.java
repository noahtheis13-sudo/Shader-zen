package de.noahtheis13.shaderzen.client.fakelag;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public final class FakeLagState {
	private static final Deque<QueuedPacket> QUEUE = new ArrayDeque<>();
	private static long delayTicks = 10;
	private static boolean enabled;
	private static boolean releasing;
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
		if (newEnabled) {
			owner = connection;
			QUEUE.clear();
			return;
		}
		ClientPacketListener target = owner != null ? owner : connection;
		List<Packet<?>> packets = drainAll();
		owner = null;
		release(target, packets);
	}

	public static void reset(boolean releasePackets) {
		enabled = false;
		ClientPacketListener target = owner;
		owner = null;
		if (releasePackets && target != null) {
			release(target, drainAll());
		} else {
			QUEUE.clear();
		}
	}

	public static boolean shouldDelay(Packet<?> packet, long gameTime) {
		if (!enabled || releasing || !(packet instanceof ServerboundMovePlayerPacket)) {
			return false;
		}
		QUEUE.addLast(new QueuedPacket(packet, gameTime + delayTicks));
		return true;
	}

	public static void flush(ClientPacketListener connection) {
		if (!enabled || QUEUE.isEmpty() || (owner != null && connection != null && connection != owner)) {
			return;
		}
		ClientPacketListener target = owner != null ? owner : connection;
		release(target, drainAll());
	}

	public static void tick(ClientPacketListener connection, long gameTime) {
		if (!enabled) {
			return;
		}
		if (owner != null && connection != owner) {
			reset(false);
			return;
		}
		if (connection == null) {
			return;
		}
		boolean previousReleasing = releasing;
		releasing = true;
		try {
			for (Packet<?> packet : drainDue(gameTime)) {
				connection.send(packet);
			}
		} finally {
			releasing = previousReleasing;
		}
	}

	public static long gameTime() {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.level == null ? 0 : minecraft.level.getGameTime();
	}

	static int queuedPackets() {
		return QUEUE.size();
	}

	static List<Packet<?>> drainDue(long gameTime) {
		List<Packet<?>> packets = new ArrayList<>();
		while (!QUEUE.isEmpty() && QUEUE.peekFirst().releaseTime() <= gameTime) {
			packets.add(QUEUE.removeFirst().packet());
		}
		return packets;
	}

	static List<Packet<?>> drainAll() {
		List<Packet<?>> packets = new ArrayList<>(QUEUE.size());
		while (!QUEUE.isEmpty()) {
			packets.add(QUEUE.removeFirst().packet());
		}
		return packets;
	}

	private static void release(ClientPacketListener connection, List<Packet<?>> packets) {
		if (connection == null) {
			return;
		}
		boolean previousReleasing = releasing;
		releasing = true;
		try {
			for (Packet<?> packet : packets) {
				connection.send(packet);
			}
		} finally {
			releasing = previousReleasing;
		}
	}

	private record QueuedPacket(Packet<?> packet, long releaseTime) {
	}
}
