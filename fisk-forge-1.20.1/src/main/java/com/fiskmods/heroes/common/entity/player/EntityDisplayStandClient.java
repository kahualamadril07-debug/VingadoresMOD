package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.quiver.Quiver;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.mojang.authlib.GameProfile;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.item.ItemStack;

@SideOnly(Side.CLIENT)
public class EntityDisplayStandClient extends EntityDisplayStandBaseClient<TileEntityDisplayStand> {
   public EntityDisplayStandClient(TileEntityDisplayStand tile, GameProfile profile) {
      super(tile, profile);
   }

   @Override
   public DisplayEntity.Type getDisplayType() {
      return DisplayEntity.Type.DISPLAY_STAND;
   }

   public void discard() {
      super.discard();
      TrailHandler.lightningData.remove(this);
   }

   @Override
   public <U> U get(DataVar<U> data) {
      ItemStack stack = this.displayStand.getStackInSlot(4);
      if (stack != null) {
         if (data == Vars.EQUIPPED_QUIVER && stack.getItem() == ModItems.quiver) {
            return (U)(new Quiver(this, stack));
         }

         if (data == Vars.EQUIPPED_QUIVER_SLOT && stack.getItem() == ModItems.quiver
            || data == Vars.EQUIPPED_TACHYON_DEVICE_SLOT && stack.getItem() == ModItems.tachyonDevice) {
            return (U)(byte)4;
         }

         if (data == Vars.EQUIPPED_AMMO_BAG && stack.getItem() == ModItems.ammoBag) {
            return (U)InventoryAmmoBag.pack(stack, 4);
         }
      }

      return super.get(data);
   }
}
