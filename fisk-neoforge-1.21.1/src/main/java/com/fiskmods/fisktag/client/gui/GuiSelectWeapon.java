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
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de GuiSelectWeapon (fisktag 1.7.10): tela de seleção de classe/arma (Tab).
 * NOTA (1.21.1): GuiScreen vira Screen (init/render/mouseClicked/mouseScrolled modernos);
 * o método customizado init() do original vira open() (conflito com Screen.init);
 * o polling de roda do Mouse (LWJGL2) vira mouseScrolled; hideGUI (campo removido) é
 * omitido; o fundo dos slots usa fillGradient do GuiGraphics.
 */
public class GuiSelectWeapon extends Screen {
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
      super(Component.empty());
   }

   public GuiSelectWeapon open() {
      if (this.minecraft != null) {
         this.minecraft.mouseHandler.releaseMouse();
      }

      return this;
   }

   @Override
   protected void init() {
      super.init();
      this.slots.clear();
      this.initialized = true;
      this.isRestricted = this.shouldBeRestricted();
      FiskTagConfig config = FTMapData.get(this.minecraft.level).getConfig();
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
      return FiskTagSession.get(this.minecraft.level).map(FiskTagSession::getMatch).map(FiskTagMatch::getGamemode).orElse(null)
         == Gamemode.LUCKOFTHEDRAW;
   }

   private void playUiSound(SoundEvent event, float pitch) {
      this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(event, pitch));
   }

   public void updateScreen() {
      if (this.initialized && this.minecraft != null) {
         if (this.minecraft.screen == this) {
            if (!this.minecraft.options.keyPlayerList.isDown()) {
               this.playUiSound(FiskTagSounds.LOADOUT_CLOSE.getEvent(), 1.0F);
               this.minecraft.setScreen(null);
            } else if (this.isRestricted != this.shouldBeRestricted()) {
               this.isRestricted = !this.isRestricted;
               this.minecraft.setScreen(this);
            }

            this.closed = false;
         }

         this.prevOpen = this.open;
         this.prevLevelView = this.levelView;
         this.open = this.open + (this.minecraft.screen == this ? (1.0F - this.open) / 2.0F : -this.open / 3.0F);
         this.levelView = this.levelView
            + (this.minecraft.screen == this && this.levelViewHovered ? (1.0F - this.levelView) / 2.0F : -this.levelView / 3.0F);
         if (Math.abs(this.open - Math.round(this.open)) < 0.001) {
            this.open = Math.round(this.open);
         }

         this.slots.forEach(GuiSelectWeapon.AbstractSlot::update);
      }
   }

   @Override
   public void tick() {
      super.tick();
      this.updateScreen();
   }

   public float getOpenTimer() {
      return SHRenderHelper.interpolate(this.open, this.prevOpen);
   }

   public float getLevelViewTimer() {
      return SHRenderHelper.interpolate(this.levelView, this.prevLevelView);
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (mouseButton == 0 && this.hovered != null && !this.isRestricted) {
         this.playUiSound(FiskTagSounds.LOADOUT_CLICK.getEvent(), 1.0F);
         if (this.hovered instanceof GuiSelectWeapon.WeaponSlot weaponSlot && weaponSlot.enabled) {
            String key = weaponSlot.weapon.getName();
            FTPlayerData.getData(this.minecraft.player).weapon.set(key);
            FTNetworkManager.wrapper.sendToServer(new MessageSelectWeapon(key));
         } else if (this.hovered instanceof GuiSelectWeapon.ClassSlot classSlot) {
            FTPlayerData data = FTPlayerData.getData(this.minecraft.player);
            data.classData.set(classSlot.index, classSlot.altIndex);
            FTNetworkManager.wrapper.sendToServer(new MessageSelectClass(data.classData));
         }

         return true;
      }

      return super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      // NOTA: no original a roda era lida (Mouse.getDWheel) dentro do draw do ClassSlot
      // pairado; aqui o evento moderno de scroll cumpre o mesmo papel.
      if (this.hovered instanceof GuiSelectWeapon.ClassSlot classSlot && this.minecraft.screen == this) {
         int n = classSlot.clazz.getSuits(ScoreTeam.get(this.minecraft.player));
         if (n == 1) {
            return true;
         }

         int wheel = Mth.clamp((int)Math.signum(scrollY), -1, 1);
         if (wheel != 0) {
            int i = (classSlot.altIndex + wheel) % n;

            while (i < 0) {
               i += n;
            }

            classSlot.updateAltIndex(i);
            this.playUiSound(SoundEvents.UI_BUTTON_CLICK.value(), 1.3F);
            FTPlayerData data = FTPlayerData.getData(this.minecraft.player);
            data.classData.set(classSlot.index, classSlot.altIndex);
            FTNetworkManager.wrapper.sendToServer(new MessageSelectClass(data.classData));
            return true;
         }
      }

      return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      if (this.initialized && !(this.open <= 0.0F) && !(this.prevOpen <= 0.0F) && this.minecraft != null) {
         GuiSelectWeapon.AbstractSlot prevHovered = this.hovered;
         this.levelViewHovered = mouseX < 60 && mouseY > this.height - 60;
         this.hovered = null;
         float f = this.getOpenTimer();
         float f1 = this.getLevelViewTimer();
         int a1 = (int)(32.0F * f) << 24;
         int a2 = (int)(190.0F * f) << 24;
         graphics.fillGradient(0, 0, this.width, this.height, a1, a2);
         float offset = this.height * (1.0F - f);
         graphics.pose().pushPose();
         graphics.pose().translate(0.0F, offset, 0.0F);
         for (GuiSelectWeapon.AbstractSlot slot : this.slots) {
            slot.draw(graphics, mouseX, mouseY - (int)offset, partialTicks);
         }

         if (this.minecraft.screen == this && this.open > 0.95F && this.hovered != null) {
            if (this.hovered != prevHovered) {
               this.playUiSound(FiskTagSounds.LOADOUT_HOVER.getEvent(), 1.0F);
            }

            if (this.hovered instanceof GuiSelectWeapon.ClassSlot classSlot) {
               String desc = classSlot.clazz.getDescription();
               if (desc != null) {
                  Rectangle b = this.hovered.bounds;
                  // NOTA (1.21.1): renderTooltip moderno nao aceita String crua — linhas viram Component.literal
                  graphics.renderTooltip(this.font,
                     Arrays.stream(desc.split("\\\\n")).map(s -> Component.literal(s).getVisualOrderText()).toList(),
                     b.x + b.width * 3 / 4,
                     b.y + b.height / 3
                  );
               }
            }
         }

         graphics.pose().popPose();
         graphics.pose().pushPose();
         graphics.pose().translate(-70.0F * (1.0F - f), 0.0F, 0.0F);
         if (f1 > 0.0F) {
            graphics.fill(0, this.height - 53, this.width, this.height - 18, (int)(f * f1 * 0.65F * 255.0F) << 24);
         }

         ExperienceBarRenderer.renderBar(
            graphics, 136, this.height - 40, -242.0F * (1.0F - f1), FTPlayerData.getData(this.minecraft.player).getExperience(), null, 1.0F, f
         );
         graphics.pose().popPose();
      }
   }

   private ItemStack getSuitStack(FTClass clazz, int index) {
      HeroIteration iter = clazz.getSuit(ScoreTeam.get(this.minecraft.player), index);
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

      public void draw(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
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

         this.drawGradient(graphics, r, g, b, gradient);
         this.drawIcon(graphics, t);
         t = SHRenderHelper.interpolate(this.textOpacity, this.prevTextOpacity);
         if (t > 0.0F) {
            int a = Math.round(255.0F * t);
            if (a > 3) {
               String s = this.getName();
               int c = SHRenderHelper.blend(6710886, 16767563, t) | a << 24;
               graphics.drawString(GuiSelectWeapon.this.font, s, this.bounds.x + (40 - GuiSelectWeapon.this.font.width(s)) / 2, this.bounds.y + 30 + 3, c, true);
            }
         }

         if (mouseX >= this.bounds.x - 4 && mouseY >= this.bounds.y && mouseX < this.bounds.getMaxX() + 4.0 && mouseY < this.bounds.getMaxY() + 14.0) {
            GuiSelectWeapon.this.hovered = this;
         }
      }

      public void drawGradient(GuiGraphics graphics, float r, float g, float b, float gradient) {
         int top = (int)(0.0F * 255.0F) << 24 | (int)(r * 255.0F) << 16 | (int)(g * 255.0F) << 8 | (int)(b * 255.0F);
         int bottom = (int)(gradient * 255.0F) << 24 | (int)(r * 255.0F) << 16 | (int)(g * 255.0F) << 8 | (int)(b * 255.0F);
         graphics.fillGradient(this.bounds.x, this.bounds.y, this.bounds.x + this.bounds.width, this.bounds.y + this.bounds.height, top, bottom);
      }

      public void drawIcon(GuiGraphics graphics, float t) {
         if (this.getStack() != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(this.bounds.x + 20, this.bounds.y + 15, 0.0F);
            graphics.pose().scale(1.5F, 1.5F, 1.0F);
            graphics.renderItem(this.getStack(), -8, -8);
            graphics.pose().popPose();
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
         FTPlayerData data = FTPlayerData.getData(GuiSelectWeapon.this.minecraft.player);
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
            ? this.name + ChatFormatting.DARK_GRAY + " (" + ChatFormatting.GRAY + iter.getLocalizedIterName() + ChatFormatting.DARK_GRAY + ")"
            : this.name;
      }

      @Override
      public boolean isSelected() {
         return GuiSelectWeapon.this.isRestricted || FTPlayerData.getData(GuiSelectWeapon.this.minecraft.player).classData.index() == this.index;
      }

      @Override
      public void update() {
         super.update();
         this.prevArrowOpacity = this.arrowOpacity;
         this.arrowOpacity = this.arrowOpacity
            + (
                  (GuiSelectWeapon.this.hovered == this && this.clazz.getSuits(ScoreTeam.get(GuiSelectWeapon.this.minecraft.player)) > 1 ? 1 : 0)
                     - this.arrowOpacity
               )
               / 3.0F;
      }

      @Override
      public void draw(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
         super.draw(graphics, mouseX, mouseY, partialTicks);
         float t = SHRenderHelper.interpolate(this.arrowOpacity, this.prevArrowOpacity);
         if (t > 0.0F) {
            int a = Math.round(255.0F * t);
            if (a > 3) {
               int c = SHRenderHelper.blend(6710886, 9489663, t) | a << 24;
               int x = this.bounds.x + this.bounds.width / 2;
               int y = this.bounds.y + 30 + 3;
               float f = GuiSelectWeapon.this.font.width(this.getName()) / 2 + 10
                  + Mth.sin((float)((GuiSelectWeapon.this.minecraft.player.tickCount + partialTicks) / Math.PI));
               graphics.pose().pushPose();
               graphics.pose().translate(-f, 0.0F, 0.0F);
               graphics.drawCenteredString(GuiSelectWeapon.this.font, "<", x, y, c);
               graphics.pose().translate(f * 2.0F, 0.0F, 0.0F);
               graphics.drawCenteredString(GuiSelectWeapon.this.font, ">", x, y, c);
               graphics.pose().popPose();
            }
         }
      }

      @Override
      public void drawIcon(GuiGraphics graphics, float t) {
         float gs = this.isSelected() ? 1.0F : 0.8F + 0.2F * t;
         RenderSystem.setShaderColor(gs, gs, gs, gs);
         super.drawIcon(graphics, t);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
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
         if (GuiSelectWeapon.this.hovered instanceof GuiSelectWeapon.ClassSlot classSlot) {
            clazz = classSlot.clazz;
         } else {
            clazz = FTPlayerData.getData(GuiSelectWeapon.this.minecraft.player).getSuitClass();
         }

         this.prevDisableTimer = this.disableTimer;
         this.enabled = GuiSelectWeapon.this.isRestricted || clazz.isWeaponAllowed(this.weapon);
         this.disableTimer = this.disableTimer + ((this.enabled ? 0 : 1) - this.disableTimer) / 3.0F;
      }

      @Override
      public boolean isSelected() {
         return GuiSelectWeapon.this.isRestricted
            || Objects.equals(FTPlayerData.getData(GuiSelectWeapon.this.minecraft.player).weapon.getKey(), this.weapon.getName());
      }

      @Override
      public void draw(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
         super.draw(graphics, mouseX, mouseY, partialTicks);
         if (!this.enabled && GuiSelectWeapon.this.hovered == this) {
            GuiSelectWeapon.this.hovered = null;
         }
      }

      @Override
      public void drawGradient(GuiGraphics graphics, float r, float g, float b, float gradient) {
         float t1 = 1.0F - SHRenderHelper.interpolate(this.disableTimer, this.prevDisableTimer);
         r *= t1;
         g *= t1;
         b *= t1;
         super.drawGradient(graphics, r, g, b, gradient);
      }

      @Override
      public void drawIcon(GuiGraphics graphics, float t) {
         float t1 = SHRenderHelper.interpolate(this.disableTimer, this.prevDisableTimer);
         float gs = this.isSelected() ? 1.0F : 0.8F + 0.2F * t;
         WeaponRenderer.overrideAlpha = gs;
         gs = FiskMath.lerp(gs, 0.3F, t1);
         WeaponRenderer.overrideAlpha = FiskMath.lerp(WeaponRenderer.overrideAlpha, 0.4F, t1);
         WeaponRenderer.overrideRed = gs;
         WeaponRenderer.overrideGreen = gs;
         WeaponRenderer.overrideBlue = gs;
         super.drawIcon(graphics, t);
         WeaponRenderer.overrideRed = 1.0F;
         WeaponRenderer.overrideGreen = 1.0F;
         WeaponRenderer.overrideBlue = 1.0F;
         WeaponRenderer.overrideAlpha = 1.0F;
      }
   }
}
