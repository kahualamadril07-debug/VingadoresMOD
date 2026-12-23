package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.quiver.Quiver;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import com.fiskmods.heroes.util.SHHelper;
import com.mojang.authlib.GameProfile;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

@SideOnly(Side.CLIENT)
public class EntityDisplayHologramClient extends EntityOtherPlayerMP implements IDataHolder, IHeroTrackedEntity, DisplayEntity {
   private final DataContainer data = new EntityDisplayHologramClient.CustomDataHolderProxy(DataSyncer.NONE);
   public final TileEntityDisplayHologram displayStand;
   private HeroIteration wornSuit;
   private ItemStack backItem;

   public EntityDisplayHologramClient(TileEntityDisplayHologram tile, GameProfile profile) {
      super(tile.func_145831_w(), profile);
      this.displayStand = tile;
      this.field_70130_N = 0.6F;
      this.field_70131_O = 1.8F;
      this.field_70129_M = 0.0F;
      this.field_70759_as = 0.0F;
      this.field_70173_aa = this.field_70146_Z.nextInt(100);
      this.func_70012_b(tile.field_145851_c + 0.5F, tile.field_145848_d + 0.0625, tile.field_145849_e + 0.5F, 0.0F, 0.0F);
   }

   @Override
   public DataContainer getData() {
      return this.data;
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   @Override
   public DisplayEntity.Type getDisplayType() {
      return DisplayEntity.Type.HOLOGRAM;
   }

   public void update(ItemStack[] stacks) {
      for (int i = 0; i < 5; i++) {
         this.func_70062_b(4 - i, stacks[i]);
      }

      this.updateWornSuit();
      this.updateEquippedItem(stacks[5]);
   }

   public void updateWornSuit() {
      this.wornSuit = HeroTracker.getHeroIter(SHHelper.getEquipment(this), null);
   }

   public void updateEquippedItem(ItemStack stack) {
      this.backItem = stack;
   }

   public ItemStack getBackItem() {
      return this.backItem;
   }

   public void func_70071_h_() {
      this.field_70126_B = this.field_70177_z;
      this.field_70758_at = this.field_70759_as;
      this.field_70127_C = this.field_70125_A;
      this.updateWornSuit();
      this.func_70012_b(this.displayStand.field_145851_c + 0.5F, -256.0, this.displayStand.field_145849_e + 0.5F, 0.0F, 0.0F);
      FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.START);
      FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.END);
      DataVar.onUpdate(this);
      this.func_70012_b(
         this.displayStand.field_145851_c + 0.5F, this.displayStand.field_145848_d + 0.0625F, this.displayStand.field_145849_e + 0.5F, 0.0F, 0.0F
      );
   }

   public boolean func_98034_c(EntityPlayer player) {
      return true;
   }

   public boolean func_82150_aj() {
      return true;
   }

   private class CustomDataHolderProxy extends DataContainer {
      public CustomDataHolderProxy(DataSyncer syncer) {
         super(DataSyncer.NONE);
      }

      @Override
      public <T> T get(DataVar<T> type) {
         if (EntityDisplayHologramClient.this.backItem != null) {
            if (type == Vars.EQUIPPED_QUIVER && EntityDisplayHologramClient.this.backItem.func_77973_b() == ModItems.quiver) {
               return (T)(new Quiver(EntityDisplayHologramClient.this, EntityDisplayHologramClient.this.backItem));
            }

            if (type == Vars.EQUIPPED_QUIVER_SLOT && EntityDisplayHologramClient.this.backItem.func_77973_b() == ModItems.quiver
               || type == Vars.EQUIPPED_TACHYON_DEVICE_SLOT && EntityDisplayHologramClient.this.backItem.func_77973_b() == ModItems.tachyonDevice) {
               return (T)(byte)5;
            }

            if (type == Vars.EQUIPPED_AMMO_BAG && EntityDisplayHologramClient.this.backItem.func_77973_b() == ModItems.ammoBag) {
               return (T)InventoryAmmoBag.pack(EntityDisplayHologramClient.this.backItem, 5);
            }
         }

         return super.get(type);
      }

      @Override
      public <T> void put(DataVar<T> type, T value) {
         if (type != Vars.EQUIPPED_QUIVER && type != Vars.EQUIPPED_QUIVER_SLOT && type != Vars.EQUIPPED_TACHYON_DEVICE_SLOT && type != Vars.EQUIPPED_AMMO_BAG) {
            super.put(type, value);
         }
      }
   }
}
