package net.dravigen.bu_enhance;

import api.AddonHandler;
import api.BTWAddon;
import net.dravigen.bu_enhance.enhancements.CommandEnhance;

import static net.dravigen.bu_enhance.enhancements.Enhancements.initEnhancements;

public class BU_EnhanceAddon extends BTWAddon {
	private static BU_EnhanceAddon instance;
	
	public BU_EnhanceAddon() {
		super();
		instance = this;
	}
	
	@Override
	public void preInitialize() {
		initEnhancements();
	}
	
	@Override
	public void initialize() {
		AddonHandler.logMessage(this.getName() + " Version " + this.getVersionString() + " Initializing...");
		registerAddonCommand(new CommandEnhance());
	}
}