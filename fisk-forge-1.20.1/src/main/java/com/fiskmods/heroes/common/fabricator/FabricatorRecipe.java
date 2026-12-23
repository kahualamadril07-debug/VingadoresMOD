package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.NBTTagPredicate;
import com.google.common.collect.ImmutableMap;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

public class FabricatorRecipe {
   public final ImmutableMap<FabricatorRecipe.RecipeStack, Integer> items;
   public final boolean isCosmic;

   public FabricatorRecipe(Map<FabricatorRecipe.RecipeStack, Integer> map, boolean cosmic) {
      this.items = ImmutableMap.copyOf(map);
      this.isCosmic = cosmic;
   }

   public static class Adapter extends JsonTypeDeserializer<FabricatorRecipe> {
      public Adapter() {
      }

      public FabricatorRecipe deserialize(JsonReader in) throws IOException {
         Map<FabricatorRecipe.RecipeStack, Integer> map = new HashMap<>();
         boolean cosmic = false;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("items") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        ItemStack stack = FiskServerUtils.getStackFrom(in.nextName());
                        if (stack != null && in.peek() == JsonToken.NUMBER) {
                           map.put(new FabricatorRecipe.RecipeStack(stack), (int)in.nextDouble());
                           continue;
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }

               if (name.equals("isCosmic") && in.peek() == JsonToken.BOOLEAN) {
                  cosmic = in.nextBoolean();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new FabricatorRecipe(map, cosmic);
      }
   }

   public static class RecipeStack {
      public final Item item;
      public final int metadata;
      public final CompoundTag tag;
      public final NBTTagPredicate tagPredicate;

      public RecipeStack(Item item, int metadata, CompoundTag tag) {
         this.item = item;
         this.metadata = metadata;
         this.tag = tag;
         this.tagPredicate = NBTTagPredicate.from(tag);
      }

      public RecipeStack(ItemStack stack) {
         this(stack.getItem(), stack.getMetadata(), stack.getTagCompound());
      }

      public boolean matches(ItemStack stack) {
         return stack != null
            && stack.getItem() == this.item
            && (this.metadata < 0 || stack.getMaxDurability() > 0 || stack.getMetadata() == this.metadata)
            && this.tagPredicate.test(stack.getTagCompound());
      }

      public boolean isWildcard() {
         return this.metadata < 0;
      }

      public ItemStack createStack(int stackSize) {
         ItemStack stack = new ItemStack(this.item, stackSize, this.metadata < 0 ? 0 : this.metadata);
         stack.setTagCompound(this.tag);
         return stack;
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.item, this.metadata);
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         }

         if (!(obj instanceof FabricatorRecipe.RecipeStack)) {
            return false;
         }

         FabricatorRecipe.RecipeStack other = (FabricatorRecipe.RecipeStack)obj;
         return Objects.equals(this.item, other.item) && this.metadata == other.metadata && Objects.equals(this.tag, other.tag);
      }
   }
}
