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
         this.worldObj
            .playSoundEffect(
               this.xCoord + 0.5,
               this.yCoord + 0.5,
               this.zCoord + 0.5,
               SHSounds.BLOCK_BULLETPRESS_PRESS.toString(),
               0.5F,
               this.worldObj.rand.nextFloat() * 0.1F + 0.9F
            );
         this.pressAmount = 1.0F;
         this.pressing = false;
         if (!this.worldObj.isRemote) {
            float f = 0.0625F;
            AABB aabb = AABB.getBoundingBox(
                  this.xCoord,
                  this.yCoord + f * 20.0F,
                  this.zCoord,
                  this.xCoord + 1,
                  this.yCoord + f * 24.0F,
                  this.zCoord + 1
               )
               .contract(f * 3.0F, 0.0, f * 3.0F);

            for (LivingEntity entity : this.worldObj.getEntitiesWithinAABB(LivingEntity.class, aabb)) {
               if (entity.boundingBox.minY >= aabb.minY && entity.boundingBox.maxY <= aabb.maxY) {
                  entity.attackEntityFrom(ModDamageSources.BULLET_PRESS, 1.0F + entity.getHealth() + entity.getAbsorptionAmount());
               }
            }
         } else {
            int[] rot = new int[]{0, 3, 2, 1};
            int dir = HorizontalDirectionalBlock.getDirection(this.getBlockMetadata());
            Vec3 v = Vec3.createVectorHelper(0.0, 1.26F, -0.125);
            v = Vectors.rotateAroundY(v, (Math.PI / 2) * rot[dir]);
            String s = "blockcrack_" + Block.getIdFromBlock(Blocks.anvil) + "_0";
            float f = 0.4F;

            for (int i = 0; i < 3; i++) {
               this.worldObj
                  .spawnParticle(
                     s,
                     this.xCoord + 0.5 + v.xCoord,
                     this.yCoord + v.yCoord,
                     this.zCoord + 0.5 + v.zCoord,
                     (this.worldObj.rand.nextFloat() * 2.0F - 1.0F) * f,
                     0.0,
                     (this.worldObj.rand.nextFloat() * 2.0F - 1.0F) * f
                  );
            }
         }
      } else if (Math.abs(this.pressAmount = this.pressAmount - this.pressAmount / 3.0F) < 0.01F) {
         this.pressAmount = 0.0F;
      }
   }

   public AABB getRenderBoundingBox() {
      return AABB.getBoundingBox(
         this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 2, this.zCoord + 1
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
         this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord, this.getBlockType(), 1, 54);
         this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
      }
   }
}
