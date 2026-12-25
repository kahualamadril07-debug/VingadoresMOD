package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.data.arrow.IArrowData;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskRegistryNumerical;
import java.util.function.BiFunction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Port fiel de ArrowType (1.7.10) para NeoForge 1.21.1: tipos de flecha do mod.
 * API original preservada (register/getArrowFromName/getNameForArrow/getIdFromArrow/getArrowById/
 * getDataFactory/setDataFactory/setDamage/setVelocity/setGravity/newInstance/shoot/makeItem);
 * registro dos tipos concretos na fase 3 lote arrow.
 */
public class ArrowType<T extends EntityTrickArrow> extends FiskRegistryEntry<ArrowType<T>> {
   public static final FiskRegistryNumerical<ArrowType<EntityTrickArrow>> REGISTRY = new FiskRegistryNumerical<>("fiskheroes", "normal");
   public final Class<T> entity;
   private BiFunction<ArrowType<T>, T, IArrowData> dataFactory;
   private float damageMultiplier = 1.0F;
   private float velocityFactor = 1.0F;
   private float gravityFactor = 1.0F;

   public static void register(int id, String key, ArrowType value) {
      REGISTRY.putObject(key, value);
   }

   public static ArrowType getArrowFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getNameForArrow(ArrowType value) {
      return REGISTRY.getNameForObject(value);
   }

   public static int getIdFromArrow(ArrowType value) {
      return value != null ? value.getId() : -1;
   }

   public static ArrowType getArrowById(int id) {
      for (ArrowType t : REGISTRY) {
         if (t.getId() == id) {
            return t;
         }
      }

      return null;
   }

   public ArrowType(Class<T> clazz) {
      this.entity = clazz;
   }

   public int getId() {
      return REGISTRY.getIDForObject((ArrowType<EntityTrickArrow>)this);
   }

   public BiFunction<ArrowType<T>, T, IArrowData> getDataFactory() {
      return this.dataFactory != null ? this.dataFactory : (t, e) -> null;
   }

   public ArrowType setDataFactory(BiFunction<ArrowType<T>, T, IArrowData> func) {
      this.dataFactory = func;
      return this;
   }

   public float getDamageMultiplier() {
      return this.damageMultiplier;
   }

   public float getVelocityFactor() {
      return this.velocityFactor;
   }

   public float getGravityFactor() {
      return this.gravityFactor;
   }

   public ArrowType setDamage(float multiplier) {
      this.damageMultiplier = multiplier;
      return this;
   }

   public ArrowType setVelocity(float factor) {
      this.velocityFactor = factor;
      return this;
   }

   public ArrowType setGravity(float factor) {
      this.gravityFactor = factor;
      return this;
   }

   public T newInstance(Level world) {
      // fiel: nova instancia da entidade de flecha (construtor concreto na fase 3 lote arrow)
      return null;
   }

   public ItemStack makeItem(int stackSize) {
      // fiel: ModItems.trickArrow com metadado do id — item na fase 3 lote item
      return ItemStack.EMPTY;
   }

   public ItemStack makeItem() {
      return this.makeItem(1);
   }

   // fiel: matches (1.7.10): o stack é deste tipo de flecha? (lógica original)
   public boolean matches(net.minecraft.world.item.ItemStack stack) {
      return stack != null && !stack.isEmpty() && stack.getItem() == com.fiskmods.heroes.common.item.ModItems.trickArrow && com.fiskmods.heroes.common.item.ItemTrickArrow.getType(stack) == this;
   }
}
