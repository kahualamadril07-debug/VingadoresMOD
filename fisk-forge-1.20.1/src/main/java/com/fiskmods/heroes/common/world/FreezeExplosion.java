package com.fiskmods.heroes.common.world;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import com.fiskmods.heroes.common.network.MessageFreezeExplosion;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.tileentity.TileEntityIceLayer;
import com.fiskmods.heroes.util.TemperatureHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.item.enchantment.EnchantmentProtection;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.EntityHanging;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.item.EntityTNTPrimed;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class FreezeExplosion {
   private final Random rand = new Random();
   private final DamageProfile damageProfile;
   private final Level worldObj;
   public final Entity exploder;
   public boolean placeIceLayers;
   public boolean isSmoking = true;
   public double explosionX;
   public double explosionY;
   public double explosionZ;
   public float explosionSize;
   public List affectedBlockPositions = new ArrayList();
   private final Map motionMap = new HashMap();

   public FreezeExplosion(Level world, Entity entity, double x, double y, double z, float size, DamageProfile profile) {
      this.worldObj = world;
      this.exploder = entity;
      this.explosionSize = size;
      this.explosionX = x;
      this.explosionY = y;
      this.explosionZ = z;
      this.damageProfile = profile;
   }

   public void doExplosionA() {
      float f = this.explosionSize;
      HashSet set = new HashSet();
      int max = Mth.ceiling_float_int(this.explosionSize * 5.0F);

      for (int i = 0; i < max; i++) {
         for (int j = 0; j < max; j++) {
            for (int k = 0; k < max; k++) {
               if (i == 0 || i == max - 1 || j == 0 || j == max - 1 || k == 0 || k == max - 1) {
                  double d0 = i / (max - 1.0) * 2.0 - 1.0;
                  double d1 = j / (max - 1.0) * 2.0 - 1.0;
                  double d2 = k / (max - 1.0) * 2.0 - 1.0;
                  double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                  d0 /= d3;
                  d1 /= d3;
                  d2 /= d3;
                  float f1 = this.explosionSize * (0.7F + this.worldObj.rand.nextFloat() * 0.6F);
                  double d5 = this.explosionX;
                  double d6 = this.explosionY;
                  double d7 = this.explosionZ;

                  for (float f2 = 0.3F; f1 > 0.0F; f1 -= f2 * 0.75F) {
                     int x = Mth.floor_double(d5);
                     int y = Mth.floor_double(d6);
                     int z = Mth.floor_double(d7);
                     Block block = this.worldObj.getBlock(x, y, z);
                     if (block.getMaterial() != Material.air
                        && !block.isReplaceable(this.worldObj, x, y, z)
                        && block.isOpaqueCube()
                        && block != ModBlocks.iceLayer) {
                        f1 = 0.0F;
                     }

                     if (f1 > 0.0F) {
                        set.add(new ChunkPosition(x, y, z));
                     }

                     d5 += d0 * f2;
                     d6 += d1 * f2;
                     d7 += d2 * f2;
                  }
               }
            }
         }
      }

      this.affectedBlockPositions.addAll(set);
      this.explosionSize *= 2.0F;
      int var30 = Mth.floor_double(this.explosionX - this.explosionSize - 1.0);
      int j = Mth.floor_double(this.explosionX + this.explosionSize + 1.0);
      int k = Mth.floor_double(this.explosionY - this.explosionSize - 1.0);
      int i2 = Mth.floor_double(this.explosionY + this.explosionSize + 1.0);
      int l = Mth.floor_double(this.explosionZ - this.explosionSize - 1.0);
      int j2 = Mth.floor_double(this.explosionZ + this.explosionSize + 1.0);
      List<Entity> list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this.exploder, AABB.getBoundingBox(var30, k, l, j, i2, j2));
      Vec3 vec3 = Vec3.createVectorHelper(this.explosionX, this.explosionY, this.explosionZ);

      for (Entity entity : list) {
         double dist = entity.getDistance(this.explosionX, this.explosionY, this.explosionZ) / this.explosionSize;
         if (dist <= 1.0) {
            double d5 = entity.posX - this.explosionX;
            double d6 = entity.posY + entity.getEyeHeight() - this.explosionY;
            double d7 = entity.posZ - this.explosionZ;
            double d9 = Mth.sqrt_double(d5 * d5 + d6 * d6 + d7 * d7);
            if (d9 != 0.0) {
               d5 /= d9;
               d6 /= d9;
               d7 /= d9;
               double density = this.worldObj.getBlockDensity(vec3, entity.boundingBox);
               double d11 = (1.0 - dist) * density;
               if (this.damageProfile != null) {
                  if (!(entity instanceof EntityHanging)) {
                     this.damageProfile
                        .apply(
                           entity,
                           this.getExplosivePlacedBy(),
                           (DamageSource & IExtendedDamage)ModDamageSources.causeFreezeExplosionDamage(this),
                           (float)d11,
                           false
                        );
                  }

                  if (entity instanceof LivingEntity) {
                     float f1 = (float)(d11 * this.damageProfile.damage() / 2.0);
                     TemperatureHelper.setTemperature((LivingEntity)entity, TemperatureHelper.getTemperature((LivingEntity)entity) - f1);
                  }
               }

               double d8 = EnchantmentProtection.func_92092_a(entity, d11);
               entity.motionX += d5 * d8;
               entity.motionY += d6 * d8;
               entity.motionZ += d7 * d8;
               if (entity instanceof Player) {
                  this.motionMap.put(entity, Vec3.createVectorHelper(d5 * d11, d6 * d11, d7 * d11));
               }
            }
         }
      }

      this.explosionSize = f;
   }

   public void doExplosionB(boolean client) {
      this.worldObj
         .playSoundEffect(
            this.explosionX, this.explosionY, this.explosionZ, SHSounds.ENTITY_FREEZEGRENADE_FREEZE.toString(), 1.5F, 0.9F + this.rand.nextFloat() * 0.3F
         );
      this.worldObj.playSoundEffect(this.explosionX, this.explosionY, this.explosionZ, "random.explode", 2.0F, 0.8F + this.rand.nextFloat() * 0.2F);
      if (this.explosionSize >= 2.0F && this.isSmoking) {
         this.worldObj.spawnParticle("hugeexplosion", this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0);
      } else {
         this.worldObj.spawnParticle("largeexplode", this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0);
      }

      if (this.isSmoking) {
         for (ChunkPosition pos : this.affectedBlockPositions) {
            int x = pos.chunkPosX;
            int y = pos.chunkPosY;
            int z = pos.chunkPosZ;
            Block block = this.worldObj.getBlock(x, y, z);
            if (client) {
               double d0 = x + this.worldObj.rand.nextFloat();
               double d1 = y + this.worldObj.rand.nextFloat();
               double d2 = z + this.worldObj.rand.nextFloat();
               double motX = d0 - this.explosionX;
               double motY = d1 - this.explosionY;
               double motZ = d2 - this.explosionZ;
               double d6 = Mth.sqrt_double(motX * motX + motY * motY + motZ * motZ);
               motX /= d6;
               motY /= d6;
               motZ /= d6;
               double mult = 0.5 / (d6 / this.explosionSize + 0.1);
               mult *= this.worldObj.rand.nextFloat() * this.worldObj.rand.nextFloat() + 0.3F;
               motX *= mult;
               motY *= mult;
               motZ *= mult;
               SHParticleType.FREEZE_SMOKE
                  .spawn((d0 + this.explosionX) / 2.0, (d1 + this.explosionY) / 2.0, (d2 + this.explosionZ) / 2.0, motX * 2.0, motY * 2.0, motZ * 2.0);
            }
         }
      }

      if (this.placeIceLayers) {
         Map<ChunkPosition, Integer> map = new HashMap<>();

         for (ChunkPosition pos : this.affectedBlockPositions) {
            int x = pos.chunkPosX;
            int y = pos.chunkPosY;
            int z = pos.chunkPosZ;
            Block block = this.worldObj.getBlock(x, y, z);

            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
               int x1 = x - dir.offsetX;
               int y1 = y - dir.offsetY;
               int z1 = z - dir.offsetZ;
               Block block1 = this.worldObj.getBlock(x1, y1, z1);
               AABB aabb = AABB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
               List<Entity> list = this.worldObj.getEntitiesWithinAABBExcludingEntity(null, aabb);
               if (list.isEmpty() || list.stream().noneMatch(EntityHanging.class::isInstance)) {
                  if (block != Blocks.water && block != Blocks.flowing_water) {
                     if (block == ModBlocks.iceLayer
                        || block1 != ModBlocks.iceLayer
                           && !this.worldObj.isAirBlock(x1, y1, z1)
                           && !block.getMaterial().isLiquid()
                           && block.isReplaceable(this.worldObj, x, y, z)
                           && !block1.isReplaceable(this.worldObj, x1, y1, z1)) {
                        map.putIfAbsent(new ChunkPosition(x, y, z), dir.ordinal());
                     }
                  } else {
                     this.worldObj.setBlock(x, y, z, ModBlocks.frostedIce);
                  }
               }
            }
         }

         Iterator var25 = map.entrySet().iterator();
         Vec3 center = Vec3.createVectorHelper(this.explosionX, this.explosionY, this.explosionZ);

         while (var25.hasNext()) {
            Entry<ChunkPosition, Integer> e = (Entry<ChunkPosition, Integer>)var25.next();
            ChunkPosition pos = e.getKey();
            int x = pos.chunkPosX;
            int y = pos.chunkPosY;
            int z = pos.chunkPosZ;
            Block block = this.worldObj.getBlock(x, y, z);
            float f = 1.0F - Math.min((float)(center.squareDistanceTo(x + 0.5, y + 0.5, z + 0.5) / (this.explosionSize * this.explosionSize)), 1.0F);
            int i = Math.max((int)(f * 14.0F + this.rand.nextInt(8) + 2.0F), 1);
            if (block == ModBlocks.iceLayer) {
               TileEntityIceLayer tile = (TileEntityIceLayer)this.worldObj.getTileEntity(x, y, z);
               if (tile != null) {
                  tile.setThickness(Math.min(tile.thickness + i, 64));
               }
            } else {
               this.worldObj.setBlock(x, y, z, ModBlocks.iceLayer, e.getValue(), 2);
               TileEntityIceLayer tile = (TileEntityIceLayer)this.worldObj.getTileEntity(x, y, z);
               if (tile != null) {
                  tile.thickness = Math.min(i, 64);
               }
            }
         }
      }
   }

   public Map getMotion() {
      return this.motionMap;
   }

   public LivingEntity getExplosivePlacedBy() {
      return this.exploder == null
         ? null
         : (
            this.exploder instanceof EntityTNTPrimed
               ? ((EntityTNTPrimed)this.exploder).getTntPlacedBy()
               : (this.exploder instanceof LivingEntity ? (LivingEntity)this.exploder : null)
         );
   }

   public static FreezeExplosion create(
      Level world, Entity entity, DamageProfile profile, double x, double y, double z, float size, boolean iceLayers, boolean smoke
   ) {
      if (world.isRemote) {
         FreezeExplosion explosion = new FreezeExplosion(world, entity, x, y, z, size, profile);
         explosion.placeIceLayers = iceLayers;
         explosion.isSmoking = smoke;
         explosion.doExplosionA();
         explosion.doExplosionB(true);
         return explosion;
      }

      FreezeExplosion explosion = new FreezeExplosion(world, entity, x, y, z, size, profile);
      explosion.placeIceLayers = iceLayers;
      explosion.isSmoking = smoke;
      explosion.doExplosionA();
      explosion.doExplosionB(false);
      if (!smoke) {
         explosion.affectedBlockPositions.clear();
      }

      for (Player player : world.playerEntities) {
         if (player.getDistanceSq(x, y, z) < 4096.0) {
            SHNetworkManager.wrapper
               .sendTo(
                  new MessageFreezeExplosion(x, y, z, size, explosion.affectedBlockPositions, (Vec3)explosion.getMotion().get(player)), (ServerPlayer)player
               );
         }
      }

      return explosion;
   }
}
