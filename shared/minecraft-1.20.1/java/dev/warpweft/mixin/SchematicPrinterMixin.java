package dev.warpweft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.simibubi.create.content.schematics.SchematicPrinter;

import dev.warpweft.cloth.WovenClothBlockEntity;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * In Create for 1.20.1, a Schematicannon looks at a new, white cloth to find out which one it needs. This gives it the
 * one from the schematic. Later versions of Create do that themselves.
 */
@Mixin(value = SchematicPrinter.class, remap = false)
abstract class SchematicPrinterMixin {

	@Shadow
	private SchematicLevel blockReader;

	@Shadow
	public abstract BlockPos getCurrentTarget();

	/** Without "require", the game still starts if another version of Create does this differently. */
	@ModifyArg(method = "getCurrentRequirement", index = 1, require = 0,
		at = @At(value = "INVOKE",
			target = "Lcom/simibubi/create/foundation/utility/BlockHelper;prepareBlockEntityData"))
	private BlockEntity warpweft$useClothFromSchematic(BlockEntity empty) {
		return empty instanceof WovenClothBlockEntity
			&& blockReader.getBlockEntity(getCurrentTarget()) instanceof WovenClothBlockEntity cloth ? cloth : empty;
	}
}
