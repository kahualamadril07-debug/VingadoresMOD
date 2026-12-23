package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrailFlicker;
import com.fiskmods.heroes.client.render.IOffhandRender;
import com.fiskmods.heroes.client.render.Lightning;
import com.fiskmods.heroes.client.render.LightningData;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.common.RandFunc;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.bullet.BulletPropellant;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHEnumHelper;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.function.Consumer;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.EntityClientPlayerMP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import com.mojang.blaze3d.platform.GlStateManager;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public class SHRenderHooks {
   protected static Minecraft mc = Minecraft.getMinecraft();
   protected static RenderItem renderItem = RenderItem.getInstance();

   public SHRenderHooks() {
   }

   public static void renderFire(IIcon layer0, IIcon layer1, float scale, float scaleY) {
      float x = -0.5F;
      float y = 0.0F;
      float z = -0.5F;
      Tessellator tessellator = Tessellator.instance;
      double d0 = layer0.getMinU();
      double d1 = layer0.getMinV();
      double d2 = layer0.getMaxU();
      double d3 = layer0.getMaxV();
      double d4 = x + 0.5 + 0.2;
      double d5 = x + 0.5 - 0.2;
      double d6 = z + 0.5 + 0.2;
      double d7 = z + 0.5 - 0.2;
      double d8 = x + 0.5 - 0.3;
      double d9 = x + 0.5 + 0.3;
      double d10 = z + 0.5 - 0.3;
      double d11 = z + 0.5 + 0.3;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(d8, y + scaleY, z + 1.0F, d2, d1);
      tessellator.addVertexWithUV(d4, y + 0.0F, z + 1.0F, d2, d3);
      tessellator.addVertexWithUV(d4, y + 0.0F, z + 0.0F, d0, d3);
      tessellator.addVertexWithUV(d8, y + scaleY, z + 0.0F, d0, d1);
      tessellator.addVertexWithUV(d9, y + scaleY, z + 0.0F, d2, d1);
      tessellator.addVertexWithUV(d5, y + 0.0F, z + 0.0F, d2, d3);
      tessellator.addVertexWithUV(d5, y + 0.0F, z + 1.0F, d0, d3);
      tessellator.addVertexWithUV(d9, y + scaleY, z + 1.0F, d0, d1);
      d0 = layer1.getMinU();
      d1 = layer1.getMinV();
      d2 = layer1.getMaxU();
      d3 = layer1.getMaxV();
      tessellator.addVertexWithUV(x + 1.0F, y + scaleY, d11, d2, d1);
      tessellator.addVertexWithUV(x + 1.0F, y + 0.0F, d7, d2, d3);
      tessellator.addVertexWithUV(x + 0.0F, y + 0.0F, d7, d0, d3);
      tessellator.addVertexWithUV(x + 0.0F, y + scaleY, d11, d0, d1);
      tessellator.addVertexWithUV(x + 0.0F, y + scaleY, d10, d2, d1);
      tessellator.addVertexWithUV(x + 0.0F, y + 0.0F, d6, d2, d3);
      tessellator.addVertexWithUV(x + 1.0F, y + 0.0F, d6, d0, d3);
      tessellator.addVertexWithUV(x + 1.0F, y + scaleY, d10, d0, d1);
      d4 = x + 0.5 - 0.5;
      d5 = x + 0.5 + 0.5;
      d6 = z + 0.5 - 0.5;
      d7 = z + 0.5 + 0.5;
      d8 = x + 0.5 - 0.4;
      d9 = x + 0.5 + 0.4;
      d10 = z + 0.5 - 0.4;
      d11 = z + 0.5 + 0.4;
      tessellator.addVertexWithUV(d8, y + scaleY, z + 0.0F, d0, d1);
      tessellator.addVertexWithUV(d4, y + 0.0F, z + 0.0F, d0, d3);
      tessellator.addVertexWithUV(d4, y + 0.0F, z + 1.0F, d2, d3);
      tessellator.addVertexWithUV(d8, y + scaleY, z + 1.0F, d2, d1);
      tessellator.addVertexWithUV(d9, y + scaleY, z + 1.0F, d0, d1);
      tessellator.addVertexWithUV(d5, y + 0.0F, z + 1.0F, d0, d3);
      tessellator.addVertexWithUV(d5, y + 0.0F, z + 0.0F, d2, d3);
      tessellator.addVertexWithUV(d9, y + scaleY, z + 0.0F, d2, d1);
      d0 = layer0.getMinU();
      d1 = layer0.getMinV();
      d2 = layer0.getMaxU();
      d3 = layer0.getMaxV();
      tessellator.addVertexWithUV(x + 0.0F, y + scaleY, d11, d0, d1);
      tessellator.addVertexWithUV(x + 0.0F, y + 0.0F, d7, d0, d3);
      tessellator.addVertexWithUV(x + 1.0F, y + 0.0F, d7, d2, d3);
      tessellator.addVertexWithUV(x + 1.0F, y + scaleY, d11, d2, d1);
      tessellator.addVertexWithUV(x + 1.0F, y + scaleY, d10, d0, d1);
      tessellator.addVertexWithUV(x + 1.0F, y + 0.0F, d6, d0, d3);
      tessellator.addVertexWithUV(x + 0.0F, y + 0.0F, d6, d2, d3);
      tessellator.addVertexWithUV(x + 0.0F, y + scaleY, d10, d2, d1);
      GL11.glPushMatrix();
      GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(scale, scale, scale);
      tessellator.draw();
      GL11.glPopMatrix();
   }

   public static void renderFire(float scale, float scaleY) {
      mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      renderFire(Blocks.fire.getFireIcon(0), Blocks.fire.getFireIcon(1), scale, scaleY);
   }

   public static void renderItemInFirstPerson(ItemRenderer itemRenderer, float partialTicks) {
      EntityClientPlayerMP player = mc.thePlayer;
      IOffhandRender offhandRender = (IOffhandRender)itemRenderer;
      ItemStack stack = offhandRender.getItemToRenderSH();
      if (IDualItem.test(stack)) {
         float pitch = SHRenderHelper.interpolate(player.renderArmPitch, player.prevRenderArmPitch);
         float yaw = SHRenderHelper.interpolate(player.renderArmYaw, player.prevRenderArmYaw);
         float progress = SHRenderHelper.interpolate(offhandRender.getEquippedProgressSH(), offhandRender.getPrevEquippedProgressSH());
         int brightness = mc.theWorld
            .getLightBrightnessForSkyBlocks(
               Mth.floor_double(player.posX), Mth.floor_double(player.posY), Mth.floor_double(player.posZ), 0
            );
         GL11.glPushMatrix();
         GL11.glRotatef(SHRenderHelper.interpolate(player.rotationPitch, player.prevRotationPitch), 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(SHRenderHelper.interpolate(player.rotationYaw, player.prevRotationYaw), 0.0F, 1.0F, 0.0F);
         RenderHelper.enableStandardItemLighting();
         GL11.glPopMatrix();
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, brightness % 65536, brightness / 65536);
         if (stack != null) {
            float f = getSwingProgress(player, partialTicks);
            float f1 = Mth.sin(Mth.sqrt_float(f) * (float) Math.PI);
            float f2 = 0.8F;
            float f3 = Mth.sin(f * (float) Math.PI);
            GL11.glPushMatrix();
            GL11.glTranslatef(f1 * 0.4F, Mth.sin(Mth.sqrt_float(f) * (float) Math.PI * 2.0F) * 0.2F, -f3 * 0.2F);
            GL11.glTranslatef(-0.7F * f2, -0.65F * f2 - (1.0F - progress) * 0.6F, -0.9F * f2);
            GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            f3 = Mth.sin(f * f * (float) Math.PI);
            GL11.glRotatef(f3 * 20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(f1 * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-f1 * 80.0F, 1.0F, 0.0F, 0.0F);
            float scale = 0.4F;
            GL11.glScalef(scale, scale, scale);
            if (stack.getItem().shouldRotateAroundWhenRendering()) {
               GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            renderItemAllPasses(player, stack, itemRenderer, SHEnumHelper.EQUIPPED_FIRST_PERSON_OFFHAND);
            GL11.glPopMatrix();
         }

         GL11.glDisable(32826);
         RenderHelper.disableStandardItemLighting();
      }
   }

   public static void renderItemIn3rdPerson(Player player, ModelBiped model, float partialTicks) {
      ItemStack stack = player.getHeldItem();
      if (IDualItem.test(stack)) {
         if (DisplayEntity.isInanimate(player)) {
            model.bipedLeftArm.rotationPointY = 2.0F;
         }

         GL11.glPushMatrix();
         model.bipedLeftArm.postRender(0.0625F);
         GL11.glTranslatef(0.0625F, 0.4375F, 0.0625F);
         IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(stack, ItemRenderType.EQUIPPED);
         if (customRenderer != null && customRenderer.shouldUseRenderHelper(ItemRenderType.EQUIPPED, stack, ItemRendererHelper.BLOCK_3D)) {
            float scale = 0.375F;
            GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
            GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(-scale, -scale, scale);
         } else if (stack.getItem().isFull3D()) {
            float scale = 0.625F;
            if (stack.getItem().shouldRotateAroundWhenRendering()) {
               GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
               GL11.glTranslatef(0.0F, -0.125F, 0.0F);
            }

            GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
            GL11.glScalef(scale, -scale, scale);
            GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
         } else {
            float scale = 0.375F;
            GL11.glTranslatef(-0.25F, 0.1875F, -0.1875F);
            GL11.glScalef(scale, scale, scale);
            GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-20.0F, 0.0F, 0.0F, 1.0F);
         }

         renderItemAllPasses(player, stack, RenderManager.instance.itemRenderer, SHEnumHelper.EQUIPPED_OFFHAND);
         GL11.glPopMatrix();
      }
   }

   public static void renderItemAllPasses(LivingEntity entity, ItemStack stack, ItemRenderer itemRenderer, ItemRenderType type) {
      if (stack.getItem().requiresMultipleRenderPasses()) {
         int passes = stack.getItem().getRenderPasses(stack.getMetadata());

         for (int pass = 0; pass < passes; pass++) {
            SHRenderHelper.applyColorFromItemStack(stack, pass);
            itemRenderer.renderItem(entity, stack, pass, type);
         }
      } else {
         SHRenderHelper.applyColorFromItemStack(stack, 0);
         itemRenderer.renderItem(entity, stack, 0, type);
      }
   }

   public static void renderBlock(Block block, IIcon icon, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.setNormal(0.0F, -1.0F, 0.0F);
      renderer.renderFaceYNeg(block, 0.0, 0.0, 0.0, icon);
      tessellator.setNormal(0.0F, 1.0F, 0.0F);
      renderer.renderFaceYPos(block, 0.0, 0.0, 0.0, icon);
      tessellator.setNormal(0.0F, 0.0F, -1.0F);
      renderer.renderFaceZNeg(block, 0.0, 0.0, 0.0, icon);
      tessellator.setNormal(0.0F, 0.0F, 1.0F);
      renderer.renderFaceZPos(block, 0.0, 0.0, 0.0, icon);
      tessellator.setNormal(-1.0F, 0.0F, 0.0F);
      renderer.renderFaceXNeg(block, 0.0, 0.0, 0.0, icon);
      tessellator.setNormal(1.0F, 0.0F, 0.0F);
      renderer.renderFaceXPos(block, 0.0, 0.0, 0.0, icon);
   }

   public static void renderBlock(Block block, int meta, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.setNormal(0.0F, -1.0F, 0.0F);
      renderer.renderFaceYNeg(block, 0.0, 0.0, 0.0, block.getIcon(0, meta));
      tessellator.setNormal(0.0F, 1.0F, 0.0F);
      renderer.renderFaceYPos(block, 0.0, 0.0, 0.0, block.getIcon(1, meta));
      tessellator.setNormal(0.0F, 0.0F, -1.0F);
      renderer.renderFaceZNeg(block, 0.0, 0.0, 0.0, block.getIcon(2, meta));
      tessellator.setNormal(0.0F, 0.0F, 1.0F);
      renderer.renderFaceZPos(block, 0.0, 0.0, 0.0, block.getIcon(3, meta));
      tessellator.setNormal(-1.0F, 0.0F, 0.0F);
      renderer.renderFaceXNeg(block, 0.0, 0.0, 0.0, block.getIcon(4, meta));
      tessellator.setNormal(1.0F, 0.0F, 0.0F);
      renderer.renderFaceXPos(block, 0.0, 0.0, 0.0, block.getIcon(5, meta));
   }

   public static void renderBlockAllFaces(RenderBlocks renderer, Block block, double x, double y, double z, IIcon icon) {
      renderer.renderFaceYNeg(block, x, y, z, icon);
      renderer.renderFaceYPos(block, x, y, z, icon);
      renderer.renderFaceZNeg(block, x, y, z, icon);
      renderer.renderFaceZPos(block, x, y, z, icon);
      renderer.renderFaceXNeg(block, x, y, z, icon);
      renderer.renderFaceXPos(block, x, y, z, icon);
   }

   public static void renderBlockAllFaces(RenderBlocks renderer, Block block, double x, double y, double z, int meta) {
      renderer.renderFaceYNeg(block, x, y, z, block.getIcon(0, meta));
      renderer.renderFaceYPos(block, x, y, z, block.getIcon(1, meta));
      renderer.renderFaceZNeg(block, x, y, z, block.getIcon(2, meta));
      renderer.renderFaceZPos(block, x, y, z, block.getIcon(3, meta));
      renderer.renderFaceXNeg(block, x, y, z, block.getIcon(4, meta));
      renderer.renderFaceXPos(block, x, y, z, block.getIcon(5, meta));
   }

   public static void renderItemIntoGUI(int x, int y, ItemStack stack) {
      if (stack != null) {
         FontRenderer font = stack.getItem().getFontRenderer(stack);
         if (font == null) {
            font = mc.fontRendererObj;
         }

         renderItem.renderItemAndEffectIntoGUI(font, mc.getTextureManager(), stack, x, y);
         if (stack.stackSize > 1) {
            renderItem.renderItemOverlayIntoGUI(font, mc.getTextureManager(), stack, x, y, stack.stackSize + "");
         }
      }
   }

   public static float getSwingProgress(LivingEntity entity, float partialTicks) {
      float f = Vars.SWING_PROGRESS.get(entity) - Vars.SWING_PROGRESS.getPrev(entity);
      return Vars.SWING_PROGRESS.getPrev(entity) + (f < 0.0F ? ++f : f) * partialTicks;
   }

   public static void renderEnchanted(Runnable render) {
      float ticks = mc.thePlayer.ticksExisted + ClientRenderHandler.renderTick;
      mc.getTextureManager().bindTexture(TextureHelper.RES_ITEM_GLINT);
      GL11.glEnable(3042);
      GL11.glColor4f(0.5F, 0.5F, 0.5F, 1.0F);
      GL11.glDepthFunc(514);
      GL11.glDepthMask(false);

      for (int i = 0; i < 2; i++) {
         float f = 0.76F;
         float f1 = ticks * (0.001F + i * 0.003F) * 20.0F;
         float f2 = 0.33333334F;
         GL11.glDisable(2896);
         GL11.glColor4f(0.5F * f, 0.25F * f, 0.8F * f, 1.0F);
         GL11.glBlendFunc(768, 1);
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         GL11.glScalef(f2, f2, f2);
         GL11.glRotatef(30 - i * 60, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.0F, f1, 0.0F);
         GL11.glMatrixMode(5888);
         render.run();
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glBlendFunc(770, 771);
      GL11.glMatrixMode(5890);
      GL11.glDepthMask(true);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
      GL11.glDepthFunc(515);
   }

   public static void renderLightning(Lightning lightning, float opacity) {
      if (lightning.rotateAngleZ != 0.0F) {
         GL11.glRotatef(lightning.rotateAngleZ, 0.0F, 0.0F, 1.0F);
      }

      if (lightning.rotateAngleY != 0.0F) {
         GL11.glRotatef(lightning.rotateAngleY, 0.0F, 1.0F, 0.0F);
      }

      if (lightning.rotateAngleX != 0.0F) {
         GL11.glRotatef(lightning.rotateAngleX, 1.0F, 0.0F, 0.0F);
      }

      drawLightningLine(
         Vec3.createVectorHelper(0.0, 0.0, 0.0),
         Vec3.createVectorHelper(0.0, lightning.length, 0.0),
         5.0F,
         1.0F,
         lightning.lightningColor,
         lightning.scale,
         opacity,
         opacity
      );
      GL11.glTranslatef(0.0F, lightning.length, 0.0F);

      for (Lightning lightning1 : lightning.children) {
         GL11.glPushMatrix();
         renderLightning(lightning1, opacity);
         GL11.glPopMatrix();
      }
   }

   public static void doLightningAura(LivingEntity entity, Vec3 color, int density, float spread, float length) {
      float scale = Vars.SCALE.interpolate(entity);

      for (int i = 0; i < density; i++) {
         double d0 = entity.getRNG().nextFloat() * 2.0F - 1.0F;
         double d1 = entity.getRNG().nextFloat() * 2.0F - 1.0F;
         double d2 = entity.getRNG().nextFloat() * 2.0F - 1.0F;
         if (d0 * d0 + d1 * d1 + d2 * d2 >= 1.0) {
            double d3 = d0 * entity.width / 4.0 * spread;
            double d4 = (d1 * spread * scale + entity.height) / 2.0;
            double d5 = d2 * entity.width / 4.0 * spread;
            Lightning lightning = SHHelper.createLightning(color, 0L, length * scale, scale);
            TrailHandler.getLightningData(entity).add(new LightningData(lightning, d3, d4, d5));
         }
      }
   }

   public static void doLightningAura(LivingEntity entity, JsonTrail trail) {
      if (trail.flicker != null) {
         JsonTrailFlicker f = trail.flicker.get();
         doLightningAura(entity, trail.flicker.getVecColor(entity), f.getDensity(), f.getSpread(), f.getLength());
      }
   }

   public static void drawLightningLine(Vec3 start, Vec3 end, float lineWidth, float innerLineWidth, Vec3 color, float scale, float alphaStart, float alphaEnd) {
      drawLightningLine(start, end, lineWidth, innerLineWidth, color, scale, alphaStart, alphaEnd, false);
   }

   public static void drawLightningLine(
      Vec3 start, Vec3 end, float lineWidth, float innerLineWidth, Vec3 color, float scale, float alphaStart, float alphaEnd, boolean ignoreOld
   ) {
      if (start != null && end != null) {
         Tessellator tessellator = Tessellator.instance;
         if (SHClientConfig.oldLightning.test() && !ignoreOld) {
            float prevWidth = GL11.glGetFloat(2849);
            if (lineWidth > 0.0F) {
               GL11.glLineWidth(lineWidth);
               tessellator.startDrawing(3);
               tessellator.setColorRGBA_F((float)color.xCoord, (float)color.yCoord, (float)color.zCoord, alphaStart);
               tessellator.addVertex(start.xCoord, start.yCoord, start.zCoord);
               tessellator.setColorRGBA_F((float)color.xCoord, (float)color.yCoord, (float)color.zCoord, alphaEnd);
               tessellator.addVertex(end.xCoord, end.yCoord, end.zCoord);
               tessellator.draw();
            }

            if (innerLineWidth > 0.0F) {
               GL11.glLineWidth(innerLineWidth);
               tessellator.startDrawing(3);
               tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, Math.max(alphaStart - 0.2F, 0.0F));
               tessellator.addVertex(start.xCoord, start.yCoord, start.zCoord);
               tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, Math.max(alphaEnd - 0.2F, 0.0F));
               tessellator.addVertex(end.xCoord, end.yCoord, end.zCoord);
               tessellator.draw();
            }

            GL11.glLineWidth(prevWidth);
         } else {
            float[] afloat = new float[]{(float)color.xCoord, (float)color.yCoord, (float)color.zCoord};
            double length = start.distanceTo(end);
            int ao = mc.gameSettings.ambientOcclusion;
            int layers = 6 + ao * 3;
            GL11.glPushMatrix();
            GL11.glTranslated(start.xCoord, start.yCoord, start.zCoord);
            SHRenderHelper.faceVec(start, end);

            for (int layer = 0; layer <= layers; layer++) {
               double size = (innerLineWidth * 0.6 + (layer < layers ? lineWidth * layer * layer * (0.125 / layers) : 0.0)) * scale;
               double width = size / 48.0;
               float opacityStart;
               float opacityEnd;
               if (layer < layers) {
                  GL11.glDepthMask(false);
                  opacityStart = alphaStart * 0.5F / layers;
                  opacityEnd = alphaEnd * 0.5F / layers;
               } else {
                  GL11.glDepthMask(true);
                  opacityStart = Math.max(alphaStart - 0.2F, 0.0F);
                  opacityEnd = Math.max(alphaEnd - 0.2F, 0.0F);
                  afloat = new float[]{1.0F, 1.0F, 1.0F};
               }

               tessellator.startDrawingQuads();
               tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], opacityEnd);
               tessellator.addVertex(width, width, length);
               tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], opacityStart);
               tessellator.addVertex(width, width, 0.0);
               tessellator.addVertex(-width, width, 0.0);
               tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], opacityEnd);
               tessellator.addVertex(-width, width, length);
               tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], opacityStart);
               tessellator.addVertex(-width, -width, 0.0);
               tessellator.addVertex(width, -width, 0.0);
               tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], opacityEnd);
               tessellator.addVertex(width, -width, length);
               tessellator.addVertex(-width, -width, length);
               tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], opacityStart);
               tessellator.addVertex(-width, width, 0.0);
               tessellator.addVertex(-width, -width, 0.0);
               tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], opacityEnd);
               tessellator.addVertex(-width, -width, length);
               tessellator.addVertex(-width, width, length);
               tessellator.addVertex(width, -width, length);
               tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], opacityStart);
               tessellator.addVertex(width, -width, 0.0);
               tessellator.addVertex(width, width, 0.0);
               tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], opacityEnd);
               tessellator.addVertex(width, width, length);
               tessellator.addVertex(width, -width, length);
               tessellator.addVertex(width, width, length);
               tessellator.addVertex(-width, width, length);
               tessellator.addVertex(-width, -width, length);
               tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], opacityStart);
               tessellator.addVertex(-width, width, 0.0);
               tessellator.addVertex(width, width, 0.0);
               tessellator.addVertex(width, -width, 0.0);
               tessellator.addVertex(-width, -width, 0.0);
               tessellator.draw();
            }

            GL11.glPopMatrix();
         }
      }
   }

   public static void renderEnergyStatic(
      RandFunc rand, Vec3 src, Vec3 dst, float width, float innerWidth, double intensity, int segments, Vec3 color, float alpha, float bounds
   ) {
      Tessellator tessellator = Tessellator.instance;
      bounds /= 16.0F;
      GL11.glPushMatrix();
      GL11.glTranslated(-src.xCoord, -src.yCoord, -src.zCoord);
      SHRenderHelper.faceVec(dst, src);
      GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      double length = src.distanceTo(dst);
      src = Vec3.createVectorHelper(0.0, 0.0, 0.0);

      for (int i = 0; i < segments; i++) {
         float f = (float)i / segments;
         dst = Vec3.createVectorHelper(0.0, (i + 1) * length / segments, 0.0);
         if (i < segments - 1) {
            float angle = (float)Math.toRadians(90.0 * intensity) * (1.0F - f);
            dst.rotateAroundX(rand.next() * angle);
            dst.rotateAroundY(rand.next() * angle);
            dst.rotateAroundZ(rand.next() * angle);
         } else {
            dst = Vec3.createVectorHelper(0.0, length, 0.0);
         }

         dst.xCoord = Mth.clamp_double(dst.xCoord, -bounds, bounds);
         dst.zCoord = Mth.clamp_double(dst.zCoord, -bounds, bounds);
         dst.yCoord = Mth.clamp_double(dst.yCoord, 0.0, length);
         drawLightningLine(src, dst, width, innerWidth, color, 1.0F, alpha, alpha, true);
         src = dst;
      }

      GL11.glPopMatrix();
   }

   public static void renderMuzzleFlash(IIcon icon0, IIcon icon1, float size, float progress, float scale) {
      float f = (float)(1.0 - Math.pow(progress, 5.0));
      float x = scale * Mth.sin((float) Math.PI * f) * 4.0F;
      float y = f * f * f * 10.0F * size;
      GL11.glEnable(3042);
      GL11.glDisable(2896);
      GL11.glBlendFunc(770, 32772);
      GL11.glAlphaFunc(516, 0.003921569F);
      SHRenderHelper.setLighting(15728880);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.7F);
      renderFire(icon0, icon1, x, y);
      GL11.glRotatef(-180.0F, 1.0F, 0.0F, 0.0F);
      renderFire(icon0, icon1, x, 0.5F);
      x = scale * Mth.sin((float) Math.PI * progress) * 2.0F * size;
      y = scale * Mth.sin((float) Math.PI * progress * progress) * 40.0F;
      GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      GL11.glPushMatrix();
      GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
      renderFire(icon0, icon1, x, y);
      GL11.glPopMatrix();
      GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glPushMatrix();
      GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
      renderFire(icon0, icon1, x, y);
      GL11.glPopMatrix();
      GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glPushMatrix();
      GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
      renderFire(icon0, icon1, x, y);
      GL11.glPopMatrix();
      GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(45.0F, 1.0F, 0.0F, 0.0F);
      renderFire(icon0, icon1, x, y);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      SHRenderHelper.resetLighting();
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
   }

   public static void renderMuzzleFlash(ItemStack stack, float progress, float scale, Consumer<Float> c) {
      if (progress > 0.0F) {
         BulletPropellant propellant = BulletPropellant.GUNPOWDER;
         IIcon[] icons = new IIcon[2];
         if (stack.getItem() instanceof IGun) {
            Bullet type = IGun.getBulletType(stack);
            if (type != null) {
               propellant = type.getPropellant();
            }
         }

         GL11.glPushMatrix();
         c.accept(scale);
         propellant.setupMuzzleFlash(icons);
         renderMuzzleFlash(icons[0], icons[1], propellant.getRecoil(), progress, scale);
         GL11.glPopMatrix();
      }
   }

   private static void drawUntexturedRectInternal(float x, float y, float width, float height, float zLevel, int color, int alpha) {
      GL11.glDisable(3553);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_I(color, alpha);
      tessellator.addVertex(x + width, y, zLevel);
      tessellator.addVertex(x, y, zLevel);
      tessellator.addVertex(x, y + height, zLevel);
      tessellator.addVertex(x + width, y + height, zLevel);
      tessellator.draw();
      GL11.glEnable(3553);
   }

   public static void drawUntexturedRect(float x, float y, float width, float height, float zLevel, int color, int alpha) {
      GL11.glEnable(3042);
      drawUntexturedRectInternal(x, y, width, height, zLevel, color, alpha);
      GL11.glDisable(3042);
   }

   public static void drawUntexturedRect(float x, float y, float width, float height, float zLevel, int color) {
      drawUntexturedRectInternal(x, y, width, height, zLevel, color, 255);
   }

   public static void drawLoadingSquares(float x, float y, float width, float height, float zLevel) {
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      GL11.glDisable(3553);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glShadeModel(7425);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_F(0.0625F, 0.0625F, 0.0625F, 0.4F);
      tessellator.addVertex(x + width, y, zLevel);
      tessellator.addVertex(x, y, zLevel);
      tessellator.setColorRGBA_F(0.0625F, 0.0625F, 0.0625F, 0.35F);
      tessellator.addVertex(x, y + height, zLevel);
      tessellator.addVertex(x + width, y + height, zLevel);
      tessellator.draw();
      GL11.glShadeModel(7424);
      GL11.glDisable(3042);
      GL11.glEnable(3008);
      GL11.glEnable(3553);
      float f = (float)(System.currentTimeMillis() / 1600.0 % 1.0);
      float w = Mth.clamp_float(Math.min(width, height) / 6.0F, 1.0F, 8.0F);
      float s = w * 1.5F;
      float x1 = x + width / 2.0F;
      float y1 = y + height / 2.0F;
      f *= 4.0F;

      for (int i = 0; i < 2; f = (f + 2.0F) % 4.0F) {
         drawUntexturedRect(
            x1 - (w + s) / 2.0F + s * FiskMath.curve(Math.min(f, 1.0F) - Mth.clamp_float(f - 2.0F, 0.0F, 1.0F)),
            y1 - (w + s) / 2.0F + s * FiskMath.curve(Mth.clamp_float(f - 1.0F, 0.0F, 1.0F) - Mth.clamp_float(f - 3.0F, 0.0F, 1.0F)),
            w,
            w,
            zLevel,
            -1
         );
         i++;
      }
   }

   public static void drawOutlinedString(String text, int x, int y, int color, int outlineColor) {
      mc.fontRendererObj.drawString(text, x + 1, y, outlineColor);
      mc.fontRendererObj.drawString(text, x - 1, y, outlineColor);
      mc.fontRendererObj.drawString(text, x, y + 1, outlineColor);
      mc.fontRendererObj.drawString(text, x, y - 1, outlineColor);
      mc.fontRendererObj.drawString(text, x, y, color);
   }

   public static void drawTexturedModalRect(float x, float y, float zLevel, int u, int v, int w, int h) {
      float f = 0.00390625F;
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(x, y + h, zLevel, u * 0.00390625F, (v + h) * 0.00390625F);
      tessellator.addVertexWithUV(x + w, y + h, zLevel, (u + w) * 0.00390625F, (v + h) * 0.00390625F);
      tessellator.addVertexWithUV(x + w, y, zLevel, (u + w) * 0.00390625F, v * 0.00390625F);
      tessellator.addVertexWithUV(x, y, zLevel, u * 0.00390625F, v * 0.00390625F);
      tessellator.draw();
   }

   public static void drawOutlinedIcon(float x, float y, int u, int v, int w, int h, float offset, int outlineColor, float alpha) {
      if (offset > 0.0F) {
         SHRenderHelper.setGlColor(outlineColor, alpha * alpha * alpha);
         drawTexturedModalRect(x + offset, y, -0.01F, u, v, w, h);
         drawTexturedModalRect(x - offset, y, -0.01F, u, v, w, h);
         drawTexturedModalRect(x, y + offset, -0.01F, u, v, w, h);
         drawTexturedModalRect(x, y - offset, -0.01F, u, v, w, h);
      }

      float g = 0.5F;
      GL11.glColor4f(0.5F, 0.5F, 0.5F, alpha);
      drawTexturedModalRect(x + 1.0F, y + 1.0F, -0.01F, u, v, w, h);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
      drawTexturedModalRect(x, y, 0.0F, u, v, w, h);
   }

   public static void drawDropshadowIcon(float x, float y, int u, int v, int w, int h, float r, float g, float b, float alpha) {
      float f = 0.5F;
      GL11.glColor4f(r * 0.5F, g * 0.5F, b * 0.5F, alpha);
      drawTexturedModalRect(x + 1.0F, y + 1.0F, -0.01F, u, v, w, h);
      GL11.glColor4f(r, g, b, alpha);
      drawTexturedModalRect(x, y, 0.0F, u, v, w, h);
   }
}
