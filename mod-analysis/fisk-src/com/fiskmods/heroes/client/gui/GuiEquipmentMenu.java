package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.WeaponList;
import com.fiskmods.heroes.common.network.MessageEquipment;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Collections;
import java.util.Iterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class GuiEquipmentMenu extends GuiRadialMenu<WeaponList.Entry> {
   public static final GuiEquipmentMenu INSTANCE = new GuiEquipmentMenu();
   private boolean[] available;
   private float open;
   private float prevOpen;
   private boolean initialized;

   private GuiEquipmentMenu() {
      super(Collections.emptyIterator());
      this.field_146291_p = true;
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
      super.func_73866_w_();
      this.initialized = true;
   }

   @Override
   public KeyBinding getKeyBinding() {
      return SHKeyBinds.WEAPON;
   }

   @Override
   public void func_73876_c() {
      if (this.initialized && this.field_146297_k != null) {
         if (this.field_146297_k.field_71462_r == this) {
            super.func_73876_c();
         }

         this.prevOpen = this.open;
         this.open = this.open - (this.open - (this.field_146297_k.field_71462_r == this ? 1 : 0)) / 2.0F;
         if (this.open > 0.999) {
            this.open = 1.0F;
         }

         Hero hero = HeroTracker.get(this.field_146297_k.field_71439_g);
         if (hero != null && !hero.getWeaponStacks().isEmpty()) {
            ItemStack[] weapons = SHHelper.getEquippedWeapons(this.field_146297_k.field_71439_g, hero);

            for (int i = 0; i < this.available.length; i++) {
               this.available[i] = weapons != null && i < weapons.length && weapons[i] != null;
            }
         }
      }
   }

   @Override
   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      if (this.initialized && !(this.open <= 0.0F) && !(this.prevOpen <= 0.0F) && this.field_146297_k != null) {
         this.progress = SHRenderHelper.interpolate(this.open, this.prevOpen);
         this.alpha = this.progress * 0.4F;
         int a1 = (int)(8.0F * this.progress) << 24;
         int a2 = (int)(64.0F * this.progress) << 24;
         int c = 0;
         this.func_73733_a(0, 0, this.field_146294_l, this.field_146295_m, c | a1, c | a2);
         super.func_73863_a(mouseX, mouseY, partialTicks);
      }
   }

   public void render(int index, WeaponList.Entry value, float xPos, float yPos, float angle, boolean selected, int mouseX, int mouseY, float partialTicks) {
   }

   public void postRender(int index, WeaponList.Entry value, float xPos, float yPos, float angle, boolean selected, int mouseX, int mouseY, float partialTicks) {
      ItemStack stack = value.value;
      boolean flag = index < this.available.length && this.available[index];
      int x = this.field_146294_l / 2;
      int y = this.field_146295_m / 2;
      if (flag) {
         Hero hero = HeroTracker.get(this.field_146297_k.field_71439_g);
         ItemStack[] weapons;
         if (hero != null
            && (weapons = SHHelper.getEquippedWeapons(this.field_146297_k.field_71439_g, hero)) != null
            && index < weapons.length
            && weapons[index] != null) {
            stack = weapons[index];
         }
      }

      if (stack != null) {
         if (selected) {
            String s = stack.func_82833_r();
            int opacity = Math.round(255.0F * this.progress);
            float x1 = xPos;
            float y1 = yPos;
            float f = MathHelper.func_76131_a(((float)Math.toDegrees(angle) - 70.0F) / 40.0F, 0.0F, 1.0F);
            x1 -= f * this.field_146289_q.func_78256_a(s) - MathHelper.func_76134_b(angle) * 5.0F;
            y1 -= this.field_146297_k.field_71466_p.field_78288_b / 2 - MathHelper.func_76126_a(angle) * 5.0F;
            if (index >= this.available.length || !this.available[index]) {
               s = EnumChatFormatting.GRAY + EnumChatFormatting.ITALIC.toString() + s;
            }

            GL11.glPushMatrix();
            GL11.glEnable(3042);
            GL11.glTranslatef(x1, y1, 0.0F);
            this.func_73731_b(this.field_146289_q, s, 0, 0, 16777215 | opacity << 24);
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
         field_146296_j.field_77024_a = false;
         field_146296_j.func_82406_b(this.field_146289_q, this.field_146297_k.func_110434_K(), stack, -8, -8);
         field_146296_j.field_77024_a = true;
         SHRenderHelper.finishRenderItemIntoGUI();
         GL11.glPopMatrix();
      }
   }

   public void onSelected(int index, WeaponList.Entry value, boolean mouseClicked) {
      if (mouseClicked) {
         this.field_146297_k.func_147108_a(null);
         this.field_146297_k.func_147118_V().func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
         SHNetworkManager.wrapper.sendToServer(new MessageEquipment(this.field_146297_k.field_71439_g, value.index));
      }
   }

   public int getColor(int index, WeaponList.Entry value, boolean selected) {
      return selected ? (index < this.available.length && this.available[index] ? 16777215 : 7631988) : super.getColor(index, value, selected);
   }
}
