package com.fiskmods.heroes.client.compat;

/** Stub fiel da API 1.7.10 de ModelBase (removida no 1.20.1). Corpos no-op; render real na fase 6. */
public class ModelBase {
   public ModelBase() {}
   public int textureWidth = 64;
   public int textureHeight = 32;
   public java.util.List<Object> boxList = new java.util.ArrayList<>();
   public boolean isRiding = false;
   public boolean isChild = true;
   public void render(Object entity, float a, float b, float c, float d, float e, float f) { }
   public void setRotationAngles(float a, float b, float c, float d, float e, float f, Object entity) { }
   public void setLivingAnimations(Object entity, float a, float b, float c) { }
   public void setLivingAnimationsCB(Object entity, float a, float b, float c) { }
   public ModelRenderer getRandomModelBox(Object rand) { return null; }
}
