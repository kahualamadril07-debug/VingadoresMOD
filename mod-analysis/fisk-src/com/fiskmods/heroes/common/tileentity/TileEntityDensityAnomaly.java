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
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityDensityAnomaly extends TileEntityContainer implements ISidedInventory {
   private List<DimensionalCoords> blocks;
   public int radius;
   public float gravity;
   public float draining;
   public float prevDraining;
   public String lastInteraction;

   public TileEntityDensityAnomaly() {
   }

   public void func_145845_h() {
      BlockDensityAnomaly.CoreType type = this.getType();
      float r = this.radius;
      if (type == BlockDensityAnomaly.CoreType.BLACK) {
         r *= 3.0F;
      }

      List<Entity> list = this.field_145850_b
         .func_72872_a(
            Entity.class,
            AxisAlignedBB.func_72330_a(
                  this.field_145851_c, this.field_145848_d, this.field_145849_e, this.field_145851_c + 1, this.field_145848_d + 1, this.field_145849_e + 1
               )
               .func_72314_b(r, r, r)
         );
      this.prevDraining = this.draining;
      if (type != BlockDensityAnomaly.CoreType.POSITIVE && type != BlockDensityAnomaly.CoreType.BLACK) {
         if (type != BlockDensityAnomaly.CoreType.WHITE && this.gravity >= 0.0F) {
            this.field_145850_b.func_72921_c(this.field_145851_c, this.field_145848_d, this.field_145849_e, BlockDensityAnomaly.CoreType.WHITE.ordinal(), 2);
            type = this.getType();
            this.field_145850_b
               .func_72980_b(
                  this.field_145851_c + 0.5,
                  this.field_145848_d + 0.5,
                  this.field_145849_e + 0.5,
                  "random.fizz",
                  1.0F,
                  0.8F + (this.field_145850_b.field_73012_v.nextFloat() - this.field_145850_b.field_73012_v.nextFloat()) * 0.4F,
                  false
               );
            double spread = 1.5;

            for (int i = 0; i < 100; i++) {
               SHParticleType.SUBATOMIC_CHARGE
                  .spawn(
                     this.field_145851_c + 0.5 + (this.field_145850_b.field_73012_v.nextDouble() - 0.5) * spread,
                     this.field_145848_d + 0.5 + (this.field_145850_b.field_73012_v.nextDouble() - 0.5) * spread,
                     this.field_145849_e + 0.5 + (this.field_145850_b.field_73012_v.nextDouble() - 0.5) * spread,
                     0.0,
                     0.0,
                     0.0
                  );
            }
         } else if (this.gravity >= 2.0F) {
            this.field_145850_b.func_72921_c(this.field_145851_c, this.field_145848_d, this.field_145849_e, BlockDensityAnomaly.CoreType.BLACK.ordinal(), 2);
            this.setGravity(2.0F);
            type = this.getType();
            this.field_145850_b.func_72876_a(null, this.field_145851_c + 0.5, this.field_145848_d + 0.5, this.field_145849_e + 0.5, this.radius, true);

            for (int i = 0; i < this.func_70302_i_(); i++) {
               this.func_70299_a(i, null);
            }

            if (this.lastInteraction != null) {
               EntityPlayer player = this.field_145850_b.func_72924_a(this.lastInteraction);
               if (player != null) {
                  player.func_71029_a(SHAchievements.BLACK_HOLE);
               }
            }
         }
      }

      if (this.radius > 0) {
         if (type != BlockDensityAnomaly.CoreType.BLACK) {
            boolean flag = false;

            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
               ItemStack stack = this.func_70301_a(dir.ordinal());
               if (stack != null && stack.func_77973_b() instanceof ItemSubatomicBattery && ItemSubatomicBattery.getCharge(stack) < 1.0F) {
                  flag = true;
                  if (!this.field_145850_b.field_72995_K) {
                     stack.func_77964_b(stack.func_77960_j() + 1);
                     this.gravity += 0.01F;
                  } else {
                     double x = this.field_145851_c + 0.5 + dir.offsetX * 0.5;
                     double y = this.field_145848_d + 0.5 + dir.offsetY * 0.5;
                     double z = this.field_145849_e + 0.5 + dir.offsetZ * 0.5;
                     double spread = this.radius * this.gravity;
                     double motion = 0.25 * this.gravity;
                     int i = MathHelper.func_76123_f(Math.abs(this.gravity) * this.radius) / 2;

                     for (int j = 0; j < i; j++) {
                        double x1 = x + (this.field_145850_b.field_73012_v.nextDouble() - 0.5) * spread;
                        double y1 = y + (this.field_145850_b.field_73012_v.nextDouble() - 0.5) * spread;
                        double z1 = z + (this.field_145850_b.field_73012_v.nextDouble() - 0.5) * spread;
                        Vec3 mot = Vec3.func_72443_a(x1 - x, y1 - y, z1 - z).func_72432_b();
                        SHParticleType.SUBATOMIC_CHARGE
                           .spawn(x1, y1, z1, -mot.field_72450_a * motion, -mot.field_72448_b * motion, -mot.field_72449_c * motion);
                     }
                  }
               }
            }

            if (flag && this.draining < 1.0F) {
               this.draining += 0.05F;
            } else if (!flag && this.draining > 0.0F) {
               this.draining -= 0.1F;
            }

            this.draining = MathHelper.func_76131_a(this.draining, 0.0F, 1.0F);
            if (flag) {
               if (this.draining == 1.0F && this.prevDraining < 1.0F && this.field_145850_b.field_72995_K) {
                  FiskHeroes.proxy.playSound(null, "absorb", 0.0F, 0.0F, this.field_145851_c, this.field_145848_d, this.field_145849_e);
               } else if (this.draining > 0.0F && this.prevDraining == 0.0F && !this.field_145850_b.field_72995_K) {
                  this.field_145850_b
                     .func_72908_a(this.field_145851_c, this.field_145848_d, this.field_145849_e, SHSounds.ITEM_BATTERY_ON.toString(), 1.0F, 1.0F);
               }

               this.markBlockForUpdate();
            }
         }

         if (this.gravity > 0.0F && type == BlockDensityAnomaly.CoreType.BLACK) {
            Vec3 center = Vec3.func_72443_a(this.field_145851_c + 0.5, this.field_145848_d + 0.5, this.field_145849_e + 0.5);
            if (this.blocks == null || this.field_145850_b.func_82737_E() % 20L == 1L) {
               this.blocks = new ArrayList<>();
               int size = this.radius + 1;

               for (int i = -size; i <= size; i++) {
                  for (int j = -size; j <= size; j++) {
                     for (int k = -size; k <= size; k++) {
                        double layer = center.func_72438_d(center.func_72441_c(i, j, k));
                        if (layer < size) {
                           Block block = this.field_145850_b.func_147439_a(this.field_145851_c + i, this.field_145848_d + j, this.field_145849_e + k);
                           if (block != Blocks.field_150350_a
                              && (
                                 block.func_149712_f(this.field_145850_b, this.field_145851_c + i, this.field_145848_d + j, this.field_145849_e + k) >= 0.0F
                                    || block instanceof BlockLiquid
                              )) {
                              this.blocks.add(new DimensionalCoords(this.field_145851_c + i, this.field_145848_d + j, this.field_145849_e + k, 0));
                           }
                        }
                     }
                  }
               }

               this.blocks
                  .sort(
                     Comparator.comparingDouble(
                        t -> Vec3.func_72443_a(t.field_71574_a + 0.5, t.field_71572_b + 0.5, t.field_71573_c + 0.5).func_72438_d(center)
                     )
                  );
            }

            if (!this.field_145850_b.field_72995_K && this.blocks != null && !this.blocks.isEmpty()) {
               DimensionalCoords coords = this.blocks.get(0);
               int j = MathHelper.func_76143_f(
                  Math.pow(Vec3.func_72443_a(coords.field_71574_a + 0.5, coords.field_71572_b + 0.5, coords.field_71573_c + 0.5).func_72438_d(center), 3.0)
                     * this.radius
                     / 10.0
               );

               for (int i = 0; i < j && !this.blocks.isEmpty() && this.field_145850_b.field_72996_f.size() < 1000; i++) {
                  coords = this.blocks.get(0);
                  EntityFallingBlock entity = new EntityFallingBlock(
                     this.field_145850_b,
                     coords.field_71574_a + 0.5,
                     coords.field_71572_b + 0.5,
                     coords.field_71573_c + 0.5,
                     this.field_145850_b.func_147439_a(coords.field_71574_a, coords.field_71572_b, coords.field_71573_c),
                     this.field_145850_b.func_72805_g(coords.field_71574_a, coords.field_71572_b, coords.field_71573_c)
                  );
                  double d = 12.5 * entity.func_70011_f(this.field_145851_c + 0.5, this.field_145848_d + 0.5, this.field_145849_e + 0.5) / this.gravity;
                  entity.field_70159_w = entity.field_70159_w - (entity.field_70165_t - this.field_145851_c - 0.5) / d;
                  entity.field_70181_x = entity.field_70181_x - (entity.field_70163_u - this.field_145848_d - 0.5) / d;
                  entity.field_70179_y = entity.field_70179_y - (entity.field_70161_v - this.field_145849_e - 0.5) / d;
                  entity.field_70181_x += 0.5;
                  entity.field_145812_b = -100;
                  entity.field_145813_c = false;
                  this.field_145850_b.func_72838_d(entity);
                  this.field_145850_b.func_147449_b(coords.field_71574_a, coords.field_71572_b, coords.field_71573_c, Blocks.field_150350_a);
                  this.blocks.remove(coords);
               }
            }
         }
      }

      for (Entity entity : list) {
         double dist = entity.func_70011_f(this.field_145851_c + 0.5, this.field_145848_d + 0.5, this.field_145849_e + 0.5);
         if (dist < r) {
            double d = 12.5 * dist / this.gravity;
            entity.field_70159_w = entity.field_70159_w - (entity.field_70165_t - this.field_145851_c - 0.5) / d;
            entity.field_70181_x = entity.field_70181_x - (entity.field_70163_u - this.field_145848_d - 0.5) / d;
            entity.field_70179_y = entity.field_70179_y - (entity.field_70161_v - this.field_145849_e - 0.5) / d;
         }

         if (dist <= Math.min(this.radius / 5, 1) && entity instanceof EntityFallingBlock) {
            entity.func_70106_y();
         }
      }
   }

   public BlockDensityAnomaly.CoreType getType() {
      return BlockDensityAnomaly.CoreType.get(this.func_145832_p());
   }

   public AxisAlignedBB getEffectiveBounds() {
      return AxisAlignedBB.func_72330_a(
            this.field_145851_c, this.field_145848_d, this.field_145849_e, this.field_145851_c + 1, this.field_145848_d + 1, this.field_145849_e + 1
         )
         .func_72314_b(this.radius, this.radius, this.radius);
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
   public void readCustomNBT(NBTTagCompound nbt) {
      super.readCustomNBT(nbt);
      this.radius = nbt.func_74771_c("Range");
      this.gravity = nbt.func_150297_b("Gravity", 99) ? nbt.func_74760_g("Gravity") : 1.0F;
      this.draining = nbt.func_74760_g("Draining");
      if (nbt.func_150297_b("LastInteraction", 8)) {
         this.lastInteraction = nbt.func_74779_i("LastInteraction");
      }
   }

   @Override
   public void writeCustomNBT(NBTTagCompound nbt) {
      super.writeCustomNBT(nbt);
      nbt.func_74774_a("Range", (byte)this.radius);
      nbt.func_74776_a("Gravity", this.gravity);
      nbt.func_74776_a("Draining", this.draining);
      if (this.lastInteraction != null) {
         nbt.func_74778_a("LastInteraction", this.lastInteraction);
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      float f = 1.0625F;
      return AxisAlignedBB.func_72330_a(
            this.field_145851_c, this.field_145848_d, this.field_145849_e, this.field_145851_c + 1, this.field_145848_d + 1, this.field_145849_e + 1
         )
         .func_72314_b(f, f, f);
   }

   public double func_145833_n() {
      double dist = Minecraft.func_71410_x().field_71474_y.field_151451_c * 16;
      return dist * dist;
   }

   public int func_70302_i_() {
      return ForgeDirection.VALID_DIRECTIONS.length;
   }

   public String func_145825_b() {
      return "Particle Core";
   }

   public int[] func_94128_d(int side) {
      return new int[]{side};
   }

   public boolean func_102007_a(int slot, ItemStack item, int side) {
      BlockDensityAnomaly.CoreType type = this.getType();
      return type != BlockDensityAnomaly.CoreType.POSITIVE && type.isCollidable && item.func_77973_b() instanceof ItemSubatomicBattery;
   }

   public boolean func_102008_b(int slot, ItemStack item, int side) {
      return true;
   }
}
