// Port fiel do original 1.7.10 (Fase 6b) - renderizador de heroi (classe base).
package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.client.animation.AnimationEntry;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.animation.fsk.BodyAnimation;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.HeroPackLoader;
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
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel da classe base HeroRenderer (1.7.10) — os comportamentos reais
 * vivem nas subclasses JS/JSON (lotes pack/js/hero e hero-render).
 *
 * <p>NOTAS (1.21.1) vs o original:
 * - ResourceMap.Provider (pack/json/hero) ainda nao portado: a interface
 *   nao e implementada (getResource fica como metodo simples da base).
 * - o ctor (domain) do original criava um ModelBipedMultiLayer novo; aqui
 *   model fica null (bake via EntityModelLayers no lote hero-render)
 *   porque HeroRenderer e tocado por codigo comum (SpeedsterHelper) e nao
 *   pode instanciar classes de cliente no <clinit> do servidor dedicado.
 *   Os acessos a model.armorSlot guardam null (slot 0).
 * - campo mc: acesso inline via Minecraft.getInstance() (sem campo), pelo
 *   mesmo motivo de seguranca do <clinit> acima.
 * - RenderPropOpacity e HeroEffectJson (lotes props/hero-effect) nao
 *   portados: shouldRenderDefaultModel/preRender seguem o caminho
 *   "sem prop" do original (opacity == null); a API de efeitos fica no
 *   hasEffect=false/getEffects vazios da base.
 * - bind*Texture: nao ha bind imediato de textura no pipeline atual
 *   (RenderType por passe no lote hero-render) — corpos adiados com NOTA;
 *   a logica de dados (getDefaultTexture/isPassTextured) e fiel.
 * - applyAnimation com modelo usa o ModelBipedMultiLayer (unificado na fase 6f).
 * - Pass.detectPass: o original lia o estado GL global; no 1.21.1 o
 *   tracking e explicito por thread (setCurrentPass/clearCurrentPass,
 *   lote hero-render) e o detectPass le daqui (BASE sem passe setado).</p>
 */
public class HeroRenderer {
   public static final Map<String, HeroRenderer> REGISTRY = new HashMap<>();
   public static final HeroRenderer DEFAULT = new HeroRenderer("fiskheroes");
   // NOTA (1.21.1): nao-final — no 1.7 o ctor criava o modelo na hora; aqui
   // o bake (EntityModelLayers) so pode rodar no cliente (ver bakeModel)
   public ModelBipedMultiLayer model;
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
      this(domain, null);
   }

   // NOTA (1.21.1): bake tardio do modelo via EntityModelLayers (o ctor do
   // 1.7 executava `new ModelBipedMultiLayer()` inline) — chamado pelo
   // HeroRendererLoader apenas no cliente; idempotente
   public void bakeModel() {
      if (this.model == null) {
         ModelPart root;
         try {
            root = Minecraft.getInstance().getEntityModels().bakeLayer(ModelBipedMultiLayer.MODEL_LAYER);
         } catch (Exception e) {
            // camada nao registrada (ex.: loader fora do fluxo client) — bake direto
            root = ModelBipedMultiLayer.createBodyLayer().bakeRoot();
         }

         this.model = new ModelBipedMultiLayer(root);
         this.model.renderer = this;
      }
   }

   // NOTA (1.21.1): RenderType por passe (o 1.7 trocava a textura bindada e
   // re-renderizava) — consumido pelo hook de render do jogador
   public net.minecraft.client.renderer.RenderType getRenderType(int pass, ResourceLocation texture) {
      if (texture == null) {
         texture = this.getDefaultTexture(pass);
      }

      if (texture == null) {
         texture = com.fiskmods.heroes.client.texture.TextureHelper.MISSING_TEXTURE;
      }

      return switch (pass) {
         case HeroRenderer.Pass.ENCHANTMENT -> net.minecraft.client.renderer.RenderType.entityGlintDirect();
         case HeroRenderer.Pass.GLOW -> net.minecraft.client.renderer.RenderType.entityTranslucent(texture);
         default -> net.minecraft.client.renderer.RenderType.entityCutoutNoCull(texture);
      };
   }

   public void loadTextures(ResourceManager manager) throws java.io.IOException {
   }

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

   public void setupRenderLayers(ModelBipedMultiLayer model, int slot) {
   }

   public boolean showModel(BodyPart part, int slot) {
      return false;
   }

   public boolean fixHatLayer(Player player, int slot) {
      return false;
   }

   // fiel: sem a prop de opacidade (ou opaca) renderiza o modelo padrao
   public boolean shouldRenderDefaultModel(Player player, HeroIteration iter, boolean body) {
      com.fiskmods.heroes.client.render.hero.property.RenderPropOpacity opacity = this.getProp(
         com.fiskmods.heroes.client.render.hero.property.RenderPropOpacity.class, player
      );
      return opacity == null || PropAccess.getOpacity(opacity, player, SlotType.values()[this.model != null ? this.model.armorSlot : 0].name()) >= 1.0F;
   }

   public boolean preRenderBody(Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      return this.preRender(entity, SlotType.values()[this.model != null ? this.model.armorSlot : 0], pass);
   }

   public boolean preRenderArm(Player player, ItemStack stack, HeroIteration iter, int slot, int pass) {
      return this.preRender(player, SlotType.values()[slot], pass);
   }

   protected boolean preRender(Entity entity, SlotType slot, int pass) {
      com.fiskmods.heroes.client.render.hero.property.RenderPropOpacity opacity = this.getProp(
         com.fiskmods.heroes.client.render.hero.property.RenderPropOpacity.class, entity
      );
      if (opacity != null) {
         float mult = PropAccess.getOpacity(opacity, entity, slot.name());
         if (mult < 1.0F) {
            if (pass != 2 && pass != 3 && mult < 0.75F) {
               com.mojang.blaze3d.systems.RenderSystem.depthMask(false);
            }

            com.fiskmods.heroes.util.SHRenderHelper.setAlpha(com.fiskmods.heroes.util.SHRenderHelper.getAlpha() * mult);
         }
      }

      return true;
   }

   public void preRender(Entity entity, boolean hand) {
   }

   // NOTA (1.21.1): PoseStack/VertexConsumer explicitos (o GL implicito do 1.7)
   public void postRenderBody(
      Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
   }

   public void postRenderArm(
      Player player, ItemStack stack, HeroIteration iter, int slot, int pass, List<Runnable>[] renderQueue,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
   }

   // fiel: tick de cliente (vazio na base — o HeroRendererJson encaminha
   // aos efeitos); Phase e o enum local do lote js/hero (NOTA 1.21.1)
   public void onClientTick(LivingEntity entity, com.fiskmods.heroes.common.hero.HeroIteration iter, int slot, com.fiskmods.heroes.client.pack.js.hero.Phase phase) {
   }

   // fiel: base sem efeitos (HeroEffectJson — lote hero-effect); os metodos
   // getEffect* tipados entram nesse lote com a classe dos efeitos
   @SuppressWarnings("rawtypes")
   public Collection getEffects() {
      return Collections.EMPTY_LIST;
   }

   @SuppressWarnings("rawtypes")
   public Collection getEffects(Entity entity, SlotType slot, int pass) {
      return Collections.EMPTY_LIST;
   }

   @SuppressWarnings("rawtypes")
   public boolean hasEffect(Class type) {
      return false;
   }

   public <T extends com.fiskmods.heroes.client.render.hero.effect.HeroEffectJson> Stream<T> getEffectStream(Class<T> type, Predicate<T> p) {
      return Stream.empty();
   }

   public <T extends com.fiskmods.heroes.client.render.hero.effect.HeroEffectJson> T getEffect(Class<T> type, Entity entity) {
      return this.getEffect(type, t -> t.conditionals.evaluate(entity));
   }

   public <T extends com.fiskmods.heroes.client.render.hero.effect.HeroEffectJson> List<T> getEffects(Class<T> type, Entity entity) {
      return this.getEffects(type, t -> t.conditionals.evaluate(entity));
   }

   public <T extends com.fiskmods.heroes.client.render.hero.effect.HeroEffectJson> T getEffect(Class<T> type, Predicate<T> p) {
      return type.cast(this.getEffectStream(type, p).findFirst().orElse(null));
   }

   public <T extends com.fiskmods.heroes.client.render.hero.effect.HeroEffectJson> List<T> getEffects(Class<T> type, Predicate<T> p) {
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

   // NOTA: getCustomAnimations omitido — AnimationHolder (pack/js/hero)

   public Float getDefaultAnimationPriority(DefaultAnimation anim) {
      return null;
   }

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
               entry.currentAnimation = animations[Minecraft.getInstance().player.getRandom().nextInt(animations.length) % animations.length];
               c.accept(entry.currentAnimation);
            }
         }
      }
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

   // fiel (Fase 6e): variantes sobre o ModelBipedMultiLayer (o tipo do
   // applyAngles do HeroRendererJson — a base 1.7 usava ModelBiped)
   public void applyAnimation(
      Entity entity,
      AnimationEntry entry,
      ModelBipedMultiLayer model,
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
      String key,
      ModelBipedMultiLayer model,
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

      return HeroRenderer.Pass.isTexturePass(pass) ? this.defaultTex[this.model != null ? this.model.armorSlot : 0][pass] : null;
   }

   // NOTA: bind imediato de textura (func_110577_a) nao existe no pipeline
   // Blaze3D — o passe de textura entra via RenderType no hero-render
   public void bindDefaultTexture(int pass) {
      ResourceLocation location = this.getDefaultTexture(pass);
      if (location != null) {
         // NOTA lote hero-render (ver cabecalho)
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
            // NOTA lote hero-render (ver cabecalho)
         }
      }
   }

   // NOTA: overload bindTexture(Entity, MultiTexture, int) omitido —
   // MultiTexture (pack/json/hero) entra com o lote de recursos de heroi

   public interface Pass {
      int BASE = 0;
      int GLOW = 1;
      int ENCHANTMENT = 2;
      int HURT = 3;
      int OVERLAY = 4;

      // NOTA (1.21.1): o original lia o estado GL global (textura glint
      // bindada -> ENCHANTMENT; textura 2D desligada -> HURT). No pipeline
      // Blaze3D quem chama decide o passe (RenderType) — o tracking e
      // explicito por thread via setCurrentPass/clearCurrentPass e o
      // detectPass le daqui (o hook de render do jogador seta por passe)
      ThreadLocal<Integer> CURRENT = new ThreadLocal<>();

      static void setCurrentPass(int pass) {
         CURRENT.set(pass);
      }

      static void clearCurrentPass() {
         CURRENT.remove();
      }

      static boolean isTexturePass(int pass) {
         return pass == 0 || pass == 1;
      }

      static int detectPass() {
         Integer pass = CURRENT.get();
         return pass != null ? pass : BASE;
      }
   }
}
