package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.ai.EntityAIFollowOwner2;
import com.fiskmods.heroes.common.entity.ai.EntityAIIronManAttack;
import com.fiskmods.heroes.common.entity.ai.EntityAIOwnerHurtByTarget2;
import com.fiskmods.heroes.common.entity.ai.EntityAIOwnerHurtTarget2;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.interaction.InteractionRepulsor;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.management.PreYggdrasilConverter;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityIronMan
   extends EntityCreature
   implements IEntityOwnable,
   IDataHolder,
   IHeroTrackedEntity,
   IRangedAttackMob,
   INonBreathing,
   IEntityAdditionalSpawnData {
   public final DataContainer data = new DataContainer(DataSyncer.PLAYER);
   private HeroIteration wornSuit;
   private int aggroTimer;
   public int exitTimer;

   public EntityIronMan(World world) {
      super(world);
      this.func_70661_as().func_75491_a(true);
      this.field_70714_bg.func_75776_a(1, new EntityAISwimming(this));
      this.field_70714_bg.func_75776_a(2, new EntityAIIronManAttack(this, 1.0, 30, 40, 30.0F));
      this.field_70714_bg.func_75776_a(3, new EntityAIAttackOnCollide(this, 1.0, true));
      this.field_70714_bg.func_75776_a(4, new EntityAIFollowOwner2(this, 1.0, 8.0F, 2.0F));
      this.field_70715_bh.func_75776_a(1, new EntityAIOwnerHurtByTarget2(this));
      this.field_70715_bh.func_75776_a(2, new EntityAIOwnerHurtTarget2(this));
      this.field_70715_bh.func_75776_a(3, new EntityAIHurtByTarget(this, false));
      this.field_70715_bh.func_75776_a(4, new EntityAINearestAttackableTarget(this, IMob.class, 0, true));
   }

   protected void func_110147_ax() {
      super.func_110147_ax();
      this.func_110140_aT().func_111150_b(SharedMonsterAttributes.field_111264_e).func_111128_a(1.0);
      this.func_110140_aT().func_111150_b(ArmorAttribute.STEP_HEIGHT);
      this.func_110148_a(SharedMonsterAttributes.field_111267_a).func_111128_a(20.0);
      this.func_110148_a(SharedMonsterAttributes.field_111263_d).func_111128_a(0.275);
   }

   public boolean func_70650_aV() {
      return true;
   }

   @Override
   public DataContainer getData() {
      return this.data;
   }

   protected String func_70621_aR() {
      return SHSounds.MOB_IRONMAN_HURT.toString();
   }

   protected String func_70673_aS() {
      return SHSounds.MOB_IRONMAN_HURT.toString();
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   public void updateWornSuit() {
      this.wornSuit = HeroTracker.getHeroIter(SHHelper.getEquipment(this), null);
   }

   public void func_70071_h_() {
      if (this.func_70089_S()) {
         this.updateWornSuit();
         FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.START);
      }

      super.func_70071_h_();
      if (this.func_70089_S()) {
         EntityLivingBase owner = this.getOwner();
         this.data.onUpdate(this);
         if (this.exitTimer > 0 && --this.exitTimer == 0) {
            Vars.SUIT_OPEN.set(this, false);
         }

         if (!this.field_70170_p.field_72995_K) {
            if (this.func_70651_bq().size() > 0) {
               this.func_70674_bp();
            }

            if (Vars.SUIT_OPEN.get(this)) {
               if (this.exitTimer == 0 && owner instanceof EntityPlayer) {
                  double dist = 0.25;
                  AxisAlignedBB aabb = this.field_70121_D.func_72314_b(dist, dist, dist);
                  EntityPlayer player = (EntityPlayer)owner;
                  if (player.func_70089_S() && FiskMath.containsAABB(aabb, player.field_70121_D)) {
                     for (int i = 1; i <= 4; i++) {
                        if (this.func_71124_b(i) != null) {
                           if (player.func_71124_b(i) != null && !player.field_71071_by.func_70441_a(player.func_71124_b(i))) {
                              player.func_70099_a(player.func_71124_b(i), 0.0F);
                           }

                           player.func_70062_b(i, this.func_71124_b(i));
                        }
                     }

                     ModifierEntry e;
                     if (this.wornSuit != null && (e = this.wornSuit.hero.getEnabledModifier(this, Modifier.SENTRY_MODE)) != null) {
                        e.dispatchSoundAtEntity(player, SoundTrigger.ENTER);
                     }

                     SHPlayerData.getData(player).updateWornSuit();
                     Vars.SUIT_OPEN_TIMER.set(player, (byte)7).sync();
                     Vars.MASK_OPEN_TIMER.set(player, (byte)0).sync();
                     Vars.MASK_OPEN_TIMER2.set(player, 0.0F).sync();
                     Vars.MASK_OPEN.set(player, false).sync();
                     this.func_70106_y();
                  }
               }

               if (owner != null) {
                  this.field_70712_bm = this.field_70177_z = this.field_70761_aq = this.field_70759_as = owner.field_70761_aq;
               }
            }

            if (this.func_70638_az() != null) {
               this.aggroTimer = 30;
            } else if (this.aggroTimer > 0) {
               this.aggroTimer--;
            }

            Vars.AIMING.set(this, this.aggroTimer > 0 && !Vars.SUIT_OPEN.get(this)).sync();
            if (Vars.FLYING.get(this) && this.field_70122_E) {
               Vars.FLYING.set(this, false).sync();
            }
         }

         if (Vars.SUIT_OPEN.get(this) && !this.func_70661_as().func_75500_f()) {
            this.func_70661_as().func_75484_a(null, 0.0);
         }

         if (owner != null && Vars.FLYING.get(this) && Vars.SUIT_OPEN.get(this)) {
            double d = 1.0
               - MathHelper.func_151237_a(2.0 - this.func_70011_f(owner.field_70165_t, owner.field_70121_D.field_72338_b, owner.field_70161_v) * 0.75, 0.0, 1.0);
            this.field_70181_x *= d;
         }

         FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.END);
      }
   }

   public boolean func_70097_a(DamageSource source, float amount) {
      if (source == DamageSource.field_76376_m
         || source == DamageSource.field_76366_f
         || source == DamageSource.field_76367_g
         || source == DamageSource.field_76369_e) {
         return false;
      }

      if (super.func_70097_a(source, amount) && SHHelper.canArmorBlock(this, source)) {
         for (int i = 4; i > 0; i--) {
            ItemStack stack = this.func_71124_b(i);
            if (stack != null) {
               stack.func_77972_a((int)Math.max(amount / 4.0F, 1.0F), this);
               if (stack.field_77994_a <= 0) {
                  this.func_70062_b(i, null);
                  this.field_70172_ad = 0;
                  super.func_70097_a(source, Float.MAX_VALUE);
                  break;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   protected void func_70069_a(float distance) {
   }

   protected boolean func_70085_c(EntityPlayer player) {
      if (this.isOwner(player)) {
         if (player.func_70093_af()) {
            if (!Vars.FLYING.get(this) && this.field_70122_E) {
               this.field_70181_x += 0.7;
            }

            Vars.FLYING.set(this, !Vars.FLYING.get(this)).sync();
            return true;
         }

         int i = Vars.SUIT_OPEN_TIMER.get(this);
         if (i == 0 || i == 5) {
            Vars.SUIT_OPEN.set(this, !Vars.SUIT_OPEN.get(this)).sync();
         }
      }

      return true;
   }

   public String func_70005_c_() {
      Hero hero;
      return this.func_94056_bM() ? this.func_94057_bL() : ((hero = HeroTracker.get(this)) != null ? hero.getLocalizedName() : super.func_70005_c_());
   }

   public AxisAlignedBB func_70114_g(Entity entity) {
      return null;
   }

   public AxisAlignedBB func_70046_E() {
      if (this.field_70173_aa > 10 && Vars.SUIT_OPEN.get(this)) {
         AxisAlignedBB aabb = this.field_70121_D.func_72329_c().func_72331_e(this.field_70130_N / 5.0F, 0.0, this.field_70130_N / 5.0F);
         aabb.field_72337_e = aabb.field_72338_b;
         return aabb;
      } else {
         return null;
      }
   }

   public void func_70108_f(Entity entity) {
      if (this.field_70173_aa > 10 && (!Vars.SUIT_OPEN.get(this) || entity != this.getOwner())) {
         super.func_70108_f(entity);
      }
   }

   protected void func_82167_n(Entity entity) {
      if (this.field_70173_aa > 10 && (!Vars.SUIT_OPEN.get(this) || entity != this.getOwner())) {
         super.func_82167_n(entity);
      }
   }

   public boolean func_70104_M() {
      return true;
   }

   protected boolean func_70692_ba() {
      return false;
   }

   public IEntityLivingData func_110161_a(IEntityLivingData entityData) {
      this.func_98053_h(false);
      Vars.SUIT_OPEN.set(this, true);
      Vars.SUIT_OPEN_TIMER.set(this, (byte)5);

      for (int i = 0; i <= 4; i++) {
         this.field_82174_bp[i] = 0.0F;
      }

      return entityData;
   }

   public void func_70088_a() {
      super.func_70088_a();
      this.field_70180_af.func_75682_a(16, "");
   }

   public String func_152113_b() {
      return this.field_70180_af.func_75681_e(16);
   }

   public void setOwner(String owner) {
      this.field_70180_af.func_75692_b(16, owner);
   }

   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      this.data.readFromNBT(nbt.func_74775_l("Data"));
      String s = "";
      if (nbt.func_150297_b("OwnerUUID", 8)) {
         s = nbt.func_74779_i("OwnerUUID");
      } else {
         s = PreYggdrasilConverter.func_152719_a(nbt.func_74779_i("Owner"));
      }

      if (s.length() > 0) {
         this.setOwner(s);
      }
   }

   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      nbt.func_74782_a("Data", this.data.writeToNBT(new NBTTagCompound()));
      if (this.func_152113_b() == null) {
         nbt.func_74778_a("OwnerUUID", "");
      } else {
         nbt.func_74778_a("OwnerUUID", this.func_152113_b());
      }
   }

   public EntityLivingBase getOwner() {
      try {
         UUID uuid = UUID.fromString(this.func_152113_b());
         return uuid == null ? null : this.field_70170_p.func_152378_a(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public boolean isOwner(EntityLivingBase entity) {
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

   public void func_82196_d(EntityLivingBase target, float f) {
      double d0 = target.field_70165_t - this.field_70165_t;
      double d1 = target.field_70121_D.field_72338_b + target.field_70131_O * 0.75F - (this.field_70163_u + this.func_70047_e() - 0.1);
      double d2 = target.field_70161_v - this.field_70161_v;
      double d3 = MathHelper.func_76133_a(d0 * d0 + d2 * d2);
      if (d3 >= 1.0E-7) {
         float f2 = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
         float f3 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
         this.field_70177_z = f2;
         this.field_70125_A = f3;
      }

      if (!this.field_70170_p.field_72995_K) {
         InteractionRepulsor.shoot(this);
      }
   }

   public void readSpawnData(ByteBuf buf) {
      this.exitTimer = buf.readByte();
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeByte(this.exitTimer);
   }
}
