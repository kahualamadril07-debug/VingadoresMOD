package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.item.ItemDisplayCase;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de TileEntityDisplayStand (1.7.10): campos/métodos do renderer
 * fiéis. NOTA: fakePlayer/perfil são do lote entity (fake players); getCasing
 * lê o slot 5 na fase entity — aqui devolve o casing vazio.
 */
public class TileEntityDisplayStand extends BlockEntity {
   public static final int SLOT_BACK = 4;
   public static final int SLOT_CASING = 5;
   public static final int SLOT_HAND = 6;
   public boolean fixHatLayer;
   public Player fakePlayer;
   private GameProfile displayProfile;
   private int displayColor;
   // fiel: 7 slots do original (armadura 0-3, costas 4, casing 5, mão 6)
   public final ItemStack[] inventory = new ItemStack[7];

   public TileEntityDisplayStand(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityDisplayStand"), pos, state);
   }

   public ItemStack[] getItemStacks() {
      return this.inventory;
   }

   public ItemStack getItemStack(int slot) {
      return this.inventory[slot];
   }

   public int getColor() {
      return this.displayColor;
   }

   // fiel: define a cor do manequim
   public boolean setColor(int color) {
      this.displayColor = color;
      return true;
   }

   public GameProfile getUsername() {
      return this.displayProfile;
   }

   public boolean hasUsername() {
      return this.displayProfile != null && this.displayProfile.getName() != null;
   }

   // fiel: casing do slot 5 — NOTA: parse do NBT na fase entity
   public ItemDisplayCase.DisplayCase getCasing() {
      return new ItemDisplayCase.DisplayCase();
   }
}
