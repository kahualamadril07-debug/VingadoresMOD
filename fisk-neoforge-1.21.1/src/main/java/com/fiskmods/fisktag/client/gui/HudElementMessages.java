package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.util.FTRenderHelper;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/** Port fiel de HudElementMessages (fisktag 1.7.10): mensagens centrais/laterais da partida. */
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
      if (this.mc.level != null && this.mc.player != null && !this.mc.isPaused()) {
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
                  as[0] = as[0] + String.format("%s%s (%d/%d)", ChatFormatting.GRAY, ChatFormatting.ITALIC, this.messages.size() + 1);
               }

               HudElementMessages.this.drawString(as[0], x, y, -1);
               HudElementMessages.this.drawString(as[1], x, y + 10, -1);
            } else {
               String[] as = this.message.split("\\\\n");
               float f = 1.0F - Mth.clamp((this.ticksRemaining - ClientRenderHandler.renderTick) / this.maxTicks, 0.0F, 1.0F);
               float opacity = FiskMath.animate(f, 1.0F, 0.0F, 0.2F, 0.2F);
               int y = height / 3;

               for (int i = 0; i < as.length; i++) {
                  FTRenderHelper.drawScaledCenteredString(
                     HudElementMessages.this.graphics, as[i], width / 2, y + i * 16, 16777215 | Math.max(Math.round(255.0F * opacity), 4) << 24, i == 0 ? 1.5F : 1.0F
                  );
               }
            }
         }
      }
   }
}
