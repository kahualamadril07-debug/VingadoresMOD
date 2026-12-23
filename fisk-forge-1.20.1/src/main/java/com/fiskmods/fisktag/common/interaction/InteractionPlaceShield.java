package com.fiskmods.fisktag.common.interaction;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.hero.modifier.FTModifiers;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageShieldCreate;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionBase;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.InteractionType;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.NetworkRegistry.TargetPoint;
import com.fiskmods.heroes.common.network.Side;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class InteractionPlaceShield extends InteractionBase {
   public static final int[] ROT_MATRIX = new int[]{3, 4, 2, 5};

   public InteractionPlaceShield() {
      super(InteractionType.RIGHT_CLICK_BLOCK, InteractionType.RIGHT_CLICK_AIR);
      this.requireModifier(FTModifiers.SHIELD);
   }

   public static ForgeDirection getFacing(Entity entity) {
      int i = Mth.floor_float(entity.rotationYaw * 4.0F / 360.0F + 0.5F) & 3;
      return ForgeDirection.VALID_DIRECTIONS[ROT_MATRIX[i]];
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getHeldItem() == null && FTPlayerData.getData(player).shieldCooldown <= 0 && FTHelper.isGameInProgress(player.worldObj);
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return true;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         FiskTagMatch match = FiskTagSession.get(sender.worldObj).map(FiskTagSession::getMatch).orElse(null);
         if (match == null) {
            return;
         }

         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, FTModifiers.SHIELD)) != null) {
            float range = sender.capabilities.isCreativeMode ? 5.0F : 4.5F;
            MovingObjectPosition mop = Raytrace.rayTraceBlocks(sender, range, 0, 1.0F);
            if (mop == null || mop.sideHit != 1) {
               float r = 3.0F;
               Vec3 look = sender.getLook(1.0F);
               Vec3 src = Vectors.getPosition(sender, 1.0F).addVector(0.0, Vectors.getOffset(sender), 0.0);
               src = Vectors.add(src, Vectors.multiply(look, 3.0));
               Vec3 dst = src.addVector(0.0, -e.get(PowerProperty.MAX_HEIGHT), 0.0);
               mop = Raytrace.rayTraceBlocks(sender.worldObj, src, dst, 0);
            }

            if (mop == null || mop.sideHit != 1) {
               return;
            }

            int health = e.get(PowerProperty.HEALTH);
            float w = e.get(PowerProperty.MAX_WIDTH);
            float h = e.get(PowerProperty.MAX_HEIGHT);
            ScoreTeam team = ScoreTeam.get(sender);
            Vec3 pos = mop.hitVec.addVector(0.0, 0.5, 0.0);
            ShieldBarrier shield = new ShieldBarrier(pos, getFacing(sender), team, match.getUniqueShieldId(), health, w, h);
            if (FTPlayerData.getData(sender).triggerShieldCooldown(e)) {
               match.shields.add(shield);
               FTNetworkManager.wrapper.sendToDimension(new MessageShieldCreate(sender, shield), sender.dimension);
            }
         }
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
