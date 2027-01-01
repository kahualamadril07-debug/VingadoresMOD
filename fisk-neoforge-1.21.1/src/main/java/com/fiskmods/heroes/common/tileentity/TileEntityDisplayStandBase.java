// Port fiel de TileEntityDisplayStandBase (1.7.10) — base dos stands (fake player, redstone, dono, swap).
// NOTA (1.21.1): tick via ticker do bloco (func_145845_h); ITileDataCallback/MessageUpdateArmor
// (rede F7) adiados — receive/swapArmor mantem a logica local; ASMHooks.onEntityRemoved adiado (ASM).
// F7d: MessageUpdateArmor ativo (swapArmor e o ramo creative+shift do receive).
package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.network.MessageUpdateArmor;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.IEquipmentItem;
import com.fiskmods.heroes.util.SHTileHelper;
import com.mojang.authlib.GameProfile;
import java.util.Random;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileEntityDisplayStandBase extends TileEntityContainer {
   private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

   protected UUID owner;
   protected GameProfile internalProfile;
   public Player fakePlayer;
   private boolean isRedstonePowered;

   public TileEntityDisplayStandBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   // fiel: func_145845_h (update da tile) — chamado pelo ticker do bloco; o ++ manual do
   // fakePlayer e fiel (tick() moderno das entidades display nao chama super)
   public void tick() {
      if (this.level != null && !this.level.isClientSide() && this.fakePlayer == null && this.internalProfile != null) {
         this.fakePlayer = this.createServerPlayer();
      }

      if (this.fakePlayer != null) {
         this.fakePlayer.tickCount++;
      }

      if (!(this instanceof IMultiTile) || SHTileHelper.getTileBase(this) == this) {
         if (this.level != null && this.level.isClientSide()) {
            this.clientTick();
         }

         if (this.fakePlayer != null) {
            this.fakePlayer.tick();
         }
      }
   }

   protected abstract Player createServerPlayer();

   protected abstract Player createClientPlayer();

   protected void clientTick() {
      if (this.fakePlayer == null && this.internalProfile != null) {
         this.fakePlayer = this.createClientPlayer();
      }
   }

   @Override
   public void onLoad() {
      super.onLoad();
      if (this.internalProfile == null) {
         DimensionalCoords coords = new DimensionalCoords(this);
         Random rand = new Random(coords.hashCode());
         this.internalProfile = new GameProfile(new UUID(rand.nextLong(), rand.nextLong()), String.format("DisplayStand[%s]", coords));
      }
   }

   @Override
   public void setRemoved() {
      super.setRemoved();
      if (this.fakePlayer != null) {
         this.fakePlayer.discard();
         // NOTA: ASMHooks.onEntityRemoved adiado (lote ASM)
      }
   }

   public UUID getOwner() {
      return this.owner;
   }

   public void setOwner(LivingEntity entity) {
      if (entity instanceof Player player) {
         GameProfile profile = player.getGameProfile();
         if (profile != null && profile.getId() != null) {
            this.owner = profile.getId();
         }
      } else if (entity != null) {
         this.owner = entity.getUUID();
      }
   }

   public boolean isOwner(LivingEntity entity) {
      if (this.owner == null) {
         return false;
      }

      if (entity instanceof Player player) {
         GameProfile profile = player.getGameProfile();
         if (profile != null && profile.getId() != null) {
            return this.owner.equals(profile.getId());
         }
      } else if (entity != null) {
         return this.owner.equals(entity.getUUID());
      }

      return false;
   }

   public void swapArmor(Player player) {
      if (this.level != null && !this.level.isClientSide()) {
         boolean dirty = false;

         for (int i = 0; i < 4; i++) {
            ItemStack stack1 = player.getItemBySlot(ARMOR_SLOTS[i]);
            ItemStack stack2 = this.getItemStack(3 - i);
            if (!ItemStack.isSameItemSameComponents(stack1, stack2)) {
               HeroIteration iter = HeroTracker.getHeroIterFromArmor(stack2);
               if (iter == null || !ItemHeroArmor.isSurvival(stack2) || FabricatorData.get(player).isUnlocked(iter.hero)) {
                  player.setItemSlot(ARMOR_SLOTS[i], stack2.copy());
                  this.setItem(3 - i, stack1.copy());
                  dirty = true;
               }
            }
         }

         if (dirty) {
            SHNetworkManager.wrapper.sendTo(new MessageUpdateArmor(player), (net.minecraft.server.level.ServerPlayer)player);
            this.setChanged();
         }
      }
   }

   public void swapItem(Player player, int backSlot, int handSlot) {
      ItemStack heldItem = player.getMainHandItem();
      ItemStack displayEquipped = this.getItemStack(backSlot);
      ItemStack displayHeld = this.getItemStack(handSlot);
      if (heldItem.isEmpty() && displayHeld.isEmpty()
         || !heldItem.isEmpty()
            && heldItem.getItem() instanceof IEquipmentItem equipmentItem
            && equipmentItem.canEquip(heldItem, this)
            && (displayEquipped.isEmpty() || !displayHeld.isEmpty())) {
         if (!ItemStack.isSameItemSameComponents(displayEquipped, heldItem)) {
            player.setItemSlot(EquipmentSlot.MAINHAND, displayEquipped.copy());
            this.setItem(backSlot, heldItem.copy());
            this.setChanged();
         }
      } else if (!ItemStack.isSameItemSameComponents(displayHeld, heldItem)) {
         player.setItemSlot(EquipmentSlot.MAINHAND, displayHeld.copy());
         this.setItem(handSlot, heldItem.copy());
         this.setChanged();
      }
   }

   public boolean isRedstonePowered() {
      return this.isRedstonePowered;
   }

   public void updateRedstonePower() {
      if (this.level != null && !this.level.isClientSide()) {
         boolean flag = this.level.hasNeighborSignal(this.worldPosition);
         if (this.isRedstonePowered != flag) {
            this.isRedstonePowered = flag;
            this.setChanged();
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
         }
      }
   }

   @Override
   protected void saveAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries) {
      super.saveAdditional(compound, registries);
      compound.putBoolean("Powered", this.isRedstonePowered);
      if (this.owner != null) {
         CompoundTag tag = new CompoundTag();
         tag.putLong("UUIDMost", this.owner.getMostSignificantBits());
         tag.putLong("UUIDLeast", this.owner.getLeastSignificantBits());
         compound.put("Owner", tag);
      }
   }

   @Override
   protected void loadAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries) {
      super.loadAdditional(compound, registries);
      this.isRedstonePowered = compound.getBoolean("Powered");
      if (compound.contains("Owner", 10)) {
         CompoundTag tag = compound.getCompound("Owner");
         if (tag.contains("UUIDMost", 4) && tag.contains("UUIDLeast", 4)) {
            this.owner = new UUID(tag.getLong("UUIDMost"), tag.getLong("UUIDLeast"));
         }
      }
   }

   // fiel: receive do ITileDataCallback original — NOTA: MessageTileTrigger (rede F7) adiado;
   // a logica local (creative+shift troca a armadura) fica p/ o handler de rede quando entrar
   public void receive(Player sender, FriendlyByteBuf buf) {
      if (this.level != null && !this.level.isClientSide()) {
         if (sender.getAbilities().instabuild && sender.isShiftKeyDown()) {
            boolean flag = false;

            for (int i = 0; i < 4; i++) {
               ItemStack stack1 = sender.getItemBySlot(ARMOR_SLOTS[3 - i]);
               ItemStack stack2 = this.getItemStack(i);
               if (!ItemStack.isSameItemSameComponents(stack1, stack2)) {
                  sender.setItemSlot(ARMOR_SLOTS[3 - i], this.getItemStack(i).copy());
                  flag = true;
               }
            }

            if (flag) {
               SHNetworkManager.wrapper.sendTo(new MessageUpdateArmor(sender), (net.minecraft.server.level.ServerPlayer)sender);
            }
         }
      }
   }
}
