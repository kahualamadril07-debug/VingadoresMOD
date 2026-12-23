package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.BlockBulletPress;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

public class TileEntityBulletPress extends TileEntitySH {
   private boolean pressing;
   private float pressTarget;
   public float pressAmount;
   public float prevPressAmount;

   public TileEntityBulletPress() {
   }

   public void func_145845_h() {
      this.prevPressAmount = this.pressAmount;
      if (this.pressing) {
         this.field_145850_b
            .func_72908_a(
               this.field_145851_c + 0.5,
               this.field_145848_d + 0.5,
               this.field_145849_e + 0.5,
               SHSounds.BLOCK_BULLETPRESS_PRESS.toString(),
               0.5F,
               this.field_145850_b.field_73012_v.nextFloat() * 0.1F + 0.9F
            );
         this.pressAmount = 1.0F;
         this.pressing = false;
         if (!this.field_145850_b.field_72995_K) {
            float f = 0.0625F;
            AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(
                  this.field_145851_c,
                  this.field_145848_d + f * 20.0F,
                  this.field_145849_e,
                  this.field_145851_c + 1,
                  this.field_145848_d + f * 24.0F,
                  this.field_145849_e + 1
               )
               .func_72331_e(f * 3.0F, 0.0, f * 3.0F);

            for (EntityLivingBase entity : this.field_145850_b.func_72872_a(EntityLivingBase.class, aabb)) {
               if (entity.field_70121_D.field_72338_b >= aabb.field_72338_b && entity.field_70121_D.field_72337_e <= aabb.field_72337_e) {
                  entity.func_70097_a(ModDamageSources.BULLET_PRESS, 1.0F + entity.func_110143_aJ() + entity.func_110139_bj());
               }
            }
         } else {
            int[] rot = new int[]{0, 3, 2, 1};
            int dir = BlockDirectional.func_149895_l(this.func_145832_p());
            Vec3 v = Vec3.func_72443_a(0.0, 1.26F, -0.125);
            v = Vectors.rotateAroundY(v, (Math.PI / 2) * rot[dir]);
            String s = "blockcrack_" + Block.func_149682_b(Blocks.field_150467_bQ) + "_0";
            float f = 0.4F;

            for (int i = 0; i < 3; i++) {
               this.field_145850_b
                  .func_72869_a(
                     s,
                     this.field_145851_c + 0.5 + v.field_72450_a,
                     this.field_145848_d + v.field_72448_b,
                     this.field_145849_e + 0.5 + v.field_72449_c,
                     (this.field_145850_b.field_73012_v.nextFloat() * 2.0F - 1.0F) * f,
                     0.0,
                     (this.field_145850_b.field_73012_v.nextFloat() * 2.0F - 1.0F) * f
                  );
            }
         }
      } else if (Math.abs(this.pressAmount = this.pressAmount - this.pressAmount / 3.0F) < 0.01F) {
         this.pressAmount = 0.0F;
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.func_72330_a(
         this.field_145851_c, this.field_145848_d, this.field_145849_e, this.field_145851_c + 1, this.field_145848_d + 2, this.field_145849_e + 1
      );
   }

   @Override
   protected void readCustomNBT(NBTTagCompound nbt) {
   }

   @Override
   protected void writeCustomNBT(NBTTagCompound nbt) {
   }

   public boolean func_145842_c(int key, int value) {
      if (key == 1) {
         this.pressing = true;
         return true;
      } else {
         return super.func_145842_c(key, value);
      }
   }

   public void press() {
      this.pressing = true;
      if (this.func_145838_q() instanceof BlockBulletPress) {
         this.field_145850_b.func_147452_c(this.field_145851_c, this.field_145848_d, this.field_145849_e, this.func_145838_q(), 1, 54);
         this.field_145850_b.func_147459_d(this.field_145851_c, this.field_145848_d, this.field_145849_e, this.func_145838_q());
      }
   }
}
