package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.Vec3Container;
import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataHolderProxy;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.entity.INonBreathing;
import com.fiskmods.heroes.common.entity.projectile.INonSolid;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.FiskMath;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.management.PreYggdrasilConverter;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntitySpellDuplicate
   extends EntityLivingBase
   implements IEntityOwnable,
   IDataHolder,
   DataHolderProxy.Interface,
   IHeroTrackedEntity,
   IEntityAdditionalSpawnData,
   INonSolid,
   INonBreathing {
   public final DataContainer data = new DataHolderProxy(DataSyncer.NONE, this);
   private float spreadTimer;
   private float prevSpreadTimer;
   private Vec3Container rotationCenter;
   private EntityLivingBase ownerEntity;
   private EntityLivingBase target;

   public EntitySpellDuplicate(World world) {
      super(world);
      this.field_70144_Y = 1.0F;
   }

   public EntitySpellDuplicate(EntityLivingBase owner, EntityLivingBase target, float offset) {
      this(owner.field_70170_p);
      this.setOwner(owner.func_110124_au().toString());
      this.setTarget(target);
      this.func_70105_a(owner.field_70130_N, owner.field_70131_O);
      this.func_70080_a(owner.field_70165_t, owner.field_70163_u, owner.field_70161_v, owner.field_70177_z, owner.field_70125_A);
      this.setRotationOffset(offset);
   }

   protected void func_110147_ax() {
      super.func_110147_ax();
      this.func_110140_aT().func_111150_b(SharedMonsterAttributes.field_111264_e).func_111128_a(1.0);
      this.func_110148_a(SharedMonsterAttributes.field_111267_a).func_111128_a(20.0);
   }

   public boolean func_70650_aV() {
      return true;
   }

   @Override
   public DataContainer getData() {
      return this.data;
   }

   public int func_82145_z() {
      return 80;
   }

   public int func_82147_ab() {
      return 10;
   }

   protected String func_145776_H() {
      return "game.player.swim";
   }

   protected String func_145777_O() {
      return "game.player.swim.splash";
   }

   protected String func_70621_aR() {
      return "game.player.hurt";
   }

   protected String func_70673_aS() {
      return "game.player.die";
   }

   public void func_70071_h_() {
      this.field_70716_bi = 0;
      super.func_70071_h_();
      float rotation = Math.abs(this.getRotationOffset());
      this.prevSpreadTimer = this.spreadTimer;
      if (this.spreadTimer < rotation) {
         this.spreadTimer += 10.0F;
      }

      EntityLivingBase owner = this.getOwner();
      this.field_70143_R = 0.0F;
      if (owner != null && this.rotationCenter != null) {
         float offset = this.getMirroredRotation(1.0F);
         float rot = (float)Math.toRadians(offset);
         float f1 = MathHelper.func_76134_b(rot);
         float f2 = MathHelper.func_76126_a(rot);
         double cx = this.rotationCenter.getX();
         double cz = this.rotationCenter.getZ();
         double d0 = (owner.field_70165_t - cx) * f1 + (owner.field_70161_v - cz) * f2 + cx;
         double d2 = (owner.field_70161_v - cz) * f1 - (owner.field_70165_t - cx) * f2 + cz;
         this.field_70125_A = owner.field_70125_A;
         this.field_70177_z = owner.field_70177_z - offset;
         this.field_70759_as = owner.field_70759_as - offset;
         this.field_70761_aq = owner.field_70761_aq - offset;
         this.field_82175_bq = owner.field_82175_bq;
         this.field_70733_aJ = owner.field_70733_aJ;
         this.func_70095_a(owner.func_70093_af());
         this.func_70031_b(owner.func_70051_ag());
         this.func_70107_b(d0, owner.field_70121_D.field_72338_b, d2);
         if (this.target == null) {
            this.func_70106_y();
         } else if (this.target.field_70128_L || owner.field_70128_L || this.func_70032_d(this.target) > 32.0F || !Modifier.SPELLCASTING.test(owner)) {
            this.func_70606_j(0.0F);
         }
      }

      this.spreadTimer = MathHelper.func_76131_a(this.spreadTimer, 0.0F, rotation);
   }

   public boolean func_70097_a(DamageSource source, float amount) {
      if (source != DamageSource.field_76366_f
         && source != DamageSource.field_76369_e
         && source != DamageSource.field_76368_d
         && source != DamageSource.field_76371_c
         && source != DamageSource.field_76367_g
         && source != DamageSource.field_76372_a
         && source != DamageSource.field_76379_h
         && super.func_70097_a(source, amount)) {
         this.func_70606_j(0.0F);
         return true;
      } else {
         return false;
      }
   }

   protected void func_70609_aI() {
      if (++this.field_70725_aQ == 4) {
         this.func_70106_y();
      }
   }

   public String func_70005_c_() {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.func_70005_c_() : super.func_70005_c_();
   }

   public AxisAlignedBB func_70114_g(Entity entity) {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.func_70114_g(entity) : super.func_70114_g(entity);
   }

   public AxisAlignedBB func_70046_E() {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.func_70046_E() : super.func_70046_E();
   }

   public void func_70108_f(Entity entity) {
      if (!this.isOwner(entity)) {
         super.func_70108_f(entity);
      }
   }

   protected void func_82167_n(Entity entity) {
      if (!this.isOwner(entity)) {
         super.func_82167_n(entity);
      }
   }

   @Override
   public <T> void set(DataVar<T> data, T value) {
   }

   @Override
   public <T> T get(DataVar<T> data) {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? data.get(owner) : data.getDefault();
   }

   public void func_70088_a() {
      super.func_70088_a();
      this.field_70180_af.func_75682_a(16, "");
      this.field_70180_af.func_75682_a(17, 0.0F);
   }

   public String func_152113_b() {
      return this.field_70180_af.func_75681_e(16);
   }

   public void setOwner(String owner) {
      this.field_70180_af.func_75692_b(16, owner);
   }

   public float getRotationOffset() {
      return this.field_70180_af.func_111145_d(17);
   }

   public void setRotationOffset(float offset) {
      this.field_70180_af.func_75692_b(17, MathHelper.func_76142_g(offset));
   }

   public float getMirroredRotation(float partialTicks) {
      float rot = this.getRotationOffset();
      return FiskMath.curve((rot < 0.0F ? -1 : 1) * FiskMath.lerp(this.prevSpreadTimer, this.spreadTimer, partialTicks) / rot) * rot;
   }

   public void setTarget(EntityLivingBase entity) {
      if (entity == null) {
         this.rotationCenter = new Vec3Container(() -> 0.0, () -> 0.0, () -> 0.0);
      } else {
         this.rotationCenter = Vec3Container.wrap(entity);
      }

      this.target = entity;
   }

   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      this.setRotationOffset(nbt.func_74760_g("RotationOffset"));
      String s = "";
      if (nbt.func_150297_b("OwnerUUID", 8)) {
         s = nbt.func_74779_i("OwnerUUID");
      } else {
         s = PreYggdrasilConverter.func_152719_a(nbt.func_74779_i("Owner"));
      }

      if (s.length() > 0) {
         this.setOwner(s);
      }

      this.setTarget(null);
      this.func_70106_y();
   }

   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      nbt.func_74776_a("RotationOffset", this.getRotationOffset());
      if (this.func_152113_b() == null) {
         nbt.func_74778_a("OwnerUUID", "");
      } else {
         nbt.func_74778_a("OwnerUUID", this.func_152113_b());
      }
   }

   public EntityLivingBase getOwner() {
      if (this.ownerEntity != null) {
         return this.ownerEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.func_152113_b());
         return this.ownerEntity = uuid == null ? null : this.field_70170_p.func_152378_a(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public boolean isOwner(Entity entity) {
      return entity == this.getOwner();
   }

   public Team func_96124_cp() {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.func_96124_cp() : super.func_96124_cp();
   }

   public boolean func_142014_c(EntityLivingBase entity) {
      EntityLivingBase owner = this.getOwner();
      if (entity == owner) {
         return true;
      } else {
         return owner != null ? owner.func_142014_c(entity) : super.func_142014_c(entity);
      }
   }

   public ItemStack func_70694_bm() {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.func_70694_bm() : null;
   }

   public ItemStack func_71124_b(int slot) {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.func_71124_b(slot) : null;
   }

   public void func_70062_b(int slot, ItemStack stack) {
   }

   public ItemStack[] func_70035_c() {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.func_70035_c() : new ItemStack[0];
   }

   @SideOnly(Side.CLIENT)
   public boolean func_98034_c(EntityPlayer player) {
      EntityLivingBase owner = this.getOwner();
      return owner != player && (owner != null ? owner.func_98034_c(player) : super.func_98034_c(player));
   }

   @SideOnly(Side.CLIENT)
   public boolean func_94059_bO() {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.func_94059_bO() : super.func_94059_bO();
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_70620_b(ItemStack stack, int ticksUsing) {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.func_70620_b(stack, ticksUsing) : super.func_70620_b(stack, ticksUsing);
   }

   public boolean func_82150_aj() {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.func_82150_aj() : super.func_82150_aj();
   }

   public boolean func_96092_aw() {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.func_96092_aw() : super.func_96092_aw();
   }

   public float func_70689_ay() {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? owner.func_70689_ay() : super.func_70689_ay();
   }

   @Override
   public HeroIteration getWornSuit() {
      EntityLivingBase owner = this.getOwner();
      return owner != null ? HeroTracker.iter(owner) : null;
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.field_70170_p.func_73045_a(buf.readInt());
      if (entity instanceof EntityLivingBase) {
         this.setTarget((EntityLivingBase)entity);
      }
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.target != null ? this.target.func_145782_y() : -1);
   }
}
