package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.WeaponList;
import com.fiskmods.heroes.common.network.MessageEquipment;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.Collections;
import java.util.Iterator;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.input.Mouse;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiEquipmentMenu extends GuiRadialMenu<WeaponList.Entry> {
   public static final GuiEquipmentMenu INSTANCE = new GuiEquipmentMenu();
   private boolean[] available;
   private float open;
   private float prevOpen;
   private boolean initialized;

   private GuiEquipmentMenu() {
      super(Collections.emptyIterator());
      this.allowUserInput = true;
      this.innerRadius = 0.5F;
      this.cellBorder = 1.0F;
   }

   public GuiEquipmentMenu init(Iterator<WeaponList.Entry> iter) {
      this.slotSelected = null;
      this.slots.clear();
      int index = -1;

      WeaponList.Entry t;
      while (iter.hasNext() && (t = iter.next()) != null) {
         this.slots.add(new GuiRadialMenu.RadialEntry(++index, t));
      }

      this.available = new boolean[this.slots.size()];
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
      super.initGui();
      this.initialized = true;
   }

   @Override
   public KeyMapping getKeyBinding() {
      return SHKeyBinds.WEAPON;
   }

   @Override
   public void updateScreen() {
      if (this.initialized && this.mc != null) {
         if (this.mc.currentScreen == this) {
            super.updateScreen();
         }

         this.prevOpen = this.open;
         this.open = this.open - (this.open - (this.mc.currentScreen == this ? 1 : 0)) / 2.0F;
         if (this.open > 0.999) {
            this.open = 1.0F;
         }

         Hero hero = HeroTracker.get(this.mc.thePlayer);
         if (hero != null && !hero.getWeaponStacks().isEmpty()) {
            ItemStack[] weapons = SHHelper.getEquippedWeapons(this.mc.thePlayer, hero);

            for (int i = 0; i < this.available.length; i++) {
               this.available[i] = weapons != null && i < weapons.length && weapons[i] != null;
            }
         }
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.initialized && !(this.open <= 0.0F) && !(this.prevOpen <= 0.0F) && this.mc != null) {
         this.progress = SHRenderHelper.interpolate(this.open, this.prevOpen);
         this.alpha = this.progress * 0.4F;
         int a1 = (int)(8.0F * this.progress) << 24;
         int a2 = (int)(64.0F * this.progress) << 24;
         int c = 0;
         this.drawGradientRect(0, 0, this.width, this.height, c | a1, c | a2);
         super.drawScreen(mouseX, mouseY, partialTicks);
      }
   }

   public void render(int index, WeaponList.Entry value, float xPos, float yPos, float angle, boolean selected, int mouseX, int mouseY, float partialTicks) {
   }

   public void postRender(int index, WeaponList.Entry value, float xPos, float yPos, float angle, boolean selected, int mouseX, int mouseY, float partialTicks) {
      ItemStack stack = value.value;
      boolean flag = index < this.available.length && this.available[index];
      int x = this.width / 2;
      int y = this.height / 2;
      if (flag) {
         Hero hero = HeroTracker.get(this.mc.thePlayer);
         ItemStack[] weapons;
         if (hero != null
            && (weapons = SHHelper.getEquippedWeapons(this.mc.thePlayer, hero)) != null
            && index < weapons.length
            && weapons[index] != null) {
            stack = weapons[index];
         }
      }

      if (stack != null) {
         if (selected) {
            String s = stack.getDisplayName();
            int opacity = Math.round(255.0F * this.progress);
            float x1 = xPos;
            float y1 = yPos;
            float f = Mth.clamp_float(((float)Math.toDegrees(angle) - 70.0F) / 40.0F, 0.0F, 1.0F);
            x1 -= f * this.fontRendererObj.getStringWidth(s) - Mth.cos(angle) * 5.0F;
            y1 -= this.mc.fontRendererObj.FONT_HEIGHT / 2 - Mth.sin(angle) * 5.0F;
            if (index >= this.available.length || !this.available[index]) {
               s = EnumChatFormatting.GRAY + EnumChatFormatting.ITALIC.toString() + s;
            }

            GL11.glPushMatrix();
            GL11.glEnable(3042);
            GL11.glTranslatef(x1, y1, 0.0F);
            this.drawString(this.fontRendererObj, s, 0, 0, 16777215 | opacity << 24);
            GL11.glDisable(3042);
            GL11.glPopMatrix();
         }

         float x1 = (xPos - x) * 0.75F + x;
         float y1 = (yPos - y) * 0.75F + y;
         float gs = flag ? 1.0F : 0.5F;
         GL11.glPushMatrix();
         GL11.glTranslatef(x1, y1, 0.0F);
         GL11.glScalef(1.5F, 1.5F, 1.5F);
         GL11.glColor4f(gs, gs, gs, this.progress * gs);
         SHRenderHelper.setupRenderItemIntoGUI();
         itemRender.renderWithColor = false;
         itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), stack, -8, -8);
         itemRender.renderWithColor = true;
         SHRenderHelper.finishRenderItemIntoGUI();
         GL11.glPopMatrix();
      }
   }

   public void onSelected(int index, WeaponList.Entry value, boolean mouseClicked) {
      if (mouseClicked) {
         this.mc.displayGuiScreen(null);
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         SHNetworkManager.wrapper.sendToServer(new MessageEquipment(this.mc.thePlayer, value.index));
      }
   }

   public int getColor(int index, WeaponList.Entry value, boolean selected) {
      return selected ? (index < this.available.length && this.available[index] ? 16777215 : 7631988) : super.getColor(index, value, selected);
   }
}
