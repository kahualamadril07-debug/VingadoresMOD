// Port fiel do original 1.7.10 (Fase 6e) - HeroRenderer definido pelo renderer.json do pack.
// NOTA (1.21.1): tipos 1.21.1 (LivingEntity/Player/Vec3/ModelBipedMultiLayer);
// o campo mc da base 1.7 vira Minecraft.getInstance() inline; slot de
// equipamento via EquipmentSlot (indice 4-slot fiel); Phase e o enum local.
package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.client.animation.AnimationEntry;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.animation.fsk.BodyAnimation;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.Phase;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.pack.json.hero.TextureGetter;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectAnimation;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectArmAnimation;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectJson;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.weapon.ItemChronosRifle;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class HeroRendererJson extends HeroRenderer {
   public final JsonHeroRenderer json;
   private final Map<String, String> variables = new HashMap<>();

   public HeroRendererJson(String domain, JsonHeroRenderer json) {
      super(domain);
      this.json = json;
   }

   public HeroRendererJson(String domain, JsonHeroRenderer json, ModelBipedMultiLayer modelBiped) {
      super(domain, modelBiped);
      this.json = json;
   }

   @Override
   public void loadTextures(ResourceManager manager) throws IOException {
      this.json.load(manager, Minecraft.getInstance().getTextureManager());
   }

   @Override
   public ResourceLocation getResource(Entity entity, ItemStack stack, String key) {
      return this.json.getResource(entity, stack, key);
   }

   @Override
   public ResourceLocation getTexture(ItemStack stack, Entity entity, int slot) {
      if (this.json.getResourceKeys() != null) {
         if (entity instanceof LivingEntity) {
            this.evaluateVariables((LivingEntity)entity, slot);
         }

         if (this.json.texture != null) {
            return this.defaultTex[slot][0] = this.json.getResource(entity, stack, this.json.texture.getResult(this.variables));
         }
      }

      return null;
   }

   @Override
   public ResourceLocation getLightsTexture(Entity entity, int slot) {
      return this.json.getResourceKeys() != null && this.json.lights != null
         ? (this.defaultTex[slot][1] = this.json.getResource(entity, slot, this.json.lights.getResult(this.variables)))
         : null;
   }

   @Override
   public String[] getItemIcons() {
      return this.json.itemIcons != null ? this.json.itemIcons : new String[4];
   }

   @Override
   public void setupRenderLayers(ModelBipedMultiLayer model, int slot) {
      if (this.json.showModel != null) {
         for (BodyPart part : BodyPart.values()) {
            part.getPart(model).visible = this.json.showModel[part.ordinal()][slot];
         }
      }
   }

   @Override
   public boolean showModel(BodyPart part, int slot) {
      return this.json.showModel != null && this.json.showModel[part.ordinal()][slot];
   }

   @Override
   public boolean fixHatLayer(Player player, int slot) {
      return this.json.fixHatLayer != null && this.json.fixHatLayer[slot];
   }

   @Override
   public void postRenderBody(
      Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.getEffects(entity, SlotType.values()[this.model != null ? this.model.armorSlot : 0], pass)
         .forEach(t -> t.postRenderBody(this.model, entity, pass, f, f1, f2, f3, f4, scale, pose, consumer, packedLight, packedOverlay, color));
   }

   @Override
   public void postRenderArm(
      Player player, ItemStack stack, HeroIteration iter, int slot, int pass, List<Runnable>[] renderQueue,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.getEffects(player, SlotType.values()[slot], pass)
         .forEach(t -> t.postRenderArm(this.model, player, stack, iter, pass, pose, consumer, packedLight, packedOverlay, color));
   }

   @Override
   public void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (this.json.effects != null) {
         this.json.effects.values().forEach(t -> t.onClientTick(entity, iter, slot, phase));
      }
   }

   @Override
   public Collection<HeroEffectJson> getEffects() {
      return this.json.effects != null ? this.json.effects.values() : Collections.EMPTY_LIST;
   }

   @Override
   public Collection<HeroEffectJson> getEffects(Entity entity, SlotType slot, int pass) {
      return this.json.effects != null
         ? this.json
            .effects
            .values()
            .stream()
            .filter(t -> t.provideContext(this).shouldRenderPass(this.model, entity, pass) && t.applicable.contains(slot))
            .collect(Collectors.toList())
         : Collections.EMPTY_LIST;
   }

   @Override
   public boolean hasEffect(Class type) {
      return this.json.effects != null && this.json.effects.values().stream().anyMatch(type::isInstance);
   }

   @Override
   public <T extends HeroEffectJson> Stream<T> getEffectStream(Class<T> type, Predicate<T> p) {
      if (this.json.effects != null) {
         Stream<T> s = (Stream<T>)this.json.effects.values().stream().filter(type::isInstance);
         return p != null ? s.filter(p) : s;
      } else {
         return Stream.empty();
      }
   }

   @Override
   public <T extends HeroRenderProp> Stream<T> getPropStream(Class<T> type, Predicate<T> p) {
      if (this.json.propertyEffects != null) {
         Stream<T> s = (Stream<T>)this.json.propertyEffects.values().stream().map(PropAccess::getProp).filter(type::isInstance);
         return p != null ? s.filter(p) : s;
      } else {
         return Stream.empty();
      }
   }

   public void evaluateVariables(LivingEntity entity, int slot) {
      this.variables.clear();

      for (String func : this.json.functions) {
         if (TextureGetter.FUNCTIONS.containsKey(func)) {
            this.variables.put(func, TextureGetter.FUNCTIONS.get(func).apply(entity, slot));
         } else if (this.json.variables != null && (func.startsWith("vars:") || func.startsWith("!vars:"))) {
            boolean flag = true;
            if (func.startsWith("!vars:")) {
               func = func.substring(6);
            } else {
               func = func.substring(5);
            }

            if (this.json.variables.containsKey(func)) {
               ItemStack stack = entity.getItemBySlot(switch (4 - slot) {
                  case 0 -> EquipmentSlot.FEET;
                  case 1 -> EquipmentSlot.LEGS;
                  case 2 -> EquipmentSlot.CHEST;
                  case 3 -> EquipmentSlot.HEAD;
                  case 5 -> EquipmentSlot.OFFHAND;
                  default -> EquipmentSlot.MAINHAND;
               });
               this.variables.put("vars:" + func, String.valueOf(this.json.variables.get(func).get(entity, stack)));
            }
         }
      }
   }

   @Override
   public BodyAnimation[] getAnimations(Entity entity, String key) {
      return this.json.animations.get(key);
   }

   @Override
   public void applyAngles(
      LivingEntity entity,
      Vec3 motion,
      Vec3 look,
      boolean pre,
      ModelBipedMultiLayer model,
      AnimationState state,
      ItemStack heldItem,
      float aiming,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch
   ) {
      if (pre) {
         this.applyAnimation(
            entity,
            "PROPELLED_FLIGHT",
            model,
            Vars.FLIGHT_ANIMATION.get(entity).byteValue(),
            motion,
            look,
            limbSwing,
            limbSwingAmount,
            ticks,
            renderYawOffset,
            rotationYaw,
            rotationPitch
         );
         this.applyAnimation(
            entity,
            "BLOCKING",
            model,
            Vars.SHIELD_BLOCKING_TIMER.interpolate(entity),
            motion,
            look,
            limbSwing,
            limbSwingAmount,
            ticks,
            renderYawOffset,
            rotationYaw,
            rotationPitch
         );
      } else {
         for (HeroEffectAnimation effect : this.getEffects(HeroEffectAnimation.class, entity)) {
            effect.animate(model, entity);
         }

         this.applyAnimation(
            entity,
            "HEAT_VISION",
            model,
            Vars.HEAT_VISION_TIMER.interpolate(entity),
            motion,
            look,
            limbSwing,
            limbSwingAmount,
            ticks,
            renderYawOffset,
            rotationYaw,
            rotationPitch
         );
         this.applyAnimation(
            entity,
            "ENERGY_PROJECTION",
            model,
            Vars.ENERGY_PROJECTION_TIMER.interpolate(entity),
            motion,
            look,
            limbSwing,
            limbSwingAmount,
            ticks,
            renderYawOffset,
            rotationYaw,
            rotationPitch
         );
         this.applyAnimation(
            entity,
            "CHARGED_BEAM",
            model,
            Vars.BEAM_SHOOTING_TIMER.interpolate(entity),
            motion,
            look,
            limbSwing,
            limbSwingAmount,
            ticks,
            renderYawOffset,
            rotationYaw,
            rotationPitch
         );
         HeroEffectArmAnimation armAnim = this.getEffect(HeroEffectArmAnimation.class, entity);
         float aimLeft = 0.0F;
         if (armAnim != null) {
            this.applyAnimation(
               entity,
               "SWORD_POSE",
               model,
               armAnim.swordPose(entity),
               motion,
               look,
               limbSwing,
               limbSwingAmount,
               ticks,
               renderYawOffset,
               rotationYaw,
               rotationPitch
            );
            aiming = armAnim.rightArm(entity);
            aimLeft = armAnim.leftArm(entity);
         }

         for (AnimationEntry entry : state) {
            this.applyAnimation(
               entity, entry, model, entry.getTimer(entity), motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch
            );
         }

         this.applyAnimation(
            entity,
            "WEB_RAPPEL",
            model,
            Vars.WEB_RAPPEL_TIMER.interpolate(entity),
            motion,
            look,
            limbSwing,
            limbSwingAmount,
            ticks,
            renderYawOffset,
            rotationYaw,
            rotationPitch
         );
         if (heldItem == null || !(heldItem.getItem() instanceof ItemChronosRifle)) {
            this.applyAnimation(entity, "AIMING", model, aiming, motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch);
            this.applyAnimation(
               entity, "AIMING_LEFT", model, aimLeft, motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch
            );
         }
      }
   }

   @Override
   public void applyRotations(
      LivingEntity entity,
      Vec3 motion,
      Vec3 look,
      GLProxy gl,
      AnimationState state,
      float scale,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch
   ) {
      ItemStack heldItem = entity.getMainHandItem();
      this.applyAnimation(
         entity,
         "PROPELLED_FLIGHT",
         gl,
         scale,
         Vars.FLIGHT_ANIMATION.get(entity).byteValue(),
         motion,
         look,
         limbSwing,
         limbSwingAmount,
         ticks,
         renderYawOffset,
         rotationYaw,
         rotationPitch
      );
      this.applyAnimation(
         entity,
         "BLOCKING",
         gl,
         scale,
         Vars.SHIELD_BLOCKING_TIMER.interpolate(entity),
         motion,
         look,
         limbSwing,
         limbSwingAmount,
         ticks,
         renderYawOffset,
         rotationYaw,
         rotationPitch
      );
      this.applyAnimation(
         entity,
         "HEAT_VISION",
         gl,
         scale,
         Vars.HEAT_VISION_TIMER.interpolate(entity),
         motion,
         look,
         limbSwing,
         limbSwingAmount,
         ticks,
         renderYawOffset,
         rotationYaw,
         rotationPitch
      );
      this.applyAnimation(
         entity,
         "ENERGY_PROJECTION",
         gl,
         scale,
         Vars.ENERGY_PROJECTION_TIMER.interpolate(entity),
         motion,
         look,
         limbSwing,
         limbSwingAmount,
         ticks,
         renderYawOffset,
         rotationYaw,
         rotationPitch
      );
      this.applyAnimation(
         entity,
         "CHARGED_BEAM",
         gl,
         scale,
         Vars.BEAM_SHOOTING_TIMER.interpolate(entity),
         motion,
         look,
         limbSwing,
         limbSwingAmount,
         ticks,
         renderYawOffset,
         rotationYaw,
         rotationPitch
      );

      for (AnimationEntry entry : state) {
         this.applyAnimation(
            entity, entry, gl, scale, entry.getTimer(entity), motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch
         );
      }

      this.applyAnimation(
         entity,
         "WEB_RAPPEL",
         gl,
         scale,
         Vars.WEB_RAPPEL_TIMER.interpolate(entity),
         motion,
         look,
         limbSwing,
         limbSwingAmount,
         ticks,
         renderYawOffset,
         rotationYaw,
         rotationPitch
      );
      if (heldItem == null || !(heldItem.getItem() instanceof ItemChronosRifle)) {
         HeroEffectArmAnimation armAnim = this.getEffect(HeroEffectArmAnimation.class, entity);
         float aiming = Vars.AIMING_TIMER.interpolate(entity);
         float aimLeft = 0.0F;
         if (armAnim != null) {
            this.applyAnimation(
               entity,
               "SWORD_POSE",
               gl,
               scale,
               armAnim.swordPose(entity),
               motion,
               look,
               limbSwing,
               limbSwingAmount,
               ticks,
               renderYawOffset,
               rotationYaw,
               rotationPitch
            );
            aiming = armAnim.rightArm(entity);
            aimLeft = armAnim.leftArm(entity);
         }

         this.applyAnimation(entity, "AIMING", gl, scale, aiming, motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch);
         this.applyAnimation(
            entity, "AIMING_LEFT", gl, scale, aimLeft, motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch
         );
      }
   }

   @Override
   public void applyFirstPerson(Player player, Vec3 motion, Vec3 look, AnimationState state, ItemStack stack, float ticks) {
      this.applyAnimationFP(player, "HEAT_VISION", Vars.HEAT_VISION_TIMER.interpolate(player), motion, look, ticks);
      this.applyAnimationFP(player, "ENERGY_PROJECTION", Vars.ENERGY_PROJECTION_TIMER.interpolate(player), motion, look, ticks);
      this.applyAnimationFP(player, "CHARGED_BEAM", Vars.BEAM_SHOOTING_TIMER.interpolate(player), motion, look, ticks);
      HeroEffectArmAnimation armAnim = this.getEffect(HeroEffectArmAnimation.class, player);
      float aiming = Vars.AIMING_TIMER.interpolate(player);
      float aimLeft = 0.0F;
      if (armAnim != null && stack != null) {
         this.applyAnimationFP(player, "SWORD_POSE", armAnim.swordPose(player), motion, look, ticks);
         aiming = armAnim.rightArm(player);
         aimLeft = armAnim.leftArm(player);
      }

      this.applyAnimationFP(player, "AIMING", aiming, motion, look, ticks);
      this.applyAnimationFP(player, "AIMING_LEFT", aimLeft, motion, look, ticks);
      this.applyAnimationFP(player, "BLOCKING", Vars.SHIELD_BLOCKING_TIMER.interpolate(player), motion, look, ticks);
      this.applyAnimationFP(player, "PROPELLED_FLIGHT", Vars.FLIGHT_ANIMATION.get(player).byteValue(), motion, look, ticks);
      this.applyAnimationFP(player, "WEB_RAPPEL", Vars.WEB_RAPPEL_TIMER.interpolate(player), motion, look, ticks);

      for (AnimationEntry entry : state) {
         this.applyAnimationFP(player, entry, entry.getTimer(player), motion, look, ticks);
      }
   }
}
