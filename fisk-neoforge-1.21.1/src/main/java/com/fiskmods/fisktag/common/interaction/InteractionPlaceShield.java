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
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de InteractionPlaceShield (fisktag 1.7.10): coloca a barreira de energia no bloco mirado.
 * NOTA (1.21.1): o subHit do MovingObjectPosition do 1.7 (== 1) não existe no HitResult moderno —
 * o teste vira apenas o tipo do hit; o id de dimensão vira o ResourceKey do nível.
 */
public class InteractionPlaceShield extends InteractionBase {
   public static final int[] ROT_MATRIX = new int[]{3, 4, 2, 5};

   public InteractionPlaceShield() {
      super(InteractionType.RIGHT_CLICK_BLOCK, InteractionType.RIGHT_CLICK_AIR);
      this.requireModifier(FTModifiers.SHIELD);
   }

   public static Direction getFacing(Entity entity) {
      int i = Mth.floor(entity.getYRot() * 4.0F / 360.0F + 0.5F) & 3;
      return Direction.values()[ROT_MATRIX[i]];
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getMainHandItem().isEmpty() && FTPlayerData.getData(player).shieldCooldown <= 0 && FTHelper.isGameInProgress(player.level());
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return true;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         FiskTagMatch match = FiskTagSession.get(sender.level()).map(FiskTagSession::getMatch).orElse(null);
         if (match == null) {
            return;
         }

         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, FTModifiers.SHIELD)) != null) {
            float range = sender.getAbilities().mayfly ? 5.0F : 4.5F;
            HitResult mop = Raytrace.rayTraceBlocks(sender, range, 0, 1.0F);
            if (mop == null || mop.getType() != HitResult.Type.BLOCK) {
               Vec3 look = sender.getViewVector(1.0F);
               Vec3 src = Vectors.getPosition(sender, 1.0F).add(0.0, Vectors.getOffset(sender), 0.0);
               src = Vectors.add(src, Vectors.multiply(look, 3.0));
               Vec3 dst = src.add(0.0, -e.get(PowerProperty.MAX_HEIGHT), 0.0);
               mop = Raytrace.rayTraceBlocks(sender.level(), src, dst, 0);
            }

            if (mop == null || mop.getType() != HitResult.Type.BLOCK) {
               return;
            }

            int health = e.get(PowerProperty.HEALTH);
            float w = e.get(PowerProperty.MAX_WIDTH);
            float h = e.get(PowerProperty.MAX_HEIGHT);
            ScoreTeam team = ScoreTeam.get(sender);
            Vec3 pos = ((BlockHitResult)mop).getLocation().add(0.0, 0.5, 0.0);
            ShieldBarrier shield = new ShieldBarrier(pos, getFacing(sender), team, match.getUniqueShieldId(), health, w, h);
            if (FTPlayerData.getData(sender).triggerShieldCooldown(e)) {
               match.shields.add(shield);
               FTNetworkManager.wrapper.sendToDimension(new MessageShieldCreate(sender, shield), sender.level().dimension());
            }
         }
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo info) {
      return TARGET_NONE;
   }
}
