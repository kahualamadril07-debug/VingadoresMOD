package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.client.sound.PositionedSoundFabricator;
import com.fiskmods.heroes.common.block.BlockSuitFabricator;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.fabricator.FabricatorRecipe;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.ItemSuitDrive;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.MessageTileTrigger;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.IntStream;
import net.minecraft.block.BlockDirectional;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;

public class TileEntitySuitFabricator extends TileEntityContainer implements IMultiTile, ISidedInventory, MessageTileTrigger.ITileDataCallback {
   public static final int SLOT_DRIVE = 10;
   public static final int SLOT_CORE = 11;
   public static final int SLOTS_OUTPUT = 12;
   private static final int[] SLOTS_TOP = IntStream.range(0, 10).toArray();
   private static final int[] SLOTS_SIDES = IntStream.rangeClosed(0, 11).toArray();
   private static final int[] SLOTS_BOTTOM = new int[]{12, 13, 14, 15};
   public boolean isPrinting;
   public boolean prevIsPrinting;
   public int printTime;
   public float warmup;
   public float prevWarmup;
   public int redstonePower;
   public static final int MAX_PRINT_TIME = 1200;
   @SideOnly(Side.CLIENT)
   public boolean hasPlayedSound;

   public TileEntitySuitFabricator() {
   }

   public int func_70302_i_() {
      return 16;
   }

   public String func_145825_b() {
      return this.isCosmic() ? "gui.cosmic_suit_fabricator" : "gui.suit_fabricator";
   }

   public void func_145845_h() {
      this.prevWarmup = this.warmup;
      this.warmup = this.warmup + ((this.isPrinting ? 1 : 0) - this.warmup) / 3.0F;
      if (this.isPrinting) {
         this.printTime++;
      } else {
         this.printTime = 0;
      }

      if (this.field_145850_b.field_72995_K) {
         this.doClientUpdate();
      } else {
         if ((this.isPrinting = this.isPrinting & this.canPrint()) && this.printTime > 1200) {
            HeroIteration iter = this.getResult();

            for (int i = 0; i < 4; i++) {
               ItemStack stack = iter.createArmor(i);
               if (stack != null) {
                  ItemHeroArmor.setSurvival(stack, true);
               }

               this.func_70299_a(12 + i, stack);
            }

            Map<FabricatorRecipe.RecipeStack, Integer> map = new HashMap<>(iter.hero.getRecipe().items);

            for (int i = 9; i >= 0 && !map.isEmpty(); i--) {
               ItemStack stack = this.func_70301_a(i);
               if (stack != null) {
                  Iterator<Entry<FabricatorRecipe.RecipeStack, Integer>> iterator = map.entrySet().iterator();

                  while (iterator.hasNext()) {
                     Entry<FabricatorRecipe.RecipeStack, Integer> e = iterator.next();
                     if (e.getKey().matches(stack)) {
                        int num = e.getValue();
                        if (num - stack.field_77994_a > 0) {
                           e.setValue(num - stack.field_77994_a);
                        } else {
                           iterator.remove();
                        }

                        if ((stack.field_77994_a -= num) <= 0) {
                           this.func_70299_a(i, null);
                        }
                     }
                  }
               }
            }

            ItemStack stack = this.func_70301_a(11);
            if (stack != null && --stack.field_77994_a <= 0) {
               this.func_70299_a(11, null);
            }

            this.func_70296_d();
         }

         if (this.isPrinting != this.prevIsPrinting
            || this.isPrinting && calcRedstoneFromProgress(this.printTime) != calcRedstoneFromProgress(this.printTime - 1)) {
            if (this.isPrinting != this.prevIsPrinting) {
               if (!(this.prevIsPrinting = this.isPrinting)) {
                  this.printTime = 0;
               }

               this.markBlockForUpdate();
            }

            int x = this.field_145851_c;
            int y = this.field_145848_d;
            int z = this.field_145849_e;
            if (BlockSuitFabricator.isVertical(this.func_145832_p())) {
               y++;
            } else {
               int dir = BlockDirectional.func_149895_l(this.func_145832_p());
               x += BlockSuitFabricator.DIRECTIONS[dir][0];
               z += BlockSuitFabricator.DIRECTIONS[dir][1];
            }

            this.field_145850_b.func_147459_d(x, y, z, this.field_145850_b.func_147439_a(x, y, z));
         }
      }
   }

   @SideOnly(Side.CLIENT)
   private void doClientUpdate() {
      if (this.isPrinting && !this.hasPlayedSound) {
         this.hasPlayedSound = true;
         Minecraft.func_71410_x().func_147118_V().func_147682_a(new PositionedSoundFabricator(this));
      }
   }

   public static int calcRedstoneFromProgress(int printTime) {
      return MathHelper.func_76123_f(15.0F * printTime / 1200.0F);
   }

   public boolean isCosmic() {
      return this.func_145838_q() == ModBlocks.cosmicFabricator;
   }

   public void startPrint() {
      if (!this.isPrinting && this.canPrint()) {
         this.isPrinting = true;
      }
   }

   public void cycleIndex() {
      if (!this.isPrinting) {
         ItemStack stack = this.func_70301_a(10);
         if (stack != null && stack.func_77973_b() == ModItems.suitDrive) {
            Hero[] array = ItemSuitDrive.getHeroes(stack).toArray(Hero[]::new);
            if (array.length > 0) {
               ItemSuitDrive.setIndex(stack, (Math.abs(ItemSuitDrive.getIndex(stack)) + 1) % array.length);
               this.markBlockForUpdate();
            }
         }
      }
   }

   public boolean hasFinishedOutput() {
      for (int i = 0; i < 4; i++) {
         if (this.func_70301_a(12 + i) != null) {
            return true;
         }
      }

      return false;
   }

   public boolean canPrint() {
      HeroIteration iter;
      if (!this.hasFinishedOutput() && (iter = this.getResult()) != null && iter.hero.getRecipe() != null && (this.isCosmic() || !iter.hero.isCosmic())) {
         ItemStack stack = this.func_70301_a(11);
         if (stack != null && stack.func_77973_b() == ModItems.suitCore) {
            Map<FabricatorRecipe.RecipeStack, Integer> map = new HashMap<>(iter.hero.getRecipe().items);

            for (int i = 0; i < 10 && !map.isEmpty(); i++) {
               if ((stack = this.func_70301_a(i)) != null) {
                  Iterator<Entry<FabricatorRecipe.RecipeStack, Integer>> iterator = map.entrySet().iterator();

                  while (iterator.hasNext()) {
                     Entry<FabricatorRecipe.RecipeStack, Integer> e = iterator.next();
                     if (e.getKey().matches(stack)) {
                        int num = e.getValue();
                        if ((num = num - stack.field_77994_a) > 0) {
                           e.setValue(num);
                        } else {
                           iterator.remove();
                        }
                     }
                  }
               }
            }

            return map.isEmpty();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public HeroIteration getResult() {
      ItemStack stack = this.func_70301_a(10);
      if (stack != null && stack.func_77973_b() == ModItems.suitDrive) {
         Hero[] array = ItemSuitDrive.getHeroes(stack).toArray(Hero[]::new);
         return array.length > 0 ? array[Math.abs(ItemSuitDrive.getIndex(stack)) % array.length].getDefault() : null;
      } else {
         return null;
      }
   }

   @SideOnly(Side.CLIENT)
   public float getPrintProgress(float partialTicks) {
      return this.isPrinting ? (this.printTime - 1 + partialTicks) / 1200.0F : 0.0F;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return AxisAlignedBB.func_72330_a(
         this.field_145851_c - 1, this.field_145848_d, this.field_145849_e - 1, this.field_145851_c + 2, this.field_145848_d + 2, this.field_145849_e + 2
      );
   }

   @Override
   public void writeCustomNBT(NBTTagCompound compound) {
      super.writeCustomNBT(compound);
      compound.func_74777_a("PrintTime", (short)this.printTime);
      compound.func_74774_a("Powered", (byte)this.redstonePower);
   }

   @Override
   public void readCustomNBT(NBTTagCompound compound) {
      super.readCustomNBT(compound);
      this.printTime = compound.func_74765_d("PrintTime");
      this.redstonePower = compound.func_74771_c("Powered");
      this.isPrinting = this.printTime > 0;
   }

   public int[] func_94128_d(int side) {
      return side == 0 ? SLOTS_BOTTOM : (side == 1 ? SLOTS_TOP : SLOTS_SIDES);
   }

   @Override
   public boolean func_94041_b(int slot, ItemStack stack) {
      if (!this.isPrinting && slot < 12) {
         switch (slot) {
            case 10:
               return stack.func_77973_b() == ModItems.suitDrive;
            case 11:
               return stack.func_77973_b() == ModItems.suitCore;
            default:
               return stack.func_77973_b() != ModItems.suitDrive && stack.func_77973_b() != ModItems.suitCore;
         }
      } else {
         return false;
      }
   }

   public boolean func_102007_a(int slot, ItemStack stack, int side) {
      return this.func_94041_b(slot, stack);
   }

   public boolean func_102008_b(int slot, ItemStack stack, int side) {
      return !this.isPrinting;
   }

   @Override
   public int[] getBaseOffsets(int metadata) {
      if (BlockSuitFabricator.isFront(metadata)) {
         if (BlockSuitFabricator.isVertical(metadata)) {
            return new int[]{0, -1, 0};
         }

         int[] offsets = BlockSuitFabricator.DIRECTIONS[BlockDirectional.func_149895_l(metadata)];
         return new int[]{-offsets[0], 0, -offsets[1]};
      } else {
         return new int[3];
      }
   }

   @Override
   public void receive(EntityPlayer sender, ByteBuf buf) {
      int i = buf.readByte();
      if (i == 0) {
         this.startPrint();
      } else if (i == 1 && !this.field_145850_b.field_72995_K) {
         this.cycleIndex();
      }
   }
}
