package net.dravigen.bu_enhance.mixin;

import net.dravigen.bu_enhance.enhancements.Enhancements;
import net.minecraft.src.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiIngame.class)
public abstract class GuiIngameMx extends Gui {
	@Unique
	private static boolean logic = false;
	@Unique
	private static boolean F4 = false;
	@Unique
	private static int previousMode = -1;
	@Unique
	private static boolean previousCalled = false;
	@Unique
	private static boolean F3 = false;
	@Unique
	private static boolean F4Foolpressed = false;
	@Unique
	private static boolean F4pressed = false;
	@Unique
	private static int chosenMode = -1;
	@Unique
	private final ResourceLocation gameBox = new ResourceLocation("bu_enhance:textures/gui/gamemodeBox.png");
	@Unique
	private final ResourceLocation gamemodes = new ResourceLocation("bu_enhance:textures/gui/gamemode.png");
	@Shadow
	@Final
	private Minecraft mc;
	
	@Inject(method = "renderGameOverlay", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glEnable(I)V", ordinal = 9, remap = false))
	private void modeSwapOverlay(float par1, boolean par2, int par3, int par4, CallbackInfo ci) {
		ScaledResolution var5 = new ScaledResolution(this.mc.gameSettings, this.mc.displayWidth, this.mc.displayHeight);
		int width = var5.getScaledWidth();
		int height = var5.getScaledHeight();
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		this.mc.mcProfiler.startSection("modeSwap");
		
		EntityClientPlayerMP player = this.mc.thePlayer;
		int modeState = Enhancements.getBool(player, Enhancements.NO_CLIP)
						? 3
						: this.mc.playerController.currentGameType.getID();
		chosenMode = chosenMode == -1 ? modeState : chosenMode;
		
		if (!Keyboard.isKeyDown(61) && Keyboard.isKeyDown(62)) {
			F4Foolpressed = true;
		}
		if (Keyboard.isKeyDown(61) && !F4Foolpressed) {
			F3 = true;
			if (Keyboard.isKeyDown(62)) {
				F4pressed = true;
			}
			if (F4pressed) {
				GL11.glDisable(2896);
				GL11.glDisable(2912);
				Tessellator var2 = Tessellator.instance;
				GL11.glEnable(GL11.GL_BLEND);
				GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
				this.mc.getTextureManager().bindTexture(gameBox);
				GL11.glColor4f(1f, 1f, 1f, 0.5f);
				var2.startDrawingQuads();
				var2.addVertexWithUV(width / 2f - 64, height / 2f + 38, 0.0, 0, 1);
				var2.addVertexWithUV(width / 2f + 64, height / 2f + 38, 0.0, 1, 1);
				var2.addVertexWithUV(width / 2f + 64, height / 2f - 38, 0.0, 1, 43 / 192f);
				var2.addVertexWithUV(width / 2f - 64, height / 2f - 38, 0.0, 0, 43 / 192f);
				var2.draw();
				GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
				this.mc.getTextureManager().bindTexture(gameBox);
				GL11.glColor4f(1f, 1f, 1f, 1f);
				var2.startDrawingQuads();
				var2.addVertexWithUV(width / 2f - 64, height / 2f - 38 + 22, 0.0, 0, 43 / 192f);
				var2.addVertexWithUV(width / 2f + 64, height / 2f - 38 + 22, 0.0, 1, 43 / 192f);
				var2.addVertexWithUV(width / 2f + 64, height / 2f - 38, 0.0, 1, 0);
				var2.addVertexWithUV(width / 2f - 64, height / 2f - 38, 0.0, 0, 0);
				var2.draw();
				
				if (!Keyboard.isKeyDown(62)) {
					F4 = false;
				}
				if (!F4) {
					logic = Keyboard.isKeyDown(62);
				}
				if (logic) {
					if (previousCalled) {
						chosenMode++;
						chosenMode = chosenMode > 2 ? 0 : chosenMode;
					}
					else {
						chosenMode = previousMode == -1 ? modeState : previousMode;
						previousCalled = true;
					}
					logic = false;
					F4 = true;
				}
				
				for (int i = 0; i < 3; i++) {
					GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
					this.mc.getTextureManager().bindTexture(gamemodes);
					GL11.glColor4f(1f, 1f, 1f, 1f);
					var2.startDrawingQuads();
					var2.addVertexWithUV(width / 2f - 12 - 32 + 32 * i,
										 height / 2f + 12,
										 0.0,
										 1 / 3f * i,
										 0.5 + (chosenMode == i ? 0.5 : 0));
					var2.addVertexWithUV(width / 2f + 12 - 32 + 32 * i,
										 height / 2f + 12,
										 0.0,
										 1 / 3f * (i + 1),
										 0.5 + (chosenMode == i ? 0.5 : 0));
					var2.addVertexWithUV(width / 2f + 12 - 32 + 32 * i,
										 height / 2f - 12,
										 0.0,
										 1 / 3f * (i + 1),
										 0 + (chosenMode == i ? 0.5 : 0));
					var2.addVertexWithUV(width / 2f - 12 - 32 + 32 * i,
										 height / 2f - 12,
										 0.0,
										 1 / 3f * i,
										 0 + (chosenMode == i ? 0.5 : 0));
					var2.draw();
				}
				font.drawString("[ F4 ]       ",
								(int) (width / 2f) - font.getStringWidth("[ F4 ]      ") / 2,
								(int) (height / 2f + 38 - 15),
								0x00E1FF,
								false);
				font.drawString("         Next",
								(int) (width / 2f) - font.getStringWidth("        Next") / 2,
								(int) (height / 2f + 38 - 15),
								0xffffff,
								false);
				
				drawCenteredString(font,
								   chosenMode == 0
								   ? "Creative Mode"
								   : chosenMode == 1 ? "Survival Mode" : "No Clip Mode",
								   (int) (width / 2f),
								   (int) (height / 2f - 38 + 7),
								   0xffffff);
				
				GL11.glDisable(GL11.GL_BLEND);
			}
		}
		else if (F3 && !Keyboard.isKeyDown(61)) {
			F4pressed = false;
			F3 = false;
			previousCalled = false;
			
			int mode = switch (chosenMode) {
				case 0 -> 1;
				case 2 -> 3;
				default -> 0;
			};
			
			if (modeState != mode) {
				previousMode = switch (modeState) {
					case 0 -> 1;
					case 3 -> 2;
					default -> 0;
				};
				
				player.sendChatMessage("/gamemode " + mode);
			}
		}
		else {
			chosenMode = switch (modeState) {
				case 0 -> 1;
				case 3 -> 2;
				default -> 0;
			};
		}
		if (!Keyboard.isKeyDown(61) && !Keyboard.isKeyDown(62)) {
			F4Foolpressed = false;
		}
	}
}
