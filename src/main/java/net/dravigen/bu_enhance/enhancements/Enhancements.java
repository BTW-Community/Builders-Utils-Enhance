package net.dravigen.bu_enhance.enhancements;

import api.item.items.PlaceAsBlockItem;
import api.world.data.DataEntry;
import api.world.data.DataProvider;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.ItemStack;
import net.minecraft.src.NBTTagCompound;

import java.util.HashMap;
import java.util.Map;

public class Enhancements {
	private static final String NO_CLIP_NAME = "noClip";
	public static final DataEntry.PlayerDataEntry<Boolean> NO_CLIP = registerBool(NO_CLIP_NAME, false);
	private static final String INSTA_BREAK_NAME = "instaBreak";
	public static final DataEntry.PlayerDataEntry<Boolean> INSTA_BREAK = registerBool(INSTA_BREAK_NAME, false);
	private static final String INSTA_PLACE_NAME = "instaPlace";
	public static final DataEntry.PlayerDataEntry<Boolean> INSTA_PLACE = registerBool(INSTA_PLACE_NAME, false);
	private static final String NO_MOMENTUM_NAME = "noMomentum";
	public static final DataEntry.PlayerDataEntry<Boolean> NO_MOMENTUM = registerBool(NO_MOMENTUM_NAME, false);
	private static final String EXTRA_TOOL_TIPS_NAME = "extraToolTips";
	public static final DataEntry.PlayerDataEntry<Boolean> EXTRA_TOOL_TIPS = registerBool(EXTRA_TOOL_TIPS_NAME, false);
	private static final String TRUE_NIGHT_VISION_NAME = "trueNightVision";
	public static final DataEntry.PlayerDataEntry<Boolean> TRUE_NIGHT_VISION = registerBool(TRUE_NIGHT_VISION_NAME,
																							false);
	private static final String NO_UPDATE_NAME = "noUpdate";
	public static final DataEntry.PlayerDataEntry<Boolean> NO_UPDATE = registerBool(NO_UPDATE_NAME, false);
	private static final String REPLACE_MODE_NAME = "replaceMode";
	public static final DataEntry.PlayerDataEntry<Boolean> REPLACE_MODE = registerBool(REPLACE_MODE_NAME, false);
	private static final String REACH_NAME = "reach";
	public static final DataEntry.PlayerDataEntry<Double> REACH = registerDouble(REACH_NAME, 5);
	private static final String FLIGHT_SPEED_NAME = "flightSpeed";
	public static final DataEntry.PlayerDataEntry<Double> FLIGHT_SPEED = registerDouble(FLIGHT_SPEED_NAME, 1);
	
	public static Map<String, DataEntry.PlayerDataEntry> enhancementsList = new HashMap<>();
	
	public static void initEnhancements() {
		enhancementsList.put(NO_CLIP.register().name, NO_CLIP);
		enhancementsList.put(INSTA_PLACE.register().name, INSTA_PLACE);
		enhancementsList.put(INSTA_BREAK.register().name, INSTA_BREAK);
		enhancementsList.put(NO_MOMENTUM.register().name, NO_MOMENTUM);
		enhancementsList.put(REPLACE_MODE.register().name, REPLACE_MODE);
		enhancementsList.put(EXTRA_TOOL_TIPS.register().name, EXTRA_TOOL_TIPS);
		enhancementsList.put(NO_UPDATE.register().name, NO_UPDATE);
		enhancementsList.put(TRUE_NIGHT_VISION.register().name, TRUE_NIGHT_VISION);
		enhancementsList.put(REACH.register().name, REACH);
		enhancementsList.put(FLIGHT_SPEED.register().name, FLIGHT_SPEED);
	}
	
	private static DataEntry.PlayerDataEntry<Boolean> registerBool(String name, boolean baseValue) {
		return DataProvider.getBuilder(Boolean.class)
				.name(name)
				.defaultSupplier(() -> baseValue)
				.readNBT(NBTTagCompound::getBoolean)
				.writeNBT(NBTTagCompound::setBoolean)
				.player()
				.syncPlayer()
				.buildPlayer();
	}
	
	private static DataEntry.PlayerDataEntry<Double> registerDouble(String name, double baseValue) {
		return DataProvider.getBuilder(Double.class)
				.name(name)
				.defaultSupplier(() -> baseValue)
				.readNBT(NBTTagCompound::getDouble)
				.writeNBT(NBTTagCompound::setDouble)
				.player()
				.syncPlayer()
				.buildPlayer();
	}
	
	public static boolean getConditions(EntityPlayer player, DataEntry.PlayerDataEntry entry) {
		if (player == null) return false;
		
		if (entry.name.equals(Enhancements.REPLACE_MODE_NAME)) {
			ItemStack heldItem = player.getHeldItem();
			
			return player.capabilities.isCreativeMode &&
					!player.isSneaking() &&
					heldItem != null &&
					heldItem.getItem() instanceof PlaceAsBlockItem;
		}
		
		return player.capabilities.isCreativeMode;
	}
	
	public static boolean getBool(EntityPlayer player, DataEntry.PlayerDataEntry<Boolean> dataEntry) {
		return getConditions(player, dataEntry) ? player.getData(dataEntry) : dataEntry.defaultSupplier.get();
	}
	
	public static double getDouble(EntityPlayer player, DataEntry.PlayerDataEntry<Double> dataEntry) {
		return getConditions(player, dataEntry) ? player.getData(dataEntry) : dataEntry.defaultSupplier.get();
	}
	
	public static Object getValue(EntityPlayer player, DataEntry.PlayerDataEntry dataEntry) {
		return getConditions(player, dataEntry) ? player.getData(dataEntry) : dataEntry.defaultSupplier.get();
	}
	
	public static Object getValueNoCondition(EntityPlayer player, DataEntry.PlayerDataEntry dataEntry) {
		return player.getData(dataEntry);
	}
	
	public static void setBool(EntityPlayer player, DataEntry.PlayerDataEntry<Boolean> dataEntry, boolean value) {
		player.setData(dataEntry, value);
	}
	
	public static void setDouble(EntityPlayer player, DataEntry.PlayerDataEntry<Double> dataEntry, double value) {
		player.setData(dataEntry, value);
	}
	
	public static void setValue(EntityPlayer player, DataEntry.PlayerDataEntry dataEntry, Object value) {
		player.setData(dataEntry, value);
	}
}
