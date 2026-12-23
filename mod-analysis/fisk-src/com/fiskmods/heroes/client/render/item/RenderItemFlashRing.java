package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.model.item.ModelFlashRing;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.ItemFlashRing;
import com.fiskmods.heroes.util.SHEnumHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemFlashRing implements IItemRenderer {
   INSTANCE;

   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/the_flash_ring.png");
   private static final ModelFlashRing MODEL = new ModelFlashRing();
   private static final Minecraft mc = Minecraft.func_71410_x();

   RenderItemFlashRing() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      HeroIteration iter = ItemFlashRing.getContainedHero(stack);
      GL11.glPushMatrix();
      MODEL.lightningBolt1.field_78806_j = iter == null;
      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         GL11.glTranslatef(0.7F, 0.4F, 0.2F);
         GL11.glRotatef(-5.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(210.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(70.0F * MathHelper.func_76126_a(Math.max(mc.field_71439_g.field_70125_A / 90.0F, 0.0F)), -1.0F, 1.0F, 1.0F);
         float scale = 0.75F;
         GL11.glScalef(scale, scale, scale);
         render();
      } else if (type == ItemRenderType.EQUIPPED) {
         GL11.glRotatef(15.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-79.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-105.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.2125F, -0.185F, 0.325F);
         float scale = 0.4F;
         GL11.glScalef(scale, scale, scale);
         render();
      } else if (type == ItemRenderType.INVENTORY) {
         GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(40.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.0F, 0.4F, 0.0F);
         float scale = 2.75F;
         GL11.glScalef(scale, -scale, -scale);
         render();
      } else if (type == ItemRenderType.ENTITY) {
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, 0.2F, 0.0F);
         float scale = 1.0F;
         GL11.glScalef(scale, -scale, -scale);
         render();
      } else if (type == SHEnumHelper.EQUIPPED_SUIT) {
         render();
      }

      if (iter != null) {
         GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, 0.0F, -0.0625F);
         ItemStack item = iter.createArmor(iter.hero.getCorePieceOfSet());
         if (item != null) {
            if (type == ItemRenderType.INVENTORY) {
               float scale = 0.01171875F;
               GL11.glScalef(-scale, -scale, scale);
               RenderItem.getInstance().func_77015_a(mc.field_71466_p, mc.func_110434_K(), item, -8, -8);
            } else {
               IIcon icon = item.func_77954_c();
               ResourceLocation location = mc.func_110434_K().func_130087_a(item.func_94608_d());
               mc.func_110434_K().func_110577_a(location);
               if (icon == null) {
                  icon = ((TextureMap)mc.func_110434_K().func_110581_b(location)).func_110572_b("missingno");
               }

               float scale = 0.1875F;
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glScalef(scale, scale, scale);
               GL11.glTranslatef(-0.5F, -0.5F, 0.0F);
               ItemRenderer.func_78439_a(
                  Tessellator.field_78398_a,
                  icon.func_94212_f(),
                  icon.func_94206_g(),
                  icon.func_94209_e(),
                  icon.func_94210_h(),
                  icon.func_94211_a(),
                  icon.func_94216_b(),
                  0.0625F
               );
            }
         }
      }

      GL11.glPopMatrix();
   }

   public static void render() {
      mc.func_110434_K().func_110577_a(TEXTURE);
      MODEL.render();
   }
}
