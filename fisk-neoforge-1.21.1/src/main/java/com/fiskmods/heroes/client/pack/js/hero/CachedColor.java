package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.util.SHRenderHelper;
import java.awt.Color;
import java.util.Locale;
import net.minecraft.world.phys.Vec3;

/** Port fiel integral de CachedColor (1.7.10): cor em cache (hex/rgb, estado nulo). */
public class CachedColor {
   private float[] rgb = new float[]{1.0F, 1.0F, 1.0F};
   private int hex = 16777215;
   private boolean isNull;

   public CachedColor(boolean empty) {
      this.isNull = empty;
   }

   public CachedColor() {
      this(false);
   }

   public CachedColor(CachedColor color) {
      this.rgb = new float[]{color.rgb[0], color.rgb[1], color.rgb[2]};
      this.hex = color.hex;
      this.isNull = color.isNull;
   }

   public CachedColor set(int hex) {
      if (this.hex != hex) {
         this.hex = hex;
         this.rgb = SHRenderHelper.hexToRGB(hex);
      }

      this.isNull = false;
      return this;
   }

   public CachedColor setRGB(float r, float g, float b) {
      if (this.rgb[0] != r || this.rgb[1] != g || this.rgb[2] != b) {
         this.rgb[0] = r;
         this.rgb[1] = g;
         this.rgb[2] = b;
         this.hex = SHRenderHelper.getHex(this.rgb);
      }

      this.isNull = false;
      return this;
   }

   public CachedColor setHSB(float h, float s, float b) {
      return this.set(Color.HSBtoRGB(h, s, b));
   }

   public int getHex() {
      return this.hex;
   }

   public float[] getRGB() {
      return this.rgb;
   }

   public Vec3 toVector() {
      return new Vec3(this.rgb[0], this.rgb[1], this.rgb[2]);
   }

   public boolean isNull() {
      return this.isNull;
   }

   @Override
   public String toString() {
      return this.isNull ? "null" : "0x" + Integer.toHexString(this.hex).toUpperCase(Locale.ROOT);
   }
}
