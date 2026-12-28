package dev.warpweft.client;

import java.util.function.Consumer;

import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;

import dev.warpweft.version.ItemData;
import dev.warpweft.weave.Weave;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;

/** Shows the pattern of the cloth, instead of a normal icon. */
class ClothItemRenderer implements SpecialModelRenderer<Weave> {

	@Override
	public Weave extractArgument(ItemStack stack) {
		return ItemData.getWeave(stack);
	}

	@Override
	public void submit(@Nullable Weave weave, PoseStack ms, SubmitNodeCollector collector, int light, int overlay,
		boolean hasFoil, int outlineColor) {
		Shapes.submit(corners -> ClothShapes.draw(ClothShapes.ITEM_BACK, ClothShapes.ITEM_FRONT, corners),
			Textures.GENERATED.cloth(weave == null ? Weave.PLAIN : weave), ms, collector, light, overlay);
	}

	@Override
	public void getExtents(Consumer<Vector3fc> output) {
		output.accept(new Vector3f(0, 0, ClothShapes.ITEM_BACK / 16));
		output.accept(new Vector3f(1, 1, ClothShapes.ITEM_FRONT / 16));
	}

	/** What "items/woven_cloth.json" asks for. */
	record Unbaked() implements SpecialModelRenderer.Unbaked<Weave> {

		static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

		@Override
		public SpecialModelRenderer<Weave> bake(BakingContext context) {
			return new ClothItemRenderer();
		}

		@Override
		public MapCodec<Unbaked> type() {
			return CODEC;
		}
	}
}
