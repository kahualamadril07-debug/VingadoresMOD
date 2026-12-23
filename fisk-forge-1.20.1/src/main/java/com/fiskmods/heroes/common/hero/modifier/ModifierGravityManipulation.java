package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.sound.EntityContext;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.effect.EntityGravityWave;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import net.minecraftforge.event.TickEvent.Phase;
import java.util.function.IntConsumer;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class ModifierGravityManipulation extends Modifier {
   public static final String KEY = "GRAVITY_MANIPULATION";

   public ModifierGravityManipulation() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean flag = Vars.GRAVITY_MANIP.get(entity);
         if (enabled) {
            if (!entity.worldObj.isRemote && flag && entity.ticksExisted % 8 == 0) {
               float radius = entry.get(PowerProperty.RADIUS);
               if (radius > 0.0F) {
                  float range = entry.get(PowerProperty.RANGE);
                  MovingObjectPosition mop = Raytrace.rayTrace(entity, range, 0.0F, 0, 1.0F);
                  if (mop == null) {
                     mop = Raytrace.rayTrace(entity, range, 1.0F, 0, 1.0F);
                     if (mop == null) {
                        mop = new MovingObjectPosition(0, 0, 0, -1, Vectors.getOffsetCoords(entity, 0.0, 0.0, range), false);
                     }
                  }

                  float f = Vars.GRAVITY_AMOUNT.get(entity);
                  float min = entry.get(PowerProperty.MIN_GRAVITY);
                  float max = entry.get(PowerProperty.MAX_GRAVITY);
                  float amount = 1.0F;
                  if (f > 0.0F) {
                     amount = FiskMath.lerp(1.0F, max, f);
                  } else if (f < 0.0F) {
                     amount = FiskMath.lerp(1.0F, min, -f);
                  }

                  if (mop.entityHit != null) {
                     mop.hitVec.yCoord = mop.entityHit.boundingBox.minY;
                  } else if (mop.sideHit > 1 || mop.sideHit == 0) {
                     ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
                     mop.hitVec.xCoord = mop.hitVec.xCoord + dir.offsetX * 0.1;
                     mop.hitVec.yCoord = mop.hitVec.yCoord + dir.offsetY * 0.1;
                     mop.hitVec.zCoord = mop.hitVec.zCoord + dir.offsetZ * 0.1;
                  }

                  EntityGravityWave wave = new EntityGravityWave(
                     entity.worldObj, entity, mop.hitVec, mop.sideHit, radius, amount, entry.get(PowerProperty.AFFECTS_USER)
                  );
                  entity.worldObj.spawnEntityInWorld(wave);
                  entry.dispatchData(SoundTrigger.WAVE)
                     .contextualize(new EntityContext(entity))
                     .dispatch(entity.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
               }
            }

            if (entity.worldObj.isRemote && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               Vars.GRAVITY_MANIP.set(entity, hero.isKeyPressed(entity, "GRAVITY_MANIPULATION")).sync();
            }
         }
      }
   }

   @Override
   public IntConsumer onScrollWheel(Player player, Hero hero, ModifierEntry entry) {
      return hero.isKeyPressed(player, "GRAVITY_MANIPULATION") ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(Player player, Hero hero, ModifierEntry entry, int scroll) {
      float f = Vars.GRAVITY_AMOUNT.get(player);
      Vars.GRAVITY_AMOUNT.set(player, Mth.clamp_float(f + scroll / 3.0F, -1.0F, 1.0F)).sync();
      entry.dispatchSoundAtEntity(player, SoundTrigger.SWITCH);
   }
}
