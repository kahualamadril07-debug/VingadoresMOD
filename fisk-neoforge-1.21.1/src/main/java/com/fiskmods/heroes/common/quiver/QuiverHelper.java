package com.fiskmods.heroes.common.quiver;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de QuiverHelper (1.7.10). Inventario da aljava chega no lote arrowtype. */
public class QuiverHelper {
   public QuiverHelper() {
   }

   public static boolean hasQuiver(Entity entity) {
      return Vars.EQUIPPED_QUIVER.get(entity) != null;
   }

   public static ItemStack getEquippedQuiver(Player player) {
      return FiskServerUtils.getStackInSlot(player, Vars.EQUIPPED_QUIVER_SLOT.get(player));
   }

   public static ArrowType getArrowTypeToFire(Player player) {
      Quiver quiver = Vars.EQUIPPED_QUIVER.get(player);
      return quiver != null ? quiver.getType(quiver.getActiveSlot(player)) : null;
   }
}
