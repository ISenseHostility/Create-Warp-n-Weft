package dev.warpweft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dev.warpweft.client.PartShapes.Material;
import dev.warpweft.loom.Loom;
import dev.warpweft.weave.ThreadColors;
import dev.warpweft.weave.Weave;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/**
 * Everything on the loom that moves. This is how it weaves a row: some warp threads go up and the others go down, the
 * shuttle flies through the gap, the gap closes, and the beater pushes the new row against the cloth.
 */
public final class LoomShapes {

	// The loom from the side, in pixels. The front is at 16.
	static final float CLOTH_LEFT = 2;
	static final float CLOTH_RIGHT = 16 - CLOTH_LEFT;
	static final float COLUMN = (CLOTH_RIGHT - CLOTH_LEFT) / Weave.SIZE;
	private static final float THREAD_HEIGHT = 12;
	private static final float WARP_BEAM = 4;
	private static final float WIRES = 7;
	/** Where the cloth begins. */
	private static final float LAST_ROW = 11.5f;
	private static final float FRONT = 15.1f;

	/** Everything that decides what the loom looks like right now. */
	public record View(float progress, int rowsWoven, int card, long warp, int shuttleColor, Weave plannedCloth) {

		public static View of(Loom loom, float partialTicks) {
			return new View(loom.getProgress(partialTicks), loom.getRowsWoven(), loom.getCurrentCard(), loom.getVisibleWarp(),
				ThreadColors.rgb(loom.getShuttle()), loom.getPlannedCloth());
		}

		/** How many rows of cloth there are to see. The new one comes in while the beater pushes it. */
		float visibleRows() {
			return Math.min(rowsWoven + beat(progress), Weave.SIZE);
		}
	}

	private LoomShapes() {}

	/** Makes the front of the block +Z, and the left side -X, as seen by someone in front of it. */
	public static void faceFront(PoseStack ms, Direction facing) {
		ms.rotateAround(Axis.YP.rotationDegrees(-facing.toYRot()), 0.5f, 0.5f, 0.5f);
	}

	/** How far the warp threads are apart, from 0 to 1. */
	static float gap(float progress) {
		return ease(progress / 0.2f) * (1 - ease((progress - 0.7f) / 0.2f));
	}

	/** How far the beater pushed the new row, from 0 to 1. */
	public static float beat(float progress) {
		return ease((progress - 0.75f) / 0.25f);
	}

	/** How far a warp thread goes up or down, in pixels. */
	static float lift(float progress, int card, int column) {
		return gap(progress) * ((card >> column & 1) != 0 ? 1.6f : -1);
	}

	private static float ease(float t) {
		t = Mth.clamp(t, 0, 1);
		return t * t * (3 - 2 * t);
	}

	public static void drawParts(View loom, Corners corners) {
		PartShapes parts = new PartShapes(corners);
		for (int column = 0; column < Weave.SIZE; column++)
			drawWarpThread(loom, column, parts);
		drawShuttle(loom, parts);

		// The beater goes back a little when the next row opens.
		float back = 1 - ease((loom.progress - 0.97f) / 0.03f) * 0.2f;
		float beater = Mth.lerp(beat(loom.progress) * back, 8.1f, 10.6f);
		parts.of(Material.WOOD, 0xE0E0E0)
			.box(2.2f, 13.6f, beater, 13.8f, 14.4f, beater + 0.8f)
			.box(2.2f, 10.2f, beater, 13.8f, 10.8f, beater + 0.8f);
	}

	private static void drawWarpThread(View loom, int column, PartShapes parts) {
		float left = CLOTH_LEFT + column * COLUMN;
		float x = left + COLUMN / 2;
		float height = THREAD_HEIGHT + lift(loom.progress, loom.card, column);
		parts.of(Material.WOOL, ThreadColors.rgb(Weave.color(loom.warp, column)))
			.box(left, 9.2f, 1.2f, left + COLUMN, THREAD_HEIGHT, WARP_BEAM)
			.thread(x, 0.5f, THREAD_HEIGHT, WARP_BEAM, height, WIRES)
			.thread(x, 0.5f, height, WIRES, THREAD_HEIGHT, LAST_ROW)
			.thread(x, 0.5f, THREAD_HEIGHT, LAST_ROW, THREAD_HEIGHT, FRONT - 0.2f);
		// The wire that pulls it up. Without a head on top, it shouldn't stick out of the loom.
		parts.of(Material.METAL, 0xE8E8E8)
			.box(x - 0.1f, height - 1, WIRES - 0.1f, x + 0.1f, Math.min(height + 2.5f, 15.5f), WIRES + 0.1f);
	}

	/** The shuttle goes the other way every row. */
	private static void drawShuttle(View loom, PartShapes parts) {
		float flight = ease((loom.progress - 0.2f) / 0.45f);
		float beat = beat(loom.progress);
		boolean goesRight = loom.rowsWoven % 2 == 0;
		float x = Mth.lerp(goesRight ? flight : 1 - flight, 1.6f, 14.4f);
		parts.of(Material.WOOD, 0xFFFFFF)
			.box(x - 1.5f, 11.6f, 8.8f, x + 1.5f, 12.1f, 10.2f);
		parts.of(Material.WOOL, loom.shuttleColor)
			.box(x - 0.9f, 12.1f, 9.1f, x + 0.9f, 12.4f, 9.9f);
		if (flight == 0 || beat == 1)
			return;
		// The thread it leaves behind
		float start = goesRight ? CLOTH_LEFT : CLOTH_RIGHT;
		float end = Mth.clamp(x, CLOTH_LEFT, CLOTH_RIGHT);
		float z = Mth.lerp(beat, 9.5f, LAST_ROW);
		parts.box(Math.min(start, end), 11.9f, z - 0.2f, Math.max(start, end), 12.15f, z + 0.2f);
	}

	/** The finished part of the cloth. It goes from the last row to the front, and hangs down there. */
	public static void drawCloth(View loom, Corners corners) {
		float rows = loom.visibleRows();
		if (rows <= 0)
			return;
		float length = rows * COLUMN;
		float flat = Math.min(length, FRONT - LAST_ROW);
		float hanging = length - flat;
		float y = THREAD_HEIGHT + 0.06f;
		float vLast = v(rows);
		float vEdge = v(rows - flat / COLUMN);
		corners.add(CLOTH_LEFT, y, LAST_ROW + flat, -1, 0, vEdge, 0, 1, 0);
		corners.add(CLOTH_RIGHT, y, LAST_ROW + flat, -1, 1, vEdge, 0, 1, 0);
		corners.add(CLOTH_RIGHT, y, LAST_ROW, -1, 1, vLast, 0, 1, 0);
		corners.add(CLOTH_LEFT, y, LAST_ROW, -1, 0, vLast, 0, 1, 0);
		if (hanging <= 0)
			return;
		corners.add(CLOTH_LEFT, y - hanging, FRONT, -1, 0, v(0), 0, 0, 1);
		corners.add(CLOTH_RIGHT, y - hanging, FRONT, -1, 1, v(0), 0, 0, 1);
		corners.add(CLOTH_RIGHT, y, FRONT, -1, 1, vEdge, 0, 0, 1);
		corners.add(CLOTH_LEFT, y, FRONT, -1, 0, vEdge, 0, 0, 1);
	}

	private static float v(float row) {
		return 1 - row / Weave.SIZE;
	}
}
