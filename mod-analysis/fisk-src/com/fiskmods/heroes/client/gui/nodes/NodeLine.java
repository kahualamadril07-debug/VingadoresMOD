package com.fiskmods.heroes.client.gui.nodes;

import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.util.SHRenderHelper;
import javax.vecmath.Point2f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class NodeLine implements FabricatorColors {
   public final Node parent;
   public final Node child;
   public final Point2f p1;
   public final Point2f p2;

   public NodeLine(Node parent, Node child, Point2f p1, Point2f p2) {
      this.parent = parent;
      this.child = child;
      this.p1 = p1;
      this.p2 = p2;
   }

   public void drawLine(float zLevel, float nav, float ticks, Minecraft mc) {
      Tessellator tessellator = Tessellator.field_78398_a;
      FabricatorData.NodeEntry e = this.child.entry.get(mc.field_71439_g);
      int color = 3556423;
      if (e.isUnlocked()) {
         color = 7581884;
      } else if (e.canUnlock(mc.field_71439_g)) {
         color = SHRenderHelper.blend(10606234, 4683585, MathHelper.func_76126_a((float)((ticks + 7.0F) / 20.0F * Math.PI)) / 2.0F + 0.5F);
      }

      double a = Math.atan2(this.p2.x - this.p1.x, this.p2.y - this.p1.y);
      float sa = (float)Math.sin(a);
      float ca = (float)Math.cos(a);
      float sa2 = (float)Math.sin(a + (Math.PI / 2)) * 0.5F;
      float ca2 = (float)Math.cos(a + (Math.PI / 2)) * 0.5F;
      float p = 0.375F;
      float f = 5.0F;
      Point2f p30 = new Point2f(this.p1.x + sa * 27.712812F * 0.5F, this.p1.y + ca * 27.712812F * 0.5F);
      Point2f p31 = new Point2f(p30.x + (sa + sa2) * f, p30.y + (ca + ca2) * f);
      Point2f p32 = new Point2f(p30.x + (sa - sa2) * f, p30.y + (ca - ca2) * f);
      GL11.glDisable(3553);
      tessellator.func_78371_b(3);
      tessellator.func_78378_d(color);
      tessellator.func_78377_a(this.p1.x * nav, this.p1.y * nav, zLevel);
      tessellator.func_78377_a(this.p2.x * nav, this.p2.y * nav, zLevel);
      tessellator.func_78381_a();
      tessellator.func_78371_b(4);
      tessellator.func_78378_d(color);
      tessellator.func_78377_a(p32.x * nav, p32.y * nav, zLevel);
      tessellator.func_78377_a(p31.x * nav, p31.y * nav, zLevel);
      tessellator.func_78377_a(p30.x * nav, p30.y * nav, zLevel);
      tessellator.func_78381_a();
      GL11.glEnable(3553);
   }
}
