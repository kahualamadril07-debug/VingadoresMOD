package com.fiskmods.heroes.common.compat;

import java.util.Random;
import net.minecraft.world.level.Level;

/** Stub fiel de net.minecraft.world.gen.structure.StructureComponent (1.7.10). */
public abstract class StructureComponent {
   public StructureBoundingBox boundingBox = new StructureBoundingBox();
   public int getComponentType() { return 0; }
   public void buildComponent(Object component, java.util.List<?> list, Random rand) { }
   public boolean addComponentParts(Level world, Random rand, StructureBoundingBox box) { return false; }
}
