package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.entity.effect.EntityEarthquake;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Port fiel de InteractionEarthquake (1.7.10): terremoto (Modifier EARTHQUAKE). */
public class InteractionEarthquake extends InteractionBase {
   public static final String KEY = "EARTHQUAKE";

   public InteractionEarthquake() {
      super(InteractionType.RIGHT_CLICK_BLOCK);
      this.requireModifier(Modifier.EARTHQUAKE);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return true;
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.EARTHQUAKE.available(player) && hero.isKeyPressed(player, "EARTHQUAKE");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.EARTHQUAKE)) != null) {
            Vec3 vec3 = new Vec3(info.x + 0.5F, info.y + 0.5F, info.z + 0.5F);
            DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
            float radius = e.get(PowerProperty.RADIUS);
            float knockback = e.get(PowerProperty.KNOCKBACK);
            int duration = e.get(PowerProperty.DURATION);
            sender.level().addFreshEntity(new EntityEarthquake(sender.level(), sender, vec3, profile, radius, knockback, duration));
         }
      } else if (sender == clientPlayer) {
         sender.swing(InteractionHand.MAIN_HAND);
         CooldownContainer.Cooldown.EARTHQUAKE.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
