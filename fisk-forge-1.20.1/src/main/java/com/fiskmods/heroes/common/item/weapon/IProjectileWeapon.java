package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public interface IProjectileWeapon {
   @SideOnly(Side.CLIENT)
   Pair<BodyPart, Vec3> getProjectileOffset(TrackingProjectile var1, LivingEntity var2, ItemStack var3, boolean var4);
}
