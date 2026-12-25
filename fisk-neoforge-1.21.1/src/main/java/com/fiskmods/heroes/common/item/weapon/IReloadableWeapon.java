package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.hero.Hero;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de IReloadableWeapon (1.7.10): armas recarregáveis (guns). */
public interface IReloadableWeapon {
   String TAG_AMMO = "Ammo";

   // adaptacao: defaults 0 ate as armas concretas (assinaturas originais preservadas)
   default int getReloadTime(ItemStack stack, LivingEntity entity, Hero hero) {
      return 0;
   }

   default int getMaxAmmo(ItemStack stack) {
      return 0;
   }

   // fiel: consome 1 munição (se houver)
   default void consumeAmmo(ItemStack stack) {
      int ammo = getAmmo(stack);
      if (ammo > 0) {
         setAmmo(stack, ammo - 1);
      }
   }

   // fiel: pode recarregar se ammo < max
   default boolean canReload(ItemStack stack, Player player, Hero hero) {
      return getAmmo(stack) < this.getMaxAmmo(stack);
   }

   // fiel: recarrega até o máximo
   default void reload(ItemStack stack, Player player, Hero hero) {
      setAmmo(stack, this.getMaxAmmo(stack));
   }

   // fiel: lê "Ammo" (short & 65535) do NBT
   static int getAmmo(ItemStack stack) {
      net.minecraft.nbt.CompoundTag tag = com.fiskmods.heroes.util.SaveHelper.getTagCopy(stack);
      return tag != null ? tag.getShort(TAG_AMMO) & 65535 : 0;
   }

   // fiel: grava "Ammo"
   static ItemStack setAmmo(ItemStack stack, int ammo) {
      com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack).putShort(TAG_AMMO, (short)ammo);
      return stack;
   }
}
