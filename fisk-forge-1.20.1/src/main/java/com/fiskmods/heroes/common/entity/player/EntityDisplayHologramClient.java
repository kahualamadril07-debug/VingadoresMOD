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
import net.minecraftforge.event.TickEvent.Phase;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.EntityOtherPlayerMP;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@SideOnly(Side.CLIENT)
public class EntityDisplayHologramClient extends EntityOtherPlayerMP implements IDataHolder, IHeroTrackedEntity, DisplayEntity {
   private final DataContainer data = new EntityDisplayHologramClient.CustomDataHolderProxy(DataSyncer.NONE);
   public final TileEntityDisplayHologram displayStand;
   private HeroIteration wornSuit;
   private ItemStack backItem;

   public EntityDisplayHologramClient(TileEntityDisplayHologram tile, GameProfile profile) {
      super(tile.getWorld(), profile);
      this.displayStand = tile;
      this.width = 0.6F;
      this.height = 1.8F;
      this.yOffset = 0.0F;
      this.rotationYawHead = 0.0F;
      this.ticksExisted = this.rand.nextInt(100);
      this.setLocationAndAngles(tile.xCoord + 0.5F, tile.yCoord + 0.0625, tile.zCoord + 0.5F, 0.0F, 0.0F);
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
         this.setCurrentItemOrArmor(4 - i, stacks[i]);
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

   public void onUpdate() {
      this.prevRotationYaw = this.rotationYaw;
      this.prevRotationYawHead = this.rotationYawHead;
      this.prevRotationPitch = this.rotationPitch;
      this.updateWornSuit();
      this.setLocationAndAngles(this.displayStand.xCoord + 0.5F, -256.0, this.displayStand.zCoord + 0.5F, 0.0F, 0.0F);
      FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.START);
      FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.END);
      DataVar.onUpdate(this);
      this.setLocationAndAngles(
         this.displayStand.xCoord + 0.5F, this.displayStand.yCoord + 0.0625F, this.displayStand.zCoord + 0.5F, 0.0F, 0.0F
      );
   }

   public boolean isInvisibleToPlayer(Player player) {
      return true;
   }

   public boolean isInvisible() {
      return true;
   }

   private class CustomDataHolderProxy extends DataContainer {
      public CustomDataHolderProxy(DataSyncer syncer) {
         super(DataSyncer.NONE);
      }

      @Override
      public <T> T get(DataVar<T> type) {
         if (EntityDisplayHologramClient.this.backItem != null) {
            if (type == Vars.EQUIPPED_QUIVER && EntityDisplayHologramClient.this.backItem.getItem() == ModItems.quiver) {
               return (T)(new Quiver(EntityDisplayHologramClient.this, EntityDisplayHologramClient.this.backItem));
            }

            if (type == Vars.EQUIPPED_QUIVER_SLOT && EntityDisplayHologramClient.this.backItem.getItem() == ModItems.quiver
               || type == Vars.EQUIPPED_TACHYON_DEVICE_SLOT && EntityDisplayHologramClient.this.backItem.getItem() == ModItems.tachyonDevice) {
               return (T)(byte)5;
            }

            if (type == Vars.EQUIPPED_AMMO_BAG && EntityDisplayHologramClient.this.backItem.getItem() == ModItems.ammoBag) {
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
