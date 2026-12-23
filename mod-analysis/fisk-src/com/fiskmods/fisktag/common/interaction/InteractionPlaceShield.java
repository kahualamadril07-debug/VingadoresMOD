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
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

public class InteractionPlaceShield extends InteractionBase {
   public static final int[] ROT_MATRIX = new int[]{3, 4, 2, 5};

   public InteractionPlaceShield() {
      super(InteractionType.RIGHT_CLICK_BLOCK, InteractionType.RIGHT_CLICK_AIR);
      this.requireModifier(FTModifiers.SHIELD);
   }

   public static ForgeDirection getFacing(Entity entity) {
      int i = MathHelper.func_76141_d(entity.field_70177_z * 4.0F / 360.0F + 0.5F) & 3;
      return ForgeDirection.VALID_DIRECTIONS[ROT_MATRIX[i]];
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return player.func_70694_bm() == null && FTPlayerData.getData(player).shieldCooldown <= 0 && FTHelper.isGameInProgress(player.field_70170_p);
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return true;
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         FiskTagMatch match = FiskTagSession.get(sender.field_70170_p).map(FiskTagSession::getMatch).orElse(null);
         if (match == null) {
            return;
         }

         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, FTModifiers.SHIELD)) != null) {
            float range = sender.field_71075_bZ.field_75098_d ? 5.0F : 4.5F;
            MovingObjectPosition mop = Raytrace.rayTraceBlocks(sender, range, 0, 1.0F);
            if (mop == null || mop.field_72310_e != 1) {
               float r = 3.0F;
               Vec3 look = sender.func_70676_i(1.0F);
               Vec3 src = Vectors.getPosition(sender, 1.0F).func_72441_c(0.0, Vectors.getOffset(sender), 0.0);
               src = Vectors.add(src, Vectors.multiply(look, 3.0));
               Vec3 dst = src.func_72441_c(0.0, -e.get(PowerProperty.MAX_HEIGHT), 0.0);
               mop = Raytrace.rayTraceBlocks(sender.field_70170_p, src, dst, 0);
            }

            if (mop == null || mop.field_72310_e != 1) {
               return;
            }

            int health = e.get(PowerProperty.HEALTH);
            float w = e.get(PowerProperty.MAX_WIDTH);
            float h = e.get(PowerProperty.MAX_HEIGHT);
            ScoreTeam team = ScoreTeam.get(sender);
            Vec3 pos = mop.field_72307_f.func_72441_c(0.0, 0.5, 0.0);
            ShieldBarrier shield = new ShieldBarrier(pos, getFacing(sender), team, match.getUniqueShieldId(), health, w, h);
            if (FTPlayerData.getData(sender).triggerShieldCooldown(e)) {
               match.shields.add(shield);
               FTNetworkManager.wrapper.sendToDimension(new MessageShieldCreate(sender, shield), sender.field_71093_bK);
            }
         }
      }
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
