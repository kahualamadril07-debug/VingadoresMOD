package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.client.animation.AnimationEntry;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.animation.fsk.BodyAnimation;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.AnimationHolder;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.ResourceMap;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectJson;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropOpacity;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ModelBiped;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroRenderer implements ResourceMap.Provider {
   public static final Map<String, HeroRenderer> REGISTRY = new HashMap<>();
   public static final HeroRenderer DEFAULT = new HeroRenderer("fiskheroes");
   protected final Minecraft mc = Minecraft.getMinecraft();
   public final ModelBipedMultiLayer model;
   public final String domain;
   protected ResourceLocation[][] defaultTex = new ResourceLocation[4][2];

   public static void register(String key, HeroRenderer value) {
      REGISTRY.put(key, value);
   }

   public static HeroRenderer get(String key) {
      return key == null ? DEFAULT : HeroPackLoader.loaded().get(() -> REGISTRY.getOrDefault(key, DEFAULT)).orElse(DEFAULT);
   }

   public static HeroRenderer get(HeroIteration key, Entity entity) {
      return key == null
         ? DEFAULT
         : HeroPackLoader.loaded()
            .get(
               () -> key.isVanity() && entity instanceof Player && !DisplayEntity.isInanimate(entity) && !key.hasVanity((Player)entity)
                  ? get(key.hero.getDefault().getName())
                  : get(key.getName())
            )
            .orElse(DEFAULT);
   }

   public HeroRenderer(String domain, ModelBipedMultiLayer modelBiped) {
      this.domain = domain;
      this.model = modelBiped;
   }

   public HeroRenderer(String domain) {
      this(domain, new ModelBipedMultiLayer());
   }

   public void loadTextures(IResourceManager manager) throws IOException {
   }

   @Override
   public ResourceLocation getResource(Entity entity, ItemStack stack, String key) {
      return null;
   }

   public ResourceLocation getTexture(ItemStack stack, Entity entity, int slot) {
      return null;
   }

   public ResourceLocation getLightsTexture(Entity entity, int slot) {
      return null;
   }

   public String[] getItemIcons() {
      return new String[4];
   }

   public void setupRenderLayers(HumanoidModel model, int slot) {
   }

   public boolean showModel(BodyPart part, int slot) {
      return false;
   }

   public boolean fixHatLayer(Player player, int slot) {
      return false;
   }

   public boolean shouldRenderDefaultModel(Player player, HeroIteration iter, boolean body) {
      RenderPropOpacity opacity = this.getProp(RenderPropOpacity.class, player);
      return opacity == null || PropAccess.getOpacity(opacity, player, SlotType.values()[this.model.armorSlot].name()) >= 1.0F;
   }

   public boolean preRenderBody(Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      return this.preRender(entity, SlotType.values()[this.model.armorSlot], pass);
   }

   public boolean preRenderArm(Player player, ItemStack stack, HeroIteration iter, int slot, int pass) {
      return this.preRender(player, SlotType.values()[slot], pass);
   }

   protected boolean preRender(Entity entity, SlotType slot, int pass) {
      RenderPropOpacity opacity = this.getProp(RenderPropOpacity.class, entity);
      if (opacity != null) {
         float mult = PropAccess.getOpacity(opacity, entity, slot.name());
         if (mult < 1.0F) {
            if (pass != 2 && pass != 3 && mult < 0.75F) {
               GL11.glDepthMask(false);
            }

            SHRenderHelper.setAlpha(SHRenderHelper.getAlpha() * mult);
         }
      }

      return true;
   }

   public void preRender(Entity entity, boolean hand) {
   }

   public void postRenderBody(Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
   }

   public void postRenderArm(Player player, ItemStack stack, HeroIteration iter, int slot, int pass, List<Runnable>[] renderQueue) {
   }

   public void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
   }

   public Collection<HeroEffectJson> getEffects() {
      return Collections.EMPTY_LIST;
   }

   public Collection<HeroEffectJson> getEffects(Entity entity, SlotType slot, int pass) {
      return Collections.EMPTY_LIST;
   }

   public boolean hasEffect(Class type) {
      return false;
   }

   public <T extends HeroEffectJson> Stream<T> getEffectStream(Class<T> type, Predicate<T> p) {
      return Stream.empty();
   }

   public <T extends HeroEffectJson> T getEffect(Class<T> type, Entity entity) {
      return this.getEffect(type, t -> t.conditionals.evaluate(entity));
   }

   public <T extends HeroEffectJson> List<T> getEffects(Class<T> type, Entity entity) {
      return this.getEffects(type, t -> t.conditionals.evaluate(entity));
   }

   public <T extends HeroEffectJson> T getEffect(Class<T> type, Predicate<T> p) {
      return type.cast(this.getEffectStream(type, p).findFirst().orElse(null));
   }

   public <T extends HeroEffectJson> List<T> getEffects(Class<T> type, Predicate<T> p) {
      return this.getEffectStream(type, p).map(type::cast).collect(Collectors.toList());
   }

   public <T extends HeroRenderProp> Stream<T> getPropStream(Class<T> type, Predicate<T> p) {
      return Stream.empty();
   }

   public <T extends HeroRenderProp> T getProp(Class<T> type, Entity entity) {
      return this.getProp(type, t -> PropAccess.isActive(t, entity));
   }

   public <T extends HeroRenderProp> List<T> getProps(Class<T> type, Entity entity) {
      return this.getProps(type, t -> PropAccess.isActive(t, entity));
   }

   public <T extends HeroRenderProp> T getProp(Class<T> type, Predicate<T> p) {
      return type.cast(this.getPropStream(type, p).findFirst().orElse(null));
   }

   public <T extends HeroRenderProp> List<T> getProps(Class<T> type, Predicate<T> p) {
      return this.getPropStream(type, p).map(type::cast).collect(Collectors.toList());
   }

   public <T extends HeroRenderProp> T getAnyProp(Class<T> type) {
      return this.getProp(type, (Predicate<T>)null);
   }

   public <T extends HeroRenderProp> List<T> getAllProps(Class<T> type) {
      return this.getProps(type, (Predicate<T>)null);
   }

   public BodyAnimation[] getAnimations(Entity entity, String key) {
      return null;
   }

   public Collection<AnimationHolder> getCustomAnimations() {
      return Collections.emptyList();
   }

   public Float getDefaultAnimationPriority(DefaultAnimation anim) {
      return null;
   }

   public void applyAngles(
      LivingEntity entity,
      Vec3 motion,
      Vec3 look,
      boolean pre,
      HumanoidModel model,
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
   }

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
   }

   public void applyFirstPerson(Player player, Vec3 motion, Vec3 look, AnimationState state, ItemStack stack, float ticks) {
   }

   protected void applyAnimation(Entity entity, AnimationEntry entry, float data, Consumer<BodyAnimation> c) {
      if (data != 0.0F) {
         if (entry.currentAnimation != null) {
            c.accept(entry.currentAnimation);
         } else {
            BodyAnimation[] animations = this.getAnimations(entity, entry.anim.key);
            if (animations != null && animations.length > 0) {
               entry.currentAnimation = animations[this.mc.thePlayer.getRNG().nextInt(animations.length) % animations.length];
               c.accept(entry.currentAnimation);
            }
         }
      }
   }

   public void applyAnimation(
      Entity entity,
      AnimationEntry entry,
      HumanoidModel model,
      float data,
      Vec3 motion,
      Vec3 look,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch
   ) {
      this.applyAnimation(
         entity, entry, data, t -> t.apply(model, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, motion, look, data)
      );
   }

   public void applyAnimation(
      Entity entity,
      AnimationEntry entry,
      GLProxy glProxy,
      float scale,
      float data,
      Vec3 motion,
      Vec3 look,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch
   ) {
      this.applyAnimation(
         entity, entry, data, t -> t.apply(motion, look, glProxy, scale, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, data)
      );
   }

   public void applyAnimationFP(Entity entity, AnimationEntry entry, float data, Vec3 motion, Vec3 look, float ticks) {
      this.applyAnimation(entity, entry, data, t -> t.applyFirstPerson(motion, look, ticks, data));
   }

   private void applyAnimation(Entity entity, String key, float data, Consumer<BodyAnimation> c) {
      if (data != 0.0F) {
         BodyAnimation[] animations = this.getAnimations(entity, key);
         if (animations != null && animations.length > 0) {
            c.accept(animations[0]);
         }
      }
   }

   public void applyAnimation(
      Entity entity,
      String key,
      HumanoidModel model,
      float data,
      Vec3 motion,
      Vec3 look,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch
   ) {
      this.applyAnimation(
         entity, key, data, t -> t.apply(model, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, motion, look, data)
      );
   }

   public void applyAnimation(
      Entity entity,
      String key,
      GLProxy glProxy,
      float scale,
      float data,
      Vec3 motion,
      Vec3 look,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch
   ) {
      this.applyAnimation(
         entity, key, data, t -> t.apply(motion, look, glProxy, scale, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, data)
      );
   }

   public void applyAnimationFP(Entity entity, String key, float data, Vec3 motion, Vec3 look, float ticks) {
      this.applyAnimation(entity, key, data, t -> t.applyFirstPerson(motion, look, ticks, data));
   }

   public boolean isPassTextured(int pass) {
      return pass == 4 || pass != 1 || this.getDefaultTexture(pass) != null;
   }

   public ResourceLocation getDefaultTexture(int pass) {
      if (pass == 4) {
         pass = 0;
      }

      return HeroRenderer.Pass.isTexturePass(pass) ? this.defaultTex[this.model.armorSlot][pass] : null;
   }

   public void bindDefaultTexture(int pass) {
      ResourceLocation location = this.getDefaultTexture(pass);
      if (location != null) {
         this.mc.getTextureManager().bindTexture(location);
      }
   }

   public void bindTexture(Entity entity, String key, int pass) {
      if (pass == 4) {
         pass = 0;
      }

      if (HeroRenderer.Pass.isTexturePass(pass)) {
         if (key == null) {
            this.bindDefaultTexture(pass);
            return;
         }

         ResourceLocation location = this.getResource(entity, null, key);
         if (location != null) {
            this.mc.getTextureManager().bindTexture(location);
         }
      }
   }

   public void bindTexture(Entity entity, MultiTexture key, int pass) {
      this.bindTexture(entity, key.get(pass), pass);
   }

   public interface Pass {
      int BASE = 0;
      int GLOW = 1;
      int ENCHANTMENT = 2;
      int HURT = 3;
      int OVERLAY = 4;

      static boolean isTexturePass(int pass) {
         return pass == 0 || pass == 1;
      }

      static int detectPass() {
         return TextureHelper.isBoundTexture(TextureHelper.RES_ITEM_GLINT) ? 2 : (GL11.glGetBoolean(3553) ? 0 : 3);
      }
   }
}
