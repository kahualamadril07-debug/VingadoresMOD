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
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class ModifierChargedBeam extends Modifier implements IBeamModifier {
   public static final String KEY = "CHARGED_BEAM";

   public ModifierChargedBeam() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean charging = Vars.BEAM_CHARGING.get(entity);
         float charge = Vars.BEAM_CHARGE.get(entity);
         if (enabled) {
            if (entity.field_70170_p.field_72995_K && Vars.BEAM_SHOOTING_TIMER.get(entity) > 0.0F) {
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
            if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               Vars.BEAM_CHARGING.set(entity, charging && hero.isKeyPressed(entity, "CHARGED_BEAM")).sync();
            }
         }

         SHHelper.incr(Vars.BEAM_SHOOTING_TIMER, entity, 4.0F, charging && charge >= 1.0F && Vars.BEAM_SHOOTING.get(entity) < 1.0F);
      }
   }

   @Override
   public void onShoot(
      EntityLivingBase entity, Hero hero, ModifierEntry entry, MovingObjectPosition mop, List<Entity> targets, float radius, double range, float progress
   ) {
      Vec3 look = entity.func_70040_Z();

      for (Entity target : targets) {
         if (entity.field_70173_aa % 6 == 0) {
            target.field_70172_ad = 0;
         }

         entry.get(PowerProperty.DAMAGE_PROFILE).apply(target, entity, ModDamageSources.PLASMA, true);
         if (!entity.field_70170_p.field_72995_K) {
            float scale = Vars.SCALE.get(entity);
            float f = 0.2F * progress * MathHelper.func_76129_c(scale);
            target.field_70159_w = target.field_70159_w + look.field_72450_a * f;
            target.field_70181_x = target.field_70181_x + (look.field_72448_b * f + 0.01 * scale);
            target.field_70179_y = target.field_70179_y + look.field_72449_c * f;
         }
      }

      if (mop != null
         && !entity.field_70170_p.field_72995_K
         && mop.field_72313_a == MovingObjectType.BLOCK
         && FiskServerUtils.canEntityEdit(entity, mop, null)
         && entry.get(PowerProperty.CAN_DO_GRIEFING)) {
         Griefing.melt(entity.field_70170_p, mop, GriefRules.CHARGEDBEAM, 15, 3);
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Class<? extends AbstractRenderPropBeam> getRenderProp() {
      return RenderPropChargedBeam.class;
   }
}
