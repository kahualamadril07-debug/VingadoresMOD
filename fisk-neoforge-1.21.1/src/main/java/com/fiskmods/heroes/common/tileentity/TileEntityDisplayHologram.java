package com.fiskmods.heroes.common.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de TileEntityDisplayHologram (1.7.10): campos do renderer fiéis.
 * NOTA: fakePlayer (EntityDisplayHologramClient) é do lote entity (fake
 * players); aqui só o tipo Player e os campos de renderização.
 */
public class TileEntityDisplayHologram extends BlockEntity {
   public static final int SLOT_HAND = 4;
   public static final int SLOT_BACK = 5;
   public float transitionTimer;
   public float prevTransitionTimer;
   public boolean isTransitioning;
   public boolean hasInterference;
   public int interferenceTicks;
   public int updateMarkers;
   public float rotation;
   public boolean normalizeScale;
   public boolean idleAnimations = true;
   public Player fakePlayer;
   public ItemStack[] transitionInventory;
   // fiel: 6 slots do original
   public final ItemStack[] inventory = new ItemStack[6];

   public TileEntityDisplayHologram(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityDisplayHologram"), pos, state);
   }

   public ItemStack[] getItemStacks() {
      return this.inventory;
   }

   public ItemStack[] getTransitionInventory() {
      return this.transitionInventory;
   }

   public boolean isRedstonePowered() {
      return this.level != null && this.level.hasNeighborSignal(this.worldPosition);
   }
}
