package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.asm.ASMHooksClient;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.data.world.ShadowDome;
import com.fiskmods.heroes.common.event.ClientEventHandler;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskMath;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

public class EntityShadowDome extends Entity implements IEntityAdditionalSpawnData {
   private EntityLivingBase casterEntity;
   public ModifierEntry modifierEntry;
   private ShadowDome dome;
   private float prevCastTimer;
   private float radius;
   private int duration;

   public EntityShadowDome(World world) {
      super(world);
      this.field_70145_X = true;
      this.field_70155_l = 64.0;
      this.field_70158_ak = true;
      this.field_70156_m = false;
      this.func_70105_a(1.0F, 1.0F);
   }

   public EntityShadowDome(World world, EntityLivingBase entity, ModifierEntry entry) {
      this(world);
      this.setCaster(entity.func_110124_au().toString());
      this.modifierEntry = entry;
      this.radius = entry.get(PowerProperty.RADIUS);
      this.duration = entry.get(PowerProperty.DURATION);
      this.func_70012_b(entity.field_70165_t, entity.field_70121_D.field_72338_b, entity.field_70161_v, entity.field_70177_z, entity.field_70125_A);
   }

   @SideOnly(Side.CLIENT)
   public float func_70053_R() {
      return 0.0F;
   }

   public boolean func_70027_ad() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public boolean func_70112_a(double distSq) {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public int func_70070_b(float partialTicks) {
      int x = MathHelper.func_76128_c(this.field_70165_t);
      int z = MathHelper.func_76128_c(this.field_70161_v);
      if (this.field_70170_p.func_72899_e(x, 0, z)) {
         ASMHooksClient.preserveLightValues = true;
         int y = MathHelper.func_76128_c(this.field_70121_D.field_72338_b);
         int i = this.field_70170_p.func_72925_a(EnumSkyBlock.Sky, x, y, z);
         ASMHooksClient.preserveLightValues = false;
         return MathHelper.func_76123_f(FiskMath.lerp(i, Math.min(i, 2), Math.min(this.getCastTimer(partialTicks) * 2.0F, 1.0F))) << 20;
      } else {
         return 0;
      }
   }

   public float func_70013_c(float partialTicks) {
      float f = super.func_70013_c(partialTicks);
      return FiskMath.lerp(f, Math.min(f, 0.133F), Math.min(this.getCastTimer(partialTicks) * 2.0F, 1.0F));
   }

   protected void func_70088_a() {
      this.field_70180_af.func_75682_a(2, 0.0F);
      this.field_70180_af.func_75682_a(3, (byte)0);
      this.field_70180_af.func_75682_a(4, "");
   }

   public String getCasterUUID() {
      return this.field_70180_af.func_75681_e(4);
   }

   public void setCaster(String owner) {
      this.field_70180_af.func_75692_b(4, owner);
   }

   public EntityLivingBase getCaster() {
      if (this.casterEntity != null) {
         return this.casterEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.getCasterUUID());
         return this.casterEntity = uuid == null ? null : this.field_70170_p.func_152378_a(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public void setCastTimer(float f) {
      this.field_70180_af.func_75692_b(2, f);
   }

   public float getCastTimer() {
      return this.field_70180_af.func_111145_d(2);
   }

   public void setDissolving(boolean flag) {
      boolean flag1 = flag && !this.isDissolving();
      this.field_70180_af.func_75692_b(3, (byte)(flag ? 1 : 0));
      if (flag1 && !this.field_70170_p.field_72995_K && this.modifierEntry != null) {
         this.modifierEntry.dispatchSoundAtEntity(this, SoundTrigger.DISSOLVE);
      }
   }

   public boolean isDissolving() {
      return this.field_70180_af.func_75683_a(3) > 0;
   }

   public float getCastTimer(float partialTicks) {
      return FiskMath.lerp(this.prevCastTimer, this.getCastTimer(), partialTicks);
   }

   public float getRadius() {
      return this.radius;
   }

   public int getDuration() {
      return this.duration;
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      this.prevCastTimer = this.getCastTimer();
      if (this.isDissolving()) {
         if (this.prevCastTimer == 0.0F) {
            this.func_70106_y();
            return;
         }

         if (this.prevCastTimer > 0.0F) {
            float f = 0.5F / this.radius;
            this.setCastTimer(Math.max(this.prevCastTimer - f, 0.0F));
         }
      } else if (this.prevCastTimer < 1.0F) {
         float f = 0.5F / this.radius;
         this.setCastTimer(Math.min(this.prevCastTimer + f, 1.0F));
      }

      if (!this.field_70170_p.field_72995_K) {
         EntityLivingBase caster = this.getCaster();
         if (this.field_70173_aa > this.duration || caster == null || !caster.func_70089_S() || !Modifier.SHADOWDOME.test(caster)) {
            this.setDissolving(true);
         }
      } else if (this.radius > 0.0F) {
         if (this.dome == null) {
            this.dome = new ShadowDome(this.field_70165_t, this.field_70163_u, this.field_70161_v, 0.0F, 0.0F);
         }

         float f = Math.min(this.getCastTimer() * 2.0F, 1.0F);
         float f1 = f * (this.radius + 1.0F);
         if (this.dome.radius != f1 || this.dome.lightLevel != f) {
            ClientEventHandler.INSTANCE.removeShadow(this.field_70170_p, this.dome);
         }

         this.dome.radius = f1;
         this.dome.lightLevel = f;
         ClientEventHandler.INSTANCE.addShadow(this.field_70170_p, this.dome);
      }
   }

   public void func_70106_y() {
      super.func_70106_y();
      if (!this.field_70170_p.field_72995_K) {
         if (this.getCaster() != null) {
            Vars.LIGHTSOUT_ID.set(this.getCaster(), -1).sync();
         }
      } else if (this.dome != null) {
         ClientEventHandler.INSTANCE.removeShadow(this.field_70170_p, this.dome);
      }
   }

   public boolean func_70039_c(NBTTagCompound nbt) {
      return this.getCaster() instanceof EntityPlayer && super.func_70039_c(nbt);
   }

   public void func_70037_a(NBTTagCompound nbt) {
      this.setCastTimer(nbt.func_74760_g("CastTimer"));
      this.setDissolving(nbt.func_74767_n("Dissolving"));
      if (nbt.func_150297_b("OwnerUUID", 8)) {
         String s = nbt.func_74779_i("OwnerUUID");
         if (s.length() > 0) {
            this.setCaster(s);
         }
      }

      if (nbt.func_150297_b("ModifierEntry", 10)) {
         this.modifierEntry = ModifierEntry.readFromNBT(nbt.func_74775_l("ModifierEntry"));
         if (this.modifierEntry != null) {
            this.radius = this.modifierEntry.get(PowerProperty.RADIUS);
            this.duration = this.modifierEntry.get(PowerProperty.DURATION);
         }
      }
   }

   public void func_70014_b(NBTTagCompound nbt) {
      nbt.func_74776_a("CastTimer", this.getCastTimer());
      nbt.func_74757_a("Dissolving", this.isDissolving());
      if (this.getCasterUUID() != null) {
         nbt.func_74778_a("OwnerUUID", this.getCasterUUID());
      }

      if (this.modifierEntry != null) {
         nbt.func_74782_a("ModifierEntry", this.modifierEntry.writeToNBT(new NBTTagCompound()));
      }
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.casterEntity != null ? this.casterEntity.func_145782_y() : -1);
      if (this.modifierEntry != null) {
         buf.writeBoolean(true);
         this.modifierEntry.toBytes(buf);
      } else {
         buf.writeBoolean(false);
      }

      buf.writeFloat(this.radius);
      buf.writeInt(this.duration);
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.field_70170_p.func_73045_a(buf.readInt());
      if (entity instanceof EntityLivingBase) {
         this.casterEntity = (EntityLivingBase)entity;
      }

      if (buf.readBoolean()) {
         this.modifierEntry = ModifierEntry.fromBytes(buf);
      }

      this.radius = buf.readFloat();
      this.duration = buf.readInt();
   }
}
