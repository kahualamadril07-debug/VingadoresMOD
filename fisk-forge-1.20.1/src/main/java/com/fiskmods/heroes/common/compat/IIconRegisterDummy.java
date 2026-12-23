package com.fiskmods.heroes.common.compat;

/** Registro temporario de icones ate a fase 6 (atlas moderno). */
public class IIconRegisterDummy implements IIconRegister {
   public static final IIconRegisterDummy INSTANCE = new IIconRegisterDummy();

   @Override
   public IIcon registerIcon(String name) {
      return new SimpleIcon(name);
   }

   public static class SimpleIcon implements IIcon {
      private final String name;

      public SimpleIcon(String name) {
         this.name = name;
      }

      public int getIconWidth() { return 16; }
      public int getIconHeight() { return 16; }
      public float getMinU() { return 0.0F; }
      public float getMaxU() { return 1.0F; }
      public float getMinV() { return 0.0F; }
      public float getMaxV() { return 1.0F; }
      public String getIconName() { return this.name; }
   }
}
