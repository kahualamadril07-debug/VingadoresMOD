package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.entity.projectile.IButtonActivator;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class EntityTrickArrow extends EntityArrow implements IEntityAdditionalSpawnData, IButtonActivator {
   protected String shooterName = null;
   private ItemStack arrowItem;
   private int arrowId;
   private boolean noEntity;
   protected Block inTile;
   protected int field_70253_h;
   protected int xTile = -1;
   protected int yTile = -1;
   protected int zTile = -1;
   protected int field_70252_j;
   protected int field_70257_an;
   public boolean field_70254_i;
   public boolean horizontal;
   private int knockbackStrength;
   public float spinTime;
   public float prevSpinTime;

   public EntityTrickArrow(World world) {
      super(world);
      this.field_70129_M = 0.0F;
      this.init(null, false);
   }

   public EntityTrickArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
      this.init(null, false);
   }

   public EntityTrickArrow(World world, EntityLivingBase shooter, float velocity) {
      this(world, shooter, velocity, false);
   }

   public EntityTrickArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontalBow) {
      super(world);
      this.init(shooter, horizontalBow);
      this.shootFrom(shooter, velocity);
   }

   protected void init(EntityLivingBase shooter, boolean horizontalBow) {
      this.field_70155_l = 10.0;
      this.field_70250_c = shooter;
      this.horizontal = horizontalBow;
      if (shooter instanceof EntityPlayer) {
         this.field_70251_a = 1;
      }

      this.func_70105_a(0.2F, 0.2F);
   }

   protected void shootFrom(Entity shooter, float velocity) {
      this.func_70012_b(
         shooter.field_70165_t, shooter.field_70163_u + shooter.func_70047_e(), shooter.field_70161_v, shooter.field_70177_z, shooter.field_70125_A
      );
      this.field_70165_t = this.field_70165_t - MathHelper.func_76134_b(this.field_70177_z / 180.0F * (float) Math.PI) * 0.16F;
      this.field_70163_u -= 0.1;
      this.field_70161_v = this.field_70161_v - MathHelper.func_76126_a(this.field_70177_z / 180.0F * (float) Math.PI) * 0.16F;
      this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
      this.field_70129_M = 0.0F;
      this.field_70159_w = -MathHelper.func_76126_a(this.field_70177_z / 180.0F * (float) Math.PI)
         * MathHelper.func_76134_b(this.field_70125_A / 180.0F * (float) Math.PI);
      this.field_70179_y = MathHelper.func_76134_b(this.field_70177_z / 180.0F * (float) Math.PI)
         * MathHelper.func_76134_b(this.field_70125_A / 180.0F * (float) Math.PI);
      this.field_70181_x = -MathHelper.func_76126_a(this.field_70125_A / 180.0F * (float) Math.PI);
      this.func_70186_c(
         this.field_70159_w,
         this.field_70181_x,
         this.field_70179_y,
         velocity * this.getVelocityFactor(),
         this.getStrayFactor() * (this.horizontal ? 0.5F : 1.0F)
      );
   }

   public void func_70186_c(double x, double y, double z, float speed, float stray) {
      float f = MathHelper.func_76133_a(x * x + y * y + z * z);
      x /= f;
      y /= f;
      z /= f;
      x += this.field_70146_Z.nextGaussian() * (this.field_70146_Z.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      y += this.field_70146_Z.nextGaussian() * (this.field_70146_Z.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      z += this.field_70146_Z.nextGaussian() * (this.field_70146_Z.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      x *= speed;
      y *= speed;
      z *= speed;
      this.field_70159_w = x;
      this.field_70181_x = y;
      this.field_70179_y = z;
      float f1 = MathHelper.func_76133_a(x * x + z * z);
      this.field_70126_B = this.field_70177_z = (float)(Math.atan2(x, z) * 180.0 / Math.PI);
      this.field_70127_C = this.field_70125_A = (float)(Math.atan2(y, f1) * 180.0 / Math.PI);
      this.field_70252_j = 0;
   }

   public Entity getShooter() {
      if (this.field_70250_c == null && this.shooterName != null) {
         this.field_70250_c = this.field_70170_p.func_72924_a(this.shooterName);
      }

      return this.field_70250_c;
   }

   protected void func_70088_a() {
      super.func_70088_a();
      this.field_70180_af.func_75682_a(17, "");
   }

   public EntityTrickArrow setArrowItem(ItemStack stack) {
      this.arrowItem = stack;
      return this;
   }

   public ItemStack getArrowItem() {
      if (this.arrowItem == null) {
         this.arrowItem = ArrowTypeManager.NORMAL.makeItem();
      }

      return this.arrowItem;
   }

   public EntityTrickArrow setArrowId(int id) {
      if (this.arrowItem != null && this.arrowItem.func_77960_j() != id) {
         this.arrowItem.func_77964_b(id);
         this.setArrowItem(this.arrowItem);
      }

      this.arrowId = id;
      return this;
   }

   public int getArrowId() {
      return this.arrowId;
   }

   public String getHero() {
      return this.field_70180_af.func_75681_e(17);
   }

   public EntityTrickArrow setHero(String s) {
      this.field_70180_af.func_75692_b(17, s == null ? "" : s);
      return this;
   }

   public EntityTrickArrow setNoEntity() {
      this.noEntity = true;
      return this;
   }

   public boolean getNoEntity() {
      return this.noEntity;
   }

   public void func_70071_h_() {
      super.func_70030_z();
      this.updateAngles();
      this.checkInGround();
      if (this.field_70249_b > 0) {
         this.field_70249_b--;
      }

      if (this.field_70254_i) {
         this.updateInGround();
      } else {
         this.updateInAir();
      }
   }

   @SideOnly(Side.CLIENT)
   public void func_70016_h(double x, double y, double z) {
      if (this.field_70127_C == 0.0F && this.field_70126_B == 0.0F) {
         this.field_70252_j = 0;
      }

      super.func_70016_h(x, y, z);
   }

   public void func_70100_b_(EntityPlayer player) {
      if (!this.field_70170_p.field_72995_K && this.field_70254_i && this.field_70249_b <= 0) {
         boolean flag = this.field_70251_a == 1 || this.field_70251_a == 2 && player.field_71075_bZ.field_75098_d;
         if (this.field_70251_a == 1 && !player.field_71071_by.func_70441_a(this.arrowItem)) {
            flag = false;
         }

         if (flag) {
            this.func_85030_a("random.pop", 0.2F, ((this.field_70146_Z.nextFloat() - this.field_70146_Z.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            player.func_71001_a(this, 1);
            this.func_70106_y();
         }
      }
   }

   protected DamageSource getDamageSource(Entity entity) {
      return DamageSource.func_76353_a(this, this.field_70250_c);
   }

   protected boolean canTargetEntity(Entity entity) {
      return !(entity instanceof EntityEnderman);
   }

   public int getKnockbackStrength() {
      return this.knockbackStrength;
   }

   public void func_70240_a(int value) {
      this.knockbackStrength = value;
   }

   protected void updateAngles() {
      if (this.field_70127_C == 0.0F && this.field_70126_B == 0.0F) {
         float f = MathHelper.func_76133_a(this.field_70159_w * this.field_70159_w + this.field_70179_y * this.field_70179_y);
         this.field_70126_B = this.field_70177_z = (float)(Math.atan2(this.field_70159_w, this.field_70179_y) * 180.0 / Math.PI);
         this.field_70127_C = this.field_70125_A = (float)(Math.atan2(this.field_70181_x, f) * 180.0 / Math.PI);
      }

      this.prevSpinTime = this.spinTime;
      if (this.spinTime == 0.0F) {
         this.spinTime = this.spinTime + this.field_70146_Z.nextFloat() * 100.0F;
         this.prevSpinTime = this.spinTime;
      }

      if (!this.field_70254_i) {
         this.spinTime = this.spinTime
            + MathHelper.func_76133_a(
               this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
            );
      }
   }

   protected void updatePosition() {
      this.field_70165_t = this.field_70165_t + this.field_70159_w;
      this.field_70163_u = this.field_70163_u + this.field_70181_x;
      this.field_70161_v = this.field_70161_v + this.field_70179_y;
      float f = MathHelper.func_76133_a(this.field_70159_w * this.field_70159_w + this.field_70179_y * this.field_70179_y);
      this.field_70177_z = (float)(Math.atan2(this.field_70159_w, this.field_70179_y) * 180.0 / Math.PI);
      this.field_70125_A = (float)(Math.atan2(this.field_70181_x, f) * 180.0 / Math.PI);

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
      float motionFactor = 0.99F;
      if (this.func_70090_H()) {
         for (int i = 0; i < 4; i++) {
            float f3 = 0.25F;
            this.field_70170_p
               .func_72869_a(
                  "bubble",
                  this.field_70165_t - this.field_70159_w * f3,
                  this.field_70163_u - this.field_70181_x * f3,
                  this.field_70161_v - this.field_70179_y * f3,
                  this.field_70159_w,
                  this.field_70181_x,
                  this.field_70179_y
               );
         }

         motionFactor = 0.8F;
      }

      this.updateMotion(motionFactor, this.getGravityVelocity() * (this.horizontal ? 1.5F : 1.0F));
      this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
   }

   protected void updateMotion(float factor, float adjustY) {
      this.field_70159_w *= factor;
      this.field_70181_x *= factor;
      this.field_70179_y *= factor;
      this.field_70181_x = this.field_70181_x - ASMHooks.getEntityGravity(adjustY, this);
   }

   protected void checkInGround() {
      Block block = this.field_70170_p.func_147439_a(this.xTile, this.yTile, this.zTile);
      if (block.func_149688_o() != Material.field_151579_a) {
         block.func_149719_a(this.field_70170_p, this.xTile, this.yTile, this.zTile);
         AxisAlignedBB axisalignedbb = block.func_149668_a(this.field_70170_p, this.xTile, this.yTile, this.zTile);
         if (axisalignedbb != null && axisalignedbb.func_72318_a(Vec3.func_72443_a(this.field_70165_t, this.field_70163_u, this.field_70161_v))) {
            this.field_70254_i = true;
         }
      }
   }

   protected void updateInGround() {
      Block block = this.field_70170_p.func_147439_a(this.xTile, this.yTile, this.zTile);
      int k = this.field_70170_p.func_72805_g(this.xTile, this.yTile, this.zTile);
      if (block == this.inTile && k == this.field_70253_h) {
         this.field_70252_j++;
         if (this.field_70252_j >= this.getLifespan()) {
            this.func_70106_y();
         }
      } else {
         this.field_70254_i = false;
         this.field_70159_w = this.field_70159_w * (this.field_70146_Z.nextFloat() * 0.2F);
         this.field_70181_x = this.field_70181_x * (this.field_70146_Z.nextFloat() * 0.2F);
         this.field_70179_y = this.field_70179_y * (this.field_70146_Z.nextFloat() * 0.2F);
         this.field_70252_j = 0;
         this.field_70257_an = 0;
      }
   }

   protected int getLifespan() {
      return 1200;
   }

   protected void updateInAir() {
      this.field_70257_an++;
      MovingObjectPosition mop = this.checkForImpact(this.field_70170_p, this, this.getShooter(), 0.3, this.field_70257_an >= 5);
      if (mop != null) {
         this.onImpact(mop);
      }

      if (this.field_70170_p.field_72995_K) {
         this.spawnTrailingParticles();
      }

      this.updatePosition();
      this.func_145775_I();
   }

   private MovingObjectPosition checkForImpact(World world, Entity entity, Entity shooter, double hitBox, boolean flag) {
      Vec3 vec3 = Vec3.func_72443_a(entity.field_70165_t, entity.field_70163_u, entity.field_70161_v);
      Vec3 vec31 = Vec3.func_72443_a(
         entity.field_70165_t + entity.field_70159_w, entity.field_70163_u + entity.field_70181_x, entity.field_70161_v + entity.field_70179_y
      );
      MovingObjectPosition mop = world.func_147447_a(vec3, vec31, false, true, false);
      vec3 = Vec3.func_72443_a(entity.field_70165_t, entity.field_70163_u, entity.field_70161_v);
      vec31 = Vec3.func_72443_a(
         entity.field_70165_t + entity.field_70159_w, entity.field_70163_u + entity.field_70181_x, entity.field_70161_v + entity.field_70179_y
      );
      if (mop != null) {
         vec31 = Vec3.func_72443_a(mop.field_72307_f.field_72450_a, mop.field_72307_f.field_72448_b, mop.field_72307_f.field_72449_c);
      }

      List<Entity> list = world.func_72839_b(
         entity, entity.field_70121_D.func_72321_a(entity.field_70159_w, entity.field_70181_x, entity.field_70179_y).func_72314_b(1.0, 1.0, 1.0)
      );
      Entity target = null;
      Vec3 hitVec = null;
      double d0 = 0.0;

      for (Entity entity1 : list) {
         if (entity1.func_70067_L() && (entity1 != shooter || flag)) {
            AxisAlignedBB axisalignedbb = entity1.field_70121_D.func_72314_b(hitBox, hitBox, hitBox);
            MovingObjectPosition mop1 = axisalignedbb.func_72327_a(vec3, vec31);
            if (mop1 != null) {
               double d1 = vec3.func_72438_d(mop1.field_72307_f);
               if (d1 < d0 || d0 == 0.0) {
                  target = entity1;
                  hitVec = mop1.field_72307_f;
                  d0 = d1;
               }
            }
         }
      }

      if (target != null) {
         mop = hitVec != null ? new MovingObjectPosition(target, hitVec) : new MovingObjectPosition(target);
         if (!this.canImpactEntity(target)) {
            return null;
         }
      }

      return mop;
   }

   public boolean canImpactEntity(Entity entity) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         if (player.field_71075_bZ.field_75102_a || this.getShooter() instanceof EntityPlayer && !((EntityPlayer)this.getShooter()).func_96122_a(player)) {
            return false;
         }
      }

      return true;
   }

   public float getVelocityFactor() {
      ArrowType type = ArrowType.getArrowById(this.getArrowId());
      return type != null ? type.getVelocityFactor() : 1.5F;
   }

   public float getStrayFactor() {
      return 1.0F;
   }

   protected float getGravityVelocity() {
      ArrowType type = ArrowType.getArrowById(this.getArrowId());
      return type != null ? type.getGravityFactor() : 0.05F;
   }

   protected String getParticleName() {
      return "crit";
   }

   protected boolean shouldSpawnParticles() {
      return this.func_70241_g() && this.getParticleName().length() > 0;
   }

   protected void spawnTrailingParticles() {
      if (this.shouldSpawnParticles()) {
         for (int i = 0; i < 4; i++) {
            this.field_70170_p
               .func_72869_a(
                  this.getParticleName(),
                  this.field_70165_t + this.field_70159_w * i / 4.0,
                  this.field_70163_u + this.field_70181_x * i / 4.0,
                  this.field_70161_v + this.field_70179_y * i / 4.0,
                  -this.field_70159_w,
                  -this.field_70181_x + 0.2,
                  -this.field_70179_y
               );
         }
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (mop.field_72313_a != MovingObjectType.BLOCK) {
         this.onImpactEntity(mop);
      } else {
         this.onImpactBlock(mop);
      }
   }

   protected void onImpactEntity(MovingObjectPosition mop) {
      if (mop.field_72308_g != null) {
         this.field_70250_c = this.getShooter();
         float dmg = this.calculateDamage(mop.field_72308_g);
         if (dmg > 0.0F) {
            if (this.isBurningInternal() && this.canTargetEntity(mop.field_72308_g)) {
               SHHelper.ignite(mop.field_72308_g, 5);
            }

            DamageSource source = this.getDamageSource(mop.field_72308_g);
            if (source != null && mop.field_72308_g.func_70097_a(source, dmg)) {
               if (mop.field_72308_g instanceof EntityLivingBase) {
                  this.handlePostDamageEffects((EntityLivingBase)mop.field_72308_g);
                  if (this.field_70250_c instanceof EntityPlayerMP && mop.field_72308_g != this.field_70250_c && mop.field_72308_g instanceof EntityPlayer) {
                     ((EntityPlayerMP)this.field_70250_c).field_71135_a.func_147359_a(new S2BPacketChangeGameState(6, 0.0F));
                  }
               }

               this.func_85030_a("random.bowhit", 1.0F, 1.2F / (this.field_70146_Z.nextFloat() * 0.2F + 0.9F));
               if (this.canTargetEntity(mop.field_72308_g)) {
                  this.func_70106_y();
               }
            } else {
               this.field_70159_w *= -0.1F;
               this.field_70181_x *= -0.1F;
               this.field_70179_y *= -0.1F;
               this.field_70177_z += 180.0F;
               this.field_70126_B += 180.0F;
               this.field_70257_an = 0;
            }
         }
      }
   }

   protected boolean isBurningInternal() {
      return this.func_70027_ad();
   }

   protected void onImpactBlock(MovingObjectPosition mop) {
      this.xTile = mop.field_72311_b;
      this.yTile = mop.field_72312_c;
      this.zTile = mop.field_72309_d;
      this.inTile = this.field_70170_p.func_147439_a(this.xTile, this.yTile, this.zTile);
      this.field_70253_h = this.field_70170_p.func_72805_g(this.xTile, this.yTile, this.zTile);
      this.field_70159_w = (float)(mop.field_72307_f.field_72450_a - this.field_70165_t);
      this.field_70181_x = (float)(mop.field_72307_f.field_72448_b - this.field_70163_u);
      this.field_70179_y = (float)(mop.field_72307_f.field_72449_c - this.field_70161_v);
      float velocity = MathHelper.func_76133_a(
         this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
      );
      this.field_70165_t = this.field_70165_t - this.field_70159_w / velocity * 0.05F;
      this.field_70163_u = this.field_70163_u - this.field_70181_x / velocity * 0.05F;
      this.field_70161_v = this.field_70161_v - this.field_70179_y / velocity * 0.05F;
      this.func_85030_a("random.bowhit", 1.0F, 1.2F / (this.field_70146_Z.nextFloat() * 0.2F + 0.9F));
      this.field_70254_i = true;
      this.field_70249_b = 7;
      this.func_70243_d(false);
      if (this.inTile.func_149688_o() != Material.field_151579_a) {
         this.inTile.func_149670_a(this.field_70170_p, this.xTile, this.yTile, this.zTile, this);
      }

      if (this.noEntity) {
         this.func_70106_y();
      }
   }

   protected void func_145775_I() {
      int i = MathHelper.func_76128_c(this.field_70121_D.field_72340_a + 0.001);
      int j = MathHelper.func_76128_c(this.field_70121_D.field_72338_b + 0.001);
      int k = MathHelper.func_76128_c(this.field_70121_D.field_72339_c + 0.001);
      int l = MathHelper.func_76128_c(this.field_70121_D.field_72336_d - 0.001);
      int i1 = MathHelper.func_76128_c(this.field_70121_D.field_72337_e - 0.001);
      int j1 = MathHelper.func_76128_c(this.field_70121_D.field_72334_f - 0.001);
      if (this.field_70170_p.func_72904_c(i, j, k, l, i1, j1)) {
         for (int k1 = i; k1 <= l; k1++) {
            for (int l1 = j; l1 <= i1; l1++) {
               for (int i2 = k; i2 <= j1; i2++) {
                  Block block = this.field_70170_p.func_147439_a(k1, l1, i2);

                  try {
                     block.func_149670_a(this.field_70170_p, k1, l1, i2, this);
                  } catch (Throwable throwable) {
                     CrashReport crashreport = CrashReport.func_85055_a(throwable, "Colliding entity with block");
                     CrashReportCategory crashreportcategory = crashreport.func_85058_a("Block being collided with");
                     CrashReportCategory.func_147153_a(crashreportcategory, k1, l1, i2, block, this.field_70170_p.func_72805_g(k1, l1, i2));
                     throw new ReportedException(crashreport);
                  }
               }
            }
         }
      }
   }

   protected float calculateDamage(Entity entityHit) {
      float velocity = MathHelper.func_76133_a(
         this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
      );
      float dmg = (float)(velocity * this.func_70242_d());
      if (this.func_70241_g()) {
         dmg += this.field_70146_Z.nextInt(MathHelper.func_76143_f(dmg) / 2 + 2);
      }

      ArrowType type = ArrowType.getArrowById(this.getArrowId());
      if (type != null) {
         dmg *= type.getDamageMultiplier();
      }

      return dmg;
   }

   protected void handlePostDamageEffects(EntityLivingBase entityHit) {
      if (!this.field_70170_p.field_72995_K) {
         ArrowType<EntityTrickArrow> type = ArrowType.getArrowById(this.getArrowId());
         if (type != null) {
            DataManager.addArrowToEntity(entityHit, type, this);
         }
      }

      int k = this.getKnockbackStrength();
      if (k > 0) {
         float f3 = MathHelper.func_76133_a(this.field_70159_w * this.field_70159_w + this.field_70179_y * this.field_70179_y);
         if (f3 > 0.0F) {
            double knockback = k * 0.6F / f3;
            entityHit.func_70024_g(this.field_70159_w * knockback, 0.1, this.field_70179_y * knockback);
         }
      }

      if (this.field_70250_c instanceof EntityLivingBase) {
         EnchantmentHelper.func_151384_a(entityHit, this.field_70250_c);
         EnchantmentHelper.func_151385_b((EntityLivingBase)this.field_70250_c, entityHit);
      }
   }

   public boolean onCaught(EntityLivingBase entity) {
      ItemStack arrowItem = ItemStack.func_77944_b(this.getArrowItem());
      if (arrowItem != null) {
         arrowItem.field_77994_a = 1;
         entity.func_70062_b(0, arrowItem);
      }

      this.func_70106_y();
      return true;
   }

   public void func_70014_b(NBTTagCompound compound) {
      compound.func_74777_a("xTile", (short)this.xTile);
      compound.func_74777_a("yTile", (short)this.yTile);
      compound.func_74777_a("zTile", (short)this.zTile);
      compound.func_74777_a("life", (short)this.field_70252_j);
      compound.func_74768_a("inTile", Block.func_149682_b(this.inTile));
      compound.func_74774_a("inData", (byte)this.field_70253_h);
      compound.func_74774_a("shake", (byte)this.field_70249_b);
      compound.func_74774_a("inGround", (byte)(this.field_70254_i ? 1 : 0));
      compound.func_74774_a("pickup", (byte)this.field_70251_a);
      compound.func_74757_a("horizontal", this.horizontal);
      compound.func_74757_a("noEntity", this.noEntity);
      compound.func_74780_a("damage", this.func_70242_d());
      compound.func_74778_a("hero", this.getHero());
      if ((this.shooterName == null || this.shooterName.length() == 0) && this.field_70250_c instanceof EntityPlayer) {
         this.shooterName = this.field_70250_c.func_70005_c_();
      }

      compound.func_74778_a("shooter", this.shooterName == null ? "" : this.shooterName);
      compound.func_74768_a("arrowId", this.arrowId);
      NBTTagCompound nbttagcompound = new NBTTagCompound();
      if (this.arrowItem != null) {
         this.arrowItem.func_77955_b(nbttagcompound);
      }

      compound.func_74782_a("arrowItem", nbttagcompound);
   }

   public void func_70037_a(NBTTagCompound compound) {
      this.xTile = compound.func_74765_d("xTile");
      this.yTile = compound.func_74765_d("yTile");
      this.zTile = compound.func_74765_d("zTile");
      this.field_70252_j = compound.func_74765_d("life");
      this.inTile = Block.func_149729_e(compound.func_74762_e("inTile"));
      this.field_70253_h = compound.func_74771_c("inData") & 255;
      this.field_70249_b = compound.func_74771_c("shake") & 255;
      this.field_70254_i = compound.func_74771_c("inGround") == 1;
      this.field_70251_a = compound.func_74771_c("pickup");
      this.shooterName = compound.func_74779_i("shooter");
      this.arrowId = compound.func_74762_e("arrowId");
      this.horizontal = compound.func_74767_n("horizontal");
      this.noEntity = compound.func_74767_n("noEntity");
      this.func_70239_b(compound.func_74769_h("damage"));
      this.setHero(compound.func_74779_i("hero"));
      if (this.shooterName != null && this.shooterName.length() == 0) {
         this.shooterName = null;
      }

      ItemStack stack = ItemStack.func_77949_a(compound.func_74775_l("arrowItem"));
      if (stack != null) {
         this.arrowItem = stack;
      }
   }

   public void writeSpawnData(ByteBuf buffer) {
      buffer.writeInt(this.field_70250_c != null ? this.field_70250_c.func_145782_y() : -1);
      ByteBufUtils.writeItemStack(buffer, this.getArrowItem());
      buffer.writeInt(this.getArrowId());
   }

   public void readSpawnData(ByteBuf buffer) {
      Entity shooter = this.field_70170_p.func_73045_a(buffer.readInt());
      if (shooter instanceof EntityLivingBase) {
         this.field_70250_c = shooter;
      }

      this.setArrowItem(ByteBufUtils.readItemStack(buffer));
      this.setArrowId(buffer.readInt());
   }

   public void inEntityUpdate(EntityLivingBase living) {
      this.field_70173_aa++;
      if (++this.field_70252_j == 1200) {
         this.func_70106_y();
      }
   }

   public String func_70005_c_() {
      if (this.getArrowItem() != null) {
         return this.getArrowItem().func_82837_s()
            ? String.format("%s[%s]%s", EnumChatFormatting.AQUA, this.getArrowItem().func_82833_r(), EnumChatFormatting.RESET)
            : this.getArrowItem().func_77973_b().func_77653_i(this.getArrowItem());
      } else {
         return super.func_70005_c_();
      }
   }
}
