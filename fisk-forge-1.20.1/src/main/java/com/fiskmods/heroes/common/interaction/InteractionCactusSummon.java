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
import com.fiskmods.heroes.common.network.Side;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;

public class InteractionCactusSummon extends InteractionBase {
   public InteractionCactusSummon() {
      super(InteractionType.RIGHT_CLICK_BLOCK, InteractionType.RIGHT_CLICK_AIR);
      this.requireModifier(Modifier.CACTUS_RECRUITMENT);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return !player.isSneaking()
         && Vars.AIMING.get(player)
         && (info.type != InteractionType.RIGHT_CLICK_BLOCK || player.worldObj.getBlock(info.x, info.y, info.z) == Blocks.cactus);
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
         MovingObjectPosition mop = sender.worldObj.rayTraceBlocks(Vectors.copy(src), Vectors.copy(dst));
         if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
            dst = mop.hitVec;
            int x1 = mop.blockX;
            int y1 = mop.blockY;
            int z1 = mop.blockZ;
            if (sender.worldObj.getBlock(x1, y1, z1) == Blocks.cactus) {
               if (side.isServer()) {
                  int start = y1;
                  int end = y1;

                  while (sender.worldObj.getBlock(x1, start - 1, z1) == Blocks.cactus) {
                     start--;
                  }

                  while (sender.worldObj.getBlock(x1, end + 1, z1) == Blocks.cactus) {
                     end++;
                  }

                  for (int i = end; i >= start; i--) {
                     sender.worldObj.setBlockToAir(x1, i, z1);
                  }

                  EntityCactus entity = new EntityCactus(sender.worldObj);
                  entity.setPosition(x1 + 0.5F, start, z1 + 0.5F);
                  entity.setCactusSize(end - start + 1);
                  entity.setDonatorSummoned(RewardHelper.hasReward(sender));
                  sender.worldObj.spawnEntityInWorld(entity);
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
                        sender.worldObj
                           .spawnParticle(
                              "happyVillager",
                              particleVec.xCoord + (d1 + Math.random() * 2.0 - 1.0) * d0,
                              particleVec.yCoord + (d2 + Math.random() * 2.0 - 1.0) * d0,
                              particleVec.zCoord + (d3 + Math.random() * 2.0 - 1.0) * d0,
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
