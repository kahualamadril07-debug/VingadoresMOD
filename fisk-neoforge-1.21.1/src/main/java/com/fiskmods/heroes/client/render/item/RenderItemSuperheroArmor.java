package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemSuperheroArmor (1.7.10): no inventario, a peca de
 * armadura de heroi ainda nao desbloqueada (modo survival) e desenhada em
 * cinza (0.35) com o cadeado dos widgets por cima. Nos demais casos e
 * contextos o Forge desenhava o sprite normal (fallback aqui).
 */
public enum RenderItemSuperheroArmor {
   INSTANCE;

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Minecraft mc = Minecraft.getInstance();
            HeroIteration iter = ItemHeroArmor.get(stack);
            boolean locked = kind(context) == Ctx.GUI
               && iter != null
               && ItemHeroArmor.isSurvival(stack)
               && mc.player != null
               && !FabricatorData.get(mc.player).isUnlocked(iter.hero);
            if (!locked) {
               renderSpriteFallback(stack, context, pose, buffers, light, overlay);
               return;
            }
            pose.pushPose();
            guiSetup(pose);
            float gs = 0.35F;
            VertexConsumer sprite = modelTexture(buffers, itemTexture(stack));
            drawTexturedQuad(pose, sprite, light, overlay, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 0.0F, 0.0F, 1.0F, 1.0F, gs, gs, gs, 1.0F);
            // cadeado: widgets UV (36, 42) 7x7 em (9, 0), cor (1, 0.75, 0.4)
            VertexConsumer widgets = modelTexture(buffers, HudElement.WIDGETS);
            float f = 1.0F / 256.0F;
            drawTexturedQuad(pose, widgets, light, overlay, 9.0F, 0.0F, 0.5F, 7.0F, 7.0F, 36.0F * f, 42.0F * f, 43.0F * f, 49.0F * f, 1.0F, 0.75F, 0.4F, 1.0F);
            pose.popPose();
         }
      };
   }
}
