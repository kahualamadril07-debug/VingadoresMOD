package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.FiskTagHealthProvider;
import com.fiskmods.fisktag.client.gui.HealthBarRenderer;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageShieldBarrier;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.common.projectile.CollisionObject;
import com.fiskmods.heroes.common.projectile.Projectile;
import com.fiskmods.heroes.util.Raytrace;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de ShieldBarrier (fisktag 1.7.10): barreira de escudo colidivel por projéteis.
 *  NOTA (1.21.1): Vec3/AABB modernos sao imutaveis — pos perde o final (o original mutava
 *  pos.x/z ao recentrar) e calculateBounds acumula min/max em variaveis locais antes de
 *  montar o AABB final. ForgeDirection vira Direction (mesmos ordinais 0-5; UNKNOWN nao
 *  existe no moderno — fallback DOWN). getCollisionBoxes de 1.7 vira iteracao das formas
 *  de colisao dos blocos no AABB (sem a mescla de caixas adjacentes do original — os
 *  extremos usados no clamp sao os mesmos). */
public class ShieldBarrier implements CollisionObject, FiskTagHealthProvider {
   public static final float THICKNESS = 0.2F;
   public static final int TICKS_OPEN = 18;
   public static final int TICKS_CLOSE = 6;
   public static final int TICKS_FLASH = 6;
   public static final int TICKS_HEALTH_SHOW = 60;
   public static final int TICKS_HEALTH_FADEOUT = 10;
   public Vec3 pos;
   public final Direction facing;
   public final ScoreTeam team;
   public final int index;
   public final float maxWidth;
   public final float maxHeight;
   private final int maxHealth;
   private int health;
   private boolean destroyed;
   public float timer;
   public float prevTimer;
   public int healthDisplayTicks = 56;
   public int damageFlash;
   private AABB bounds;
   private float width;
   private boolean needsInit;
   @OnlyIn(Dist.CLIENT)
   private HealthBarRenderer renderer;

   public ShieldBarrier(Vec3 pos, Direction facing, ScoreTeam team, int index, int maxHealth, float maxWidth, float maxHeight) {
      this.pos = pos;
      this.facing = facing;
      this.team = team;
      this.index = index;
      this.maxHealth = this.health = maxHealth;
      this.maxWidth = maxWidth;
      this.maxHeight = maxHeight;
   }

   public ShieldBarrier(CompoundTag nbt) {
      this.pos = new Vec3(nbt.getFloat("x"), nbt.getFloat("y"), nbt.getFloat("z"));
      this.facing = directionByOrdinal(nbt.getByte("Facing"));
      this.index = nbt.getShort("Index") & 0xFFFF;
      this.maxHealth = nbt.getShort("MaxHealth") & 0xFFFF;
      this.health = nbt.getShort("Health") & 0xFFFF;
      this.maxWidth = nbt.getFloat("MaxWidth");
      this.maxHeight = nbt.getFloat("MaxHeight");
      if (nbt.contains("Team")) {
         this.team = ScoreTeam.fromBias(nbt.getByte("Team"));
      } else {
         this.team = null;
      }
   }

   public ShieldBarrier(ByteBuf buf) {
      this.pos = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
      this.facing = directionByOrdinal(buf.readUnsignedByte());
      this.team = ScoreTeam.fromBias(buf.readByte());
      this.index = buf.readUnsignedShort();
      this.health = buf.readUnsignedShort();
      this.maxHealth = buf.readUnsignedShort();
      this.maxWidth = buf.readFloat();
      this.maxHeight = buf.readFloat();
   }

   // NOTA (1.21.1): ForgeDirection.getOrientation(ordinal) — Direction moderno nao tem UNKNOWN(6)
   private static Direction directionByOrdinal(int ordinal) {
      return ordinal >= 0 && ordinal < 6 ? Direction.values()[ordinal] : Direction.DOWN;
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.putFloat("x", (float)this.pos.x);
      nbt.putFloat("y", (float)this.pos.y);
      nbt.putFloat("z", (float)this.pos.z);
      nbt.putByte("Facing", (byte)this.facing.ordinal());
      nbt.putShort("Index", (short)this.index);
      nbt.putShort("Health", (short)this.health);
      nbt.putShort("MaxHealth", (short)this.maxHealth);
      nbt.putFloat("MaxWidth", this.maxWidth);
      nbt.putFloat("MaxHeight", this.maxHeight);
      nbt.putByte("Team", (byte)(this.team != null ? this.team.getBias() : 0));
      return nbt;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeFloat((float)this.pos.x);
      buf.writeFloat((float)this.pos.y);
      buf.writeFloat((float)this.pos.z);
      buf.writeByte(this.facing.ordinal());
      buf.writeByte(this.team != null ? this.team.getBias() : 0);
      buf.writeShort(this.index);
      buf.writeShort(this.health);
      buf.writeShort(this.maxHealth);
      buf.writeFloat(this.maxWidth);
      buf.writeFloat(this.maxHeight);
   }

   public void destroy() {
      this.destroyed = true;
   }

   public boolean isDestroyed() {
      return this.destroyed;
   }

   public boolean tick(Level world) {
      this.prevTimer = this.timer;
      if (this.destroyed && this.timer > 0.0F) {
         this.timer -= 0.16666667F;
      } else if (!this.destroyed && this.timer < 1.0F) {
         this.timer += 0.055555556F;
      }

      if (this.healthDisplayTicks > 0) {
         this.healthDisplayTicks--;
      }

      if (this.damageFlash > 0) {
         this.damageFlash--;
      }

      if (this.needsInit && world.isClientSide() && FTMapData.get(world).config().isPresent()) {
         this.needsInit = false;
      }

      if (this.bounds == null) {
         this.calculateBounds(world);
      }

      if (world.isClientSide()) {
         this.getRenderer().update(this);
      } else if (!this.destroyed && this.health <= 0) {
         this.destroyed = true;
         FTNetworkManager.wrapper.sendToDimension(new MessageShieldBarrier.Destroy(this.index), world.dimension());
      }

      return this.destroyed && this.timer <= 0.0F;
   }

   public void updateHealth(int newHealth) {
      if (this.health > newHealth) {
         this.damageFlash = 6;
         this.healthDisplayTicks = this.healthDisplayTicks > 0 ? 56 : 60;
      }

      this.health = newHealth;
   }

   public float getHeight() {
      return this.bounds == null ? 0.0F : (float)(this.bounds.maxY - this.bounds.minY);
   }

   public float getWidth() {
      return this.bounds == null
         ? 0.0F
         : (float)(this.facing.getStepZ() != 0 ? this.bounds.maxX - this.bounds.minX : this.bounds.maxZ - this.bounds.minZ);
   }

   public int getColor(Level world) {
      return this.team != null ? this.team.getTeam(world).map(FTTeam::getGameColor).orElse(16777215) : 16777215;
   }

   public int getUIColor(Level world) {
      return this.team != null ? this.team.getTeam(world).map(FTTeam::getUIColor).orElse(16777215) : 16777215;
   }

   // equivalente moderno de World.getCollisionBoxes(AABB) de 1.7: formas de colisao dos blocos que intersectam o AABB
   private static List<AABB> collisionBoxes(Level world, AABB query) {
      List<AABB> boxes = new ArrayList<>();

      for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(query.minX, query.minY, query.minZ), BlockPos.containing(query.maxX, query.maxY, query.maxZ))) {
         BlockState state = world.getBlockState(pos);
         VoxelShape shape = state.getCollisionShape(world, pos, CollisionContext.empty());
         if (!shape.isEmpty()) {
            AABB box = shape.bounds().move(pos.getX(), pos.getY(), pos.getZ());
            if (box.intersects(query)) {
               boxes.add(box);
            }
         }
      }

      return boxes;
   }

   private void calculateBounds(Level world) {
      double minX = this.pos.x;
      double minY = this.pos.y;
      double minZ = this.pos.z;
      double maxX = this.pos.x;
      double maxY = this.pos.y;
      double maxZ = this.pos.z;
      HitResult mop = Raytrace.rayTraceBlocks(world, this.pos, this.pos.add(0.0, this.maxHeight, 0.0), 0);
      if (mop != null) {
         // fiel: hitInfo do original = distancia da origem ao hit (Raytrace.rayTraceBlocks)
         maxY = maxY + this.pos.distanceTo(mop.getLocation());
      } else {
         maxY = maxY + this.maxHeight;
      }

      double w = this.maxWidth / 2.0F;

      for (int i = 0; i < 2 && w > 0.0; i++) {
         minX = minX - Math.abs(this.facing.getStepZ()) * w;
         minZ = minZ - Math.abs(this.facing.getStepX()) * w;

         for (AABB other : collisionBoxes(world, new AABB(minX, minY, minZ, maxX, maxY, maxZ))) {
            if (this.facing.getStepZ() != 0 && other.maxX > minX) {
               minX = other.maxX;
            }

            if (this.facing.getStepX() != 0 && other.maxZ > minZ) {
               minZ = other.maxZ;
            }
         }

         if (i > 0) {
            break;
         }

         w = this.maxWidth
            - (this.facing.getStepZ() != 0 ? maxX - minX : maxZ - minZ);
         maxX = maxX + Math.abs(this.facing.getStepZ()) * w;
         maxZ = maxZ + Math.abs(this.facing.getStepX()) * w;

         for (AABB other : collisionBoxes(world, new AABB(minX, minY, minZ, maxX, maxY, maxZ))) {
            if (this.facing.getStepZ() != 0 && other.minX < maxX) {
               maxX = other.minX;
            }

            if (this.facing.getStepX() != 0 && other.minZ < maxZ) {
               maxZ = other.minZ;
            }
         }

         w = this.maxWidth
            - (this.facing.getStepZ() != 0 ? maxX - minX : maxZ - minZ);
      }

      minX = minX - this.facing.getStepX() * 0.2F;
      maxX = maxX - this.facing.getStepX() * 0.2F;
      minZ = minZ - this.facing.getStepZ() * 0.2F;
      maxZ = maxZ - this.facing.getStepZ() * 0.2F;
      this.bounds = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
      if (this.facing.getStepZ() != 0) {
         this.pos = new Vec3((this.bounds.maxX + this.bounds.minX) / 2.0, this.pos.y, this.pos.z);
      }

      if (this.facing.getStepX() != 0) {
         this.pos = new Vec3(this.pos.x, this.pos.y, (this.bounds.maxZ + this.bounds.minZ) / 2.0);
      }
   }

   @Override
   public int getHealth() {
      return this.health;
   }

   @Override
   public int getMaxHealth() {
      return this.maxHealth;
   }

   @Override
   public int getArmor() {
      return 0;
   }

   @Override
   public int getMaxArmor() {
      return 0;
   }

   @Override
   public AABB getBounds() {
      return this.bounds != null && !this.destroyed ? this.bounds : new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
   }

   public AABB getRenderBounds() {
      if (this.bounds == null) {
         return new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
      }

      double dx = this.bounds.maxX - this.bounds.minX;
      double dy = this.bounds.maxY - this.bounds.minY;
      double dz = this.bounds.maxZ - this.bounds.minZ;
      // fiel: AxisAlignedBB.expand de 1.7 (cresce dos dois lados)
      return new AABB(this.bounds.minX - dx, this.bounds.minY - dy, this.bounds.minZ - dz, this.bounds.maxX + dx, this.bounds.maxY + dy, this.bounds.maxZ + dz);
   }

   @Override
   public boolean canPierce(Projectile projectile) {
      return false;
   }

   public double getDistanceSqToEntity(Entity entity) {
      return this.pos.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
   }

   public void damage(Entity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon, int damage) {
      if (!attacker.level().isClientSide() && this.timer > 0.5F) {
         int i = Mth.clamp(Math.min(this.health, this.maxHealth) - damage, 0, this.maxHealth);
         if (this.health != i) {
            this.health = i;
            FTNetworkManager.wrapper.sendToDimension(new MessageShieldBarrier.SyncHealth(this.index, this.health), attacker.level().dimension());
         }
      }
   }

   public void initClient() {
      this.needsInit = true;
   }

   @OnlyIn(Dist.CLIENT)
   public HealthBarRenderer getRenderer() {
      if (this.renderer == null) {
         this.renderer = new HealthBarRenderer();
      }

      return this.renderer;
   }
}
