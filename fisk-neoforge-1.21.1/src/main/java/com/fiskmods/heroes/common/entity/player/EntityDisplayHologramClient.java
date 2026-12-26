// Port fiel de EntityDisplayHologramClient (1.7.10) — fake player do holograma no cliente.
// NOTA (1.21.1): EntityOtherPlayerMP -> RemotePlayer; setEquipmentInSlot 1.7 (slots 4..0) ->
// setItemSlot moderno (HEAD..MAINHAND); posicoes absolutas via setPos (sem colisao, como o original).
package com.fiskmods.heroes.common.entity.player;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.js.hero.Phase;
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
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class EntityDisplayHologramClient extends RemotePlayer implements IDataHolder, IHeroTrackedEntity, DisplayEntity {
   private static final EquipmentSlot[] EQUIPMENT_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};

   private final DataContainer data = new EntityDisplayHologramClient.CustomDataHolderProxy(DataSyncer.NONE);
   public final TileEntityDisplayHologram displayStand;
   private HeroIteration wornSuit;
   private ItemStack backItem;

   public EntityDisplayHologramClient(TileEntityDisplayHologram tile, GameProfile profile) {
      super((ClientLevel)tile.getLevel(), profile);
      this.displayStand = tile;
      this.fallDistance = 0.0F;
      this.yBodyRot = 0.0F;
      this.tickCount = this.random.nextInt(100);
      this.setPos(tile.getBlockPos().getX() + 0.5F, tile.getBlockPos().getY() + 0.0625, tile.getBlockPos().getZ() + 0.5F);
      this.setYRot(0.0F);
      this.setXRot(0.0F);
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
         this.setItemSlot(EQUIPMENT_SLOTS[i], stacks[i]);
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

   // fiel: onUpdate original (func_70071_h_) — tick manual da tile (teleporta p/ fora do mundo no tickSuit)
   @Override
   public void tick() {
      this.xo = this.getX();
      this.yBodyRotO = this.yBodyRot;
      this.zo = this.getZ();
      this.updateWornSuit();
      this.setPos(this.displayStand.getBlockPos().getX() + 0.5F, -256.0, this.displayStand.getBlockPos().getZ() + 0.5F);
      FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.START);
      FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.END);
      DataVar.onUpdate(this);
      this.setPos(
         this.displayStand.getBlockPos().getX() + 0.5F,
         this.displayStand.getBlockPos().getY() + 0.0625F,
         this.displayStand.getBlockPos().getZ() + 0.5F
      );
   }

   // fiel: func_98034_c (isInvisibleToPlayer)
   @Override
   public boolean isInvisibleTo(Player player) {
      return true;
   }

   // fiel: func_82150_aj (isInvisible)
   @Override
   public boolean isInvisible() {
      return true;
   }

   private class CustomDataHolderProxy extends DataContainer {
      public CustomDataHolderProxy(DataSyncer syncer) {
         super(DataSyncer.NONE);
      }

      @SuppressWarnings("unchecked")
      @Override
      public <T> T get(DataVar<T> type) {
         if (EntityDisplayHologramClient.this.backItem != null) {
            if (type == Vars.EQUIPPED_QUIVER && EntityDisplayHologramClient.this.backItem.getItem() == ModItems.quiver) {
               return (T)(new Quiver(EntityDisplayHologramClient.this, EntityDisplayHologramClient.this.backItem));
            }

            if (type == Vars.EQUIPPED_QUIVER_SLOT && EntityDisplayHologramClient.this.backItem.getItem() == ModItems.quiver
               || type == Vars.EQUIPPED_TACHYON_DEVICE_SLOT && EntityDisplayHologramClient.this.backItem.getItem() == ModItems.tachyonDevice) {
               return (T)(Object)(byte)5;
            }

            if (type == Vars.EQUIPPED_AMMO_BAG && EntityDisplayHologramClient.this.backItem.getItem() == ModItems.ammoBag) {
               return (T)(Object)InventoryAmmoBag.pack(EntityDisplayHologramClient.this.backItem, 5);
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
