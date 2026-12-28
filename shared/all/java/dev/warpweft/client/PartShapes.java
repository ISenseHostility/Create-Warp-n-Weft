package dev.warpweft.client;

import net.minecraft.util.Mth;

/** Draws boxes and strips, measured in pixels, for the parts that move or change color. */
final class PartShapes {

	/** What a part is made of. All of these are next to each other in "textures/block/loom_parts.png". */
	enum Material {
		WOOL, WOOD, METAL
	}

	private static final float TEXTURE_WIDTH = 64;
	private static final float TEXTURE_HEIGHT = 16;

	private final Corners corners;
	private Material material = Material.WOOL;
	private int color = -1;

	// Turns everything around a line from left to right.
	private float turnY;
	private float turnZ;
	private float sin;
	private float cos = 1;

	PartShapes(Corners corners) {
		this.corners = corners;
	}

	PartShapes of(Material material, int rgb) {
		this.material = material;
		color = 0xFF000000 | rgb;
		return this;
	}

	PartShapes turnedAround(float y, float z, float degrees) {
		turnY = y;
		turnZ = z;
		sin = Mth.sin(degrees * Mth.DEG_TO_RAD);
		cos = Mth.cos(degrees * Mth.DEG_TO_RAD);
		return this;
	}

	PartShapes box(float x0, float y0, float z0, float x1, float y1, float z1) {
		quad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, x1 - x0, y1 - y0);
		quad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, x1 - x0, y1 - y0);
		quad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, z1 - z0, y1 - y0);
		quad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, z1 - z0, y1 - y0);
		quad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, x1 - x0, z1 - z0);
		quad(x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, x1 - x0, z1 - z0);
		return this;
	}

	/** A flat thread from (y0, z0) to (y1, z1). */
	PartShapes thread(float x, float width, float y0, float z0, float y1, float z1) {
		float left = x - width / 2;
		float right = x + width / 2;
		quad(left, y1, z1, right, y1, z1, right, y0, z0, left, y0, z0, 0, 1, 0, width, Math.abs(z1 - z0));
		return this;
	}

	private void quad(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx,
		float dy, float dz, float normalX, float normalY, float normalZ, float width, float height) {
		float u0 = material.ordinal() * 16 / TEXTURE_WIDTH;
		float u1 = u0 + Math.min(16, width) / TEXTURE_WIDTH;
		float v1 = Math.min(16, height) / TEXTURE_HEIGHT;
		corner(ax, ay, az, u0, v1, normalX, normalY, normalZ);
		corner(bx, by, bz, u1, v1, normalX, normalY, normalZ);
		corner(cx, cy, cz, u1, 0, normalX, normalY, normalZ);
		corner(dx, dy, dz, u0, 0, normalX, normalY, normalZ);
	}

	private void corner(float x, float y, float z, float u, float v, float normalX, float normalY, float normalZ) {
		float fromY = y - turnY;
		float fromZ = z - turnZ;
		corners.add(x, turnY + fromY * cos - fromZ * sin, turnZ + fromY * sin + fromZ * cos, color, u, v, normalX,
			normalY * cos - normalZ * sin, normalY * sin + normalZ * cos);
	}
}
