package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.pack.HeroPackEngine;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class HeroPackListEntryDefault extends HeroPackListEntry {
   public HeroPackListEntryDefault(GuiScreenHeroPacks screen) {
      super(screen, HeroPackEngine.INSTANCE.getDefaultPack());
   }

   @Override
   protected boolean isSelectable() {
      return false;
   }

   @Override
   protected boolean isDeselectable() {
      return false;
   }

   @Override
   protected boolean isMoveable() {
      return false;
   }
}
