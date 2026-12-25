package com.fiskmods.heroes.common.world.gen;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.SHWorldConfig;
import com.fiskmods.heroes.common.world.gen.feature.WorldGenHeartShapedHerb;
import com.fiskmods.heroes.common.world.gen.feature.WorldGenOlivine;
import com.fiskmods.heroes.common.world.gen.feature.WorldGenTutridium;
import com.fiskmods.heroes.common.compat.IWorldGenerator;
import com.fiskmods.heroes.common.compat.SubscribeEvent;
import com.fiskmods.heroes.common.compat.GameRegistry;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.WorldType;
import com.fiskmods.heroes.common.compat.BiomeGenBase;
import com.fiskmods.heroes.common.compat.IChunkProvider;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.LevelData;
import com.fiskmods.heroes.common.compat.MinecraftForge;
import com.fiskmods.heroes.common.config.Configuration;
import com.fiskmods.heroes.common.compat.event.TerrainGen;
import com.fiskmods.heroes.common.compat.event.DecorateBiomeEvent.Decorate.EventType;
import com.fiskmods.heroes.common.compat.event.OreGenEvent.Post;
import com.fiskmods.heroes.common.compat.event.OreGenEvent.Pre;

public enum SHWorldGen implements IWorldGenerator {
   INSTANCE;

   private Level world;
   private Random random;
   private int x;
   private int z;
   private final SHWorldGen.OreGen tutridiumGen = new SHWorldGen.OreGen("Tutridium Ore", () -> ModBlocks.tutridiumOre, WorldGenTutridium::new);
   private final SHWorldGen.OreGen vibraniumGen = new SHWorldGen.OreGen("Vibranium Ore", () -> ModBlocks.vibraniumOre);
   private final SHWorldGen.OreGen titaniumGen = new SHWorldGen.OreGen("Titanium Ore", () -> ModBlocks.titaniumOre);
   private final SHWorldGen.OreGen dwarfStarGen = new SHWorldGen.OreGen("Dwarf Star Ore", () -> ModBlocks.dwarfStarOre);
   private final SHWorldGen.OreGen eterniumGen = new SHWorldGen.OreGen("Eternium Ore", () -> ModBlocks.eterniumOre);
   private final SHWorldGen.OreGen olivineBaseGen = new SHWorldGen.OreGen("Olivine Ore", () -> ModBlocks.olivineOre, WorldGenOlivine::new);
   private final SHWorldGen.OreGen olivineJungleGen = new SHWorldGen.OreGen("Olivine Ore (Jungle)", () -> ModBlocks.olivineOre, WorldGenOlivine::new);
   public final SHWorldGen.OreGen moonIronBlobGen = new SHWorldGen.OreGen("Lunar Iron Ore (Blob)", () -> ModBlocks.lunarIronOre, () -> ModBlocks.lunarRock);
   public final SHWorldGen.OreGen moonIronVeinGen = new SHWorldGen.OreGen("Lunar Iron Ore (Vein)", () -> ModBlocks.lunarIronOre, () -> ModBlocks.lunarRock);
   public final SHWorldGen.OreGen moonTitaniumBlobGen = new SHWorldGen.OreGen(
      "Lunar Titanium Ore (Blob)", () -> ModBlocks.lunarTitaniumOre, () -> ModBlocks.lunarRock
   );
   public final SHWorldGen.OreGen moonTitaniumVeinGen = new SHWorldGen.OreGen(
      "Lunar Titanium Ore (Vein)", () -> ModBlocks.lunarTitaniumOre, () -> ModBlocks.lunarRock
   );
   public final SHWorldGen.OreGen moonRedstoneGen = new SHWorldGen.OreGen("Lunar Redstone Ore", () -> ModBlocks.lunarRedstoneOre, () -> ModBlocks.lunarRock);
   public final SHWorldGen.OreGen moonOlivineGen = new SHWorldGen.OreGen("Lunar Olivine Ore", () -> ModBlocks.lunarOlivineOre, () -> ModBlocks.lunarRock);
   private Feature herbGen = new WorldGenHeartShapedHerb();

   SHWorldGen() {
   }

   public static void register() {
      GameRegistry.registerWorldGenerator(INSTANCE, 0);
      MinecraftForge.TERRAIN_GEN_BUS.register(INSTANCE);
      MinecraftForge.ORE_GEN_BUS.register(INSTANCE);
      MinecraftForge.EVENT_BUS.register(INSTANCE);
   }

   public void init(Configuration config) {
      this.tutridiumGen.init(config, null, 6, 0, 32);
      this.titaniumGen.init(config, 8, 2, 0, 32);
      this.vibraniumGen.init(config, 6, 2, 32, 48);
      this.dwarfStarGen.init(config, 3, 1, 0, 16);
      this.eterniumGen.init(config, 4, 3, 0, 5);
      this.olivineBaseGen.init(config, null, 1, 0, 48);
      this.olivineJungleGen.init(config, null, 4, 0, 48);
      this.moonIronBlobGen.init(config, 4, 30, 0, 96);
      this.moonIronVeinGen.init(config, 24, -10, 0, 64);
      this.moonTitaniumBlobGen.init(config, 4, 8, 0, 64);
      this.moonTitaniumVeinGen.init(config, 16, -16, 0, 64);
      this.moonRedstoneGen.init(config, 7, 8, 0, 64);
      this.moonOlivineGen.init(config, 27, 6, 32, 96);
   }

   public void generate(Random random, int chunkX, int chunkZ, Level world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      LevelData info = world.getLevelData();
      if (world.provider.isSurfaceWorld()
         && info.getTerrainType() != WorldOptions.FLAT
         && info.isMapFeaturesEnabled()
         && SHWorldConfig.weaponCrateRarity > 0
         && random.nextInt(SHWorldConfig.weaponCrateRarity) == 0) {
         int x = chunkX * 16 + random.nextInt(16);
         int z = chunkZ * 16 + random.nextInt(16);
         int y = world.getTopSolidOrLiquidBlock(x, z);
         if (!(world.getBlockState(x, y, z) instanceof LiquidBlock)) {
            world.setBlock(x, y, z, ModBlocks.weaponCrate);
         }
      }
   }

   @SubscribeEvent
   public void onOreGenPre(Pre event) {
      this.world = event.world;
      this.random = event.random;
      this.x = event.worldX;
      this.z = event.worldZ;
   }

   @SubscribeEvent
   public void onOreGenPost(Post event) {
      this.tutridiumGen.generate(this.world, this.random, this.x, this.z);
      this.titaniumGen.generate(this.world, this.random, this.x, this.z);
      this.eterniumGen.generate(this.world, this.random, this.x, this.z);
      BiomeGenBase biome = this.world.getBiomeGenForCoords(this.x, this.z);
      if (biome.temperature >= 2.0F) {
         this.dwarfStarGen.generate(this.world, this.random, this.x, this.z);
      }

      if (biome.temperature >= 0.9F && biome.temperature <= 1.5F && biome.rainfall <= 0.0F) {
         this.vibraniumGen.generate(this.world, this.random, this.x, this.z);
      }

      if (biome.temperature >= 0.9F && biome.rainfall >= 0.8F) {
         this.olivineJungleGen.generate(this.world, this.random, this.x, this.z);
      } else {
         this.olivineBaseGen.generate(this.world, this.random, this.x, this.z);
      }
   }

   @SubscribeEvent
   public void onDecorateBiomePost(com.fiskmods.heroes.common.compat.event.DecorateBiomeEvent.Post event) {
      BiomeGenBase biome = event.world.getBiomeGenForCoords(event.chunkX, event.chunkZ);
      if (SHWorldConfig.heartShapedHerbRarity > 0
         && biome.temperature >= 0.9F
         && biome.temperature <= 1.5F
         && biome.rainfall <= 0.0F
         && this.random.nextInt(SHWorldConfig.heartShapedHerbRarity) == 0
         && TerrainGen.decorate(event.world, event.random, event.chunkX, event.chunkZ, EventType.CUSTOM)) {
         for (int i = 0; i < 4; i++) {
            int x = event.chunkX + event.random.nextInt(16) + 8;
            int z = event.chunkZ + event.random.nextInt(16) + 8;
            int y = event.world.getHeight(x, z);
            this.herbGen.generate(event.world, event.random, x, y, z);
         }
      }
   }

   public static class OreGen {
      private final String name;
      private final Supplier<Block> block;
      private final BiFunction<Block, Integer, Feature> constructor;
      private Feature generator;
      private int veinSize;
      private int frequency;
      private int minHeight;
      private int maxHeight;

      public OreGen(String name, Supplier<Block> block, BiFunction<Block, Integer, Feature> constructor) {
         this.name = name;
         this.block = block;
         this.constructor = constructor;
      }

      public OreGen(String name, Supplier<Block> block, Function<Block, Feature> constructor) {
         this(name, block, (t, u) -> constructor.apply(t));
      }

      public OreGen(String name, Supplier<Block> block) {
         this(name, block, WorldGenMinable::new);
      }

      public OreGen(String name, Supplier<Block> block, Supplier<Block> replacing) {
         this(name, block, (t, u) -> new WorldGenMinable(t, u, replacing.get()));
      }

      public void init(Configuration config, Integer veinSize, int frequency, int minHeight, int maxHeight) {
         if (veinSize != null) {
            this.veinSize = config.getInt(
               this.name + " Patch Size", "World", veinSize, 0, 1000, "The maximum amount of individual blocks generated in a single patch."
            );
         } else {
            this.veinSize = 1;
         }

         this.frequency = config.getInt(
            this.name + " Frequency",
            "World",
            frequency,
            Integer.MIN_VALUE,
            Integer.MAX_VALUE,
            "How many patches of this ore generate in a single chunk. A negative value will instead determine rarity, where a value of -16 = 1 patch every 16 chunks."
         );
         this.minHeight = config.getInt(this.name + " Min Height", "World", minHeight, 0, 256, "The minimum height this ore generates at.");
         this.maxHeight = config.getInt(this.name + " Max Height", "World", maxHeight, 0, 256, "The maximum height this ore generates at.");
         this.generator = null;
      }

      public void generate(Level world, Random random, int x, int z) {
         if (this.veinSize != 0 && this.frequency != 0 && this.maxHeight - this.minHeight > 0) {
            if (this.generator == null) {
               this.generator = this.constructor.apply(this.block.get(), this.veinSize);
            }

            if (this.frequency < 0) {
               if (random.nextInt(-this.frequency) == 0
                  && TerrainGen.generateOre(
                     world, random, this.generator, x, z, com.fiskmods.heroes.common.compat.event.OreGenEvent.GenerateMinable.EventType.CUSTOM
                  )) {
                  int x = x + random.nextInt(16);
                  int y = random.nextInt(this.maxHeight - this.minHeight) + this.minHeight;
                  int z = z + random.nextInt(16);
                  this.generator.generate(world, random, x, y, z);
               }
            } else if (TerrainGen.generateOre(
               world, random, this.generator, x, z, com.fiskmods.heroes.common.compat.event.OreGenEvent.GenerateMinable.EventType.CUSTOM
            )) {
               for (int i = 0; i < this.frequency; i++) {
                  int x = x + random.nextInt(16);
                  int y = random.nextInt(this.maxHeight - this.minHeight) + this.minHeight;
                  int z = z + random.nextInt(16);
                  this.generator.generate(world, random, x, y, z);
               }
            }
         }
      }
   }
}
