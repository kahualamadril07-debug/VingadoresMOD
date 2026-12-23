package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.config.SHConfig;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.config.IConfigElement;
import net.minecraftforge.fml.client.config.DummyConfigElement.DummyCategoryElement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.common.config.ConfigElement;

public class GuiSHModConfig extends GuiConfig {
   public GuiSHModConfig(Screen parent) {
      super(parent, getConfigElements(), "fiskheroes", false, false, "Fisk's Superheroes Configuration");
   }

   private static List<IConfigElement> getConfigElements() {
      List<IConfigElement> elements = new ArrayList<>();
      elements.add(categoryElement("General", "General", "config.fiskheroes.general"));
      elements.add(categoryElement("Client", "Client", "config.fiskheroes.client"));
      elements.add(categoryElement("World", "World", "config.fiskheroes.world"));
      elements.add(categoryElement("IDs", "IDs", "config.fiskheroes.ids"));
      return elements;
   }

   private static IConfigElement categoryElement(String category, String name, String tooltipKey) {
      return new DummyCategoryElement(
         name, tooltipKey, new ConfigElement(SHConfig.configFile.getCategory(category.toLowerCase(Locale.ROOT))).getChildElements()
      );
   }
}
