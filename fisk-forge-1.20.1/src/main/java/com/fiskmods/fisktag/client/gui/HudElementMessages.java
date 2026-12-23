package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.util.FTRenderHelper;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.util.FiskMath;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementMessages extends HudElement {
   private final HudElementMessages.MessageSlot[] messages = new HudElementMessages.MessageSlot[]{
      new HudElementMessages.MessageSlot(), new HudElementMessages.MessageSlot()
   };

   public HudElementMessages(Minecraft minecraft) {
      super(minecraft);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR) {
         for (int i = 0; i < this.messages.length; i++) {
            this.messages[i].render(width, height, i);
         }
      }

      return true;
   }

   @Override
   public void updateTick() {
      if (this.mc.theWorld != null && this.mc.thePlayer != null && !this.mc.isGamePaused()) {
         for (HudElementMessages.MessageSlot slot : this.messages) {
            if (slot.ticksRemaining == 0 || --slot.ticksRemaining == 0) {
               if (!slot.messages.isEmpty()) {
                  Pair<String, Integer> p = slot.messages.get(0);
                  slot.messages.remove(0);
                  slot.message = p.getKey();
                  slot.maxTicks = slot.ticksRemaining = p.getValue();
               } else {
                  slot.message = null;
               }
            }
         }
      }
   }

   public void addMessage(int slot, String s, int ticks) {
      this.messages[slot].messages.add(Pair.of(s, ticks));
   }

   private class MessageSlot {
      private final List<Pair<String, Integer>> messages = new ArrayList<>();
      private String message;
      private int ticksRemaining;
      private int maxTicks;

      private MessageSlot() {
      }

      private void render(int width, int height, int slot) {
         if (this.message != null) {
            if (slot == 1) {
               String[] as = this.message.split("\\\\n");
               int x = width / 2 + 80;
               int y = height / 2;
               if (as.length < 2) {
                  as = new String[]{as[0], "ERROR"};
               }

               if (this.messages.size() > 0) {
                  as[0] = as[0] + String.format("%s%s (1/%d)", EnumChatFormatting.GRAY, EnumChatFormatting.ITALIC, this.messages.size() + 1);
               }

               HudElementMessages.this.drawCenteredString(HudElementMessages.this.mc.fontRendererObj, as[0], x, y, -1);
               HudElementMessages.this.drawCenteredString(HudElementMessages.this.mc.fontRendererObj, as[1], x, y + 10, -1);
            } else {
               String[] as = this.message.split("\\\\n");
               float f = 1.0F - Mth.clamp_float((this.ticksRemaining - FiskHeroes.proxy.getRenderTick()) / this.maxTicks, 0.0F, 1.0F);
               float opacity = FiskMath.animate(f, 1.0F, 0.0F, 0.2F, 0.2F);
               int y = height / 3;
               GL11.glEnable(3042);

               for (int i = 0; i < as.length; i++) {
                  FTRenderHelper.drawScaledCenteredString(
                     as[i], width / 2, y + i * 16, 16777215 | Math.max(Mth.ceiling_float_int(255.0F * opacity), 4) << 24, i == 0 ? 1.5F : 1.0F
                  );
               }

               GL11.glDisable(3042);
            }
         }
      }
   }
}
