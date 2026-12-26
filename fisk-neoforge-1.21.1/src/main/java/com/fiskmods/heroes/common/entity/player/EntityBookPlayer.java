// Port fiel de EntityBookPlayer (1.7.10) — fake player do preview do livro de heróis.
// NOTA (1.21.1): EntityOtherPlayerMP -> RemotePlayer; playSound por nome -> SoundEvent por ResourceLocation.
package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.sounds.SoundSource;

public class EntityBookPlayer extends RemotePlayer implements IHeroTrackedEntity, DisplayEntity {
   public HeroIteration wornSuit;

   public EntityBookPlayer() {
      super(
         (ClientLevel)Minecraft.getInstance().level,
         Minecraft.getInstance().player != null ? Minecraft.getInstance().player.getGameProfile() : new com.mojang.authlib.GameProfile(null, Minecraft.getInstance().getUser().getName())
      );
      this.getAbilities().mayfly = true;
      this.yBodyRot = 0.0F;
      this.discard();
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   @Override
   public DisplayEntity.Type getDisplayType() {
      return DisplayEntity.Type.BOOK_PREVIEW;
   }

   // fiel: onUpdate original (func_70071_h_) — timers de máscara/escudo/lâmina/sochos manuais
   @Override
   public void tick() {
      this.tickCount++;
      DataVar.onUpdate(this);
      if (this.wornSuit != null) {
         int max = this.wornSuit.maskToggleTicks;
         byte maskOpenTimer = Vars.MASK_OPEN_TIMER.get(this);
         boolean isMaskOpen = Vars.MASK_OPEN.get(this);
         if (maskOpenTimer < max && isMaskOpen) {
            Vars.MASK_OPEN_TIMER.incr(this, (byte)1);
         } else if (maskOpenTimer > 0 && !isMaskOpen) {
            Vars.MASK_OPEN_TIMER.incr(this, (byte)-1);
         }

         boolean shield = Vars.SHIELD.get(this);
         boolean blocking = Vars.SHIELD_BLOCKING.get(this);
         boolean punchmode = Vars.PUNCHMODE.get(this);
         if (shield && this.wornSuit.hero.getEnabledModifier(this, Modifier.SHIELD, PowerProperty.IS_TOGGLE.isValue(false)) != null) {
            blocking = true;
            Vars.SHIELD_BLOCKING.set(this, true);
         }

         SHHelper.incr(Vars.MASK_OPEN_TIMER2, this, max, isMaskOpen);
         SHHelper.incr(Vars.SHIELD_TIMER, this, 10.0F, shield);
         SHHelper.incr(Vars.SHIELD_BLOCKING_TIMER, this, 5.0F, blocking);
         SHHelper.incr(Vars.BLADE_TIMER, this, 8.0F, Vars.BLADE.get(this));
         SHHelper.incr(Vars.PUNCHMODE_TIMER, this, 5.0F, punchmode);
         SHHelper.incr(Vars.PUNCH_CHARGE, this, 3.0F, punchmode);
         Vars.PUNCH_CHARGED.set(this, punchmode && Vars.PUNCH_CHARGE.get(this) >= 1.0F);
      }
   }

   // fiel: sons tocados pelo jogador local (func_85030_a original)
   public void playSound(String sound, float volume, float pitch) {
      net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> event = net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT
         .getHolder(net.minecraft.resources.ResourceLocation.parse(sound))
         .orElse(null);
      if (event != null && Minecraft.getInstance().player != null) {
         Minecraft.getInstance().player.level().playSound(Minecraft.getInstance().player, Minecraft.getInstance().player.blockPosition(), event.value(), SoundSource.PLAYERS, volume, pitch);
      }
   }
}
