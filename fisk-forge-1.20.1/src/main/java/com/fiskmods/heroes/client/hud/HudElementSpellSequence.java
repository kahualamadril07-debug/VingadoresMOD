package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.RenderPropSpellcasting;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.spell.KeySequence;
import com.fiskmods.heroes.common.spell.Spell;
import java.util.StringJoiner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.world.entity.player.Player;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementSpellSequence extends HudElement {
   private static KeySequence.Sequencer sequencer;
   private static KeySequence.Key[] keys;
   private int timeout;

   public HudElementSpellSequence(Minecraft mc) {
      super(mc);
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.BOSSHEALTH && sequencer != null && keys != null) {
         HeroIteration iter = HeroTracker.iter(this.mc.thePlayer);
         StringJoiner sj = new StringJoiner(" > ");
         int i = sequencer.index;
         int hex = HeroRenderProp.getHex(HeroTracker.iter(this.mc.thePlayer), this.mc.thePlayer, RenderPropSpellcasting.class, t -> t.colorGeneric, -1);

         for (int j = 0; j < keys.length; j++) {
            KeySequence.Key key = keys[j];
            sj.add(
               (j == i ? EnumChatFormatting.RESET : (j < i ? EnumChatFormatting.DARK_GRAY : EnumChatFormatting.WHITE))
                  + GameSettings.getKeyDisplayString(key.get().getKeyCode())
            );
         }

         String s = sj.toString();
         int x = width / 2 - this.mc.fontRendererObj.getStringWidth(s) / 2;
         int y = height / 2 - 20;
         GL11.glEnable(3042);
         GL11.glDisable(3553);
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.2F);
         this.drawTexturedModalRect(x - 2, y - 2, 0, 0, this.mc.fontRendererObj.getStringWidth(s) + 4, this.mc.fontRendererObj.FONT_HEIGHT + 4);
         GL11.glEnable(3553);
         this.drawOutlinedText(s, x, y, hex, 1.0F);
         GL11.glDisable(3042);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void drawOutlinedText(String s, int x, int y, int color, float opacity) {
      String s1 = s.replaceAll("\u00a7[0-9a-f]", "");
      int alpha = Math.max(Mth.ceiling_float_int(255.0F * opacity), 4) << 24;
      this.mc.fontRendererObj.drawString(s1, x + 1, y, alpha);
      this.mc.fontRendererObj.drawString(s1, x - 1, y, alpha);
      this.mc.fontRendererObj.drawString(s1, x, y + 1, alpha);
      this.mc.fontRendererObj.drawString(s1, x, y - 1, alpha);
      this.mc.fontRendererObj.drawString(s, x, y, color | alpha);
   }

   @Override
   public void updateTick() {
      if (!this.mc.isGamePaused()
         && sequencer != null
         && (++this.timeout > 100 || this.mc.thePlayer.isDead || Vars.SHIELD_BLOCKING.get(this.mc.thePlayer))) {
         Vars.SPELL_FRACTION.set(this.mc.thePlayer, 0.0F).sync();
         sequencer = null;
         this.timeout = 0;
      }
   }

   @Override
   public void keyPress() {
      if (sequencer != null) {
         if (sequencer.keyPress()) {
            Vars.SPELL_FRACTION.set(this.mc.thePlayer, (sequencer.index + 1.0F) / keys.length).sync();
         }

         this.timeout = 0;
      }
   }

   public static void startSequence(Spell spell) {
      if (spell.getSequence().keys.length == 0) {
         result(spell, true);
      } else {
         sequencer = spell.getSequence().sequence(() -> result(spell, true), () -> result(spell, false));
         keys = spell.getSequence().keys;
      }
   }

   private static void result(Spell spell, boolean success) {
      Player player = Minecraft.getMinecraft().thePlayer;
      if (success) {
         spell.trigger(player);
      }

      spell.broadcastSoundAtEntity(player, success ? SoundTrigger.CAST : SoundTrigger.CAST_FAIL);
      if (spell.spellSet != null && spell.spellSet.getModifierEntry() != null) {
         spell.spellSet.getModifierEntry().broadcastSoundAtEntity(player, success ? SoundTrigger.CAST : SoundTrigger.CAST_FAIL);
      }

      Vars.SPELL_FRACTION.set(player, 0.0F).sync();
      sequencer = null;
      keys = null;
   }
}
