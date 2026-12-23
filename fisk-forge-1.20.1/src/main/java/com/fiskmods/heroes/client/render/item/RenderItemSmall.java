package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemSmall implements IItemRenderer {
   DRIVE(0.75F, -0.5F, 0.0F, 0.0F, t -> t == ItemRenderType.EQUIPPED, t -> GL11.glTranslatef(0.5F, 0.5F, 0.5F)),
   BULLET(
      0.5F,
      -1.0F,
      0.0F,
      0.0F,
      t -> t == ItemRenderType.EQUIPPED || t == ItemRenderType.EQUIPPED_FIRST_PERSON,
      t -> GL11.glTranslatef(0.5F, t == ItemRenderType.EQUIPPED ? 0.5F : 0.75F, 0.5F)
   );

   private final Minecraft mc = Minecraft.getMinecraft();
   private final RenderItem renderItem = RenderItem.getInstance();
   private final float scale;
   private final float[] offsets;
   private final Predicate<ItemRenderType> predicate;
   private final Consumer<ItemRenderType> preRender;

   RenderItemSmall(float s, float x, float y, float z, Predicate<ItemRenderType> pred, Consumer<ItemRenderType> pre) {
      this.scale = s;
      this.offsets = new float[]{x - 0.9375F, y - 0.0625F, z};
      this.predicate = pred;
      this.preRender = pre;
   }

   public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
      return this.predicate.test(type);
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
      return helper == ItemRendererHelper.EQUIPPED_BLOCK;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      LivingEntity entity = (LivingEntity)data[1];
      this.preRender.accept(type);
      if (stack.getItem().requiresMultipleRenderPasses()) {
         int passes = stack.getItem().getRenderPasses(stack.getMetadata());

         for (int pass = 0; pass < passes; pass++) {
            SHRenderHelper.applyColorFromItemStack(stack, pass);
            this.render(entity, stack, pass);
         }
      } else {
         SHRenderHelper.applyColorFromItemStack(stack, 0);
         this.render(entity, stack, 0);
      }
   }

   private void render(LivingEntity entity, ItemStack stack, int pass) {
      IIcon iicon = entity.getItemIcon(stack, pass);
      if (iicon != null) {
         float f = iicon.getMinU();
         float f1 = iicon.getMaxU();
         float f2 = iicon.getMinV();
         float f3 = iicon.getMaxV();
         Tessellator tessellator = Tessellator.instance;
         this.mc.getTextureManager().bindTexture(this.mc.getTextureManager().getResourceLocation(stack.getItemSpriteNumber()));
         TextureUtil.func_152777_a(false, false, 1.0F);
         float f4 = 0.0F;
         float f5 = 0.3F;
         GL11.glPushMatrix();
         GL11.glEnable(32826);
         GL11.glTranslatef(-f4, -f5, 0.0F);
         GL11.glScalef(this.scale, this.scale, this.scale);
         GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(this.offsets[0], this.offsets[1], this.offsets[2]);
         ItemRenderer.renderItemIn2D(tessellator, f1, f2, f, f3, iicon.getIconWidth(), iicon.getIconHeight(), 0.0625F);
         if (stack.hasEffect(pass)) {
            GL11.glDepthFunc(514);
            GL11.glDisable(2896);
            this.mc.getTextureManager().bindTexture(TextureHelper.RES_ITEM_GLINT);
            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(768, 1, 1, 0);
            float f7 = 0.76F;
            GL11.glColor4f(0.5F * f7, 0.25F * f7, 0.8F * f7, 1.0F);
            GL11.glMatrixMode(5890);
            GL11.glPushMatrix();
            float f8 = 0.125F;
            GL11.glScalef(f8, f8, f8);
            float f9 = (float)(Minecraft.getSystemTime() % 3000L) / 3000.0F * 8.0F;
            GL11.glTranslatef(f9, 0.0F, 0.0F);
            GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
            ItemRenderer.renderItemIn2D(tessellator, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glScalef(f8, f8, f8);
            f9 = (float)(Minecraft.getSystemTime() % 4873L / 4873L * 8L);
            GL11.glTranslatef(-f9, 0.0F, 0.0F);
            GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
            ItemRenderer.renderItemIn2D(tessellator, 0.0F, 0.0F, 1.0F, 1.0F, 256, 256, 0.0625F);
            GL11.glPopMatrix();
            GL11.glMatrixMode(5888);
            GL11.glDisable(3042);
            GL11.glEnable(2896);
            GL11.glDepthFunc(515);
         }

         GL11.glDisable(32826);
         this.mc.getTextureManager().bindTexture(this.mc.getTextureManager().getResourceLocation(stack.getItemSpriteNumber()));
         TextureUtil.func_147945_b();
         GL11.glPopMatrix();
      }
   }
}
