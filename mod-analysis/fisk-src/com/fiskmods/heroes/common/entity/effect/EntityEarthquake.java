package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import io.netty.buffer.ByteBuf;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityEarthquake extends AbstractEntityCastEffect {
   private DamageProfile damageProfile = DamageProfiles.EARTHQUAKE;
   private float radius;
   private float knockback;
   private int duration;

   public EntityEarthquake(World world) {
      super(world);
      this.field_70145_X = true;
   }

   public EntityEarthquake(World world, EntityLivingBase entity, Vec3 vec3, DamageProfile profile, float radius, float knockback, int duration) {
      super(world, entity, vec3);
      this.radius = radius;
      this.knockback = knockback;
      this.duration = duration;
      this.damageProfile = profile;
      this.field_70145_X = true;
   }

   public void func_70071_h_() {
      if (this.field_70173_aa > this.duration) {
         this.func_70106_y();
      } else if (this.field_70173_aa % (this.field_70146_Z.nextInt(5) + 1) == 0) {
         int r = MathHelper.func_76141_d(this.radius);

         for (int i = -r; i <= r; i++) {
            for (int j = -r; j <= r; j++) {
               for (int k = -r; k <= r; k++) {
                  int x = MathHelper.func_76128_c(this.field_70165_t) + i;
                  int y = MathHelper.func_76128_c(this.field_70163_u) + j;
                  int z = MathHelper.func_76128_c(this.field_70161_v) + k;
                  if (!this.field_70170_p.func_147437_c(x, y - 1, z) && this.field_70170_p.func_147437_c(x, y, z) && this.field_70146_Z.nextInt(200) == 0) {
                     this.field_70170_p
                        .func_72869_a(
                           "largeexplode",
                           x + this.field_70146_Z.nextDouble(),
                           y + this.field_70146_Z.nextDouble(),
                           z + this.field_70146_Z.nextDouble(),
                           0.0,
                           0.0,
                           0.0
                        );
                     this.field_70170_p
                        .func_72980_b(
                           x + this.field_70146_Z.nextDouble(),
                           y + this.field_70146_Z.nextDouble(),
                           z + this.field_70146_Z.nextDouble(),
                           "random.explode",
                           0.5F,
                           1.0F - this.field_70146_Z.nextFloat() * 0.5F,
                           false
                        );
                  }
               }
            }
         }

         if (!this.field_70170_p.field_72995_K) {
            for (EntityLivingBase entity : this.field_70170_p
               .func_82733_a(
                  EntityLivingBase.class,
                  AxisAlignedBB.func_72330_a(
                     this.field_70165_t - this.radius,
                     this.field_70163_u - this.radius / 2.0F,
                     this.field_70161_v - this.radius,
                     this.field_70165_t + this.radius,
                     this.field_70163_u + this.radius / 2.0F,
                     this.field_70161_v + this.radius
                  ),
                  IEntitySelector.field_94557_a
               )) {
               if (entity.field_70122_E && !Modifier.EARTHQUAKE.test(entity)) {
                  entity.field_70159_w = entity.field_70159_w + (this.field_70146_Z.nextDouble() - 0.5) * this.knockback;
                  entity.field_70179_y = entity.field_70179_y + (this.field_70146_Z.nextDouble() - 0.5) * this.knockback;
                  entity.field_70181_x = entity.field_70181_x + this.field_70146_Z.nextDouble() * this.knockback * 0.5;
                  entity.field_70172_ad = 0;
                  this.damageProfile.apply(entity, this.casterEntity, ModDamageSources.TREMOR.apply(this.casterEntity), false);
               }
            }
         }
      }
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      super.writeSpawnData(buf);
      buf.writeFloat(this.radius);
      buf.writeInt(this.duration);
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      this.radius = buf.readFloat();
      this.duration = buf.readInt();
   }
}
