// Port fiel de FreezeExplosion (1.7.10): explosão de frio (gelo em area + dano/temperatura).
// NOTA (1.21.1): classe utilitaria (nao e entidade — a versao stub-Entity foi substituida);
// ChunkPosition -> BlockPos; MessageFreezeExplosion (rede F7) adiado; metadata da iceLayer
// sem equivalente (estado default + espessura no tile); SRGs field_150355_j/150358_i
// assumidos ICE/SNOW; densidade de visibilidade aproximada por um unico clip.
package com.fiskmods.heroes.common.world;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.tileentity.TileEntityIceLayer;
import com.fiskmods.heroes.util.TemperatureHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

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
   public List<BlockPos> affectedBlockPositions = new ArrayList<>();
   private final Map<Entity, Vec3> motionMap = new HashMap<>();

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
      Set<BlockPos> set = new HashSet<>();
      int max = Mth.ceil(this.explosionSize * 5.0F);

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
                  float f1 = this.explosionSize * (0.7F + this.worldObj.getRandom().nextFloat() * 0.6F);
                  double d5 = this.explosionX;
                  double d6 = this.explosionY;
                  double d7 = this.explosionZ;

                  for (float f2 = 0.3F; f1 > 0.0F; f1 -= f2 * 0.75F) {
                     int x = Mth.floor(d5);
                     int y = Mth.floor(d6);
                     int z = Mth.floor(d7);
                     BlockPos pos = new BlockPos(x, y, z);
                     BlockState block = this.worldObj.getBlockState(pos);
                     if (!block.isAir()
                        && !block.canBeReplaced()
                        && block.isSolidRender(this.worldObj, pos)
                        && block.getBlock() != ModBlocks.iceLayer) {
                        f1 = 0.0F;
                     }

                     if (f1 > 0.0F) {
                        set.add(pos);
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
      int var30 = Mth.floor(this.explosionX - this.explosionSize - 1.0);
      int j = Mth.floor(this.explosionX + this.explosionSize + 1.0);
      int k = Mth.floor(this.explosionY - this.explosionSize - 1.0);
      int i2 = Mth.floor(this.explosionY + this.explosionSize + 1.0);
      int l = Mth.floor(this.explosionZ - this.explosionSize - 1.0);
      int j2 = Mth.floor(this.explosionZ + this.explosionSize + 1.0);
      List<Entity> list = this.worldObj.getEntities(this.exploder, new AABB(var30, k, l, j, i2, j2));
      Vec3 vec3 = new Vec3(this.explosionX, this.explosionY, this.explosionZ);

      for (Entity entity : list) {
         double dist = entity.distanceToSqr(this.explosionX, this.explosionY, this.explosionZ);
         dist = Math.sqrt(dist) / this.explosionSize;
         if (dist <= 1.0) {
            double d5 = entity.getX() - this.explosionX;
            double d6 = entity.getY() + entity.getBbHeight() - this.explosionY;
            double d7 = entity.getZ() - this.explosionZ;
            double d9 = Math.sqrt(d5 * d5 + d6 * d6 + d7 * d7);
            if (d9 != 0.0) {
               d5 /= d9;
               d6 /= d9;
               d7 /= d9;
               double density = this.visibilityDensity(vec3, entity);
               double d11 = (1.0 - dist) * density;
               if (this.damageProfile != null) {
                  if (!(entity instanceof net.minecraft.world.entity.decoration.HangingEntity)) {
                     this.damageProfile.apply(entity, this.getExplosivePlacedBy(), ModDamageSources.causeFreezeExplosionDamage(this), (float)d11, false);
                  }

                  if (entity instanceof LivingEntity living) {
                     float f1 = (float)(d11 * this.damageProfile.damage() / 2.0);
                     TemperatureHelper.setTemperature(living, TemperatureHelper.getTemperature(living) - f1);
                  }
               }

               double d8 = blastProtection(entity, d11);
               Vec3 motion = entity.getDeltaMovement();
               entity.setDeltaMovement(motion.x + d5 * d8, motion.y + d6 * d8, motion.z + d7 * d8);
               entity.hasImpulse = true;
               if (entity instanceof Player) {
                  this.motionMap.put(entity, new Vec3(d5 * d11, d6 * d11, d7 * d11));
               }
            }
         }
      }

      this.explosionSize = f;
   }

   // fiel: func_72842_a (visibilidade) — aproximacao por clip unico centro->entidade
   private double visibilityDensity(Vec3 from, Entity entity) {
      Vec3 to = entity.getBoundingBox().getCenter().add(entity.getDeltaMovement().scale(0.0));
      HitResult hit = this.worldObj.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
      if (hit != null && hit.getType() == HitResult.Type.BLOCK) {
         return hit.getLocation().distanceTo(from) < from.distanceTo(to) ? 0.0 : 1.0;
      }

      return 1.0;
   }

   // fiel: EnchantmentProtection.func_92092_a (protecao contra explosao)
   private static double blastProtection(Entity entity, double damage) {
      double protection = 0.0;
      if (entity instanceof LivingEntity living) {
         var enchantments = entity.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
         var blast = enchantments.get(net.minecraft.world.item.enchantment.Enchantments.BLAST_PROTECTION);
         if (blast.isPresent()) {
            for (net.minecraft.world.item.ItemStack stack : living.getArmorSlots()) {
               protection += net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(blast.get(), stack);
            }
         }
      }

      double f = protection / 2.0 + 1.0 - damage;
      return f > 0.0 ? f : 0.0;
   }

   public void doExplosionB(boolean client) {
      this.worldObj.playSound(
         null, BlockPos.containing(this.explosionX, this.explosionY, this.explosionZ), SHSounds.ENTITY_FREEZEGRENADE_FREEZE.getEvent(), SoundSource.BLOCKS, 1.5F, 0.9F + this.rand.nextFloat() * 0.3F
      );
      this.worldObj.playSound(
         null, BlockPos.containing(this.explosionX, this.explosionY, this.explosionZ), net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 2.0F, 0.8F + this.rand.nextFloat() * 0.2F
      );
      if (this.explosionSize >= 2.0F && this.isSmoking) {
         this.worldObj.addParticle(net.minecraft.core.particles.ParticleTypes.EXPLOSION, this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0);
      } else {
         this.worldObj.addParticle(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER, this.explosionX, this.explosionY, this.explosionZ, 1.0, 0.0, 0.0);
      }

      if (this.isSmoking) {
         for (BlockPos pos : this.affectedBlockPositions) {
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();
            if (client) {
               double d0 = x + this.worldObj.getRandom().nextFloat();
               double d1 = y + this.worldObj.getRandom().nextFloat();
               double d2 = z + this.worldObj.getRandom().nextFloat();
               double motX = d0 - this.explosionX;
               double motY = d1 - this.explosionY;
               double motZ = d2 - this.explosionZ;
               double d6 = Math.sqrt(motX * motX + motY * motY + motZ * motZ);
               motX /= d6;
               motY /= d6;
               motZ /= d6;
               double mult = 0.5 / (d6 / this.explosionSize + 0.1);
               mult *= this.worldObj.getRandom().nextFloat() * this.worldObj.getRandom().nextFloat() + 0.3F;
               motX *= mult;
               motY *= mult;
               motZ *= mult;
               SHParticleType.FREEZE_SMOKE
                  .spawn((d0 + this.explosionX) / 2.0, (d1 + this.explosionY) / 2.0, (d2 + this.explosionZ) / 2.0, motX * 2.0, motY * 2.0, motZ * 2.0);
            }
         }
      }

      if (this.placeIceLayers) {
         Map<BlockPos, Integer> map = new HashMap<>();

         for (BlockPos pos : this.affectedBlockPositions) {
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();
            BlockState block = this.worldObj.getBlockState(pos);

            for (Direction dir : Direction.values()) {
               BlockPos neighbor = pos.relative(dir.getOpposite());
               BlockState block1 = this.worldObj.getBlockState(neighbor);
               List<Entity> list = this.worldObj.getEntities(null, new AABB(x, y, z, x + 1, y + 1, z + 1));
               if (list.isEmpty() || list.stream().noneMatch(net.minecraft.world.entity.decoration.HangingEntity.class::isInstance)) {
                  if (!block.is(Blocks.ICE) && !block.is(Blocks.SNOW)) {
                     if (block.is(ModBlocks.iceLayer)
                        || !block1.is(ModBlocks.iceLayer)
                           && this.worldObj.isEmptyBlock(neighbor)
                           && !block.canBeReplaced()
                           && block.isSolidRender(this.worldObj, pos)
                           && !block1.canBeReplaced()) {
                        map.putIfAbsent(pos, dir.ordinal());
                     }
                  } else {
                     this.worldObj.setBlock(pos, ModBlocks.frostedIce.defaultBlockState(), 3);
                  }
               }
            }
         }

         Iterator<Entry<BlockPos, Integer>> var25 = map.entrySet().iterator();
         Vec3 center = new Vec3(this.explosionX, this.explosionY, this.explosionZ);

         while (var25.hasNext()) {
            Entry<BlockPos, Integer> e = var25.next();
            BlockPos pos = e.getKey();
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();
            BlockState block = this.worldObj.getBlockState(pos);
            float f = 1.0F - Math.min((float)(center.distanceTo(new Vec3(x + 0.5, y + 0.5, z + 0.5)) / (this.explosionSize * this.explosionSize)), 1.0F);
            int i = Math.max((int)(f * 14.0F + this.rand.nextInt(8) + 2.0F), 1);
            if (block.is(ModBlocks.iceLayer)) {
               if (this.worldObj.getBlockEntity(pos) instanceof TileEntityIceLayer tile) {
                  tile.thickness = Math.min(tile.thickness + i, 64);
               }
            } else {
               this.worldObj.setBlock(pos, ModBlocks.iceLayer.defaultBlockState(), 3);
               if (this.worldObj.getBlockEntity(pos) instanceof TileEntityIceLayer tile) {
                  tile.thickness = Math.min(i, 64);
               }
            }
         }
      }
   }

   public Map<Entity, Vec3> getMotion() {
      return this.motionMap;
   }

   public LivingEntity getExplosivePlacedBy() {
      if (this.exploder == null) {
         return null;
      }

      if (this.exploder instanceof PrimedTnt tnt) {
         return tnt.getOwner() instanceof LivingEntity living ? living : null;
      }

      return this.exploder instanceof LivingEntity living ? living : null;
   }

   public static FreezeExplosion create(
      Level world, Entity entity, DamageProfile profile, double x, double y, double z, float size, boolean iceLayers, boolean smoke
   ) {
      FreezeExplosion explosion = new FreezeExplosion(world, entity, x, y, z, size, profile);
      explosion.placeIceLayers = iceLayers;
      explosion.isSmoking = smoke;
      explosion.doExplosionA();
      explosion.doExplosionB(world.isClientSide());
      if (!smoke) {
         explosion.affectedBlockPositions.clear();
      }

      if (!world.isClientSide()) {
         for (net.minecraft.world.entity.player.Player player : world.players()) {
            if (player.distanceToSqr(x, y, z) < 4096.0 && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
               com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendTo(
                  new com.fiskmods.heroes.common.network.MessageFreezeExplosion(x, y, z, size, explosion.affectedBlockPositions, explosion.getMotion().get(player)), serverPlayer);
            }
         }
      }
      return explosion;
   }
}
