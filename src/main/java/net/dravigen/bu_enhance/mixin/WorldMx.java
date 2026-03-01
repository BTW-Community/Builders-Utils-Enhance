package net.dravigen.bu_enhance.mixin;

import net.dravigen.bu_enhance.enhancements.Enhancements;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.List;

@Mixin(World.class)
public abstract class WorldMx {
	
	@Redirect(method = "getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/src/Entity;Lnet/minecraft/src/AxisAlignedBB;Lnet/minecraft/src/IEntitySelector;)Ljava/util/List;", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Chunk;getEntitiesWithinAABBForEntity(Lnet/minecraft/src/Entity;Lnet/minecraft/src/AxisAlignedBB;Ljava/util/List;Lnet/minecraft/src/IEntitySelector;)V"))
	private void removeNoClipPlayerFromEntitiesWithin(Chunk chunk, Entity entity, AxisAlignedBB bb, List list,
			IEntitySelector entitySelector) {
		chunk.getEntitiesWithinAABBForEntity(entity, bb, list, entitySelector);
		
		List toRemove = new ArrayList<>();
		
		for (Object o : list) {
			if (o instanceof EntityPlayer player && Enhancements.getBool(player, Enhancements.NO_CLIP)) {
				toRemove.add(o);
			}
		}
		
		list.removeAll(toRemove);
	}
	
	@Redirect(method = "selectEntitiesWithinAABB", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Chunk;getEntitiesOfTypeWithinAAAB(Ljava/lang/Class;Lnet/minecraft/src/AxisAlignedBB;Ljava/util/List;Lnet/minecraft/src/IEntitySelector;)V"))
	private void removeNoClipPlayerFromEntitiesSelection(Chunk chunk, Class aClass, AxisAlignedBB bb, List list,
			IEntitySelector entitySelector) {
		chunk.getEntitiesOfTypeWithinAAAB(aClass, bb, list, entitySelector);
		
		List toRemove = new ArrayList<>();
		
		for (Object o : list) {
			if (o instanceof EntityPlayer player && Enhancements.getBool(player, Enhancements.NO_CLIP)) {
				toRemove.add(o);
			}
		}
		
		list.removeAll(toRemove);
	}
}
