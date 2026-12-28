package dev.warpweft.client;

/** Receives the corners of everything that gets drawn, four for each side. */
public interface Corners {

	/**
	 * @param x in pixels, so 16 is one block
	 * @param color with how solid it is in the highest bits, like 0xFFFFFFFF
	 * @param u where on the texture, from 0 to 1
	 */
	void add(float x, float y, float z, int color, float u, float v, float normalX, float normalY, float normalZ);
}
