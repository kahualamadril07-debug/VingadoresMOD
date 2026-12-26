package com.fiskmods.heroes.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de RenderItemDisplayHologram (1.7.10): o suporte holografico
 * como item, desenhando o bloco com escala 4/3. No original o desenho era
 * via RenderBlocks; no 1.21.1 usa-se renderSingleBlock do dispatcher de
 * blocos.
 */
public enum RenderItemDisplayHologram {
   INSTANCE;

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            pose.pushPose();
            Ctx kind = kind(context);
            if (kind == Ctx.GUI) {
               guiSetup(pose);
               blockGuiHelper(pose);
               pose.translate(0.0F, 0.375F, 0.0F);
               pose.translate(0.0F, -0.5F, 0.0F);
               pose.scale(1.3333334F, 1.3333334F, 1.3333334F);
               pose.translate(0.0F, 0.5F, 0.0F);
            } else {
               compensateHalf(pose);
               if (kind == Ctx.FIRST_PERSON || kind == Ctx.THIRD_PERSON) {
                  pose.translate(0.5F, 0.875F, 0.5F);
               } else {
                  pose.translate(0.0F, 0.375F, 0.0F);
               }
               pose.translate(0.0F, -0.5F, 0.0F);
               pose.scale(1.3333334F, 1.3333334F, 1.3333334F);
               pose.translate(0.0F, 0.5F, 0.0F);
            }
            Block block = stack.getItem() instanceof BlockItem bi ? bi.getBlock() : null;
            if (block != null) {
               BlockState state = block.defaultBlockState();
               Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, buffers, light, overlay);
            }
            pose.popPose();
         }
      };
   }
}
