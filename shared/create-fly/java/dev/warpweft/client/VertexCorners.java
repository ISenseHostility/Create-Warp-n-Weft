package dev.warpweft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** Sends corners to the video card. */
public record VertexCorners(VertexConsumer vertices, PoseStack.Pose pose, int light, int overlay) implements Corners {

	@Override
	public void add(float x, float y, float z, int color, float u, float v, float normalX, float normalY, float normalZ) {
		vertices.addVertex(pose, x / 16, y / 16, z / 16)
			.setColor(color)
			.setUv(u, v)
			.setOverlay(overlay)
			.setLight(light)
			.setNormal(pose, normalX, normalY, normalZ);
	}
}
