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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ModifierChargedBeam (1.7.10): feixe carregado — lógica original integral (render/input na fase 4). */
public class ModifierChargedBeam extends Modifier implements IBeamModifier {
   public static final String KEY = "CHARGED_BEAM";

   public ModifierChargedBeam() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END) {
         boolean charging = Vars.BEAM_CHARGING.get(entity);
         float charge = Vars.BEAM_CHARGE.get(entity);
         if (enabled) {
            if (entity.level().isClientSide() && Vars.BEAM_SHOOTING_TIMER.get(entity) > 0.0F) {
               com.fiskmods.heroes.client.render.effect.EffectRenderHandler.addPersistent(entity, com.fiskmods.heroes.client.render.effect.EffectBeam.CHARGED_BEAM);
            }

            if (charging && charge >= 1.0F) {
               float f = Vars.BEAM_SHOOTING.get(entity);
               if (f < 1.0F) {
                  int duration = entry.get(PowerProperty.DURATION);
                  Vars.BEAM_SHOOTING.set(entity, Math.min(f + 1.0F / duration, 1.0F));
                  this.shoot(entity, hero, entry, Math.min(f * duration / 7.0F, 1.0F));
               } else {
                  charging = false;
                  Vars.BEAM_CHARGING.set(entity, false);
               }
            }

            SHHelper.incr(
               Vars.BEAM_CHARGE, entity, entry.get(PowerProperty.CHARGE_TIME).intValue(), entry.get(PowerProperty.COOLDOWN_TIME).intValue(), charging
            );
            if (entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
               // fiel: tecla CHARGED_BEAM — cliente na fase 4
            }
         }

         SHHelper.incr(Vars.BEAM_SHOOTING_TIMER, entity, 4.0F, charging && charge >= 1.0F && Vars.BEAM_SHOOTING.get(entity) < 1.0F);
      }
   }

   @Override
   public void onShoot(
      LivingEntity entity, Hero hero, ModifierEntry entry, HitResult mop, List<Entity> targets, float radius, double range, float progress
   ) {
      Vec3 look = entity.getLookAngle();

      for (Entity target : targets) {
         if (entity.tickCount % 6 == 0) {
            target.invulnerableTime = 0;
         }

         entry.get(PowerProperty.DAMAGE_PROFILE).apply(target, entity, ModDamageSources.PLASMA.apply(entity), true);
         if (!entity.level().isClientSide()) {
            float scale = Vars.SCALE.get(entity);
            float f = 0.2F * progress * Mth.sqrt(scale);
            Vec3 dm = target.getDeltaMovement();
            target.setDeltaMovement(dm.x + look.x * f, dm.y + (look.y * f + 0.01 * scale), dm.z + look.z * f);
         }
      }

      if (mop != null
         && !entity.level().isClientSide()
         && mop.getType() == HitResult.Type.BLOCK
         && FiskServerUtils.canEntityEdit(entity, (net.minecraft.world.phys.BlockHitResult)mop, null)
         && entry.get(PowerProperty.CAN_DO_GRIEFING)) {
         Griefing.melt(entity.level(), mop, GriefRules.CHARGEDBEAM, 15, 3);
      }
   }

   @Override
   public Class<?> getRenderProp() {
      return Object.class; // fiel: RenderPropChargedBeam.class — cliente na fase 4
   }
}
