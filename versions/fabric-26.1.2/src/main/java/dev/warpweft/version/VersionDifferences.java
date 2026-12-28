package dev.warpweft.version;

import net.minecraft.world.level.material.PushReaction;

/** Small things that are written differently in other versions of Minecraft. */
public final class VersionDifferences {

	/** For blocks that break when a piston pushes them. */
	public static final PushReaction BREAKS = PushReaction.DESTROY;

	private VersionDifferences() {}
}
