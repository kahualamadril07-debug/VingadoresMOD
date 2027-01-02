package com.fiskmods.fisktag.common.weapon.activation;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de Activation (1.7.10): func_70694_bm (getHeldItem) vira getMainHandItem. */
public interface Activation {
   Predicate<Entity> HAS_ANIM = SHPredicates.entityPred(
      t -> Optional.ofNullable(t instanceof LivingEntity le ? le.getMainHandItem() : null).flatMap(FiskTagWeapon::get).map(u -> u.activation.hasAnimation()).orElse(true)
   );

   void onItemRightClick(LivingEntity var1, ItemStack var2, FiskTagWeapon var3);

   default void onUsingTick(Player player, ItemStack stack, FiskTagWeapon weapon, int count) {
   }

   default void onPlayerStoppedUsing(Player player, ItemStack stack, FiskTagWeapon weapon, int count) {
   }

   default void onUpdate(Entity entity, ItemStack stack, FiskTagWeapon weapon, boolean isHeld) {
   }

   default int getMaxItemUseDuration(ItemStack stack, FiskTagWeapon weapon) {
      return 0;
   }

   default boolean canUse(LivingEntity entity, ItemStack stack, FiskTagWeapon weapon) {
      return Vars.AIMING_TIMER.get(entity) > 0.5F && weapon.hasPermission(entity) && !weapon.isOutOfAmmo(entity, stack);
   }

   default boolean hasAnimation() {
      return false;
   }

   void read(JsonReader var1, String var2, JsonToken var3) throws IOException;

   static Activation read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return ActivationType.NORMAL.activation.get();
      }

      Activation activation = null;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("type") && in.peek() == JsonToken.STRING) {
               try {
                  activation = ActivationType.valueOf(name = in.nextString()).activation.get();
               } catch (IllegalArgumentException e) {
                  HeroPackEngine.warnWithPath("Unknown weapon activation type '{}'", name);
               }
               continue;
            }

            if (activation != null) {
               activation.read(in, name, in.peek());
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return activation != null ? activation : ActivationType.NORMAL.activation.get();
   }
}
