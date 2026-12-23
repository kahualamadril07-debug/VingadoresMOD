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
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class KeyPressEquipWeapon extends KeyPressBase {
   public KeyPressEquipWeapon() {
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return !player.func_71039_bw() && !Vars.AIMING.get(player) && SHHelper.canEquipWeapon(player, hero);
   }

   @SideOnly(Side.CLIENT)
   public SHKeyBinding getKey(EntityPlayer player, Hero hero) {
      return SHKeyBinds.WEAPON;
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      Hero hero = HeroTracker.get(sender);
      ItemStack stack;
      if (hero != null && !hero.getWeaponStacks().isEmpty() && (stack = HeroTracker.getHeroCore(sender, hero)) != null) {
         if (hero.getWeaponStacks().size() == 1) {
            if (side.isServer()) {
               ItemStack weapon = Optional.ofNullable(ItemHeroArmor.getWeapons(stack)).map(t -> (ItemStack)t[0]).orElse(null);
               ItemStack held = sender.func_70694_bm();
               if (weapon != null && held == null) {
                  ItemHeroArmor.setWeapons(stack, null);
                  sender.func_70062_b(0, weapon.func_77946_l());
                  hero.dispatchSoundAtEntity(sender, SoundTrigger.WEAPON_EQUIP);
               } else if (weapon == null && held != null && hero.isValidWeapon(held)) {
                  ItemHeroArmor.setWeapons(stack, new ItemStack[]{held});
                  hero.dispatchSoundAtEntity(sender, SoundTrigger.WEAPON_UNEQUIP);
                  sender.func_70062_b(0, null);
               }
            }
         } else if (side.isClient()) {
            this.openMenu(sender, hero);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   private void openMenu(EntityPlayer sender, Hero hero) {
      Minecraft.func_71410_x().func_147108_a(GuiEquipmentMenu.INSTANCE.init(hero.getWeaponStacks().entries().iterator()));
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo info) {
      return TARGET_NONE;
   }
}
