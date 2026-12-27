// Port fiel de EntityFireworkArrow (1.7.10): flecha fogo de artifício — explode em flashbang.
// NOTA (1.21.1): explosão client (func_92088_a) simplificada — burst de partículas FIREWORK/DUST
// a partir das cores do tag (fidelidade visual completa = lote render/F7).
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.Vectors;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Vector3f;

public class EntityFireworkArrow extends EntityTrickArrow {
   private int fireworkAge;
   private int lifetime;
   private int strength;
   private float radius;

   public EntityFireworkArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   public void tick() {
      super.tick();
      this.fireworkAge++;
      if (this.fireworkAge > this.lifetime) {
         this.trigger(null);
      }
   }

   @Override
   public EntityTrickArrow setArrowItem(ItemStack stack) {
      boolean flag = stack != null && !ItemStack.matches(stack, this.getArrowItem());
      super.setArrowItem(stack);
      if (flag) {
         CompoundTag firework = this.getFireworksTag();
         List<Integer> types = new ArrayList<>();
         boolean flicker = false;
         boolean trail = false;
         int flight = 1;
         if (firework != null) {
            flight += firework.getByte("Flight");
            if (firework.contains("Explosions", Tag.TAG_LIST)) {
               ListTag explosions = firework.getList("Explosions", Tag.TAG_COMPOUND);

               for (int i = 0; i < explosions.size(); i++) {
                  CompoundTag tag = explosions.getCompound(i);
                  flicker |= tag.getBoolean("Flicker");
                  trail |= tag.getBoolean("Trail");
                  types.add((int)tag.getByte("Type"));
               }
            }
         }

         this.lifetime = (10 * flight + this.getRandom().nextInt(6) + this.getRandom().nextInt(7)) / 2;
         this.strength = 120;
         if (flicker) {
            this.strength += 20;
         }

         if (trail) {
            this.strength += 30;
         }

         for (Integer type : types) {
            switch (type) {
               case 1:
                  this.radius = Math.max(this.radius, 8.0F);
                  break;
               case 2:
                  this.radius = Math.max(this.radius, 5.0F);
                  break;
               case 3:
               default:
                  this.radius = Math.max(this.radius, 4.0F);
                  break;
               case 4:
                  this.strength += 20;
                  this.radius = Math.max(this.radius, 3.0F);
            }
         }
      }

      return this;
   }

   @Override
   protected void onImpact(HitResult mop) {
      this.setDeltaMovement(0.0, 0.0, 0.0);
      Entity hitEntity = mop instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;
      if (hitEntity != null && mop.getLocation() != null) {
         double x = mop.getLocation().x;
         double y = mop.getLocation().y + hitEntity.getBbHeight() / 2.0F;
         double z = mop.getLocation().z;
         float f = 0.5F;
         this.setPos(this.getX() + (x - this.getX()) * f, this.getY() + (y - this.getY()) * f, this.getZ() + (z - this.getZ()) * f);
      }

      this.trigger(hitEntity);
   }

   @Override
   public boolean onCaught(LivingEntity entity) {
      this.trigger(entity);
      return true;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte b) {
      if (b == 17 && this.level().isClientSide() && this.getArrowItem() != null) {
         CompoundTag firework = this.getFireworksTag();
         if (firework != null) {
            this.spawnFireworkExplosion(firework);
         }
      }

      super.handleEntityEvent(b);
   }

   // NOTA: substituto simplificado de func_92088_a (explosão de fogos client)
   private void spawnFireworkExplosion(CompoundTag firework) {
      if (firework.contains("Explosions", Tag.TAG_LIST)) {
         ListTag explosions = firework.getList("Explosions", Tag.TAG_COMPOUND);
         for (int i = 0; i < explosions.size(); i++) {
            CompoundTag tag = explosions.getCompound(i);
            ListTag colors = tag.getList("Colors", Tag.TAG_INT);
            for (int j = 0; j < colors.size(); j++) {
               int color = colors.getInt(j);
               float r = ((color >> 16) & 255) / 255.0F;
               float g = ((color >> 8) & 255) / 255.0F;
               float bl = (color & 255) / 255.0F;
               DustParticleOptions particle = new DustParticleOptions(new Vector3f(r, g, bl), 1.0F);
               for (int k = 0; k < 20; k++) {
                  double theta = this.getRandom().nextDouble() * Math.PI * 2.0;
                  double phi = Math.acos(this.getRandom().nextDouble() * 2.0 - 1.0);
                  double speed = 0.15 + this.getRandom().nextDouble() * 0.2;
                  this.level()
                     .addParticle(
                        particle,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        Math.sin(phi) * Math.cos(theta) * speed,
                        Math.cos(phi) * speed,
                        Math.sin(phi) * Math.sin(theta) * speed
                     );
               }
            }
         }
      }
   }

   public void trigger(Entity entityHit) {
      if (!this.level().isClientSide()) {
         this.level().broadcastEntityEvent(this, (byte)17);
         this.discard();
      }

      if (this.radius > 0.0F) {
         AABB aabb = this.getBoundingBox()
            .inflate(this.radius, this.radius, this.radius)
            .move(-this.getBbWidth() / 2.0F, -this.getBbHeight() / 2.0F, -this.getBbWidth() / 2.0F);
         List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, aabb);

         for (LivingEntity entity : list) {
            if (entity instanceof Creeper creeper) {
               creeper.ignite();
            } else {
               float amount = entity == entityHit ? 1.0F : (float)FiskMath.getScaledDistance(Vectors.centerOf(this), Vectors.centerOf(entity), this.radius);
               StatusEffect.add(entity, StatEffect.FLASHBANG, Mth.floor(amount * this.strength), 0);
            }
         }
      }
   }

   public CompoundTag getFireworksTag() {
      CompoundTag nbttagcompound = null;
      ItemStack stack = ItemTrickArrow.getItem(this.getArrowItem());
      if (stack == null) {
         stack = new ItemStack(Items.FIREWORK_ROCKET);
      }

      if (stack != null && !stack.isEmpty()) {
         var customData = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY);
         if (customData.contains("Fireworks")) {
            nbttagcompound = customData.copyTag().getCompound("Fireworks");
         }
      }

      return nbttagcompound;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("Life", this.fireworkAge);
      compound.putInt("LifeTime", this.lifetime);
      compound.putInt("Strength", this.strength);
      compound.putFloat("Radius", this.radius);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.fireworkAge = compound.contains("Life") ? compound.getInt("Life") : this.fireworkAge;
      this.lifetime = compound.contains("LifeTime") ? compound.getInt("LifeTime") : this.lifetime;
      this.strength = compound.contains("Strength") ? compound.getInt("Strength") : this.strength;
      this.radius = compound.contains("Radius") ? compound.getFloat("Radius") : this.radius;
   }
}
