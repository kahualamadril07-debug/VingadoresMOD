// Port fiel de EntityDisplayStandClient (1.7.10) — fake player cliente do stand (aljava/tachyon/ammo bag do slot 4).
// NOTA (1.21.1): func_70106_y (setDead) -> remove(RemovalReason); slot via getItemStack da tile do port.
package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.quiver.Quiver;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.mojang.authlib.GameProfile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public class EntityDisplayStandClient extends EntityDisplayStandBaseClient<TileEntityDisplayStand> {
   public EntityDisplayStandClient(TileEntityDisplayStand tile, GameProfile profile) {
      super(tile, profile);
   }

   @Override
   public DisplayEntity.Type getDisplayType() {
      return DisplayEntity.Type.DISPLAY_STAND;
   }

   // fiel: func_70106_y original (setDead) — limpa os raios da trilha
   @Override
   public void remove(Entity.RemovalReason reason) {
      super.remove(reason);
      TrailHandler.lightningData.remove(this);
   }

   @SuppressWarnings("unchecked")
   @Override
   public <U> U get(DataVar<U> data) {
      ItemStack stack = this.displayStand.getItemStack(4);
      if (!stack.isEmpty()) {
         if (data == Vars.EQUIPPED_QUIVER && stack.getItem() == ModItems.quiver) {
            return (U)(new Quiver(this, stack));
         }

         if (data == Vars.EQUIPPED_QUIVER_SLOT && stack.getItem() == ModItems.quiver
            || data == Vars.EQUIPPED_TACHYON_DEVICE_SLOT && stack.getItem() == ModItems.tachyonDevice) {
            return (U)(Object)(byte)4;
         }

         if (data == Vars.EQUIPPED_AMMO_BAG && stack.getItem() == ModItems.ammoBag) {
            return (U)(Object)InventoryAmmoBag.pack(stack, 4);
         }
      }

      return super.get(data);
   }
}
