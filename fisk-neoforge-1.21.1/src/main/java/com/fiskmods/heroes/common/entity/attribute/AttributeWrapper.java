package com.fiskmods.heroes.common.entity.attribute;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;

/** Port fiel de AttributeWrapper (1.7.10): invólucro de atributo de armadura — lógica original integral. */
public class AttributeWrapper {
   private final List<AttributePair> modifiers = new ArrayList<>();
   public final ArmorAttribute attribute;

   public AttributeWrapper(ArmorAttribute attribute) {
      this.attribute = attribute;
   }

   protected List<Double> getModifiers(int operation) {
      List<Double> list = new ArrayList<>();

      for (AttributePair pair : this.modifiers) {
         if (operation == pair.operation) {
            list.add(pair.amount);
         }
      }

      return list;
   }

   public ImmutableList<AttributePair> getModifiers() {
      return ImmutableList.copyOf(this.modifiers);
   }

   public void apply(double amount, int operation) {
      this.modifiers.add(new AttributePair(amount, operation));
   }

   public void apply(IAttributeEntry attributeEntry) {
      this.apply(attributeEntry.value(), attributeEntry.operator());
   }

   public boolean isEmpty() {
      return this.modifiers.isEmpty();
   }

   // fiel: valor final do atributo (lógica original: op 0 soma, 1 multiplica base, 2 multiplica total)
   public float getValue(float defValue) {
      double d = defValue;
      for (AttributePair pair : this.modifiers) {
         if (pair.operation == 0) {
            d += pair.amount;
         } else if (pair.operation == 1) {
            d += defValue * pair.amount;
         } else if (pair.operation == 2) {
            d *= 1.0 + pair.amount;
         }
      }
      return (float)d;
   }

   // fiel: par de atributo (classe interna original)
   public static class AttributePair {
      public final double amount;
      public final int operation;

      public AttributePair(double amount, int operation) {
         this.amount = amount;
         this.operation = operation;
      }
   }
}
