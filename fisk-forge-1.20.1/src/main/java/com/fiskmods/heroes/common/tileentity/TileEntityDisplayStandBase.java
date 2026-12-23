package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.IEquipmentItem;
import com.fiskmods.heroes.common.network.MessageTileTrigger;
import com.fiskmods.heroes.common.network.MessageUpdateArmor;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.SHTileHelper;
import com.mojang.authlib.GameProfile;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import java.util.Random;
import java.util.UUID;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

public abstract class TileEntityDisplayStandBase extends TileEntityContainer implements MessageTileTrigger.ITileDataCallback {
   protected UUID owner;
   protected GameProfile internalProfile;
   public Player fakePlayer;
   private boolean isRedstonePowered;

   public TileEntityDisplayStandBase() {
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote && this.fakePlayer == null && this.internalProfile != null) {
         this.fakePlayer = this.createServerPlayer();
      }

      if (this.fakePlayer != null) {
         this.fakePlayer.ticksExisted++;
      }

      if (!(this instanceof IMultiTile) || SHTileHelper.getTileBase(this) == this) {
         if (this.worldObj.isRemote) {
            this.clientTick();
         }

         if (this.fakePlayer != null) {
            this.fakePlayer.onUpdate();
         }
      }
   }

   protected abstract Player createServerPlayer();

   @SideOnly(Side.CLIENT)
   protected abstract Player createClientPlayer();

   @SideOnly(Side.CLIENT)
   protected void clientTick() {
      if (this.fakePlayer == null && this.internalProfile != null) {
         this.fakePlayer = this.createClientPlayer();
      }
   }

   public void validate() {
      super.validate();
      if (this.internalProfile == null) {
         DimensionalCoords coords = new DimensionalCoords(this);
         Random rand = new Random(coords.hashCode());
         this.internalProfile = new GameProfile(new UUID(rand.nextLong(), rand.nextLong()), String.format("DisplayStand[%s]", coords));
      }
   }

   public void invalidate() {
      super.invalidate();
      if (this.fakePlayer != null) {
         this.fakePlayer.setDead();
         ASMHooks.onEntityRemoved(this.worldObj, this.fakePlayer);
      }
   }

   public UUID getOwner() {
      return this.owner;
   }

   public void setOwner(LivingEntity entity) {
      if (entity instanceof Player) {
         GameProfile profile = ((Player)entity).getGameProfile();
         if (profile != null && profile.getId() != null) {
            this.owner = profile.getId();
         }
      } else if (entity != null) {
         this.owner = entity.getUniqueID();
      }
   }

   public boolean isOwner(LivingEntity entity) {
      if (this.owner == null) {
         return false;
      }

      if (entity instanceof Player) {
         GameProfile profile = ((Player)entity).getGameProfile();
         if (profile != null && profile.getId() != null) {
            return this.owner.equals(profile.getId());
         }
      } else if (entity != null) {
         return this.owner.equals(entity.getUniqueID());
      }

      return false;
   }

   public void swapArmor(Player player) {
      if (!this.worldObj.isRemote) {
         boolean dirty = false;

         for (int i = 0; i < 4; i++) {
            ItemStack stack1 = player.getCurrentArmor(i);
            ItemStack stack2 = this.getStackInSlot(3 - i);
            if (!ItemStack.areItemStacksEqual(stack1, stack2)) {
               HeroIteration iter = HeroTracker.getHeroIterFromArmor(stack2);
               if (iter == null || !ItemHeroArmor.isSurvival(stack2) || FabricatorData.get(player).isUnlocked(iter.hero)) {
                  player.setCurrentItemOrArmor(1 + i, ItemStack.copyItemStack(stack2));
                  this.setInventorySlotContents(3 - i, ItemStack.copyItemStack(stack1));
                  dirty = true;
               }
            }
         }

         if (dirty) {
            SHNetworkManager.wrapper.sendTo(new MessageUpdateArmor(player), (ServerPlayer)player);
            this.markDirty();
         }
      }
   }

   public void swapItem(Player player, int backSlot, int handSlot) {
      ItemStack heldItem = player.getHeldItem();
      ItemStack displayEquipped = this.getStackInSlot(backSlot);
      ItemStack displayHeld = this.getStackInSlot(handSlot);
      if (heldItem == null && displayHeld == null
         || heldItem != null
            && heldItem.getItem() instanceof IEquipmentItem
            && ((IEquipmentItem)heldItem.getItem()).canEquip(heldItem, this)
            && (displayEquipped == null || displayHeld != null)) {
         if (!ItemStack.areItemStacksEqual(displayEquipped, heldItem)) {
            player.setCurrentItemOrArmor(0, ItemStack.copyItemStack(displayEquipped));
            this.setInventorySlotContents(backSlot, ItemStack.copyItemStack(heldItem));
            this.markDirty();
         }
      } else if (!ItemStack.areItemStacksEqual(displayHeld, heldItem)) {
         player.setCurrentItemOrArmor(0, ItemStack.copyItemStack(displayHeld));
         this.setInventorySlotContents(handSlot, ItemStack.copyItemStack(heldItem));
         this.markDirty();
      }
   }

   public boolean isRedstonePowered() {
      return this.isRedstonePowered;
   }

   public void updateRedstonePower() {
      if (!this.worldObj.isRemote) {
         boolean flag = this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord);
         if (this.isRedstonePowered != flag) {
            this.isRedstonePowered = flag;
            this.markBlockForUpdate();
         }
      }
   }

   @Override
   public void readCustomNBT(CompoundTag nbt) {
      super.readCustomNBT(nbt);
      this.isRedstonePowered = nbt.getBoolean("Powered");
      if (nbt.hasKey("Owner", 10)) {
         CompoundTag compound = nbt.getCompoundTag("Owner");
         if (compound.hasKey("UUIDMost", 4) && compound.hasKey("UUIDLeast", 4)) {
            this.owner = new UUID(compound.getLong("UUIDMost"), compound.getLong("UUIDLeast"));
         }
      }
   }

   @Override
   public void writeCustomNBT(CompoundTag nbt) {
      super.writeCustomNBT(nbt);
      nbt.setBoolean("Powered", this.isRedstonePowered);
      if (this.owner != null) {
         CompoundTag compound = new CompoundTag();
         compound.setLong("UUIDMost", this.owner.getMostSignificantBits());
         compound.setLong("UUIDLeast", this.owner.getLeastSignificantBits());
         nbt.setTag("Owner", compound);
      }
   }

   @Override
   public void receive(Player sender, ByteBuf buf) {
      if (!this.worldObj.isRemote) {
         if (sender.capabilities.isCreativeMode && sender.isSneaking()) {
            boolean flag = false;

            for (int i = 0; i < 4; i++) {
               ItemStack stack1 = sender.getCurrentArmor(3 - i);
               ItemStack stack2 = this.getStackInSlot(i);
               if (!ItemStack.areItemStacksEqual(stack1, stack2)) {
                  sender.setCurrentItemOrArmor(4 - i, ItemStack.copyItemStack(this.getStackInSlot(i)));
                  flag = true;
               }
            }

            if (flag) {
               SHNetworkManager.wrapper.sendTo(new MessageUpdateArmor(sender), (ServerPlayer)sender);
            }
         }
      }
   }
}
