package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.client.compat.IModGuiFactory;
import com.fiskmods.heroes.client.compat.IModGuiFactory.RuntimeOptionCategoryElement;
import com.fiskmods.heroes.client.compat.IModGuiFactory.RuntimeOptionGuiHandler;
import java.util.Set;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiScreen;

public class SHGuiFactory implements IModGuiFactory {
   public SHGuiFactory() {
   }

   public void initialize(Minecraft minecraftInstance) {
   }

   public Class<? extends GuiScreen> mainConfigGuiClass() {
      return GuiSHModConfig.class;
   }

   public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
      return null;
   }

   public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
      return null;
   }
}
