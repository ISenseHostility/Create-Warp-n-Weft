package dev.warpweft.client.ponder;

import java.util.List;
import java.util.function.Consumer;

import com.zurrtum.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.zurrtum.create.client.foundation.ponder.CreateSceneBuilder;
import com.zurrtum.create.client.infrastructure.ponder.AllCreatePonderTags;

import dev.warpweft.WarpWeft;
import com.zurrtum.create.catnip.math.Pointing;
import com.zurrtum.create.client.ponder.api.element.InputElementBuilder;
import com.zurrtum.create.client.ponder.api.registration.PonderPlugin;
import com.zurrtum.create.client.ponder.api.registration.PonderSceneRegistrationHelper;
import com.zurrtum.create.client.ponder.api.registration.PonderTagRegistrationHelper;
import com.zurrtum.create.client.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** Tells Ponder about the {@link Scenes}. */
public class WarpWeftPonder implements PonderPlugin {

	@Override
	public String getModId() {
		return WarpWeft.ID;
	}

	@Override
	public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {
		for (Scenes.Scene scene : Scenes.ALL) {
			List<Identifier> items = scene.items()
				.stream()
				.map(WarpWeft::id)
				.toList();
			helper.forComponents(items)
				.addStoryBoard(scene.name(), (builder, util) -> scene.play()
					.accept(new PonderStage(scene.name(), new CreateSceneBuilder(builder), util)));
		}
	}

	@Override
	public void registerTags(PonderTagRegistrationHelper<Identifier> helper) {
		helper.addTagToComponent(WarpWeft.id("card_reader"), AllCreatePonderTags.REDSTONE);
		for (String machine : List.of("power_loom", "card_reader"))
			helper.addTagToComponent(WarpWeft.id(machine), AllCreatePonderTags.KINETIC_APPLIANCES);
	}

	private record PonderStage(String name, CreateSceneBuilder scene, SceneBuildingUtil util) implements Stage {

		@Override
		public void start() {
			// The real texts are in the language file.
			scene.title(name, "");
			scene.configureBasePlate(0, 0, 5);
			scene.scaleSceneView(1.3f);
			scene.showBasePlate();
			scene.idle(10);
		}

		@Override
		public void show(BlockPos from, BlockPos to, Direction moveTo) {
			scene.world()
				.showSection(util.select()
					.fromTo(from, to), moveTo);
		}

		@Override
		public void idle(int ticks) {
			scene.idle(ticks);
		}

		@Override
		public void turn(BlockPos from, BlockPos to, float speed) {
			scene.world()
				.setKineticSpeed(util.select()
					.fromTo(from, to), speed);
		}

		@Override
		public void startSaying(Vec3 at, int ticks) {
			scene.overlay()
				.showText(ticks - 10)
				.attachKeyFrame()
				.text("")
				.pointAt(at)
				.placeNearTarget();
		}

		@Override
		public void showRightClick(Vec3 at, ItemStack held, int ticks) {
			InputElementBuilder input = scene.overlay()
				.showControls(at, Pointing.DOWN, ticks)
				.rightClick();
			if (!held.isEmpty())
				input.withItem(held);
		}

		@Override
		public <T extends BlockEntity> void change(BlockPos pos, Class<T> type, Consumer<T> change) {
			scene.world()
				.modifyBlockEntity(pos, type, change);
		}

		@Override
		public void showSignal(BlockPos wire, BlockPos nixieTube, int strength) {
			scene.world()
				.modifyBlock(wire, state -> state.setValue(BlockStateProperties.POWER, strength), false);
			scene.world()
				.modifyBlockEntityNBT(util.select()
					.position(nixieTube), NixieTubeBlockEntity.class, data -> data.putInt("RedstoneStrength", strength));
		}

		@Override
		public void dropFromFunnel(BlockPos funnel, ItemStack stack) {
			scene.world()
				.flapFunnel(funnel, true);
			scene.world()
				.createItemEntity(Vec3.atCenterOf(funnel), new Vec3(0, 0, -0.1), stack);
		}

		@Override
		public void finish() {
			scene.markAsFinished();
		}
	}
}
