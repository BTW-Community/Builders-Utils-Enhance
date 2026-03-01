package net.dravigen.bu_enhance.mixin;

import net.dravigen.bu_enhance.enhancements.Enhancements;
import net.minecraft.src.*;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerControllerMP.class)
public abstract class PlayerControllerMPMx {
	@Shadow
	@Final
	private Minecraft mc;
	
	@Shadow
	private int blockHitDelay;
	@Shadow
	@Final
	private NetClientHandler netClientHandler;
	
	@Shadow
	protected abstract void syncCurrentPlayItem();
	
	@ModifyConstant(method = "getBlockReachDistance", constant = @Constant(floatValue = 5.0f))
	private float modifyCreativeReach(float constant) {
		return (float) Enhancements.getDouble(this.mc.thePlayer, Enhancements.REACH);
	}
	
	@Redirect(method = "onPlayerDamageBlock", at = @At(value = "FIELD", target = "Lnet/minecraft/src/PlayerControllerMP;blockHitDelay:I", opcode = Opcodes.GETFIELD))
	private int disableBreakCooldown(PlayerControllerMP instance, int value) {
		return Enhancements.getBool(this.mc.thePlayer, Enhancements.INSTA_BREAK) ? 0 : this.blockHitDelay;
	}
	
	@Inject(method = "onPlayerRightClick", at = @At("HEAD"), cancellable = true)
	private void replaceModeHandle(EntityPlayer par1EntityPlayer, World par2World, ItemStack par3ItemStack, int par4,
			int par5, int par6, int par7, Vec3 par8Vec3, CallbackInfoReturnable<Boolean> cir) {
		if (Enhancements.getBool(par1EntityPlayer, Enhancements.REPLACE_MODE)) {
			cir.cancel();
			
			this.syncCurrentPlayItem();
			float var9 = (float) par8Vec3.xCoord - (float) par4;
			float var10 = (float) par8Vec3.yCoord - (float) par5;
			float var11 = (float) par8Vec3.zCoord - (float) par6;
			
			this.netClientHandler.addToSendQueue(new Packet15Place(par4,
																   par5,
																   par6,
																   par7,
																   par1EntityPlayer.inventory.getCurrentItem(),
																   var9,
																   var10,
																   var11));
			
			par1EntityPlayer.swingItem();
		}
	}
}
