package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.BlockStack;
import com.fiskmods.heroes.common.item.ItemDisplayCase;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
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
      Map<List<AxisAlignedBB>, BlockStack> map = casing.getBounds(0);
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      boolean flag = false;

      for (int i = 0; i < 2; i++) {
         for (Entry<List<AxisAlignedBB>, BlockStack> e : map.entrySet()) {
            BlockStack stack = e.getValue();
            if (stack != null && stack.block.func_149688_o() != Material.field_151579_a && stack.block.canRenderInPass(i)) {
               int color = stack.block.func_149741_i(stack.metadata);
               if (renderBlocks.field_147844_c) {
                  tessellator.func_78378_d(color);
                  flag = true;
               } else if (flag) {
                  tessellator.func_78378_d(-1);
               }

               for (AxisAlignedBB aabb : e.getKey()) {
                  boolean flag1 = false;
                  if (aabb.field_72338_b - 1.0 >= 0.0) {
                     aabb.field_72338_b--;
                     aabb.field_72337_e--;
                     Tessellator.field_78398_a.func_78372_c(0.0F, 1.0F, 0.0F);
                     flag1 = true;
                  }

                  renderBlocks.func_147782_a(
                     aabb.field_72340_a, aabb.field_72338_b, aabb.field_72339_c, aabb.field_72336_d, aabb.field_72337_e, aabb.field_72334_f
                  );
                  SHRenderHooks.renderBlock(stack.block, stack.block.func_149691_a(1, stack.metadata), renderBlocks);
                  if (flag1) {
                     Tessellator.field_78398_a.func_78372_c(0.0F, -1.0F, 0.0F);
                  }
               }
            }
         }
      }

      Minecraft.func_71410_x().func_110434_K().func_110577_a(TextureMap.field_110575_b);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glDisable(3008);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      tessellator.func_78381_a();
      GL11.glTranslatef(0.5F, 0.5F, 0.5F);
      GL11.glDisable(3042);
      GL11.glEnable(3008);
   }
}
