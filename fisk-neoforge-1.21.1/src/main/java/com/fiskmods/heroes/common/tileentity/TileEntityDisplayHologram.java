// Port fiel de TileEntityDisplayHologram (1.7.10) — holograma do fabricador (transição/interferência).
// NOTA (1.21.1): sync da tile via getUpdatePacket/getUpdateTag (markers fiéis); ITileDataCallback
// (rede F7) adiado — receive mantem a logica local.
package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.EntityDisplayHologramClient;
import com.fiskmods.heroes.common.entity.player.EntityDisplayHologramServer;
import com.fiskmods.heroes.common.item.IEquipmentItem;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class TileEntityDisplayHologram extends TileEntityDisplayStandBase {
   private static final EquipmentSlot[] EQUIPMENT_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};

   public static final int SLOT_HAND = 4;
   public static final int SLOT_BACK = 5;
   private final ItemStack[] transitionInventory;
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

   public TileEntityDisplayHologram(BlockPos pos, BlockState state) {
      super(createType(), pos, state);
      this.transitionInventory = new ItemStack[this.getSizeInventory()];
      Arrays.fill(this.transitionInventory, ItemStack.EMPTY);
   }

   private static BlockEntityType<?> createType() {
      return com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityDisplayHologram");
   }

   @Override
   protected Player createServerPlayer() {
      return new EntityDisplayHologramServer((net.minecraft.server.level.ServerLevel)this.level, this.internalProfile);
   }

   @Override
   protected Player createClientPlayer() {
      return new EntityDisplayHologramClient(this, this.internalProfile);
   }

   // fiel: func_145845_h (update) — transição/interferência do holograma
   @Override
   public void tick() {
      this.prevTransitionTimer = this.transitionTimer;
      if (this.fakePlayer != null) {
         if (this.interferenceTicks == 0 && this.isRedstonePowered()) {
            for (int i = 0; i < 5; i++) {
               this.fakePlayer.setItemSlot(EQUIPMENT_SLOTS[i], ItemStack.EMPTY);
            }
         } else if (!this.isTransitioning) {
            this.transitionTimer = this.prevTransitionTimer = 0.0F;

            for (int i = 0; i < 5; i++) {
               this.fakePlayer.setItemSlot(EQUIPMENT_SLOTS[i], this.getItemStack(i));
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

      super.tick();
      this.updateMarkers = 0;
   }

   // fiel: clientTick original — bounds do jogador e detecção de interferência
   @Override
   protected void clientTick() {
      super.clientTick();
      this.hasInterference = false;
      this.playerBounds = new AABB(this.worldPosition);
      if (this.fakePlayer != null) {
         float scale = this.normalizeScale ? 1.0F : Vars.SCALE.get(this.fakePlayer);
         AABB bounds = this.playerBounds.inflate(scale * 0.3F, 0.0, scale * 0.3F).move(0.0, scale * 1.8F, 0.0);
         this.playerBounds = new AABB(bounds.minX, bounds.minY, bounds.minZ, bounds.maxX + 0.5, bounds.maxY + 0.0625, bounds.maxZ + 0.5);
         this.hasInterference = this.interferenceTicks > 0
            || this.level != null && !this.level.noCollision(this.playerBounds)
            || this.level != null && !this.level.getEntities(this.fakePlayer, this.playerBounds).isEmpty();
         ((EntityDisplayHologramClient)this.fakePlayer).updateEquippedItem(this.getItemStack(5));
      }
   }

   public ItemStack[] getTransitionInventory() {
      return this.transitionInventory;
   }

   public void setRotation(float rotation) {
      this.rotation = rotation;
   }

   // NOTA: getRenderBoundingBox (playerBounds) removido do BlockEntity 1.21.1 — culling pelo shape do bloco

   @Override
   public int getSizeInventory() {
      return 6;
   }

   // fiel: func_145825_b (getName) — sem @Override: Container 1.21.1 nao expoe getDisplayName
   public Component getDisplayName() {
      return Component.translatable("gui.display_hologram");
   }

   @Override
   protected void loadAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries) {
      ItemStack[] stacks = null;
      boolean fromPacket = this.level != null && this.level.isClientSide() && compound.contains("UpdateMarkers", 1);
      if (fromPacket) {
         stacks = Arrays.copyOf(this.inventory, this.inventory.length);
      }

      super.loadAdditional(compound, registries);
      this.rotation = compound.getFloat("Rotation");
      this.normalizeScale = compound.getBoolean("NormalizeScale");
      this.idleAnimations = compound.getBoolean("IdleAnimations");
      // fiel: marcadores do pacote de update (func_145844_m/onDataPacket originais)
      if (fromPacket) {
         if (stacks != null) {
            this.handleUpdateMarkers(compound, stacks, registries);
         }
      }
   }

   private void handleUpdateMarkers(CompoundTag compound, ItemStack[] stacks, net.minecraft.core.HolderLookup.Provider registries) {
      int markers = compound.getByte("UpdateMarkers");
      if ((markers & 1) == 1) {
         this.interferenceTicks = 5;
      } else if (this.isTransitioning) {
         this.transitionTimer = this.prevTransitionTimer = 0.0F;
      } else {
         if ((markers & 2) == 2) {
            ListTag list = compound.getList("TransitionItems", 10);
            Arrays.fill(this.transitionInventory, ItemStack.EMPTY);

            for (int i = 0; i < list.size(); i++) {
               CompoundTag tag = list.getCompound(i);
               byte slot = tag.getByte("Slot");
               if (slot >= 0 && slot < this.transitionInventory.length) {
                  this.transitionInventory[slot] = ItemStack.parseOptional(registries, tag);
               }
            }
         }

         ItemStack[] current = this.getItemStacks();
         for (int i = 0; i < stacks.length; i++) {
            if (!ItemStack.isSameItemSameComponents(stacks[i], current[i])) {
               System.arraycopy(stacks, 0, this.transitionInventory, 0, stacks.length);
               this.isTransitioning = true;
               break;
            }
         }
      }
   }

   @Override
   protected void saveAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries) {
      super.saveAdditional(compound, registries);
      compound.putFloat("Rotation", this.rotation);
      compound.putBoolean("NormalizeScale", this.normalizeScale);
      compound.putBoolean("IdleAnimations", this.idleAnimations);
   }

   @Override
   public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
      CompoundTag tag = super.getUpdateTag(registries);
      if (this.updateMarkers != 0) {
         tag.putByte("UpdateMarkers", (byte)this.updateMarkers);
         if ((this.updateMarkers & 2) == 2) {
            ListTag list = new ListTag();

            for (int i = 0; i < this.transitionInventory.length; i++) {
               if (!this.transitionInventory[i].isEmpty()) {
                  CompoundTag itemTag = new CompoundTag();
                  itemTag.putByte("Slot", (byte)i);
                  this.transitionInventory[i].save(registries, itemTag);
                  list.add(itemTag);
               }
            }

            tag.put("TransitionItems", list);
         }
      }

      return tag;
   }

   @Override
   public Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   // fiel: func_94041_b (isItemValidForSlot)
   @Override
   public boolean canPlaceItem(int slot, ItemStack stack) {
      switch (slot) {
         case 4:
            return true;
         case 5:
            return stack.getItem() instanceof IEquipmentItem equipmentItem && equipmentItem.canEquip(stack, this);
         default:
            return stack.getItem() instanceof ArmorItem armor && armorSlotIndex(armor.getEquipmentSlot()) == slot;
      }
   }

   private static int armorSlotIndex(EquipmentSlot equipmentSlot) {
      return switch (equipmentSlot) {
         case HEAD -> 0;
         case CHEST -> 1;
         case LEGS -> 2;
         case FEET -> 3;
         default -> -1;
      };
   }

   // fiel: receive do ITileDataCallback original — NOTA: MessageTileTrigger (rede F7) adiado
   public void receive(Player sender, FriendlyByteBuf buf) {
      int i = buf.readByte() & 255;
      switch (i) {
         case 0:
            super.receive(sender, buf);
            break;
         case 1:
            this.normalizeScale = !this.normalizeScale;
            this.setChanged();
            break;
         case 2:
            this.idleAnimations = !this.idleAnimations;
            this.setChanged();
      }
   }
}
