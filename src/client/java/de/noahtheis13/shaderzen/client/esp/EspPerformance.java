package de.noahtheis13.shaderzen.client.esp;

import de.noahtheis13.shaderzen.client.EspTargetPriority;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.function.ToDoubleFunction;
import net.minecraft.world.phys.Vec3;

final class EspPerformance {
	private EspPerformance() {
	}

	static boolean shouldScan(
			long scanTime,
			long gameTime,
			long scannedRevision,
			long revision,
			boolean levelChanged,
			long scanInterval
	) {
		return levelChanged
				|| scanTime == Long.MIN_VALUE
				|| gameTime < scanTime
				|| scannedRevision != revision
				|| scanInterval <= 0
				|| gameTime - scanTime >= scanInterval;
	}

	static <T> Comparator<T> comparator(
			EspTargetPriority priority,
			ToDoubleFunction<T> distanceSq,
			ToDoubleFunction<T> centerScore
	) {
		return (left, right) -> {
			if (priority == EspTargetPriority.LOOK_CENTER) {
				int centerComparison = Double.compare(
						centerScore.applyAsDouble(right),
						centerScore.applyAsDouble(left)
				);
				if (centerComparison != 0) {
					return centerComparison;
				}
			}
			return Double.compare(distanceSq.applyAsDouble(left), distanceSq.applyAsDouble(right));
		};
	}

	static <T> void offerBest(
			PriorityQueue<T> worstFirst,
			T target,
			int maximum,
			Comparator<T> bestFirst
	) {
		if (maximum <= 0) {
			return;
		}
		if (worstFirst.size() < maximum) {
			worstFirst.add(target);
			return;
		}
		if (bestFirst.compare(target, worstFirst.peek()) < 0) {
			worstFirst.poll();
			worstFirst.add(target);
		}
	}

	static <T> List<T> select(List<T> targets, int maximum, Comparator<T> bestFirst) {
		if (maximum <= 0) {
			return List.copyOf(targets);
		}
		List<T> sorted = new ArrayList<>(targets);
		sorted.sort(bestFirst);
		return List.copyOf(sorted.subList(0, Math.min(maximum, sorted.size())));
	}

	static double lookCenterScore(Vec3 playerPosition, Vec3 lookAngle, Vec3 targetPosition) {
		if (playerPosition == null || lookAngle == null || targetPosition == null) {
			return -1.0;
		}
		Vec3 offset = targetPosition.subtract(playerPosition);
		double distanceSq = offset.lengthSqr();
		double lookLengthSq = lookAngle.lengthSqr();
		double denominator = Math.sqrt(distanceSq) * Math.sqrt(lookLengthSq);
		if (!Double.isFinite(denominator) || denominator <= 0.0) {
			return -1.0;
		}
		double score = offset.dot(lookAngle) / denominator;
		return Double.isFinite(score) ? Math.max(-1.0, Math.min(1.0, score)) : -1.0;
	}
}
