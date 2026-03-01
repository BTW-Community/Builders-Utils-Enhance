package net.dravigen.bu_enhance.mixin;

import net.dravigen.bu_enhance.enhancements.Enhancements;
import net.minecraft.src.Entity;
import net.minecraft.src.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(Entity.class)
public abstract class EntityMx {
	@Inject(method = "applyEntityCollision", at = @At("HEAD"), cancellable = true)
	private void disableECollisionIfNoClip(Entity par1Entity, CallbackInfo ci) {
		if (par1Entity instanceof EntityPlayer player && Enhancements.getBool(player, Enhancements.NO_CLIP)) {
			ci.cancel();
		}
	}
	
	@Inject(method = "isEntityInsideOpaqueBlock(Z)Z", at = @At(value = "HEAD"), cancellable = true)
	private void disableBlockOcclusion(boolean checkFeet, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof EntityPlayer player && Enhancements.getBool(player, Enhancements.NO_CLIP)) {
			cir.setReturnValue(false);
		}
	}
}
