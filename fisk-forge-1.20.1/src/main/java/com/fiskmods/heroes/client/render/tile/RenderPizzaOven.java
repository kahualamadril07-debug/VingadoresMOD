package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.client.model.tile.ModelMiniPizza;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemCapsShield;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaOven;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ItemRenderer;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.TextureMap;
import com.fiskmods.heroes.client.compat.TextureUtil;
import com.fiskmods.heroes.client.compat.TileEntitySpecialRenderer;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderPizzaOven extends TileEntitySpecialRenderer {
   private final ResourceLocation texture = new ResourceLocation("fiskheroes", "textures/models/tiles/mini_pizza.png");
   private ModelMiniPizza modelCooked = new ModelMiniPizza(0, 0);
   private ModelMiniPizza modelRaw = new ModelMiniPizza(10, 0);
   private RenderBlocks renderBlocks;

   public RenderPizzaOven() {
   }

   public void render(TileEntityPizzaOven tile, double x, double y, double z, float partialTicks) {
      ItemStack input = tile.getStackInSlot(0);
      if (input != null) {
         int metadata = 0;
         float f = 0.0F;
         if (tile.cookTime > 0 && tile.cookTime <= 400) {
            f = FiskMath.curve((tile.cookTime - 1 + partialTicks) / 400.0F);
         }

         if (tile.getWorld() != null) {
            metadata = tile.getBlockMetadata();
         }

         GL11.glPushMatrix();
         GL11.glTranslatef((float)x + 0.5F, (float)y, (float)z + 0.5F);
         GL11.glScalef(1.0F, -1.0F, -1.0F);
         GL11.glRotatef(metadata * 90, 0.0F, 1.0F, 0.0F);
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, -0.375F, 0.0F);
         GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
         if (input.getItem() == Items.coal) {
            float scale = 0.75F;
            GL11.glPushMatrix();
            GL11.glScalef(scale, scale, scale);
            GL11.glTranslatef(-0.5F, -0.5F, 0.0625F / scale);
            this.renderItem(input);
            GL11.glPopMatrix();
         } else if (input.getItem() == ModItems.pizzaBottom) {
            float[][][] offsets = new float[TileEntityPizzaOven.INGREDIENTS.length][TileEntityPizzaOven.INGREDIENTS.length][2];

            for (int i = 1; i < offsets.length; i++) {
               Vec3 v = Vec3.createVectorHelper(0.0, 0.0, 0.6875);
               float f1 = (float)Math.toRadians(360.0F / (i + 1));
               v.rotateAroundY(f1 / 3.0F);

               for (int j = 0; j <= i; j++) {
                  offsets[i][j][0] = (float)v.xCoord;
                  offsets[i][j][1] = (float)v.zCoord;
                  v.rotateAroundY(f1);
               }
            }

            float scale = 0.25F;
            GL11.glScalef(scale, scale, scale);
            GL11.glTranslatef(-0.5F, -0.5F, f * 0.0625F);
            int i = -1;

            for (int slot : TileEntityPizzaOven.INGREDIENTS) {
               if (tile.getStackInSlot(slot) != null) {
                  i++;
               }
            }

            if (i >= 0) {
               for (int j = 0; j < TileEntityPizzaOven.INGREDIENTS.length; j++) {
                  ItemStack stack = tile.getStackInSlot(TileEntityPizzaOven.INGREDIENTS[j]);
                  if (stack != null) {
                     GL11.glPushMatrix();
                     GL11.glTranslatef(offsets[i][j][0], offsets[i][j][1], 0.0F);
                     if (stack.getItem() == ModItems.captainAmericasShield) {
                        GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                        GL11.glTranslatef(0.5F, 0.0415F * f - 0.02F, -0.5F);
                        RenderItemCapsShield.render(stack, TexturePair.of(RenderItemCapsShield.TEXTURE), false);
                     } else {
                        this.renderItem(stack);
                     }

                     GL11.glPopMatrix();
                  }
               }
            }
         }

         GL11.glPopMatrix();
         GL11.glScalef(-1.0F, -1.0F, 1.0F);
         this.bindTexture(this.texture);
         if (input.getItem() == Item.getItemFromBlock(ModBlocks.pizza)) {
            this.modelCooked.render(0.0625F);
         } else if (input.getItem() == ModItems.pizzaBottom) {
            this.modelRaw.render(0.0625F);
            if (f > 0.0F) {
               GL11.glDepthMask(false);
               GL11.glEnable(3042);
               GL11.glDepthFunc(514);
               GL11.glAlphaFunc(516, 0.003921569F);
               GL11.glBlendFunc(770, 771);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
               this.modelCooked.render(0.0625F);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glAlphaFunc(516, 0.1F);
               GL11.glDepthFunc(515);
               GL11.glDisable(3042);
               GL11.glDepthMask(true);
            }
         }

         GL11.glPopMatrix();
      }
   }

   private void renderItem(ItemStack stack) {
      Tessellator tessellator = Tessellator.instance;
      int passes = stack.getItem().requiresMultipleRenderPasses() ? stack.getItem().getRenderPasses(stack.getMetadata()) : 1;
      this.bindTexture(stack.getItemSpriteNumber() == 1 ? TextureMap.locationItemsTexture : TextureMap.locationBlocksTexture);
      TextureUtil.func_152777_a(false, false, 1.0F);
      GL11.glEnable(32826);

      for (int pass = 0; pass < passes; pass++) {
         IIcon icon = stack.getItem().getIcon(stack, pass);
         if (icon == null) {
            icon = ((TextureMap)Minecraft.getMinecraft().getTextureManager().getTexture(TextureMap.locationItemsTexture)).getAtlasSprite("missingno");
         }

         SHRenderHelper.applyColorFromItemStack(stack, pass);
         ItemRenderer.renderItemIn2D(
            tessellator, icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(), icon.getIconWidth(), icon.getIconHeight(), 0.0625F
         );
      }

      GL11.glDisable(32826);
      TextureUtil.func_147945_b();
   }

   public void onWorldChange(Level world) {
      this.renderBlocks = new RenderBlocks(world);
   }

   public void renderTileEntityAt(BlockEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityPizzaOven)tile, x, y, z, partialTicks);
   }
}
