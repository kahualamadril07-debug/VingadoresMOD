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
import net.minecraft.world.level.block.BlockLiquid;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.item.EntityFallingBlock;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.inventory.ISidedInventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class TileEntityDensityAnomaly extends TileEntityContainer implements ISidedInventory {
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

      List<Entity> list = this.worldObj
         .getEntitiesWithinAABB(
            Entity.class,
            AABB.getBoundingBox(
                  this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 1, this.zCoord + 1
               )
               .expand(r, r, r)
         );
      this.prevDraining = this.draining;
      if (type != BlockDensityAnomaly.CoreType.POSITIVE && type != BlockDensityAnomaly.CoreType.BLACK) {
         if (type != BlockDensityAnomaly.CoreType.WHITE && this.gravity >= 0.0F) {
            this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, BlockDensityAnomaly.CoreType.WHITE.ordinal(), 2);
            type = this.getType();
            this.worldObj
               .playSound(
                  this.xCoord + 0.5,
                  this.yCoord + 0.5,
                  this.zCoord + 0.5,
                  "random.fizz",
                  1.0F,
                  0.8F + (this.worldObj.rand.nextFloat() - this.worldObj.rand.nextFloat()) * 0.4F,
                  false
               );
            double spread = 1.5;

            for (int i = 0; i < 100; i++) {
               SHParticleType.SUBATOMIC_CHARGE
                  .spawn(
                     this.xCoord + 0.5 + (this.worldObj.rand.nextDouble() - 0.5) * spread,
                     this.yCoord + 0.5 + (this.worldObj.rand.nextDouble() - 0.5) * spread,
                     this.zCoord + 0.5 + (this.worldObj.rand.nextDouble() - 0.5) * spread,
                     0.0,
                     0.0,
                     0.0
                  );
            }
         } else if (this.gravity >= 2.0F) {
            this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, BlockDensityAnomaly.CoreType.BLACK.ordinal(), 2);
            this.setGravity(2.0F);
            type = this.getType();
            this.worldObj.createExplosion(null, this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, this.radius, true);

            for (int i = 0; i < this.getSizeInventory(); i++) {
               this.setInventorySlotContents(i, null);
            }

            if (this.lastInteraction != null) {
               Player player = this.worldObj.getPlayerEntityByName(this.lastInteraction);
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
                  if (!this.worldObj.isRemote) {
                     stack.setMetadata(stack.getMetadata() + 1);
                     this.gravity += 0.01F;
                  } else {
                     double x = this.xCoord + 0.5 + dir.offsetX * 0.5;
                     double y = this.yCoord + 0.5 + dir.offsetY * 0.5;
                     double z = this.zCoord + 0.5 + dir.offsetZ * 0.5;
                     double spread = this.radius * this.gravity;
                     double motion = 0.25 * this.gravity;
                     int i = Mth.ceiling_float_int(Math.abs(this.gravity) * this.radius) / 2;

                     for (int j = 0; j < i; j++) {
                        double x1 = x + (this.worldObj.rand.nextDouble() - 0.5) * spread;
                        double y1 = y + (this.worldObj.rand.nextDouble() - 0.5) * spread;
                        double z1 = z + (this.worldObj.rand.nextDouble() - 0.5) * spread;
                        Vec3 mot = Vec3.createVectorHelper(x1 - x, y1 - y, z1 - z).normalize();
                        SHParticleType.SUBATOMIC_CHARGE
                           .spawn(x1, y1, z1, -mot.xCoord * motion, -mot.yCoord * motion, -mot.zCoord * motion);
                     }
                  }
               }
            }

            if (flag && this.draining < 1.0F) {
               this.draining += 0.05F;
            } else if (!flag && this.draining > 0.0F) {
               this.draining -= 0.1F;
            }

            this.draining = Mth.clamp_float(this.draining, 0.0F, 1.0F);
            if (flag) {
               if (this.draining == 1.0F && this.prevDraining < 1.0F && this.worldObj.isRemote) {
                  FiskHeroes.proxy.playSound(null, "absorb", 0.0F, 0.0F, this.xCoord, this.yCoord, this.zCoord);
               } else if (this.draining > 0.0F && this.prevDraining == 0.0F && !this.worldObj.isRemote) {
                  this.worldObj
                     .playSoundEffect(this.xCoord, this.yCoord, this.zCoord, SHSounds.ITEM_BATTERY_ON.toString(), 1.0F, 1.0F);
               }

               this.markBlockForUpdate();
            }
         }

         if (this.gravity > 0.0F && type == BlockDensityAnomaly.CoreType.BLACK) {
            Vec3 center = Vec3.createVectorHelper(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5);
            if (this.blocks == null || this.worldObj.getTotalWorldTime() % 20L == 1L) {
               this.blocks = new ArrayList<>();
               int size = this.radius + 1;

               for (int i = -size; i <= size; i++) {
                  for (int j = -size; j <= size; j++) {
                     for (int k = -size; k <= size; k++) {
                        double layer = center.distanceTo(center.addVector(i, j, k));
                        if (layer < size) {
                           Block block = this.worldObj.getBlock(this.xCoord + i, this.yCoord + j, this.zCoord + k);
                           if (block != Blocks.air
                              && (
                                 block.getBlockHardness(this.worldObj, this.xCoord + i, this.yCoord + j, this.zCoord + k) >= 0.0F
                                    || block instanceof BlockLiquid
                              )) {
                              this.blocks.add(new DimensionalCoords(this.xCoord + i, this.yCoord + j, this.zCoord + k, 0));
                           }
                        }
                     }
                  }
               }

               this.blocks
                  .sort(
                     Comparator.comparingDouble(
                        t -> Vec3.createVectorHelper(t.posX + 0.5, t.posY + 0.5, t.posZ + 0.5).distanceTo(center)
                     )
                  );
            }

            if (!this.worldObj.isRemote && this.blocks != null && !this.blocks.isEmpty()) {
               DimensionalCoords coords = this.blocks.get(0);
               int j = Mth.ceiling_double_int(
                  Math.pow(Vec3.createVectorHelper(coords.posX + 0.5, coords.posY + 0.5, coords.posZ + 0.5).distanceTo(center), 3.0)
                     * this.radius
                     / 10.0
               );

               for (int i = 0; i < j && !this.blocks.isEmpty() && this.worldObj.loadedEntityList.size() < 1000; i++) {
                  coords = this.blocks.get(0);
                  EntityFallingBlock entity = new EntityFallingBlock(
                     this.worldObj,
                     coords.posX + 0.5,
                     coords.posY + 0.5,
                     coords.posZ + 0.5,
                     this.worldObj.getBlock(coords.posX, coords.posY, coords.posZ),
                     this.worldObj.getBlockMetadata(coords.posX, coords.posY, coords.posZ)
                  );
                  double d = 12.5 * entity.getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) / this.gravity;
                  entity.motionX = entity.motionX - (entity.posX - this.xCoord - 0.5) / d;
                  entity.motionY = entity.motionY - (entity.posY - this.yCoord - 0.5) / d;
                  entity.motionZ = entity.motionZ - (entity.posZ - this.zCoord - 0.5) / d;
                  entity.motionY += 0.5;
                  entity.fallTime = -100;
                  entity.shouldDropItem = false;
                  this.worldObj.spawnEntityInWorld(entity);
                  this.worldObj.setBlock(coords.posX, coords.posY, coords.posZ, Blocks.air);
                  this.blocks.remove(coords);
               }
            }
         }
      }

      for (Entity entity : list) {
         double dist = entity.getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5);
         if (dist < r) {
            double d = 12.5 * dist / this.gravity;
            entity.motionX = entity.motionX - (entity.posX - this.xCoord - 0.5) / d;
            entity.motionY = entity.motionY - (entity.posY - this.yCoord - 0.5) / d;
            entity.motionZ = entity.motionZ - (entity.posZ - this.zCoord - 0.5) / d;
         }

         if (dist <= Math.min(this.radius / 5, 1) && entity instanceof EntityFallingBlock) {
            entity.setDead();
         }
      }
   }

   public BlockDensityAnomaly.CoreType getType() {
      return BlockDensityAnomaly.CoreType.get(this.getBlockMetadata());
   }

   public AABB getEffectiveBounds() {
      return AABB.getBoundingBox(
            this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 1, this.zCoord + 1
         )
         .expand(this.radius, this.radius, this.radius);
   }

   public void setRange(int range) {
      this.radius = range;
      this.markBlockForUpdate();
   }

   public void setGravity(float gravity) {
      this.gravity = gravity;
      this.markBlockForUpdate();
   }

   @Override
   public void readCustomNBT(CompoundTag nbt) {
      super.readCustomNBT(nbt);
      this.radius = nbt.getByte("Range");
      this.gravity = nbt.hasKey("Gravity", 99) ? nbt.getFloat("Gravity") : 1.0F;
      this.draining = nbt.getFloat("Draining");
      if (nbt.hasKey("LastInteraction", 8)) {
         this.lastInteraction = nbt.getString("LastInteraction");
      }
   }

   @Override
   public void writeCustomNBT(CompoundTag nbt) {
      super.writeCustomNBT(nbt);
      nbt.setByte("Range", (byte)this.radius);
      nbt.setFloat("Gravity", this.gravity);
      nbt.setFloat("Draining", this.draining);
      if (this.lastInteraction != null) {
         nbt.setString("LastInteraction", this.lastInteraction);
      }
   }

   public AABB getRenderBoundingBox() {
      float f = 1.0625F;
      return AABB.getBoundingBox(
            this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 1, this.zCoord + 1
         )
         .expand(f, f, f);
   }

   public double getMaxRenderDistanceSquared() {
      double dist = Minecraft.getMinecraft().gameSettings.renderDistanceChunks * 16;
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
