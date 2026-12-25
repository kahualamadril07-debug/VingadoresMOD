package com.fiskmods.heroes.client.compat;

import net.minecraft.world.phys.AABB;

/** Interface fiel de net.minecraft.client.renderer.culling.ICamera (1.7.10). */
public interface ICamera {
   boolean isBoundingBoxInFrustum(AABB box);
   boolean isBoxInFrustum(double minX, double minY, double minZ, double maxX, double maxY, double maxZ);
   void setPosition(double x, double y, double z);
}
