package com.fiskmods.heroes.client.gui.nodes;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.Triple;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.entity.player.EntityRenderItemPlayer;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.fabricator.Condition;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.fabricator.PriceType;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.awt.Point;
import java.awt.geom.Rectangle2D.Float;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.vecmath.Point2f;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import net.minecraft.client.gui.Font;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.RenderManager;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.entity.player.Player;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.resources.language.I18n;
import com.fiskmods.heroes.client.compat.input.Mouse;
import com.fiskmods.heroes.client.compat.GL11;

public class Sidebar extends Gui implements FabricatorColors {
   private Node selected;
   private Node nextSelected;
   private boolean hasNext;
   private float openTimer;
   private float prevOpenTimer;
   private boolean showPreview;
   private float previewTimer;
   private float prevPreviewTimer;
   private boolean unlockHovered;
   private final DynamicButton previewButton = new DynamicButton();
   private final DynamicButton unlockButton = new DynamicButton();
   private final List<GuiParticle> particles = new ArrayList<>();
   private final GuiHeroTree parent;

   public Sidebar(GuiHeroTree parent) {
      this.parent = parent;
   }

   public void addParticle(int index, int maxTimer) {
      this.particles.add(new GuiParticle(index, maxTimer));
   }

   public void update() {
      this.prevOpenTimer = this.openTimer;
      this.prevPreviewTimer = this.previewTimer;
      float f = 0.16666667F;
      if (this.hasNext) {
         if (this.openTimer <= 0.0F) {
            this.selected = this.nextSelected;
            this.nextSelected = null;
            this.hasNext = false;
            if (this.showPreview && (this.selected == null || this.selected.entry.getSuit() == null)) {
               this.showPreview = false;
            }
         }

         if (this.openTimer > 0.0F) {
            this.openTimer -= f;
         }
      } else if (this.selected != null && this.openTimer < 1.0F) {
         this.openTimer += f;
      }

      if (this.showPreview && this.previewTimer < 1.0F) {
         this.previewTimer += f;
      } else if (!this.showPreview && this.previewTimer > 0.0F) {
         this.previewTimer -= f;
      }

      this.previewButton.update();
      this.unlockButton.update();
      this.particles
         .removeIf(
            t -> {
               if (t.update()) {
                  if (this.selected != null) {
                     this.selected.particles.add(new GuiParticle(-1, 10));
                  }

                  Minecraft.getMinecraft()
                     .getSoundHandler()
                     .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation(SHSounds.BLOCK_SUITAUGMENTOR_INVEST.toString()), 1.0F));
                  return true;
               } else {
                  return false;
               }
            }
         );
   }

   public boolean select(Node node) {
      if (this.hasNext || node == this.selected || node != null && !node.canInteractWith()) {
         return false;
      }

      this.nextSelected = node;
      this.hasNext = true;
      return true;
   }

   public Node selected() {
      return this.hasNext ? this.nextSelected : this.selected;
   }

   public float getTimer() {
      return SHRenderHelper.interpolate(this.openTimer, this.prevOpenTimer);
   }

   public void mouseClicked(int mouseX, int mouseY, int mouseButton, Minecraft mc) {
      if (mouseButton == 0 && this.openTimer > 0.0F) {
         if (this.previewButton.isHovering && this.selected != null && this.selected.entry.getSuit() != null) {
            this.showPreview = !this.showPreview;
            mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         } else if (this.unlockButton.isHovering && this.selected != null) {
            FabricatorData.NodeEntry e = this.selected.entry.get(mc.thePlayer);
            if (e != null && !e.isUnlocked()) {
               int sum = 0;

               for (Condition c : this.selected.entry.getConditions()) {
                  if (e.getSuccessCount(c.key) >= c.minSuccessCount) {
                     sum++;
                  }
               }

               for (PriceType type : PriceType.values()) {
                  sum += this.selected.entry.getPriceRequirement(type);
               }

               this.parent.triggerUnlock(sum);
               mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            }
         }
      } else if (mouseButton == 1 && this.select(this.parent.tree.hovered()) && this.parent.tree.hovered() != null) {
         mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
      }
   }

   public List<String> getHoverText(Player player) {
      if (this.unlockHovered && this.selected != null) {
         FabricatorData.NodeEntry e = this.selected.entry.get(player);
         if (e != null && !e.isUnlocked()) {
            List<String> list = new ArrayList<>();
            int i = this.selected.entry.getConditions().size();

            for (Condition c : this.selected.entry.getConditions()) {
               if (e.getSuccessCount(c.key) >= c.minSuccessCount) {
                  i--;
               }
            }

            if (i > 0) {
               list.add(
                  EnumChatFormatting.GRAY
                     + I18n.format("gui.suit_database.missing.objective", new Object[]{EnumChatFormatting.AQUA.toString() + i + EnumChatFormatting.GRAY})
               );
            }

            for (PriceType type : PriceType.values()) {
               i = this.selected.entry.getPriceRequirement(type) - type.get(player);
               if (i > 0) {
                  list.add(
                     EnumChatFormatting.GRAY
                        + I18n.format(
                           "gui.suit_database.missing." + type.name().toLowerCase(Locale.ROOT),
                           new Object[]{EnumChatFormatting.AQUA.toString() + i + EnumChatFormatting.GRAY}
                        )
                  );
               }
            }

            if (list.size() > 0) {
               list.add(0, I18n.format("gui.suit_database.missing", new Object[0]));
            }

            Node[] reqs;
            if (!this.selected.parents.isEmpty()
               && (reqs = this.selected.parents.stream().filter(t -> !t.entry.get(player).isUnlocked()).toArray(Node[]::new)).length > 0) {
               if (list.size() > 0) {
                  list.add("");
               } else {
                  list.add(0, I18n.format("gui.suit_database.missing", new Object[0]));
               }

               list.add(EnumChatFormatting.GRAY + I18n.format("gui.suit_database.missing.nodes", new Object[0]));

               for (Node node : reqs) {
                  list.add(EnumChatFormatting.AQUA + node.entry.getLocalizedName());
               }
            }

            return list;
         }
      }

      return Collections.EMPTY_LIST;
   }

   public boolean isUnlockHovered() {
      return (this.unlockButton.isHovering || this.unlockHovered) && this.openTimer > 0.0F;
   }

   public void drawSidebar(int mouseX, int mouseY, float partialTicks, Minecraft mc, Font fontRenderer) {
      this.unlockHovered = false;
      if (this.selected != null) {
         int g1 = Integer.MIN_VALUE;
         int g2 = 0;
         int b1 = -1442840576;
         int b2 = 268435456;
         float open = FiskMath.curve(this.getTimer());
         float preview = FiskMath.curve(SHRenderHelper.interpolate(this.previewTimer, this.prevPreviewTimer));
         int w = Math.min(160, Math.round(this.parent.width / 2));
         float xOffset = this.parent.width - w * open;
         Float b = this.unlockButton.bounds;
         b.x = xOffset;
         b.y = 0.0F;
         b.height = 16.0F;
         b.width = w - 20;
         b = this.previewButton.bounds;
         b.height = 10.0F + 10.0F * FiskMath.curve(this.previewButton.getHoverTimer());
         b.width = w;
         b.x = xOffset;
         b.y = (this.parent.height - b.height) * (1.0F - preview);
         this.previewButton.checkHoverState(mouseX, mouseY);
         GL11.glPushMatrix();
         GL11.glTranslatef(xOffset, 0.0F, 0.0F);
         if (preview < 1.0F) {
            GL11.glPushMatrix();
            if (preview > 0.0F) {
               GL11.glTranslatef(0.0F, -this.parent.height * preview, 0.0F);
            }

            this.renderGradientBackground(0, 0, w, this.parent.height, 4615027 | g1, 2107434 | g2);
            this.renderGradientBackground(-2, 0, 0, this.parent.height, 4615027 | b1, 2107434 | b2);
            this.renderDescription(10, 15, w, xOffset, mouseX, mouseY, partialTicks, mc, fontRenderer);
            GL11.glPopMatrix();
         }

         if (preview > 0.0F) {
            GL11.glPushMatrix();
            if (preview < 1.0F) {
               GL11.glTranslatef(0.0F, this.parent.height * (1.0F - preview), 0.0F);
            }

            this.renderGradientBackground(0, 0, w, this.parent.height, 2107434 | g2, 4615027 | g1);
            this.renderGradientBackground(-2, 0, 0, this.parent.height, 2107434 | b2, 4615027 | b1);
            if (this.selected.entry.getSuit() != null) {
               HeroIteration iter = this.selected.entry.getSuit().getDefault();
               this.renderPreview(iter, w / 2, this.parent.height / 2 + 80, 70.0F, partialTicks, mc);
            }

            GL11.glPopMatrix();
         }

         if (this.selected.entry.getSuit() != null) {
            DynamicButton.setupRender();
            if (preview < 1.0F) {
               DynamicButton.renderButton(0.0F, this.parent.height - b.height, b.width, b.height, this.zLevel, 0, 11400191, 1.0F - preview);
            }

            if (preview > 0.0F) {
               DynamicButton.renderButton(0.0F, 0.0F, b.width, b.height, this.zLevel, 1, 11400191, preview);
            }

            GL11.glTranslatef(w / 2, b.y + b.height / 2.0F, 0.0F);
            GL11.glRotatef(180.0F * preview, 0.0F, 0.0F, 1.0F);
            DynamicButton.renderArrow(11400191, 5.0F);
            DynamicButton.finishRender();
            if (mouseX >= xOffset) {
               int wheel = Mouse.getDWheel();
               if (wheel != 0) {
                  this.showPreview = wheel > 0;
               }
            }
         }

         GL11.glPopMatrix();
      }
   }

   private void renderDescription(int x, int y, int w, float xOffset, int mouseX, int mouseY, float partialTicks, Minecraft mc, Font fontRenderer) {
      Hero hero = this.selected.entry.getSuit();
      String s = this.selected.entry.getLocalizedName();
      boolean hasName = false;
      int maxWidth = w - 20;
      if (hero != null) {
         s = hero.getLocalizedName();
         String name = null;
         int i;
         if ((i = s.indexOf("/")) != -1) {
            name = s.substring(i + 1);
            s = s.substring(0, i);
         }

         if (name != null) {
            y += fontRenderer.FONT_HEIGHT;
            fontRenderer.drawString(name, (w - fontRenderer.getStringWidth(name)) / 2, y, 11400191);
            y -= fontRenderer.FONT_HEIGHT;
            hasName = true;
         }

         if (hero.getVersion() != null) {
            s = s + String.format(" (%s)", Language.translateToLocal(hero.getVersion()));
         }
      }

      s = EnumChatFormatting.BOLD + s;
      fontRenderer.drawString(s, (w - fontRenderer.getStringWidth(s)) / 2, y, 11400191);
      y += 15;
      if (hasName) {
         y += fontRenderer.FONT_HEIGHT;
      }

      FabricatorData.NodeEntry e = this.selected.entry.get(mc.thePlayer);
      if (e != null) {
         int left = x;
         boolean empty = true;
         if (this.selected.entry.description != null) {
            fontRenderer.drawSplitString(s = this.selected.entry.description.getFormattedText(), x, y, maxWidth, 11400191);
            y += fontRenderer.splitStringWidth(s, maxWidth);
            empty = false;
         }

         if (hero != null) {
            if (!empty) {
               y += 6;
            }

            fontRenderer.drawString(I18n.format("tooltip.suit.tier", new Object[]{hero.getTier().tier}), x, y, 11400191);
            y += fontRenderer.FONT_HEIGHT;
            if (hero.isCosmic()) {
               y += 4;
               fontRenderer.drawSplitString(
                  s = EnumChatFormatting.LIGHT_PURPLE + I18n.format("gui.suit_database.cosmic", new Object[0]), x, y, maxWidth, -1
               );
               y += fontRenderer.splitStringWidth(s, maxWidth) + 4;
            }

            empty = false;
         }

         List<Condition> list = this.selected.entry.getConditions();
         int filled = 0;
         if (!list.isEmpty()) {
            x += 7;
            if (!empty) {
               y += 10;
            }

            for (Condition c : list) {
               int count = e.getSuccessCount(c.key);
               boolean flag = count >= c.minSuccessCount;
               if (flag) {
                  filled++;
               }

               mc.getTextureManager().bindTexture(HudElement.WIDGETS);
               SHRenderHelper.setGlColor(flag ? 3270730 : 11400191);
               this.drawTexturedModalRect(x - 13, y - 1, 36, flag ? 24 : 33, 9, 9);
               s = c.getDescriptionString();
               if (c.minSuccessCount > 1) {
                  s = s + String.format(" (%s/%s)", count, c.minSuccessCount);
               }

               fontRenderer.drawSplitString(s, x, y, maxWidth - 7, flag ? 3270730 : 11400191);
               y += fontRenderer.splitStringWidth(s, maxWidth - 7) + 4;
            }

            x = left;
         }

         y += 6;
         if (!e.isUnlocked()) {
            float unlock = this.parent.getUnlockTimer();
            List<Triple<Point, Integer, Integer>> icons = new ArrayList<>();
            if (!list.isEmpty()) {
               icons.add(Triple.of(new Point(36, 24), filled, list.size()));
            }

            for (PriceType type : PriceType.values()) {
               int max = this.selected.entry.getPriceRequirement(type);
               if (max > 0) {
                  icons.add(Triple.of(new Point(type.ordinal() * 9, 116), Math.min(type.get(mc.thePlayer), max), max));
               }
            }

            int sum = icons.stream().mapToInt(Triple::getMiddle).sum();
            int index = 0;

            for (Triple<Point, Integer, Integer> t : icons) {
               if (t.getLeft().y < 116) {
                  SHRenderHelper.setGlColor(11400191);
               } else {
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               }

               mc.getTextureManager().bindTexture(HudElement.WIDGETS);
               this.drawObjectiveIcon(x, y - 1, t.getLeft().x, t.getLeft().y, index, t.getMiddle(), sum, xOffset, partialTicks);
               int i = t.getMiddle();
               index += i;
               if (this.parent.unlocking) {
                  i = Mth.clamp(i - index + this.parent.unlockAmount, 0, t.getRight());
               }

               s = i + "/" + t.getRight();
               fontRenderer.drawString(s, x + 12, y, 11400191);
               x += fontRenderer.getStringWidth(s) + 18;
            }

            if (icons.isEmpty()) {
               y -= 12;
            }

            x = left;
            y += fontRenderer.FONT_HEIGHT + 2;
            Float b = this.unlockButton.bounds;
            b.x += x;
            b.y += y;
            this.unlockButton.checkHoverState(mouseX, mouseY);
            float minX = x;
            float minY = y;
            float maxX = minX + b.width;
            float maxY = minY + b.height;
            int i = 0;
            int bc0 = 4615027;
            int bc1 = 2107434;
            int tc = 4615027;
            if (!this.parent.unlocking && e.canUnlock(mc.thePlayer)) {
               float hover = this.unlockButton.getHoverTimer();
               bc1 = 11400191;
               bc0 = 11400191;
               tc = -1;
               if (hover > 0.0F) {
                  i = Math.round(200.0F * hover);
                  bc0 = SHRenderHelper.blend(11400191, 4615027, hover);
               }
            } else {
               this.unlockHovered = this.unlockButton.isHovering;
               this.unlockButton.isHovering = false;
            }

            DynamicButton.setupRender();
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            tessellator.setColorRGBA_I(bc0, 128);
            tessellator.addVertex(maxX, minY, this.zLevel);
            tessellator.addVertex(minX, minY, this.zLevel);
            tessellator.setColorRGBA_I(bc0, 16);
            tessellator.addVertex(minX, maxY, this.zLevel);
            tessellator.addVertex(maxX, maxY, this.zLevel);
            tessellator.setColorRGBA_I(bc1, 200 - i);
            tessellator.addVertex(maxX - 1.0F, minY + 1.0F, this.zLevel);
            tessellator.addVertex(minX + 1.0F, minY + 1.0F, this.zLevel);
            tessellator.setColorRGBA_I(bc1, i);
            tessellator.addVertex(minX + 1.0F, maxY - 1.0F, this.zLevel);
            tessellator.addVertex(maxX - 1.0F, maxY - 1.0F, this.zLevel);
            tessellator.draw();
            DynamicButton.finishRender();
            fontRenderer.drawString(
               s = I18n.format("gui.suit_database.unlock", new Object[0]), x + (int)(b.width - fontRenderer.getStringWidth(s)) / 2, y + 4, tc
            );
         } else {
            if (list.isEmpty() && this.selected.entry.description != null) {
               y += fontRenderer.FONT_HEIGHT;
            }

            fontRenderer.drawString(
               s = I18n.format("gui.suit_database.unlocked", new Object[0]),
               x + (int)(this.unlockButton.bounds.width - fontRenderer.getStringWidth(s)) / 2,
               y,
               7054253
            );
         }
      }
   }

   private int drawObjectiveIcon(int x, int y, int u, int v, int index, int filled, int sum, float xOffset, float partialTicks) {
      this.drawTexturedModalRect(x, y, u, v, 9, 9);
      if (!this.selected.positions.isEmpty()) {
         float xOff = this.parent.tree.getX();
         float yOff = this.parent.tree.getY();
         float scale = this.parent.tree.getZoomScale();

         for (GuiParticle gp : this.particles) {
            if (gp.index >= index && gp.index < index + filled) {
               float f = 1.0F - gp.getTimer(partialTicks);
               float tx = Mth.cos((float)(f * Math.PI / 2.0));
               float ty = 1.0F - Mth.sin((float)(f * Math.PI / 2.0));

               for (Point2f p : this.selected.positions) {
                  GL11.glPushMatrix();
                  GL11.glTranslatef((xOff + p.x * scale - x - 4.5F - xOffset) * tx, (yOff + p.y * scale - y - 4.5F) * ty, 0.0F);
                  this.drawTexturedModalRect(x, y, u, v, 9, 9);
                  GL11.glPopMatrix();
               }
            }
         }
      }

      return filled;
   }

   private void renderPreview(HeroIteration iter, int x, int y, float scale, float partialTicks, Minecraft mc) {
      EntityRenderItemPlayer player = ClientRenderHandler.fakePlayer;
      if (player != null) {
         for (int i = 0; i < 4; i++) {
            player.inventory.armorInventory[i] = iter.createArmor(3 - i);
         }

         player.setup(iter, DisplayEntity.Type.DATABASE_PREVIEW);
         GL11.glEnable(2903);
         GL11.glPushMatrix();
         GL11.glTranslatef(x, y, scale);
         GL11.glScalef(-scale, scale, scale);
         GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
         RenderHelper.enableStandardItemLighting();
         GL11.glTranslatef(0.0F, player.yOffset + 0.075F, 0.0F);
         GL11.glRotatef(10.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef((mc.thePlayer.ticksExisted + partialTicks) * 2.0F, 0.0F, 1.0F, 0.0F);
         RenderManager.instance.playerViewY = 180.0F;
         RenderManager.instance.renderEntityWithPosYaw(player, 0.0, 0.0, 0.0, 0.0F, 1.0F);
         GL11.glPopMatrix();
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(32826);
         OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
         GL11.glDisable(3553);
         OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
      }
   }
}
