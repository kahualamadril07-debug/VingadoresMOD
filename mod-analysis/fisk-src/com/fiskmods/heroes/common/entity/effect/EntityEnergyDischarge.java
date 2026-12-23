package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyManip;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityEnergyDischarge extends EntityLightningCast {
   public EntityEnergyDischarge(World world) {
      super(world);
   }

   public EntityEnergyDischarge(World world, EntityLivingBase caster, Entity entity, Vec3 vec3, int explode) {
      super(world, caster, entity, vec3, explode);
   }

   @Override
   public void func_70071_h_() {
      if (this.doExplosion > 0) {
         if (this.field_70170_p.field_72995_K) {
            if ((this.doExplosion & 1) == 1) {
               Vec3 color = SHRenderHelper.RED;
               if (this.casterEntity != null) {
                  HeroIteration iter = HeroTracker.iter(this.casterEntity);
                  color = AbstractRenderPropColor.get(iter, this.casterEntity, RenderPropEnergyManip.class, color);
               }

               SHParticleType.FIREWORK_BACKGROUND
                  .spawn(this.field_70165_t, this.field_70163_u, this.field_70161_v, color.field_72450_a, color.field_72448_b, color.field_72449_c);
               this.field_70170_p.func_72869_a("largeexplode", this.field_70165_t, this.field_70163_u, this.field_70161_v, 0.0, 0.0, 0.0);
            }
         } else if ((this.doExplosion & 2) == 2) {
            this.func_85030_a("random.explode", 6.0F, 0.6F + this.field_70146_Z.nextFloat() * 0.2F);
         }

         this.doExplosion = 0;
      }

      if (this.field_70173_aa > 7) {
         this.func_70106_y();
      }
   }
}
