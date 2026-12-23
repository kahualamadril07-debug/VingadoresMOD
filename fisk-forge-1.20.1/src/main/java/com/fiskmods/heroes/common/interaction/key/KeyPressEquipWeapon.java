package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.gui.GuiEquipmentMenu;
import com.fiskmods.heroes.client.keybinds.SHKeyBinding;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.network.NetworkRegistry.TargetPoint;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class KeyPressEquipWeapon extends KeyPressBase {
   public KeyPressEquipWeapon() {
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return !player.isUsingItem() && !Vars.AIMING.get(player) && SHHelper.canEquipWeapon(player, hero);
   }

   @SideOnly(Side.CLIENT)
   public SHKeyBinding getKey(Player player, Hero hero) {
      return SHKeyBinds.WEAPON;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      Hero hero = HeroTracker.get(sender);
      ItemStack stack;
      if (hero != null && !hero.getWeaponStacks().isEmpty() && (stack = HeroTracker.getHeroCore(sender, hero)) != null) {
         if (hero.getWeaponStacks().size() == 1) {
            if (side.isServer()) {
               ItemStack weapon = Optional.ofNullable(ItemHeroArmor.getWeapons(stack)).map(t -> (ItemStack)t[0]).orElse(null);
               ItemStack held = sender.getHeldItem();
               if (weapon != null && held == null) {
                  ItemHeroArmor.setWeapons(stack, null);
                  sender.setCurrentItemOrArmor(0, weapon.copy());
                  hero.dispatchSoundAtEntity(sender, SoundTrigger.WEAPON_EQUIP);
               } else if (weapon == null && held != null && hero.isValidWeapon(held)) {
                  ItemHeroArmor.setWeapons(stack, new ItemStack[]{held});
                  hero.dispatchSoundAtEntity(sender, SoundTrigger.WEAPON_UNEQUIP);
                  sender.setCurrentItemOrArmor(0, null);
               }
            }
         } else if (side.isClient()) {
            this.openMenu(sender, hero);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   private void openMenu(Player sender, Hero hero) {
      Minecraft.getMinecraft().displayGuiScreen(GuiEquipmentMenu.INSTANCE.init(hero.getWeaponStacks().entries().iterator()));
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo info) {
      return TARGET_NONE;
   }
}
