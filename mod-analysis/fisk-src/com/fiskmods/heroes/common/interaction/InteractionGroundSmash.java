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
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class InteractionGroundSmash extends InteractionBase {
   public static final String KEY = "GROUND_SMASH";

   public InteractionGroundSmash() {
      super(InteractionType.RIGHT_CLICK_BLOCK);
      this.requireModifier(Modifier.GROUND_SMASH);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return true;
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.GROUND_SMASH.available(player) && hero.isKeyPressed(player, "GROUND_SMASH");
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.GROUND_SMASH)) != null) {
            Random rand = new Random();
            DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
            float radius = e.get(PowerProperty.RADIUS);
            if (GriefRules.GEOKINESIS.get() && e.get(PowerProperty.CAN_DO_GRIEFING)) {
               int r = MathHelper.func_76141_d(radius);

               for (int x = -r; x <= r; x++) {
                  for (int z = -r; z <= r; z++) {
                     for (int y = -r / 2; y <= r; y++) {
                        Block block = sender.field_70170_p.func_147439_a(info.x + x, info.y + y, info.z + z);
                        int metadata = sender.field_70170_p.func_72805_g(info.x + x, info.y + y, info.z + z);
                        if (block != Blocks.field_150350_a
                           && (x <= r - 2 && y <= r - 2 && z <= r - 2 || x >= -r + 2 && y >= -r + 2 && z >= -r + 2 || rand.nextInt(3) != 0)
                           && !block.hasTileEntity(metadata)
                           && block.func_149747_d(sender.field_70170_p, info.x + x, info.y + y, info.z + z, 0)
                           && block.func_149712_f(sender.field_70170_p, info.x + x, info.y + y, info.z + z) >= 0.0F) {
                           EntityFallingBlock entity = new EntityFallingBlock(
                              sender.field_70170_p, info.x + x + 0.5F, info.y + y + 0.5F, info.z + z + 0.5F, block, metadata
                           );
                           entity.field_70181_x += 0.5;
                           entity.field_145812_b = -100;
                           entity.field_145813_c = false;
                           NBTTagCompound nbt = new NBTTagCompound();
                           entity.func_70109_d(nbt);
                           nbt.func_74776_a("FallHurtAmount", 100.0F);
                           nbt.func_74768_a("FallHurtMax", 100);
                           entity.func_70020_e(nbt);
                           sender.field_70170_p.func_72838_d(entity);
                           sender.field_70170_p.func_147449_b(info.x + x, info.y + y, info.z + z, Blocks.field_150350_a);
                        }
                     }
                  }
               }
            }

            List<EntityLivingBase> list1 = Vectors.getEntitiesNear(
               EntityLivingBase.class, sender.field_70170_p, info.x + 0.5, info.y + 0.5, info.z + 0.5, radius
            );
            if (!list1.isEmpty()) {
               float knockback = e.get(PowerProperty.KNOCKBACK);

               for (EntityLivingBase entity : list1) {
                  float mult = FiskMath.getScaledDistance(Vec3.func_72443_a(info.x + 0.5, info.y + 0.5, info.z + 0.5), Vectors.centerOf(entity), radius);
                  profile.apply(entity, sender, ModDamageSources.EXPLOSION.apply(entity), mult, false);
                  SHHelper.knockbackWithoutNotify(entity, sender, knockback * mult);
               }
            }

            sender.field_70170_p.func_72876_a(sender, info.x + 0.5, info.y + 0.5, info.z + 0.5, radius, false);
         }
      } else if (sender == clientPlayer) {
         sender.func_71038_i();
         CooldownContainer.Cooldown.GROUND_SMASH.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
