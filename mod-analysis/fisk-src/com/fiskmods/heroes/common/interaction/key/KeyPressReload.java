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
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class KeyPressReload extends KeyPressBase {
   public static final String KEY = "GUN_RELOAD";

   public KeyPressReload() {
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      ItemStack stack = player.func_70694_bm();
      return stack != null
         && stack.func_77973_b() instanceof IReloadableWeapon
         && (
            !Vars.AIMING.get(player)
               || stack.func_77973_b() instanceof ItemFTWeapon && FTHelper.isGameInProgress(player.field_70170_p) && !Vars.SCOPING.get(player)
         )
         && Vars.RELOAD_TIMER.get(player) % 1.0F == 0.0F
         && ((IReloadableWeapon)stack.func_77973_b()).canReload(stack, player, hero);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(EntityPlayer player, Hero hero) {
      return hero.getKey(player, "GUN_RELOAD");
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         ItemStack stack = sender.func_70694_bm();
         FiskTagWeapon weapon;
         if (stack != null && (weapon = ItemFTWeapon.get(stack)) != null) {
            weapon.dispatchSoundAtEntity(sender, SoundTrigger.RELOAD);
         } else {
            sender.field_70170_p
               .func_72956_a(
                  sender,
                  (IDualOptionalItem.getIsDual(sender.func_70694_bm()) ? SHSounds.ITEM_GUN_RELOAD_DUAL : SHSounds.ITEM_GUN_RELOAD).toString(),
                  1.0F,
                  1.0F / (sender.field_70170_p.field_73012_v.nextFloat() * 0.1F + 0.9F)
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
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
