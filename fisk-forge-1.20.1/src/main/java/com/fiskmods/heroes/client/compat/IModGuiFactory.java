package com.fiskmods.heroes.client.compat;

/** Stub fiel de cpw.mods.fml.client.IModGuiFactory (1.7.10). */
public interface IModGuiFactory {
   void initialize(Object minecraftInstance);
   Class mainConfigGuiClass();
   java.util.Set runtimeCategories();
   RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element);

   class RuntimeOptionCategoryElement {
      public String name;
      public String desc;
   }
   interface RuntimeOptionGuiHandler {
      void paint(int x, int y, int w, int h);
      void closedByGui();
   }
}
