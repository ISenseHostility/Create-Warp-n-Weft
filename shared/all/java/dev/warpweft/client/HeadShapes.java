package dev.warpweft.client;

import dev.warpweft.client.PartShapes.Material;
import dev.warpweft.loom.JacquardHeadBlockEntity;
import dev.warpweft.loom.Loom;
import dev.warpweft.weave.CardChain;
import dev.warpweft.weave.Weave;
import net.minecraft.util.Mth;

/** The loop of cards, which moves one card further every row, and the hooks that pull the warp threads up. */
public final class HeadShapes {

	// The loop has two straight sides, and half a circle at the top and the bottom. In pixels.
	private static final float LOOP_Z = 13;
	private static final float LOOP_TOP = 12.5f;
	private static final float LOOP_BOTTOM = 2.5f;
	private static final float RADIUS = 2;
	private static final float STRAIGHT = LOOP_TOP - LOOP_BOTTOM;
	private static final float ARC = Mth.PI * RADIUS;
	private static final float LOOP = 2 * (STRAIGHT + ARC);

	private static final int VISIBLE_CARDS = 12;
	private static final float SPACING = LOOP / VISIBLE_CARDS;
	private static final float HALF_CARD = SPACING * 0.46f;

	/**
	 * Everything that decides what the head looks like right now.
	 *
	 * @param card the one that decides which hooks go up, or 0 without cards
	 * @param cards null if there are none
	 */
	public record View(float progress, int rowsWoven, int card, CardChain cards) {

		public static View of(JacquardHeadBlockEntity head, float partialTicks) {
			CardChain cards = head.getChain();
			Loom loom = head.findLoom();
			return loom == null ? new View(0, 0, 0, cards)
				: new View(loom.getProgress(partialTicks), loom.getRowsWoven(), cards == null ? 0 : loom.getCurrentCard(), cards);
		}
	}

	private HeadShapes() {}

	public static void drawParts(View head, Corners corners) {
		PartShapes hooks = new PartShapes(corners).of(Material.METAL, 0xE8E8E8);
		for (int column = 0; column < Weave.SIZE; column++) {
			float x = LoomShapes.CLOTH_LEFT + (column + 0.5f) * LoomShapes.COLUMN;
			float lift = LoomShapes.lift(head.progress, head.card, column);
			hooks.box(x - 0.1f, -1 + lift, 6.9f, x + 0.1f, 11 + lift, 7.1f);
			hooks.box(x - 0.25f, 9 + lift, 6.7f, x + 0.25f, 9.5f + lift, 7.3f);
		}
		drawRoll(head.progress, corners);
	}

	/** The square roll that the cards go over. It has four sides, so one card is a quarter turn. */
	static void drawRoll(float progress, Corners corners) {
		new PartShapes(corners).of(Material.WOOD, 0xFFFFFF)
			.turnedAround(LOOP_TOP, LOOP_Z, -90 * LoomShapes.beat(progress))
			.box(1.5f, LOOP_TOP - 1.3f, LOOP_Z - 1.3f, 14.5f, LOOP_TOP + 1.3f, LOOP_Z + 1.3f);
	}

	/** Only if there are cards. */
	public static void drawCards(View head, Corners corners) {
		int size = head.cards.size();
		float turn = LoomShapes.beat(head.progress);
		for (int i = 0; i < VISIBLE_CARDS; i++) {
			// How far this card is from the hooks. They read the one behind the roll.
			float way = Mth.positiveModulo((i - turn) * SPACING, LOOP);
			float y;
			float z;
			// Where the outside of the loop is: 0 is behind it, and from there it goes over the top to the front.
			float angle;
			if (way < ARC) {
				angle = way / RADIUS;
				y = LOOP_TOP + RADIUS * Mth.sin(angle);
				z = LOOP_Z - RADIUS * Mth.cos(angle);
			} else if (way < ARC + STRAIGHT) {
				angle = Mth.PI;
				y = LOOP_TOP - (way - ARC);
				z = LOOP_Z + RADIUS;
			} else if (way < 2 * ARC + STRAIGHT) {
				angle = Mth.PI + (way - ARC - STRAIGHT) / RADIUS;
				y = LOOP_BOTTOM + RADIUS * Mth.sin(angle);
				z = LOOP_Z - RADIUS * Mth.cos(angle);
			} else {
				angle = 0;
				y = LOOP_BOTTOM + (way - 2 * ARC - STRAIGHT);
				z = LOOP_Z - RADIUS;
			}
			float normalY = Mth.sin(angle);
			float normalZ = -Mth.cos(angle);
			float halfY = Mth.cos(angle) * HALF_CARD;
			float halfZ = Mth.sin(angle) * HALF_CARD;

			int card = Math.floorMod(head.rowsWoven + i, size);
			float v0 = card / (float) size;
			float v1 = (card + 1) / (float) size;
			corners.add(LoomShapes.CLOTH_LEFT, y + halfY, z + halfZ, -1, 0, v1, 0, normalY, normalZ);
			corners.add(LoomShapes.CLOTH_RIGHT, y + halfY, z + halfZ, -1, 1, v1, 0, normalY, normalZ);
			corners.add(LoomShapes.CLOTH_RIGHT, y - halfY, z - halfZ, -1, 1, v0, 0, normalY, normalZ);
			corners.add(LoomShapes.CLOTH_LEFT, y - halfY, z - halfZ, -1, 0, v0, 0, normalY, normalZ);
		}
	}
}
