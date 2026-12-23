package com.fiskmods.heroes.client.keybinds;

import com.fiskmods.heroes.common.event.ClientInputHandler;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.KeyMapping;

@SideOnly(Side.CLIENT)
public class SHKeyBinding extends KeyMapping {
   public final int keyIndex;
   public String suitKeyDescription;
   public String keyValue = "";

   public SHKeyBinding(String name, int index, int key) {
      super(name, key, "Fisk's Superheroes");
      this.suitKeyDescription = name;
      this.keyIndex = index;
      SHKeyBinds.KEY_MAPPINGS[index] = this;
   }

   public boolean needsMoreInput() {
      return this.hasScroll() || this.hasLeftClick() || this.hasRightClick();
   }

   public boolean hasScroll() {
      return this.keyValue.equals("SUPER_SPEED")
         || this.keyValue.equals("UTILITY_BELT")
         || this.keyValue.equals("SIZE_MANIPULATION")
         || this.keyValue.equals("GRAVITY_MANIPULATION")
         || this.keyValue.equals("QUIVER_CYCLE");
   }

   public boolean hasLeftClick() {
      return this.keyValue.equals("SHIELD_THROW");
   }

   public boolean hasRightClick() {
      return this.keyValue.equals("EARTHQUAKE") || this.keyValue.equals("GROUND_SMASH");
   }

   public boolean getIsKeyPressed() {
      return super.getIsKeyPressed() && !ClientInputHandler.blockKeyPresses;
   }

   public boolean isPressed() {
      if (ClientInputHandler.blockKeyPresses) {
         super.isPressed();
         return false;
      } else {
         return super.isPressed();
      }
   }

   public String toString() {
      return this.getKeyDescription();
   }
}
