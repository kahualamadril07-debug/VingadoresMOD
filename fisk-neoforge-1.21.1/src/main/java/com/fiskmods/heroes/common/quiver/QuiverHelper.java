package com.fiskmods.heroes.common.quiver;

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

   // fiel: getArrowTypeToFire — original via Quiver.getType(quiver.getActiveSlot(player));
   // NOTA: o objeto Quiver do port e um stub vazio e ItemTrickArrow.getType ainda
   // retorna null (lote arrowtype); usa-se a flecha atual como fonte ate la.
   public static com.fiskmods.heroes.common.arrowtype.ArrowType getArrowTypeToFire(Player player) {
      ItemStack stack = Vars.CURRENT_ARROW.get(player);
      return stack != null ? com.fiskmods.heroes.common.item.ItemTrickArrow.getType(stack) : null;
   }

   // fiel: getArrowToFire/getQuiverInventory chegam com InventoryQuiver (lote arrowtype)
}
