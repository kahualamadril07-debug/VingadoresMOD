package com.fiskmods.heroes.common.registry;

import cpw.mods.fml.common.registry.GameRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.oredict.OreDictionary;

public class RegistryBuilder {
   public static List<Item> exceptions = new ArrayList<>();
   private static String domain = "fiskheroes";
   private static CreativeTabs defaultTab;
   private static boolean hideWithoutTab = true;

   public RegistryBuilder() {
   }

   public static void setHiddenWithoutTab(boolean hideWithoutTab) {
      RegistryBuilder.hideWithoutTab = hideWithoutTab;
   }

   public static void setDomain(String domain) {
      RegistryBuilder.domain = domain;
   }

   public static void setDefaultTab(CreativeTabs tab) {
      defaultTab = tab;
   }

   public static RegistryBuilder.BlockRegistryBuilder block(String name) {
      return new RegistryBuilder.BlockRegistryBuilder(name);
   }

   public static RegistryBuilder.ItemRegistryBuilder item(String name) {
      return new RegistryBuilder.ItemRegistryBuilder(name);
   }

   public static class BlockRegistryBuilder {
      private final String name;
      private String[] oreNames;
      private String tileName;
      private CreativeTabs tab = RegistryBuilder.defaultTab;
      private Function<Block, ItemBlock> item;
      private Class<? extends ItemBlock> itemClass;
      private Class<? extends TileEntity> tileClass;

      public BlockRegistryBuilder(String name) {
         this.name = name;
      }

      public RegistryBuilder.BlockRegistryBuilder ore(String... oreNames) {
         this.oreNames = oreNames;
         return this;
      }

      public RegistryBuilder.BlockRegistryBuilder tab(CreativeTabs tab) {
         this.tab = tab;
         return this;
      }

      public RegistryBuilder.BlockRegistryBuilder item(Function<Block, ItemBlock> item) {
         this.item = item;
         return this;
      }

      public RegistryBuilder.BlockRegistryBuilder item(Class<? extends ItemBlock> itemClass) {
         this.itemClass = itemClass;
         return this;
      }

      public RegistryBuilder.BlockRegistryBuilder tile(Class<? extends TileEntity> tileClass) {
         this.tileClass = tileClass;
         return this;
      }

      public RegistryBuilder.BlockRegistryBuilder tile(Class<? extends TileEntity> tileClass, String tileName) {
         this.tileClass = tileClass;
         this.tileName = tileName;
         return this;
      }

      public <T extends Block> T register(T block) {
         block.func_149663_c(this.name);
         block.func_149658_d(RegistryBuilder.domain + ":" + this.name);
         block.func_149647_a(this.tab);
         if (this.itemClass != null) {
            GameRegistry.registerBlock(block, this.itemClass, this.name);
         } else if (this.item != null) {
            GameRegistry.registerBlock(block, null, this.name);
            Item.field_150901_e.func_148756_a(Block.func_149682_b(block), this.name, this.item.apply(block).func_77655_b(this.name));
         } else {
            GameRegistry.registerBlock(block, this.name);
         }

         if (this.tileClass != null) {
            GameRegistry.registerTileEntity(this.tileClass, this.tileName != null ? this.tileName : this.name);
         }

         if (this.oreNames != null) {
            for (String name : this.oreNames) {
               OreDictionary.registerOre(name, block);
            }
         }

         if (this.tab == null && RegistryBuilder.hideWithoutTab) {
            RegistryBuilder.exceptions.add(Item.func_150898_a(block));
         }

         return block;
      }
   }

   public static class ItemRegistryBuilder {
      private final String name;
      private String[] oreNames;
      private CreativeTabs tab = RegistryBuilder.defaultTab;

      public ItemRegistryBuilder(String name) {
         this.name = name;
      }

      public RegistryBuilder.ItemRegistryBuilder ore(String... oreNames) {
         this.oreNames = oreNames;
         return this;
      }

      public RegistryBuilder.ItemRegistryBuilder tab(CreativeTabs tab) {
         this.tab = tab;
         return this;
      }

      public <T extends Item> T register(T item) {
         item.func_77655_b(this.name);
         item.func_111206_d(RegistryBuilder.domain + ":" + this.name);
         item.func_77637_a(this.tab);
         GameRegistry.registerItem(item, this.name);
         if (this.oreNames != null) {
            for (String name : this.oreNames) {
               OreDictionary.registerOre(name, item);
            }
         }

         if (this.tab == null) {
            RegistryBuilder.exceptions.add(item);
         }

         return item;
      }
   }
}
