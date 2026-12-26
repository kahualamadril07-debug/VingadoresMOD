// Port fiel do original 1.7.10 (Fase 5f) - tela do gameboii.
package com.fiskmods.heroes.client.gui;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.IGame;
import com.fiskmods.gameboii.engine.InputKey;
import com.fiskmods.heroes.common.gameboii.MCDisplayScreen;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.lwjgl.glfw.GLFW;

/**
 * Port fiel de GuiGameboii (1.7.10): tela do console portatil.
 *
 * <p>NOTAS (1.21.1): (1) o teclado LWJGL2 do original vira GLFW — os codigos
 * sao traduzidos p/ os de AWT da engine (InputKey) e o estado pressionado e
 * sondado por tick (a API Screen nao tem evento de soltar tecla). (2) Os
 * eventos de caractere sao fundidos no keyPressed: a base Screen do gameboii
 * so usa o keyCode (verificado). (3) func_146272_n assumido como
 * shift (hasShiftDown) — com shift, o original nao repassava a tecla ao jogo.
 */
@OnlyIn(Dist.CLIENT)
public class GuiGameboii extends Screen {
   public final Cartridge cartridge;
   public final IGame game;
   public boolean fullscreen;

   public GuiGameboii(Cartridge gameCartridge) {
      super(Component.empty());
      this.cartridge = gameCartridge;
      this.game = Engine.get(this.cartridge);
   }

   @Override
   protected void init() {
      super.init();
      Engine.start(this.cartridge, 576, 432);
      // fiel: field_74320_O = 0 (camera em primeira pessoa)
      Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      int converted = this.convertKeyCodes(keyCode);
      if (!hasShiftDown()) {
         this.game.keyTyped('\0', converted);
      }

      for (InputKey in : InputKey.KEYS) {
         for (int k : in.keys) {
            if (k == converted) {
               in.setPressed(true);
               break;
            }
         }
      }

      return true;
   }

   // NOTA (1.21.1): GLFW (key) -> AWT/KeyEvent (engine) — letras/digitos/
   // espaco coincidem; originais mapeados: WASD+ZXCV (iguais), setas, shift,
   // enter e escape
   private int convertKeyCodes(int key) {
      return switch (key) {
         case GLFW.GLFW_KEY_UP -> 38;
         case GLFW.GLFW_KEY_DOWN -> 40;
         case GLFW.GLFW_KEY_LEFT -> 37;
         case GLFW.GLFW_KEY_RIGHT -> 39;
         case GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT -> 16;
         case GLFW.GLFW_KEY_ENTER -> 10;
         case GLFW.GLFW_KEY_ESCAPE -> 27;
         default -> key;
      };
   }

   // NOTA (1.21.1): sem evento de soltar tecla na Screen — sondagem GLFW por
   // tick (equivalente ao Keyboard.isKeyDown do handleKeyboardInput original)
   private void pollInputKeys() {
      long window = Minecraft.getInstance().getWindow().getWindow();

      for (InputKey in : InputKey.KEYS) {
         boolean pressed = false;

         for (int awtCode : in.keys) {
            if (isKeyDown(window, awtCode)) {
               pressed = true;
               break;
            }
         }

         in.setPressed(pressed);
      }
   }

   private static boolean isKeyDown(long window, int awtCode) {
      return switch (awtCode) {
         case 38 -> GLFW.glfwGetKey(window, GLFW.GLFW_KEY_UP) == GLFW.GLFW_PRESS;
         case 40 -> GLFW.glfwGetKey(window, GLFW.GLFW_KEY_DOWN) == GLFW.GLFW_PRESS;
         case 37 -> GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT) == GLFW.GLFW_PRESS;
         case 39 -> GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT) == GLFW.GLFW_PRESS;
         case 16 -> GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
         case 10 -> GLFW.glfwGetKey(window, GLFW.GLFW_KEY_ENTER) == GLFW.GLFW_PRESS;
         case 27 -> GLFW.glfwGetKey(window, GLFW.GLFW_KEY_ESCAPE) == GLFW.GLFW_PRESS;
         default -> GLFW.glfwGetKey(window, awtCode) == GLFW.GLFW_PRESS;
      };
   }

   @Override
   public void tick() {
      super.tick();
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.player.isRemoved()) {
         mc.setScreen(null);
      } else {
         this.pollInputKeys();

         try {
            this.game.tick();
         } catch (Exception e) {
            e.printStackTrace();
            mc.setScreen(null);
         }
      }
   }

   @Override
   public void removed() {
      Engine.exit();
      super.removed();
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
      if (this.fullscreen) {
         float scale = this.width * 4 / 3.0F;
         gui.fill(0, 0, this.width, this.height, 0xFF000000);
         this.game.draw(partialTick);

         if (Engine.getDisplayScreen() instanceof MCDisplayScreen display) {
            ResourceLocation tex = display.getCanvasLocation();
            if (tex != null) {
               gui.blit(tex, (int) ((this.width - scale) / 2.0F), 0, (int) scale, this.width, 0.0F, 0.0F, this.game.getWidth(), this.game.getHeight(), this.game.getWidth(), this.game.getHeight());
            }
         }
      }
   }
}
