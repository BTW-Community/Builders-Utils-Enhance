package net.dravigen.bu_enhance.mixin;

import net.dravigen.bu_enhance.enhancements.Enhancements;
import net.minecraft.src.EntityPlayerMP;
import net.minecraft.src.ItemInWorldManager;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemInWorldManager.class)
public abstract class ItemInWorldManagerMx {
	@Shadow
	public EntityPlayerMP thisPlayerMP;
	
	@Redirect(method = "removeBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/World;setBlockToAir(III)Z"))
	private boolean noUpdate(World instance, int x, int y, int z) {
		return instance.setBlock(x, y, z, 0, 0, (Enhancements.getBool(thisPlayerMP, Enhancements.NO_UPDATE) ? 2 : 3));
	}
}
