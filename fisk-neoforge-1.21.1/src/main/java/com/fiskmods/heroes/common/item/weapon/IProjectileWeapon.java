// Port fiel de IProjectileWeapon (1.7.10): offset do projétil rastreado a partir da arma.
package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public interface IProjectileWeapon {
   Pair<BodyPart, Vec3> getProjectileOffset(TrackingProjectile var1, LivingEntity var2, ItemStack var3, boolean var4);
}
