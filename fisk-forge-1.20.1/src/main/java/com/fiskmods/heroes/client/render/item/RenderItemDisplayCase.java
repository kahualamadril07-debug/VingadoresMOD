package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.BlockStack;
import com.fiskmods.heroes.common.item.ItemDisplayCase;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.level.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemDisplayCase implements IItemRenderer {
   INSTANCE;

   RenderItemDisplayCase() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return true;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      float scale = 0.6F;
      if (type != ItemRenderType.ENTITY && type != ItemRenderType.INVENTORY) {
         GL11.glScalef(scale, scale, scale);
         if (type == ItemRenderType.EQUIPPED) {
            GL11.glTranslatef(1.0F, 0.5F, 1.0F);
         } else {
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
         }
      } else {
         if (type == ItemRenderType.ENTITY) {
            scale *= 0.5F;
         }

         GL11.glScalef(scale, scale, scale);
         GL11.glTranslatef(0.0F, -0.5F, 0.0F);
      }

      this.render(item);
   }

   public void render(ItemStack item) {
      ItemDisplayCase.DisplayCase casing = ItemDisplayCase.getCasing(item);
      RenderBlocks renderBlocks = RenderBlocks.getInstance();
      Map<List<AABB>, BlockStack> map = casing.getBounds(0);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      boolean flag = false;

      for (int i = 0; i < 2; i++) {
         for (Entry<List<AABB>, BlockStack> e : map.entrySet()) {
            BlockStack stack = e.getValue();
            if (stack != null && stack.block.getMaterial() != Material.air && stack.block.canRenderInPass(i)) {
               int color = stack.block.getRenderColor(stack.metadata);
               if (renderBlocks.useInventoryTint) {
                  tessellator.setColorOpaque_I(color);
                  flag = true;
               } else if (flag) {
                  tessellator.setColorOpaque_I(-1);
               }

               for (AABB aabb : e.getKey()) {
                  boolean flag1 = false;
                  if (aabb.minY - 1.0 >= 0.0) {
                     aabb.minY--;
                     aabb.maxY--;
                     Tessellator.instance.addTranslation(0.0F, 1.0F, 0.0F);
                     flag1 = true;
                  }

                  renderBlocks.setRenderBounds(
                     aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ
                  );
                  SHRenderHooks.renderBlock(stack.block, stack.block.getIcon(1, stack.metadata), renderBlocks);
                  if (flag1) {
                     Tessellator.instance.addTranslation(0.0F, -1.0F, 0.0F);
                  }
               }
            }
         }
      }

      Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glDisable(3008);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      tessellator.draw();
      GL11.glTranslatef(0.5F, 0.5F, 0.5F);
      GL11.glDisable(3042);
      GL11.glEnable(3008);
   }
}
