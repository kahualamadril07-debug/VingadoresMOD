package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.entity.projectile.EntityCactusSpike;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;

public class KeyPressSpikeRing extends KeyPressBase {
   public static final String KEY = "SHOOT_SPIKES";

   public KeyPressSpikeRing() {
      this.requireModifier(Modifier.SPIKE_BURST);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return player.field_71075_bZ.field_75098_d || player.func_71024_bL().func_75116_a() >= 12;
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.SPIKE_RING.available(player) && super.clientRequirements(player, hero, info);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(EntityPlayer player, Hero hero) {
      return hero.getKey(player, "SHOOT_SPIKES");
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.SPIKE_BURST)) != null) {
            DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
            if (!sender.field_71075_bZ.field_75098_d) {
               sender.func_71020_j(6.0F);
            }

            int spikes = 72;
            float prevYaw = sender.field_70177_z;

            for (int i = 0; i < spikes; i++) {
               sender.field_70177_z = i * (360.0F / spikes);
               sender.field_70170_p.func_72838_d(new EntityCactusSpike(sender.field_70170_p, sender, profile));
            }

            sender.field_70177_z = prevYaw;
            sender.field_70170_p
               .func_72956_a(sender, SHSounds.ITEM_BOW_SHOOT.toString(), 1.0F, 1.0F / (sender.func_70681_au().nextFloat() * 0.4F + 1.2F) + 0.75F);
         }
      } else if (sender == clientPlayer) {
         CooldownContainer.Cooldown.SPIKE_RING.set(sender);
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
