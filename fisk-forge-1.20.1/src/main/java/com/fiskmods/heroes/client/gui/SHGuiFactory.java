package com.fiskmods.heroes.client.gui;

import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.IModGuiFactory.RuntimeOptionCategoryElement;
import net.minecraftforge.fml.client.IModGuiFactory.RuntimeOptionGuiHandler;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public class SHGuiFactory implements IModGuiFactory {
   public SHGuiFactory() {
   }

   public void initialize(Minecraft minecraftInstance) {
   }

   public Class<? extends Screen> mainConfigGuiClass() {
      return GuiSHModConfig.class;
   }

   public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
      return null;
   }

   public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
      return null;
   }
}
