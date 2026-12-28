package dev.warpweft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.warpweft.version.Vertices;

/** Sends corners to the video card. */
public record VertexCorners(VertexConsumer vertices, PoseStack.Pose pose, int light, int overlay) implements Corners {

	@Override
	public void add(float x, float y, float z, int color, float u, float v, float normalX, float normalY, float normalZ) {
		Vertices.add(vertices, pose, x / 16, y / 16, z / 16, color, u, v, light, overlay, normalX, normalY, normalZ);
	}
}
