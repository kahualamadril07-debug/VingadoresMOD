package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyManip;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class EntityEnergyDischarge extends EntityLightningCast {
   public EntityEnergyDischarge(Level world) {
      super(world);
   }

   public EntityEnergyDischarge(Level world, LivingEntity caster, Entity entity, Vec3 vec3, int explode) {
      super(world, caster, entity, vec3, explode);
   }

   @Override
   public void onUpdate() {
      if (this.doExplosion > 0) {
         if (this.level.isClientSide) {
            if ((this.doExplosion & 1) == 1) {
               Vec3 color = SHRenderHelper.RED;
               if (this.casterEntity != null) {
                  HeroIteration iter = HeroTracker.iter(this.casterEntity);
                  color = AbstractRenderPropColor.get(iter, this.casterEntity, RenderPropEnergyManip.class, color);
               }

               SHParticleType.FIREWORK_BACKGROUND
                  .spawn(this.getX(), this.getY(), this.getZ(), color.x, color.y, color.z);
               this.level.spawnParticle("largeexplode", this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
            }
         } else if ((this.doExplosion & 2) == 2) {
            this.playSound("random.explode", 6.0F, 0.6F + this.random.nextFloat() * 0.2F);
         }

         this.doExplosion = 0;
      }

      if (this.tickCount > 7) {
         this.discard();
      }
   }
}
