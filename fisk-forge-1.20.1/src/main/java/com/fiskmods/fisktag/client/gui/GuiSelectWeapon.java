package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.FiskTagSounds;
import com.fiskmods.fisktag.RegistryReference;
import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.configuration.FTClass;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageSelectClass;
import com.fiskmods.fisktag.common.network.MessageSelectWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeaponRegistry;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.RenderItem;
import net.minecraft.client.Options;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.input.Mouse;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiSelectWeapon extends GuiScreen {
   public static final GuiSelectWeapon INSTANCE = new GuiSelectWeapon();
   private static final int SLOT_WIDTH = 40;
   private static final int SLOT_HEIGHT = 30;
   private static final int SLOT_PAD_X = 8;
   private static final int SLOT_PAD_Y = 14;
   private final List<GuiSelectWeapon.AbstractSlot> slots = new ArrayList<>();
   private GuiSelectWeapon.AbstractSlot hovered;
   private float open;
   private float prevOpen;
   private float levelView;
   private float prevLevelView;
   private boolean levelViewHovered;
   private boolean initialized;
   private boolean isRestricted;
   public boolean closed;
   public final RegistryReference<FiskTagWeapon> weaponOverride = RegistryReference.of(FiskTagWeaponRegistry::get);
   public int classOverride;

   private GuiSelectWeapon() {
      this.allowUserInput = true;
   }

   public GuiSelectWeapon init() {
      Minecraft.getMinecraft().inGameHasFocus = false;
      Minecraft.getMinecraft().mouseHelper.ungrabMouseCursor();
      return this;
   }

   public void handleInput() {
      if (Mouse.isCreated()) {
         while (Mouse.next()) {
            this.handleMouseInput();
         }
      }
   }

   public void initGui() {
      this.slots.clear();
      this.initialized = true;
      this.isRestricted = this.shouldBeRestricted();
      FiskTagConfig config = FTMapData.get(this.mc.theWorld).getConfig();
      if (config != null) {
         if (this.isRestricted) {
            FTClass clazz = config.getClass(this.classOverride);
            if (clazz != null && !this.weaponOverride.isEmpty()) {
               this.slots.add(new GuiSelectWeapon.ClassSlot(this.classOverride, (this.width - 40) / 2, this.height / 2 - 30 + 1, clazz));
               this.slots.add(new GuiSelectWeapon.WeaponSlot((this.width - 40) / 2, this.height / 2 + 28 + 2, this.weaponOverride.get()));
            }
         } else {
            List<FiskTagWeapon> weapons = config.getWeapons();
            List<FTClass> classes = config.getClasses();
            int y = 0;

            for (int i = 0; i < classes.size(); i += config.layout.classRowSize) {
               int max = Math.min(classes.size() - i, config.layout.classRowSize);

               for (int j = 0; j < max; j++) {
                  this.slots.add(new GuiSelectWeapon.ClassSlot(i + j, this.width / 2 + (int)((j - max / 2.0F) * 48.0F), y, classes.get(i + j)));
               }

               y += 44;
            }

            y += 15;

            for (int i = 0; i < weapons.size(); i += config.layout.weaponRowSize) {
               int max = Math.min(weapons.size() - i, config.layout.weaponRowSize);

               for (int j = 0; j < max; j++) {
                  this.slots.add(new GuiSelectWeapon.WeaponSlot(this.width / 2 + (int)((j - max / 2.0F) * 48.0F), y, weapons.get(i + j)));
               }

               y += 44;
            }

            y -= 30;

            for (GuiSelectWeapon.AbstractSlot slot : this.slots) {
               slot.bounds.x += 4;
               slot.bounds.y = slot.bounds.y + (this.height - y + 14) / 2;
            }
         }
      }
   }

   private boolean shouldBeRestricted() {
      return FiskTagSession.get(this.mc.theWorld).map(FiskTagSession::getMatch).map(FiskTagMatch::getGamemode).orElse(null)
         == Gamemode.LUCKOFTHEDRAW;
   }

   public void updateScreen() {
      if (this.initialized && this.mc != null) {
         if (this.mc.currentScreen == this) {
            if (!GameSettings.isKeyDown(this.mc.gameSettings.keyBindInventory)) {
               this.mc
                  .getSoundHandler()
                  .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation(FiskTagSounds.LOADOUT_CLOSE.toString()), 1.0F));
               this.mc.displayGuiScreen(null);
            } else if (this.isRestricted != this.shouldBeRestricted()) {
               this.isRestricted = !this.isRestricted;
               this.mc.displayGuiScreen(this);
            }

            this.closed = false;
         }

         this.prevOpen = this.open;
         this.prevLevelView = this.levelView;
         this.open = this.open + (this.mc.currentScreen == this ? (1.0F - this.open) / 2.0F : -this.open / 3.0F);
         this.levelView = this.levelView
            + (this.mc.currentScreen == this && this.levelViewHovered ? (1.0F - this.levelView) / 2.0F : -this.levelView / 3.0F);
         if (Math.abs(this.open - Math.round(this.open)) < 0.001) {
            this.open = Math.round(this.open);
         }

         this.slots.forEach(GuiSelectWeapon.AbstractSlot::update);
      }
   }

   public float getOpenTimer() {
      return SHRenderHelper.interpolate(this.open, this.prevOpen);
   }

   public float getLevelViewTimer() {
      return SHRenderHelper.interpolate(this.levelView, this.prevLevelView);
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton == 0 && this.hovered != null && !this.isRestricted) {
         this.mc
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation(FiskTagSounds.LOADOUT_CLICK.toString()), 1.0F));
         if (this.hovered instanceof GuiSelectWeapon.WeaponSlot && ((GuiSelectWeapon.WeaponSlot)this.hovered).enabled) {
            String key = ((GuiSelectWeapon.WeaponSlot)this.hovered).weapon.getName();
            FTPlayerData.getData(this.mc.thePlayer).weapon.set(key);
            FTNetworkManager.wrapper.sendToServer(new MessageSelectWeapon(key));
         } else if (this.hovered instanceof GuiSelectWeapon.ClassSlot) {
            FTPlayerData data = FTPlayerData.getData(this.mc.thePlayer);
            GuiSelectWeapon.ClassSlot slot = (GuiSelectWeapon.ClassSlot)this.hovered;
            data.classData.set(slot.index, slot.altIndex);
            FTNetworkManager.wrapper.sendToServer(new MessageSelectClass(data.classData));
         }
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.initialized && !(this.open <= 0.0F) && !(this.prevOpen <= 0.0F) && this.mc != null) {
         GuiSelectWeapon.AbstractSlot prevHovered = this.hovered;
         this.levelViewHovered = mouseX < 60 && mouseY > this.height - 60;
         this.hovered = null;
         float f = this.getOpenTimer();
         float f1 = this.getLevelViewTimer();
         int a1 = (int)(32.0F * f) << 24;
         int a2 = (int)(190.0F * f) << 24;
         this.drawGradientRect(0, 0, this.width, this.height, a1, a2);
         float offset = this.height * (1.0F - f);
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, offset, this.zLevel + 300.0F);
         this.slots.forEach(t -> t.draw(mouseX, mouseY - (int)offset, partialTicks, this.mc, itemRender));
         if (this.mc.currentScreen == this && this.open > 0.95F && this.hovered != null) {
            if (this.hovered != prevHovered) {
               this.mc
                  .getSoundHandler()
                  .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation(FiskTagSounds.LOADOUT_HOVER.toString()), 1.0F));
            }

            if (this.hovered instanceof GuiSelectWeapon.ClassSlot) {
               String desc = ((GuiSelectWeapon.ClassSlot)this.hovered).clazz.getDescription();
               if (desc != null) {
                  Rectangle b = this.hovered.bounds;
                  this.drawHoveringText(Arrays.asList(desc.split("\\\\n")), b.x + b.width * 3 / 4, b.y + b.height / 3, this.mc.fontRendererObj);
               }
            }
         }

         GL11.glPopMatrix();
         GL11.glEnable(3042);
         GL11.glAlphaFunc(516, 0.003921569F);
         GL11.glPushMatrix();
         GL11.glTranslatef(-70.0F * (1.0F - f), 0.0F, this.zLevel + 600.0F);
         if (f1 > 0.0F) {
            float w = this.width;
            float h = 35.0F;
            float y = -18.0F;
            GL11.glDisable(3553);
            GL11.glDisable(3008);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            GL11.glShadeModel(7425);
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, f * f1 * 0.5F);
            tessellator.addVertex(w, this.height - h + y, 0.0);
            tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, f * f1 * 0.8F);
            tessellator.addVertex(0.0, this.height - h + y, 0.0);
            tessellator.addVertex(0.0, this.height + y, 0.0);
            tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, f * f1 * 0.5F);
            tessellator.addVertex(w, this.height + y, 0.0);
            tessellator.draw();
            GL11.glShadeModel(7424);
            GL11.glEnable(3008);
            GL11.glEnable(3553);
         }

         GL11.glDisable(2896);
         ExperienceBarRenderer.renderBar(
            136, this.height - 40, -242.0F * (1.0F - f1), FTPlayerData.getData(this.mc.thePlayer).getExperience(), null, 1.0F, f
         );
         GL11.glPopMatrix();
         Mouse.getDWheel();
      }
   }

   private ItemStack getSuitStack(FTClass clazz, int index) {
      HeroIteration iter = clazz.getSuit(ScoreTeam.get(this.mc.thePlayer), index);
      return iter != null ? iter.createArmorCore() : null;
   }

   private abstract class AbstractSlot {
      final Rectangle bounds;
      protected final String name;
      protected float timer;
      protected float prevTimer;
      protected float textOpacity;
      protected float prevTextOpacity;

      public AbstractSlot(int x, int y, String name) {
         this.bounds = new Rectangle(x, y, 40, 30);
         this.name = name;
      }

      public abstract ItemStack getStack();

      public abstract String getName();

      public abstract boolean isSelected();

      public void update() {
         this.prevTimer = this.timer;
         this.prevTextOpacity = this.textOpacity;
         this.timer = this.timer + ((GuiSelectWeapon.this.hovered != this && !this.isSelected() ? 0 : 1) - this.timer) / 2.5F;
         this.textOpacity = this.textOpacity
            + (
                  (
                        GuiSelectWeapon.this.hovered != this
                              && (!this.isSelected() || GuiSelectWeapon.this.hovered != null && GuiSelectWeapon.this.hovered.getClass() == this.getClass())
                           ? 0
                           : 1
                     )
                     - this.textOpacity
               )
               / 2.5F;
      }

      protected float getTimer() {
         return SHRenderHelper.interpolate(this.timer, this.prevTimer);
      }

      public void draw(int mouseX, int mouseY, float partialTicks, Minecraft mc, RenderItem renderItem) {
         float t = this.getTimer();
         float r;
         float g;
         float b;
         float gradient;
         if (this.isSelected()) {
            r = 1.0F;
            g = 0.9F;
            b = 0.4F;
            gradient = 0.6F;
         } else {
            r = g = b = 0.5F + 0.5F * t;
            gradient = 0.3F + 0.2F * t;
         }

         GL11.glEnable(3042);
         GL11.glDisable(3008);
         GL11.glAlphaFunc(516, 0.003921569F);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         this.drawGradient(mouseX, mouseY, partialTicks, mc, t, r, g, b, gradient);
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         this.drawIcon(mouseX, mouseY, partialTicks, mc, renderItem, t);
         t = SHRenderHelper.interpolate(this.textOpacity, this.prevTextOpacity);
         if (t > 0.0F) {
            int a = Math.round(255.0F * t);
            if (a > 3) {
               String s = this.getName();
               int c = SHRenderHelper.blend(6710886, 16767563, t) | a << 24;
               GL11.glEnable(3042);
               GL11.glDisable(3008);
               GL11.glAlphaFunc(516, 0.003921569F);
               OpenGlHelper.glBlendFunc(770, 771, 1, 0);
               mc.fontRendererObj.drawString(s, this.bounds.x + (40 - mc.fontRendererObj.getStringWidth(s)) / 2, this.bounds.y + 30 + 3, c);
            }
         }

         GL11.glAlphaFunc(516, 0.1F);
         GL11.glEnable(3008);
         GL11.glDisable(3042);
         if (mouseX >= this.bounds.x - 4 && mouseY >= this.bounds.y && mouseX < this.bounds.getMaxX() + 4.0 && mouseY < this.bounds.getMaxY() + 14.0) {
            GuiSelectWeapon.this.hovered = this;
         }
      }

      public void drawGradient(int mouseX, int mouseY, float partialTicks, Minecraft mc, float t, float r, float g, float b, float gradient) {
         Tessellator tessellator = Tessellator.instance;
         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_F(r, g, b, 0.0F);
         tessellator.addVertex(this.bounds.x + this.bounds.width, this.bounds.y, 0.0);
         tessellator.addVertex(this.bounds.x, this.bounds.y, 0.0);
         tessellator.setColorRGBA_F(r, g, b, gradient);
         tessellator.addVertex(this.bounds.x, this.bounds.y + this.bounds.height, 0.0);
         tessellator.addVertex(this.bounds.x + this.bounds.width, this.bounds.y + this.bounds.height, 0.0);
         tessellator.draw();
      }

      public void drawIcon(int mouseX, int mouseY, float partialTicks, Minecraft mc, RenderItem renderItem, float t) {
         if (this.getStack() != null) {
            GL11.glPushMatrix();
            GL11.glTranslatef(this.bounds.x + 20, this.bounds.y + 15, 0.0F);
            GL11.glScalef(1.5F, 1.5F, 1.5F);
            GL11.glEnable(32826);
            RenderHelper.enableGUIStandardItemLighting();
            renderItem.renderItemAndEffectIntoGUI(mc.fontRendererObj, mc.getTextureManager(), this.getStack(), -8, -8);
            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(32826);
            GL11.glPopMatrix();
         }
      }
   }

   private class ClassSlot extends GuiSelectWeapon.AbstractSlot {
      private final int index;
      private final FTClass clazz;
      private ItemStack stack;
      private int altIndex;
      private float arrowOpacity;
      private float prevArrowOpacity;

      public ClassSlot(int index, int x, int y, FTClass clazz) {
         super(x, y, clazz.getLocalizedName());
         this.index = index;
         this.clazz = clazz;
         FTPlayerData data = FTPlayerData.getData(GuiSelectWeapon.this.mc.thePlayer);
         this.altIndex = data.classData.altIndex(index);
         this.updateAltIndex(this.altIndex);
      }

      public void updateAltIndex(int alt) {
         this.stack = GuiSelectWeapon.this.getSuitStack(this.clazz, this.altIndex = alt);
      }

      @Override
      public ItemStack getStack() {
         return this.stack;
      }

      @Override
      public String getName() {
         HeroIteration iter;
         return this.stack != null && (iter = ItemHeroArmor.get(this.stack)) != null && !iter.isDefault()
            ? this.name + EnumChatFormatting.DARK_GRAY + " (" + EnumChatFormatting.GRAY + iter.getLocalizedIterName() + EnumChatFormatting.DARK_GRAY + ")"
            : this.name;
      }

      @Override
      public boolean isSelected() {
         return GuiSelectWeapon.this.isRestricted || FTPlayerData.getData(GuiSelectWeapon.this.mc.thePlayer).classData.index() == this.index;
      }

      @Override
      public void update() {
         super.update();
         this.prevArrowOpacity = this.arrowOpacity;
         this.arrowOpacity = this.arrowOpacity
            + (
                  (GuiSelectWeapon.this.hovered == this && this.clazz.getSuits(ScoreTeam.get(GuiSelectWeapon.this.mc.thePlayer)) > 1 ? 1 : 0)
                     - this.arrowOpacity
               )
               / 3.0F;
      }

      @Override
      public void draw(int mouseX, int mouseY, float partialTicks, Minecraft mc, RenderItem renderItem) {
         super.draw(mouseX, mouseY, partialTicks, mc, renderItem);
         if (GuiSelectWeapon.this.hovered == this) {
            int n = this.clazz.getSuits(ScoreTeam.get(mc.thePlayer));
            if (n == 1) {
               return;
            }

            int wheel = Mouse.getDWheel();
            if (wheel != 0) {
               wheel = Mth.clamp_int(wheel, -1, 1);
               int i = (this.altIndex + wheel) % n;

               while (i < 0) {
                  i += n;
               }

               this.updateAltIndex(i);
               mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.3F));
               FTPlayerData data = FTPlayerData.getData(mc.thePlayer);
               data.classData.set(this.index, this.altIndex);
               FTNetworkManager.wrapper.sendToServer(new MessageSelectClass(data.classData));
            }
         }

         float t = SHRenderHelper.interpolate(this.arrowOpacity, this.prevArrowOpacity);
         if (t > 0.0F) {
            int a = Math.round(255.0F * t);
            if (a > 3) {
               int c = SHRenderHelper.blend(6710886, 9489663, t) | a << 24;
               int x = this.bounds.x + this.bounds.width / 2;
               int y = this.bounds.y + 30 + 3;
               float f = mc.fontRendererObj.getStringWidth(this.getName()) / 2 + 10
                  + Mth.sin((float)((mc.thePlayer.ticksExisted + partialTicks) / Math.PI));
               GL11.glPushMatrix();
               GL11.glEnable(3042);
               GL11.glDisable(3008);
               GL11.glAlphaFunc(516, 0.003921569F);
               OpenGlHelper.glBlendFunc(770, 771, 1, 0);
               GL11.glTranslatef(-f, 0.0F, 0.0F);
               GuiSelectWeapon.this.drawCenteredString(mc.fontRendererObj, "<", x, y, c);
               GL11.glTranslatef(f * 2.0F, 0.0F, 0.0F);
               GuiSelectWeapon.this.drawCenteredString(mc.fontRendererObj, ">", x, y, c);
               GL11.glAlphaFunc(516, 0.1F);
               GL11.glEnable(3008);
               GL11.glDisable(3042);
               GL11.glPopMatrix();
            }
         }
      }

      @Override
      public void drawIcon(int mouseX, int mouseY, float partialTicks, Minecraft mc, RenderItem renderItem, float t) {
         float gs = this.isSelected() ? 1.0F : 0.8F + 0.2F * t;
         GL11.glColor4f(gs, gs, gs, gs);
         renderItem.renderWithColor = false;
         super.drawIcon(mouseX, mouseY, partialTicks, mc, renderItem, t);
         renderItem.renderWithColor = true;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   private class WeaponSlot extends GuiSelectWeapon.AbstractSlot {
      private final FiskTagWeapon weapon;
      private final ItemStack stack;
      private boolean enabled = true;
      private float disableTimer;
      private float prevDisableTimer;

      public WeaponSlot(int x, int y, FiskTagWeapon w) {
         super(x, y, w.getLocalizedName());
         this.stack = w.create();
         this.weapon = w;
      }

      @Override
      public ItemStack getStack() {
         return this.stack;
      }

      @Override
      public String getName() {
         return this.name;
      }

      @Override
      public void update() {
         super.update();
         FTClass clazz;
         if (GuiSelectWeapon.this.hovered instanceof GuiSelectWeapon.ClassSlot) {
            clazz = ((GuiSelectWeapon.ClassSlot)GuiSelectWeapon.this.hovered).clazz;
         } else {
            clazz = FTPlayerData.getData(GuiSelectWeapon.this.mc.thePlayer).getSuitClass();
         }

         this.prevDisableTimer = this.disableTimer;
         this.enabled = GuiSelectWeapon.this.isRestricted || clazz.isWeaponAllowed(this.weapon);
         this.disableTimer = this.disableTimer + ((this.enabled ? 0 : 1) - this.disableTimer) / 3.0F;
      }

      @Override
      public boolean isSelected() {
         return GuiSelectWeapon.this.isRestricted
            || Objects.equals(FTPlayerData.getData(GuiSelectWeapon.this.mc.thePlayer).weapon.getKey(), this.weapon.getName());
      }

      @Override
      public void draw(int mouseX, int mouseY, float partialTicks, Minecraft mc, RenderItem renderItem) {
         super.draw(mouseX, mouseY, partialTicks, mc, renderItem);
         if (!this.enabled && GuiSelectWeapon.this.hovered == this) {
            GuiSelectWeapon.this.hovered = null;
         }
      }

      @Override
      public void drawGradient(int mouseX, int mouseY, float partialTicks, Minecraft mc, float t, float r, float g, float b, float gradient) {
         float t1 = 1.0F - SHRenderHelper.interpolate(this.disableTimer, this.prevDisableTimer);
         r *= t1;
         g *= t1;
         b *= t1;
         super.drawGradient(mouseX, mouseY, partialTicks, mc, t, r, g, b, gradient);
      }

      @Override
      public void drawIcon(int mouseX, int mouseY, float partialTicks, Minecraft mc, RenderItem renderItem, float t) {
         float t1 = SHRenderHelper.interpolate(this.disableTimer, this.prevDisableTimer);
         float gs = this.isSelected() ? 1.0F : 0.8F + 0.2F * t;
         WeaponRenderer.overrideAlpha = gs;
         gs = FiskMath.lerp(gs, 0.3F, t1);
         WeaponRenderer.overrideAlpha = FiskMath.lerp(WeaponRenderer.overrideAlpha, 0.4F, t1);
         WeaponRenderer.overrideRed = gs;
         WeaponRenderer.overrideGreen = gs;
         WeaponRenderer.overrideBlue = gs;
         super.drawIcon(mouseX, mouseY, partialTicks, mc, renderItem, t);
         WeaponRenderer.overrideRed = 1.0F;
         WeaponRenderer.overrideGreen = 1.0F;
         WeaponRenderer.overrideBlue = 1.0F;
         WeaponRenderer.overrideAlpha = 1.0F;
      }
   }
}
