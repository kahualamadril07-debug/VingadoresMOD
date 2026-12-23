package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.world.ModDimensions;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.TextureMap;
import net.minecraft.world.level.block.Blocks;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererTorch extends ArrowRenderer {
   private final Block blockType;

   public ArrowRendererTorch(Block block) {
      this.blockType = block;
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      MODEL.arrowHeadBase.showModel = false;
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      MODEL.arrowHeadBase.showModel = true;
      float f = 0.6F;
      GL11.glScalef(f, f, f);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, 1.0F, 0.0F);
      mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      GL11.glEnable(3042);
      GL11.glEnable(2884);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glDepthMask(false);
      RenderBlocks.getInstance()
         .renderBlockAsItem(
            this.blockType == Blocks.torch && arrow.dimension == ModDimensions.MOON_ID ? ModBlocks.torchUnlit : this.blockType, 1, 1.0F
         );
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
   }
}
