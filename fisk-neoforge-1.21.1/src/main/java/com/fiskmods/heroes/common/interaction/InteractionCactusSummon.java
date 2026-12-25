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
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import com.fiskmods.heroes.util.RewardHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Port fiel de InteractionCactusSummon (1.7.10): invocar cacto (recrutamento de cactos). */
public class InteractionCactusSummon extends InteractionBase {
   public InteractionCactusSummon() {
      super(InteractionType.RIGHT_CLICK_BLOCK, InteractionType.RIGHT_CLICK_AIR);
      this.requireModifier(Modifier.CACTUS_RECRUITMENT);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return !player.isCrouching()
         && Vars.AIMING.get(player)
         && (info.type != InteractionType.RIGHT_CLICK_BLOCK || player.level().getBlockState(new BlockPos(info.x, info.y, info.z)).is(Blocks.CACTUS));
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.SUMMON_CACTUS.available(player);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      Hero hero = HeroTracker.get(sender);
      ModifierEntry e;
      if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.CACTUS_RECRUITMENT)) != null) {
         double range = e.get(PowerProperty.RANGE).floatValue();
         Vec3 src = Vectors.getOffsetCoords(sender, -0.3, -0.4, 0.6);
         Vec3 dst = Vectors.getOffsetCoords(sender, 0.0, 0.0, range);
         HitResult mop = com.fiskmods.heroes.util.Raytrace.rayTraceBlocks(sender.level(), Vectors.copy(src), Vectors.copy(dst));
         if (mop != null && mop instanceof BlockHitResult bhr) {
            dst = mop.getLocation();
            int x1 = bhr.getBlockPos().getX();
            int y1 = bhr.getBlockPos().getY();
            int z1 = bhr.getBlockPos().getZ();
            if (sender.level().getBlockState(new BlockPos(x1, y1, z1)).is(Blocks.CACTUS)) {
               if (side.isServer()) {
                  int start = y1;
                  int end = y1;

                  while (sender.level().getBlockState(new BlockPos(x1, start - 1, z1)).is(Blocks.CACTUS)) {
                     start--;
                  }

                  while (sender.level().getBlockState(new BlockPos(x1, end + 1, z1)).is(Blocks.CACTUS)) {
                     end++;
                  }

                  for (int i = end; i >= start; i--) {
                     sender.level().destroyBlock(new BlockPos(x1, i, z1), false);
                  }

                  EntityCactus entity = new EntityCactus(sender.level());
                  entity.moveTo(x1 + 0.5F, start, z1 + 0.5F, entity.getYRot(), entity.getXRot());
                  entity.setCactusSize(end - start + 1);
                  entity.setDonatorSummoned(RewardHelper.hasReward(sender));
                  sender.level().addFreshEntity(entity);
                  e.dispatchSoundAtEntity(sender, SoundTrigger.RECRUIT);
               } else {
                  double distance = src.distanceTo(dst);

                  for (double point = 0.0; point <= distance; point += 0.25) {
                     Vec3 particleVec = Vectors.interpolateD(src, dst, distance - point);
                     double d0 = 1.0 - Mth.sin((float)Math.abs(point / distance * 2.0 - 1.0)) / (Math.PI / 2) * 2.0;
                     double d1 = Mth.sin((float)point) / range * distance;
                     double d2 = Mth.cos(1.0F + (float)point) / range * distance;
                     double d3 = Mth.sin(2.0F + (float)point) / range * distance;

                     for (int i = 0; i < 1.0 + d0 * 3.0; i++) {
                        sender.level()
                           .addParticle(
                              ParticleTypes.HAPPY_VILLAGER,
                              particleVec.x + (d1 + Math.random() * 2.0 - 1.0) * d0,
                              particleVec.y + (d2 + Math.random() * 2.0 - 1.0) * d0,
                              particleVec.z + (d3 + Math.random() * 2.0 - 1.0) * d0,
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

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
