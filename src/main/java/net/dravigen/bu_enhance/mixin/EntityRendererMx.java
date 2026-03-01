package net.dravigen.bu_enhance.mixin;

import net.dravigen.bu_enhance.enhancements.Enhancements;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMx {
	@Shadow
	private Minecraft mc;
	
	@Shadow
	@Final
	private DynamicTexture lightmapTexture;
	
	@Redirect(method = "updateFogColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityLivingBase;isPotionActive(Lnet/minecraft/src/Potion;)Z", ordinal = 1))
	private boolean vanillaNV(EntityLivingBase instance, Potion par1Potion) {
		if (Enhancements.getBool(this.mc.thePlayer, Enhancements.TRUE_NIGHT_VISION)) {
			return false;
		}
		
		return instance.isPotionActive(par1Potion);
	}
	
	@Inject(method = "modUpdateLightmapOverworld", at = @At(value = "TAIL"))
	private void disableRedGlint(WorldClient world, float fPartialTicks, CallbackInfo ci) {
		if (this.mc.thePlayer.isPotionActive(Potion.nightVision) &&
				Enhancements.getBool(this.mc.thePlayer, Enhancements.TRUE_NIGHT_VISION)) {
			int[] numbers = new int[256];
			Arrays.fill(numbers, -1);
			
			TextureUtil.uploadTexture(this.lightmapTexture.getGlTextureId(), numbers, 16, 16);
		}
	}
}
