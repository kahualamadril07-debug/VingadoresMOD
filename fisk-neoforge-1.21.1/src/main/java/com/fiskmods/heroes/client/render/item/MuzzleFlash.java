package com.fiskmods.heroes.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.bullet.BulletPropellant;
import com.fiskmods.heroes.common.bullet.BulletPropellantIcons;
import com.fiskmods.heroes.common.item.weapon.IGun;

/**
 * Flash de cano das armas de fogo. Port fiel de
 * SHRenderHooks.renderFire/renderMuzzleFlash do 1.7.10 (quads cruzados com
 * as duas camadas da textura do propelente, escalas por progresso e por
 * recoil).
 *
 * <p>NOTA (1.21.1): os icones originais eram sub-regioes do atlas de blocos
 * (muzzle do mod) ou do fogo vanilla. Aqui cada camada e uma textura
 * standalone (fiskheroes:muzzle/NOME_layer_0|1, ou minecraft:block/fire_0|1
 * para propelentes sem textura), desenhada translucida. O blend aditivo
 * (770, 32772) e o alphaFunc do original nao tem equivalente direto no
 * RenderType translucido usado; BulletPropellant.setupMuzzleFlash segue
 * stub (os icones sao resolvidos aqui pela textura do propelente).</p>
 */
public final class MuzzleFlash {

   private static final ResourceLocation FIRE_0 = ResourceLocation.fromNamespaceAndPath("minecraft", "block/fire_0");
   private static final ResourceLocation FIRE_1 = ResourceLocation.fromNamespaceAndPath("minecraft", "block/fire_1");

   private MuzzleFlash() {
   }

   /**
    * Fiel: SHRenderHooks.renderMuzzleFlash(ItemStack, progress, scale, c).
    * O transform de cada arma (callback c do original) e aplicado pelo
    * chamador antes desta chamada, dentro do push/pop dele.
    */
   public static void renderMuzzleFlash(PoseStack pose, MultiBufferSource buffers, ItemStack stack, float progress, float scale) {
      if (progress <= 0.0F) {
         return;
      }
      BulletPropellant propellant = BulletPropellant.GUNPOWDER;
      if (stack.getItem() instanceof IGun) {
         Bullet type = IGun.getBulletType(stack);
         if (type != null) {
            propellant = type.getPropellant();
         }
      }
      ResourceLocation tex0 = FIRE_0;
      ResourceLocation tex1 = FIRE_1;
      if (propellant instanceof BulletPropellantIcons icons && icons.getTexture() != null) {
         tex0 = ResourceLocation.fromNamespaceAndPath("fiskheroes", "muzzle/" + icons.getTexture() + "_layer_0");
         tex1 = ResourceLocation.fromNamespaceAndPath("fiskheroes", "muzzle/" + icons.getTexture() + "_layer_1");
      }
      renderMuzzleFlash(pose, buffers, tex0, tex1, propellant.getRecoil(), progress, scale);
   }

   /** Fiel: SHRenderHooks.renderMuzzleFlash(IIcon, IIcon, size, progress, scale). */
   public static void renderMuzzleFlash(PoseStack pose, MultiBufferSource buffers, ResourceLocation tex0, ResourceLocation tex1, float size, float progress, float scale) {
      float f = (float)(1.0 - Math.pow(progress, 5.0));
      float x = scale * Mth.sin((float)Math.PI * f) * 4.0F;
      float y = f * f * f * 10.0F * size;
      renderFire(pose, buffers, tex0, tex1, x, y);
      BuiltinItemRenderer.rotateDeg(pose, -180.0F, 1.0F, 0.0F, 0.0F);
      renderFire(pose, buffers, tex0, tex1, x, 0.5F);
      x = scale * Mth.sin((float)Math.PI * progress) * 2.0F * size;
      y = scale * Mth.sin((float)Math.PI * progress * progress) * 40.0F;
      BuiltinItemRenderer.rotateDeg(pose, 90.0F, 1.0F, 0.0F, 0.0F);
      pose.pushPose();
      BuiltinItemRenderer.rotateDeg(pose, 45.0F, 1.0F, 0.0F, 0.0F);
      renderFire(pose, buffers, tex0, tex1, x, y);
      pose.popPose();
      BuiltinItemRenderer.rotateDeg(pose, 90.0F, 0.0F, 0.0F, 1.0F);
      pose.pushPose();
      BuiltinItemRenderer.rotateDeg(pose, 45.0F, 1.0F, 0.0F, 0.0F);
      renderFire(pose, buffers, tex0, tex1, x, y);
      pose.popPose();
      BuiltinItemRenderer.rotateDeg(pose, 90.0F, 0.0F, 0.0F, 1.0F);
      pose.pushPose();
      BuiltinItemRenderer.rotateDeg(pose, 45.0F, 1.0F, 0.0F, 0.0F);
      renderFire(pose, buffers, tex0, tex1, x, y);
      pose.popPose();
      BuiltinItemRenderer.rotateDeg(pose, 90.0F, 0.0F, 0.0F, 1.0F);
      BuiltinItemRenderer.rotateDeg(pose, 45.0F, 1.0F, 0.0F, 0.0F);
      renderFire(pose, buffers, tex0, tex1, x, y);
   }

   /**
    * Fiel: SHRenderHooks.renderFire(IIcon, IIcon, scale, scaleY) — 8 quads
    * (4 por camada), com rotateX(180) e scale aplicados ao desenho.
    * UVs do atlas viram 0..1 nas texturas standalone.
    */
   /**
    * Fiel: SHRenderHooks.renderFire(float scale, float scaleY) — atlas de
    * blocos com os icones do fogo vanilla (Blocks.field_150480_ab).
    */
   public static void renderFire(PoseStack pose, MultiBufferSource buffers, float scale, float scaleY) {
      renderFire(pose, buffers, FIRE_0, FIRE_1, scale, scaleY);
   }

   public static void renderFire(PoseStack pose, MultiBufferSource buffers, ResourceLocation tex0, ResourceLocation tex1, float scale, float scaleY) {
      VertexConsumer c0 = buffers.getBuffer(RenderType.entityTranslucent(tex0));
      VertexConsumer c1 = buffers.getBuffer(RenderType.entityTranslucent(tex1));
      pose.pushPose();
      BuiltinItemRenderer.rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
      pose.scale(scale, scale, scale);
      float sy = scaleY;
      // camada 0 (raios 0.2 e 0.3 nos eixos)
      quad(c0, pose, -0.3F, sy, 0.5F, 0.0F, 0.0F, 0.2F, 0.0F, 0.5F, 1.0F, 1.0F, 0.2F, 0.0F, -0.5F, 1.0F, 0.0F, -0.3F, sy, -0.5F, 1.0F, 0.0F);
      quad(c0, pose, 0.3F, sy, -0.5F, 0.0F, 0.0F, -0.2F, 0.0F, -0.5F, 0.0F, 1.0F, -0.2F, 0.0F, 0.5F, 1.0F, 1.0F, 0.3F, sy, 0.5F, 1.0F, 0.0F);
      // camada 1 (idem, eixos trocados)
      quad(c1, pose, 0.5F, sy, 0.3F, 0.0F, 0.0F, 0.5F, 0.0F, -0.2F, 0.0F, 1.0F, -0.5F, 0.0F, -0.2F, 1.0F, 1.0F, -0.5F, sy, 0.3F, 1.0F, 0.0F);
      quad(c1, pose, -0.5F, sy, -0.3F, 0.0F, 0.0F, -0.5F, 0.0F, 0.2F, 0.0F, 1.0F, 0.5F, 0.0F, 0.2F, 1.0F, 1.0F, 0.5F, sy, -0.3F, 1.0F, 0.0F);
      // camada 1 (raios 0.5 e 0.4, UV invertido como no original)
      quad(c1, pose, -0.4F, sy, -0.5F, 1.0F, 0.0F, -0.5F, 0.0F, -0.5F, 1.0F, 1.0F, -0.5F, 0.0F, 0.5F, 0.0F, 1.0F, -0.4F, sy, 0.5F, 0.0F, 0.0F);
      quad(c1, pose, 0.4F, sy, 0.5F, 1.0F, 0.0F, 0.5F, 0.0F, 0.5F, 1.0F, 1.0F, 0.5F, 0.0F, -0.5F, 0.0F, 1.0F, 0.4F, sy, -0.5F, 0.0F, 0.0F);
      // camada 0 (raios 0.5 e 0.4, UV invertido)
      quad(c0, pose, -0.5F, sy, 0.4F, 1.0F, 0.0F, -0.5F, 0.0F, 0.5F, 1.0F, 1.0F, 0.5F, 0.0F, 0.5F, 0.0F, 1.0F, 0.5F, sy, 0.4F, 0.0F, 0.0F);
      quad(c0, pose, 0.5F, sy, -0.4F, 1.0F, 0.0F, 0.5F, 0.0F, -0.5F, 1.0F, 1.0F, -0.5F, 0.0F, -0.5F, 0.0F, 1.0F, -0.5F, sy, -0.4F, 0.0F, 0.0F);
      pose.popPose();
   }

   /** Um quad do flash: 4 vertices (x, y, z, u, v) na cor (1, 1, 1, 0.7) com light cheio. */
   private static void quad(VertexConsumer consumer, PoseStack pose,
                            float x1, float y1, float z1, float u1, float v1,
                            float x2, float y2, float z2, float u2, float v2,
                            float x3, float y3, float z3, float u3, float v3,
                            float x4, float y4, float z4, float u4, float v4) {
      var normal = pose.last();
      consumer.addVertex(pose.last(), x1, y1, z1).setColor(1.0F, 1.0F, 1.0F, 0.7F).setUv(u1, v1).setNormal(normal, 0.0F, 1.0F, 0.0F).setLight(15728880).setOverlay(0);
      consumer.addVertex(pose.last(), x2, y2, z2).setColor(1.0F, 1.0F, 1.0F, 0.7F).setUv(u2, v2).setNormal(normal, 0.0F, 1.0F, 0.0F).setLight(15728880).setOverlay(0);
      consumer.addVertex(pose.last(), x3, y3, z3).setColor(1.0F, 1.0F, 1.0F, 0.7F).setUv(u3, v3).setNormal(normal, 0.0F, 1.0F, 0.0F).setLight(15728880).setOverlay(0);
      consumer.addVertex(pose.last(), x4, y4, z4).setColor(1.0F, 1.0F, 1.0F, 0.7F).setUv(u4, v4).setNormal(normal, 0.0F, 1.0F, 0.0F).setLight(15728880).setOverlay(0);
   }
}
