package com.fiskmods.heroes.common.registry;

import com.fiskmods.heroes.common.compat.GameRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.fiskmods.heroes.common.compat.ForgeRegistries;

public class RegistryBuilder {
   public static List<Item> exceptions = new ArrayList<>();
   private static String domain = "fiskheroes";
   private static CreativeModeTab defaultTab;
   private static boolean hideWithoutTab = true;

   public RegistryBuilder() {
   }

   public static void setHiddenWithoutTab(boolean hideWithoutTab) {
      RegistryBuilder.hideWithoutTab = hideWithoutTab;
   }

   public static void setDomain(String domain) {
      RegistryBuilder.domain = domain;
   }

   public static void setDefaultTab(CreativeModeTab tab) {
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
      private CreativeModeTab tab = RegistryBuilder.defaultTab;
      private Function<Block, BlockItem> item;
      private Class<? extends BlockItem> itemClass;
      private Class<? extends BlockEntity> tileClass;

      public BlockRegistryBuilder(String name) {
         this.name = name;
      }

      public RegistryBuilder.BlockRegistryBuilder ore(String... oreNames) {
         this.oreNames = oreNames;
         return this;
      }

      public RegistryBuilder.BlockRegistryBuilder tab(CreativeModeTab tab) {
         this.tab = tab;
         return this;
      }

      public RegistryBuilder.BlockRegistryBuilder item(Function<Block, BlockItem> item) {
         this.item = item;
         return this;
      }

      public RegistryBuilder.BlockRegistryBuilder item(Class<? extends BlockItem> itemClass) {
         this.itemClass = itemClass;
         return this;
      }

      public RegistryBuilder.BlockRegistryBuilder tile(Class<? extends BlockEntity> tileClass) {
         this.tileClass = tileClass;
         return this;
      }

      public RegistryBuilder.BlockRegistryBuilder tile(Class<? extends BlockEntity> tileClass, String tileName) {
         this.tileClass = tileClass;
         this.tileName = tileName;
         return this;
      }

      public <T extends Block> T register(T block) {
         block.setUnlocalizedName(this.name);
         block.setTextureName(RegistryBuilder.domain + ":" + this.name);
         block.setCreativeTab(this.tab);
         if (this.itemClass != null) {
            GameRegistry.registerBlock(block, this.itemClass, this.name);
         } else if (this.item != null) {
            GameRegistry.registerBlock(block, null, this.name);
            Item.itemRegistry.addObject(Block.getIdFromBlock(block), this.name, this.item.apply(block).setUnlocalizedName(this.name));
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
            RegistryBuilder.exceptions.add(Item.getItemFromBlock(block));
         }

         return block;
      }
   }

   public static class ItemRegistryBuilder {
      private final String name;
      private String[] oreNames;
      private CreativeModeTab tab = RegistryBuilder.defaultTab;

      public ItemRegistryBuilder(String name) {
         this.name = name;
      }

      public RegistryBuilder.ItemRegistryBuilder ore(String... oreNames) {
         this.oreNames = oreNames;
         return this;
      }

      public RegistryBuilder.ItemRegistryBuilder tab(CreativeModeTab tab) {
         this.tab = tab;
         return this;
      }

      public <T extends Item> T register(T item) {
         item.setUnlocalizedName(this.name);
         item.setTextureName(RegistryBuilder.domain + ":" + this.name);
         item.setCreativeTab(this.tab);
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
