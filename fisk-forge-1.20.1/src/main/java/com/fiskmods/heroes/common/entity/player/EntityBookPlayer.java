package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.EntityOtherPlayerMP;

@SideOnly(Side.CLIENT)
public class EntityBookPlayer extends EntityOtherPlayerMP implements IHeroTrackedEntity, DisplayEntity {
   public HeroIteration wornSuit;

   public EntityBookPlayer(Minecraft mc) {
      super(mc.theWorld, mc.getSession().getProfile());
      this.width = 0.6F;
      this.height = 1.8F;
      this.yOffset = 0.0F;
      this.capabilities.isFlying = true;
      this.rotationYawHead = 0.0F;
      this.setDead();
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   @Override
   public DisplayEntity.Type getDisplayType() {
      return DisplayEntity.Type.BOOK_PREVIEW;
   }

   public void onUpdate() {
      this.ticksExisted++;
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

   public void playSound(String sound, float volume, float pitch) {
      Minecraft.getMinecraft().thePlayer.playSound(sound, volume, pitch);
   }
}
