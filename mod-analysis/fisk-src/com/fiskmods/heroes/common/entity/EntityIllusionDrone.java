package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.world.sfx.SFXBulletImpact;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityFlying;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityIllusionDrone extends EntityFlying implements IMob, IEntityOwnable, IEntityAdditionalSpawnData, INonBreathing {
   private final EntityContainer<EntityLivingBase> targetContainer = new EntityContainer(EntityLivingBase.class, this);
   private DamageProfile damageProfile = DamageProfiles.ILLUSION_DRONE;
   private EntityLivingBase ownerEntity;
   public int cloakTimer;
   public int shootCooldown;
   public int shootTimer;
   public float shootingTimer;
   public float prevShootingTimer;

   public EntityIllusionDrone(World world) {
      super(world);
      this.func_70105_a(1.0F, 0.75F);
      this.field_70144_Y = 0.8F;
      this.field_70178_ae = true;
   }

   public EntityIllusionDrone(EntityLivingBase owner, EntityLivingBase target, DamageProfile profile) {
      this(owner.field_70170_p);
      this.setOwner(owner.func_110124_au().toString());
      this.targetContainer.set(target);
      this.damageProfile = profile;
   }

   protected void func_110147_ax() {
      super.func_110147_ax();
      this.func_110148_a(SharedMonsterAttributes.field_111267_a).func_111128_a(15.0);
   }

   protected void func_70088_a() {
      super.func_70088_a();
      this.field_70180_af.func_75682_a(16, "");
      this.field_70180_af.func_75682_a(17, (byte)0);
   }

   public String func_152113_b() {
      return this.field_70180_af.func_75681_e(16);
   }

   public EntityLivingBase getOwner() {
      if (this.ownerEntity != null) {
         return this.ownerEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.func_152113_b());
         return this.ownerEntity = uuid == null ? null : this.field_70170_p.func_152378_a(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public void setOwner(String owner) {
      this.field_70180_af.func_75692_b(16, owner);
   }

   public boolean isTargetless() {
      return (this.field_70180_af.func_75683_a(17) & 1) == 1;
   }

   public void setTargetless(boolean flag) {
      this.field_70180_af.func_75692_b(17, (byte)(this.field_70180_af.func_75683_a(17) & -2 | (flag ? 1 : 0)));
   }

   public boolean isShooting() {
      return (this.field_70180_af.func_75683_a(17) & 2) == 2;
   }

   public void setShooting(boolean flag) {
      this.field_70180_af.func_75692_b(17, (byte)(this.field_70180_af.func_75683_a(17) & -3 | (flag ? 2 : 0)));
   }

   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      this.targetContainer.readFromNBT(nbt.func_74775_l("Target"));
      if (nbt.func_150297_b("OwnerUUID", 8)) {
         String s = nbt.func_74779_i("OwnerUUID");
         if (s.length() > 0) {
            this.setOwner(s);
         }
      }

      if (nbt.func_150297_b("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.func_74775_l("DamageProfile"));
      }
   }

   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      nbt.func_74782_a("Target", this.targetContainer.writeToNBT(new NBTTagCompound()));
      if (this.func_152113_b() != null) {
         nbt.func_74778_a("OwnerUUID", this.func_152113_b());
      }

      if (this.damageProfile != null) {
         nbt.func_74782_a("DamageProfile", this.damageProfile.writeToNBT(new NBTTagCompound()));
      }
   }

   protected String func_70621_aR() {
      return null;
   }

   protected String func_70673_aS() {
      return null;
   }

   protected boolean func_70650_aV() {
      return true;
   }

   public void func_70636_d() {
      this.prevShootingTimer = this.shootingTimer;
      if (this.isTargetless()) {
         if (++this.cloakTimer > 10) {
            this.func_70106_y();
         }
      } else {
         if (this.cloakTimer > 0) {
            this.cloakTimer--;
         }

         if (this.shootTimer > 0) {
            this.shootTimer--;
         } else if (this.shootCooldown > 0) {
            this.shootCooldown--;
         }

         EntityLivingBase target = (EntityLivingBase)this.targetContainer.get();
         if (!this.field_70170_p.field_72995_K) {
            if (target == null || !target.func_70089_S()) {
               this.setTargetless(true);
               this.setShooting(false);
               return;
            }

            double dist = 144.0;
            if (this.shootCooldown == 0
               && this.func_70089_S()
               && !this.isShooting()
               && !target.func_82150_aj()
               && this.func_70685_l(target)
               && this.func_70068_e(target) < dist) {
               this.shootCooldown = 10 + this.field_70146_Z.nextInt(30);
               this.shootTimer = 40;
               this.setShooting(true);
            }

            if (this.shootTimer == 0 || !this.func_70089_S() || target.func_82150_aj() || !this.func_70685_l(target) || this.func_70068_e(target) > dist) {
               this.setShooting(false);
            }

            int x = MathHelper.func_76128_c(this.field_70165_t);
            int y = MathHelper.func_76128_c(this.field_70163_u);
            int z = MathHelper.func_76128_c(this.field_70161_v);
            Block block = Blocks.field_150350_a;
            double d = 0.0;

            while (y > 0) {
               if ((block = this.field_70170_p.func_147439_a(x, --y, z)) != Blocks.field_150350_a) {
                  break;
               }
            }

            d = y + block.func_149669_A();
            if (!target.func_82150_aj()) {
               if (this.field_70163_u < target.field_70163_u) {
                  this.field_70181_x += 0.05;
               } else if (this.field_70163_u - target.field_70163_u > 2.0 && this.field_70163_u > d + 2.0) {
                  this.field_70181_x -= 0.03;
               }
            }

            if (this.field_70163_u < d + 2.0) {
               this.field_70181_x += 0.01;
            } else {
               this.field_70181_x -= 0.01;
            }

            if (this.isShooting() && this.field_70173_aa % 3 == 0) {
               MovingObjectPosition mop = Raytrace.rayTrace(this, 64.0, 0, 1.0F);
               if (mop != null && mop.field_72308_g != null && !(mop.field_72308_g instanceof EntityIllusionDrone) && mop.field_72308_g.field_70172_ad < 15) {
                  mop.field_72308_g.field_70172_ad = 0;
                  if (!this.damageProfile.apply(mop.field_72308_g, this.getOwner(), ModDamageSources.causeBulletDamage(this, this.getOwner()), false)) {
                     SFXBulletImpact.executeEntity(this.field_70170_p, mop.field_72307_f, mop.field_72307_f.func_72444_a(Vectors.centerOf(this)).func_72432_b());
                     this.field_70170_p
                        .func_72956_a(this, SHSounds.SUIT_BULLET_DEFLECT.toString(), 1.0F, 1.1F - this.field_70170_p.field_73012_v.nextFloat() * 0.3F);
                  }
               }

               this.func_85030_a(SHSounds.MOB_ILLUSIONDRONE_SHOOT.toString(), 4.0F, 1.0F / (this.func_70681_au().nextFloat() * 0.3F + 0.7F));
            }
         }

         super.func_70636_d();
         if (target != null && !target.func_82150_aj()) {
            double d = 4.0;
            double d0 = target.field_70165_t - target.field_70159_w * d - this.field_70165_t;
            double d1 = target.field_70121_D.field_72338_b - target.field_70181_x * d + target.field_70131_O / 2.0F - this.field_70163_u - this.func_70047_e();
            double d2 = target.field_70161_v - target.field_70179_y * d - this.field_70161_v;
            double d3 = MathHelper.func_76133_a(d0 * d0 + d2 * d2);
            float f = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
            float f1 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
            this.field_70125_A = MathHelper.func_76142_g(f1);
            this.field_70761_aq = this.field_70177_z = MathHelper.func_76142_g(f);
            if (this.field_70123_F) {
               this.field_70181_x += 0.1;
            }

            if (this.func_70032_d(target) > 6.0F) {
               this.func_70612_e(0.0F, 2.0F);
            }
         }
      }
   }

   public void readSpawnData(ByteBuf buf) {
      this.targetContainer.readSpawnData(buf);
   }

   public void writeSpawnData(ByteBuf buf) {
      this.targetContainer.writeSpawnData(buf);
   }
}
