package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.entity.effect.EntityEarthquake;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;

public class InteractionEarthquake extends InteractionBase {
   public static final String KEY = "EARTHQUAKE";

   public InteractionEarthquake() {
      super(InteractionType.RIGHT_CLICK_BLOCK);
      this.requireModifier(Modifier.EARTHQUAKE);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return true;
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.EARTHQUAKE.available(player) && hero.isKeyPressed(player, "EARTHQUAKE");
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.EARTHQUAKE)) != null) {
            Vec3 vec3 = Vec3.func_72443_a(info.x + 0.5F, info.y + 0.5F, info.z + 0.5F);
            DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
            float radius = e.get(PowerProperty.RADIUS);
            float knockback = e.get(PowerProperty.KNOCKBACK);
            int duration = e.get(PowerProperty.DURATION);
            sender.field_70170_p.func_72838_d(new EntityEarthquake(sender.field_70170_p, sender, vec3, profile, radius, knockback, duration));
         }
      } else if (sender == clientPlayer) {
         sender.func_71038_i();
         CooldownContainer.Cooldown.EARTHQUAKE.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
