package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.item.weapon.IDualOptionalItem;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.common.network.NetworkRegistry.TargetPoint;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class KeyPressReload extends KeyPressBase {
   public static final String KEY = "GUN_RELOAD";

   public KeyPressReload() {
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      ItemStack stack = player.getHeldItem();
      return stack != null
         && stack.getItem() instanceof IReloadableWeapon
         && (
            !Vars.AIMING.get(player)
               || stack.getItem() instanceof ItemFTWeapon && FTHelper.isGameInProgress(player.worldObj) && !Vars.SCOPING.get(player)
         )
         && Vars.RELOAD_TIMER.get(player) % 1.0F == 0.0F
         && ((IReloadableWeapon)stack.getItem()).canReload(stack, player, hero);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "GUN_RELOAD");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         ItemStack stack = sender.getHeldItem();
         FiskTagWeapon weapon;
         if (stack != null && (weapon = ItemFTWeapon.get(stack)) != null) {
            weapon.dispatchSoundAtEntity(sender, SoundTrigger.RELOAD);
         } else {
            sender.worldObj
               .playSoundAtEntity(
                  sender,
                  (IDualOptionalItem.getIsDual(sender.getHeldItem()) ? SHSounds.ITEM_GUN_RELOAD_DUAL : SHSounds.ITEM_GUN_RELOAD).toString(),
                  1.0F,
                  1.0F / (sender.worldObj.rand.nextFloat() * 0.1F + 0.9F)
               );
         }

         Vars.RELOAD_TIMER.set(sender, 1.0E-9F).sync();
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
