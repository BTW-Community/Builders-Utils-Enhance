package net.dravigen.bu_enhance.mixin;

import net.dravigen.bu_enhance.enhancements.Enhancements;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(CommandGameMode.class)
public abstract class CommandGameModeMx extends CommandBase {
	@Shadow
	protected abstract EnumGameType getGameModeFromCommand(ICommandSender iCommandSender, String string);
	
	@Redirect(method = "addTabCompletionOptions", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/CommandGameMode;getListOfStringsMatchingLastWord([Ljava/lang/String;[Ljava/lang/String;)Ljava/util/List;", ordinal = 0))
	private List addNoClipToTab(String[] strings, String[] string) {
		return CommandGameMode.getListOfStringsMatchingLastWord(strings, "survival", "creative", "noClip", "adventure");
	}
	
	@Redirect(method = "processCommand", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/CommandGameMode;getGameModeFromCommand(Lnet/minecraft/src/ICommandSender;Ljava/lang/String;)Lnet/minecraft/src/EnumGameType;"))
	private EnumGameType processNoClip(CommandGameMode instance, ICommandSender sender, String s,
			ICommandSender iCommandSender, String[] strings) {
		EntityPlayerMP entityPlayerMP = strings.length >= 2
										? CommandGameMode.getPlayer(sender, strings[1])
										: CommandGameMode.getCommandSenderAsPlayer(iCommandSender);
		
		if (s.equalsIgnoreCase("noClip") || s.equalsIgnoreCase("3")) {
			entityPlayerMP.setData(Enhancements.NO_CLIP, true);
			
			return EnumGameType.CREATIVE;
		}
		
		entityPlayerMP.setData(Enhancements.NO_CLIP, false);
		
		return this.getGameModeFromCommand(sender, s);
	}
}
