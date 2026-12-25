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
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundSource;

/** Port fiel de KeyPressSpikeRing (1.7.10): anel de espinhos (72 em volta). */
public class KeyPressSpikeRing extends KeyPressBase {
   public static final String KEY = "SHOOT_SPIKES";

   public KeyPressSpikeRing() {
      this.requireModifier(Modifier.SPIKE_BURST);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getAbilities().instabuild || player.getFoodData().getFoodLevel() >= 12;
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.SPIKE_RING.available(player) && super.clientRequirements(player, hero, info);
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "SHOOT_SPIKES");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.SPIKE_BURST)) != null) {
            DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
            if (!sender.getAbilities().instabuild) {
               sender.causeFoodExhaustion(6.0F);
            }

            int spikes = 72;
            float prevYaw = sender.getYRot();

            for (int i = 0; i < spikes; i++) {
               sender.setYRot(i * (360.0F / spikes));
               sender.level().addFreshEntity(new EntityCactusSpike(sender.level(), sender, profile));
            }

            sender.setYRot(prevYaw);
            sender.level()
               .playSound(null, sender.getX(), sender.getY(), sender.getZ(), SHSounds.ITEM_BOW_SHOOT.getEvent(), SoundSource.NEUTRAL, 1.0F, 1.0F / (sender.getRandom().nextFloat() * 0.4F + 1.2F) + 0.75F);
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
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
