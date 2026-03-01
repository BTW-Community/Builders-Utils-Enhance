package net.dravigen.bu_enhance.mixin;

import net.dravigen.bu_enhance.enhancements.Enhancements;
import net.minecraft.src.EntityLivingBase;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.PlayerCapabilities;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public abstract class EntityPlayerMx extends EntityLivingBase {
	@Shadow
	public PlayerCapabilities capabilities;
	@Unique
	private boolean wasNoClip = false;
	
	public EntityPlayerMx(World par1World) {
		super(par1World);
		this.noClip = true;
	}
	
	@Inject(method = "onUpdate", at = @At("HEAD"))
	private void a(CallbackInfo ci) {
		if (Enhancements.getBool((EntityPlayer) (Object) this, Enhancements.NO_CLIP)) {
			this.noClip = true;
			this.capabilities.isFlying = true;
			this.onGround = false;
			this.wasNoClip = true;
		}
		else if (this.wasNoClip) {
			this.noClip = false;
			this.wasNoClip = false;
		}
	}
	
	@Redirect(method = "moveEntityWithHeading", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/PlayerCapabilities;getFlySpeed()F"))
	private float modifySprintFlightSpeed(PlayerCapabilities instance) {
		return (float) Enhancements.getDouble((EntityPlayer) (Object) this, Enhancements.FLIGHT_SPEED) * 0.05f;
	}
	
	@Inject(method = "moveEntityWithHeading", at = @At("HEAD"))
	private void handleDisabledMomentum(float par1, float par2, CallbackInfo ci) {
		if (!this.capabilities.isFlying) return;
		
		EntityPlayer player = (EntityPlayer) (Object) this;
		double flightSpeed = Enhancements.getDouble(player, Enhancements.FLIGHT_SPEED);
		
		if (this.isJumping && !this.isSneaking()) {
			this.motionY = flightSpeed * 0.3;
		}
		else if (!this.isJumping && this.isSneaking()) {
			this.motionY = -flightSpeed * 0.3;
		}
		
		if (Enhancements.getBool(player, Enhancements.NO_MOMENTUM)) {
			if (this.moveStrafing == 0 &&
					this.moveForward == 0 &&
					(this.isJumping && this.isSneaking() || !this.isJumping && !this.isSneaking())) {
				this.motionX *= 0.3;
				this.motionY *= 0.3;
				this.motionZ *= 0.3;
			}
		}
	}
}
