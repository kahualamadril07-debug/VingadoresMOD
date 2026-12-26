// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.graphics.screen.style;

import com.fiskmods.gameboii.graphics.screen.AbstractButton;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

public class ScreenStyle {
   private final ButtonStyle<AbstractButton> defaultStyle;
   private final Map<Class<?>, ButtonStyle<?>> buttonStyles;
   private final ConsoleButtonStyle consoleButtonStyle;

   private ScreenStyle(ButtonStyle<AbstractButton> defaultStyle, Map<Class<?>, ButtonStyle<?>> buttonStyles, ConsoleButtonStyle consoleButtonStyle) {
      this.defaultStyle = defaultStyle;
      this.buttonStyles = buttonStyles;
      this.consoleButtonStyle = consoleButtonStyle;
   }

   public <T extends AbstractButton> ButtonStyle<T> getStyle(Class<T> type) {
      ButtonStyle<?> style = this.buttonStyles.get(type);
      if (style != null) {
         return (ButtonStyle<T>)style;
      } else if (type.getSuperclass() == AbstractButton.class) {
         this.buttonStyles.put(type, this.defaultStyle);
         return (ButtonStyle<T>)this.defaultStyle;
      } else {
         return this.getStyle((Class<T>)type.getSuperclass());
      }
   }

   public ConsoleButtonStyle getConsoleStyle() {
      return this.consoleButtonStyle;
   }

   public static ScreenStyle.Builder builder() {
      return new ScreenStyle.Builder();
   }

   public static class Builder {
      private ButtonStyle<AbstractButton> defaultButtonStyle = ButtonStyle.flat(selected -> selected ? Color.WHITE : Color.LIGHT_GRAY);
      private final Map<Class<?>, ButtonStyle<?>> buttonStyles = new HashMap<>();
      private ConsoleButtonStyle consoleButtonStyle;

      public Builder() {
      }

      public ScreenStyle.Builder defaultButton(ButtonStyle<AbstractButton> style) {
         this.defaultButtonStyle = style;
         return this;
      }

      public <T extends AbstractButton> ScreenStyle.Builder button(Class<T> type, ButtonStyle<T> style) {
         this.buttonStyles.put(type, style);
         return this;
      }

      public ScreenStyle.Builder consoleButtons(ConsoleButtonStyle style) {
         this.consoleButtonStyle = style;
         return this;
      }

      public ScreenStyle build() {
         return new ScreenStyle(this.defaultButtonStyle, this.buttonStyles, this.consoleButtonStyle);
      }
   }
}
