package com.fiskmods.heroes.client.gui.nodes;

import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.fabricator.FabricatorRegistry;
import com.fiskmods.heroes.common.predicate.NodeSelector;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.awt.geom.Rectangle2D.Float;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.function.Predicate;
import javax.vecmath.Point2f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class NodeTree extends Gui implements FabricatorColors {
   private final Set<Node> nodes = new TreeSet<>();
   private final List<Node> allNodes = new ArrayList<>();
   private final List<NodeLine> lines = new ArrayList<>();
   private final LinkedList<Pair<Node, NodeTree.OverviewType>> navHistory = new LinkedList<>();
   private Node focused;
   private Node hovered;
   private Float bounds;
   private NodeTree.OverviewType overview;
   private float panX;
   private float prevPanX;
   private float panY;
   private float prevPanY;
   private float panTargetX;
   private float panTargetY;
   private float zoom = 1.0F;
   private float prevZoom;
   private int zoomTarget;
   private boolean isNavigating;
   private float navTimer = 1.0F;
   private float prevNavTimer;
   private boolean clicked;
   private boolean prevClicked;
   private int prevMouseX;
   private int prevMouseY;
   private final GuiHeroTree parent;

   public NodeTree(GuiHeroTree parent) {
      this.parent = parent;
   }

   public void onResized() {
      if (this.bounds != null) {
         this.panTargetY = MathHelper.func_76131_a(this.panTargetY, -this.parent.field_146295_m / 3, this.parent.field_146295_m / 3);
         if (this.panTargetY < -this.parent.field_146295_m / 2 + 54) {
            this.panTargetY = -this.parent.field_146295_m / 2 + 54;
         }
      }
   }

   public void initNodes() {
      this.nodes.forEach(Node::reset);
      this.nodes.clear();
      this.lines.clear();
      float minX = 0.0F;
      float minY = 13.856406F;
      float maxX = 0.0F;
      float maxY = 0.0F;
      this.bounds = null;
      if (this.focused != null && this.overview == null) {
         Point2f p = new Point2f();
         this.nodes.add(this.focused);
         this.focused.positions.add(p);
         this.calculateParentPos(this.focused, p);
         this.calculateChildPos(this.focused);

         for (Node node : this.nodes) {
            for (Point2f p1 : node.positions) {
               minX = Math.min(minX, p1.x + 12.0F);
               minY = Math.min(minY, p1.y + 13.856406F);
               maxX = Math.max(maxX, p1.x - 12.0F);
               maxY = Math.max(maxY, p1.y - 13.856406F);
            }
         }
      } else {
         EntityPlayer player = Minecraft.func_71410_x().field_71439_g;
         Map<String, Node> map = new HashMap<>();
         this.allNodes.clear();

         for (Entry<String, FabricatorNode> e : FabricatorRegistry.map().entrySet()) {
            Node node = new Node(e.getValue());
            FabricatorData.NodeEntry entry;
            if (!node.entry.hideUntilAvailable || (entry = node.entry.get(player)).isUnlocked() || entry.canUnlock(player)) {
               this.allNodes.add(node);
               map.put(e.getKey(), node);
            }
         }

         this.allNodes.sort(null);

         for (Node node : this.allNodes) {
            for (String key : node.entry.requirements) {
               Node parent = map.get(key);
               if (parent != null) {
                  parent.addChild(node);
               }
            }

            if (this.overview == null
               ? node.entry.isLevelable
               : this.overview.pred.test(node) && NodeSelector.matches(node.entry, this.parent.searchBox.getText())) {
               this.nodes.add(node);
            }
         }

         if (this.overview != null) {
            float size = this.nodes.size();
            int num = 1;
            int i = 0;

            while (num < 15 && Math.min(size / num * 3.0F, size) > num) {
               num++;
            }

            float maxW = num * 24.0F / 2.0F + 6.0F;
            float y = 0.0F;
            boolean flag = false;
            minX = -maxW + 12.0F;
            minY = y + 13.856406F;
            maxX = maxW - 12.0F;

            for (Node node : this.nodes) {
               node.positions.add(new Point2f((i + (flag ? 1.0F : 0.5F)) * 24.0F - maxW, y));
               if (++i >= num) {
                  i = 0;
                  y += 20.784609F;
                  flag = !flag;
               }
            }

            maxY = y - 13.856406F;
         } else {
            float s = 30.0F;
            float dist = Math.max((float)(s * this.nodes.size() / 2.0F / Math.PI), s);
            int i = 0;

            for (Node node : this.nodes) {
               float a = (float)Math.toRadians(i * 360.0F / this.nodes.size() - 90.0F);
               float x = MathHelper.func_76134_b(a) * dist;
               float y = MathHelper.func_76126_a(a) * dist;
               node.positions.add(new Point2f(x, y));
               minX = Math.min(minX, x + 12.0F);
               minY = Math.min(minY, y + 13.856406F);
               maxX = Math.max(maxX, x - 12.0F);
               maxY = Math.max(maxY, y - 13.856406F);
               i++;
            }
         }
      }

      this.bounds = new Float(minX, minY, maxX - minX, maxY - minY);
      if (this.bounds != null) {
         this.panTargetX = 0.0F;
         this.panTargetY = MathHelper.func_76131_a(-this.bounds.y - this.bounds.height / 2.0F, -this.parent.field_146295_m / 3, this.parent.field_146295_m / 3);
         this.onResized();
      }
   }

   private void calculateParentPos(Node node, Point2f lastPos, Map<Node, Pair<Integer, List<Node>>> map, List<Node> clipped) {
      if (!node.parents.isEmpty()) {
         float s = 30.0F;
         float y = 43.0F;
         float totalWidth = 0.0F;
         boolean prune = SHClientConfig.databaseBranchPruning.getBoolean();
         List<Node> parents;
         if (!prune) {
            parents = node.parents;

            for (Node parent : node.parents) {
               totalWidth += parent.getParentTreeWidth() * s;
            }
         } else {
            Map<Node, Pair<Integer, List<Node>>> mapCopy = new HashMap<>(map);
            parents = new ArrayList<>();

            for (Node parent : node.parents) {
               Pair<Integer, List<Node>> p = mapCopy.remove(parent);
               if (p != null) {
                  parents.add(parent);
                  parent.forEachGrandparent(mapCopy::remove);
                  totalWidth += p.getKey().intValue() * s;
               }
            }

            if (clipped != null && !clipped.isEmpty()) {
               totalWidth += s;
            }
         }

         float x = -totalWidth / 2.0F;

         for (Node parent : parents) {
            Pair<Integer, List<Node>> pair = null;
            float w = (prune ? (pair = map.remove(parent)).getKey() : parent.getParentTreeWidth()) * s / 2.0F;
            x += w;
            Point2f p = new Point2f(lastPos.x + x, lastPos.y + y);
            this.lines.add(new NodeLine(parent, node, lastPos, p));
            this.nodes.add(parent);
            parent.positions.add(p);
            this.calculateParentPos(parent, p, map, pair != null ? pair.getValue() : Collections.EMPTY_LIST);
            x += w;
         }

         if (clipped != null && !clipped.isEmpty()) {
            Node branch = new NodeBranch(clipped);
            Point2f p = new Point2f(lastPos.x + x + s / 2.0F, lastPos.y + y);
            this.lines.add(new NodeLine(branch, node, lastPos, p));
            this.nodes.add(branch);
            branch.positions.add(p);
         }
      }
   }

   private void calculateParentPos(Node node, Point2f lastPos) {
      Map<Node, Pair<Integer, List<Node>>> map = null;
      List<Node> clipped = null;
      if (SHClientConfig.databaseBranchPruning.getBoolean()) {
         node.getParentTreeWidth(map = new HashMap<>(), clipped = new ArrayList<>());
      }

      this.calculateParentPos(node, lastPos, map, clipped);
   }

   private void calculateChildPos(Node node) {
      if (!node.children.isEmpty()) {
         if (node.children.size() > (node.parents.isEmpty() ? 16 : 8)) {
            float maxW = MathHelper.func_76141_d(MathHelper.func_76129_c(node.children.size())) * 24.0F / 2.0F;
            float left = -maxW - 6.0F;
            float x = left;
            float y = -43.0F;
            boolean flag = false;

            for (Node child : node.children) {
               Point2f p = new Point2f(x + (flag ? 12.0F : 0.0F), y);
               child.positions.add(p);
               this.lines.add(new NodeLine(node, child, p, new Point2f()));
               this.nodes.add(child);
               x += 24.0F;
               if (x > maxW) {
                  x = left;
                  y -= 20.784609F;
                  flag = !flag;
               }
            }
         } else {
            float s = 30.0F;
            float maxAngle;
            if (node.parents.isEmpty() && node.children.size() > 4) {
               maxAngle = 360.0F;
            } else {
               maxAngle = 112.5F * Math.min(node.children.size(), 4) / 3.0F;
            }

            float angleOffset = 90.0F + maxAngle / 2.0F;
            float dist = Math.max((float)(s * node.children.size() / Math.PI * 180.0 / maxAngle), s);

            for (int i = 0; i < node.children.size(); i++) {
               Node child = node.children.get(i);
               float a = (float)Math.toRadians((i + 0.5F) * maxAngle / node.children.size() - angleOffset);
               float x = MathHelper.func_76134_b(a) * dist;
               float y = MathHelper.func_76126_a(a) * dist;
               Point2f p = new Point2f(x, y);
               child.positions.add(p);
               this.lines.add(new NodeLine(node, child, p, new Point2f()));
               this.nodes.add(child);
            }
         }
      }
   }

   public void update() {
      this.prevNavTimer = this.navTimer;
      this.prevPanX = this.panX;
      this.prevPanY = this.panY;
      this.prevZoom = this.zoom;
      float f = 0.16666667F;
      if (this.isNavigating) {
         if (this.navTimer >= 1.0F) {
            this.isNavigating = false;
            this.initNodes();
         }

         if (this.navTimer < 1.0F) {
            this.navTimer += f;
         }
      } else if (this.navTimer > 0.0F) {
         this.navTimer -= f;
      }

      this.zoom = this.zoom + (1.0F + this.zoomTarget * 0.25F - this.zoom) / 4.0F;
      this.panX = this.panX + (this.panTargetX - this.panX) / 3.0F;
      this.panY = this.panY + (this.panTargetY - this.panY) / 3.0F;
      this.nodes.forEach(Node::update);
   }

   public void resetNavigation(NodeTree.OverviewType type) {
      if (!this.isNavigating && (this.overview != type || type == null && this.focused != null)) {
         this.focus(null, true);
         this.overview = type;
         this.parent.sidebar.select(null);
      }
   }

   public void resetNavigation(int type) {
      this.resetNavigation(type < 0 ? null : NodeTree.OverviewType.values()[type]);
   }

   public boolean navigateTo(Node node) {
      if (!this.isNavigating && node != this.focused) {
         this.focus(node, true);
         this.overview = null;
         return true;
      } else {
         return false;
      }
   }

   public boolean canGoBack() {
      return !this.navHistory.isEmpty();
   }

   public void navigateBack() {
      if (!this.navHistory.isEmpty()) {
         Pair<Node, NodeTree.OverviewType> p = this.navHistory.pollLast();
         if (p != null) {
            this.focus(p.getKey(), false);
            if ((this.overview = p.getValue()) != null) {
               this.parent.sidebar.select(null);
            }
         }
      }
   }

   public void focus(Node node, boolean save) {
      if (save) {
         this.navHistory.add(Pair.of(this.focused, this.overview));
      }

      this.focused = node;
      this.isNavigating = true;
      this.zoomTarget = 0;
   }

   public Node getNode(String name) {
      return this.allNodes.stream().filter(t -> name.equals(t.entry.getName())).findFirst().orElse(null);
   }

   public float getTimer() {
      return SHRenderHelper.interpolate(this.navTimer, this.prevNavTimer);
   }

   public float getZoomScale() {
      return SHRenderHelper.interpolate(this.zoom, this.prevZoom);
   }

   public float getX() {
      return this.parent.field_146294_l / 2 + SHRenderHelper.interpolate(this.panX, this.prevPanX);
   }

   public float getY() {
      return this.parent.field_146295_m / 2 + SHRenderHelper.interpolate(this.panY, this.prevPanY);
   }

   public Node hovered() {
      return this.hovered;
   }

   public Node focused() {
      return this.focused;
   }

   public NodeTree.OverviewType getOverview() {
      return this.overview;
   }

   public void mouseClicked(int mouseX, int mouseY, int mouseButton, Minecraft mc) {
      if (mouseButton == 2) {
         this.zoomTarget = 0;
      } else if (mouseButton == 0 && this.hovered != null && this.hovered.canInteractWith() && this.navigateTo(this.hovered)) {
         mc.func_147118_V().func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
      }
   }

   public void drawTree(int mouseX, int mouseY, float z, float partialTicks, RenderItem itemRender, Minecraft mc, FontRenderer fontRenderer) {
      float f = GL11.glGetFloat(2849);
      float ticks = mc.field_71439_g.field_70173_aa + partialTicks;
      float nav = 1.0F - FiskMath.curve(SHRenderHelper.interpolate(this.navTimer, this.prevNavTimer));
      float x = this.getX();
      float y = this.getY();
      float scale = this.getZoomScale();
      this.hovered = this.parent.sidebar.isUnlockHovered()
         ? null
         : this.nodes.stream().filter(t -> t.calculateHover((mouseX - x) / scale, (mouseY - y) / scale)).findFirst().orElse(null);
      this.field_73735_i = z;
      GL11.glPushMatrix();
      GL11.glTranslatef(x, y, 0.0F);
      GL11.glScalef(scale, scale, 1.0F);
      GL11.glLineWidth(3.0F * scale);
      this.lines.forEach(t -> t.drawLine(this.field_73735_i, nav, ticks, mc));
      GL11.glLineWidth(f);
      this.nodes.forEach(t -> t.drawNode(this.parent, this, itemRender, this.field_73735_i, nav, ticks, partialTicks, mc, fontRenderer));
      this.drawLabel(x, y, nav, scale, fontRenderer);
      GL11.glPopMatrix();
      if (this.clicked && mouseX > Integer.MIN_VALUE) {
         if (this.prevMouseX == Integer.MIN_VALUE) {
            this.prevMouseX = mouseX;
         }

         if (this.prevMouseY == Integer.MIN_VALUE) {
            this.prevMouseY = mouseY;
         }

         this.panTargetX = this.panTargetX + (mouseX - this.prevMouseX);
         this.panTargetY = this.panTargetY + (mouseY - this.prevMouseY);
         this.prevMouseX = mouseX;
         this.prevMouseY = mouseY;
         this.limitEdgePanning(scale);
      }

      boolean flag = Mouse.isButtonDown(0);
      if ((this.clicked || !this.prevClicked) && flag) {
         this.clicked = true;
         this.prevMouseX = mouseX;
         this.prevMouseY = mouseY;
      } else {
         this.clicked = false;
      }

      this.prevClicked = flag;
   }

   public void drawLabel(float x, float y, float nav, float scale, FontRenderer fontRenderer) {
      if (this.hovered != null && nav == 1.0F) {
         int i = this.hovered.hoverIndex();
         if (i > -1 && i < this.hovered.positions.size()) {
            Point2f p = this.hovered.positions.get(i);
            float hl = this.hovered.getHoverTimer();
            if (hl > 0.0F) {
               String s = StringUtils.func_76338_a(this.hovered.entry.getLocalizedName());
               int textWidth = fontRenderer.func_78256_a(s);
               s = s.substring(0, Math.round(s.length() * hl));
               if (!s.isEmpty()) {
                  float xOffset = 12.0F;
                  boolean flag = x + (xOffset * 1.15F + p.x * nav + textWidth + 1.0F) * scale >= this.parent.field_146294_l;
                  xOffset *= 1.0F + 0.15F * hl;
                  float maxY = fontRenderer.field_78288_b + 4;
                  float x0 = 4.0F + textWidth * hl;
                  float minX = flag ? -x0 : 0.0F;
                  float maxX = flag ? 0.0F : x0;
                  float extraWidth = (maxX - minX) / 3.0F;
                  int i0 = 0;
                  int i1 = 128;
                  if (flag) {
                     xOffset = -xOffset;
                     i0 = i1;
                     i1 = 0;
                  }

                  GL11.glDepthMask(false);
                  GL11.glEnable(3042);
                  GL11.glTranslatef(p.x * nav + xOffset, p.y * nav - fontRenderer.field_78288_b / 2 - 2.0F, 1000.0F);
                  DynamicButton.setupRender();
                  Tessellator tessellator = Tessellator.field_78398_a;
                  tessellator.func_78382_b();
                  tessellator.func_78384_a(11400191, i0);
                  tessellator.func_78377_a(maxX, 0.0, this.field_73735_i);
                  tessellator.func_78384_a(11400191, i1 / 2);
                  tessellator.func_78377_a(minX, 0.0, this.field_73735_i);
                  tessellator.func_78377_a(minX, maxY, this.field_73735_i);
                  tessellator.func_78384_a(11400191, i0);
                  tessellator.func_78377_a(maxX, maxY, this.field_73735_i);
                  minX += flag ? -extraWidth : 0.0F;
                  maxX += flag ? 0.0F : extraWidth;
                  tessellator.func_78384_a(11400191, i0);
                  tessellator.func_78377_a(maxX, 1.0, this.field_73735_i);
                  tessellator.func_78384_a(11400191, i1);
                  tessellator.func_78377_a(minX, 1.0, this.field_73735_i);
                  tessellator.func_78377_a(minX, maxY - 1.0F, this.field_73735_i);
                  tessellator.func_78384_a(11400191, i0);
                  tessellator.func_78377_a(maxX, maxY - 1.0F, this.field_73735_i);
                  tessellator.func_78381_a();
                  DynamicButton.finishRender();
                  GL11.glTranslatef(flag ? -2.0F - textWidth * hl : 2.0F, 0.0F, 0.0F);
                  fontRenderer.func_78276_b(s, 1, 3, 4615027);
                  fontRenderer.func_78276_b(s, 0, 2, -1);
                  GL11.glDepthMask(true);
               }
            }
         }
      }
   }

   public void scrollInput(int mouseX, int mouseY) {
      int wheel = Mouse.getDWheel();
      if (wheel != 0) {
         this.zoomTarget = MathHelper.func_76125_a(this.zoomTarget + MathHelper.func_76125_a(wheel, -1, 1), -2, 2);
         this.limitEdgePanning(1.0F + this.zoomTarget * 0.25F);
      }
   }

   private void limitEdgePanning(float scale) {
      if (this.bounds != null) {
         this.panTargetX = MathHelper.func_76131_a(
            this.panTargetX,
            -(this.bounds.x + this.bounds.width) * scale - this.parent.field_146294_l / 2,
            this.parent.field_146294_l / 2 - this.bounds.x * scale
         );
         this.panTargetY = MathHelper.func_76131_a(
            this.panTargetY,
            -(this.bounds.y + this.bounds.height) * scale - this.parent.field_146295_m / 2,
            this.parent.field_146295_m / 2 - this.bounds.y * scale
         );
      }
   }

   public enum OverviewType {
      NODES(t -> t.entry.getSuit() == null),
      SUITS(t -> t.entry.getSuit() != null);

      private final Predicate<Node> pred;

      OverviewType(Predicate<Node> p) {
         this.pred = p;
      }
   }
}
