package net.minecraft.core;

import java.util.List;
import net.minecraft.tags.TagKey;

public final class HolderTagTestAccess {
	private HolderTagTestAccess() {
	}

	public static <T> void bindTag(Holder.Reference<T> holder, TagKey<T> tag) {
		holder.bindTags(List.of(tag));
	}
}
