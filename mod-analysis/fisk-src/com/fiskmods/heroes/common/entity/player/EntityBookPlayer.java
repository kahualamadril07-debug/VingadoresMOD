package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;

@SideOnly(Side.CLIENT)
public class EntityBookPlayer extends EntityOtherPlayerMP implements IHeroTrackedEntity, DisplayEntity {
   public HeroIteration wornSuit;

   public EntityBookPlayer(Minecraft mc) {
      super(mc.field_71441_e, mc.func_110432_I().func_148256_e());
      this.field_70130_N = 0.6F;
      this.field_70131_O = 1.8F;
      this.field_70129_M = 0.0F;
      this.field_71075_bZ.field_75100_b = true;
      this.field_70759_as = 0.0F;
      this.func_70106_y();
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   @Override
   public DisplayEntity.Type getDisplayType() {
      return DisplayEntity.Type.BOOK_PREVIEW;
   }

   public void func_70071_h_() {
      this.field_70173_aa++;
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

   public void func_85030_a(String sound, float volume, float pitch) {
      Minecraft.func_71410_x().field_71439_g.func_85030_a(sound, volume, pitch);
   }
}
