package com.fiskmods.heroes.client.compat;

/** Stub fiel da API 1.7.10 de RenderLiving (removida no 1.20.1). Corpos no-op; render real na fase 6. */
public class RenderLiving {
   public RenderLiving() {}
   public Object mainModel = null;
   public void doRender(Object entity, double x, double y, double z, float yaw, float partial) { }
   public Object renderEquippedItems(Object... args) { return null; }
   public Object renderModel(Object... args) { return null; }
   public Object rotateCorpse(Object... args) { return null; }
}
