package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.model.item.ModelFlashRing;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.ItemFlashRing;
import com.fiskmods.heroes.util.SHEnumHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemFlashRing implements IItemRenderer {
   INSTANCE;

   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/the_flash_ring.png");
   private static final ModelFlashRing MODEL = new ModelFlashRing();
   private static final Minecraft mc = Minecraft.getMinecraft();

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
      MODEL.lightningBolt1.showModel = iter == null;
      if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
         GL11.glTranslatef(0.7F, 0.4F, 0.2F);
         GL11.glRotatef(-5.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(210.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(70.0F * Mth.sin(Math.max(mc.thePlayer.rotationPitch / 90.0F, 0.0F)), -1.0F, 1.0F, 1.0F);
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
               RenderItem.getInstance().renderItemIntoGUI(mc.fontRendererObj, mc.getTextureManager(), item, -8, -8);
            } else {
               IIcon icon = item.getIconIndex();
               ResourceLocation location = mc.getTextureManager().getResourceLocation(item.getItemSpriteNumber());
               mc.getTextureManager().bindTexture(location);
               if (icon == null) {
                  icon = ((TextureMap)mc.getTextureManager().getTexture(location)).getAtlasSprite("missingno");
               }

               float scale = 0.1875F;
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glScalef(scale, scale, scale);
               GL11.glTranslatef(-0.5F, -0.5F, 0.0F);
               ItemRenderer.renderItemIn2D(
                  Tessellator.instance,
                  icon.getMaxU(),
                  icon.getMinV(),
                  icon.getMinU(),
                  icon.getMaxV(),
                  icon.getIconWidth(),
                  icon.getIconHeight(),
                  0.0625F
               );
            }
         }
      }

      GL11.glPopMatrix();
   }

   public static void render() {
      mc.getTextureManager().bindTexture(TEXTURE);
      MODEL.render();
   }
}
