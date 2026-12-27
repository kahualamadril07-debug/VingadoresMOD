package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.BlockPizzaOven;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.recipe.pizza.PizzaRecipes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

// fiel: TileEntityPizzaOven original (1.7.10) integral — queima carvão, cozinha pizza (400t) e queima por completo (600t), fere quem encosta no forno aceso (cabeça do jogador ao morrer), slots laterais por função
// NOTA (1.21.1): null vira ItemStack.EMPTY; func_145952_a (getItemBurnTime) vira 1600 fixo (slot 1 só aceita carvão: func_94041_b/addFuel); cabeça via CUSTOM_DATA SkullOwner (componente PROFILE no lote de itens); listener atualiza a property CONTENTS via setBlock (metadata 1.7).
public class TileEntityPizzaOven extends TileEntityContainer implements TileEntityContainer.ITileContainerListener, WorldlyContainer {
   public static final int INPUT = 0;
   public static final int FUEL = 1;
   public static final int INGRED1 = 2;
   public static final int INGRED2 = 3;
   public static final int INGRED3 = 4;
   public static final int INGRED4 = 5;
   public static final int[] INGREDIENTS = new int[]{2, 3, 4, 5};
   private static final int[] SLOTS = new int[]{0, 1, 2, 3, 4, 5};
   private static final int[] SLOTS_BOTTOM = new int[]{0};
   public int fuelAmount;
   public int burnTime;
   public int cookTime;
   public static final int COOK_TIME = 400;
   public static final int OVERCOOK_TIME = 600;
   public static final int MAX_FUEL_AMOUNT = 8;

   public TileEntityPizzaOven(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityPizzaOven"), pos, state);
      this.addListener(this);
   }

   @Override
   public int getSizeInventory() {
      return 6;
   }

   // fiel: func_145845_h (update) original -> tick via ticker do bloco
   public void tick() {
      Level level = this.level;
      if (level == null) {
         return;
      }

      ItemStack input = this.getItemStack(0);
      ItemStack fuel = this.getItemStack(1);
      boolean prevBurning = this.isBurning();
      boolean dirty = false;
      if (this.burnTime > 0) {
         if (!level.isClientSide()) {
            AABB aabb = new AABB(this.worldPosition).inflate(0.0625, 0.0625, 0.0625);

            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, aabb)) {
               if (entity.hurt(level.damageSources().inFire(), 4.0F) && entity.getHealth() <= 0.0F && entity instanceof Player player) {
                  ItemStack skull = new ItemStack(Items.PLAYER_HEAD);
                  CompoundTag skullOwner = new CompoundTag();
                  skullOwner.putString("Name", player.getName().getString());
                  skullOwner.putString("Id", player.getUUID().toString());
                  CompoundTag root = new CompoundTag();
                  root.put("SkullOwner", skullOwner);
                  skull.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
                  player.drop(skull, false);
               }
            }
         }

         this.burnTime--;
      }

      if (this.burnTime == 0 && !fuel.isEmpty() && fuel.is(Items.COAL)) {
         if (!level.isClientSide()) {
            this.shrink(fuel, 1, 1);
         }

         this.burnTime = 1600;
         dirty = true;
      }

      if (this.burnTime > 0 && this.cookTime < OVERCOOK_TIME && !input.isEmpty() && !input.is(Items.COAL)) {
         this.cookTime++;
         if (!level.isClientSide()) {
            if (this.cookTime == COOK_TIME) {
               this.setItem(0, this.createPizza());

               for (int slot : INGREDIENTS) {
                  this.setItem(slot, ItemStack.EMPTY);
               }

               dirty = true;
            }

            if (this.cookTime == OVERCOOK_TIME) {
               this.setItem(0, new ItemStack(Items.COAL));
               dirty = true;
            }
         }
      } else {
         this.cookTime = 0;
      }

      if (!level.isClientSide()) {
         if (prevBurning != this.isBurning()) {
            dirty = true;
            BlockPizzaOven.setState(this.isBurning(), level, this.worldPosition);
         }

         if (dirty) {
            this.setChanged();
         }
      }
   }

   // fiel: createPizza original — pizza dos ingredientes presentes (slot 0)
   public ItemStack createPizza() {
      List<ItemStack> stacks = new ArrayList<>();

      for (int slot : INGREDIENTS) {
         ItemStack stack = this.getItemStack(slot);
         if (!stack.isEmpty()) {
            stacks.add(stack);
         }
      }

      return ItemPizza.set(new ItemStack(ModBlocks.pizza.asItem()), new Pizza(stacks.toArray(new ItemStack[0])));
   }

   // fiel: onInventoryChanged original — slot 0 mudou: atualiza os bits de conteúdo (CONTENTS) do bloco
   @Override
   public void onInventoryChanged(TileEntityContainer tile, int index, ItemStack stack, ItemStack prevStack) {
      if (index == 0 && stack.getItem() != prevStack.getItem() && this.level != null) {
         int contents = stack.isEmpty() ? 0 : (stack.is(ModItems.pizzaBottom) ? 1 : (stack.is(ModBlocks.pizza.asItem()) ? 2 : 0));
         BlockState state = this.getBlockState();
         if (state.hasProperty(BlockPizzaOven.CONTENTS)) {
            this.level.setBlock(this.worldPosition, state.setValue(BlockPizzaOven.CONTENTS, contents), 3);
         }
      }
   }

   @Override
   protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
      super.loadAdditional(compound, registries);
      this.fuelAmount = compound.getShort("FuelAmount");
      this.burnTime = compound.getShort("BurnTime");
      this.cookTime = compound.getShort("CookTime");
   }

   @Override
   protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
      super.saveAdditional(compound, registries);
      compound.putShort("FuelAmount", (short)this.fuelAmount);
      compound.putShort("BurnTime", (short)this.burnTime);
      compound.putShort("CookTime", (short)this.cookTime);
   }

   public boolean isBurning() {
      return this.burnTime > 0;
   }

   public boolean hasResult() {
      ItemStack result = this.getItemStack(0);
      return !result.isEmpty() && !result.is(ModItems.pizzaBottom);
   }

   public boolean isCooked() {
      return this.cookTime >= COOK_TIME;
   }

   public boolean isBurnt() {
      return this.cookTime >= OVERCOOK_TIME;
   }

   // fiel: addFuel original — acumula carvão no slot 1 (máx. 8 do mesmo item)
   public boolean addFuel(ItemStack stack) {
      ItemStack fuel = this.getItemStack(1);
      if (fuel.isEmpty() || fuel.getCount() < MAX_FUEL_AMOUNT && stack.is(fuel.getItem()) && ItemStack.isSameItemSameComponents(stack, fuel)) {
         if (this.level != null && !this.level.isClientSide()) {
            if (fuel.isEmpty()) {
               fuel = stack.copy();
               fuel.setCount(1);
            } else {
               fuel.setCount(fuel.getCount() + 1);
            }

            this.setItem(1, fuel);
            this.setChanged();
         }

         return true;
      } else {
         return false;
      }
   }

   // fiel: addBottom original — massa no slot 0 (se vazio)
   public boolean addBottom(ItemStack stack) {
      if (this.getItemStack(0).isEmpty()) {
         if (this.level != null && !this.level.isClientSide()) {
            ItemStack copy = stack.copy();
            copy.setCount(1);
            this.setItem(0, copy);
            this.setChanged();
         }

         return true;
      } else {
         return false;
      }
   }

   // fiel: addIngredient original — primeiro slot de ingrediente vazio (exige massa no slot 0 e não-cozido)
   public boolean addIngredient(ItemStack stack) {
      ItemStack input;
      if (!this.isCooked() && !(input = this.getItemStack(0)).isEmpty() && input.is(ModItems.pizzaBottom)) {
         for (int slot : INGREDIENTS) {
            if (this.getItemStack(slot).isEmpty()) {
               if (this.level != null && !this.level.isClientSide()) {
                  ItemStack copy = stack.copy();
                  copy.setCount(1);
                  this.setItem(slot, copy);
                  this.setChanged();
               }

               return true;
            }
         }
      }

      return false;
   }

   // fiel: func_94128_d (getAccessibleSlotsSide) original — baixo só o slot 0
   @Override
   public int[] getSlotsForFace(Direction side) {
      return side == Direction.DOWN ? SLOTS_BOTTOM : SLOTS;
   }

   // fiel: func_94041_b (isItemValidForSlot) original
   @Override
   public boolean canPlaceItem(int slot, ItemStack stack) {
      if (slot == 0 && !stack.is(ModItems.pizzaBottom)) {
         return false;
      } else if (slot == 1) {
         ItemStack stack1;
         return stack.is(Items.COAL) && ((stack1 = this.getItemStack(slot)).isEmpty() || stack1.getCount() < MAX_FUEL_AMOUNT);
      } else {
         return slot >= 2 && PizzaRecipes.INSTANCE.get(stack) == null ? false : !this.isCooked() && this.getItemStack(slot).isEmpty();
      }
   }

   // fiel: func_102007_a (canInsertItem) original
   @Override
   public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
      return this.canPlaceItem(slot, stack);
   }

   // fiel: func_102008_b (canExtractItem) original
   @Override
   public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
      return (slot != 0 || !stack.is(ModItems.pizzaBottom)) && slot != 1;
   }
}
