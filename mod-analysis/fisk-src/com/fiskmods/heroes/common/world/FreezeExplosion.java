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
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class FreezeExplosion {
   private final Random rand = new Random();
   private final DamageProfile damageProfile;
   private final World worldObj;
   public final Entity exploder;
   public boolean placeIceLayers;
   public boolean isSmoking = true;
   public double explosionX;
   public double explosionY;
   public double explosionZ;
   public float explosionSize;
   public List affectedBlockPositions = new ArrayList();
   private final Map motionMap = new HashMap();

   public FreezeExplosion(World world, Entity entity, double x, double y, double z, float size, DamageProfile profile) {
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
      int max = MathHelper.func_76123_f(this.explosionSize * 5.0F);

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
                  float f1 = this.explosionSize * (0.7F + this.worldObj.field_73012_v.nextFloat() * 0.6F);
                  double d5 = this.explosionX;
                  double d6 = this.explosionY;
                  double d7 = this.explosionZ;

                  for (float f2 = 0.3F; f1 > 0.0F; f1 -= f2 * 0.75F) {
                     int x = MathHelper.func_76128_c(d5);
                     int y = MathHelper.func_76128_c(d6);
                     int z = MathHelper.func_76128_c(d7);
                     Block block = this.worldObj.func_147439_a(x, y, z);
                     if (block.func_149688_o() != Material.field_151579_a
                        && !block.isReplaceable(this.worldObj, x, y, z)
                        && block.func_149662_c()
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
      int var30 = MathHelper.func_76128_c(this.explosionX - this.explosionSize - 1.0);
      int j = MathHelper.func_76128_c(this.explosionX + this.explosionSize + 1.0);
      int k = MathHelper.func_76128_c(this.explosionY - this.explosionSize - 1.0);
      int i2 = MathHelper.func_76128_c(this.explosionY + this.explosionSize + 1.0);
      int l = MathHelper.func_76128_c(this.explosionZ - this.explosionSize - 1.0);
      int j2 = MathHelper.func_76128_c(this.explosionZ + this.explosionSize + 1.0);
      List<Entity> list = this.worldObj.func_72839_b(this.exploder, AxisAlignedBB.func_72330_a(var30, k, l, j, i2, j2));
      Vec3 vec3 = Vec3.func_72443_a(this.explosionX, this.explosionY, this.explosionZ);

      for (Entity entity : list) {
         double dist = entity.func_70011_f(this.explosionX, this.explosionY, this.explosionZ) / this.explosionSize;
         if (dist <= 1.0) {
            double d5 = entity.field_70165_t - this.explosionX;
            double d6 = entity.field_70163_u + entity.func_70047_e() - this.explosionY;
            double d7 = entity.field_70161_v - this.explosionZ;
            double d9 = MathHelper.func_76133_a(d5 * d5 + d6 * d6 + d7 * d7);
            if (d9 != 0.0) {
               d5 /= d9;
               d6 /= d9;
               d7 /= d9;
               double density = this.worldObj.func_72842_a(vec3, entity.field_70121_D);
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

                  if (entity instanceof EntityLivingBase) {
                     float f1 = (float)(d11 * this.damageProfile.damage() / 2.0);
                     TemperatureHelper.setTemperature((EntityLivingBase)entity, TemperatureHelper.getTemperature((EntityLivingBase)entity) - f1);
                  }
               }

               double d8 = EnchantmentProtection.func_92092_a(entity, d11);
               entity.field_70159_w += d5 * d8;
               entity.field_70181_x += d6 * d8;
               entity.field_70179_y += d7 * d8;
               if (entity instanceof EntityPlayer) {
                  this.motionMap.put(entity, Vec3.func_72443_a(d5 * d11, d6 * d11, d7 * d11));
               }
            }
         }
      }

      this.explosionSize = f;
   }

   public void doExplosionB(boolean client) {
      this.worldObj
         .func_72908_a(
            this.explosionX, this.explosionY, this.explosionZ, SHSounds.ENTITY_FREEZEGRENADE_FREEZE.toString(), 1.5F, 0.9F + this.rand.nextFloat() * 0.3F
         );
      this.worldObj.func_72908_a(this.explosionX, this.explosionY, this.explosionZ, "random.explode", 2.0F, 0.8F + this.rand.nextFloat() * 0.2F);
      if (this.explosionSize >= 2.0F && this.isSmoking) {
         this.worldObj.func_72869_a("hugeexplosion", this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0);
      } else {
         this.worldObj.func_72869_a("largeexplode", this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0);
      }

      if (this.isSmoking) {
         for (ChunkPosition pos : this.affectedBlockPositions) {
            int x = pos.field_151329_a;
            int y = pos.field_151327_b;
            int z = pos.field_151328_c;
            Block block = this.worldObj.func_147439_a(x, y, z);
            if (client) {
               double d0 = x + this.worldObj.field_73012_v.nextFloat();
               double d1 = y + this.worldObj.field_73012_v.nextFloat();
               double d2 = z + this.worldObj.field_73012_v.nextFloat();
               double motX = d0 - this.explosionX;
               double motY = d1 - this.explosionY;
               double motZ = d2 - this.explosionZ;
               double d6 = MathHelper.func_76133_a(motX * motX + motY * motY + motZ * motZ);
               motX /= d6;
               motY /= d6;
               motZ /= d6;
               double mult = 0.5 / (d6 / this.explosionSize + 0.1);
               mult *= this.worldObj.field_73012_v.nextFloat() * this.worldObj.field_73012_v.nextFloat() + 0.3F;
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
            int x = pos.field_151329_a;
            int y = pos.field_151327_b;
            int z = pos.field_151328_c;
            Block block = this.worldObj.func_147439_a(x, y, z);

            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
               int x1 = x - dir.offsetX;
               int y1 = y - dir.offsetY;
               int z1 = z - dir.offsetZ;
               Block block1 = this.worldObj.func_147439_a(x1, y1, z1);
               AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(x, y, z, x + 1, y + 1, z + 1);
               List<Entity> list = this.worldObj.func_72839_b(null, aabb);
               if (list.isEmpty() || list.stream().noneMatch(EntityHanging.class::isInstance)) {
                  if (block != Blocks.field_150355_j && block != Blocks.field_150358_i) {
                     if (block == ModBlocks.iceLayer
                        || block1 != ModBlocks.iceLayer
                           && !this.worldObj.func_147437_c(x1, y1, z1)
                           && !block.func_149688_o().func_76224_d()
                           && block.isReplaceable(this.worldObj, x, y, z)
                           && !block1.isReplaceable(this.worldObj, x1, y1, z1)) {
                        map.putIfAbsent(new ChunkPosition(x, y, z), dir.ordinal());
                     }
                  } else {
                     this.worldObj.func_147449_b(x, y, z, ModBlocks.frostedIce);
                  }
               }
            }
         }

         Iterator var25 = map.entrySet().iterator();
         Vec3 center = Vec3.func_72443_a(this.explosionX, this.explosionY, this.explosionZ);

         while (var25.hasNext()) {
            Entry<ChunkPosition, Integer> e = (Entry<ChunkPosition, Integer>)var25.next();
            ChunkPosition pos = e.getKey();
            int x = pos.field_151329_a;
            int y = pos.field_151327_b;
            int z = pos.field_151328_c;
            Block block = this.worldObj.func_147439_a(x, y, z);
            float f = 1.0F - Math.min((float)(center.func_72445_d(x + 0.5, y + 0.5, z + 0.5) / (this.explosionSize * this.explosionSize)), 1.0F);
            int i = Math.max((int)(f * 14.0F + this.rand.nextInt(8) + 2.0F), 1);
            if (block == ModBlocks.iceLayer) {
               TileEntityIceLayer tile = (TileEntityIceLayer)this.worldObj.func_147438_o(x, y, z);
               if (tile != null) {
                  tile.setThickness(Math.min(tile.thickness + i, 64));
               }
            } else {
               this.worldObj.func_147465_d(x, y, z, ModBlocks.iceLayer, e.getValue(), 2);
               TileEntityIceLayer tile = (TileEntityIceLayer)this.worldObj.func_147438_o(x, y, z);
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

   public EntityLivingBase getExplosivePlacedBy() {
      return this.exploder == null
         ? null
         : (
            this.exploder instanceof EntityTNTPrimed
               ? ((EntityTNTPrimed)this.exploder).func_94083_c()
               : (this.exploder instanceof EntityLivingBase ? (EntityLivingBase)this.exploder : null)
         );
   }

   public static FreezeExplosion create(
      World world, Entity entity, DamageProfile profile, double x, double y, double z, float size, boolean iceLayers, boolean smoke
   ) {
      if (world.field_72995_K) {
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

      for (EntityPlayer player : world.field_73010_i) {
         if (player.func_70092_e(x, y, z) < 4096.0) {
            SHNetworkManager.wrapper
               .sendTo(
                  new MessageFreezeExplosion(x, y, z, size, explosion.affectedBlockPositions, (Vec3)explosion.getMotion().get(player)), (EntityPlayerMP)player
               );
         }
      }

      return explosion;
   }
}
