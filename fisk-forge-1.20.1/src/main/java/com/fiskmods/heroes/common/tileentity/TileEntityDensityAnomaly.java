package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.block.BlockDensityAnomaly;
import com.fiskmods.heroes.common.item.ItemSubatomicBattery;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class TileEntityDensityAnomaly extends TileEntityContainer implements WorldlyContainer {
   private List<DimensionalCoords> blocks;
   public int radius;
   public float gravity;
   public float draining;
   public float prevDraining;
   public String lastInteraction;

   public TileEntityDensityAnomaly() {
   }

   public void updateEntity() {
      BlockDensityAnomaly.CoreType type = this.getType();
      float r = this.radius;
      if (type == BlockDensityAnomaly.CoreType.BLACK) {
         r *= 3.0F;
      }

      List<Entity> list = this.level
         .getEntitiesOfClass(
            Entity.class,
            AABB.getBoundingBox(
                  this.x, this.y, this.z, this.x + 1, this.y + 1, this.z + 1
               )
               .expand(r, r, r)
         );
      this.prevDraining = this.draining;
      if (type != BlockDensityAnomaly.CoreType.POSITIVE && type != BlockDensityAnomaly.CoreType.BLACK) {
         if (type != BlockDensityAnomaly.CoreType.WHITE && this.gravity >= 0.0F) {
            this.level.setBlockMetadataWithNotify(this.x, this.y, this.z, BlockDensityAnomaly.CoreType.WHITE.ordinal(), 2);
            type = this.getType();
            this.level
               .playSound(
                  this.x + 0.5,
                  this.y + 0.5,
                  this.z + 0.5,
                  "random.fizz",
                  1.0F,
                  0.8F + (this.level.random.nextFloat() - this.level.random.nextFloat()) * 0.4F,
                  false
               );
            double spread = 1.5;

            for (int i = 0; i < 100; i++) {
               SHParticleType.SUBATOMIC_CHARGE
                  .spawn(
                     this.x + 0.5 + (this.level.random.nextDouble() - 0.5) * spread,
                     this.y + 0.5 + (this.level.random.nextDouble() - 0.5) * spread,
                     this.z + 0.5 + (this.level.random.nextDouble() - 0.5) * spread,
                     0.0,
                     0.0,
                     0.0
                  );
            }
         } else if (this.gravity >= 2.0F) {
            this.level.setBlockMetadataWithNotify(this.x, this.y, this.z, BlockDensityAnomaly.CoreType.BLACK.ordinal(), 2);
            this.setGravity(2.0F);
            type = this.getType();
            this.level.explode(null, this.x + 0.5, this.y + 0.5, this.z + 0.5, this.radius, true);

            for (int i = 0; i < this.getSizeInventory(); i++) {
               this.setInventorySlotContents(i, null);
            }

            if (this.lastInteraction != null) {
               Player player = this.level.getPlayerByName(this.lastInteraction);
               if (player != null) {
                  player.triggerAchievement(SHAchievements.BLACK_HOLE);
               }
            }
         }
      }

      if (this.radius > 0) {
         if (type != BlockDensityAnomaly.CoreType.BLACK) {
            boolean flag = false;

            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
               ItemStack stack = this.getStackInSlot(dir.ordinal());
               if (stack != null && stack.getItem() instanceof ItemSubatomicBattery && ItemSubatomicBattery.getCharge(stack) < 1.0F) {
                  flag = true;
                  if (!this.level.isClientSide) {
                     stack.setMetadata(stack.getDamageValue() + 1);
                     this.gravity += 0.01F;
                  } else {
                     double x = this.x + 0.5 + dir.offsetX * 0.5;
                     double y = this.y + 0.5 + dir.offsetY * 0.5;
                     double z = this.z + 0.5 + dir.offsetZ * 0.5;
                     double spread = this.radius * this.gravity;
                     double motion = 0.25 * this.gravity;
                     int i = Mth.ceil(Math.abs(this.gravity) * this.radius) / 2;

                     for (int j = 0; j < i; j++) {
                        double x1 = x + (this.level.random.nextDouble() - 0.5) * spread;
                        double y1 = y + (this.level.random.nextDouble() - 0.5) * spread;
                        double z1 = z + (this.level.random.nextDouble() - 0.5) * spread;
                        Vec3 mot = Vec3.create(x1 - x, y1 - y, z1 - z).normalize();
                        SHParticleType.SUBATOMIC_CHARGE
                           .spawn(x1, y1, z1, -mot.x * motion, -mot.y * motion, -mot.z * motion);
                     }
                  }
               }
            }

            if (flag && this.draining < 1.0F) {
               this.draining += 0.05F;
            } else if (!flag && this.draining > 0.0F) {
               this.draining -= 0.1F;
            }

            this.draining = Mth.clamp(this.draining, 0.0F, 1.0F);
            if (flag) {
               if (this.draining == 1.0F && this.prevDraining < 1.0F && this.level.isClientSide) {
                  FiskHeroes.proxy.playSound(null, "absorb", 0.0F, 0.0F, this.x, this.y, this.z);
               } else if (this.draining > 0.0F && this.prevDraining == 0.0F && !this.level.isClientSide) {
                  this.level
                     .playSound(this.x, this.y, this.z, SHSounds.ITEM_BATTERY_ON.toString(), 1.0F, 1.0F);
               }

               this.sendBlockUpdated();
            }
         }

         if (this.gravity > 0.0F && type == BlockDensityAnomaly.CoreType.BLACK) {
            Vec3 center = Vec3.create(this.x + 0.5, this.y + 0.5, this.z + 0.5);
            if (this.blocks == null || this.level.getGameTime() % 20L == 1L) {
               this.blocks = new ArrayList<>();
               int size = this.radius + 1;

               for (int i = -size; i <= size; i++) {
                  for (int j = -size; j <= size; j++) {
                     for (int k = -size; k <= size; k++) {
                        double layer = center.distanceTo(center.addVector(i, j, k));
                        if (layer < size) {
                           Block block = this.level.getBlockState(this.x + i, this.y + j, this.z + k);
                           if (block != Blocks.air
                              && (
                                 block.defaultDestroyTime(this.level, this.x + i, this.y + j, this.z + k) >= 0.0F
                                    || block instanceof LiquidBlock
                              )) {
                              this.blocks.add(new DimensionalCoords(this.x + i, this.y + j, this.z + k, 0));
                           }
                        }
                     }
                  }
               }

               this.blocks
                  .sort(
                     Comparator.comparingDouble(
                        t -> Vec3.create(t.getX() + 0.5, t.getY() + 0.5, t.getZ() + 0.5).distanceTo(center)
                     )
                  );
            }

            if (!this.level.isClientSide && this.blocks != null && !this.blocks.isEmpty()) {
               DimensionalCoords coords = this.blocks.get(0);
               int j = Mth.ceil(
                  Math.pow(Vec3.create(coords.getX() + 0.5, coords.getY() + 0.5, coords.getZ() + 0.5).distanceTo(center), 3.0)
                     * this.radius
                     / 10.0
               );

               for (int i = 0; i < j && !this.blocks.isEmpty() && this.level.loadedEntityList.size() < 1000; i++) {
                  coords = this.blocks.get(0);
                  FallingBlockEntity entity = new FallingBlockEntity(
                     this.level,
                     coords.getX() + 0.5,
                     coords.getY() + 0.5,
                     coords.getZ() + 0.5,
                     this.level.getBlockState(coords.getX(), coords.getY(), coords.getZ()),
                     this.level.getBlockMetadata(coords.getX(), coords.getY(), coords.getZ())
                  );
                  double d = 12.5 * entity.distanceTo(this.x + 0.5, this.y + 0.5, this.z + 0.5) / this.gravity;
                  entity.motionX = entity.getDeltaMovement().x - (entity.getX() - this.x - 0.5) / d;
                  entity.motionY = entity.getDeltaMovement().y - (entity.getY() - this.y - 0.5) / d;
                  entity.motionZ = entity.getDeltaMovement().z - (entity.getZ() - this.z - 0.5) / d;
                  entity.getDeltaMovement().y += 0.5;
                  entity.fallTime = -100;
                  entity.shouldDropItem = false;
                  this.level.addFreshEntity(entity);
                  this.level.setBlock(coords.getX(), coords.getY(), coords.getZ(), Blocks.air);
                  this.blocks.remove(coords);
               }
            }
         }
      }

      for (Entity entity : list) {
         double dist = entity.distanceTo(this.x + 0.5, this.y + 0.5, this.z + 0.5);
         if (dist < r) {
            double d = 12.5 * dist / this.gravity;
            entity.motionX = entity.getDeltaMovement().x - (entity.getX() - this.x - 0.5) / d;
            entity.motionY = entity.getDeltaMovement().y - (entity.getY() - this.y - 0.5) / d;
            entity.motionZ = entity.getDeltaMovement().z - (entity.getZ() - this.z - 0.5) / d;
         }

         if (dist <= Math.min(this.radius / 5, 1) && entity instanceof FallingBlockEntity) {
            entity.discard();
         }
      }
   }

   public BlockDensityAnomaly.CoreType getType() {
      return BlockDensityAnomaly.CoreType.get(this.getBlockMetadata());
   }

   public AABB getEffectiveBounds() {
      return AABB.getBoundingBox(
            this.x, this.y, this.z, this.x + 1, this.y + 1, this.z + 1
         )
         .expand(this.radius, this.radius, this.radius);
   }

   public void setRange(int range) {
      this.radius = range;
      this.sendBlockUpdated();
   }

   public void setGravity(float gravity) {
      this.gravity = gravity;
      this.sendBlockUpdated();
   }

   @Override
   public void readCustomNBT(CompoundTag nbt) {
      super.readCustomNBT(nbt);
      this.radius = nbt.getByte("Range");
      this.gravity = nbt.contains("Gravity", 99) ? nbt.getFloat("Gravity") : 1.0F;
      this.draining = nbt.getFloat("Draining");
      if (nbt.contains("LastInteraction", 8)) {
         this.lastInteraction = nbt.getString("LastInteraction");
      }
   }

   @Override
   public void writeCustomNBT(CompoundTag nbt) {
      super.writeCustomNBT(nbt);
      nbt.putByte("Range", (byte)this.radius);
      nbt.putFloat("Gravity", this.gravity);
      nbt.putFloat("Draining", this.draining);
      if (this.lastInteraction != null) {
         nbt.putString("LastInteraction", this.lastInteraction);
      }
   }

   public AABB getRenderBoundingBox() {
      float f = 1.0625F;
      return AABB.getBoundingBox(
            this.x, this.y, this.z, this.x + 1, this.y + 1, this.z + 1
         )
         .expand(f, f, f);
   }

   public double getMaxRenderDistanceSquared() {
      double dist = Minecraft.getInstance().gameSettings.renderDistanceChunks * 16;
      return dist * dist;
   }

   public int getSizeInventory() {
      return ForgeDirection.VALID_DIRECTIONS.length;
   }

   public String getInventoryName() {
      return "Particle Core";
   }

   public int[] getSlotsForFace(int side) {
      return new int[]{side};
   }

   public boolean canInsertItem(int slot, ItemStack item, int side) {
      BlockDensityAnomaly.CoreType type = this.getType();
      return type != BlockDensityAnomaly.CoreType.POSITIVE && type.isCollidable && item.getItem() instanceof ItemSubatomicBattery;
   }

   public boolean canExtractItem(int slot, ItemStack item, int side) {
      return true;
   }
}
