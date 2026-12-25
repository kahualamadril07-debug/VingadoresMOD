package com.fiskmods.heroes.client.gui.nodes;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import com.fiskmods.heroes.client.compat.util.vector.Point2f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.RenderItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.client.compat.GL11;

public class Node implements Comparable<Node>, FabricatorColors {
   public static final Comparator<Node> COMPARING_SUIT = Comparator.comparing(t -> t.entry.getSuit(), Comparator.nullsFirst(Hero::compareTo));
   public static final Comparator<Node> COMPARING_NAME = Comparator.comparing(t -> t.entry.getLocalizedName());
   private static final Comparator<Node> COMPARATOR = COMPARING_SUIT.thenComparing(COMPARING_NAME);
   public static final float SIZE = 24.0F;
   public static final float HEIGHT = 27.712812F;
   protected static final float[] SCALES = new float[]{1.0F, 0.9F, 0.8F};
   public final List<Node> parents = new ArrayList<>();
   public final List<Node> children = new ArrayList<>();
   public final List<Point2f> positions = new ArrayList<>();
   public final List<GuiParticle> particles = new ArrayList<>();
   public final FabricatorNode entry;
   protected boolean isHovering;
   protected float hover;
   protected float prevHover;
   protected int hoverIndex = -1;
   public Node highlightedBy;

   public Node(FabricatorNode node) {
      this.entry = node;
   }

   public void reset() {
      this.positions.clear();
   }

   public void addChild(Node child) {
      child.parents.add(this);
      child.parents.sort(null);
      this.children.add(child);
      this.children.sort(null);
   }

   public boolean canInteractWith() {
      return true;
   }

   public int getParentTreeWidth() {
      return this.parents.isEmpty() ? 1 : this.parents.stream().mapToInt(Node::getParentTreeWidth).sum();
   }

   public int getParentTreeWidth(Map<Node, Pair<Integer, List<Node>>> width, List<Node> clipped) {
      if (width.containsKey(this)) {
         clipped.add(this);
         return 0;
      } else if (this.parents.isEmpty()) {
         width.put(this, Pair.of(1, Collections.EMPTY_LIST));
         return 1;
      } else {
         List<Node> list = new ArrayList<>();
         int i = this.parents.stream().mapToInt(t -> t.getParentTreeWidth(width, list)).sum();
         int var5;
         width.put(this, Pair.of(var5 = !list.isEmpty() ? i + 1 : i, list));
         return var5;
      }
   }

   public void forEachGrandparent(Consumer<Node> c) {
      for (Node parent : this.parents) {
         c.accept(parent);
         parent.forEachGrandparent(c);
      }
   }

   public void update() {
      this.prevHover = this.hover;
      this.hover = this.hover + ((this.isHovering ? 1 : 0) - this.hover) / 2.5F;
      this.particles.removeIf(GuiParticle::update);
   }

   protected int getHoverColor(int normal, int hovered) {
      return SHRenderHelper.blend(normal, hovered, SHRenderHelper.interpolate(this.hover, this.prevHover));
   }

   public int hoverIndex() {
      return this.hoverIndex;
   }

   public boolean calculateHover(float mouseX, float mouseY) {
      this.hoverIndex = -1;

      for (int i = 0; i < this.positions.size(); i++) {
         Point2f p = this.positions.get(i);
         if (mouseX >= p.x - 12.0F && mouseX < p.x + 12.0F && mouseY >= p.y - 13.856406F && mouseY < p.y + 13.856406F) {
            this.hoverIndex = i;
            return true;
         }
      }

      return false;
   }

   public float getHoverTimer() {
      return SHRenderHelper.interpolate(this.hover, this.prevHover);
   }

   public int[] getNodeColors(int status, float ticks) {
      int[] colors = new int[3];
      if (status == 2) {
         colors[1] = 11400191;
         colors[2] = this.getHoverColor(4615027, 7054253);
      } else if (status == 1) {
         colors[1] = SHRenderHelper.blend(10606234, 4683585, Mth.sin((float)(ticks / 20.0F * Math.PI)) / 2.0F + 0.5F);
         colors[2] = this.getHoverColor(3358513, 7440748);
      } else {
         colors[1] = 3556423;
         colors[2] = this.getHoverColor(2107434, 5334120);
      }

      return colors;
   }

   public void drawNode(
      GuiHeroTree parent,
      NodeTree tree,
      RenderItem itemRender,
      float zLevel,
      float nav,
      float ticks,
      float partialTicks,
      Minecraft mc,
      Font fontRenderer
   ) {
      FabricatorData.NodeEntry e = this.entry.get(mc.player);
      boolean unlockable = e.canUnlock(mc.player);
      int[] colors = this.getNodeColors(unlockable ? 1 : (e.isUnlocked() ? 2 : 0), ticks);
      this.isHovering = this == tree.hovered();
      colors[0] = this == parent.sidebar.selected()
         ? SHRenderHelper.blend(-1, 9539985, Mth.sin((float)(ticks / 10.0F * Math.PI)) / 2.0F + 0.5F)
         : 0;
      float hover = this.getHoverTimer();
      if (this.highlightedBy != null) {
         float f = this.highlightedBy.getHoverTimer();
         colors[1] = SHRenderHelper.blend(colors[1], 16179847, f);
         colors[2] = SHRenderHelper.blend(colors[2], 6511678, f);
         hover = Math.max(hover, f);
      }

      float s = 1.0F + 0.15F * hover;

      for (Point2f p : this.positions) {
         float f1 = 0.0F;
         float f2 = 0.0F;
         int[] af = null;
         if (unlockable && this == parent.sidebar.selected() && (f1 = parent.getUnlockTimer()) > 0.0F) {
            af = this.getNodeColors(2, ticks);
            s -= Mth.sin((float)(Math.PI * f1)) * 0.1F;
            f2 = FiskMath.curve(Math.max(f1 - 0.333F, 0.0F) * 1.5F);
            f1 = FiskMath.curve(Math.min(f1 * 2.0F, 1.0F));
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(p.x * nav, p.y * nav, (this == tree.focused() ? 100 : 0) + (s > 1.0F ? (this.isHovering ? 200 : 100) : 0) * nav);
         GL11.glEnable(3042);
         GL11.glEnable(3008);
         GL11.glDisable(3553);
         GL11.glAlphaFunc(516, 0.003921569F);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glShadeModel(7425);
         if (s != 1.0F) {
            GL11.glScalef(s, s, s);
         }

         drawBackground(colors, af, f1, f2, zLevel);

         for (GuiParticle gp : this.particles) {
            float f = gp.getTimer(partialTicks);
            int a1 = Math.round(127.0F * Mth.sin((float)(Math.PI * f)));
            int a2 = 0;
            drawHexagon(f * 1.5F, zLevel, 11400191, 11400191, a1, a2);
         }

         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         GL11.glDisable(3042);
         GL11.glTranslatef(0.0F, 0.0F, 300.0F * nav);
         drawForeground(parent, itemRender, this.entry, unlockable || e.isUnlocked(), zLevel, mc, fontRenderer);
         if (!e.isUnlocked()) {
            GL11.glEnable(3008);
            mc.getTextureManager().bindTexture(HudElement.WIDGETS);
            if (f1 > 0.0F) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F - f1 * f1);
               GL11.glPushMatrix();
               GL11.glTranslatef(5.0F + f1 * 8.0F, 4.0F - f1 * 4.0F, 0.0F);
               GL11.glRotatef(65.0F * f1, 0.0F, 0.0F, 1.0F);
               parent.drawTexturedModalRect(0, 0, 36, 42, 7, 3);
               GL11.glPopMatrix();
               GL11.glPushMatrix();
               GL11.glTranslatef(5.0F + f1 * 2.0F, 7.0F + f1 * 4.0F, 0.0F);
               GL11.glRotatef(-20.0F * f1, 0.0F, 0.0F, 1.0F);
               parent.drawTexturedModalRect(0, 0, 36, 45, 7, 4);
               GL11.glPopMatrix();
            } else {
               parent.drawTexturedModalRect(5, 4, 36, 42, 7, 7);
            }
         }

         GL11.glAlphaFunc(516, 0.1F);
         GL11.glPopMatrix();
      }
   }

   public static void drawForeground(
      Gui parent, RenderItem itemRender, FabricatorNode entry, boolean shown, float zLevel, Minecraft mc, Font fontRenderer
   ) {
      if (entry.getIcon() != null) {
         ItemStack stack = entry.getIcon().stack;
         if (stack != null) {
            if (!(itemRender.renderWithColor = stack.getItem().requiresMultipleRenderPasses())) {
               float f = shown ? 1.0F : 0.5F;
               GL11.glColor4f(f, f, f, 1.0F);
            }

            SHRenderHelper.setupRenderItemIntoGUI();
            itemRender.renderItemIntoGUI(fontRenderer, mc.getTextureManager(), stack, -8, -8);
            itemRender.renderWithColor = true;
            SHRenderHelper.finishRenderItemIntoGUI();
         } else {
            Tessellator tessellator = Tessellator.instance;
            int c = shown ? -1 : 8421504;
            if (entry.getIcon().texture != null) {
               mc.getTextureManager().bindTexture(entry.getIcon().texture);
               tessellator.startDrawingQuads();
               tessellator.setColorOpaque_I(c);
               tessellator.addVertexWithUV(-8.0, 8.0, zLevel, 0.0, 1.0);
               tessellator.addVertexWithUV(8.0, 8.0, zLevel, 1.0, 1.0);
               tessellator.addVertexWithUV(8.0, -8.0, zLevel, 1.0, 0.0);
               tessellator.addVertexWithUV(-8.0, -8.0, zLevel, 0.0, 0.0);
               tessellator.draw();
            } else if (entry.getIcon().text != null) {
               parent.drawCenteredString(fontRenderer, entry.getIcon().text, 0, -4, c);
            }
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3042);
      }
   }

   public static void drawBackground(int[] colors, float zLevel) {
      drawBackground(colors, null, 0.0F, 0.0F, zLevel);
   }

   public static void drawBackground(int[] colors, int[] af, float f1, float f2, float zLevel) {
      for (int i = 0; i < colors.length; i++) {
         float scale = SCALES[i];

         for (int j = 0; j < (i != 0 && af != null ? 2 : 1); j++) {
            int c1 = (j == 0 ? colors : af)[i];
            int a1 = 255;
            if (j > 0) {
               a1 = (int)(a1 * f2);
               scale *= f1;
            }

            drawHexagon(scale, zLevel, c1, SHRenderHelper.blend(c1, 0, 0.33F), a1, 255);
         }
      }
   }

   public static void drawHexagon(float scale, float z, int c1, int c2, int a1, int a2) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawing(4);
      tessellator.setColorRGBA_I(c1, a1);
      tessellator.addVertex(0.0, -13.856406F * scale, z);
      tessellator.setColorRGBA_I(c2, a2);
      tessellator.addVertex(0.0, 0.0, z);
      tessellator.setColorRGBA_I(c1, a1);
      tessellator.addVertex(12.0F * scale, -6.928203F * scale, z);
      tessellator.addVertex(12.0F * scale, -6.928203F * scale, z);
      tessellator.setColorRGBA_I(c2, a2);
      tessellator.addVertex(0.0, 0.0, z);
      tessellator.setColorRGBA_I(c1, a1);
      tessellator.addVertex(12.0F * scale, 6.928203F * scale, z);
      tessellator.addVertex(12.0F * scale, 6.928203F * scale, z);
      tessellator.setColorRGBA_I(c2, a2);
      tessellator.addVertex(0.0, 0.0, z);
      tessellator.setColorRGBA_I(c1, a1);
      tessellator.addVertex(0.0, 13.856406F * scale, z);
      tessellator.addVertex(0.0, 13.856406F * scale, z);
      tessellator.setColorRGBA_I(c2, a2);
      tessellator.addVertex(0.0, 0.0, z);
      tessellator.setColorRGBA_I(c1, a1);
      tessellator.addVertex(-12.0F * scale, 6.928203F * scale, z);
      tessellator.addVertex(-12.0F * scale, 6.928203F * scale, z);
      tessellator.setColorRGBA_I(c2, a2);
      tessellator.addVertex(0.0, 0.0, z);
      tessellator.setColorRGBA_I(c1, a1);
      tessellator.addVertex(-12.0F * scale, -6.928203F * scale, z);
      tessellator.addVertex(-12.0F * scale, -6.928203F * scale, z);
      tessellator.setColorRGBA_I(c2, a2);
      tessellator.addVertex(0.0, 0.0, z);
      tessellator.setColorRGBA_I(c1, a1);
      tessellator.addVertex(0.0, -13.856406F * scale, z);
      tessellator.draw();
   }

   public int compareTo(Node o) {
      return COMPARATOR.compare(this, o);
   }
}
