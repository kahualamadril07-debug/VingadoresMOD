package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.network.NetworkRegistry.TargetPoint;
import com.fiskmods.heroes.common.network.Side;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;

public class KeyPressWebZip extends KeyPressBase {
   public static final String KEY = "WEB_ZIP";

   public KeyPressWebZip() {
      this.requireModifier(Modifier.WEB_ZIP);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getHeldItem() == null;
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.WEB_ZIP.available(player) && super.clientRequirements(player, hero, info);
   }

   @Override
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "WEB_ZIP");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.WEB_ZIP)) != null) {
            EntityWebRope entity = new EntityWebRope(sender.worldObj, sender, null, true, e.get(PowerProperty.RANGE));
            sender.worldObj.spawnEntityInWorld(entity);
            Vars.WEB_ROPE_ID.set(sender, entity.getEntityId()).sync();
            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         sender.swingItem();
         CooldownContainer.Cooldown.WEB_ZIP.set(sender);
      }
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
