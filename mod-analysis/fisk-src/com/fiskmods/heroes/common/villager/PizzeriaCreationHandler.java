package com.fiskmods.heroes.common.villager;

import cpw.mods.fml.common.registry.VillagerRegistry.IVillageCreationHandler;
import java.util.List;
import java.util.Random;
import net.minecraft.util.MathHelper;
import net.minecraft.world.gen.structure.StructureVillagePieces.PieceWeight;
import net.minecraft.world.gen.structure.StructureVillagePieces.Start;

public enum PizzeriaCreationHandler implements IVillageCreationHandler {
   INSTANCE;

   PizzeriaCreationHandler() {
   }

   public PieceWeight getVillagePieceWeight(Random random, int i) {
      return new PieceWeight(StructurePizzeria.class, 10, MathHelper.func_76136_a(random, 1, 1 + i));
   }

   public Class<?> getComponentClass() {
      return StructurePizzeria.class;
   }

   public Object buildComponent(PieceWeight villagePiece, Start startPiece, List pieces, Random random, int p1, int p2, int p3, int p4, int p5) {
      return StructurePizzeria.func_74915_a(startPiece, pieces, random, p1, p2, p3, p4, p5);
   }
}
