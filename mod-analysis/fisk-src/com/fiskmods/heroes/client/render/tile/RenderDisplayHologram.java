package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.common.RandFunc;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.EntityDisplayHologramClient;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.nio.Buffer;
import java.nio.DoubleBuffer;
import java.util.Random;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class RenderDisplayHologram extends TileEntitySpecialRenderer {
   private final Random rand = new Random();

   public RenderDisplayHologram() {
   }

   public void render(TileEntityDisplayHologram tile, double x, double y, double z, float partialTicks) {
      int metadata = 0;
      if (tile.func_145831_w() != null) {
         metadata = tile.func_145832_p();
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y + 1.49F + 0.0625F, (float)z + 0.5F);
      GL11.glScalef(1.0F, -1.0F, -1.0F);

      try {
         float f = SHRenderHelper.interpolate(tile.transitionTimer, tile.prevTransitionTimer);
         if (tile.fakePlayer != null
            && (tile.interferenceTicks > 0 || !tile.isRedstonePowered())
            && (f > 0.0F || FiskServerUtils.nonNull(tile.getItemStacks()) != null)) {
            float yaw = SHRenderHelper.interpolate(tile.fakePlayer.field_70177_z, tile.fakePlayer.field_70126_B);
            GL11.glPushMatrix();
            GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, -1.5F, 0.0F);
            GL11.glRotatef(-tile.rotation - yaw, 0.0F, 1.0F, 0.0F);
            float scale;
            if (tile.normalizeScale && (scale = Vars.SCALE.interpolate(tile.fakePlayer)) != 1.0F) {
               GL11.glScalef(1.0F / scale, 1.0F / scale, 1.0F / scale);
            }

            if (tile.hasInterference) {
               this.rand.setSeed(1488142959442540L + (long)(tile.fakePlayer.field_70173_aa * 0.75) * 44133L);
               GL11.glColorMask(this.rand.nextFloat() < 0.8F, this.rand.nextFloat() < 0.8F, this.rand.nextFloat() < 0.8F, false);
               this.renderPlayer(tile, partialTicks);
               GL11.glColorMask(true, true, true, true);
            } else if (!tile.isRedstonePowered()) {
               this.renderPlayer(tile, partialTicks);
            }

            GL11.glPopMatrix();
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

      GL11.glPopMatrix();
   }

   private void renderPlayer(TileEntityDisplayHologram tile, float partialTicks) {
      float f = SHRenderHelper.interpolate(tile.transitionTimer, tile.prevTransitionTimer);
      if (f == 0.0F) {
         ((EntityDisplayHologramClient)tile.fakePlayer).update(tile.getItemStacks());
         RenderManager.field_78727_a.func_147940_a(tile.fakePlayer, 0.0, 0.0, 0.0, 0.0F, partialTicks);
      } else {
         RandFunc r = RandFunc.INSTANCE;
         r.set(tile.fakePlayer.field_70173_aa);
         float prog = FiskMath.curve(f) * tile.fakePlayer.field_70131_O * 1.5F;
         float f1 = 0.1F * MathHelper.func_76126_a((float)(f * f * Math.PI));
         GL11.glPushMatrix();
         GL11.glTranslatef(r.next() * f, 0.0F, 0.0F);
         GL11.glEnable(12288);
         GL11.glClipPlane(12288, this.newBuffer(-prog, 0.0, 1.0, 0.0));
         ((EntityDisplayHologramClient)tile.fakePlayer).update(tile.getTransitionInventory());
         RenderManager.field_78727_a.func_147940_a(tile.fakePlayer, 0.0, 0.0, 0.0, 0.0F, partialTicks);
         GL11.glDisable(12288);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslatef(r.next() * f1, 0.0F, 0.0F);
         GL11.glEnable(12288);
         GL11.glClipPlane(12288, this.newBuffer(prog, 0.0, -1.0, 0.0));
         ((EntityDisplayHologramClient)tile.fakePlayer).update(tile.getItemStacks());
         RenderManager.field_78727_a.func_147940_a(tile.fakePlayer, 0.0, 0.0, 0.0, 0.0F, partialTicks);
         GL11.glDisable(12288);
         GL11.glPopMatrix();
      }
   }

   private DoubleBuffer newBuffer(double offset, double x, double y, double z) {
      DoubleBuffer buf = BufferUtils.createDoubleBuffer(8).put(new double[]{x, y, z, offset});
      ((Buffer)buf).flip();
      return buf;
   }

   public void func_147500_a(TileEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityDisplayHologram)tile, x, y, z, partialTicks);
   }
}
