package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Port fiel de InteractionGroundSmash (1.7.10): pancada no chão (griefing geokinético). */
public class InteractionGroundSmash extends InteractionBase {
   public static final String KEY = "GROUND_SMASH";

   public InteractionGroundSmash() {
      super(InteractionType.RIGHT_CLICK_BLOCK);
      this.requireModifier(Modifier.GROUND_SMASH);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return true;
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.GROUND_SMASH.available(player) && hero.isKeyPressed(player, "GROUND_SMASH");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.GROUND_SMASH)) != null) {
            Random rand = new Random();
            DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
            float radius = e.get(PowerProperty.RADIUS);
            if (GriefRules.GEOKINESIS.get() && e.get(PowerProperty.CAN_DO_GRIEFING)) {
               int r = Mth.floor(radius);
               Level world = sender.level();

               for (int x = -r; x <= r; x++) {
                  for (int z = -r; z <= r; z++) {
                     for (int y = -r / 2; y <= r; y++) {
                        BlockPos pos = new BlockPos(info.x + x, info.y + y, info.z + z);
                        BlockState state = world.getBlockState(pos);
                        if (!state.isAir()
                           && (x <= r - 2 && y <= r - 2 && z <= r - 2 || x >= -r + 2 && y >= -r + 2 && z >= -r + 2 || rand.nextInt(3) != 0)
                           && !state.hasBlockEntity()
                           && state.canOcclude()
                           && state.getDestroySpeed(world, pos) >= 0.0F) {
                           FallingBlockEntity entity = new FallingBlockEntity(world, info.x + x + 0.5F, info.y + y + 0.5F, info.z + z + 0.5F, state);
                           entity.setDeltaMovement(entity.getDeltaMovement().add(0.0, 0.5, 0.0));
                           entity.time = -100;
                           entity.cancelDrop = false;
                           entity.setHurtsEntities(100.0F, 100);
                           world.addFreshEntity(entity);
                           world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                        }
                     }
                  }
               }
            }

            List<LivingEntity> list1 = Vectors.getEntitiesNear(
               LivingEntity.class, sender.level(), info.x + 0.5, info.y + 0.5, info.z + 0.5, radius
            );
            if (!list1.isEmpty()) {
               float knockback = e.get(PowerProperty.KNOCKBACK);

               for (LivingEntity entity : list1) {
                  float mult = FiskMath.getScaledDistance(new Vec3(info.x + 0.5, info.y + 0.5, info.z + 0.5), Vectors.centerOf(entity), radius);
                  profile.apply(entity, sender, ModDamageSources.EXPLOSION.apply(sender), mult, false);
                  SHHelper.knockbackWithoutNotify(entity, sender, knockback * mult);
               }
            }

            sender.level().explode(sender, info.x + 0.5, info.y + 0.5, info.z + 0.5, radius, Level.ExplosionInteraction.NONE);
         }
      } else if (sender == clientPlayer) {
         sender.swing(InteractionHand.MAIN_HAND);
         CooldownContainer.Cooldown.GROUND_SMASH.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
