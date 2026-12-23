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
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class ShieldBarrier implements CollisionObject, FiskTagHealthProvider {
   public static final float THICKNESS = 0.2F;
   public static final int TICKS_OPEN = 18;
   public static final int TICKS_CLOSE = 6;
   public static final int TICKS_FLASH = 6;
   public static final int TICKS_HEALTH_SHOW = 60;
   public static final int TICKS_HEALTH_FADEOUT = 10;
   public final Vec3 pos;
   public final ForgeDirection facing;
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
   @SideOnly(Side.CLIENT)
   private HealthBarRenderer renderer;

   public ShieldBarrier(Vec3 pos, ForgeDirection facing, ScoreTeam team, int index, int maxHealth, float maxWidth, float maxHeight) {
      this.pos = pos;
      this.facing = facing;
      this.team = team;
      this.index = index;
      this.maxHealth = this.health = maxHealth;
      this.maxWidth = maxWidth;
      this.maxHeight = maxHeight;
   }

   public ShieldBarrier(CompoundTag nbt) {
      this.pos = Vec3.createVectorHelper(nbt.getFloat("x"), nbt.getFloat("y"), nbt.getFloat("z"));
      this.facing = ForgeDirection.getOrientation(nbt.getByte("Facing"));
      this.index = nbt.getShort("Index") & '\uffff';
      this.maxHealth = nbt.getShort("MaxHealth") & '\uffff';
      this.health = nbt.getShort("Health") & '\uffff';
      this.maxWidth = nbt.getFloat("MaxWidth");
      this.maxHeight = nbt.getFloat("MaxHeight");
      if (nbt.hasKey("Team", 99)) {
         this.team = ScoreTeam.fromBias(nbt.getByte("Team"));
      } else {
         this.team = null;
      }
   }

   public ShieldBarrier(ByteBuf buf) {
      this.pos = Vec3.createVectorHelper(buf.readFloat(), buf.readFloat(), buf.readFloat());
      this.facing = ForgeDirection.getOrientation(buf.readUnsignedByte());
      this.team = ScoreTeam.fromBias(buf.readByte());
      this.index = buf.readUnsignedShort();
      this.health = buf.readUnsignedShort();
      this.maxHealth = buf.readUnsignedShort();
      this.maxWidth = buf.readFloat();
      this.maxHeight = buf.readFloat();
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.setFloat("x", (float)this.pos.xCoord);
      nbt.setFloat("y", (float)this.pos.yCoord);
      nbt.setFloat("z", (float)this.pos.zCoord);
      nbt.setByte("Facing", (byte)this.facing.ordinal());
      nbt.setShort("Index", (short)this.index);
      nbt.setShort("Health", (short)this.health);
      nbt.setShort("MaxHealth", (short)this.maxHealth);
      nbt.setFloat("MaxWidth", this.maxWidth);
      nbt.setFloat("MaxHeight", this.maxHeight);
      nbt.setByte("Team", (byte)(this.team != null ? this.team.getBias() : 0));
      return nbt;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeFloat((float)this.pos.xCoord);
      buf.writeFloat((float)this.pos.yCoord);
      buf.writeFloat((float)this.pos.zCoord);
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

      if (this.needsInit && world.isRemote && FTMapData.get(world).getConfig() != null) {
         this.needsInit = false;
      }

      if (this.bounds == null) {
         this.calculateBounds(world);
      }

      if (world.isRemote) {
         this.getRenderer().update(this);
      } else if (!this.destroyed && this.health <= 0) {
         this.destroyed = true;
         FTNetworkManager.wrapper.sendToDimension(new MessageShieldBarrier.Destroy(this.index), world.provider.dimensionId);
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
         : (float)(this.facing.offsetZ != 0 ? this.bounds.maxX - this.bounds.minX : this.bounds.maxZ - this.bounds.minZ);
   }

   public int getColor(Level world) {
      return this.team != null ? this.team.getTeam(world).map(FTTeam::getGameColor).orElse(16777215) : 16777215;
   }

   public int getUIColor(Level world) {
      return this.team != null ? this.team.getTeam(world).map(FTTeam::getUIColor).orElse(16777215) : 16777215;
   }

   private void calculateBounds(Level world) {
      this.bounds = AABB.getBoundingBox(
         this.pos.xCoord, this.pos.yCoord, this.pos.zCoord, this.pos.xCoord, this.pos.yCoord, this.pos.zCoord
      );
      MovingObjectPosition mop = Raytrace.rayTraceBlocks(world, this.pos, this.pos.addVector(0.0, this.maxHeight, 0.0), 0);
      if (mop != null) {
         this.bounds.maxY = this.bounds.maxY + (Double)mop.hitInfo;
      } else {
         this.bounds.maxY = this.bounds.maxY + this.maxHeight;
      }

      double w = this.maxWidth / 2.0F;

      for (int i = 0; i < 2 && w > 0.0; i++) {
         this.bounds.minX = this.bounds.minX - Math.abs(this.facing.offsetZ) * w;
         this.bounds.minZ = this.bounds.minZ - Math.abs(this.facing.offsetX) * w;

         for (AABB other : world.func_147461_a(this.bounds)) {
            if (this.facing.offsetZ != 0 && other.maxX > this.bounds.minX) {
               this.bounds.minX = other.maxX;
            }

            if (this.facing.offsetX != 0 && other.maxZ > this.bounds.minZ) {
               this.bounds.minZ = other.maxZ;
            }
         }

         if (i > 0) {
            break;
         }

         w = this.maxWidth
            - (this.facing.offsetZ != 0 ? this.bounds.maxX - this.bounds.minX : this.bounds.maxZ - this.bounds.minZ);
         this.bounds.maxX = this.bounds.maxX + Math.abs(this.facing.offsetZ) * w;
         this.bounds.maxZ = this.bounds.maxZ + Math.abs(this.facing.offsetX) * w;

         for (AABB other : world.func_147461_a(this.bounds)) {
            if (this.facing.offsetZ != 0 && other.minX < this.bounds.maxX) {
               this.bounds.maxX = other.minX;
            }

            if (this.facing.offsetX != 0 && other.minZ < this.bounds.maxZ) {
               this.bounds.maxZ = other.minZ;
            }
         }

         w = this.maxWidth
            - (this.facing.offsetZ != 0 ? this.bounds.maxX - this.bounds.minX : this.bounds.maxZ - this.bounds.minZ);
      }

      this.bounds = this.bounds.addCoord(-this.facing.offsetX * 0.2F, 0.0, -this.facing.offsetZ * 0.2F);
      if (this.facing.offsetZ != 0) {
         this.pos.xCoord = (this.bounds.maxX + this.bounds.minX) / 2.0;
      }

      if (this.facing.offsetX != 0) {
         this.pos.zCoord = (this.bounds.maxZ + this.bounds.minZ) / 2.0;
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
      return this.bounds != null && !this.destroyed ? this.bounds : AABB.getBoundingBox(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
   }

   public AABB getRenderBounds() {
      return this.bounds == null
         ? AABB.getBoundingBox(0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
         : this.bounds
            .expand(
               this.bounds.maxX - this.bounds.minX,
               this.bounds.maxY - this.bounds.minY,
               this.bounds.maxZ - this.bounds.minZ
            );
   }

   @Override
   public boolean canPierce(Projectile projectile) {
      return false;
   }

   public double getDistanceSqToEntity(Entity entity) {
      return this.pos.squareDistanceTo(entity.posX, entity.posY, entity.posZ);
   }

   public void damage(Entity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon, int damage) {
      if (!attacker.worldObj.isRemote && this.timer > 0.5F) {
         int i = Mth.clamp_int(Math.min(this.health, this.maxHealth) - damage, 0, this.maxHealth);
         if (this.health != i) {
            this.health = i;
            FTNetworkManager.wrapper.sendToDimension(new MessageShieldBarrier.SyncHealth(this.index, this.health), attacker.dimension);
         }
      }
   }

   public void initClient() {
      this.needsInit = true;
   }

   @SideOnly(Side.CLIENT)
   public HealthBarRenderer getRenderer() {
      if (this.renderer == null) {
         this.renderer = new HealthBarRenderer();
      }

      return this.renderer;
   }
}
