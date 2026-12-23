package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;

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
