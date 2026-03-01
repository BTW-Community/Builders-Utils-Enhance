package net.dravigen.bu_enhance.enhancements;

import api.world.data.DataEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.src.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class CommandEnhance extends CommandBase {
	@Override
	public String getCommandName() {
		return "enhance";
	}
	
	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "";
	}
	
	@Override
	public void processCommand(ICommandSender sender, String[] strings) {
		if (strings.length >= 2) {
			try {
				String username = strings[0];
				String entryName = strings[1];
				
				EntityPlayerMP player = getPlayer(sender, username);
				
				if (player == null) {
					sender.sendChatToPlayer(ChatMessageComponent.createFromTranslationKey(
							"commands.generic.player.notFound"));
					
					return;
				}
				
				DataEntry.PlayerDataEntry entry = Enhancements.enhancementsList.get(entryName);
				
				if (entry == null) {
					sender.sendChatToPlayer(ChatMessageComponent.createFromTranslationWithSubstitutions(
							"bu.enhance.commmands.enhance.error",
							entryName));
					
					return;
				}
				
				if (strings.length == 2) {
					sender.sendChatToPlayer(ChatMessageComponent.createFromTranslationWithSubstitutions(
							"bu.enhance.commmands.enhance.info",
							entry.name,
							Enhancements.getValueNoCondition(player, entry)));
				}
				else {
					Object base = entry.defaultSupplier.get();
					
					String entryValue = strings[2];
					
					if (base instanceof Boolean) {
						Enhancements.setBool(player, entry, Boolean.parseBoolean(entryValue));
					}
					else if (base instanceof Double) {
						Enhancements.setDouble(player, entry, Double.parseDouble(entryValue));
					}
					else {
						Enhancements.setValue(player, entry, entryValue);
					}
					
					sender.sendChatToPlayer(ChatMessageComponent.createFromTranslationWithSubstitutions(
							"bu.enhance.commands.enhance.success",
							player.username,
							entry.name,
							entryValue));
				}
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
		else throw new WrongUsageException(this.getCommandUsage(sender));
	}
	
	@Override
	public List addTabCompletionOptions(ICommandSender sender, String[] strings) {
		List<String> names = new ArrayList<>();
		if (strings.length == 1) {
			return getListOfStringsMatchingLastWord(strings, getPlayers());
		}
		else if (strings.length == 2) {
			for (Map.Entry<String, DataEntry.PlayerDataEntry> entry : Enhancements.enhancementsList.entrySet()) {
				names.add(entry.getKey());
			}
			
			return getListOfStringsFromIterableMatchingLastWord(strings, names);
		}
		else if (strings.length == 3) {
			try {
				DataEntry.PlayerDataEntry entry = Enhancements.enhancementsList.get(strings[1]);
				
				if (entry != null) {
					Object value = entry.defaultSupplier.get();
					
					if (value instanceof Boolean) {
						return getListOfStringsMatchingLastWord(strings, "true", "false");
					}
					else {
						return Collections.singletonList(value.toString());
					}
				}
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
		
		return null;
	}
	
	protected String[] getPlayers() {
		return MinecraftServer.getServer().getAllUsernames();
	}
}
