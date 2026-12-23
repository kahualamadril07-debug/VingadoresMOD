package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.BlockPos;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class BulletModifierEffect extends BulletModifier {
   private final StatEffect effect;
   private final int duration;
   private final int amplifier;

   public BulletModifierEffect(EnumChatFormatting color, StatEffect effect, int duration, int amplifier) {
      super(color);
      this.effect = effect;
      this.duration = duration;
      this.amplifier = amplifier;
   }

   public BulletModifierEffect(EnumChatFormatting color, StatEffect effect, int duration) {
      this(color, effect, duration, 0);
   }

   @Override
   public void onImpact(World world, Entity shooter, Entity target, Vec3 hitVec, Vec3 direction, BlockPos pos, int sideHit, boolean successful) {
      if (!world.field_72995_K && target instanceof EntityLivingBase) {
         StatusEffect.add((EntityLivingBase)target, this.effect, this.duration, this.amplifier);
      }
   }
}
