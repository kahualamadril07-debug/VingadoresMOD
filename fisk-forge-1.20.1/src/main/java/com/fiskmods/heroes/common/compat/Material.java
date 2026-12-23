package com.fiskmods.heroes.common.compat;

/**
 * Stub fiel de net.minecraft.block.material.Material (1.7.10) — classe removida
 * no 1.20.1; aqui mantem as constantes originais para o codigo do mod compilar.
 */
public class Material {
   public static final Material air = new Material();
   public static final Material grass = new Material();
   public static final Material ground = new Material();
   public static final Material wood = new Material();
   public static final Material rock = new Material();
   public static final Material iron = new Material();
   public static final Material water = new Material();
   public static final Material lava = new Material();
   public static final Material leaves = new Material();
   public static final Material plants = new Material();
   public static final Material vine = new Material();
   public static final Material sponge = new Material();
   public static final Material cloth = new Material();
   public static final Material fire = new Material();
   public static final Material sand = new Material();
   public static final Material circuits = new Material();
   public static final Material carpet = new Material();
   public static final Material glass = new Material();
   public static final Material redstoneLight = new Material();
   public static final Material tnt = new Material();
   public static final Material coral = new Material();
   public static final Material ice = new Material();
   public static final Material packedIce = new Material();
   public static final Material snow = new Material();
   public static final Material craftedSnow = new Material();
   public static final Material cactus = new Material();
   public static final Material clay = new Material();
   public static final Material gourd = new Material();
   public static final Material dragonEgg = new Material();
   public static final Material portal = new Material();
   public static final Material cake = new Material();
   public static final Material web = new Material();
   public static final Material piston = new Material();
   public static final Material barrier = new Material();

   // Nomes SRG do 1.7.10 (decompilados com field_...)
   public static final Material field_151579_a = air;
   public static final Material field_151576_e = rock;
   public static final Material field_151573_f = iron;
   public static final Material field_151575_d = wood;
   public static final Material field_151592_s = glass;
   public static final Material field_151580_n = cloth;
   public static final Material field_151598_x = packedIce;
   public static final Material field_151585_k = circuits;

   /** Equivalente 1.20.1: propriedades de bloco equivalentes ao material 1.7.10. */
   public static net.minecraft.world.level.block.state.BlockBehaviour.Properties props(Material m) {
      net.minecraft.world.level.block.state.BlockBehaviour.Properties p =
         net.minecraft.world.level.block.state.BlockBehaviour.Properties.of();
      if (m == rock) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.STONE)
            .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops().strength(1.5F, 6.0F);
      } else if (m == iron) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.METAL)
            .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.SNARE_DRUM)
            .requiresCorrectToolForDrops().strength(5.0F, 6.0F)
            .sound(net.minecraft.world.level.block.SoundType.METAL);
      } else if (m == wood) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.WOOD)
            .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.BASS)
            .strength(2.0F, 3.0F).sound(net.minecraft.world.level.block.SoundType.WOOD);
      } else if (m == glass) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.NONE)
            .strength(0.3F).sound(net.minecraft.world.level.block.SoundType.GLASS)
            .noOcclusion();
      } else if (m == cloth) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.WOOL)
            .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.GUITAR)
            .strength(0.8F).sound(net.minecraft.world.level.block.SoundType.WOOL);
      } else if (m == grass) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.GRASS)
            .strength(0.6F).sound(net.minecraft.world.level.block.SoundType.GRASS);
      } else if (m == packedIce) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.ICE)
            .strength(0.5F).friction(0.98F).sound(net.minecraft.world.level.block.SoundType.GLASS);
      } else if (m == cake) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.NONE)
            .strength(0.5F).sound(net.minecraft.world.level.block.SoundType.WOOL);
      } else if (m == circuits) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.NONE)
            .noCollission().strength(0.0F);
      } else if (m == sand) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.SAND)
            .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.SNARE_DRUM)
            .strength(0.5F).sound(net.minecraft.world.level.block.SoundType.SAND);
      } else if (m == ground) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.DIRT)
            .strength(0.5F).sound(net.minecraft.world.level.block.SoundType.GRAVEL);
      } else if (m == ice) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.ICE)
            .strength(0.5F).friction(0.98F).sound(net.minecraft.world.level.block.SoundType.GLASS);
      } else if (m == snow) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.SNOW)
            .strength(0.1F).sound(net.minecraft.world.level.block.SoundType.SNOW);
      } else if (m == plants) {
         return p.mapColor(net.minecraft.world.level.material.MapColor.PLANT)
            .noCollission().instabreak().sound(net.minecraft.world.level.block.SoundType.GRASS);
      } else {
         return p;
      }
   }
}
