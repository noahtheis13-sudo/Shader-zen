package de.noahtheis13.shaderzen.client;

public final class MasterToggleState {
	private Long savedFlags;

	public void save(long flags) {
		savedFlags = flags;
	}

	public boolean hasSavedFlags() {
		return savedFlags != null;
	}

	public Long restore() {
		Long flags = savedFlags;
		savedFlags = null;
		return flags;
	}

	public void clear() {
		savedFlags = null;
	}
}
