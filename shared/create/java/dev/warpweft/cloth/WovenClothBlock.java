package dev.warpweft.cloth;

import java.util.List;

import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.StrictNbtStackRequirement;
import com.simibubi.create.foundation.block.IBE;

import dev.warpweft.ModContent;
import dev.warpweft.version.ItemData;
import dev.warpweft.version.VersionedBlock;
import dev.warpweft.weave.Weave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Cloth on a wall, floor or ceiling. Put more of them next to each other for a larger picture. */
public class WovenClothBlock extends VersionedBlock implements IBE<WovenClothBlockEntity>, IWrenchable,
	SpecialBlockItemRequirement {

	public WovenClothBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(ClothPlacement.FACE, AttachFace.WALL)
			.setValue(ClothPlacement.FACING, Direction.NORTH));
	}

	public static Properties clothProperties() {
		return Properties.of()
			.mapColor(MapColor.WOOL)
			.strength(0.2f)
			.sound(SoundType.WOOL)
			.noCollission()
			.noOcclusion()
			.ignitedByLava()
			.pushReaction(PushReaction.DESTROY);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder.add(ClothPlacement.FACE, ClothPlacement.FACING));
	}

	// Hanging it up and taking it down

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return ClothPlacement.find(defaultBlockState(), context);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		// Create can also build a schematic without an item. The pattern then comes from the schematic.
		if (stack != null && stack.is(asItem()))
			withBlockEntityDo(level, pos, cloth -> cloth.setWeave(ItemData.getWeave(stack)));
	}

	/** A Schematicannon only uses cloth with the same picture, and not just any cloth. */
	@Override
	public ItemRequirement getRequiredItems(BlockState state, BlockEntity blockEntity) {
		Weave weave = blockEntity instanceof WovenClothBlockEntity cloth ? cloth.getWeave() : Weave.PLAIN;
		return new ItemRequirement(new StrictNbtStackRequirement(ItemData.cloth(weave), ItemUseType.CONSUME));
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return ClothPlacement.holds(state, level, pos);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
		BlockPos pos, BlockPos neighborPos) {
		return direction == ClothPlacement.front(state)
			.getOpposite() && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
	}

	/** The item has to remember the pattern, which a loot table can't do in the same way in every version. */
	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		return params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof WovenClothBlockEntity cloth
			? List.of(ItemData.cloth(cloth.getWeave()))
			: List.of();
	}

	@Override
	protected ItemStack getPickedItem(BlockGetter level, BlockPos pos) {
		return getBlockEntityOptional(level, pos).map(cloth -> ItemData.cloth(cloth.getWeave()))
			.orElse(ItemStack.EMPTY);
	}

	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
		IBE.onRemove(state, level, pos, newState);
	}

	@Override
	protected InteractionResult onUse(Level level, BlockPos pos, Player player, InteractionHand hand) {
		return InteractionResult.PASS;
	}

	/** Turning it would make it fall off the wall. */
	@Override
	public InteractionResult onWrenched(BlockState state, UseOnContext context) {
		return InteractionResult.PASS;
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(ClothPlacement.FACING, rotation.rotate(state.getValue(ClothPlacement.FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(ClothPlacement.FACING)));
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return ClothPlacement.shape(state);
	}

	@Override
	public Class<WovenClothBlockEntity> getBlockEntityClass() {
		return WovenClothBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends WovenClothBlockEntity> getBlockEntityType() {
		return ModContent.WOVEN_CLOTH_BE.get();
	}
}
