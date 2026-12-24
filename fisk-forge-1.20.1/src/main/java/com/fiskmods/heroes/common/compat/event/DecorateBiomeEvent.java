package com.fiskmods.heroes.common.compat.event;

import net.minecraft.world.level.Level;
import java.util.Random;
import net.minecraft.core.BlockPos;

/** Espelho fiel de net.minecraftforge.event.terraingen.DecorateBiomeEvent (1.7.10). */
public class DecorateBiomeEvent extends WorldEvent {
   public final Random rand;
   public final BlockPos chunkPos;
   public DecorateBiomeEvent(Level world, Random rand, BlockPos chunkPos) { super(world); this.rand = rand; this.chunkPos = chunkPos; }
   public static class Pre extends DecorateBiomeEvent {
      public Pre(Level world, Random rand, BlockPos chunkPos) { super(world, rand, chunkPos); }
   }
   public static class Post extends DecorateBiomeEvent {
      public Post(Level world, Random rand, BlockPos chunkPos) { super(world, rand, chunkPos); }
   }
   public static class Decorate extends DecorateBiomeEvent {
      public Decorate(Level world, Random rand, BlockPos chunkPos) { super(world, rand, chunkPos); }
   }
   public static class DecoratePre extends DecorateBiomeEvent {
      public DecoratePre(Level world, Random rand, BlockPos chunkPos) { super(world, rand, chunkPos); }
   }
}
