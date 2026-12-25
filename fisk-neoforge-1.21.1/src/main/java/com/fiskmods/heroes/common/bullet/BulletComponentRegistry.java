package com.fiskmods.heroes.common.bullet;

import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskRegistryNumerical;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Port fiel de BulletComponentRegistry (1.7.10): registro de componentes de bala — original. */
public class BulletComponentRegistry<T extends BulletComponentRegistry.BulletComponent<T>> extends FiskRegistryNumerical<T> {
   private final Map<Item, T> itemMap = new HashMap<>();

   public BulletComponentRegistry(String key) {
      super("fiskheroes", key);
   }

   public Set<Item> getItems() {
      return this.itemMap.keySet();
   }

   public T fromItem(Item item) {
      return this.itemMap.get(item);
   }

   public T fromStack(ItemStack stack) {
      return stack != null && !stack.isEmpty() ? this.fromItem(stack.getItem()) : null;
   }

   public void register(int id, String key, T value, Item item) {
      this.addObject(id, key, value);
      this.itemMap.put(value.item = item, value);
   }

   public abstract static class BulletComponent<T extends BulletComponentRegistry.BulletComponent<T>> extends FiskRegistryEntry<T> {
      Item item;

      public BulletComponent() {
      }

      public Item getItem() {
         return this.item;
      }

      public String getName() {
         return this.getRegistryName().getPath();
      }

      public abstract String getLocalizedName();
   }
}
