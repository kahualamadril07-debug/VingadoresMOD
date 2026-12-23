package com.fiskmods.heroes.client.keybinds;

import com.fiskmods.heroes.common.event.ClientInputHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;

@SideOnly(Side.CLIENT)
public class SHKeyBinding extends KeyBinding {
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

   public boolean func_151470_d() {
      return super.func_151470_d() && !ClientInputHandler.blockKeyPresses;
   }

   public boolean func_151468_f() {
      if (ClientInputHandler.blockKeyPresses) {
         super.func_151468_f();
         return false;
      } else {
         return super.func_151468_f();
      }
   }

   public String toString() {
      return this.func_151464_g();
   }
}
