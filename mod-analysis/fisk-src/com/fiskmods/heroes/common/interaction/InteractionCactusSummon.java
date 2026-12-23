package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityCactus;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.RewardHelper;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class InteractionCactusSummon extends InteractionBase {
   public InteractionCactusSummon() {
      super(InteractionType.RIGHT_CLICK_BLOCK, InteractionType.RIGHT_CLICK_AIR);
      this.requireModifier(Modifier.CACTUS_RECRUITMENT);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return !player.func_70093_af()
         && Vars.AIMING.get(player)
         && (info.type != InteractionType.RIGHT_CLICK_BLOCK || player.field_70170_p.func_147439_a(info.x, info.y, info.z) == Blocks.field_150434_aF);
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.SUMMON_CACTUS.available(player);
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      Hero hero = HeroTracker.get(sender);
      ModifierEntry e;
      if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.CACTUS_RECRUITMENT)) != null) {
         double range = e.get(PowerProperty.RANGE).floatValue();
         Vec3 src = Vectors.getOffsetCoords(sender, -0.3, -0.4, 0.6);
         Vec3 dst = Vectors.getOffsetCoords(sender, 0.0, 0.0, range);
         MovingObjectPosition mop = sender.field_70170_p.func_72933_a(Vectors.copy(src), Vectors.copy(dst));
         if (mop != null && mop.field_72313_a == MovingObjectType.BLOCK) {
            dst = mop.field_72307_f;
            int x1 = mop.field_72311_b;
            int y1 = mop.field_72312_c;
            int z1 = mop.field_72309_d;
            if (sender.field_70170_p.func_147439_a(x1, y1, z1) == Blocks.field_150434_aF) {
               if (side.isServer()) {
                  int start = y1;
                  int end = y1;

                  while (sender.field_70170_p.func_147439_a(x1, start - 1, z1) == Blocks.field_150434_aF) {
                     start--;
                  }

                  while (sender.field_70170_p.func_147439_a(x1, end + 1, z1) == Blocks.field_150434_aF) {
                     end++;
                  }

                  for (int i = end; i >= start; i--) {
                     sender.field_70170_p.func_147468_f(x1, i, z1);
                  }

                  EntityCactus entity = new EntityCactus(sender.field_70170_p);
                  entity.func_70107_b(x1 + 0.5F, start, z1 + 0.5F);
                  entity.setCactusSize(end - start + 1);
                  entity.setDonatorSummoned(RewardHelper.hasReward(sender));
                  sender.field_70170_p.func_72838_d(entity);
                  e.dispatchSoundAtEntity(sender, SoundTrigger.RECRUIT);
               } else {
                  double distance = src.func_72438_d(dst);

                  for (double point = 0.0; point <= distance; point += 0.25) {
                     Vec3 particleVec = Vectors.interpolateD(src, dst, distance - point);
                     double d0 = 1.0 - MathHelper.func_76126_a((float)Math.abs(point / distance * 2.0 - 1.0)) / (Math.PI / 2) * 2.0;
                     double d1 = MathHelper.func_76126_a((float)point) / range * distance;
                     double d2 = MathHelper.func_76134_b(1.0F + (float)point) / range * distance;
                     double d3 = MathHelper.func_76126_a(2.0F + (float)point) / range * distance;

                     for (int i = 0; i < 1.0 + d0 * 3.0; i++) {
                        sender.field_70170_p
                           .func_72869_a(
                              "happyVillager",
                              particleVec.field_72450_a + (d1 + Math.random() * 2.0 - 1.0) * d0,
                              particleVec.field_72448_b + (d2 + Math.random() * 2.0 - 1.0) * d0,
                              particleVec.field_72449_c + (d3 + Math.random() * 2.0 - 1.0) * d0,
                              0.0,
                              0.0,
                              0.0
                           );
                     }
                  }
               }
            }
         }

         if (side.isClient() && sender == clientPlayer) {
            CooldownContainer.Cooldown.SUMMON_CACTUS.set(sender, e);
         }
      }
   }
}
