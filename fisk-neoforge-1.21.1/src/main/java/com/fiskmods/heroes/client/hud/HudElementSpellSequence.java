package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.RenderPropSpellcasting;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.spell.KeySequence;
import com.fiskmods.heroes.common.spell.Spell;
import java.util.StringJoiner;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de HudElementSpellSequence (1.7.10): sequencia WASD da magia em andamento.
 * Adaptacao 1.21.1: nomes de tecla via InputConstants (helper de HudElementKeybinds).
 */
@OnlyIn(Dist.CLIENT)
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
         StringJoiner sj = new StringJoiner(" > ");
         int i = sequencer.index;
         int hex = HeroRenderProp.getHex(HeroTracker.iter(this.mc.player), this.mc.player, RenderPropSpellcasting.class, t -> t.colorGeneric, -1);

         for (int j = 0; j < keys.length; j++) {
            KeySequence.Key key = keys[j];
            sj.add(
               (j == i ? ChatFormatting.RESET : (j < i ? ChatFormatting.DARK_GRAY : ChatFormatting.WHITE))
                  + HudElementKeybinds.getButtonName(HudElementKeybinds.keyCodeOf(key.get()))
            );
         }

         String s = sj.toString();
         int x = width / 2 - this.stringWidth(s) / 2;
         int y = height / 2 - 20;
         this.glColor(0.0F, 0.0F, 0.0F, 0.2F);
         this.fillRect(x - 2, y - 2, this.stringWidth(s) + 4, this.fontHeight() + 4);
         this.drawOutlinedText(s, x, y, hex, 1.0F);
         this.resetColor();
      }
   }

   public void drawOutlinedText(String s, int x, int y, int color, float opacity) {
      String s1 = s.replaceAll("\u00a7[0-9a-f]", "");
      int alpha = Math.max(Mth.floor(255.0F * opacity), 4) << 24;
      this.drawStringShadow(s1, x + 1, y, alpha);
      this.drawStringShadow(s1, x - 1, y, alpha);
      this.drawStringShadow(s1, x, y + 1, alpha);
      this.drawStringShadow(s1, x, y - 1, alpha);
      this.drawString(s, x, y, color | alpha);
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused()
         && sequencer != null
         && (++this.timeout > 100 || this.mc.player.isRemoved() || Vars.SHIELD_BLOCKING.get(this.mc.player))) {
         Vars.SPELL_FRACTION.set(this.mc.player, 0.0F).sync();
         sequencer = null;
         this.timeout = 0;
      }
   }

   @Override
   public void keyPress() {
      if (sequencer != null) {
         if (sequencer.keyPress()) {
            Vars.SPELL_FRACTION.set(this.mc.player, (sequencer.index + 1.0F) / keys.length).sync();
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
      net.minecraft.world.entity.player.Player player = Minecraft.getInstance().player;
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
