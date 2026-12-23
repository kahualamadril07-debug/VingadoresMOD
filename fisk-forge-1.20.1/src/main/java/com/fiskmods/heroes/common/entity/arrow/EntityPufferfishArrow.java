package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class EntityPufferfishArrow extends EntityTrickArrow {
   public EntityPufferfishArrow(Level world) {
      super(world);
   }

   public EntityPufferfishArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityPufferfishArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityPufferfishArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causePufferfishDamage(this, entity);
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      super.handlePostDamageEffects(entityHit);
      if (this.random.nextFloat() < 0.33) {
         entityHit.addPotionEffect(new MobEffectInstance(MobEffect.poison.id, 80, 0));
      }
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      float velocity = Mth.sqrt(
         this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
      );
      boolean flag = true;
      if (velocity > 0.25F) {
         ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
         Block block = this.level.getBlockState(mop.blockX, mop.blockY, mop.blockZ);
         if (block.defaultBlockState() != Material.air) {
            block.entityInside(this.level, this.xTile, this.yTile, this.zTile, this);
         }

         if (block.getCollisionShape(this.level, mop.blockX, mop.blockY, mop.blockZ) != null
            && this.level.isEmptyBlock(mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ)) {
            float f = 0.5F;
            this.motionX = this.getDeltaMovement().x * ((1 - Math.abs(dir.offsetX) * 2) * f);
            this.motionY = this.getDeltaMovement().y * ((1 - Math.abs(dir.offsetY) * 2) * f);
            this.motionZ = this.getDeltaMovement().z * ((1 - Math.abs(dir.offsetZ) * 2) * f);
            this.arrowShake = 7;
            flag = false;
            float f1 = velocity * 0.125F;
            float f2 = velocity * 0.1F;

            for (int i = 0; i < 20; i++) {
               this.level
                  .spawnParticle(
                     "iconcrack_" + Item.getIdFromItem(Items.fish) + "_3",
                     mop.hitVec.x + (this.random.nextDouble() * 2.0 - 1.0) * f1,
                     mop.hitVec.y + (this.random.nextDouble() * 2.0 - 1.0) * f1,
                     mop.hitVec.z + (this.random.nextDouble() * 2.0 - 1.0) * f1,
                     (this.random.nextDouble() * 2.0 - 1.0) * f2,
                     (this.random.nextDouble() * 2.0 - 1.0) * f2,
                     (this.random.nextDouble() * 2.0 - 1.0) * f2
                  );
            }
         }
      }

      this.playSound(SHSounds.ENTITY_ARROW_PUFFERFISH_FLOP.toString(), 1.0F, 1.0F);
      if (flag) {
         super.onImpactBlock(mop);
      }
   }
}
