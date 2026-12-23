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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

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
   private AxisAlignedBB bounds;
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

   public ShieldBarrier(NBTTagCompound nbt) {
      this.pos = Vec3.func_72443_a(nbt.func_74760_g("x"), nbt.func_74760_g("y"), nbt.func_74760_g("z"));
      this.facing = ForgeDirection.getOrientation(nbt.func_74771_c("Facing"));
      this.index = nbt.func_74765_d("Index") & '\uffff';
      this.maxHealth = nbt.func_74765_d("MaxHealth") & '\uffff';
      this.health = nbt.func_74765_d("Health") & '\uffff';
      this.maxWidth = nbt.func_74760_g("MaxWidth");
      this.maxHeight = nbt.func_74760_g("MaxHeight");
      if (nbt.func_150297_b("Team", 99)) {
         this.team = ScoreTeam.fromBias(nbt.func_74771_c("Team"));
      } else {
         this.team = null;
      }
   }

   public ShieldBarrier(ByteBuf buf) {
      this.pos = Vec3.func_72443_a(buf.readFloat(), buf.readFloat(), buf.readFloat());
      this.facing = ForgeDirection.getOrientation(buf.readUnsignedByte());
      this.team = ScoreTeam.fromBias(buf.readByte());
      this.index = buf.readUnsignedShort();
      this.health = buf.readUnsignedShort();
      this.maxHealth = buf.readUnsignedShort();
      this.maxWidth = buf.readFloat();
      this.maxHeight = buf.readFloat();
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      nbt.func_74776_a("x", (float)this.pos.field_72450_a);
      nbt.func_74776_a("y", (float)this.pos.field_72448_b);
      nbt.func_74776_a("z", (float)this.pos.field_72449_c);
      nbt.func_74774_a("Facing", (byte)this.facing.ordinal());
      nbt.func_74777_a("Index", (short)this.index);
      nbt.func_74777_a("Health", (short)this.health);
      nbt.func_74777_a("MaxHealth", (short)this.maxHealth);
      nbt.func_74776_a("MaxWidth", this.maxWidth);
      nbt.func_74776_a("MaxHeight", this.maxHeight);
      nbt.func_74774_a("Team", (byte)(this.team != null ? this.team.getBias() : 0));
      return nbt;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeFloat((float)this.pos.field_72450_a);
      buf.writeFloat((float)this.pos.field_72448_b);
      buf.writeFloat((float)this.pos.field_72449_c);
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

   public boolean tick(World world) {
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

      if (this.needsInit && world.field_72995_K && FTMapData.get(world).getConfig() != null) {
         this.needsInit = false;
      }

      if (this.bounds == null) {
         this.calculateBounds(world);
      }

      if (world.field_72995_K) {
         this.getRenderer().update(this);
      } else if (!this.destroyed && this.health <= 0) {
         this.destroyed = true;
         FTNetworkManager.wrapper.sendToDimension(new MessageShieldBarrier.Destroy(this.index), world.field_73011_w.field_76574_g);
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
      return this.bounds == null ? 0.0F : (float)(this.bounds.field_72337_e - this.bounds.field_72338_b);
   }

   public float getWidth() {
      return this.bounds == null
         ? 0.0F
         : (float)(this.facing.offsetZ != 0 ? this.bounds.field_72336_d - this.bounds.field_72340_a : this.bounds.field_72334_f - this.bounds.field_72339_c);
   }

   public int getColor(World world) {
      return this.team != null ? this.team.getTeam(world).map(FTTeam::getGameColor).orElse(16777215) : 16777215;
   }

   public int getUIColor(World world) {
      return this.team != null ? this.team.getTeam(world).map(FTTeam::getUIColor).orElse(16777215) : 16777215;
   }

   private void calculateBounds(World world) {
      this.bounds = AxisAlignedBB.func_72330_a(
         this.pos.field_72450_a, this.pos.field_72448_b, this.pos.field_72449_c, this.pos.field_72450_a, this.pos.field_72448_b, this.pos.field_72449_c
      );
      MovingObjectPosition mop = Raytrace.rayTraceBlocks(world, this.pos, this.pos.func_72441_c(0.0, this.maxHeight, 0.0), 0);
      if (mop != null) {
         this.bounds.field_72337_e = this.bounds.field_72337_e + (Double)mop.hitInfo;
      } else {
         this.bounds.field_72337_e = this.bounds.field_72337_e + this.maxHeight;
      }

      double w = this.maxWidth / 2.0F;

      for (int i = 0; i < 2 && w > 0.0; i++) {
         this.bounds.field_72340_a = this.bounds.field_72340_a - Math.abs(this.facing.offsetZ) * w;
         this.bounds.field_72339_c = this.bounds.field_72339_c - Math.abs(this.facing.offsetX) * w;

         for (AxisAlignedBB other : world.func_147461_a(this.bounds)) {
            if (this.facing.offsetZ != 0 && other.field_72336_d > this.bounds.field_72340_a) {
               this.bounds.field_72340_a = other.field_72336_d;
            }

            if (this.facing.offsetX != 0 && other.field_72334_f > this.bounds.field_72339_c) {
               this.bounds.field_72339_c = other.field_72334_f;
            }
         }

         if (i > 0) {
            break;
         }

         w = this.maxWidth
            - (this.facing.offsetZ != 0 ? this.bounds.field_72336_d - this.bounds.field_72340_a : this.bounds.field_72334_f - this.bounds.field_72339_c);
         this.bounds.field_72336_d = this.bounds.field_72336_d + Math.abs(this.facing.offsetZ) * w;
         this.bounds.field_72334_f = this.bounds.field_72334_f + Math.abs(this.facing.offsetX) * w;

         for (AxisAlignedBB other : world.func_147461_a(this.bounds)) {
            if (this.facing.offsetZ != 0 && other.field_72340_a < this.bounds.field_72336_d) {
               this.bounds.field_72336_d = other.field_72340_a;
            }

            if (this.facing.offsetX != 0 && other.field_72339_c < this.bounds.field_72334_f) {
               this.bounds.field_72334_f = other.field_72339_c;
            }
         }

         w = this.maxWidth
            - (this.facing.offsetZ != 0 ? this.bounds.field_72336_d - this.bounds.field_72340_a : this.bounds.field_72334_f - this.bounds.field_72339_c);
      }

      this.bounds = this.bounds.func_72321_a(-this.facing.offsetX * 0.2F, 0.0, -this.facing.offsetZ * 0.2F);
      if (this.facing.offsetZ != 0) {
         this.pos.field_72450_a = (this.bounds.field_72336_d + this.bounds.field_72340_a) / 2.0;
      }

      if (this.facing.offsetX != 0) {
         this.pos.field_72449_c = (this.bounds.field_72334_f + this.bounds.field_72339_c) / 2.0;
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
   public AxisAlignedBB getBounds() {
      return this.bounds != null && !this.destroyed ? this.bounds : AxisAlignedBB.func_72330_a(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
   }

   public AxisAlignedBB getRenderBounds() {
      return this.bounds == null
         ? AxisAlignedBB.func_72330_a(0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
         : this.bounds
            .func_72314_b(
               this.bounds.field_72336_d - this.bounds.field_72340_a,
               this.bounds.field_72337_e - this.bounds.field_72338_b,
               this.bounds.field_72334_f - this.bounds.field_72339_c
            );
   }

   @Override
   public boolean canPierce(Projectile projectile) {
      return false;
   }

   public double getDistanceSqToEntity(Entity entity) {
      return this.pos.func_72445_d(entity.field_70165_t, entity.field_70163_u, entity.field_70161_v);
   }

   public void damage(Entity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon, int damage) {
      if (!attacker.field_70170_p.field_72995_K && this.timer > 0.5F) {
         int i = MathHelper.func_76125_a(Math.min(this.health, this.maxHealth) - damage, 0, this.maxHealth);
         if (this.health != i) {
            this.health = i;
            FTNetworkManager.wrapper.sendToDimension(new MessageShieldBarrier.SyncHealth(this.index, this.health), attacker.field_71093_bK);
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
