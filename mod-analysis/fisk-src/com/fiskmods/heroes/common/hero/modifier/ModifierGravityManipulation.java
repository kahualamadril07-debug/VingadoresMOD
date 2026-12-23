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
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.util.function.IntConsumer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.util.ForgeDirection;

public class ModifierGravityManipulation extends Modifier {
   public static final String KEY = "GRAVITY_MANIPULATION";

   public ModifierGravityManipulation() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean flag = Vars.GRAVITY_MANIP.get(entity);
         if (enabled) {
            if (!entity.field_70170_p.field_72995_K && flag && entity.field_70173_aa % 8 == 0) {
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

                  if (mop.field_72308_g != null) {
                     mop.field_72307_f.field_72448_b = mop.field_72308_g.field_70121_D.field_72338_b;
                  } else if (mop.field_72310_e > 1 || mop.field_72310_e == 0) {
                     ForgeDirection dir = ForgeDirection.getOrientation(mop.field_72310_e);
                     mop.field_72307_f.field_72450_a = mop.field_72307_f.field_72450_a + dir.offsetX * 0.1;
                     mop.field_72307_f.field_72448_b = mop.field_72307_f.field_72448_b + dir.offsetY * 0.1;
                     mop.field_72307_f.field_72449_c = mop.field_72307_f.field_72449_c + dir.offsetZ * 0.1;
                  }

                  EntityGravityWave wave = new EntityGravityWave(
                     entity.field_70170_p, entity, mop.field_72307_f, mop.field_72310_e, radius, amount, entry.get(PowerProperty.AFFECTS_USER)
                  );
                  entity.field_70170_p.func_72838_d(wave);
                  entry.dispatchData(SoundTrigger.WAVE)
                     .contextualize(new EntityContext(entity))
                     .dispatch(entity.field_70170_p, mop.field_72307_f.field_72450_a, mop.field_72307_f.field_72448_b, mop.field_72307_f.field_72449_c);
               }
            }

            if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               Vars.GRAVITY_MANIP.set(entity, hero.isKeyPressed(entity, "GRAVITY_MANIPULATION")).sync();
            }
         }
      }
   }

   @Override
   public IntConsumer onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry) {
      return hero.isKeyPressed(player, "GRAVITY_MANIPULATION") ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry, int scroll) {
      float f = Vars.GRAVITY_AMOUNT.get(player);
      Vars.GRAVITY_AMOUNT.set(player, MathHelper.func_76131_a(f + scroll / 3.0F, -1.0F, 1.0F)).sync();
      entry.dispatchSoundAtEntity(player, SoundTrigger.SWITCH);
   }
}
