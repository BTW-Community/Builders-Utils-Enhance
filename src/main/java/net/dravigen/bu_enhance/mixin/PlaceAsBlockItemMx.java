package net.dravigen.bu_enhance.mixin;

import api.item.items.PlaceAsBlockItem;
import net.dravigen.bu_enhance.enhancements.Enhancements;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.ItemStack;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlaceAsBlockItem.class)
public class PlaceAsBlockItemMx {
	@Redirect(method = "onItemUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/World;setBlockAndMetadataWithNotify(IIIII)Z"))
	private boolean noUpdate(World instance, int x, int y, int z, int iBlockID, int iMetadata, ItemStack itemStack,
			EntityPlayer player, World world, int i, int j, int k, int iFacing, float fClickX, float fClickY,
			float fClickZ) {
		return instance.setBlock(x,
								 y,
								 z,
								 iBlockID,
								 iMetadata,
								 (Enhancements.getBool(player, Enhancements.NO_UPDATE) ? 2 : 3));
	}
}
