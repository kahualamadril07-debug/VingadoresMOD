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
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public class SHRenderHooks {
   protected static Minecraft mc = Minecraft.func_71410_x();
   protected static RenderItem renderItem = RenderItem.getInstance();

   public SHRenderHooks() {
   }

   public static void renderFire(IIcon layer0, IIcon layer1, float scale, float scaleY) {
      float x = -0.5F;
      float y = 0.0F;
      float z = -0.5F;
      Tessellator tessellator = Tessellator.field_78398_a;
      double d0 = layer0.func_94209_e();
      double d1 = layer0.func_94206_g();
      double d2 = layer0.func_94212_f();
      double d3 = layer0.func_94210_h();
      double d4 = x + 0.5 + 0.2;
      double d5 = x + 0.5 - 0.2;
      double d6 = z + 0.5 + 0.2;
      double d7 = z + 0.5 - 0.2;
      double d8 = x + 0.5 - 0.3;
      double d9 = x + 0.5 + 0.3;
      double d10 = z + 0.5 - 0.3;
      double d11 = z + 0.5 + 0.3;
      tessellator.func_78382_b();
      tessellator.func_78374_a(d8, y + scaleY, z + 1.0F, d2, d1);
      tessellator.func_78374_a(d4, y + 0.0F, z + 1.0F, d2, d3);
      tessellator.func_78374_a(d4, y + 0.0F, z + 0.0F, d0, d3);
      tessellator.func_78374_a(d8, y + scaleY, z + 0.0F, d0, d1);
      tessellator.func_78374_a(d9, y + scaleY, z + 0.0F, d2, d1);
      tessellator.func_78374_a(d5, y + 0.0F, z + 0.0F, d2, d3);
      tessellator.func_78374_a(d5, y + 0.0F, z + 1.0F, d0, d3);
      tessellator.func_78374_a(d9, y + scaleY, z + 1.0F, d0, d1);
      d0 = layer1.func_94209_e();
      d1 = layer1.func_94206_g();
      d2 = layer1.func_94212_f();
      d3 = layer1.func_94210_h();
      tessellator.func_78374_a(x + 1.0F, y + scaleY, d11, d2, d1);
      tessellator.func_78374_a(x + 1.0F, y + 0.0F, d7, d2, d3);
      tessellator.func_78374_a(x + 0.0F, y + 0.0F, d7, d0, d3);
      tessellator.func_78374_a(x + 0.0F, y + scaleY, d11, d0, d1);
      tessellator.func_78374_a(x + 0.0F, y + scaleY, d10, d2, d1);
      tessellator.func_78374_a(x + 0.0F, y + 0.0F, d6, d2, d3);
      tessellator.func_78374_a(x + 1.0F, y + 0.0F, d6, d0, d3);
      tessellator.func_78374_a(x + 1.0F, y + scaleY, d10, d0, d1);
      d4 = x + 0.5 - 0.5;
      d5 = x + 0.5 + 0.5;
      d6 = z + 0.5 - 0.5;
      d7 = z + 0.5 + 0.5;
      d8 = x + 0.5 - 0.4;
      d9 = x + 0.5 + 0.4;
      d10 = z + 0.5 - 0.4;
      d11 = z + 0.5 + 0.4;
      tessellator.func_78374_a(d8, y + scaleY, z + 0.0F, d0, d1);
      tessellator.func_78374_a(d4, y + 0.0F, z + 0.0F, d0, d3);
      tessellator.func_78374_a(d4, y + 0.0F, z + 1.0F, d2, d3);
      tessellator.func_78374_a(d8, y + scaleY, z + 1.0F, d2, d1);
      tessellator.func_78374_a(d9, y + scaleY, z + 1.0F, d0, d1);
      tessellator.func_78374_a(d5, y + 0.0F, z + 1.0F, d0, d3);
      tessellator.func_78374_a(d5, y + 0.0F, z + 0.0F, d2, d3);
      tessellator.func_78374_a(d9, y + scaleY, z + 0.0F, d2, d1);
      d0 = layer0.func_94209_e();
      d1 = layer0.func_94206_g();
      d2 = layer0.func_94212_f();
      d3 = layer0.func_94210_h();
      tessellator.func_78374_a(x + 0.0F, y + scaleY, d11, d0, d1);
      tessellator.func_78374_a(x + 0.0F, y + 0.0F, d7, d0, d3);
      tessellator.func_78374_a(x + 1.0F, y + 0.0F, d7, d2, d3);
      tessellator.func_78374_a(x + 1.0F, y + scaleY, d11, d2, d1);
      tessellator.func_78374_a(x + 1.0F, y + scaleY, d10, d0, d1);
      tessellator.func_78374_a(x + 1.0F, y + 0.0F, d6, d0, d3);
      tessellator.func_78374_a(x + 0.0F, y + 0.0F, d6, d2, d3);
      tessellator.func_78374_a(x + 0.0F, y + scaleY, d10, d2, d1);
      GL11.glPushMatrix();
      GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(scale, scale, scale);
      tessellator.func_78381_a();
      GL11.glPopMatrix();
   }

   public static void renderFire(float scale, float scaleY) {
      mc.func_110434_K().func_110577_a(TextureMap.field_110575_b);
      renderFire(Blocks.field_150480_ab.func_149840_c(0), Blocks.field_150480_ab.func_149840_c(1), scale, scaleY);
   }

   public static void renderItemInFirstPerson(ItemRenderer itemRenderer, float partialTicks) {
      EntityClientPlayerMP player = mc.field_71439_g;
      IOffhandRender offhandRender = (IOffhandRender)itemRenderer;
      ItemStack stack = offhandRender.getItemToRenderSH();
      if (IDualItem.test(stack)) {
         float pitch = SHRenderHelper.interpolate(player.field_71155_g, player.field_71164_i);
         float yaw = SHRenderHelper.interpolate(player.field_71154_f, player.field_71163_h);
         float progress = SHRenderHelper.interpolate(offhandRender.getEquippedProgressSH(), offhandRender.getPrevEquippedProgressSH());
         int brightness = mc.field_71441_e
            .func_72802_i(
               MathHelper.func_76128_c(player.field_70165_t), MathHelper.func_76128_c(player.field_70163_u), MathHelper.func_76128_c(player.field_70161_v), 0
            );
         GL11.glPushMatrix();
         GL11.glRotatef(SHRenderHelper.interpolate(player.field_70125_A, player.field_70127_C), 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(SHRenderHelper.interpolate(player.field_70177_z, player.field_70126_B), 0.0F, 1.0F, 0.0F);
         RenderHelper.func_74519_b();
         GL11.glPopMatrix();
         OpenGlHelper.func_77475_a(OpenGlHelper.field_77476_b, brightness % 65536, brightness / 65536);
         if (stack != null) {
            float f = getSwingProgress(player, partialTicks);
            float f1 = MathHelper.func_76126_a(MathHelper.func_76129_c(f) * (float) Math.PI);
            float f2 = 0.8F;
            float f3 = MathHelper.func_76126_a(f * (float) Math.PI);
            GL11.glPushMatrix();
            GL11.glTranslatef(f1 * 0.4F, MathHelper.func_76126_a(MathHelper.func_76129_c(f) * (float) Math.PI * 2.0F) * 0.2F, -f3 * 0.2F);
            GL11.glTranslatef(-0.7F * f2, -0.65F * f2 - (1.0F - progress) * 0.6F, -0.9F * f2);
            GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glEnable(32826);
            f3 = MathHelper.func_76126_a(f * f * (float) Math.PI);
            GL11.glRotatef(f3 * 20.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(f1 * 20.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-f1 * 80.0F, 1.0F, 0.0F, 0.0F);
            float scale = 0.4F;
            GL11.glScalef(scale, scale, scale);
            if (stack.func_77973_b().func_77629_n_()) {
               GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            renderItemAllPasses(player, stack, itemRenderer, SHEnumHelper.EQUIPPED_FIRST_PERSON_OFFHAND);
            GL11.glPopMatrix();
         }

         GL11.glDisable(32826);
         RenderHelper.func_74518_a();
      }
   }

   public static void renderItemIn3rdPerson(EntityPlayer player, ModelBiped model, float partialTicks) {
      ItemStack stack = player.func_70694_bm();
      if (IDualItem.test(stack)) {
         if (DisplayEntity.isInanimate(player)) {
            model.field_78113_g.field_78797_d = 2.0F;
         }

         GL11.glPushMatrix();
         model.field_78113_g.func_78794_c(0.0625F);
         GL11.glTranslatef(0.0625F, 0.4375F, 0.0625F);
         IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(stack, ItemRenderType.EQUIPPED);
         if (customRenderer != null && customRenderer.shouldUseRenderHelper(ItemRenderType.EQUIPPED, stack, ItemRendererHelper.BLOCK_3D)) {
            float scale = 0.375F;
            GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
            GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(-scale, -scale, scale);
         } else if (stack.func_77973_b().func_77662_d()) {
            float scale = 0.625F;
            if (stack.func_77973_b().func_77629_n_()) {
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

         renderItemAllPasses(player, stack, RenderManager.field_78727_a.field_78721_f, SHEnumHelper.EQUIPPED_OFFHAND);
         GL11.glPopMatrix();
      }
   }

   public static void renderItemAllPasses(EntityLivingBase entity, ItemStack stack, ItemRenderer itemRenderer, ItemRenderType type) {
      if (stack.func_77973_b().func_77623_v()) {
         int passes = stack.func_77973_b().getRenderPasses(stack.func_77960_j());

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
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78375_b(0.0F, -1.0F, 0.0F);
      renderer.func_147768_a(block, 0.0, 0.0, 0.0, icon);
      tessellator.func_78375_b(0.0F, 1.0F, 0.0F);
      renderer.func_147806_b(block, 0.0, 0.0, 0.0, icon);
      tessellator.func_78375_b(0.0F, 0.0F, -1.0F);
      renderer.func_147761_c(block, 0.0, 0.0, 0.0, icon);
      tessellator.func_78375_b(0.0F, 0.0F, 1.0F);
      renderer.func_147734_d(block, 0.0, 0.0, 0.0, icon);
      tessellator.func_78375_b(-1.0F, 0.0F, 0.0F);
      renderer.func_147798_e(block, 0.0, 0.0, 0.0, icon);
      tessellator.func_78375_b(1.0F, 0.0F, 0.0F);
      renderer.func_147764_f(block, 0.0, 0.0, 0.0, icon);
   }

   public static void renderBlock(Block block, int meta, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78375_b(0.0F, -1.0F, 0.0F);
      renderer.func_147768_a(block, 0.0, 0.0, 0.0, block.func_149691_a(0, meta));
      tessellator.func_78375_b(0.0F, 1.0F, 0.0F);
      renderer.func_147806_b(block, 0.0, 0.0, 0.0, block.func_149691_a(1, meta));
      tessellator.func_78375_b(0.0F, 0.0F, -1.0F);
      renderer.func_147761_c(block, 0.0, 0.0, 0.0, block.func_149691_a(2, meta));
      tessellator.func_78375_b(0.0F, 0.0F, 1.0F);
      renderer.func_147734_d(block, 0.0, 0.0, 0.0, block.func_149691_a(3, meta));
      tessellator.func_78375_b(-1.0F, 0.0F, 0.0F);
      renderer.func_147798_e(block, 0.0, 0.0, 0.0, block.func_149691_a(4, meta));
      tessellator.func_78375_b(1.0F, 0.0F, 0.0F);
      renderer.func_147764_f(block, 0.0, 0.0, 0.0, block.func_149691_a(5, meta));
   }

   public static void renderBlockAllFaces(RenderBlocks renderer, Block block, double x, double y, double z, IIcon icon) {
      renderer.func_147768_a(block, x, y, z, icon);
      renderer.func_147806_b(block, x, y, z, icon);
      renderer.func_147761_c(block, x, y, z, icon);
      renderer.func_147734_d(block, x, y, z, icon);
      renderer.func_147798_e(block, x, y, z, icon);
      renderer.func_147764_f(block, x, y, z, icon);
   }

   public static void renderBlockAllFaces(RenderBlocks renderer, Block block, double x, double y, double z, int meta) {
      renderer.func_147768_a(block, x, y, z, block.func_149691_a(0, meta));
      renderer.func_147806_b(block, x, y, z, block.func_149691_a(1, meta));
      renderer.func_147761_c(block, x, y, z, block.func_149691_a(2, meta));
      renderer.func_147734_d(block, x, y, z, block.func_149691_a(3, meta));
      renderer.func_147798_e(block, x, y, z, block.func_149691_a(4, meta));
      renderer.func_147764_f(block, x, y, z, block.func_149691_a(5, meta));
   }

   public static void renderItemIntoGUI(int x, int y, ItemStack stack) {
      if (stack != null) {
         FontRenderer font = stack.func_77973_b().getFontRenderer(stack);
         if (font == null) {
            font = mc.field_71466_p;
         }

         renderItem.func_82406_b(font, mc.func_110434_K(), stack, x, y);
         if (stack.field_77994_a > 1) {
            renderItem.func_94148_a(font, mc.func_110434_K(), stack, x, y, stack.field_77994_a + "");
         }
      }
   }

   public static float getSwingProgress(EntityLivingBase entity, float partialTicks) {
      float f = Vars.SWING_PROGRESS.get(entity) - Vars.SWING_PROGRESS.getPrev(entity);
      return Vars.SWING_PROGRESS.getPrev(entity) + (f < 0.0F ? ++f : f) * partialTicks;
   }

   public static void renderEnchanted(Runnable render) {
      float ticks = mc.field_71439_g.field_70173_aa + ClientRenderHandler.renderTick;
      mc.func_110434_K().func_110577_a(TextureHelper.RES_ITEM_GLINT);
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
         Vec3.func_72443_a(0.0, 0.0, 0.0),
         Vec3.func_72443_a(0.0, lightning.length, 0.0),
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

   public static void doLightningAura(EntityLivingBase entity, Vec3 color, int density, float spread, float length) {
      float scale = Vars.SCALE.interpolate(entity);

      for (int i = 0; i < density; i++) {
         double d0 = entity.func_70681_au().nextFloat() * 2.0F - 1.0F;
         double d1 = entity.func_70681_au().nextFloat() * 2.0F - 1.0F;
         double d2 = entity.func_70681_au().nextFloat() * 2.0F - 1.0F;
         if (d0 * d0 + d1 * d1 + d2 * d2 >= 1.0) {
            double d3 = d0 * entity.field_70130_N / 4.0 * spread;
            double d4 = (d1 * spread * scale + entity.field_70131_O) / 2.0;
            double d5 = d2 * entity.field_70130_N / 4.0 * spread;
            Lightning lightning = SHHelper.createLightning(color, 0L, length * scale, scale);
            TrailHandler.getLightningData(entity).add(new LightningData(lightning, d3, d4, d5));
         }
      }
   }

   public static void doLightningAura(EntityLivingBase entity, JsonTrail trail) {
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
         Tessellator tessellator = Tessellator.field_78398_a;
         if (SHClientConfig.oldLightning.test() && !ignoreOld) {
            float prevWidth = GL11.glGetFloat(2849);
            if (lineWidth > 0.0F) {
               GL11.glLineWidth(lineWidth);
               tessellator.func_78371_b(3);
               tessellator.func_78369_a((float)color.field_72450_a, (float)color.field_72448_b, (float)color.field_72449_c, alphaStart);
               tessellator.func_78377_a(start.field_72450_a, start.field_72448_b, start.field_72449_c);
               tessellator.func_78369_a((float)color.field_72450_a, (float)color.field_72448_b, (float)color.field_72449_c, alphaEnd);
               tessellator.func_78377_a(end.field_72450_a, end.field_72448_b, end.field_72449_c);
               tessellator.func_78381_a();
            }

            if (innerLineWidth > 0.0F) {
               GL11.glLineWidth(innerLineWidth);
               tessellator.func_78371_b(3);
               tessellator.func_78369_a(1.0F, 1.0F, 1.0F, Math.max(alphaStart - 0.2F, 0.0F));
               tessellator.func_78377_a(start.field_72450_a, start.field_72448_b, start.field_72449_c);
               tessellator.func_78369_a(1.0F, 1.0F, 1.0F, Math.max(alphaEnd - 0.2F, 0.0F));
               tessellator.func_78377_a(end.field_72450_a, end.field_72448_b, end.field_72449_c);
               tessellator.func_78381_a();
            }

            GL11.glLineWidth(prevWidth);
         } else {
            float[] afloat = new float[]{(float)color.field_72450_a, (float)color.field_72448_b, (float)color.field_72449_c};
            double length = start.func_72438_d(end);
            int ao = mc.field_71474_y.field_74348_k;
            int layers = 6 + ao * 3;
            GL11.glPushMatrix();
            GL11.glTranslated(start.field_72450_a, start.field_72448_b, start.field_72449_c);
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

               tessellator.func_78382_b();
               tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], opacityEnd);
               tessellator.func_78377_a(width, width, length);
               tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], opacityStart);
               tessellator.func_78377_a(width, width, 0.0);
               tessellator.func_78377_a(-width, width, 0.0);
               tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], opacityEnd);
               tessellator.func_78377_a(-width, width, length);
               tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], opacityStart);
               tessellator.func_78377_a(-width, -width, 0.0);
               tessellator.func_78377_a(width, -width, 0.0);
               tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], opacityEnd);
               tessellator.func_78377_a(width, -width, length);
               tessellator.func_78377_a(-width, -width, length);
               tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], opacityStart);
               tessellator.func_78377_a(-width, width, 0.0);
               tessellator.func_78377_a(-width, -width, 0.0);
               tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], opacityEnd);
               tessellator.func_78377_a(-width, -width, length);
               tessellator.func_78377_a(-width, width, length);
               tessellator.func_78377_a(width, -width, length);
               tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], opacityStart);
               tessellator.func_78377_a(width, -width, 0.0);
               tessellator.func_78377_a(width, width, 0.0);
               tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], opacityEnd);
               tessellator.func_78377_a(width, width, length);
               tessellator.func_78377_a(width, -width, length);
               tessellator.func_78377_a(width, width, length);
               tessellator.func_78377_a(-width, width, length);
               tessellator.func_78377_a(-width, -width, length);
               tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], opacityStart);
               tessellator.func_78377_a(-width, width, 0.0);
               tessellator.func_78377_a(width, width, 0.0);
               tessellator.func_78377_a(width, -width, 0.0);
               tessellator.func_78377_a(-width, -width, 0.0);
               tessellator.func_78381_a();
            }

            GL11.glPopMatrix();
         }
      }
   }

   public static void renderEnergyStatic(
      RandFunc rand, Vec3 src, Vec3 dst, float width, float innerWidth, double intensity, int segments, Vec3 color, float alpha, float bounds
   ) {
      Tessellator tessellator = Tessellator.field_78398_a;
      bounds /= 16.0F;
      GL11.glPushMatrix();
      GL11.glTranslated(-src.field_72450_a, -src.field_72448_b, -src.field_72449_c);
      SHRenderHelper.faceVec(dst, src);
      GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      double length = src.func_72438_d(dst);
      src = Vec3.func_72443_a(0.0, 0.0, 0.0);

      for (int i = 0; i < segments; i++) {
         float f = (float)i / segments;
         dst = Vec3.func_72443_a(0.0, (i + 1) * length / segments, 0.0);
         if (i < segments - 1) {
            float angle = (float)Math.toRadians(90.0 * intensity) * (1.0F - f);
            dst.func_72440_a(rand.next() * angle);
            dst.func_72442_b(rand.next() * angle);
            dst.func_72446_c(rand.next() * angle);
         } else {
            dst = Vec3.func_72443_a(0.0, length, 0.0);
         }

         dst.field_72450_a = MathHelper.func_151237_a(dst.field_72450_a, -bounds, bounds);
         dst.field_72449_c = MathHelper.func_151237_a(dst.field_72449_c, -bounds, bounds);
         dst.field_72448_b = MathHelper.func_151237_a(dst.field_72448_b, 0.0, length);
         drawLightningLine(src, dst, width, innerWidth, color, 1.0F, alpha, alpha, true);
         src = dst;
      }

      GL11.glPopMatrix();
   }

   public static void renderMuzzleFlash(IIcon icon0, IIcon icon1, float size, float progress, float scale) {
      float f = (float)(1.0 - Math.pow(progress, 5.0));
      float x = scale * MathHelper.func_76126_a((float) Math.PI * f) * 4.0F;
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
      x = scale * MathHelper.func_76126_a((float) Math.PI * progress) * 2.0F * size;
      y = scale * MathHelper.func_76126_a((float) Math.PI * progress * progress) * 40.0F;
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
         if (stack.func_77973_b() instanceof IGun) {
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
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      tessellator.func_78384_a(color, alpha);
      tessellator.func_78377_a(x + width, y, zLevel);
      tessellator.func_78377_a(x, y, zLevel);
      tessellator.func_78377_a(x, y + height, zLevel);
      tessellator.func_78377_a(x + width, y + height, zLevel);
      tessellator.func_78381_a();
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
      OpenGlHelper.func_148821_a(770, 771, 1, 0);
      GL11.glShadeModel(7425);
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      tessellator.func_78369_a(0.0625F, 0.0625F, 0.0625F, 0.4F);
      tessellator.func_78377_a(x + width, y, zLevel);
      tessellator.func_78377_a(x, y, zLevel);
      tessellator.func_78369_a(0.0625F, 0.0625F, 0.0625F, 0.35F);
      tessellator.func_78377_a(x, y + height, zLevel);
      tessellator.func_78377_a(x + width, y + height, zLevel);
      tessellator.func_78381_a();
      GL11.glShadeModel(7424);
      GL11.glDisable(3042);
      GL11.glEnable(3008);
      GL11.glEnable(3553);
      float f = (float)(System.currentTimeMillis() / 1600.0 % 1.0);
      float w = MathHelper.func_76131_a(Math.min(width, height) / 6.0F, 1.0F, 8.0F);
      float s = w * 1.5F;
      float x1 = x + width / 2.0F;
      float y1 = y + height / 2.0F;
      f *= 4.0F;

      for (int i = 0; i < 2; f = (f + 2.0F) % 4.0F) {
         drawUntexturedRect(
            x1 - (w + s) / 2.0F + s * FiskMath.curve(Math.min(f, 1.0F) - MathHelper.func_76131_a(f - 2.0F, 0.0F, 1.0F)),
            y1 - (w + s) / 2.0F + s * FiskMath.curve(MathHelper.func_76131_a(f - 1.0F, 0.0F, 1.0F) - MathHelper.func_76131_a(f - 3.0F, 0.0F, 1.0F)),
            w,
            w,
            zLevel,
            -1
         );
         i++;
      }
   }

   public static void drawOutlinedString(String text, int x, int y, int color, int outlineColor) {
      mc.field_71466_p.func_78276_b(text, x + 1, y, outlineColor);
      mc.field_71466_p.func_78276_b(text, x - 1, y, outlineColor);
      mc.field_71466_p.func_78276_b(text, x, y + 1, outlineColor);
      mc.field_71466_p.func_78276_b(text, x, y - 1, outlineColor);
      mc.field_71466_p.func_78276_b(text, x, y, color);
   }

   public static void drawTexturedModalRect(float x, float y, float zLevel, int u, int v, int w, int h) {
      float f = 0.00390625F;
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      tessellator.func_78374_a(x, y + h, zLevel, u * 0.00390625F, (v + h) * 0.00390625F);
      tessellator.func_78374_a(x + w, y + h, zLevel, (u + w) * 0.00390625F, (v + h) * 0.00390625F);
      tessellator.func_78374_a(x + w, y, zLevel, (u + w) * 0.00390625F, v * 0.00390625F);
      tessellator.func_78374_a(x, y, zLevel, u * 0.00390625F, v * 0.00390625F);
      tessellator.func_78381_a();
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
