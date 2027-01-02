package dev.warpweft.client.ponder;

import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/** What the {@link Scenes} are played on. Create and Create Fly each have their own Ponder for that. */
public interface Stage {

	/** Shows the floor. */
	void start();

	/** These blocks move in from the other side. */
	void show(BlockPos from, BlockPos to, Direction moveTo);

	void idle(int ticks);

	void turn(BlockPos from, BlockPos to, float speed);

	/** Shows the next text from the language file next to this place, and waits until it is gone. */
	default void say(Vec3 at, int ticks) {
		startSaying(at, ticks);
		idle(ticks);
	}

	/** Shows that text while other things go on. */
	void startSaying(Vec3 at, int ticks);

	/** Shows that you have to right-click there, with this item if there is one. */
	void showRightClick(Vec3 at, ItemStack held, int ticks);

	<T extends BlockEntity> void change(BlockPos pos, Class<T> type, Consumer<T> change);

	/** Gives redstone this strength, and shows it on a Nixie Tube. In here that doesn't happen by itself. */
	void showSignal(BlockPos wire, BlockPos nixieTube, int strength);

	/** A funnel that faces north drops this. */
	void dropFromFunnel(BlockPos funnel, ItemStack stack);

	void finish();
}
