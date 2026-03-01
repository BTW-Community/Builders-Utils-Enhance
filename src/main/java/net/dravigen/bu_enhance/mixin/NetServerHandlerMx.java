package net.dravigen.bu_enhance.mixin;

import net.dravigen.bu_enhance.enhancements.Enhancements;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(NetServerHandler.class)
public class NetServerHandlerMx {
	@Shadow
	public EntityPlayerMP playerEntity;
	
	@Inject(method = "getCollidingBoundingBoxesIgnoreSpecifiedEntities", at = @At("RETURN"), cancellable = true)
	private void disableCollision(World world, Entity entity, AxisAlignedBB par2AxisAlignedBB,
			CallbackInfoReturnable<List<AxisAlignedBB>> cir) {
		if (entity instanceof EntityPlayer player && Enhancements.getBool(player, Enhancements.NO_CLIP)) {
			cir.setReturnValue(new ArrayList<>());
		}
	}
	
	@ModifyConstant(method = "handleBlockDig", constant = @Constant(doubleValue = 36.0))
	private double disableBreakDistanceLimit(double constant) {
		if (Enhancements.getDouble(this.playerEntity, Enhancements.REACH) > 5) {
			return 999999;
		}
		
		return constant;
	}
	
	@Redirect(method = "handlePlace", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityPlayerMP;getDistanceSq(DDD)D"))
	private double disableDistanceLimitPlace(EntityPlayerMP instance, double x, double y, double z) {
		if (Enhancements.getDouble(this.playerEntity, Enhancements.REACH) > 5) {
			return 0;
		}
		
		return this.playerEntity.getDistanceSq(x, y, z);
	}
	
	@Redirect(method = "handlePlace", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/ItemInWorldManager;activateBlockOrUseItem(Lnet/minecraft/src/EntityPlayer;Lnet/minecraft/src/World;Lnet/minecraft/src/ItemStack;IIIIFFF)Z"))
	private boolean replaceBlock(ItemInWorldManager instance, EntityPlayer player, World world, ItemStack stack, int x,
			int y, int z, int direction, float xOff, float yOff, float zOff) {
		if (Enhancements.getBool(player, Enhancements.REPLACE_MODE)) {
			world.setBlockToAir(x, y, z);
		}
		
		return instance.activateBlockOrUseItem(player, world, stack, x, y, z, direction, xOff, yOff, zOff);
	}
}
