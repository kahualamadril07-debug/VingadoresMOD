package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public interface IProjectileWeapon {
   @SideOnly(Side.CLIENT)
   Pair<BodyPart, Vec3> getProjectileOffset(TrackingProjectile var1, LivingEntity var2, ItemStack var3, boolean var4);
}
