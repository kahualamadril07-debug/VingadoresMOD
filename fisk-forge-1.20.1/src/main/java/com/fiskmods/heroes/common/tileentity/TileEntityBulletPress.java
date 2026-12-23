package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.BlockBulletPress;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TileEntityBulletPress extends TileEntitySH {
   private boolean pressing;
   private float pressTarget;
   public float pressAmount;
   public float prevPressAmount;

   public TileEntityBulletPress() {
   }

   public void updateEntity() {
      this.prevPressAmount = this.pressAmount;
      if (this.pressing) {
         this.level
            .playSound(
               this.x + 0.5,
               this.y + 0.5,
               this.z + 0.5,
               SHSounds.BLOCK_BULLETPRESS_PRESS.toString(),
               0.5F,
               this.level.random.nextFloat() * 0.1F + 0.9F
            );
         this.pressAmount = 1.0F;
         this.pressing = false;
         if (!this.level.isClientSide) {
            float f = 0.0625F;
            AABB aabb = AABB.getBoundingBox(
                  this.x,
                  this.y + f * 20.0F,
                  this.z,
                  this.x + 1,
                  this.y + f * 24.0F,
                  this.z + 1
               )
               .contract(f * 3.0F, 0.0, f * 3.0F);

            for (LivingEntity entity : this.level.getEntitiesOfClass(LivingEntity.class, aabb)) {
               if (entity.getBoundingBox().minY >= aabb.minY && entity.getBoundingBox().maxY <= aabb.maxY) {
                  entity.hurt(ModDamageSources.BULLET_PRESS, 1.0F + entity.getHealth() + entity.getAbsorptionAmount());
               }
            }
         } else {
            int[] rot = new int[]{0, 3, 2, 1};
            int dir = HorizontalDirectionalBlock.getDirection(this.getBlockMetadata());
            Vec3 v = Vec3.create(0.0, 1.26F, -0.125);
            v = Vectors.yRot(v, (Math.PI / 2) * rot[dir]);
            String s = "blockcrack_" + Block.getIdFromBlock(Blocks.anvil) + "_0";
            float f = 0.4F;

            for (int i = 0; i < 3; i++) {
               this.level
                  .spawnParticle(
                     s,
                     this.x + 0.5 + v.x,
                     this.y + v.y,
                     this.z + 0.5 + v.z,
                     (this.level.random.nextFloat() * 2.0F - 1.0F) * f,
                     0.0,
                     (this.level.random.nextFloat() * 2.0F - 1.0F) * f
                  );
            }
         }
      } else if (Math.abs(this.pressAmount = this.pressAmount - this.pressAmount / 3.0F) < 0.01F) {
         this.pressAmount = 0.0F;
      }
   }

   public AABB getRenderBoundingBox() {
      return AABB.getBoundingBox(
         this.x, this.y, this.z, this.x + 1, this.y + 2, this.z + 1
      );
   }

   @Override
   protected void readCustomNBT(CompoundTag nbt) {
   }

   @Override
   protected void writeCustomNBT(CompoundTag nbt) {
   }

   public boolean receiveClientEvent(int key, int value) {
      if (key == 1) {
         this.pressing = true;
         return true;
      } else {
         return super.receiveClientEvent(key, value);
      }
   }

   public void press() {
      this.pressing = true;
      if (this.getBlockType() instanceof BlockBulletPress) {
         this.level.addBlockEvent(this.x, this.y, this.z, this.getBlockType(), 1, 54);
         this.level.updateNeighborsAt(this.x, this.y, this.z, this.getBlockType());
      }
   }
}
