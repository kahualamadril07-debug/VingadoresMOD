package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.block.BlockDensityAnomaly;
import com.fiskmods.heroes.common.item.ItemSubatomicBattery;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// fiel: TileEntityDensityAnomaly original (1.7.10) integral — transições de núcleo (WHITE/BLACK), drenagem de baterias, sucção de blocos da singularidade e atração de entidades
// NOTA (1.21.1): transições/som/partículas guardados por lado (metadata->CORE server-side; partículas são client-only no port); proxy "absorb" vira SHSounds.ITEM_BATTERY_ABSORB local.
// NOTA (1.21.1): func_145833_n (distância de render via Minecraft) sem equivalente common — omitido (culling do renderer cobre com getRenderBoundingBox).
public class TileEntityDensityAnomaly extends TileEntityContainer implements WorldlyContainer {
   private List<DimensionalCoords> blocks;
   public int radius;
   public float gravity;
   public float draining;
   public float prevDraining;
   public String lastInteraction;

   public TileEntityDensityAnomaly(BlockPos pos, BlockState state) {
      super(RegistryBuilder.getTileType("TileEntityDensityAnomaly"), pos, state);
   }

   @Override
   public int getSizeInventory() {
      return 6;
   }

   // fiel: getType original — tipo do núcleo pela propriedade CORE (metadata no 1.7.10)
   public BlockDensityAnomaly.CoreType getCoreType() {
      BlockState state = this.getBlockState();
      return state.hasProperty(BlockDensityAnomaly.CORE) ? state.getValue(BlockDensityAnomaly.CORE) : BlockDensityAnomaly.CoreType.POSITIVE;
   }

   // fiel: func_145845_h (update) original -> tick via ticker do bloco
   public void tick() {
      Level level = this.getLevel();
      if (level == null) {
         return;
      }

      BlockPos pos = this.worldPosition;
      BlockDensityAnomaly.CoreType type = this.getCoreType();
      float r = this.radius;
      if (type == BlockDensityAnomaly.CoreType.BLACK) {
         r *= 3.0F;
      }

      Vec3 center = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
      List<Entity> list = level.getEntitiesOfClass(Entity.class, new AABB(pos).inflate(r, r, r));
      this.prevDraining = this.draining;
      if (type != BlockDensityAnomaly.CoreType.POSITIVE && type != BlockDensityAnomaly.CoreType.BLACK) {
         if (type != BlockDensityAnomaly.CoreType.WHITE && this.gravity >= 0.0F) {
            if (!level.isClientSide()) {
               level.setBlock(pos, this.getBlockState().setValue(BlockDensityAnomaly.CORE, BlockDensityAnomaly.CoreType.WHITE), 3);
               type = this.getCoreType();
               level.playSound(
                  null,
                  center.x,
                  center.y,
                  center.z,
                  SoundEvents.GENERIC_EXTINGUISH_FIRE,
                  SoundSource.BLOCKS,
                  1.0F,
                  0.8F + (level.random.nextFloat() - level.random.nextFloat()) * 0.4F
               );
            }

            if (level.isClientSide()) {
               double spread = 1.5;

               for (int i = 0; i < 100; i++) {
                  SHParticleType.SUBATOMIC_CHARGE.spawn(
                     pos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * spread,
                     pos.getY() + 0.5 + (level.random.nextDouble() - 0.5) * spread,
                     pos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * spread,
                     0.0,
                     0.0,
                     0.0
                  );
               }
            }
         } else if (this.gravity >= 2.0F) {
            if (!level.isClientSide()) {
               level.setBlock(pos, this.getBlockState().setValue(BlockDensityAnomaly.CORE, BlockDensityAnomaly.CoreType.BLACK), 3);
               this.setGravity(2.0F);
               type = this.getCoreType();
               level.explode(null, center.x, center.y, center.z, this.radius, Level.ExplosionInteraction.BLOCK);

               for (int i = 0; i < this.getSizeInventory(); i++) {
                  this.setItem(i, ItemStack.EMPTY);
               }

               if (this.lastInteraction != null && level instanceof ServerLevel serverLevel) {
                  for (ServerPlayer player : serverLevel.players()) {
                     if (player.getName().getString().equals(this.lastInteraction)) {
                        SHAchievements.BLACK_HOLE.award(player);
                        break;
                     }
                  }
               }
            }
         }
      }

      if (this.radius > 0) {
         if (type != BlockDensityAnomaly.CoreType.BLACK) {
            boolean flag = false;

            for (Direction dir : Direction.values()) {
               ItemStack stack = this.getItemStack(dir.ordinal());
               if (!stack.isEmpty() && stack.getItem() instanceof ItemSubatomicBattery && ItemSubatomicBattery.getCharge(stack) < 1.0F) {
                  flag = true;
                  if (!level.isClientSide()) {
                     stack.setDamageValue(stack.getDamageValue() + 1);
                     this.gravity += 0.01F;
                  } else {
                     double x = pos.getX() + 0.5 + dir.getStepX() * 0.5;
                     double y = pos.getY() + 0.5 + dir.getStepY() * 0.5;
                     double z = pos.getZ() + 0.5 + dir.getStepZ() * 0.5;
                     double spread = this.radius * this.gravity;
                     double motion = 0.25 * this.gravity;
                     int i = Mth.floor(Math.abs(this.gravity) * this.radius) / 2;

                     for (int j = 0; j < i; j++) {
                        double x1 = x + (level.random.nextDouble() - 0.5) * spread;
                        double y1 = y + (level.random.nextDouble() - 0.5) * spread;
                        double z1 = z + (level.random.nextDouble() - 0.5) * spread;
                        Vec3 mot = new Vec3(x1 - x, y1 - y, z1 - z).normalize();
                        SHParticleType.SUBATOMIC_CHARGE.spawn(x1, y1, z1, -mot.x * motion, -mot.y * motion, -mot.z * motion);
                     }
                  }
               }
            }

            if (flag && this.draining < 1.0F) {
               this.draining += 0.05F;
            } else if (!flag && this.draining > 0.0F) {
               this.draining -= 0.1F;
            }

            this.draining = Mth.clamp(this.draining, 0.0F, 1.0F);
            if (flag) {
               if (this.draining == 1.0F && this.prevDraining < 1.0F && level.isClientSide()) {
                  level.playSound(null, center.x, center.y, center.z, SHSounds.ITEM_BATTERY_ABSORB.getEvent(), SoundSource.BLOCKS, 1.0F, 1.0F);
               } else if (this.draining > 0.0F && this.prevDraining == 0.0F && !level.isClientSide()) {
                  level.playSound(null, pos, SHSounds.ITEM_BATTERY_ON.getEvent(), SoundSource.BLOCKS, 1.0F, 1.0F);
               }

               this.markBlockForUpdate();
            }
         }

         if (this.gravity > 0.0F && type == BlockDensityAnomaly.CoreType.BLACK) {
            if (this.blocks == null || level.getGameTime() % 20L == 1L) {
               this.blocks = new ArrayList<>();
               int size = this.radius + 1;

               for (int i = -size; i <= size; i++) {
                  for (int j = -size; j <= size; j++) {
                     for (int k = -size; k <= size; k++) {
                        double layer = Math.sqrt(i * i + j * j + k * k);
                        if (layer < size) {
                           BlockPos bp = new BlockPos(pos.getX() + i, pos.getY() + j, pos.getZ() + k);
                           BlockState blockState = level.getBlockState(bp);
                           Block block = blockState.getBlock();
                           if (block != Blocks.AIR && (blockState.getDestroySpeed(level, bp) >= 0.0F || block instanceof LiquidBlock)) {
                              this.blocks.add(new DimensionalCoords(bp.getX(), bp.getY(), bp.getZ(), 0));
                           }
                        }
                     }
                  }
               }

               this.blocks.sort(Comparator.comparingDouble(t -> new Vec3(t.x + 0.5, t.y + 0.5, t.z + 0.5).distanceTo(center)));
            }

            if (!level.isClientSide() && this.blocks != null && !this.blocks.isEmpty()) {
               DimensionalCoords coords = this.blocks.get(0);
               int count = Mth.floor(Math.pow(new Vec3(coords.x + 0.5, coords.y + 0.5, coords.z + 0.5).distanceTo(center), 3.0) * this.radius / 10.0);
               int entityCount = 0;
               if (level instanceof ServerLevel serverLevel) {
                  for (Entity e : serverLevel.getEntities().getAll()) {
                     entityCount++;
                  }
               }

               for (int i = 0; i < count && !this.blocks.isEmpty() && entityCount < 1000; i++) {
                  coords = this.blocks.get(0);
                  BlockPos bp = new BlockPos(coords.x, coords.y, coords.z);
                  FallingBlockEntity entity = FallingBlockEntity.fall(level, bp, level.getBlockState(bp));
                  double d = 12.5 * entity.position().distanceTo(center) / this.gravity;
                  Vec3 motion = entity.getDeltaMovement();
                  Vec3 offset = entity.position().subtract(center);
                  entity.setDeltaMovement(motion.x - offset.x / d, motion.y - offset.y / d + 0.5, motion.z - offset.z / d);
                  entity.time = -100;
                  entity.dropItem = false;
                  level.addFreshEntity(entity);
                  entityCount++;
                  level.setBlock(bp, Blocks.AIR.defaultBlockState(), 3);
                  this.blocks.remove(coords);
               }
            }
         }
      }

      for (Entity entity : list) {
         double dist = entity.position().distanceTo(center);
         if (dist < r) {
            double d = 12.5 * dist / this.gravity;
            Vec3 motion = entity.getDeltaMovement();
            Vec3 offset = entity.position().subtract(center);
            entity.setDeltaMovement(motion.x - offset.x / d, motion.y - offset.y / d, motion.z - offset.z / d);
         }

         if (dist <= Math.min(this.radius / 5, 1) && entity instanceof FallingBlockEntity) {
            entity.discard();
         }
      }
   }

   // fiel: getEffectiveBounds original
   public AABB getEffectiveBounds() {
      return new AABB(this.worldPosition).inflate(this.radius, this.radius, this.radius);
   }

   public void setRange(int range) {
      this.radius = range;
      this.markBlockForUpdate();
   }

   public void setGravity(float gravity) {
      this.gravity = gravity;
      this.markBlockForUpdate();
   }

   // fiel: markBlockForUpdate da TileEntityContainer original — setChanged + pacote de update aos clientes
   public void markBlockForUpdate() {
      this.setChanged();
      if (this.level != null && !this.level.isClientSide()) {
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      }
   }

   @Override
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
      super.loadAdditional(nbt, registries);
      this.radius = nbt.getByte("Range");
      this.gravity = nbt.contains("Gravity", 99) ? nbt.getFloat("Gravity") : 1.0F;
      this.draining = nbt.getFloat("Draining");
      if (nbt.contains("LastInteraction", 8)) {
         this.lastInteraction = nbt.getString("LastInteraction");
      }
   }

   @Override
   protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
      super.saveAdditional(nbt, registries);
      nbt.putByte("Range", (byte)this.radius);
      nbt.putFloat("Gravity", this.gravity);
      nbt.putFloat("Draining", this.draining);
      if (this.lastInteraction != null) {
         nbt.putString("LastInteraction", this.lastInteraction);
      }
   }

   // NOTA (1.21.1): getRenderBoundingBox (getRenderBoundingBox original, inflate 1.0625) removido do BlockEntity — culling pelo shape do bloco (precedente TileEntityDisplayStand)
   // NOTA (1.21.1): func_145825_b (getInventoryName "Particle Core") — Container/BlockEntity 1.21.1 não expõe getName() sobrescrevível; omitido

   // fiel: func_94128_d (getAccessibleSlotsSide) original
   @Override
   public int[] getSlotsForFace(Direction side) {
      return new int[]{side.ordinal()};
   }

   // fiel: func_102007_a (canInsertItem) original — só bateria em núcleo colidível não-positivo
   @Override
   public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
      BlockDensityAnomaly.CoreType type = this.getCoreType();
      return type != BlockDensityAnomaly.CoreType.POSITIVE && type.isCollidable && stack.getItem() instanceof ItemSubatomicBattery;
   }

   // fiel: func_102008_b (canExtractItem) original
   @Override
   public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
      return true;
   }
}
