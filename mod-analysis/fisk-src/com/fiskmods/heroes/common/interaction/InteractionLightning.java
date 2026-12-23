package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.effect.EntityLightningCast;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class InteractionLightning extends InteractionBase {
   public InteractionLightning() {
      this.requireModifier(Modifier.LIGHTNING_CAST);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return player.func_70694_bm() == null && !player.func_70093_af() && !Vars.AIMING.get(player);
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.LIGHTNING.available(player);
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.LIGHTNING_CAST)) != null) {
            float range = e.get(PowerProperty.RANGE);
            MovingObjectPosition mop = Raytrace.rayTrace(sender, range, 0, 1.0F);
            if (mop == null) {
               mop = new MovingObjectPosition(0, 0, 0, 0, Vectors.getOffsetCoords(sender, 0.0, 0.0, range), false);
            }

            if (mop != null && mop.field_72307_f != null) {
               DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
               Vec3 v = mop.field_72307_f;
               Entity prev = sender;
               float r = e.get(PowerProperty.CHAIN_RADIUS);
               AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
                  .func_72317_d(v.field_72450_a, v.field_72448_b, v.field_72449_c)
                  .func_72314_b(r, r, r);
               List<Entity> list = sender.field_70170_p.func_72839_b(sender, aabb);
               list.removeIf(t -> !(t instanceof EntityLivingBase));
               if (mop.field_72308_g != null) {
                  profile.apply(mop.field_72308_g, sender, ModDamageSources.LIGHTNING.apply(sender), false);
                  prev = mop.field_72308_g;
               }

               boolean flag = false;
               if (mop.field_72308_g == null && !list.isEmpty()) {
                  flag = true;
               } else {
                  sender.field_70170_p
                     .func_72838_d(new EntityLightningCast(sender.field_70170_p, sender, sender, v, mop.field_72313_a == MovingObjectType.MISS ? 2 : 3));
               }

               float dmg = profile.damage();

               for (Entity entity : list) {
                  if (entity != mop.field_72308_g) {
                     float mult = 1.0F;
                     if (mult > 0.0F) {
                        mult = Math.max(dmg / list.size(), 1.0F) / dmg;
                     }

                     entity.field_70172_ad = 0;
                     entity.field_70170_p.func_72838_d(new EntityLightningCast(sender.field_70170_p, sender, prev, Vectors.centerOf(entity), 3));
                     profile.apply(entity, sender, ModDamageSources.LIGHTNING.apply(sender), mult, false);
                     prev = entity;
                     flag = false;
                  }
               }
            }

            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         sender.func_71038_i();
         CooldownContainer.Cooldown.LIGHTNING.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
