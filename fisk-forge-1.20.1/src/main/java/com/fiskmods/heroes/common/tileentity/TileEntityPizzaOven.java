package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.BlockPizzaOven;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.recipe.pizza.PizzaRecipes;
import java.util.Objects;
import java.util.stream.IntStream;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.ISidedInventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.TileEntityFurnace;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;

public class TileEntityPizzaOven extends TileEntityContainer implements TileEntityContainer.ITileContainerListener, ISidedInventory {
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

   public TileEntityPizzaOven() {
      this.addListener(this);
   }

   public int getSizeInventory() {
      return 6;
   }

   public String getInventoryName() {
      return "gui.masonry_oven";
   }

   public void updateEntity() {
      ItemStack input = this.getStackInSlot(0);
      ItemStack fuel = this.getStackInSlot(1);
      boolean prevBurning = this.isBurning();
      boolean dirty = false;
      if (this.burnTime > 0) {
         if (!this.worldObj.isRemote) {
            float f = 0.0625F;
            AABB aabb = AABB.getBoundingBox(
                  this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 1, this.zCoord + 1
               )
               .contract(f, f, f);

            for (LivingEntity entity : this.worldObj.getEntitiesWithinAABB(LivingEntity.class, aabb)) {
               if (entity.attackEntityFrom(DamageSource.inFire, 4.0F) && entity.getHealth() <= 0.0F && entity instanceof Player) {
                  ItemStack stack = new ItemStack(Items.skull, 1, 3);
                  CompoundTag nbt = new CompoundTag();
                  CompoundTag tag = new CompoundTag();
                  tag.setString("Name", entity.getCommandSenderName());
                  tag.setString("Id", entity.getUniqueID().toString());
                  nbt.setTag("SkullOwner", tag);
                  stack.setTagCompound(nbt);
                  ((Player)entity).func_146097_a(stack, true, false);
               }
            }
         }

         this.burnTime--;
      }

      if (this.burnTime == 0 && fuel != null && fuel.getItem() == Items.coal) {
         if (!this.worldObj.isRemote) {
            this.shrink(fuel, 1, 1);
         }

         this.burnTime = TileEntityFurnace.getItemBurnTime(fuel);
         dirty = true;
      }

      if (this.burnTime > 0 && this.cookTime < 600 && input != null && input.getItem() != Items.coal) {
         this.cookTime++;
         if (!this.worldObj.isRemote) {
            if (this.cookTime == 400) {
               this.setInventorySlotContents(0, this.createPizza());

               for (int slot : INGREDIENTS) {
                  this.setInventorySlotContents(slot, null);
               }

               dirty = true;
            }

            if (this.cookTime == 600) {
               this.setInventorySlotContents(0, new ItemStack(Items.coal, 1, 1));
               dirty = true;
            }
         }
      } else {
         this.cookTime = 0;
      }

      if (!this.worldObj.isRemote) {
         if (prevBurning != this.isBurning()) {
            dirty = true;
            BlockPizzaOven.setState(this.isBurning(), this.worldObj, this.xCoord, this.yCoord, this.zCoord);
         }

         if (dirty) {
            this.markDirty();
         }
      }
   }

   public ItemStack createPizza() {
      return ItemPizza.set(
         new ItemStack(ModBlocks.pizza), new Pizza(IntStream.of(INGREDIENTS).mapToObj(this::getStackInSlot).filter(Objects::nonNull).toArray(ItemStack[]::new))
      );
   }

   @Override
   public void onInventoryChanged(TileEntityContainer tile, int index, ItemStack stack, ItemStack prevStack) {
      if (index == 0 && !ItemStack.areItemStacksEqual(stack, prevStack)) {
         this.blockMetadata = -1;
         this.worldObj
            .setBlockMetadataWithNotify(
               this.xCoord,
               this.yCoord,
               this.zCoord,
               this.getBlockMetadata() & 3
                  | (
                        stack == null
                           ? 0
                           : (stack.getItem() == ModItems.pizzaBottom ? 1 : (stack.getItem() == Item.getItemFromBlock(ModBlocks.pizza) ? 2 : 0))
                     )
                     << 2,
               3
            );
      }
   }

   @Override
   public void readCustomNBT(CompoundTag compound) {
      super.readCustomNBT(compound);
      this.fuelAmount = compound.getInteger("FuelAmount");
      this.burnTime = compound.getInteger("BurnTime");
      this.cookTime = compound.getInteger("CookTime");
   }

   @Override
   public void writeCustomNBT(CompoundTag compound) {
      super.writeCustomNBT(compound);
      compound.setInteger("FuelAmount", (short)this.fuelAmount);
      compound.setInteger("BurnTime", (short)this.burnTime);
      compound.setInteger("CookTime", (short)this.cookTime);
   }

   public boolean isBurning() {
      return this.burnTime > 0;
   }

   public boolean hasResult() {
      ItemStack result = this.getStackInSlot(0);
      return result != null && result.getItem() != ModItems.pizzaBottom;
   }

   public boolean isCooked() {
      return this.cookTime >= 400;
   }

   public boolean isBurnt() {
      return this.cookTime >= 600;
   }

   public boolean addFuel(ItemStack stack) {
      ItemStack fuel = this.getStackInSlot(1);
      if (fuel == null || fuel.stackSize < 8 && stack.isItemEqual(fuel) && ItemStack.areItemStackTagsEqual(stack, fuel)) {
         if (!this.worldObj.isRemote) {
            if (fuel == null) {
               fuel = stack.copy();
               fuel.stackSize = 1;
            } else {
               fuel.stackSize++;
            }

            this.setInventorySlotContents(1, fuel);
            this.markDirty();
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean addBottom(ItemStack stack) {
      if (this.getStackInSlot(0) == null) {
         if (!this.worldObj.isRemote) {
            stack = stack.copy();
            stack.stackSize = 1;
            this.setInventorySlotContents(0, stack);
            this.markDirty();
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean addIngredient(ItemStack stack) {
      ItemStack input;
      if (!this.isCooked() && (input = this.getStackInSlot(0)) != null && input.getItem() == ModItems.pizzaBottom) {
         for (int slot : INGREDIENTS) {
            if (this.getStackInSlot(slot) == null) {
               if (!this.worldObj.isRemote) {
                  stack = stack.copy();
                  stack.stackSize = 1;
                  this.setInventorySlotContents(slot, stack);
                  this.markDirty();
               }

               return true;
            }
         }
      }

      return false;
   }

   public int[] getSlotsForFace(int side) {
      return side == 0 ? SLOTS_BOTTOM : SLOTS;
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      if (slot == 0 && stack.getItem() != ModItems.pizzaBottom) {
         return false;
      } else if (slot == 1) {
         ItemStack stack1;
         return stack.getItem() == Items.coal && ((stack1 = this.getStackInSlot(slot)) == null || stack1.stackSize < 8);
      } else {
         return slot >= 2 && PizzaRecipes.INSTANCE.get(stack) == null ? false : !this.isCooked() && this.getStackInSlot(slot) == null;
      }
   }

   public boolean canInsertItem(int slot, ItemStack stack, int side) {
      return this.isItemValidForSlot(slot, stack);
   }

   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return (slot != 0 || stack.getItem() != ModItems.pizzaBottom) && slot != 1;
   }
}
