package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.render.effect.EffectBeam;
import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropBeam;
import com.fiskmods.heroes.client.render.hero.property.RenderPropChargedBeam;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.Griefing;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;

public class ModifierChargedBeam extends Modifier implements IBeamModifier {
   public static final String KEY = "CHARGED_BEAM";

   public ModifierChargedBeam() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean charging = Vars.BEAM_CHARGING.get(entity);
         float charge = Vars.BEAM_CHARGE.get(entity);
         if (enabled) {
            if (entity.level.isClientSide && Vars.BEAM_SHOOTING_TIMER.get(entity) > 0.0F) {
               EffectRenderHandler.addPersistent(entity, EffectBeam.CHARGED_BEAM);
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
            if (entity.level.isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               Vars.BEAM_CHARGING.set(entity, charging && hero.isKeyPressed(entity, "CHARGED_BEAM")).sync();
            }
         }

         SHHelper.incr(Vars.BEAM_SHOOTING_TIMER, entity, 4.0F, charging && charge >= 1.0F && Vars.BEAM_SHOOTING.get(entity) < 1.0F);
      }
   }

   @Override
   public void onShoot(
      LivingEntity entity, Hero hero, ModifierEntry entry, MovingObjectPosition mop, List<Entity> targets, float radius, double range, float progress
   ) {
      Vec3 look = entity.getLookAngle();

      for (Entity target : targets) {
         if (entity.tickCount % 6 == 0) {
            target.hurtResistantTime = 0;
         }

         entry.get(PowerProperty.DAMAGE_PROFILE).apply(target, entity, ModDamageSources.PLASMA, true);
         if (!entity.level.isClientSide) {
            float scale = Vars.SCALE.get(entity);
            float f = 0.2F * progress * Mth.sqrt(scale);
            target.motionX = target.getDeltaMovement().x + look.x * f;
            target.motionY = target.getDeltaMovement().y + (look.y * f + 0.01 * scale);
            target.motionZ = target.getDeltaMovement().z + look.z * f;
         }
      }

      if (mop != null
         && !entity.level.isClientSide
         && mop.typeOfHit == MovingObjectType.BLOCK
         && FiskServerUtils.canEntityEdit(entity, mop, null)
         && entry.get(PowerProperty.CAN_DO_GRIEFING)) {
         Griefing.melt(entity.level, mop, GriefRules.CHARGEDBEAM, 15, 3);
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Class<? extends AbstractRenderPropBeam> getRenderProp() {
      return RenderPropChargedBeam.class;
   }
}
