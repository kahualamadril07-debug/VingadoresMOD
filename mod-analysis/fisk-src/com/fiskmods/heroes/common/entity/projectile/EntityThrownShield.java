package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.weapon.ItemCapsShield;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EntityThrownShield extends EntityThrowable implements IEntityAdditionalSpawnData {
   private EntityLivingBase thrower;
   private String throwerName;
   private ItemStack shieldItem;
   private boolean electroMagnetic;
   private boolean canDoGriefing;
   public float spinTime;
   public float prevSpinTime;
   private HeroIteration shooterSuit;

   public EntityThrownShield(World world) {
      super(world);
      this.func_70105_a(0.8F, 0.09375F);
   }

   public EntityThrownShield(World world, EntityLivingBase entity, HeroIteration iter, ItemStack stack, boolean griefing) {
      super(world, entity);
      this.thrower = entity;
      this.shooterSuit = iter;
      this.canDoGriefing = griefing;
      this.func_70105_a(0.8F, 0.09375F);
      this.setShieldItem(stack);
      this.field_70159_w = this.field_70159_w + entity.field_70159_w / 2.0;
      this.field_70181_x = this.field_70181_x + entity.field_70181_x / 2.0;
      this.field_70179_y = this.field_70179_y + entity.field_70179_y / 2.0;
   }

   protected void func_70088_a() {
      super.func_70088_a();
      this.field_70180_af.func_75682_a(2, (byte)0);
   }

   public boolean getShouldReturn() {
      return this.field_70180_af.func_75683_a(2) > 0;
   }

   public void setShouldReturn(boolean flag) {
      this.field_70180_af.func_75692_b(2, (byte)(flag ? 1 : 0));
   }

   public ItemStack getShieldItem() {
      return this.shieldItem;
   }

   public void setShieldItem(ItemStack stack) {
      this.shieldItem = stack;
      this.electroMagnetic = ItemCapsShield.isElectromagnetic(this.shieldItem);
   }

   public void func_70063_aa() {
   }

   protected float func_70185_h() {
      return 0.03F;
   }

   protected float func_70182_d() {
      return 2.5F;
   }

   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      nbt.func_74757_a("ShouldReturn", this.getShouldReturn());
      nbt.func_74757_a("CanDoGriefing", this.canDoGriefing);
      if (this.shieldItem != null) {
         nbt.func_74782_a("ShieldItem", this.shieldItem.func_77955_b(new NBTTagCompound()));
      }

      if ((this.throwerName == null || this.throwerName.length() == 0) && this.thrower != null && this.thrower instanceof EntityPlayer) {
         this.throwerName = this.thrower.func_70005_c_();
      }

      nbt.func_74778_a("ThrowerName", this.throwerName == null ? "" : this.throwerName);
   }

   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      this.setShouldReturn(nbt.func_74767_n("ShouldReturn"));
      this.electroMagnetic = nbt.func_74767_n("ElectroMagnetic");
      this.canDoGriefing = nbt.func_74767_n("CanDoGriefing");
      if (nbt.func_150297_b("ShieldItem", 10)) {
         this.setShieldItem(ItemStack.func_77949_a(nbt.func_74775_l("ShieldItem")));
      }

      this.throwerName = nbt.func_74779_i("ThrowerName");
      if (this.throwerName != null && this.throwerName.length() == 0) {
         this.throwerName = null;
      }
   }

   public void func_70071_h_() {
      if (!this.field_70170_p.field_72995_K && (this.func_85052_h() == null || !this.func_85052_h().func_70089_S())) {
         this.func_70106_y();
      }

      float velocity;
      if (this.func_70089_S() && this.getShouldReturn() && this.func_85052_h() instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)this.func_85052_h();
         double dist = this.func_70032_d(player);
         if (this.electroMagnetic && this.field_70173_aa > 50) {
            Vec3 vec3 = Vec3.func_72443_a(
                  player.field_70165_t - this.field_70165_t,
                  player.field_70121_D.field_72338_b - this.field_70163_u + player.field_70131_O * 0.6,
                  player.field_70161_v - this.field_70161_v
               )
               .func_72432_b();
            double d = 0.2 + this.field_70173_aa / 15.0F;
            this.field_70159_w = vec3.field_72450_a * d;
            this.field_70181_x = vec3.field_72448_b * d;
            this.field_70179_y = vec3.field_72449_c * d;
            this.field_70145_X = true;
         }

         velocity = MathHelper.func_76133_a(
            this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
         );
         if (!this.field_70170_p.field_72995_K && dist <= MathHelper.func_151237_a(velocity * 3.0F, 1.0, 5.0)) {
            if (player.field_71071_by.func_70448_g() == null) {
               player.func_70062_b(0, this.shieldItem);
               this.shieldItem = null;
            } else if (player.field_71071_by.func_70441_a(this.shieldItem)) {
               this.shieldItem = null;
            }

            this.func_70106_y();
         }
      } else {
         velocity = MathHelper.func_76133_a(
            this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
         );
      }

      this.prevSpinTime = this.spinTime;
      if (this.spinTime == 0.0F) {
         this.spinTime = this.field_70146_Z.nextFloat() * 100.0F;
         this.prevSpinTime = this.spinTime;
      }

      this.spinTime += velocity;
      if (!this.getShouldReturn()) {
         super.func_70071_h_();
      } else {
         super.func_70030_z();
         Vec3 pos = Vec3.func_72443_a(this.field_70165_t, this.field_70163_u, this.field_70161_v);
         Vec3 nextPos = Vec3.func_72443_a(
            this.field_70165_t + this.field_70159_w, this.field_70163_u + this.field_70181_x, this.field_70161_v + this.field_70179_y
         );
         MovingObjectPosition mop = this.field_70170_p.func_72933_a(pos, nextPos);
         pos = Vec3.func_72443_a(this.field_70165_t, this.field_70163_u, this.field_70161_v);
         nextPos = Vec3.func_72443_a(this.field_70165_t + this.field_70159_w, this.field_70163_u + this.field_70181_x, this.field_70161_v + this.field_70179_y);
         if (mop != null) {
            nextPos = Vec3.func_72443_a(mop.field_72307_f.field_72450_a, mop.field_72307_f.field_72448_b, mop.field_72307_f.field_72449_c);
         }

         if (!this.field_70170_p.field_72995_K) {
            Entity entity = null;
            List<Entity> list = this.field_70170_p
               .func_72839_b(this, this.field_70121_D.func_72321_a(this.field_70159_w, this.field_70181_x, this.field_70179_y).func_72314_b(1.0, 1.0, 1.0));
            double minDist = 0.0;

            for (Entity entity1 : list) {
               if (entity1.func_70067_L() && (entity1 != this.func_85052_h() || this.field_70173_aa >= 5)) {
                  AxisAlignedBB aabb = entity1.field_70121_D.func_72314_b(0.3F, 0.3F, 0.3F);
                  MovingObjectPosition mop1 = aabb.func_72327_a(pos, nextPos);
                  if (mop1 != null) {
                     double dist = pos.func_72438_d(mop1.field_72307_f);
                     if (dist < minDist || minDist == 0.0) {
                        entity = entity1;
                        minDist = dist;
                     }
                  }
               }
            }

            if (entity != null) {
               mop = new MovingObjectPosition(entity);
            }
         }

         if (mop != null) {
            this.func_70184_a(mop);
         }

         float motion = MathHelper.func_76133_a(this.field_70159_w * this.field_70159_w + this.field_70179_y * this.field_70179_y);
         this.field_70177_z = (float)(Math.atan2(this.field_70159_w, this.field_70179_y) * 180.0 / Math.PI);
         this.field_70125_A = (float)(Math.atan2(this.field_70181_x, motion) * 180.0 / Math.PI);

         while (this.field_70125_A - this.field_70127_C < -180.0F) {
            this.field_70127_C -= 360.0F;
         }

         while (this.field_70125_A - this.field_70127_C >= 180.0F) {
            this.field_70127_C += 360.0F;
         }

         while (this.field_70177_z - this.field_70126_B < -180.0F) {
            this.field_70126_B -= 360.0F;
         }

         while (this.field_70177_z - this.field_70126_B >= 180.0F) {
            this.field_70126_B += 360.0F;
         }

         this.field_70125_A = this.field_70127_C + (this.field_70125_A - this.field_70127_C) * 0.2F;
         this.field_70177_z = this.field_70126_B + (this.field_70177_z - this.field_70126_B) * 0.2F;
         this.field_70165_t = this.field_70165_t + this.field_70159_w;
         this.field_70163_u = this.field_70163_u + this.field_70181_x;
         this.field_70161_v = this.field_70161_v + this.field_70179_y;
         float f = 0.99F;
         float f1 = this.func_70185_h();
         if (this.func_70090_H()) {
            for (int i = 0; i < 4; i++) {
               float f2 = 0.25F;
               this.field_70170_p
                  .func_72869_a(
                     "bubble",
                     this.field_70165_t - this.field_70159_w * f2,
                     this.field_70163_u - this.field_70181_x * f2,
                     this.field_70161_v - this.field_70179_y * f2,
                     this.field_70159_w,
                     this.field_70181_x,
                     this.field_70179_y
                  );
            }

            f = 0.8F;
         }

         this.field_70159_w *= f;
         this.field_70181_x *= f;
         this.field_70179_y *= f;
         this.field_70181_x -= f1;
         this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
      }
   }

   protected void func_70184_a(MovingObjectPosition mop) {
      if (mop.field_72313_a == MovingObjectType.BLOCK) {
         int x = mop.field_72311_b;
         int y = mop.field_72312_c;
         int z = mop.field_72309_d;
         Block block = this.field_70170_p.func_147439_a(x, y, z);
         if (!this.field_70170_p.field_72995_K
            && this.canDoGriefing
            && block.func_149688_o() == Material.field_151592_s
            && block.func_149712_f(this.field_70170_p, x, y, z) >= 0.0F
            && GriefRules.THROWNSHIELD.get()) {
            ForgeDirection dir = ForgeDirection.getOrientation(mop.field_72310_e);
            ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
            int r = 1;

            for (int i = -r; i <= r; i++) {
               for (int j = -r; j <= r; j++) {
                  int x1 = x + (dir.ordinal() >= 2 && rot.offsetX == 0 ? 0 : i);
                  int y1 = y + (dir.ordinal() > 1 && rot.offsetY == 0 ? j : 0);
                  int z1 = z + (dir.ordinal() < 2 ? j : (rot.offsetZ != 0 ? i : 0));
                  Block block1 = this.field_70170_p.func_147439_a(x1, y1, z1);
                  if (block1.func_149688_o() == Material.field_151592_s && block.func_149712_f(this.field_70170_p, x1, y1, z1) >= 0.0F) {
                     this.field_70170_p.func_147480_a(x1, y1, z1, true);
                  }
               }
            }
         } else if (block.func_149668_a(this.field_70170_p, x, y, z) == null) {
            if (!this.field_70170_p.field_72995_K
               && this.canDoGriefing
               && (block == Blocks.field_150395_bd || block == Blocks.field_150398_cm)
               && GriefRules.THROWNSHIELD.get()) {
               if (block == Blocks.field_150398_cm) {
                  int metadata = this.field_70170_p.func_72805_g(x, y, z);
                  int i = BlockDoublePlant.func_149890_d(metadata);
                  if (BlockDoublePlant.func_149887_c(metadata) && (i == 0 || i == 2)) {
                     this.field_70170_p.func_147480_a(x, y, z, true);
                     this.field_70170_p.func_147465_d(x, y - 1, z, Blocks.field_150329_H, i == 0 ? 1 : 2, 2);
                     return;
                  }
               }

               this.field_70170_p.func_147480_a(x, y, z, true);
            }

            return;
         }
      }

      if (this.func_85052_h() != null && mop.field_72308_g != this.func_85052_h()) {
         float velocity = MathHelper.func_76133_a(
            this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
         );
         float f = 0.75F;
         if (mop.field_72308_g != null) {
            DamageSource source = ModDamageSources.causeShieldDamage(this, this.func_85052_h());
            Hero hero = HeroTracker.get(this.func_85052_h());
            float damage = 7.0F;
            damage = SHHelper.calculateItemDamage(this.func_85052_h(), hero, mop.field_72308_g, this.shieldItem, damage, true) * 1.5F;
            if (mop.field_72308_g.func_70097_a(source, MathHelper.func_76131_a(damage * velocity, 0.0F, damage))) {
               SHHelper.ignite(mop.field_72308_g, EnchantmentHelper.func_77506_a(Enchantment.field_77334_n.field_77352_x, this.shieldItem) * 2);
               if (!this.field_70170_p.field_72995_K && this.shieldItem != null) {
                  this.shieldItem.func_77972_a(1, this.func_85052_h());
               }
            }

            Vec3 motion = Vectors.multiply(Vectors.centerOf(this).func_72444_a(Vectors.centerOf(this.func_85052_h())), velocity * f / 10.0F);
            this.field_70159_w = motion.field_72450_a;
            this.field_70181_x = motion.field_72448_b + 0.175;
            this.field_70179_y = motion.field_72449_c;
         } else {
            int x = MathHelper.func_76128_c(this.field_70165_t);
            int y = MathHelper.func_76128_c(this.field_70163_u + this.func_70047_e());
            int z = MathHelper.func_76128_c(this.field_70161_v);
            if (velocity < 0.75F && this.electroMagnetic && this.field_70173_aa < 50) {
               this.field_70173_aa = 50;
            } else if (!this.field_70170_p.func_147437_c(x, y, z) && this.field_70170_p.func_147439_a(x, y, z).func_149662_c()) {
               if (this.electroMagnetic) {
                  if (this.field_70173_aa < 50) {
                     this.field_70173_aa = 50;
                  }
               } else {
                  this.func_70106_y();
               }
            } else if (velocity > 0.5F) {
               ForgeDirection dir = ForgeDirection.getOrientation(mop.field_72310_e);
               Block block = this.field_70170_p.func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d);
               if (block.func_149688_o() != Material.field_151579_a) {
                  block.func_149670_a(this.field_70170_p, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d, this);
               }

               if (block.func_149668_a(this.field_70170_p, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d) != null
                  && this.field_70170_p.func_147437_c(mop.field_72311_b + dir.offsetX, mop.field_72312_c + dir.offsetY, mop.field_72309_d + dir.offsetZ)) {
                  this.field_70159_w = this.field_70159_w * ((1 - Math.abs(dir.offsetX) * 2) * f);
                  this.field_70181_x = this.field_70181_x * ((1 - Math.abs(dir.offsetY) * 2) * f);
                  this.field_70179_y = this.field_70179_y * ((1 - Math.abs(dir.offsetZ) * 2) * f);
               }
            } else if (this.electroMagnetic) {
               if (this.field_70173_aa < 50) {
                  this.field_70173_aa = 50;
               }
            } else {
               this.func_70106_y();
            }
         }

         this.field_70170_p.func_72956_a(this, SHSounds.ITEM_SHIELD_HIT.toString(), 1.0F, 1.0F + (this.field_70146_Z.nextFloat() - 0.5F) * 0.2F);
         this.setShouldReturn(true);
      }
   }

   public void func_70106_y() {
      if (!this.field_70170_p.field_72995_K && this.shieldItem != null && !this.field_70128_L) {
         if (this.func_85052_h() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)this.func_85052_h();
            if (this.func_70032_d(player) <= 5.0F) {
               if (player.field_71071_by.func_70448_g() == null) {
                  player.func_70062_b(0, this.shieldItem);
                  this.shieldItem = null;
               } else if (player.field_71071_by.func_70441_a(this.shieldItem)) {
                  this.shieldItem = null;
               }
            }
         }

         if (this.shieldItem != null) {
            EntityItem entityitem = new EntityItem(this.field_70170_p);
            entityitem.func_70012_b(this.field_70165_t, this.field_70163_u, this.field_70161_v, 0.0F, 0.0F);
            entityitem.func_92058_a(this.shieldItem);
            this.field_70170_p.func_72838_d(entityitem);
         }
      }

      super.func_70106_y();
   }

   public HeroIteration getShooterSuit() {
      return this.shooterSuit;
   }

   public EntityLivingBase func_85052_h() {
      if (this.thrower == null && this.throwerName != null && this.throwerName.length() > 0) {
         this.thrower = this.field_70170_p.func_72924_a(this.throwerName);
      }

      return this.thrower;
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.field_70170_p.func_73045_a(buf.readInt());
      if (entity instanceof EntityLivingBase) {
         this.thrower = (EntityLivingBase)entity;
      }

      if (buf.readBoolean()) {
         this.setShieldItem(ByteBufUtils.readItemStack(buf));
      }

      String s = ByteBufUtils.readUTF8String(buf);
      this.shooterSuit = s.isEmpty() ? null : HeroIteration.get(s);
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.thrower != null ? this.thrower.func_145782_y() : -1);
      buf.writeBoolean(this.shieldItem != null);
      if (this.shieldItem != null) {
         ByteBufUtils.writeItemStack(buf, this.shieldItem);
      }

      ByteBufUtils.writeUTF8String(buf, this.shooterSuit != null ? this.shooterSuit.getName() : "");
   }
}
