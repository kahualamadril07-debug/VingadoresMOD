package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.EntityDisplayHologramClient;
import com.fiskmods.heroes.common.entity.player.EntityDisplayHologramServer;
import com.fiskmods.heroes.common.item.IEquipmentItem;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.phys.AABB;

public class TileEntityDisplayHologram extends TileEntityDisplayStandBase {
   public static final int SLOT_HAND = 4;
   public static final int SLOT_BACK = 5;
   private final ItemStack[] transitionInventory = new ItemStack[this.getSizeInventory()];
   public float transitionTimer;
   public float prevTransitionTimer;
   public boolean isTransitioning;
   public boolean hasInterference;
   public int interferenceTicks;
   public int updateMarkers;
   public float rotation;
   public boolean normalizeScale;
   public boolean idleAnimations = true;
   private AABB playerBounds;

   public TileEntityDisplayHologram() {
   }

   @Override
   protected Player createServerPlayer() {
      return new EntityDisplayHologramServer(this, this.internalProfile);
   }

   @SideOnly(Side.CLIENT)
   @Override
   protected Player createClientPlayer() {
      return new EntityDisplayHologramClient(this, this.internalProfile);
   }

   @Override
   public void updateEntity() {
      this.prevTransitionTimer = this.transitionTimer;
      if (this.fakePlayer != null) {
         if (this.interferenceTicks == 0 && this.isRedstonePowered()) {
            for (int i = 0; i < 5; i++) {
               this.fakePlayer.setCurrentItemOrArmor(4 - i, null);
            }
         } else if (!this.isTransitioning) {
            this.transitionTimer = this.prevTransitionTimer = 0.0F;

            for (int i = 0; i < 5; i++) {
               this.fakePlayer.setCurrentItemOrArmor(4 - i, this.getStackInSlot(i));
            }
         } else {
            if (this.transitionTimer < 1.0F) {
               this.transitionTimer += 0.125F;
            }

            if (this.transitionTimer >= 1.0F) {
               this.isTransitioning = false;
            }
         }
      }

      if (this.interferenceTicks > 0) {
         this.interferenceTicks--;
      }

      super.updateEntity();
      this.updateMarkers = 0;
   }

   @SideOnly(Side.CLIENT)
   @Override
   protected void clientTick() {
      super.clientTick();
      this.hasInterference = false;
      this.playerBounds = AABB.getBoundingBox(
         this.xCoord, this.yCoord, this.zCoord, this.xCoord, this.yCoord, this.zCoord
      );
      if (this.fakePlayer != null) {
         float scale = this.normalizeScale ? 1.0F : Vars.SCALE.get(this.fakePlayer);
         this.playerBounds = this.playerBounds
            .expand(scale * 0.3F, 0.0, scale * 0.3F)
            .addCoord(0.0, scale * 1.8F, 0.0)
            .offset(0.5, 0.0625, 0.5);
         this.hasInterference = this.interferenceTicks > 0
            || !this.worldObj.func_147461_a(this.playerBounds).isEmpty()
            || !this.worldObj.getEntitiesWithinAABBExcludingEntity(this.fakePlayer, this.playerBounds).isEmpty();
         ((EntityDisplayHologramClient)this.fakePlayer).updateEquippedItem(this.getStackInSlot(5));
      }
   }

   public ItemStack[] getTransitionInventory() {
      return this.transitionInventory;
   }

   public void setRotation(float rotation) {
      this.rotation = rotation;
   }

   public AABB getRenderBoundingBox() {
      return this.playerBounds != null ? this.playerBounds : AABB.getBoundingBox(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
   }

   public int getSizeInventory() {
      return 6;
   }

   public String getInventoryName() {
      return "gui.display_hologram";
   }

   @Override
   public void readCustomNBT(CompoundTag nbt) {
      super.readCustomNBT(nbt);
      this.rotation = nbt.getFloat("Rotation");
      this.normalizeScale = nbt.getBoolean("NormalizeScale");
      this.idleAnimations = nbt.getBoolean("IdleAnimations");
   }

   @Override
   public void writeCustomNBT(CompoundTag nbt) {
      super.writeCustomNBT(nbt);
      nbt.setFloat("Rotation", this.rotation);
      nbt.setBoolean("NormalizeScale", this.normalizeScale);
      nbt.setBoolean("IdleAnimations", this.idleAnimations);
   }

   @Override
   public Packet getDescriptionPacket() {
      CompoundTag nbt = new CompoundTag();
      this.writeCustomNBT(nbt);
      if (this.updateMarkers != 0) {
         nbt.setByte("UpdateMarkers", (byte)this.updateMarkers);
         if ((this.updateMarkers & 2) == 2) {
            ListTag list = new ListTag();

            for (int i = 0; i < this.transitionInventory.length; i++) {
               if (this.transitionInventory[i] != null) {
                  CompoundTag tag = new CompoundTag();
                  tag.setByte("Slot", (byte)i);
                  this.transitionInventory[i].writeToNBT(tag);
                  list.appendTag(tag);
               }
            }

            nbt.setTag("TransitionItems", list);
         }
      }

      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 1, nbt);
   }

   @Override
   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
      boolean flag = this.isRedstonePowered();
      ItemStack[] stacks = new ItemStack[this.getSizeInventory()];
      System.arraycopy(this.inventory, 0, stacks, 0, this.inventory.length);
      super.onDataPacket(net, pkt);
      if (flag != this.isRedstonePowered()) {
         this.markBlockForUpdate();
      }

      int markers = pkt.getNbtCompound().getByte("UpdateMarkers");
      if ((markers & 1) == 1) {
         this.interferenceTicks = 5;
      } else if (this.isTransitioning) {
         this.transitionTimer = this.prevTransitionTimer = 0.0F;
      } else {
         if ((markers & 2) == 2) {
            ListTag list = pkt.getNbtCompound().getTagList("TransitionItems", 10);
            Arrays.fill(this.transitionInventory, null);

            for (int i = 0; i < list.tagCount(); i++) {
               CompoundTag tag = list.getCompoundTagAt(i);
               byte slot = tag.getByte("Slot");
               if (slot >= 0 && slot < this.transitionInventory.length) {
                  this.transitionInventory[slot] = ItemStack.loadItemStackFromNBT(tag);
               }
            }
         }

         for (int i = 0; i < stacks.length; i++) {
            if (!ItemStack.areItemStacksEqual(stacks[i], this.inventory[i])) {
               System.arraycopy(stacks, 0, this.transitionInventory, 0, stacks.length);
               this.isTransitioning = true;
               break;
            }
         }
      }
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      switch (slot) {
         case 4:
            return true;
         case 5:
            return stack.getItem() instanceof IEquipmentItem && ((IEquipmentItem)stack.getItem()).canEquip(stack, this);
         default:
            return stack.getItem().isValidArmor(stack, slot, this.fakePlayer);
      }
   }

   @Override
   public void receive(Player sender, ByteBuf buf) {
      int i = buf.readByte() & 255;
      switch (i) {
         case 0:
            super.receive(sender, buf);
            break;
         case 1:
            this.normalizeScale = !this.normalizeScale;
            this.markDirty();
            break;
         case 2:
            this.idleAnimations = !this.idleAnimations;
            this.markDirty();
      }
   }
}
