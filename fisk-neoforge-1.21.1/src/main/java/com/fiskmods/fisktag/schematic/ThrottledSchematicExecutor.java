package com.fiskmods.fisktag.schematic;

import com.fiskmods.fisktag.common.block.IMarkerBlock;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Port fiel de ThrottledSchematicExecutor (fisktag 1.7.10): aplica o schematic em fatias por tick.
 *
 * <p>NOTA (1.21.1): no original a fila SCHEMATIC_WORKERS vive no CommonEventHandlerFT e e drenada
 * no tick do mundo (dimensao 0); o handler ainda nao existe no port (lote F9h), entao a fila fica
 * aqui como seam documentado e nada a drena ate la. O teste de luz do 1.7 (func_149750_m == 0)
 * vira getLightEmission no BlockState moderno; metadata ignorada (molde SchematicAgent).</p>
 */
public class ThrottledSchematicExecutor implements SchematicExecutor {
   public static final Queue<ThrottledSchematicExecutor.Worker> SCHEMATIC_WORKERS = new ArrayDeque<>();
   private final Consumer<SchematicAgent> onFinished;

   private ThrottledSchematicExecutor(Consumer<SchematicAgent> onFinished) {
      this.onFinished = onFinished;
   }

   public static ThrottledSchematicExecutor create(Consumer<SchematicAgent> onFinished) {
      return new ThrottledSchematicExecutor(onFinished);
   }

   public static ThrottledSchematicExecutor create() {
      return new ThrottledSchematicExecutor(null);
   }

   @Override
   public void execute(SchematicAgent agent, SchematicOperation op) {
      SCHEMATIC_WORKERS.add(new ThrottledSchematicExecutor.Worker(agent, op));
   }

   public class Worker {
      private final SchematicAgent agent;
      private final SchematicOperation op;
      private int sliceX;
      private int sliceY;
      private int sliceZ;
      private int[] lightBlocks;
      private boolean lights;

      public Worker(SchematicAgent agent, SchematicOperation op) {
         this.agent = agent;
         this.op = op;
      }

      public boolean run() {
         long time = System.currentTimeMillis();
         int width = this.agent.schematic.width;
         int length = this.agent.schematic.length;
         int height = this.agent.schematic.height;
         if (this.lightBlocks == null) {
            this.lightBlocks = new int[width * length * height];
         }

         while (this.sliceX < width) {
            while (this.sliceZ < length) {
               while (this.sliceY < height) {
                  this.process(this.sliceX, this.sliceY, this.sliceZ);
                  this.sliceY++;
                  if (System.currentTimeMillis() - time > 50L) {
                     return false;
                  }
               }

               this.sliceY = 0;
               this.sliceZ++;
            }

            this.sliceZ = 0;
            this.sliceX++;
         }

         if (!this.lights && this.op != SchematicOperation.CLEAR) {
            this.lights = true;
            this.sliceX = this.sliceY = this.sliceZ = 0;
            return false;
         } else {
            this.finish();
            return true;
         }
      }

      private void finish() {
         if (this.op != SchematicOperation.CLEAR) {
            for (int i = 0; i < this.agent.schematic.tileEntities.size(); i++) {
               CompoundTag tag = this.agent.schematic.tileEntities.getCompound(i);
               this.agent.addTileEntityFromTag(tag);
            }
         }

         if (ThrottledSchematicExecutor.this.onFinished != null) {
            ThrottledSchematicExecutor.this.onFinished.accept(this.agent);
         }
      }

      private void process(int x, int y, int z) {
         int i = this.agent.schematic.indexOf(x, y, z);
         if (this.lights) {
            int id = this.lightBlocks[i];
            if (id > 0) {
               this.agent.setBlock(x, y, z, this.agent.schematic.get(id), this.agent.schematic.metadataAt(i), 2);
            }
         } else {
            int id = this.agent.schematic.blockAt(i);
            if (id > 0) {
               if (this.op == SchematicOperation.CLEAR) {
                  this.agent.setBlock(x, y, z, Blocks.AIR, 0, 2);
               } else {
                  Block b = this.agent.schematic.get(id);
                  if (this.op == SchematicOperation.LOAD && b instanceof IMarkerBlock) {
                     return;
                  }

                  if (b.defaultBlockState().getLightEmission(this.agent.world, this.agent.getWorldPos(x, y, z)) == 0) {
                     this.agent.setBlock(x, y, z, b, this.agent.schematic.metadataAt(i), 2);
                  } else {
                     this.lightBlocks[i] = id;
                  }
               }
            } else if (this.op == SchematicOperation.CLEAR && this.agent.getBlock(x, y, z) != Blocks.AIR) {
               this.agent.setBlock(x, y, z, Blocks.AIR, 0, 2);
            }
         }
      }
   }
}
