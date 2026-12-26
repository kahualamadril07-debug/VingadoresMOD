package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.Griefing;
import com.fiskmods.heroes.util.SHHelper;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;

/** Port fiel de ModifierEnergyProjection (1.7.10): projeção de energia — lógica original integral (render/input na fase 4). */
public class ModifierEnergyProjection extends Modifier implements IBeamModifier {
   public static final String KEY = "ENERGY_PROJECTION";

   public ModifierEnergyProjection() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END) {
         boolean flag = Vars.ENERGY_PROJECTION.get(entity);
         if (enabled) {
            if (entity.level().isClientSide() && Vars.ENERGY_PROJECTION_TIMER.get(entity) > 0.0F) {
               com.fiskmods.heroes.client.render.effect.EffectRenderHandler.addPersistent(entity, com.fiskmods.heroes.client.render.effect.EffectBeam.ENERGY_PROJ);
            }

            if (flag) {
               this.shoot(entity, hero, entry, 1.0F);
            }

            if (entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
               // fiel: tecla ENERGY_PROJECTION — cliente na fase 4
            }
         }

         SHHelper.incr(Vars.ENERGY_PROJECTION_TIMER, entity, 4.0F, flag);
      }
   }

   @Override
   public void onShoot(
      LivingEntity entity, Hero hero, ModifierEntry entry, HitResult mop, List<Entity> targets, float radius, double range, float progress
   ) {
      for (Entity target : targets) {
         if (entity.tickCount % 4 == 0) {
            target.invulnerableTime = 0;
         }

         entry.get(PowerProperty.DAMAGE_PROFILE).apply(target, entity, ModDamageSources.ENERGY.apply(entity), true);
      }

      if (mop != null
         && !entity.level().isClientSide()
         && mop.getType() == HitResult.Type.BLOCK
         && FiskServerUtils.canEntityEdit(entity, (net.minecraft.world.phys.BlockHitResult)mop, null)
         && entry.get(PowerProperty.CAN_DO_GRIEFING)) {
         Griefing.melt(entity.level(), mop, GriefRules.ENERGYPROJ, 7, 3);
      }
   }

   @Override
   public Class<?> getRenderProp() {
      return Object.class; // fiel: RenderPropEnergyProj.class — cliente na fase 4
   }
}
