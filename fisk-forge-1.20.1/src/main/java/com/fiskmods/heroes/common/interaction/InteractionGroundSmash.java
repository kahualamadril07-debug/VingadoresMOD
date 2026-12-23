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
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.network.Side;
import java.util.List;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.item.EntityFallingBlock;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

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
               int r = Mth.floor_float(radius);

               for (int x = -r; x <= r; x++) {
                  for (int z = -r; z <= r; z++) {
                     for (int y = -r / 2; y <= r; y++) {
                        Block block = sender.worldObj.getBlock(info.x + x, info.y + y, info.z + z);
                        int metadata = sender.worldObj.getBlockMetadata(info.x + x, info.y + y, info.z + z);
                        if (block != Blocks.air
                           && (x <= r - 2 && y <= r - 2 && z <= r - 2 || x >= -r + 2 && y >= -r + 2 && z >= -r + 2 || rand.nextInt(3) != 0)
                           && !block.hasTileEntity(metadata)
                           && block.isBlockSolid(sender.worldObj, info.x + x, info.y + y, info.z + z, 0)
                           && block.getBlockHardness(sender.worldObj, info.x + x, info.y + y, info.z + z) >= 0.0F) {
                           EntityFallingBlock entity = new EntityFallingBlock(
                              sender.worldObj, info.x + x + 0.5F, info.y + y + 0.5F, info.z + z + 0.5F, block, metadata
                           );
                           entity.motionY += 0.5;
                           entity.fallTime = -100;
                           entity.shouldDropItem = false;
                           CompoundTag nbt = new CompoundTag();
                           entity.writeToNBT(nbt);
                           nbt.setFloat("FallHurtAmount", 100.0F);
                           nbt.setInteger("FallHurtMax", 100);
                           entity.readFromNBT(nbt);
                           sender.worldObj.spawnEntityInWorld(entity);
                           sender.worldObj.setBlock(info.x + x, info.y + y, info.z + z, Blocks.air);
                        }
                     }
                  }
               }
            }

            List<LivingEntity> list1 = Vectors.getEntitiesNear(
               LivingEntity.class, sender.worldObj, info.x + 0.5, info.y + 0.5, info.z + 0.5, radius
            );
            if (!list1.isEmpty()) {
               float knockback = e.get(PowerProperty.KNOCKBACK);

               for (LivingEntity entity : list1) {
                  float mult = FiskMath.getScaledDistance(Vec3.createVectorHelper(info.x + 0.5, info.y + 0.5, info.z + 0.5), Vectors.centerOf(entity), radius);
                  profile.apply(entity, sender, ModDamageSources.EXPLOSION.apply(entity), mult, false);
                  SHHelper.knockbackWithoutNotify(entity, sender, knockback * mult);
               }
            }

            sender.worldObj.createExplosion(sender, info.x + 0.5, info.y + 0.5, info.z + 0.5, radius, false);
         }
      } else if (sender == clientPlayer) {
         sender.swingItem();
         CooldownContainer.Cooldown.GROUND_SMASH.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
