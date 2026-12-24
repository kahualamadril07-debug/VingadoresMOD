package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.render.effect.EffectBeam;
import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropBeam;
import com.fiskmods.heroes.client.render.hero.property.RenderPropHeatVision;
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
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;

public class ModifierHeatVision extends Modifier implements IBeamModifier {
   public static final String KEY = "HEAT_VISION";

   public ModifierHeatVision() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean flag = Vars.HEAT_VISION.get(entity);
         if (enabled) {
            if (entity.level.isClientSide && Vars.HEAT_VISION_TIMER.get(entity) > 0.0F) {
               EffectRenderHandler.addPersistent(entity, EffectBeam.HEAT_VISION);
            }

            if (flag) {
               this.shoot(entity, hero, entry, 1.0F);
            }

            if (entity.level.isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               Vars.HEAT_VISION.set(entity, hero.isKeyPressed(entity, "HEAT_VISION")).sync();
            }
         }

         SHHelper.incr(Vars.HEAT_VISION_TIMER, entity, 4.0F, flag);
      }
   }

   @Override
   public void onShoot(
      LivingEntity entity, Hero hero, ModifierEntry entry, MovingObjectPosition mop, List<Entity> targets, float radius, double range, float progress
   ) {
      for (Entity target : targets) {
         entry.get(PowerProperty.DAMAGE_PROFILE).apply(target, entity, ModDamageSources.BURN, true);
      }

      if (mop != null
         && !entity.level.isClientSide
         && mop.typeOfHit == MovingObjectType.BLOCK
         && FiskServerUtils.canEntityEdit(entity, mop, null)
         && entry.get(PowerProperty.CAN_DO_GRIEFING)) {
         Griefing.melt(entity.level, mop, GriefRules.HEATVISION, 15, 3);
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Class<? extends AbstractRenderPropBeam> getRenderProp() {
      return RenderPropHeatVision.class;
   }
}
