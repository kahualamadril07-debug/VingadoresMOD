package com.fiskmods.fisktag.schematic;

import com.fiskmods.fisktag.common.block.IMarkerBlock;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;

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

      for (int i = 0; i < agent.schematic.tileEntities.func_74745_c(); i++) {
         NBTTagCompound tag = agent.schematic.tileEntities.func_150305_b(i);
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
                  agent.setBlock(x, y, z, Blocks.field_150350_a, 0, 2);
               } else if (agent.getBlock(x, y, z) != Blocks.field_150350_a) {
                  agent.setBlock(x, y, z, Blocks.field_150350_a, 0, 2);
               }
            }
         }
      }
   }
}
