package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.Climbing;
import com.fiskmods.heroes.common.hero.power.prop.TentacleStrike;
import com.fiskmods.heroes.common.hero.power.prop.Tentacles;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyPressTentacles (1.7.10): estender/recolher tentáculos (simbiote). */
public class KeyPressTentacles extends KeyPressBase {
   public static final String KEY = "TENTACLES";

   public KeyPressTentacles() {
      this.requireModifier(Modifier.TENTACLES);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.TENTACLE_EXTEND_TIMER.get(player) == (Vars.TENTACLES.get(player) == null ? 0 : 1);
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "TENTACLES");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, com.fiskmods.heroes.common.util.Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.TENTACLES)) != null) {
            List<Integer> list = Vars.TENTACLES.get(sender);
            if (list == null) {
               List<Entity> entities = new ArrayList<>();
               Tentacles tentacles = e.get(PowerProperty.TENTACLES);
               Climbing climbing = e.get(PowerProperty.CLIMBING);
               DamageProfile jabProfile = e.get(PowerProperty.DAMAGE_PROFILE);
               TentacleStrike strike = e.get(PowerProperty.TENTACLE_STRIKE);
               float range = e.get(PowerProperty.RANGE);
               int chargeTime = strike.getChargeTime();
               boolean grief = e.get(PowerProperty.CAN_BREAK_GLASS);

               for (int i = 0; i < tentacles.positions.length; i++) {
                  entities.add(
                     new EntityTentacle(
                        sender.level(), sender, e, tentacles.positions[i], i, climbing, jabProfile, strike.getProfile(), chargeTime, range, grief
                     )
                  );
               }

               entities.forEach(sender.level()::addFreshEntity);
               Vars.TENTACLES.set(sender, entities.stream().<Integer>map(Entity::getId).collect(Collectors.toList())).sync();
               Vars.TENTACLES_RETRACTING.set(sender, false).sync();
            } else {
               Vars.TENTACLES_RETRACTING.set(sender, true).sync();
            }
         }
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }
}
