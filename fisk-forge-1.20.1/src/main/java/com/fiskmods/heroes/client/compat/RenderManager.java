package com.fiskmods.heroes.client.compat;

/** Stub fiel da API 1.7.10 de RenderManager (removida no 1.20.1). Corpos no-op; render real na fase 6. */
public class RenderManager {
   public RenderManager() {}
   public Object options = null;
   public Object renderEngine = null;
   public double renderPosX = 0, renderPosY = 0, renderPosZ = 0;
   public Object options = null;
   public Object worldObj = null;
   public static double renderPosX0 = 0;
   public Object getEntityRenderObject(Object entity) { return null; }
   public void renderEntitySimple(Object entity, float partial) { }
   public boolean renderEntityStatic(Object entity, float partial, boolean b) { return false; }
}
