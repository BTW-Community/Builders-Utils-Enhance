package net.dravigen.bu_enhance.mixin;

import net.dravigen.bu_enhance.enhancements.Enhancements;
import net.minecraft.src.AbstractClientPlayer;
import net.minecraft.src.EntityPlayerSP;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPlayerSP.class)
public abstract class EntityPlayerSPMx extends AbstractClientPlayer {
	public EntityPlayerSPMx(World par1World, String par2Str) {
		super(par1World, par2Str);
	}
	
	@Inject(method = "pushOutOfBlocks", at = @At("HEAD"), cancellable = true)
	private void disablePushOut(double par1, double par3, double par5, CallbackInfoReturnable<Boolean> cir) {
		if (Enhancements.getBool(this, Enhancements.NO_CLIP)) {
			cir.setReturnValue(false);
		}
	}
}
