package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.render.effect.EffectBeam;
import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropBeam;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyProj;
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
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class ModifierEnergyProjection extends Modifier implements IBeamModifier {
   public static final String KEY = "ENERGY_PROJECTION";

   public ModifierEnergyProjection() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean flag = Vars.ENERGY_PROJECTION.get(entity);
         if (enabled) {
            if (entity.field_70170_p.field_72995_K && Vars.ENERGY_PROJECTION_TIMER.get(entity) > 0.0F) {
               EffectRenderHandler.addPersistent(entity, EffectBeam.ENERGY_PROJ);
            }

            if (flag) {
               this.shoot(entity, hero, entry, 1.0F);
            }

            if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               Vars.ENERGY_PROJECTION.set(entity, hero.isKeyPressed(entity, "ENERGY_PROJECTION")).sync();
            }
         }

         SHHelper.incr(Vars.ENERGY_PROJECTION_TIMER, entity, 4.0F, flag);
      }
   }

   @Override
   public void onShoot(
      EntityLivingBase entity, Hero hero, ModifierEntry entry, MovingObjectPosition mop, List<Entity> targets, float radius, double range, float progress
   ) {
      for (Entity target : targets) {
         if (entity.field_70173_aa % 4 == 0) {
            target.field_70172_ad = 0;
         }

         entry.get(PowerProperty.DAMAGE_PROFILE).apply(target, entity, ModDamageSources.ENERGY, true);
      }

      if (mop != null
         && !entity.field_70170_p.field_72995_K
         && mop.field_72313_a == MovingObjectType.BLOCK
         && FiskServerUtils.canEntityEdit(entity, mop, null)
         && entry.get(PowerProperty.CAN_DO_GRIEFING)) {
         Griefing.melt(entity.field_70170_p, mop, GriefRules.ENERGYPROJ, 7, 3);
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Class<? extends AbstractRenderPropBeam> getRenderProp() {
      return RenderPropEnergyProj.class;
   }
}
