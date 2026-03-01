package net.dravigen.bu_enhance.mixin;

import net.dravigen.bu_enhance.enhancements.Enhancements;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMx {
	@Shadow
	public EntityClientPlayerMP thePlayer;
	@Shadow
	private int rightClickDelayTimer;
	
	@Redirect(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/NetClientHandler;addToSendQueue(Lnet/minecraft/src/Packet;)V", ordinal = 1))
	private void disableBaseGameSwitch(NetClientHandler instance, Packet par1Packet) {
	}
	
	@Inject(method = "runTick", at = @At("HEAD"))
	private void disableRightClickCooldown(CallbackInfo ci) {
		this.rightClickDelayTimer = Enhancements.getBool(thePlayer, Enhancements.INSTA_PLACE)
									? 0
									: this.rightClickDelayTimer;
		
		if (this.rightClickDelayTimer != 0 && this.thePlayer != null) {
			if (this.thePlayer.getHeldItem() != null) {
				this.rightClickDelayTimer = this.thePlayer.getHeldItem().itemID == Item.swordWood.itemID
											? 0
											: this.rightClickDelayTimer;
			}
		}
	}
}
