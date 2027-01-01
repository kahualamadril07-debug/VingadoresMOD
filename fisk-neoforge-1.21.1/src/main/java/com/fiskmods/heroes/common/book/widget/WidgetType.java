package com.fiskmods.heroes.common.book.widget;

import java.awt.Dimension;
import java.awt.Point;
import java.util.Locale;

/** Port fiel de WidgetType (1.7.10): tipos de widget do livro (valores, tamanhos padrao e escala fieis).
 *  NOTA (1.21.1): initType/draw de ITEM e RECIPE (item parse + crafting 1.7) adiados com a GUI do livro;
 *  a base (getSize/handleType/handleObject/offset/scale/get) e fiel. */
public enum WidgetType {
   UNKNOWN,
   ITEM(18, 18),
   RECIPE(113, 60),
   IMAGE(0, 0, false),
   TEXT(0, 0, false),
   ITEMLINK(0, 0, false);

   private static final Point OFFSET_ZERO = new Point();
   private Dimension size;
   public final boolean backgroundDefault;
   public final float scaleDefault;

   WidgetType(int width, int height, boolean background, float scale) {
      this.size = new Dimension(width, height);
      this.backgroundDefault = background;
      this.scaleDefault = scale;
   }

   WidgetType(int width, int height, boolean background) {
      this(width, height, background, 1.0F);
   }

   WidgetType(int width, int height, float scale) {
      this(width, height, true, scale);
   }

   WidgetType(int width, int height) {
      this(width, height, 1.0F);
   }

   WidgetType() {
      this(0, 0);
   }

   public void initType(Widget widget) {
   }

   public Dimension getSize(Widget widget) {
      return this.size;
   }

   public boolean handleType(WidgetType type) {
      return type == this;
   }

   public Object handleObject(Widget widget, WidgetType type) {
      return widget.value;
   }

   public Point offset(Widget widget, WidgetType type) {
      return OFFSET_ZERO;
   }

   public float scale(Widget widget, WidgetType type) {
      return this.scaleDefault * widget.scale;
   }

   public static WidgetType get(String name) {
      WidgetType type = valueOf(name.toUpperCase(Locale.ROOT));
      return type != null ? type : UNKNOWN;
   }
}
