package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.util.WeakHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;

public class ModifierSpeedDisintegration extends Modifier {
   private final WeakHashMap<Entity, Float> distanceWalked = new WeakHashMap<>();
   private final WeakHashMap<Entity, Vec3> prevPos = new WeakHashMap<>();

   public ModifierSpeedDisintegration() {
      this.setFormatting("power.property.disintegration", PowerProperty.FACTOR, ItemStack.field_111284_a::format);
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.START && !entity.field_70170_p.field_72995_K) {
         Vec3 v = Vec3.func_72443_a(entity.field_70165_t, entity.field_70163_u, entity.field_70161_v);
         Vec3 v1 = this.prevPos.get(entity);
         float f = this.distanceWalked.getOrDefault(entity, 0.0F);
         if (enabled && v1 != null && (f = (float)(f + v.func_72438_d(v1))) > 0.0F) {
            float f1 = entry.get(PowerProperty.FACTOR);

            while (f >= f1) {
               f -= f1;
               entity.field_70172_ad = 0;
               double[] motion = new double[]{entity.field_70159_w, entity.field_70181_x, entity.field_70179_y};
               entity.func_70097_a(ModDamageSources.DISINTEGRATE, 1.0F);
               entity.field_70159_w = motion[0];
               entity.field_70181_x = motion[1];
               entity.field_70179_y = motion[2];
            }
         }

         this.distanceWalked.put(entity, Math.max(f - 1.0F, 0.0F));
         this.prevPos.put(entity, v);
      }
   }
}
