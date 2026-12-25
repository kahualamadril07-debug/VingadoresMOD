package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.BlockPos;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/** Port fiel de BulletModifierEffect (1.7.10): aplica efeito de status no impacto. */
public class BulletModifierEffect extends BulletModifier {
   private final StatEffect effect;
   private final int duration;
   private final int amplifier;

   public BulletModifierEffect(ChatFormatting color, StatEffect effect, int duration, int amplifier) {
      super(color);
      this.effect = effect;
      this.duration = duration;
      this.amplifier = amplifier;
   }

   public BulletModifierEffect(ChatFormatting color, StatEffect effect, int duration) {
      this(color, effect, duration, 0);
   }

   @Override
   public void onImpact(Level world, Entity shooter, Entity target, Vec3 hitVec, Vec3 direction, BlockPos pos, int sideHit, boolean successful) {
      if (!world.isClientSide() && target instanceof LivingEntity) {
         StatusEffect.add((LivingEntity)target, this.effect, this.duration, this.amplifier);
      }
   }
}
