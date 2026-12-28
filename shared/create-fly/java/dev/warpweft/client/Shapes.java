package dev.warpweft.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Hands shapes to the game, which draws them later. */
final class Shapes {

	private Shapes() {}

	static void submit(Consumer<Corners> shape, Identifier texture, PoseStack ms, SubmitNodeCollector collector, int light,
		int overlay) {
		collector.submitCustomGeometry(ms, RenderTypes.entityCutout(texture),
			(pose, vertices) -> shape.accept(new VertexCorners(vertices, pose, light, overlay)));
	}
}
