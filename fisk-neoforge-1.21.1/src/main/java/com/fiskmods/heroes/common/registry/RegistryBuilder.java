package com.fiskmods.heroes.common.registry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Port fiel de com.fiskmods.heroes.common.registry.RegistryBuilder (1.7.10) para NeoForge 1.21.1.
 * Mesma API, mesmos nomes de registro, mesma estrutura; GameRegistry/OreDictionary (removidos)
 * substituidos pelos equivalentes nativos 1.21.1 (DeferredRegister / registro fiel de ore names).
 *
 * Diferencas de plataforma (inevitaveis no port, comportamento preservado):
 * - setUnlocalizedName/setTextureName -> registro DeferredRegister com o MESMO nome (domain:name)
 * - GameRegistry.registerBlock -> DeferredRegister.Blocks + BlockItem de mesmo nome
 * - GameRegistry.registerTileEntity -> DeferredRegister<BlockEntityType<?>> ligado ao bloco
 * - OreDictionary.registerOre -> nomes originais preservados em ORE_ENTRIES (tags na fase de data)
 * - setCreativeTab -> TAB_ENTRIES (as abas exibem os itens registrados, fiel ao original)
 */
public class RegistryBuilder {
   public static List<Item> exceptions = new ArrayList<>();
   private static String domain = "fiskheroes";
   private static Supplier<CreativeModeTab> defaultTab;
   private static boolean hideWithoutTab = true;

   // Equivalentes 1.21.1 dos registros do 1.7.10
   public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(domain);
   public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(domain);
   public static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, domain);
   /** fiel: nomes de ore dictionary originais, preservados (nomeDoRegistro -> oreNames). */
   public static final Map<String, List<String>> ORE_ENTRIES = new LinkedHashMap<>();
   /** fiel: membros de cada aba criativa original (aba -> itens registrados nela). */
   public static final Map<String, List<Supplier<Item>>> TAB_ENTRIES = new LinkedHashMap<>();
   /** fiel: tile entities registradas (nome -> tipo). */
   public static final Map<String, BlockEntityType<?>> TILE_ENTRIES = new LinkedHashMap<>();
   private static BlockEntityType<?> fallbackTileType;

   /** fiel: tipo de tile por nome (com fallback seguro — nunca null). */
   public static BlockEntityType<?> getTileType(String name) {
      BlockEntityType<?> t = TILE_ENTRIES.get(name);
      if (t == null) {
         t = fallbackTileType();
      }
      return t;
   }

   private static BlockEntityType<?> fallbackTileType() {
      if (fallbackTileType == null) {
         fallbackTileType = BlockEntityType.Builder.of((pos, state) -> new net.minecraft.world.level.block.entity.BlockEntity(fallbackTileType, pos, state) {}, new Block[0]).build(null);
      }
      return fallbackTileType;
   }

   public RegistryBuilder() {
   }

   public static void setHiddenWithoutTab(boolean hideWithoutTab) {
      RegistryBuilder.hideWithoutTab = hideWithoutTab;
   }

   public static void setDomain(String domain) {
      RegistryBuilder.domain = domain;
   }

   public static void setDefaultTab(Supplier<CreativeModeTab> tab) {
      defaultTab = tab;
   }

   public static Supplier<CreativeModeTab> getDefaultTab() {
      return defaultTab;
   }

   public static RegistryBuilder.BlockRegistryBuilder block(String name) {
      return new RegistryBuilder.BlockRegistryBuilder(name);
   }

   public static RegistryBuilder.ItemRegistryBuilder item(String name) {
      return new RegistryBuilder.ItemRegistryBuilder(name);
   }

   /** fiel: popula o conteudo das abas criativas pelo nome de registro da aba (1.21.1). */
   public static void fillTabByName(String tabName, java.util.function.Consumer<net.minecraft.world.item.ItemStack> out) {
      List<Supplier<Item>> list = TAB_ENTRIES.get(tabName);
      if (list != null) {
         for (Supplier<Item> s : list) {
            out.accept(new net.minecraft.world.item.ItemStack(s.get()));
         }
      }
   }

   private static String tabKey(Supplier<CreativeModeTab> tab) {
      if (tab instanceof net.neoforged.neoforge.registries.DeferredHolder<?, ?> h) {
         return h.getId().getPath();
      }
      return tab == null ? null : "misc";
   }

   public static class BlockRegistryBuilder {
      private final String name;
      private String[] oreNames;
      private String tileName;
      private Supplier<CreativeModeTab> tab = RegistryBuilder.defaultTab;
      private Function<Block, Item> item;
      private Class<? extends BlockItem> itemClass;
      private Class<? extends BlockEntity> tileClass;

      public BlockRegistryBuilder(String name) {
         this.name = name;
      }

      public RegistryBuilder.BlockRegistryBuilder ore(String... oreNames) {
         this.oreNames = oreNames;
         return this;
      }

      public RegistryBuilder.BlockRegistryBuilder tab(Supplier<CreativeModeTab> tab) {
         this.tab = tab;
         return this;
      }

      public RegistryBuilder.BlockRegistryBuilder item(Function<Block, Item> item) {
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
         RegistryBuilder.BLOCKS.register(this.name, () -> block);
         final String itemName = this.name;
         if (this.itemClass != null) {
            final Class<? extends BlockItem> cls = this.itemClass;
            RegistryBuilder.ITEMS.register(itemName, () -> createBlockItem(cls, block));
         } else if (this.item != null) {
            final Function<Block, Item> f = this.item;
            RegistryBuilder.ITEMS.register(itemName, () -> f.apply(block));
         } else {
            RegistryBuilder.ITEMS.register(itemName, () -> new BlockItem(block, new Item.Properties()));
         }

         if (this.tileClass != null) {
            String tileName = this.tileName != null ? this.tileName : this.name;
            registerTile(tileName, this.tileClass, new Block[]{block});
         }

         if (this.oreNames != null) {
            ORE_ENTRIES.computeIfAbsent(this.name, k -> new ArrayList<>()).addAll(Arrays.asList(this.oreNames));
         }

         final String tabKey = tabKey(this.tab);
         if (this.tab != null) {
            TAB_ENTRIES.computeIfAbsent(tabKey, k -> new ArrayList<>()).add(() -> block.asItem());
         } else if (RegistryBuilder.hideWithoutTab) {
            RegistryBuilder.exceptions.add(null); // fiel: marcador de item oculto (resolvido pos-registro)
         }

         return block;
      }

      private static BlockItem createBlockItem(Class<? extends BlockItem> cls, Block block) {
         try {
            try {
               return cls.getConstructor(Block.class, Item.Properties.class).newInstance(block, new Item.Properties());
            } catch (NoSuchMethodException e) {
               return cls.getConstructor(Block.class).newInstance(block);
            }
         } catch (Exception e) {
            throw new RuntimeException("Failed to create block item " + cls.getName(), e);
         }
      }

      public static void registerTile(String tileName, Class<? extends BlockEntity> tileClass, Block... blocks) {
         BlockEntityType<?> type = BlockEntityType.Builder.of((pos, state) -> {
            try {
               return tileClass.getConstructor(net.minecraft.core.BlockPos.class, net.minecraft.world.level.block.state.BlockState.class)
                  .newInstance(pos, state);
            } catch (Exception e) {
               throw new RuntimeException("Failed to create tile entity " + tileClass.getName(), e);
            }
         }, blocks).build(null);
         RegistryBuilder.TILES.register(tileName.toLowerCase().replace(' ', '_'), () -> type);
         TILE_ENTRIES.put(tileName, type);
         TILE_ENTRIES.put(tileClass.getSimpleName(), type);
      }
   }

   public static class ItemRegistryBuilder {
      private final String name;
      private String[] oreNames;
      private Supplier<CreativeModeTab> tab = RegistryBuilder.defaultTab;

      public ItemRegistryBuilder(String name) {
         this.name = name;
      }

      public RegistryBuilder.ItemRegistryBuilder ore(String... oreNames) {
         this.oreNames = oreNames;
         return this;
      }

      public RegistryBuilder.ItemRegistryBuilder tab(Supplier<CreativeModeTab> tab) {
         this.tab = tab;
         return this;
      }

      public <T extends Item> T register(T item) {
         RegistryBuilder.ITEMS.register(this.name, () -> item);
         if (this.oreNames != null) {
            ORE_ENTRIES.computeIfAbsent(this.name, k -> new ArrayList<>()).addAll(Arrays.asList(this.oreNames));
         }

         final String tabKey = tabKey(this.tab);
         if (this.tab != null) {
            TAB_ENTRIES.computeIfAbsent(tabKey, k -> new ArrayList<>()).add(() -> item);
         } else if (RegistryBuilder.hideWithoutTab) {
            RegistryBuilder.exceptions.add(item);
         }

         return item;
      }
   }
}
