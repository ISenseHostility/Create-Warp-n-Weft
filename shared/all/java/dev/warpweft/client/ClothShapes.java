package dev.warpweft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dev.warpweft.cloth.ClothPlacement;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;

/** A thin, square cloth. */
public final class ClothShapes {

	// How deep the back and the front are, in pixels. In the world it is just in front of the wall.
	public static final float WALL_BACK = 0.1f;
	public static final float WALL_FRONT = 0.9f;
	public static final float ITEM_BACK = 7.5f;
	public static final float ITEM_FRONT = 8.5f;

	/** The width of one pixel of the texture, for the edges. */
	private static final float EDGE = 1 / 64f;

	private ClothShapes() {}

	/** Turns the picture to where the block faces. */
	public static void turn(PoseStack ms, BlockState state) {
		float yaw = -state.getValue(ClothPlacement.FACING)
			.toYRot();
		AttachFace face = state.getValue(ClothPlacement.FACE);
		turn(ms, Axis.YP, face == AttachFace.FLOOR ? yaw + 180 : yaw);
		if (face != AttachFace.WALL)
			turn(ms, Axis.XP, face == AttachFace.FLOOR ? -90 : 90);
	}

	private static void turn(PoseStack ms, Axis axis, float degrees) {
		ms.rotateAround(axis.rotationDegrees(degrees), 0.5f, 0.5f, 0.5f);
	}

	/** The picture is on the front, and mirrored on the back. */
	public static void draw(float back, float front, Corners corners) {
		// Front and back
		corners.add(0, 0, front, -1, 0, 1, 0, 0, 1);
		corners.add(16, 0, front, -1, 1, 1, 0, 0, 1);
		corners.add(16, 16, front, -1, 1, 0, 0, 0, 1);
		corners.add(0, 16, front, -1, 0, 0, 0, 0, 1);
		corners.add(16, 0, back, -1, 1, 1, 0, 0, -1);
		corners.add(0, 0, back, -1, 0, 1, 0, 0, -1);
		corners.add(0, 16, back, -1, 0, 0, 0, 0, -1);
		corners.add(16, 16, back, -1, 1, 0, 0, 0, -1);
		// Left and right
		corners.add(0, 0, back, -1, 0, 1, -1, 0, 0);
		corners.add(0, 0, front, -1, EDGE, 1, -1, 0, 0);
		corners.add(0, 16, front, -1, EDGE, 0, -1, 0, 0);
		corners.add(0, 16, back, -1, 0, 0, -1, 0, 0);
		corners.add(16, 0, front, -1, 1 - EDGE, 1, 1, 0, 0);
		corners.add(16, 0, back, -1, 1, 1, 1, 0, 0);
		corners.add(16, 16, back, -1, 1, 0, 1, 0, 0);
		corners.add(16, 16, front, -1, 1 - EDGE, 0, 1, 0, 0);
		// Top and bottom
		corners.add(0, 16, front, -1, 0, EDGE, 0, 1, 0);
		corners.add(16, 16, front, -1, 1, EDGE, 0, 1, 0);
		corners.add(16, 16, back, -1, 1, 0, 0, 1, 0);
		corners.add(0, 16, back, -1, 0, 0, 0, 1, 0);
		corners.add(0, 0, back, -1, 0, 1, 0, -1, 0);
		corners.add(16, 0, back, -1, 1, 1, 0, -1, 0);
		corners.add(16, 0, front, -1, 1, 1 - EDGE, 0, -1, 0);
		corners.add(0, 0, front, -1, 0, 1 - EDGE, 0, -1, 0);
	}
}
