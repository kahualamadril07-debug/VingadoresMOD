// Port fiel do original 1.7.10 (Fase 6g, completa o acesso da F4/F6b/F6d/F6e) - acesso as props de render.
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.Phase;
import com.fiskmods.heroes.client.pack.json.cloud.JsonCloud;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.render.equipment.EquipmentRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.VecMath.Point3f;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class PropAccess {

   public PropAccess() {
   }

   public static HeroRenderProp getProp(AbstractHeroEffectProp effect) {
      return effect.prop;
   }

   public static boolean isActive(HeroRenderProp prop, Entity entity) {
      return prop.isActive(entity);
   }

   public static void onClientTick(HeroRenderProp prop, LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      prop.onClientTick(entity, iter, slot, phase);
   }

   public static JsonTrail getTrail(RenderPropTrail prop) {
      return prop.getTrail();
   }

   public static JsonCloud getCloud(AbstractRenderPropCloud prop) {
      return prop.getCloud();
   }

   public static List<RenderPropTentacles.Tentacle> getTentacles(RenderPropTentacles prop) {
      return prop.tentacles;
   }

   public static List<RenderPropEquippedItem.EquippedItem> getItems(RenderPropEquippedItem prop) {
      return prop.items;
   }

   public static Map<EquipmentRenderer, Point3f> getOffsets(RenderPropEquippedItem prop) {
      return prop.offsets;
   }

   public static float getOpacity(RenderPropOpacity prop, Entity entity, String renderLayer) {
      return prop.getOpacity(entity, renderLayer);
   }

   public static float[] getOffset(RenderPropTelekinesisChain prop, boolean isFirstPerson) {
      return prop.getOffset(isFirstPerson);
   }

   public static int[] getShape(RenderPropShadowDome prop) {
      return prop.shape;
   }
}
