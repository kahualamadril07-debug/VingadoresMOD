package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.client.animation.Animation;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class EquipmentRapidWebs extends Equipment implements IWebGadget {
   private final IWebGadget.WebFunc constructor;
   private DamageProfile damageProfile = DamageProfiles.IMPACT_WEB;
   private int quantity = 5;
   private Rule<Float> quantityRule;

   public EquipmentRapidWebs(EquipmentType type, EquipmentSet set, IWebGadget.WebFunc func, DamageProfile profile) {
      super(type, set);
      this.constructor = func;
      this.damageProfile = profile;
   }

   @Override
   public Equipment init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.quantityRule = getter.apply(key.add("quantity"));
      return super.init(entry, key, getter);
   }

   @Override
   public void onUsed(EntityLivingBase entity) {
      if (entity instanceof EntityPlayer) {
         SHPlayerData.getData((EntityPlayer)entity).rapidWebs = Math.round(this.quantity * this.quantityRule.get());
      }
   }

   @Override
   public void doUseAnimation(EntityPlayer player) {
      Vars.TICKS_SINCE_WEBSHOOT.set(player, SplitShort.bake(SplitShort.LEFT.get(Vars.TICKS_SINCE_WEBSHOOT.get(player)), 0).shortValue());
      Vars.PLAYER_ANIMATION.get(player).add(Animation.WEB_SHOOT_RIGHT, 4);
   }

   public void shoot(EntityLivingBase entity) {
      super.onUsed(entity);
      if (entity.field_70170_p.field_72995_K) {
         this.dispatchSoundAtEntity(entity, SoundTrigger.SHOOT);
      }
   }

   @Override
   public Function<EntityLivingBase, Entity> projectileFactory() {
      return t -> this.constructor.apply(t.field_70170_p, t, this.damageProfile, 0);
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("damageProfile")) {
         DamageProfile profile = DamageProfile.read(in);
         if (profile != null) {
            this.damageProfile = profile;
         } else {
            in.skipValue();
         }
      } else if (name.equals("quantity") && next == JsonToken.NUMBER) {
         this.quantity = (int)in.nextDouble();
      } else {
         super.read(in, name, next);
      }
   }

   public static class Type extends EquipmentType {
      public Type(int uses, int cooldown, IWebGadget.WebFunc func, DamageProfile profile) {
         super(uses, cooldown, (t, u) -> new EquipmentRapidWebs(t, u, func, profile));
      }

      @Override
      public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
         super.registerRules(modifier, key, factory);
         DamageProfile.registerRules(modifier, key.add("damageProfile"), factory);
         factory.apply(key.add("quantity"), true);
      }
   }
}
