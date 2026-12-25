package com.fiskmods.heroes.client.gui.nodes;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.fabricator.NodeIcon;
import com.fiskmods.heroes.common.fabricator.PriceType;
import com.google.common.collect.LinkedListMultimap;
import java.util.Collections;
import java.util.List;
import com.fiskmods.heroes.client.compat.util.vector.Point2f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderItem;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.client.compat.GL11;

public class NodeBranch extends Node {
   private final List<Node> clipped;

   public NodeBranch(List<Node> list) {
      super(new NodeBranch.Impl(list.size()));
      this.clipped = list;
   }

   @Override
   public boolean canInteractWith() {
      return false;
   }

   @Override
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
      boolean unlocked = true;
      boolean unlockable = false;
      this.isHovering = this == tree.hovered();

      for (Node node : this.clipped) {
         FabricatorData.NodeEntry e = node.entry.get(mc.player);
         if (!e.isUnlocked()) {
            unlocked = false;
            if (!unlockable && e.canUnlock(mc.player)) {
               unlockable = true;
            }
         }

         if (this.isHovering) {
            node.highlightedBy = this;
         }
      }

      int[] colors = this.getNodeColors(unlockable ? 1 : (unlocked ? 2 : 0), ticks);
      float s = 1.0F + 0.15F * this.getHoverTimer();

      for (Point2f p : this.positions) {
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

         drawBackground(colors, zLevel);
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         GL11.glDisable(3042);
         GL11.glTranslatef(0.0F, 0.0F, 300.0F * nav);
         drawForeground(parent, itemRender, this.entry, unlockable || unlocked, zLevel, mc, fontRenderer);
         if (!unlocked) {
            GL11.glEnable(3008);
            mc.getTextureManager().bindTexture(HudElement.WIDGETS);
            parent.drawTexturedModalRect(5, 4, 36, 42, 7, 7);
         }

         GL11.glAlphaFunc(516, 0.1F);
         GL11.glPopMatrix();
      }
   }

   @Override
   public int compareTo(Node o) {
      return -1;
   }

   private static class Impl extends FabricatorNode {
      public Impl(int i) {
         super(
            null,
            new ChatComponentTranslation("gui.suit_database.branch", new Object[]{i}),
            null,
            new NodeIcon(null, null, "..."),
            false,
            false,
            false,
            Collections.EMPTY_SET,
            LinkedListMultimap.create(),
            new int[PriceType.values().length]
         );
      }
   }
}
