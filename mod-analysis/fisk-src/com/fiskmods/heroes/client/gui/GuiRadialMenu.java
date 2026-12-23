package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.common.util.concurrent.Runnables;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector2f;

@SideOnly(Side.CLIENT)
public abstract class GuiRadialMenu<T> extends GuiScreen {
   public final List<GuiRadialMenu<T>.RadialEntry> slots = new ArrayList<>();
   protected GuiRadialMenu<T>.RadialEntry slotSelected;
   protected float innerRadius;
   protected float cellBorder;
   protected float progress = 1.0F;
   protected float alpha = 0.4F;

   public GuiRadialMenu(Iterator<T> iter) {
      int index = -1;

      T t;
      while (iter.hasNext() && (t = iter.next()) != null) {
         this.slots.add(new GuiRadialMenu.RadialEntry(++index, t));
      }
   }

   public abstract KeyBinding getKeyBinding();

   public void func_73876_c() {
      KeyBinding key = this.getKeyBinding();
      if (key == null) {
         this.field_146297_k.field_71439_g.func_71053_j();
      } else {
         if (!GameSettings.func_100015_a(key)) {
            this.field_146297_k.func_147108_a(null);
            if (this.slotSelected != null) {
               this.onSelected(this.slotSelected.index, this.slotSelected.value, false);
            }
         }
      }
   }

   protected void func_73864_a(int mouseX, int mouseY, int mouseButton) {
      super.func_73864_a(mouseX, mouseY, mouseButton);
      if (mouseButton == 0 && this.slotSelected != null) {
         this.onSelected(this.slotSelected.index, this.slotSelected.value, true);
      }
   }

   public boolean func_73868_f() {
      return false;
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      super.func_73863_a(mouseX, mouseY, partialTicks);
      List<Runnable> postRender = new ArrayList<>();
      List<Runnable> render = new ArrayList<>();
      Runnable tooltip = Runnables.doNothing();
      int x = this.field_146294_l / 2;
      int y = this.field_146295_m / 2;
      float offset = -90.0F;
      float totalAngle = 0.0F;
      float angleIncr = 360.0F / this.slots.size() * this.progress;
      float angle = (this.mouseAngle(x, y, mouseX, mouseY) + 360.0F - offset) % 360.0F;
      float distsq = (x - mouseX) * (x - mouseX) + (y - mouseY) * (y - mouseY);
      float f = (360.0F - this.slots.size() * this.cellBorder * 2.0F) / 360.0F;
      float f1 = (1.0F - f) * angleIncr / 2.0F;
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glAlphaFunc(516, 0.003921569F);
      GL11.glShadeModel(7425);
      this.slotSelected = null;

      for (int i = 0; i < this.slots.size(); i++) {
         GuiRadialMenu<T>.RadialEntry entry = this.slots.get(i);
         boolean selected = distsq >= 300.0F && angle >= totalAngle && angle < totalAngle + angleIncr;
         float radius = this.getRadius(i, entry.value, selected, partialTicks);
         float[] r = new float[]{0.0F, radius};
         r[0] = r[1] * this.innerRadius;
         if (selected) {
            this.slotSelected = entry;
         }

         SHRenderHelper.setGlColor(this.getColor(i, entry.value, selected), this.alpha);
         GL11.glBegin(this.innerRadius > 0.0F ? 7 : 6);
         if (this.innerRadius == 0.0F) {
            GL11.glVertex2i(x, y);
         }

         for (float j = this.innerRadius > 0.0F ? this.cellBorder : angleIncr;
            this.innerRadius > 0.0F ? j < angleIncr - this.cellBorder : j >= 0.0F;
            j += this.innerRadius > 0.0F ? 1 : -1
         ) {
            float rad0 = (float)Math.toRadians(offset + totalAngle + j);
            float xPos = x + MathHelper.func_76134_b(rad0) * r[1];
            float yPos = y + MathHelper.func_76126_a(rad0) * r[1];
            if (this.innerRadius > 0.0F) {
               float rad0i = (float)Math.toRadians(offset + totalAngle + j * f + f1);
               float rad1i = (float)Math.toRadians(offset + totalAngle + (j + 1.0F) * f + f1);
               float rad1 = (float)Math.toRadians(offset + totalAngle + (j + 1.0F));
               GL11.glVertex2f(x + MathHelper.func_76134_b(rad1i) * r[0], y + MathHelper.func_76126_a(rad1i) * r[0]);
               GL11.glVertex2f(x + MathHelper.func_76134_b(rad1) * r[1], y + MathHelper.func_76126_a(rad1) * r[1]);
               GL11.glVertex2f(xPos, yPos);
               GL11.glVertex2f(x + MathHelper.func_76134_b(rad0i) * r[0], y + MathHelper.func_76126_a(rad0i) * r[0]);
            } else {
               GL11.glVertex2f(xPos, yPos);
            }

            if (j == (int)(angleIncr / 2.0F)) {
               int index = i;
               render.add(() -> this.render(index, entry.value, xPos, yPos, rad0, selected, mouseX, mouseY, partialTicks));
               postRender.add(() -> this.postRender(index, entry.value, xPos, yPos, rad0, selected, mouseX, mouseY, partialTicks));
               if (selected) {
                  tooltip = () -> {
                     List<String> list = this.getTooltip(index, entry.value);
                     if (list != null) {
                        this.drawHoveringText(list, mouseX, mouseY, this.field_146289_q);
                     }
                  };
               }
            }
         }

         if (this.innerRadius == 0.0F) {
            GL11.glVertex2i(x, y);
         }

         GL11.glEnd();
         totalAngle += angleIncr;
      }

      GL11.glShadeModel(7424);
      GL11.glEnable(3553);
      render.forEach(Runnable::run);
      postRender.forEach(Runnable::run);
      GL11.glAlphaFunc(516, 0.1F);
      if (tooltip != null) {
         tooltip.run();
      }

      GL11.glPopMatrix();
   }

   private void correctOffset(float xPos, float yPos, Runnable runnable) {
      GL11.glPushMatrix();
      GL11.glTranslatef(xPos - (int)xPos, yPos - (int)yPos, 0.0F);
      runnable.run();
      GL11.glPopMatrix();
   }

   public float mouseAngle(int x, int y, int mouseX, int mouseY) {
      Vector2f baseVec = new Vector2f(1.0F, 0.0F);
      Vector2f mouseVec = new Vector2f(mouseX - x, mouseY - y);
      float angle = (float)(Math.acos(Vector2f.dot(baseVec, mouseVec) / (baseVec.length() * mouseVec.length())) * (180.0 / Math.PI));
      return mouseY < y ? 360.0F - angle : angle;
   }

   public abstract void render(int var1, T var2, float var3, float var4, float var5, boolean var6, int var7, int var8, float var9);

   public abstract void onSelected(int var1, T var2, boolean var3);

   public void postRender(int index, T value, float xPos, float yPos, float angle, boolean selected, int mouseX, int mouseY, float partialTicks) {
   }

   public float getRadius(int index, T value, boolean selected, float partialTicks) {
      return 60.0F;
   }

   public int getColor(int index, T value, boolean selected) {
      return 2105376;
   }

   public List<String> getTooltip(int index, T value) {
      return null;
   }

   protected class RadialEntry {
      private final int index;
      private final T value;

      public RadialEntry(int index, T value) {
         this.index = index;
         this.value = value;
      }
   }
}
