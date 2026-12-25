package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.keybinds.SHKeyBinding;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import com.fiskmods.heroes.util.SHHelper;
import java.util.Optional;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de KeyPressEquipWeapon (1.7.10): equipar/desequipar arma do traje. */
public class KeyPressEquipWeapon extends KeyPressBase {
   public KeyPressEquipWeapon() {
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return !player.isUsingItem() && !Vars.AIMING.get(player) && SHHelper.canEquipWeapon(player, hero); // fiel: func_71039_bw = isUsingItem
   }

   @Override
   @OnlyIn(Dist.CLIENT)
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
               ItemStack held = sender.getMainHandItem();
               if (weapon != null && held.isEmpty()) {
                  ItemHeroArmor.setWeapons(stack, null);
                  sender.getInventory().items.set(0, weapon.copy());
                  hero.dispatchSoundAtEntity(sender, SoundTrigger.WEAPON_EQUIP);
               } else if (weapon == null && !held.isEmpty() && hero.isValidWeapon(held)) {
                  ItemHeroArmor.setWeapons(stack, new ItemStack[]{held});
                  hero.dispatchSoundAtEntity(sender, SoundTrigger.WEAPON_UNEQUIP);
                  sender.getInventory().items.set(0, ItemStack.EMPTY);
               }
            }
         } else if (side.isClient()) {
            this.openMenu(sender, hero);
         }
      }
   }

   // fiel: abre o menu de equipamento (GuiEquipmentMenu — GUI na fase 4)
   private void openMenu(Player sender, Hero hero) {
      // Minecraft.getInstance().setScreen(GuiEquipmentMenu.INSTANCE.init(hero.getWeaponStacks().entries().iterator())); (fase 4)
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
