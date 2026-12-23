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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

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
      this.field_146291_p = true;
   }

   public GuiSelectWeapon init() {
      Minecraft.func_71410_x().field_71415_G = false;
      Minecraft.func_71410_x().field_71417_B.func_74373_b();
      return this;
   }

   public void func_146269_k() {
      if (Mouse.isCreated()) {
         while (Mouse.next()) {
            this.func_146274_d();
         }
      }
   }

   public void func_73866_w_() {
      this.slots.clear();
      this.initialized = true;
      this.isRestricted = this.shouldBeRestricted();
      FiskTagConfig config = FTMapData.get(this.field_146297_k.field_71441_e).getConfig();
      if (config != null) {
         if (this.isRestricted) {
            FTClass clazz = config.getClass(this.classOverride);
            if (clazz != null && !this.weaponOverride.isEmpty()) {
               this.slots.add(new GuiSelectWeapon.ClassSlot(this.classOverride, (this.field_146294_l - 40) / 2, this.field_146295_m / 2 - 30 + 1, clazz));
               this.slots.add(new GuiSelectWeapon.WeaponSlot((this.field_146294_l - 40) / 2, this.field_146295_m / 2 + 28 + 2, this.weaponOverride.get()));
            }
         } else {
            List<FiskTagWeapon> weapons = config.getWeapons();
            List<FTClass> classes = config.getClasses();
            int y = 0;

            for (int i = 0; i < classes.size(); i += config.layout.classRowSize) {
               int max = Math.min(classes.size() - i, config.layout.classRowSize);

               for (int j = 0; j < max; j++) {
                  this.slots.add(new GuiSelectWeapon.ClassSlot(i + j, this.field_146294_l / 2 + (int)((j - max / 2.0F) * 48.0F), y, classes.get(i + j)));
               }

               y += 44;
            }

            y += 15;

            for (int i = 0; i < weapons.size(); i += config.layout.weaponRowSize) {
               int max = Math.min(weapons.size() - i, config.layout.weaponRowSize);

               for (int j = 0; j < max; j++) {
                  this.slots.add(new GuiSelectWeapon.WeaponSlot(this.field_146294_l / 2 + (int)((j - max / 2.0F) * 48.0F), y, weapons.get(i + j)));
               }

               y += 44;
            }

            y -= 30;

            for (GuiSelectWeapon.AbstractSlot slot : this.slots) {
               slot.bounds.x += 4;
               slot.bounds.y = slot.bounds.y + (this.field_146295_m - y + 14) / 2;
            }
         }
      }
   }

   private boolean shouldBeRestricted() {
      return FiskTagSession.get(this.field_146297_k.field_71441_e).map(FiskTagSession::getMatch).map(FiskTagMatch::getGamemode).orElse(null)
         == Gamemode.LUCKOFTHEDRAW;
   }

   public void func_73876_c() {
      if (this.initialized && this.field_146297_k != null) {
         if (this.field_146297_k.field_71462_r == this) {
            if (!GameSettings.func_100015_a(this.field_146297_k.field_71474_y.field_151445_Q)) {
               this.field_146297_k
                  .func_147118_V()
                  .func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation(FiskTagSounds.LOADOUT_CLOSE.toString()), 1.0F));
               this.field_146297_k.func_147108_a(null);
            } else if (this.isRestricted != this.shouldBeRestricted()) {
               this.isRestricted = !this.isRestricted;
               this.field_146297_k.func_147108_a(this);
            }

            this.closed = false;
         }

         this.prevOpen = this.open;
         this.prevLevelView = this.levelView;
         this.open = this.open + (this.field_146297_k.field_71462_r == this ? (1.0F - this.open) / 2.0F : -this.open / 3.0F);
         this.levelView = this.levelView
            + (this.field_146297_k.field_71462_r == this && this.levelViewHovered ? (1.0F - this.levelView) / 2.0F : -this.levelView / 3.0F);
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

   protected void func_73864_a(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton == 0 && this.hovered != null && !this.isRestricted) {
         this.field_146297_k
            .func_147118_V()
            .func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation(FiskTagSounds.LOADOUT_CLICK.toString()), 1.0F));
         if (this.hovered instanceof GuiSelectWeapon.WeaponSlot && ((GuiSelectWeapon.WeaponSlot)this.hovered).enabled) {
            String key = ((GuiSelectWeapon.WeaponSlot)this.hovered).weapon.getName();
            FTPlayerData.getData(this.field_146297_k.field_71439_g).weapon.set(key);
            FTNetworkManager.wrapper.sendToServer(new MessageSelectWeapon(key));
         } else if (this.hovered instanceof GuiSelectWeapon.ClassSlot) {
            FTPlayerData data = FTPlayerData.getData(this.field_146297_k.field_71439_g);
            GuiSelectWeapon.ClassSlot slot = (GuiSelectWeapon.ClassSlot)this.hovered;
            data.classData.set(slot.index, slot.altIndex);
            FTNetworkManager.wrapper.sendToServer(new MessageSelectClass(data.classData));
         }
      }
   }

   public boolean func_73868_f() {
      return false;
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      if (this.initialized && !(this.open <= 0.0F) && !(this.prevOpen <= 0.0F) && this.field_146297_k != null) {
         GuiSelectWeapon.AbstractSlot prevHovered = this.hovered;
         this.levelViewHovered = mouseX < 60 && mouseY > this.field_146295_m - 60;
         this.hovered = null;
         float f = this.getOpenTimer();
         float f1 = this.getLevelViewTimer();
         int a1 = (int)(32.0F * f) << 24;
         int a2 = (int)(190.0F * f) << 24;
         this.func_73733_a(0, 0, this.field_146294_l, this.field_146295_m, a1, a2);
         float offset = this.field_146295_m * (1.0F - f);
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, offset, this.field_73735_i + 300.0F);
         this.slots.forEach(t -> t.draw(mouseX, mouseY - (int)offset, partialTicks, this.field_146297_k, field_146296_j));
         if (this.field_146297_k.field_71462_r == this && this.open > 0.95F && this.hovered != null) {
            if (this.hovered != prevHovered) {
               this.field_146297_k
                  .func_147118_V()
                  .func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation(FiskTagSounds.LOADOUT_HOVER.toString()), 1.0F));
            }

            if (this.hovered instanceof GuiSelectWeapon.ClassSlot) {
               String desc = ((GuiSelectWeapon.ClassSlot)this.hovered).clazz.getDescription();
               if (desc != null) {
                  Rectangle b = this.hovered.bounds;
                  this.drawHoveringText(Arrays.asList(desc.split("\\\\n")), b.x + b.width * 3 / 4, b.y + b.height / 3, this.field_146297_k.field_71466_p);
               }
            }
         }

         GL11.glPopMatrix();
         GL11.glEnable(3042);
         GL11.glAlphaFunc(516, 0.003921569F);
         GL11.glPushMatrix();
         GL11.glTranslatef(-70.0F * (1.0F - f), 0.0F, this.field_73735_i + 600.0F);
         if (f1 > 0.0F) {
            float w = this.field_146294_l;
            float h = 35.0F;
            float y = -18.0F;
            GL11.glDisable(3553);
            GL11.glDisable(3008);
            OpenGlHelper.func_148821_a(770, 771, 1, 0);
            GL11.glShadeModel(7425);
            Tessellator tessellator = Tessellator.field_78398_a;
            tessellator.func_78382_b();
            tessellator.func_78369_a(0.0F, 0.0F, 0.0F, f * f1 * 0.5F);
            tessellator.func_78377_a(w, this.field_146295_m - h + y, 0.0);
            tessellator.func_78369_a(0.0F, 0.0F, 0.0F, f * f1 * 0.8F);
            tessellator.func_78377_a(0.0, this.field_146295_m - h + y, 0.0);
            tessellator.func_78377_a(0.0, this.field_146295_m + y, 0.0);
            tessellator.func_78369_a(0.0F, 0.0F, 0.0F, f * f1 * 0.5F);
            tessellator.func_78377_a(w, this.field_146295_m + y, 0.0);
            tessellator.func_78381_a();
            GL11.glShadeModel(7424);
            GL11.glEnable(3008);
            GL11.glEnable(3553);
         }

         GL11.glDisable(2896);
         ExperienceBarRenderer.renderBar(
            136, this.field_146295_m - 40, -242.0F * (1.0F - f1), FTPlayerData.getData(this.field_146297_k.field_71439_g).getExperience(), null, 1.0F, f
         );
         GL11.glPopMatrix();
         Mouse.getDWheel();
      }
   }

   private ItemStack getSuitStack(FTClass clazz, int index) {
      HeroIteration iter = clazz.getSuit(ScoreTeam.get(this.field_146297_k.field_71439_g), index);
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
         OpenGlHelper.func_148821_a(770, 771, 1, 0);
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
               OpenGlHelper.func_148821_a(770, 771, 1, 0);
               mc.field_71466_p.func_78276_b(s, this.bounds.x + (40 - mc.field_71466_p.func_78256_a(s)) / 2, this.bounds.y + 30 + 3, c);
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
         Tessellator tessellator = Tessellator.field_78398_a;
         tessellator.func_78382_b();
         tessellator.func_78369_a(r, g, b, 0.0F);
         tessellator.func_78377_a(this.bounds.x + this.bounds.width, this.bounds.y, 0.0);
         tessellator.func_78377_a(this.bounds.x, this.bounds.y, 0.0);
         tessellator.func_78369_a(r, g, b, gradient);
         tessellator.func_78377_a(this.bounds.x, this.bounds.y + this.bounds.height, 0.0);
         tessellator.func_78377_a(this.bounds.x + this.bounds.width, this.bounds.y + this.bounds.height, 0.0);
         tessellator.func_78381_a();
      }

      public void drawIcon(int mouseX, int mouseY, float partialTicks, Minecraft mc, RenderItem renderItem, float t) {
         if (this.getStack() != null) {
            GL11.glPushMatrix();
            GL11.glTranslatef(this.bounds.x + 20, this.bounds.y + 15, 0.0F);
            GL11.glScalef(1.5F, 1.5F, 1.5F);
            GL11.glEnable(32826);
            RenderHelper.func_74520_c();
            renderItem.func_82406_b(mc.field_71466_p, mc.func_110434_K(), this.getStack(), -8, -8);
            RenderHelper.func_74518_a();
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
         FTPlayerData data = FTPlayerData.getData(GuiSelectWeapon.this.field_146297_k.field_71439_g);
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
         return GuiSelectWeapon.this.isRestricted || FTPlayerData.getData(GuiSelectWeapon.this.field_146297_k.field_71439_g).classData.index() == this.index;
      }

      @Override
      public void update() {
         super.update();
         this.prevArrowOpacity = this.arrowOpacity;
         this.arrowOpacity = this.arrowOpacity
            + (
                  (GuiSelectWeapon.this.hovered == this && this.clazz.getSuits(ScoreTeam.get(GuiSelectWeapon.this.field_146297_k.field_71439_g)) > 1 ? 1 : 0)
                     - this.arrowOpacity
               )
               / 3.0F;
      }

      @Override
      public void draw(int mouseX, int mouseY, float partialTicks, Minecraft mc, RenderItem renderItem) {
         super.draw(mouseX, mouseY, partialTicks, mc, renderItem);
         if (GuiSelectWeapon.this.hovered == this) {
            int n = this.clazz.getSuits(ScoreTeam.get(mc.field_71439_g));
            if (n == 1) {
               return;
            }

            int wheel = Mouse.getDWheel();
            if (wheel != 0) {
               wheel = MathHelper.func_76125_a(wheel, -1, 1);
               int i = (this.altIndex + wheel) % n;

               while (i < 0) {
                  i += n;
               }

               this.updateAltIndex(i);
               mc.func_147118_V().func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.3F));
               FTPlayerData data = FTPlayerData.getData(mc.field_71439_g);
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
               float f = mc.field_71466_p.func_78256_a(this.getName()) / 2 + 10
                  + MathHelper.func_76126_a((float)((mc.field_71439_g.field_70173_aa + partialTicks) / Math.PI));
               GL11.glPushMatrix();
               GL11.glEnable(3042);
               GL11.glDisable(3008);
               GL11.glAlphaFunc(516, 0.003921569F);
               OpenGlHelper.func_148821_a(770, 771, 1, 0);
               GL11.glTranslatef(-f, 0.0F, 0.0F);
               GuiSelectWeapon.this.func_73732_a(mc.field_71466_p, "<", x, y, c);
               GL11.glTranslatef(f * 2.0F, 0.0F, 0.0F);
               GuiSelectWeapon.this.func_73732_a(mc.field_71466_p, ">", x, y, c);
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
         renderItem.field_77024_a = false;
         super.drawIcon(mouseX, mouseY, partialTicks, mc, renderItem, t);
         renderItem.field_77024_a = true;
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
            clazz = FTPlayerData.getData(GuiSelectWeapon.this.field_146297_k.field_71439_g).getSuitClass();
         }

         this.prevDisableTimer = this.disableTimer;
         this.enabled = GuiSelectWeapon.this.isRestricted || clazz.isWeaponAllowed(this.weapon);
         this.disableTimer = this.disableTimer + ((this.enabled ? 0 : 1) - this.disableTimer) / 3.0F;
      }

      @Override
      public boolean isSelected() {
         return GuiSelectWeapon.this.isRestricted
            || Objects.equals(FTPlayerData.getData(GuiSelectWeapon.this.field_146297_k.field_71439_g).weapon.getKey(), this.weapon.getName());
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
