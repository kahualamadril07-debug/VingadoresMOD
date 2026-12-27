// Port fiel de EntitySmokePellet (1.7.10): bolinha de fumaça que explode em SmokeExplosion.
// NOTA (1.21.1): field_70145_X (noPhysics) nao mapeado — comportamento padrao mantido.
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.world.sfx.SmokeExplosion;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class EntitySmokePellet extends ThrowableItemProjectile {
   public EntitySmokePellet(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
   }

   public void initPellet(LivingEntity entity) {
      this.setOwner(entity);
      this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 1.25F, 1.0F);
   }

   @Override
   protected Item getDefaultItem() {
      return Items.AIR;
   }

   // NOTA (1.21.1): Entity.getGravity() e final — gravidade manual no tick (padrao F6y)
   protected float getGravityVelocity() {
      return 0.025F;
   }

   @Override
   public void tick() {
      super.tick();
      Vec3 gravityMotion = this.getDeltaMovement();
      this.setDeltaMovement(gravityMotion.x, gravityMotion.y - this.getGravityVelocity(), gravityMotion.z);
   }

   @Override
   protected void onHit(HitResult result) {
      if (!SHHelper.shouldIgnoreCollision(this.level(), result)) {
         if (!this.level().isClientSide()) {
            this.setPos(result.getLocation().x, result.getLocation().y, result.getLocation().z);
            SmokeExplosion.execute(this.level(), this.getX(), this.getY(), this.getZ());
            this.discard();
         }
      }
   }
}
