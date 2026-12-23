package com.fiskmods.fsk;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public class Var implements DoubleSupplier, DoubleConsumer, BooleanSupplier, Consumer<Boolean> {
   public final String name;
   public final int index;
   private double value;

   public Var(String name, int index, double value) {
      this.name = name;
      this.index = index;
      this.value = value;
   }

   public double getAsDouble() {
      return this.value;
   }

   public void accept(double value) {
      this.value = value;
   }

   public boolean getAsBoolean() {
      return this.getAsDouble() == 1.0;
   }

   public void accept(Boolean value) {
      this.accept(value ? 1.0 : 0.0);
   }

   public void not() {
      this.accept(!this.getAsBoolean());
   }

   public Var invert() {
      return new Var.NegVar();
   }

   public String toString() {
      return String.format("Var[%s|\"%s\"=%s]", this.index, this.name, this.value);
   }

   private class NegVar extends Var {
      public NegVar() {
         super(Var.this.name, Var.this.index, 0.0);
      }

      public double getAsDouble() {
         return -Var.this.getAsDouble();
      }

      public void accept(double value) {
         Var.this.accept(value);
      }

      public Var invert() {
         return Var.this;
      }

      public String toString() {
         return Var.this.toString();
      }
   }
}
