package com.fiskmods.fisktag.schematic;

import com.fiskmods.fisktag.common.block.IMarkerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;

public class InstantSchematicExecutor implements SchematicExecutor {
   public InstantSchematicExecutor() {
   }

   @Override
   public void execute(SchematicAgent agent, SchematicOperation op) {
      switch (op) {
         case LOAD:
         case PROJECT:
            this.load(agent, op);
            break;
         case CLEAR:
            this.clear(agent);
      }
   }

   private void load(SchematicAgent agent, SchematicOperation op) {
      int width = agent.schematic.width;
      int length = agent.schematic.length;
      int height = agent.schematic.height;

      for (int x = 0; x < width; x++) {
         for (int z = 0; z < length; z++) {
            for (int y = 0; y < height; y++) {
               int i = agent.schematic.indexOf(x, y, z);
               Block block = agent.schematic.get(agent.schematic.blockAt(i));
               if (op != SchematicOperation.LOAD || !(block instanceof IMarkerBlock)) {
                  agent.setBlock(x, y, z, block, agent.schematic.metadataAt(i), 2);
               }
            }
         }
      }

      for (int i = 0; i < agent.schematic.tileEntities.size(); i++) {
         CompoundTag tag = agent.schematic.tileEntities.getCompoundTagAt(i);
         agent.addTileEntityFromTag(tag);
      }
   }

   private void clear(SchematicAgent agent) {
      int width = agent.schematic.width;
      int length = agent.schematic.length;
      int height = agent.schematic.height;

      for (int x = 0; x < width; x++) {
         for (int z = 0; z < length; z++) {
            for (int y = 0; y < height; y++) {
               if (agent.schematic.blockAt(x, y, z) > 0) {
                  agent.setBlock(x, y, z, Blocks.air, 0, 2);
               } else if (agent.getBlockState(x, y, z) != Blocks.air) {
                  agent.setBlock(x, y, z, Blocks.air, 0, 2);
               }
            }
         }
      }
   }
}
