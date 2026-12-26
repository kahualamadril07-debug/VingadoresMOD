package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelCompoundBow;
import com.fiskmods.heroes.client.render.arrow.ArrowRenderer;
import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.client.render.item.LiveryItemRenderer;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.BufferUploader;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.entity.EntityType;

/**
 * Port fiel de RenderItemCompoundBow (1.7.10): o arco composto so desenhado
 * nas maos (EQUIPPED e EQUIPPED_FIRST_PERSON), com drawback curvando os
 * arcos, cabos pretos e a flecha truque sendo sacada.
 *
 * <p>NOTA: o estado quebrado do arco (ItemCompoundBow.isBroken) nao existe
 * no port — os cabos sao sempre desenhados. A flecha sacada usa a entidade
 * dummy do tipo registrado em SHEntities.ARROW_TYPES.</p>
 */
public enum RenderItemCompoundBow {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/compound_bow.png");
   private static final ModelCompoundBow MODEL = new ModelCompoundBow(ModelCompoundBow.createBodyLayer().bakeRoot());

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Ctx kind = kind(context);
            if (kind != Ctx.FIRST_PERSON && kind != Ctx.THIRD_PERSON) {
               renderSpriteFallback(stack, context, pose, buffers, light, overlay);
               return;
            }
            Player player = null;
            float drawback = 0.0F;
            float horizontal = 0.0F;
            var entity = holder();
            if (entity != null) {
               if (entity instanceof Player p) {
                  player = p;
                  if (p.isUsingItem()) {
                     int elapsed = p.getUseItemRemainingTicks();
                     float partial = BuiltinItemRenderer.partialTick();
                     drawback = Math.min((elapsed + partial) / (float)ArmorAttribute.BOW_DRAWBACK.get(p, 30.0F), 1.0F);
                  }
               }
               horizontal = Vars.HORIZONTAL_BOW_TIMER.interpolate(entity);
            }
            drawback = Mth.sin(drawback * 1.5F) / 1.5F;
            float arches = drawback;
            float[] wheel1 = new float[]{0.0F, 0.15F, 0.17F};
            float[] end1 = new float[]{0.0F, 0.91F - 0.55F * arches, 0.625F + Mth.sin(1.075F + arches) - 0.9F};
            float[] wheel2 = new float[]{0.0F, -1.63125F, 0.05F};
            float[] end2 = new float[]{0.0F, -2.3F + 0.55F * arches, 0.625F + Mth.sin(1.075F + arches) - 0.9F};

            pose.pushPose();
            if (kind == Ctx.FIRST_PERSON) {
               compensateHalf(pose);
               pose.translate(0.75F, 0.5F, 0.0F);
               rotateDeg(pose, -5.0F, 1.0F, 0.0F, 0.0F);
               rotateDeg(pose, 230.0F, 0.0F, 0.0F, 1.0F);
               rotateDeg(pose, 100.0F, 0.0F, 1.0F, 0.0F);
               rotateDeg(pose, -5.0F, 1.0F, 0.0F, 0.0F);
               pose.scale(0.375F, 0.375F, 0.375F);
               if (horizontal > 0.0F) {
                  pose.translate(-0.2F * horizontal, -0.4F * horizontal, -0.1F * horizontal);
                  rotateDeg(pose, 70.0F * horizontal, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, -10.0F * horizontal, 0.0F, 1.0F, 0.0F);
                  if (player != null && player.isUsingItem()) {
                     pose.translate(0.2F * horizontal, 0.3F * horizontal, -0.2F * horizontal);
                     rotateDeg(pose, 20.0F * horizontal, 0.0F, 0.0F, 1.0F);
                     rotateDeg(pose, -10.0F * horizontal, 1.0F, 0.0F, 0.0F);
                  }
               }
            } else {
               compensateHalf(pose);
               rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
               rotateDeg(pose, 140.0F, 1.0F, 0.0F, 0.0F);
               pose.translate(-0.035F, 0.4F, -0.68F);
               rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
               pose.scale(-0.4F, -0.4F, -0.4F);
               if (horizontal > 0.0F) {
                  pose.translate(-0.3F * horizontal, -0.1F * horizontal, 0.0F);
                  rotateDeg(pose, 50.0F * horizontal, 0.0F, 0.0F, 1.0F);
               }
            }
            drawCables(pose, drawback, wheel1, end1, wheel2, end2);
            renderBow(pose, buffers, light, overlay, stack, entity, arches);
            renderArrow(pose, buffers, light, player, drawback, end1, end2);
            pose.popPose();
         }
      };
   }

   public static void renderBow(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity, float arches) {
      MODEL.archBottom1.xRot = 0.1308997F - arches;
      MODEL.archTop1.xRot = 0.18151425F - arches;
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, LiveryItemRenderer.COMPOUND_BOW, TEXTURE,
         (consumer, l) -> MODEL.render(pose, consumer, l, overlay, -1));
   }

   public static void renderArrow(PoseStack pose, MultiBufferSource buffers, int light, Player player, float drawback, float[] end1, float[] end2) {
      if (player != null && player.isUsingItem()) {
         BuiltinItemRenderer.rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
         BuiltinItemRenderer.rotateDeg(pose, 90.0F, 0.0F, 0.0F, 1.0F);
         pose.translate((end1[1] + end2[1]) / 2.0F - 0.15F, (end1[2] + end2[2]) / 2.0F + drawback * 1.3F, 0.0F);
         pose.scale(2.3F, 2.3F, 2.3F);
         pose.translate(0.0F, -0.5625F, 0.0F);
         ArrowType type = QuiverHelper.getArrowTypeToFire(player);
         if (type != null) {
            DeferredHolder<EntityType<?>, EntityType<?>> holder = SHEntities.ARROW_TYPES.get(type);
            var mc = Minecraft.getInstance();
            if (holder != null && mc.level != null) {
               EntityTrickArrow arrow = (EntityTrickArrow)holder.get().create(mc.level);
               if (arrow != null) {
                  ItemStack stack = Vars.CURRENT_ARROW.get(player);
                  if (stack != null) {
                     arrow.setArrowItem(stack);
                  }
                  ArrowRenderer.get(type).render(arrow, pose, buffers, light, BuiltinItemRenderer.partialTick(), false);
               }
            }
         }
      }
   }

   /** Fiel: drawCables — linhas pretas wheel->end e end1->meio->end2 (desenho imediato). */
   public static void drawCables(PoseStack pose, float drawback, float[] wheel1, float[] end1, float[] wheel2, float[] end2) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
      var matrix = pose.last().pose();
      float midY = (end1[1] + end2[1]) / 2.0F - 0.15F;
      float midZ = (end1[2] + end2[2]) / 2.0F + drawback * 1.3F;
      buffer.addVertex(matrix, wheel1[0], wheel1[1], wheel1[2]).setColor(0.0F, 0.0F, 0.0F, 1.0F);
      buffer.addVertex(matrix, end1[0], end1[1], end1[2]).setColor(0.0F, 0.0F, 0.0F, 1.0F);
      buffer.addVertex(matrix, wheel2[0], wheel2[1], wheel2[2]).setColor(0.0F, 0.0F, 0.0F, 1.0F);
      buffer.addVertex(matrix, end2[0], end2[1], end2[2]).setColor(0.0F, 0.0F, 0.0F, 1.0F);
      buffer.addVertex(matrix, end1[0], end1[1], end1[2]).setColor(0.0F, 0.0F, 0.0F, 1.0F);
      buffer.addVertex(matrix, (end1[0] + end2[0]) / 2.0F, midY, midZ).setColor(0.0F, 0.0F, 0.0F, 1.0F);
      buffer.addVertex(matrix, (end1[0] + end2[0]) / 2.0F, midY, midZ).setColor(0.0F, 0.0F, 0.0F, 1.0F);
      buffer.addVertex(matrix, end2[0], end2[1], end2[2]).setColor(0.0F, 0.0F, 0.0F, 1.0F);
      BufferUploader.drawWithShader(buffer.build());
   }
}
