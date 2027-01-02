package com.fiskmods.fisktag.client.render.weapon;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.animation.fsk.BodyAnimation;
import com.fiskmods.heroes.client.pack.js.hero.AnimationHolder;
import com.fiskmods.heroes.client.pack.js.hero.BeamConstlnHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ModelHolder;
import com.fiskmods.heroes.client.pack.js.hero.Phase;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.ResourceMap;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.common.PrioritizedExecutor;
import com.fiskmods.heroes.common.Triple;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.accessor.entity.JSEntityLiving;
import com.fiskmods.fisktag.client.render.shader.SilhouetteShader;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.script.ScriptException;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.MultiBufferSource;

/** Port fiel de WeaponRenderer (fisktag 1.7.10): renderer de arma dirigido por JS.
 *  NOTA (1.21.1): IItemRenderer.ItemRenderType nao existe — o parametro vira String
 *  (so o name() alimentava o script JS); o contexto de render moderno (PoseStack/
 *  MultiBufferSource/luzes) entra na assinatura (o chamador RenderItemFTWeapon eh
 *  lote futuro); TexturePair/HolderAccess usam buffers por vertice (glColor vira cor
 *  ARGB; primeAndApply uma vez antes dos passes — o original chamava dentro do
 *  Runnable por passe; o passe glint de stack.hasEffect nao tem equivalente no
 *  TexturePair moderno); GLProxy.RENDER_MIRROR_X nao existe no GLProxy do port
 *  (aqui sempre RENDER — espelhamento fica a cargo de HolderAccess no desenho);
 *  renderSilhouette: SilhouetteShader registrado via RegisterShadersEvent (lote F9k);
 *  o desenho imediato vira BufferBuilder+drawWithShader sob o shader (ver o metodo). */
public class WeaponRenderer implements ResourceMap.Provider {
   public static final Map<String, WeaponRenderer> REGISTRY = new HashMap<>();
   protected static final PrioritizedExecutor ANIMATIONS = new PrioritizedExecutor();
   public static float overrideRed = 1.0F;
   public static float overrideGreen = 1.0F;
   public static float overrideBlue = 1.0F;
   public static float overrideAlpha = 1.0F;
   protected final Minecraft mc = Minecraft.getInstance();
   private final Map<ModelHolder, TblModelBase> modelOutlines = new HashMap<>();
   protected final JSWeaponRenderer js;
   public final String domain;
   private Exception caughtException;
   private byte warnTimer;

   public static void register(String key, WeaponRenderer value) {
      REGISTRY.put(key, value);
   }

   public static WeaponRenderer get(String key) {
      return key == null ? null : HeroPackLoader.loaded().get(() -> REGISTRY.get(key)).orElse(null);
   }

   public static WeaponRenderer get(FiskTagWeapon key) {
      return key == null ? null : HeroPackLoader.loaded().get(() -> REGISTRY.get(key.getName())).orElse(null);
   }

   public WeaponRenderer(String domain, JSWeaponRenderer js) {
      this.domain = domain;
      this.js = js;
   }

   @Override
   public ResourceLocation getResource(Entity entity, ItemStack stack, String key) {
      return this.js.getResources().getResource(entity, stack, key);
   }

   public void loadTextures(ResourceManager manager) throws IOException {
      this.js.load(manager, this.mc);
   }

   public void setupRender(LivingEntity entity, GLProxy proxy, String renderType, float scopeTimer, float recoil, boolean isLeftSide) {
      if (this.caughtException != null) {
         if (this.warnTimer == 20) {
            Component text1 = Component.literal("Exception caught while executing FiskTag Weapon Renderer:").withStyle(ChatFormatting.RED);
            Component text2 = Component.literal(this.caughtException.getLocalizedMessage()).withStyle(ChatFormatting.RED);
            this.mc.player.displayClientMessage(text1, false);
            this.mc.player.displayClientMessage(text2, false);
            this.caughtException.printStackTrace();
            this.warnTimer = 0;
         }
      } else {
         try {
            this.js.getScript().invoke("render", this.js, JSEntityLiving.wrap(entity), proxy, renderType, scopeTimer, recoil, isLeftSide);
         } catch (NoSuchMethodException | ScriptException e) {
            this.caughtException = e;
            e.printStackTrace();
         }
      }
   }

   public void render(
      LivingEntity entity, ItemStack stack, FiskTagWeapon weapon, String renderType, float scopeTimer, float recoil, boolean isLeftSide,
      PoseStack pose, MultiBufferSource bufferSource, int packedLight, int packedOverlay
   ) {
      this.setupRender(entity, GLProxy.RENDER, renderType, scopeTimer, recoil, isLeftSide);
      if (this.js.modelHolder != null && this.js.opacity > 0.0F) {
         int alpha = Math.round(255.0F * net.minecraft.util.Mth.clamp(this.js.opacity * overrideAlpha, 0.0F, 1.0F));
         int color = (alpha << 24) | ((int)(255.0F * overrideRed) << 16) | ((int)(255.0F * overrideGreen) << 8) | (int)(255.0F * overrideBlue);
         TexturePair tex = TexturePair.from(this, entity, this.js.modelHolder.texture);
         HolderAccess.primeAndApply(this.js.modelHolder, entity);
         tex.render(
            pose, bufferSource, packedLight, packedOverlay,
            (consumer, light) -> HolderAccess.render(this.js.modelHolder, false, pose, consumer, light, packedOverlay, color, 0.0625F)
         );
         WeaponLineEffect.renderAll(entity, stack, weapon, this.js, pose);
      }
   }

   // NOTA (1.21.1): a assinatura ganha o PoseStack (o original desenhava no modelview GL
   // corrente, montado pelo chamador na HUD); o chamador unico (HudElementDeathMessages)
   // passa graphics.pose() apos push/translate/scale/rotacao, como no original.
   public void renderSilhouette(LivingEntity entity, ItemStack stack, int outlineColor, float alpha, PoseStack pose) {
      SilhouetteShader shader = SHResourceHandler.getSilhouetteShader();
      TblModelBase model;
      if (shader != null && this.js.modelHolder != null && (model = HolderAccess.getModel(this.js.modelHolder)) != null) {
         this.mc.getTextureManager().bindTexture(this.getResource(entity, stack, this.js.modelHolder.texture.get(0)));
         TblModelBase outline = this.modelOutlines.computeIfAbsent(this.js.modelHolder, k -> HolderAccess.get(this.js.modelHolder).inflated(1.0F).create());
         // fiel: shader.start() + glDepthMask(false) no passe do outline, cor (outlineColor, alpha^4);
         // NOTA (1.21.1): outline.render(0.0625F) imediato vira BufferBuilder + drawWithShader
         // sob o SilhouetteShader, com a textura da arma ligada na unidade 0 (Sampler0 do JSON)
         shader.start();
         RenderSystem.depthMask(false);
         int outlineTint = (Math.round(255.0F * alpha * alpha * alpha * alpha) << 24) | (outlineColor & 0xFFFFFF);
         BufferBuilder outlineBuffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
         outline.render(pose, outlineBuffer, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, outlineTint, 0.0625F);
         BufferUploader.drawWithShader(outlineBuffer.build());
         RenderSystem.depthMask(true);
         // fiel: glColor4f(0,0,0,alpha) + model.resetDefaults() + model.render(0.0625F)
         model.resetDefaults();
         int blackTint = Math.round(255.0F * alpha) << 24;
         BufferBuilder modelBuffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
         model.render(pose, modelBuffer, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, blackTint, 0.0625F);
         BufferUploader.drawWithShader(modelBuffer.build());
         shader.stop();
      }
   }

   public TblModelBase getModel() {
      return this.js.modelHolder != null ? HolderAccess.getModel(this.js.modelHolder) : null;
   }

   public void onClientTick(LivingEntity entity, FiskTagWeapon weapon, Phase phase) {
      if (phase == Phase.START && this.caughtException != null && ++this.warnTimer > 20) {
         this.warnTimer = 0;
      }

      this.js.getTickables().forEach(t -> HolderAccess.tick(t, entity, null, Integer.MAX_VALUE, phase));
   }

   public List<Triple<List<BeamConstlnHolder.Beam>, JsonBeam, Vec3>> getBeams(Entity entity) {
      return this.js.beams.stream().filter(t -> t.isActive(entity)).map(WeaponBeamRenderProp::toRenderData).collect(Collectors.toList());
   }

   public int getBeamColor(Entity entity) {
      return this.js.beams.stream().filter(t -> t.isActive(entity)).findFirst().map(t -> t.color.getHex()).orElse(-1);
   }

   public List<WeaponOverlay> getOverlays() {
      return this.js.overlays;
   }

   public WeaponCrosshair getCrosshair() {
      return this.js.crosshair;
   }

   public void drawCrosshair(int x, int y, float zLevel, float offset) {
      this.js.crosshair.draw(x, y, zLevel, offset);
   }

   // NOTA (1.21.1): o ModelBiped do original nao existe — BodyAnimation.apply do port
   // recebe (motion, look, GLProxy, scale, ...) (molde BodyAnimation.applyFirstPerson do port)
   public void applyAngles(
      LivingEntity entity,
      Vec3 motion,
      Vec3 look,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch
   ) {
      ANIMATIONS.clear();

      for (AnimationHolder anim : this.js.playerAnimations) {
         BodyAnimation bodyAnim;
         if (HolderAccess.isActive(anim, entity) && (bodyAnim = HolderAccess.get(anim)) != null) {
            float[] data = HolderAccess.getData(anim, entity);

            for (int i = 0; i < data.length; i++) {
               if (data[i] != 0.0F) {
                  ANIMATIONS.add(
                     anim.priority,
                     () -> bodyAnim.apply(motion, look, GLProxy.RENDER, 1.0F, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, data)
                  );
                  break;
               }
            }
         }
      }

      ANIMATIONS.run();
   }
}
