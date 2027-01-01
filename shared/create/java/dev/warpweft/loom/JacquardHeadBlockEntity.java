package dev.warpweft.loom;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import dev.warpweft.ModContent;
import dev.warpweft.save.SaveReader;
import dev.warpweft.save.SaveWriter;
import dev.warpweft.version.ItemData;
import dev.warpweft.version.VersionedBlockEntity;
import dev.warpweft.weave.CardChain;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Holds the punch cards. The loom below reads them. */
public class JacquardHeadBlockEntity extends VersionedBlockEntity implements IHaveGoggleInformation {

	private ItemStack cards = ItemStack.EMPTY;

	public JacquardHeadBlockEntity(BlockPos pos, BlockState state) {
		super(ModContent.JACQUARD_HEAD_BE.get(), pos, state);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

	public ItemStack getCards() {
		return cards;
	}

	public void setCards(ItemStack cards) {
		this.cards = cards;
		notifyUpdate();
	}

	/** What is on the cards, or null if there are none. */
	public CardChain getChain() {
		return cards.isEmpty() ? null : ItemData.getCards(cards);
	}

	/** The loom below, or null if there is none. */
	public Loom findLoom() {
		return level != null && level.getBlockEntity(worldPosition.below()) instanceof PowerLoomBlockEntity block
			? block.loom
			: null;
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		HeadTooltip.add(tooltip, this);
		return true;
	}

	@Override
	protected void save(SaveWriter writer) {
		writer.put("Cards", ItemData.STACK_CODEC, cards);
	}

	@Override
	protected void load(SaveReader reader) {
		cards = reader.get("Cards", ItemData.STACK_CODEC, ItemStack.EMPTY);
	}

	@Override
	public void destroy() {
		super.destroy();
		Block.popResource(level, worldPosition, cards);
	}
}
