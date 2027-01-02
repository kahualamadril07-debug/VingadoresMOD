package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Port fiel de TutorialElement (fisktag 1.7.10): base dos elementos do tutorial de HUD. */
public abstract class TutorialElement {
   public static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath("fisktag", "textures/gui/tutorial.png");
   protected static final Minecraft MC = Minecraft.getInstance();
   private float timer;
   private float prevTimer;
   protected boolean closed;
   protected int closeTimeout;
   protected TutorialElement child;
   String id;

   public TutorialElement() {
   }

   public abstract void render(GuiGraphics graphics, int width, int height, float partialTicks);

   public boolean tick() {
      this.prevTimer = this.timer;
      if (this.closed && this.timer < 0.001) {
         return true;
      }

      this.timer = this.timer + ((this.closed ? 0 : 1) - this.timer) / 5.0F;
      this.onUpdate();
      return false;
   }

   public boolean shouldTrigger(TutorialHandler handler) {
      return true;
   }

   public void onUpdate() {
   }

   protected int alpha(float opacity) {
      int i = Math.round(opacity * 255.0F);
      return i > 4 ? i << 24 : 0;
   }

   public float timer() {
      return SHRenderHelper.interpolate(this.timer, this.prevTimer);
   }

   public boolean isClosed() {
      return this.closed;
   }

   public void close() {
      this.closed = true;
   }
}
