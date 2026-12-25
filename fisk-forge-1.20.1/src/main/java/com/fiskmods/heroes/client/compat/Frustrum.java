package com.fiskmods.heroes.client.compat;

import net.minecraft.world.phys.AABB;

/** Stub fiel de net.minecraft.client.renderer.culling.Frustrum (1.7.10). */
public class Frustrum implements ICamera {
   public boolean isBoundingBoxInFrustum(AABB box) { return true; }
   public boolean isBoxInFrustum(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) { return true; }
   public void setPosition(double x, double y, double z) { }
}
