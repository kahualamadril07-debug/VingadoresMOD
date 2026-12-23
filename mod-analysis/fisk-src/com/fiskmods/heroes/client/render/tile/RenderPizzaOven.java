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
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class RenderPizzaOven extends TileEntitySpecialRenderer {
   private final ResourceLocation texture = new ResourceLocation("fiskheroes", "textures/models/tiles/mini_pizza.png");
   private ModelMiniPizza modelCooked = new ModelMiniPizza(0, 0);
   private ModelMiniPizza modelRaw = new ModelMiniPizza(10, 0);
   private RenderBlocks renderBlocks;

   public RenderPizzaOven() {
   }

   public void render(TileEntityPizzaOven tile, double x, double y, double z, float partialTicks) {
      ItemStack input = tile.func_70301_a(0);
      if (input != null) {
         int metadata = 0;
         float f = 0.0F;
         if (tile.cookTime > 0 && tile.cookTime <= 400) {
            f = FiskMath.curve((tile.cookTime - 1 + partialTicks) / 400.0F);
         }

         if (tile.func_145831_w() != null) {
            metadata = tile.func_145832_p();
         }

         GL11.glPushMatrix();
         GL11.glTranslatef((float)x + 0.5F, (float)y, (float)z + 0.5F);
         GL11.glScalef(1.0F, -1.0F, -1.0F);
         GL11.glRotatef(metadata * 90, 0.0F, 1.0F, 0.0F);
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, -0.375F, 0.0F);
         GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
         if (input.func_77973_b() == Items.field_151044_h) {
            float scale = 0.75F;
            GL11.glPushMatrix();
            GL11.glScalef(scale, scale, scale);
            GL11.glTranslatef(-0.5F, -0.5F, 0.0625F / scale);
            this.renderItem(input);
            GL11.glPopMatrix();
         } else if (input.func_77973_b() == ModItems.pizzaBottom) {
            float[][][] offsets = new float[TileEntityPizzaOven.INGREDIENTS.length][TileEntityPizzaOven.INGREDIENTS.length][2];

            for (int i = 1; i < offsets.length; i++) {
               Vec3 v = Vec3.func_72443_a(0.0, 0.0, 0.6875);
               float f1 = (float)Math.toRadians(360.0F / (i + 1));
               v.func_72442_b(f1 / 3.0F);

               for (int j = 0; j <= i; j++) {
                  offsets[i][j][0] = (float)v.field_72450_a;
                  offsets[i][j][1] = (float)v.field_72449_c;
                  v.func_72442_b(f1);
               }
            }

            float scale = 0.25F;
            GL11.glScalef(scale, scale, scale);
            GL11.glTranslatef(-0.5F, -0.5F, f * 0.0625F);
            int i = -1;

            for (int slot : TileEntityPizzaOven.INGREDIENTS) {
               if (tile.func_70301_a(slot) != null) {
                  i++;
               }
            }

            if (i >= 0) {
               for (int j = 0; j < TileEntityPizzaOven.INGREDIENTS.length; j++) {
                  ItemStack stack = tile.func_70301_a(TileEntityPizzaOven.INGREDIENTS[j]);
                  if (stack != null) {
                     GL11.glPushMatrix();
                     GL11.glTranslatef(offsets[i][j][0], offsets[i][j][1], 0.0F);
                     if (stack.func_77973_b() == ModItems.captainAmericasShield) {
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
         this.func_147499_a(this.texture);
         if (input.func_77973_b() == Item.func_150898_a(ModBlocks.pizza)) {
            this.modelCooked.render(0.0625F);
         } else if (input.func_77973_b() == ModItems.pizzaBottom) {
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
      Tessellator tessellator = Tessellator.field_78398_a;
      int passes = stack.func_77973_b().func_77623_v() ? stack.func_77973_b().getRenderPasses(stack.func_77960_j()) : 1;
      this.func_147499_a(stack.func_94608_d() == 1 ? TextureMap.field_110576_c : TextureMap.field_110575_b);
      TextureUtil.func_152777_a(false, false, 1.0F);
      GL11.glEnable(32826);

      for (int pass = 0; pass < passes; pass++) {
         IIcon icon = stack.func_77973_b().getIcon(stack, pass);
         if (icon == null) {
            icon = ((TextureMap)Minecraft.func_71410_x().func_110434_K().func_110581_b(TextureMap.field_110576_c)).func_110572_b("missingno");
         }

         SHRenderHelper.applyColorFromItemStack(stack, pass);
         ItemRenderer.func_78439_a(
            tessellator, icon.func_94212_f(), icon.func_94206_g(), icon.func_94209_e(), icon.func_94210_h(), icon.func_94211_a(), icon.func_94216_b(), 0.0625F
         );
      }

      GL11.glDisable(32826);
      TextureUtil.func_147945_b();
   }

   public void func_147496_a(World world) {
      this.renderBlocks = new RenderBlocks(world);
   }

   public void func_147500_a(TileEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityPizzaOven)tile, x, y, z, partialTicks);
   }
}
