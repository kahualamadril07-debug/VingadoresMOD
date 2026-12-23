package com.fiskmods.heroes.common.world.gen;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.SHWorldConfig;
import com.fiskmods.heroes.common.world.gen.feature.WorldGenHeartShapedHerb;
import com.fiskmods.heroes.common.world.gen.feature.WorldGenOlivine;
import com.fiskmods.heroes.common.world.gen.feature.WorldGenTutridium;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.GameData;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockLiquid;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.WorldType;
import net.minecraft.world.level.level.biome.Biome;
import net.minecraft.world.level.level.chunk.IChunkProvider;
import net.minecraft.world.level.level.levelgen.feature.WorldGenMinable;
import net.minecraft.world.level.level.levelgen.feature.WorldGenerator;
import net.minecraft.world.level.level.storage.WorldInfo;
import net.minecraftforge.common.MinecraftForge;
import com.fiskmods.heroes.common.config.Configuration;
import net.minecraftforge.event.level.TerrainGen;
import net.minecraftforge.event.level.DecorateBiomeEvent.Decorate.EventType;
import net.minecraftforge.event.level.OreGenEvent.Post;
import net.minecraftforge.event.level.OreGenEvent.Pre;

public enum SHWorldGen implements IWorldGenerator {
   INSTANCE;

   private Level world;
   private Random rand;
   private int xCoord;
   private int zCoord;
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
   private WorldGenerator herbGen = new WorldGenHeartShapedHerb();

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

   public void generate(Random rand, int chunkX, int chunkZ, Level world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      LevelData info = world.getWorldInfo();
      if (world.provider.isSurfaceWorld()
         && info.getTerrainType() != WorldType.FLAT
         && info.isMapFeaturesEnabled()
         && SHWorldConfig.weaponCrateRarity > 0
         && rand.nextInt(SHWorldConfig.weaponCrateRarity) == 0) {
         int x = chunkX * 16 + rand.nextInt(16);
         int z = chunkZ * 16 + rand.nextInt(16);
         int y = world.getTopSolidOrLiquidBlock(x, z);
         if (!(world.getBlock(x, y, z) instanceof BlockLiquid)) {
            world.setBlock(x, y, z, ModBlocks.weaponCrate);
         }
      }
   }

   @SubscribeEvent
   public void onOreGenPre(Pre event) {
      this.world = event.world;
      this.rand = event.rand;
      this.xCoord = event.worldX;
      this.zCoord = event.worldZ;
   }

   @SubscribeEvent
   public void onOreGenPost(Post event) {
      this.tutridiumGen.generate(this.world, this.rand, this.xCoord, this.zCoord);
      this.titaniumGen.generate(this.world, this.rand, this.xCoord, this.zCoord);
      this.eterniumGen.generate(this.world, this.rand, this.xCoord, this.zCoord);
      Biome biome = this.world.getBiomeGenForCoords(this.xCoord, this.zCoord);
      if (biome.temperature >= 2.0F) {
         this.dwarfStarGen.generate(this.world, this.rand, this.xCoord, this.zCoord);
      }

      if (biome.temperature >= 0.9F && biome.temperature <= 1.5F && biome.rainfall <= 0.0F) {
         this.vibraniumGen.generate(this.world, this.rand, this.xCoord, this.zCoord);
      }

      if (biome.temperature >= 0.9F && biome.rainfall >= 0.8F) {
         this.olivineJungleGen.generate(this.world, this.rand, this.xCoord, this.zCoord);
      } else {
         this.olivineBaseGen.generate(this.world, this.rand, this.xCoord, this.zCoord);
      }
   }

   @SubscribeEvent
   public void onDecorateBiomePost(net.minecraftforge.event.level.DecorateBiomeEvent.Post event) {
      Biome biome = event.world.getBiomeGenForCoords(event.chunkX, event.chunkZ);
      if (SHWorldConfig.heartShapedHerbRarity > 0
         && biome.temperature >= 0.9F
         && biome.temperature <= 1.5F
         && biome.rainfall <= 0.0F
         && this.rand.nextInt(SHWorldConfig.heartShapedHerbRarity) == 0
         && TerrainGen.decorate(event.world, event.rand, event.chunkX, event.chunkZ, EventType.CUSTOM)) {
         for (int i = 0; i < 4; i++) {
            int x = event.chunkX + event.rand.nextInt(16) + 8;
            int z = event.chunkZ + event.rand.nextInt(16) + 8;
            int y = event.world.getHeightValue(x, z);
            this.herbGen.generate(event.world, event.rand, x, y, z);
         }
      }
   }

   public static class OreGen {
      private final String name;
      private final Supplier<Block> block;
      private final BiFunction<Block, Integer, WorldGenerator> constructor;
      private WorldGenerator generator;
      private int veinSize;
      private int frequency;
      private int minHeight;
      private int maxHeight;

      public OreGen(String name, Supplier<Block> block, BiFunction<Block, Integer, WorldGenerator> constructor) {
         this.name = name;
         this.block = block;
         this.constructor = constructor;
      }

      public OreGen(String name, Supplier<Block> block, Function<Block, WorldGenerator> constructor) {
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

      public void generate(Level world, Random rand, int xCoord, int zCoord) {
         if (this.veinSize != 0 && this.frequency != 0 && this.maxHeight - this.minHeight > 0) {
            if (this.generator == null) {
               this.generator = this.constructor.apply(this.block.get(), this.veinSize);
            }

            if (this.frequency < 0) {
               if (rand.nextInt(-this.frequency) == 0
                  && TerrainGen.generateOre(
                     world, rand, this.generator, xCoord, zCoord, net.minecraftforge.event.level.OreGenEvent.GenerateMinable.EventType.CUSTOM
                  )) {
                  int x = xCoord + rand.nextInt(16);
                  int y = rand.nextInt(this.maxHeight - this.minHeight) + this.minHeight;
                  int z = zCoord + rand.nextInt(16);
                  this.generator.generate(world, rand, x, y, z);
               }
            } else if (TerrainGen.generateOre(
               world, rand, this.generator, xCoord, zCoord, net.minecraftforge.event.level.OreGenEvent.GenerateMinable.EventType.CUSTOM
            )) {
               for (int i = 0; i < this.frequency; i++) {
                  int x = xCoord + rand.nextInt(16);
                  int y = rand.nextInt(this.maxHeight - this.minHeight) + this.minHeight;
                  int z = zCoord + rand.nextInt(16);
                  this.generator.generate(world, rand, x, y, z);
               }
            }
         }
      }
   }
}
