package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.client.compat.config.GuiConfig;
import com.fiskmods.heroes.client.compat.config.IConfigElement;
import com.fiskmods.heroes.client.compat.config.DummyConfigElement.DummyCategoryElement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.config.ConfigElement;

public class GuiSHModConfig extends GuiConfig {
   public GuiSHModConfig(GuiScreen parent) {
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
