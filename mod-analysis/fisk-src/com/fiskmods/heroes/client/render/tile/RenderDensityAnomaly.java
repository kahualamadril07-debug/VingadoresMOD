package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.common.block.BlockDensityAnomaly;
import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public class RenderDensityAnomaly extends TileEntitySpecialRenderer {
   private RenderBlocks renderBlocks;

   public RenderDensityAnomaly() {
   }

   public void render(TileEntityDensityAnomaly tile, double x, double y, double z, float partialTicks) {
      Tessellator tessellator = Tessellator.field_78398_a;
      BlockDensityAnomaly.CoreType type = BlockDensityAnomaly.CoreType.get(tile.func_145832_p());
      float f = type == BlockDensityAnomaly.CoreType.WHITE ? MathHelper.func_76131_a(tile.gravity / 2.0F, 0.0F, 1.0F) * 5.0F / 16.0F : 0.0F;
      tessellator.func_78382_b();
      tessellator.func_78373_b(x - tile.field_145851_c, y - tile.field_145848_d, z - tile.field_145849_e);
      tessellator.func_78386_a(1.0F, 1.0F, 1.0F);
      this.renderBlocks.func_147753_b(f > 0.0F);
      this.renderBlocks.func_147782_a(f, f, f, 1.0F - f, 1.0F - f, 1.0F - f);
      BlockDensityAnomaly.renderPass = 1;
      this.renderBlocks.func_147784_q(tile.func_145838_q(), tile.field_145851_c, tile.field_145848_d, tile.field_145849_e);
      BlockDensityAnomaly.renderPass = 0;
      this.renderBlocks.func_147784_q(tile.func_145838_q(), tile.field_145851_c, tile.field_145848_d, tile.field_145849_e);
      RenderHelper.func_74518_a();
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3042);
      GL11.glDisable(2884);
      if (Minecraft.func_71379_u()) {
         GL11.glShadeModel(7425);
      } else {
         GL11.glShadeModel(7424);
      }

      this.func_147499_a(TextureMap.field_110575_b);
      tessellator.func_78381_a();
      tessellator.func_78373_b(0.0, 0.0, 0.0);
      RenderHelper.func_74519_b();
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y + 0.5F, (float)z + 0.5F);
      GL11.glScalef(1.0F, -1.0F, -1.0F);
      f = 0.5F - f;

      for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
         ItemStack stack = tile.func_70301_a(dir.ordinal());
         if (stack != null) {
            int passes = stack.func_77973_b().func_77623_v() ? stack.func_77973_b().getRenderPasses(stack.func_77960_j()) : 1;
            this.func_147499_a(TextureMap.field_110576_c);
            TextureUtil.func_152777_a(false, false, 1.0F);
            GL11.glPushMatrix();
            GL11.glEnable(32826);
            GL11.glScalef(-1.0F, -1.0F, 1.0F);
            GL11.glTranslatef(0.0F, dir.offsetY != 0 ? f * dir.offsetY : 0.0F, 0.0F);
            if (dir.offsetY != 0) {
               GL11.glRotatef(90 * dir.offsetY, 1.0F, 0.0F, 0.0F);
            } else {
               GL11.glRotatef(90 * new int[]{0, 0, 2, 0, 3, 1}[dir.ordinal()], 0.0F, 1.0F, 0.0F);
            }

            GL11.glTranslatef(-0.5F, -0.5F, -(dir.offsetY == 0 ? f : 0.0F));

            for (int pass = 0; pass < passes; pass++) {
               IIcon icon = stack.func_77973_b().getIcon(stack, pass);
               if (icon == null) {
                  icon = ((TextureMap)Minecraft.func_71410_x().func_110434_K().func_110581_b(TextureMap.field_110576_c)).func_110572_b("missingno");
               }

               SHRenderHelper.applyColorFromItemStack(stack, pass);
               ItemRenderer.func_78439_a(
                  tessellator,
                  icon.func_94212_f(),
                  icon.func_94206_g(),
                  icon.func_94209_e(),
                  icon.func_94210_h(),
                  icon.func_94211_a(),
                  icon.func_94216_b(),
                  0.0625F
               );
            }

            GL11.glDisable(32826);
            GL11.glPopMatrix();
            TextureUtil.func_147945_b();
         }
      }

      GL11.glPopMatrix();
   }

   public void func_147496_a(World world) {
      this.renderBlocks = new RenderBlocks(world);
   }

   public void func_147500_a(TileEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityDensityAnomaly)tile, x, y, z, partialTicks);
   }
}
