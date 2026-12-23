package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.BlockPos;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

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
   public void onImpact(Level world, Entity shooter, Entity target, Vec3 hitVec, Vec3 direction, BlockPos pos, int sideHit, boolean successful) {
      if (!world.isRemote && target instanceof LivingEntity) {
         StatusEffect.add((LivingEntity)target, this.effect, this.duration, this.amplifier);
      }
   }
}
