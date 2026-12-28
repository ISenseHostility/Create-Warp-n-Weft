package dev.warpweft.version;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** Sending corners to the video card, which is written differently in other versions of Minecraft. */
public final class Vertices {

	private Vertices() {}

	public static void add(VertexConsumer vertices, PoseStack.Pose pose, float x, float y, float z, int color, float u,
		float v, int light, int overlay, float normalX, float normalY, float normalZ) {
		vertices.vertex(pose.pose(), x, y, z)
			.color(color)
			.uv(u, v)
			.overlayCoords(overlay)
			.uv2(light)
			.normal(pose.normal(), normalX, normalY, normalZ)
			.endVertex();
	}
}
