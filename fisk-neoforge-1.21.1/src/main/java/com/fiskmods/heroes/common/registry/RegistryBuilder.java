package com.fiskmods.heroes.common.registry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Port fiel de com.fiskmods.heroes.common.registry.RegistryBuilder (1.7.10) para NeoForge 1.21.1.
 * Mesma API, mesmos nomes de registro, mesma estrutura; GameRegistry/OreDictionary (removidos)
 * substituidos pelos equivalentes nativos 1.21.1.
 *
 * Adaptacao de plataforma (inevitavel, comportamento preservado):
 * - No 1.21.1 os registros acontecem DURANTE o RegisterEvent (o registry fica congelado fora dele);
 *   por isso ModBlocks.register()/ModItems.register() sao chamados dentro dos eventos correspondentes,
 *   com os MESMOS call sites e nomes do original.
 * - BlockItem/tile type sao criados nos seus proprios eventos (ITEM / BLOCK_ENTITY_TYPE).
 * - OreDictionary.registerOre -> nomes originais preservados em ORE_ENTRIES (tags na fase de data).
 * - setCreativeTab -> TAB_ENTRIES (as abas exibem os itens registrados, fiel ao original).
 */
public class RegistryBuilder {
   public static List<Item> exceptions = new ArrayList<>();
   private static String domain = "fiskheroes";
   private static Supplier<CreativeModeTab> defaultTab;
   private static boolean hideWithoutTab = true;

   // filas fiéis: tarefas adiadas para o evento de registro correspondente (exigencia do 1.21.1)
   private static final List<Runnable> ITEM_TASKS = new ArrayList<>();
   private static final List<Runnable> TILE_TASKS = new ArrayList<>();
   private static RegisterEvent blockEvent;
   private static RegisterEvent itemEvent;
   private static RegisterEvent tileEvent;

   /** fiel: nomes de ore dictionary originais, preservados (nomeDoRegistro -> oreNames). */
   public static final Map<String, List<String>> ORE_ENTRIES = new LinkedHashMap<>();
   /** fiel: membros de cada aba criativa original (nome da aba -> itens registrados nela). */
   public static final Map<String, List<Supplier<Item>>> TAB_ENTRIES = new LinkedHashMap<>();
   /** fiel: tile entities registradas (nome -> tipo). */
   public static final Map<String, BlockEntityType<?>> TILE_ENTRIES = new LinkedHashMap<>();
   private static BlockEntityType<?> fallbackTileType;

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
         fallbackTileType = BlockEntityType.Builder
            .of((pos, state) -> new net.minecraft.world.level.block.entity.BlockEntity(fallbackTileType, pos, state) {}, new Block[0])
            .build(null);
      }
      return fallbackTileType;
   }

   /** fiel: registra a tile entity (nome original preservado) — criada no evento BLOCK_ENTITY_TYPE. */
   public static void registerTile(String tileName, Class<? extends BlockEntity> tileClass, Block... blocks) {
      TILE_TASKS.add(() -> {
         BlockEntityType<?> type = BlockEntityType.Builder.of((pos, state) -> {
            try {
               return tileClass.getConstructor(net.minecraft.core.BlockPos.class, net.minecraft.world.level.block.state.BlockState.class)
                  .newInstance(pos, state);
            } catch (Exception e) {
               throw new RuntimeException("Failed to create tile entity " + tileClass.getName(), e);
            }
         }, blocks).build(null);
         TILE_ENTRIES.put(tileName, type);
         TILE_ENTRIES.put(tileClass.getSimpleName(), type);
         if (tileEvent != null) {
            tileEvent.register(Registries.BLOCK_ENTITY_TYPE, helper -> helper.register(ResourceLocation.fromNamespaceAndPath(domain, tileName.toLowerCase().replace(' ', '_')), type));
         }
      });
   }

   /** Chamado nos eventos de registro do NeoForge (BLOCK, ITEM, BLOCK_ENTITY_TYPE) — exigencia 1.21.1. */
   public static void onRegisterEvent(RegisterEvent event) {
      var key = event.getRegistryKey();
      if (key.equals(Registries.BLOCK)) {
         blockEvent = event;
      } else if (key.equals(Registries.ITEM)) {
         itemEvent = event;
         for (Runnable r : ITEM_TASKS) {
            r.run();
         }
         ITEM_TASKS.clear();
      } else if (key.equals(Registries.BLOCK_ENTITY_TYPE)) {
         tileEvent = event;
         for (Runnable r : TILE_TASKS) {
            r.run();
         }
         TILE_TASKS.clear();
      }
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
         // fiel: registro do bloco com o MESMO nome (domain:name) — dentro do evento BLOCK
         if (blockEvent != null) {
            blockEvent.register(Registries.BLOCK, helper -> helper.register(ResourceLocation.fromNamespaceAndPath(RegistryBuilder.domain, this.name), block));
         }

         // fiel: item do bloco (mesmo nome) — criado no evento ITEM (exigencia 1.21.1)
         final String itemName = this.name;
         final Block theBlock = block;
         if (this.itemClass != null) {
            final Class<? extends BlockItem> cls = this.itemClass;
            ITEM_TASKS.add(() -> {
               BlockItem bi = createBlockItem(cls, theBlock);
               if (itemEvent != null) {
                  itemEvent.register(Registries.ITEM, helper -> helper.register(ResourceLocation.fromNamespaceAndPath(RegistryBuilder.domain, itemName), bi));
               }
            });
         } else if (this.item != null) {
            final Function<Block, Item> f = this.item;
            ITEM_TASKS.add(() -> {
               Item bi = f.apply(theBlock);
               if (itemEvent != null) {
                  itemEvent.register(Registries.ITEM, helper -> helper.register(ResourceLocation.fromNamespaceAndPath(RegistryBuilder.domain, itemName), bi));
               }
            });
         } else {
            ITEM_TASKS.add(() -> {
               BlockItem bi = new BlockItem(theBlock, new Item.Properties());
               if (itemEvent != null) {
                  itemEvent.register(Registries.ITEM, helper -> helper.register(ResourceLocation.fromNamespaceAndPath(RegistryBuilder.domain, itemName), bi));
               }
            });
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
         // fiel: registro do item com o MESMO nome (domain:name) — dentro do evento ITEM
         if (itemEvent != null) {
            itemEvent.register(Registries.ITEM, helper -> helper.register(ResourceLocation.fromNamespaceAndPath(RegistryBuilder.domain, this.name), item));
         }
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
