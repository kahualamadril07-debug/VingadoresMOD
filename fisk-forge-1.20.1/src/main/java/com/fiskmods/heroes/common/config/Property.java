package com.fiskmods.heroes.common.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reimplementacao fiel (port) da classe Property do Forge 1.7.10.
 * Mantem o mesmo comportamento e formatos de valor.
 */
public class Property {
   public String comment;
   private String name;
   private String value;
   private String[] values;
   private final String[] validValues;
   private String langKey;
   private int minValue = Integer.MIN_VALUE;
   private int maxValue = Integer.MAX_VALUE;
   private boolean requiresMcRestart = false;
   private boolean changed = false;
   private final Type type;
   private List<String> validStrings;

   public enum Type {
      STRING, INTEGER, BOOLEAN, DOUBLE, COLOR
   }

   public Property() {
      this.type = Type.STRING;
      this.name = null;
      this.value = null;
      this.values = new String[0];
      this.validValues = new String[0];
   }

   public Property(String name, String value, Type type) {
      this(name, value, type, (String[])null);
   }

   public Property(String name, String value, Type type, String[] validValues) {
      this.name = name;
      this.value = value;
      this.type = type;
      this.validValues = validValues == null ? new String[0] : validValues;
   }

   public Property(String name, String[] values, Type type) {
      this.name = name;
      this.values = values == null ? new String[0] : values;
      this.type = type;
      this.validValues = new String[0];
   }

   public String getName() {
      return this.name;
   }

   public boolean isIntValue() {
      return this.type == Type.INTEGER;
   }

   public boolean isBooleanValue() {
      return this.type == Type.BOOLEAN;
   }

   public boolean isDoubleValue() {
      return this.type == Type.DOUBLE;
   }

   public Type getType() {
      return this.type;
   }

   public String getString() {
      return this.value;
   }

   public int getInt() {
      try {
         return Integer.parseInt(this.value);
      } catch (NumberFormatException e) {
         return 0;
      }
   }

   public int getInt(int _default) {
      try {
         return Integer.parseInt(this.value);
      } catch (NumberFormatException e) {
         return _default;
      }
   }

   public boolean getBoolean() {
      try {
         return Boolean.parseBoolean(this.value);
      } catch (NumberFormatException e) {
         return false;
      }
   }

   public double getDouble() {
      try {
         return Double.parseDouble(this.value);
      } catch (NumberFormatException e) {
         return 0.0;
      }
   }

   public String[] getStringList() {
      return Arrays.copyOf(this.values, this.values.length);
   }

   public void set(String value) {
      this.value = value;
      this.changed = true;
   }

   public void set(String[] values) {
      this.values = Arrays.copyOf(values, values.length);
      this.changed = true;
   }

   public Property setLanguageKey(String langKey) {
      this.langKey = langKey;
      return this;
   }

   public String getLanguageKey() {
      return this.langKey;
   }

   public Property setRequiresMcRestart(boolean requiresMcRestart) {
      this.requiresMcRestart = requiresMcRestart;
      return this;
   }

   public boolean requiresMcRestart() {
      return this.requiresMcRestart;
   }

   public Property setMinValue(int minValue) {
      this.minValue = minValue;
      return this;
   }

   public Property setMaxValue(int maxValue) {
      this.maxValue = maxValue;
      return this;
   }

   public int getMinValue() {
      return this.minValue;
   }

   public int getMaxValue() {
      return this.maxValue;
   }

   public List<String> getValidStrings() {
      return this.validStrings == null ? new ArrayList<>() : new ArrayList<>(this.validStrings);
   }

   public boolean hasChanged() {
      return this.changed;
   }

   void resetChangedState() {
      this.changed = false;
   }
}
