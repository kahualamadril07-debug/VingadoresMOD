package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.BlockPizzaOven;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.recipe.pizza.PizzaRecipes;
import java.util.Objects;
import java.util.stream.IntStream;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;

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

   public int func_70302_i_() {
      return 6;
   }

   public String func_145825_b() {
      return "gui.masonry_oven";
   }

   public void func_145845_h() {
      ItemStack input = this.func_70301_a(0);
      ItemStack fuel = this.func_70301_a(1);
      boolean prevBurning = this.isBurning();
      boolean dirty = false;
      if (this.burnTime > 0) {
         if (!this.field_145850_b.field_72995_K) {
            float f = 0.0625F;
            AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(
                  this.field_145851_c, this.field_145848_d, this.field_145849_e, this.field_145851_c + 1, this.field_145848_d + 1, this.field_145849_e + 1
               )
               .func_72331_e(f, f, f);

            for (EntityLivingBase entity : this.field_145850_b.func_72872_a(EntityLivingBase.class, aabb)) {
               if (entity.func_70097_a(DamageSource.field_76372_a, 4.0F) && entity.func_110143_aJ() <= 0.0F && entity instanceof EntityPlayer) {
                  ItemStack stack = new ItemStack(Items.field_151144_bL, 1, 3);
                  NBTTagCompound nbt = new NBTTagCompound();
                  NBTTagCompound tag = new NBTTagCompound();
                  tag.func_74778_a("Name", entity.func_70005_c_());
                  tag.func_74778_a("Id", entity.func_110124_au().toString());
                  nbt.func_74782_a("SkullOwner", tag);
                  stack.func_77982_d(nbt);
                  ((EntityPlayer)entity).func_146097_a(stack, true, false);
               }
            }
         }

         this.burnTime--;
      }

      if (this.burnTime == 0 && fuel != null && fuel.func_77973_b() == Items.field_151044_h) {
         if (!this.field_145850_b.field_72995_K) {
            this.shrink(fuel, 1, 1);
         }

         this.burnTime = TileEntityFurnace.func_145952_a(fuel);
         dirty = true;
      }

      if (this.burnTime > 0 && this.cookTime < 600 && input != null && input.func_77973_b() != Items.field_151044_h) {
         this.cookTime++;
         if (!this.field_145850_b.field_72995_K) {
            if (this.cookTime == 400) {
               this.func_70299_a(0, this.createPizza());

               for (int slot : INGREDIENTS) {
                  this.func_70299_a(slot, null);
               }

               dirty = true;
            }

            if (this.cookTime == 600) {
               this.func_70299_a(0, new ItemStack(Items.field_151044_h, 1, 1));
               dirty = true;
            }
         }
      } else {
         this.cookTime = 0;
      }

      if (!this.field_145850_b.field_72995_K) {
         if (prevBurning != this.isBurning()) {
            dirty = true;
            BlockPizzaOven.setState(this.isBurning(), this.field_145850_b, this.field_145851_c, this.field_145848_d, this.field_145849_e);
         }

         if (dirty) {
            this.func_70296_d();
         }
      }
   }

   public ItemStack createPizza() {
      return ItemPizza.set(
         new ItemStack(ModBlocks.pizza), new Pizza(IntStream.of(INGREDIENTS).mapToObj(this::func_70301_a).filter(Objects::nonNull).toArray(ItemStack[]::new))
      );
   }

   @Override
   public void onInventoryChanged(TileEntityContainer tile, int index, ItemStack stack, ItemStack prevStack) {
      if (index == 0 && !ItemStack.func_77989_b(stack, prevStack)) {
         this.field_145847_g = -1;
         this.field_145850_b
            .func_72921_c(
               this.field_145851_c,
               this.field_145848_d,
               this.field_145849_e,
               this.func_145832_p() & 3
                  | (
                        stack == null
                           ? 0
                           : (stack.func_77973_b() == ModItems.pizzaBottom ? 1 : (stack.func_77973_b() == Item.func_150898_a(ModBlocks.pizza) ? 2 : 0))
                     )
                     << 2,
               3
            );
      }
   }

   @Override
   public void readCustomNBT(NBTTagCompound compound) {
      super.readCustomNBT(compound);
      this.fuelAmount = compound.func_74762_e("FuelAmount");
      this.burnTime = compound.func_74762_e("BurnTime");
      this.cookTime = compound.func_74762_e("CookTime");
   }

   @Override
   public void writeCustomNBT(NBTTagCompound compound) {
      super.writeCustomNBT(compound);
      compound.func_74768_a("FuelAmount", (short)this.fuelAmount);
      compound.func_74768_a("BurnTime", (short)this.burnTime);
      compound.func_74768_a("CookTime", (short)this.cookTime);
   }

   public boolean isBurning() {
      return this.burnTime > 0;
   }

   public boolean hasResult() {
      ItemStack result = this.func_70301_a(0);
      return result != null && result.func_77973_b() != ModItems.pizzaBottom;
   }

   public boolean isCooked() {
      return this.cookTime >= 400;
   }

   public boolean isBurnt() {
      return this.cookTime >= 600;
   }

   public boolean addFuel(ItemStack stack) {
      ItemStack fuel = this.func_70301_a(1);
      if (fuel == null || fuel.field_77994_a < 8 && stack.func_77969_a(fuel) && ItemStack.func_77970_a(stack, fuel)) {
         if (!this.field_145850_b.field_72995_K) {
            if (fuel == null) {
               fuel = stack.func_77946_l();
               fuel.field_77994_a = 1;
            } else {
               fuel.field_77994_a++;
            }

            this.func_70299_a(1, fuel);
            this.func_70296_d();
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean addBottom(ItemStack stack) {
      if (this.func_70301_a(0) == null) {
         if (!this.field_145850_b.field_72995_K) {
            stack = stack.func_77946_l();
            stack.field_77994_a = 1;
            this.func_70299_a(0, stack);
            this.func_70296_d();
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean addIngredient(ItemStack stack) {
      ItemStack input;
      if (!this.isCooked() && (input = this.func_70301_a(0)) != null && input.func_77973_b() == ModItems.pizzaBottom) {
         for (int slot : INGREDIENTS) {
            if (this.func_70301_a(slot) == null) {
               if (!this.field_145850_b.field_72995_K) {
                  stack = stack.func_77946_l();
                  stack.field_77994_a = 1;
                  this.func_70299_a(slot, stack);
                  this.func_70296_d();
               }

               return true;
            }
         }
      }

      return false;
   }

   public int[] func_94128_d(int side) {
      return side == 0 ? SLOTS_BOTTOM : SLOTS;
   }

   @Override
   public boolean func_94041_b(int slot, ItemStack stack) {
      if (slot == 0 && stack.func_77973_b() != ModItems.pizzaBottom) {
         return false;
      } else if (slot == 1) {
         ItemStack stack1;
         return stack.func_77973_b() == Items.field_151044_h && ((stack1 = this.func_70301_a(slot)) == null || stack1.field_77994_a < 8);
      } else {
         return slot >= 2 && PizzaRecipes.INSTANCE.get(stack) == null ? false : !this.isCooked() && this.func_70301_a(slot) == null;
      }
   }

   public boolean func_102007_a(int slot, ItemStack stack, int side) {
      return this.func_94041_b(slot, stack);
   }

   public boolean func_102008_b(int slot, ItemStack stack, int side) {
      return (slot != 0 || stack.func_77973_b() != ModItems.pizzaBottom) && slot != 1;
   }
}
