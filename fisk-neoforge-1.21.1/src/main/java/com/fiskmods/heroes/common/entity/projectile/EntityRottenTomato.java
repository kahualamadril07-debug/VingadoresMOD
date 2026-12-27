// Port fiel de EntityRottenTomato (1.7.10): tomate podre que esborracha sem dano.
// NOTA (1.21.1): func_70103_a(byte) -> handleEntityEvent; BreakingFX vira ItemParticleOption.
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class EntityRottenTomato extends ThrowableItemProjectile {
   public EntityRottenTomato(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
   }

   public void initTomato(LivingEntity entity) {
      this.setOwner(entity);
      this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 1.5F, 1.0F);
   }

   @Override
   protected Item getDefaultItem() {
      return ModItems.rottenTomato != null ? ModItems.rottenTomato : Items.AIR;
   }

   @Override
   protected void onHit(HitResult result) {
      if (!SHHelper.shouldIgnoreCollision(this.level(), result)) {
         if (!this.level().isClientSide()) {
            if (result instanceof EntityHitResult entityHit) {
               this.level().broadcastEntityEvent(this, (byte)17);
               entityHit.getEntity().hurt(this.level().damageSources().thrown(this, this.getOwner()), 0.0F);
            }

            this.discard();
         } else if (result instanceof BlockHitResult) {
            this.setPos(result.getLocation().x, result.getLocation().y, result.getLocation().z);
            this.handleEntityEvent((byte)17);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte b) {
      if (b == 17 && this.level().isClientSide()) {
         for (int i = 0; i < 8; i++) {
            this.level()
               .addParticle(
                  new ItemParticleOption(ParticleTypes.ITEM, ModItems.rottenTomato != null ? new ItemStack(ModItems.rottenTomato) : ItemStack.EMPTY),
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  0.0,
                  0.0,
                  0.0
               );
         }
      }

      super.handleEntityEvent(b);
   }
}
