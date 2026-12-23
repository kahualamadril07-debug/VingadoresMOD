package com.fiskmods.fisktag.common.weapon;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.client.gui.HudElementTutorial;
import com.fiskmods.fisktag.client.gui.tutorial.TutorialElement;
import com.fiskmods.fisktag.client.gui.tutorial.TutorialElementShoot;
import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.item.FTItems;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.projectile.behavior.ProjectileBehaviorFT;
import com.fiskmods.fisktag.common.weapon.activation.Activation;
import com.fiskmods.fisktag.common.weapon.activation.ActivationAuto;
import com.fiskmods.fisktag.common.weapon.activation.ActivationType;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.common.world.sfx.SFXGunShoot;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;

public class FiskTagWeapon implements IDispatchTarget, Comparable<FiskTagWeapon> {
   public static final String SIDE_TAG = "ShootLeft";
   private final SoundDispatcher dispatcher;
   private final String unlocalizedName;
   private final List<ProjectileEntry> projectiles;
   public final String permission;
   public final HoldingPose holdingPose;
   public final boolean isHidden;
   public final int cooldown;
   public final int damage;
   public final Activation activation;
   public final FTWeaponSettings fisktag;
   public final Recoil recoil;
   private final Scope scope;
   private final Ammo ammo;
   public final Spread spread;
   private final Melee melee;
   public final DamageProfile damageProfile;
   private String name;

   public FiskTagWeapon(
      String unlocalizedName,
      List<ProjectileEntry> projectiles,
      SoundDispatcher dispatcher,
      String permission,
      HoldingPose holdingPose,
      boolean isHidden,
      int cooldown,
      int damage,
      Activation activation,
      FTWeaponSettings sprint,
      Recoil recoil,
      Scope scope,
      Ammo ammo,
      Spread spread,
      Melee melee,
      DamageProfile damageProfile
   ) {
      this.unlocalizedName = unlocalizedName;
      this.projectiles = projectiles;
      this.dispatcher = dispatcher;
      this.permission = permission;
      this.holdingPose = holdingPose;
      this.isHidden = isHidden;
      this.cooldown = cooldown;
      this.damage = damage;
      this.activation = activation;
      this.fisktag = sprint;
      this.recoil = recoil;
      this.scope = scope;
      this.ammo = ammo;
      this.spread = spread;
      this.melee = melee;
      this.damageProfile = damageProfile;
   }

   void register(ResourceLocation id) {
      if (this.name == null) {
         this.name = id.toString();
      }
   }

   public String getName() {
      return this.name;
   }

   public String getUnlocalizedName() {
      return this.unlocalizedName;
   }

   public String getLocalizedName() {
      return StatCollector.func_74838_a(this.getUnlocalizedName());
   }

   @Nullable
   public Scope getScope() {
      return this.scope;
   }

   @Nullable
   public Ammo getAmmo() {
      return this.ammo;
   }

   @Nullable
   public Melee getMelee() {
      return this.melee;
   }

   public boolean usesAmmo() {
      return this.ammo != null && this.ammo.usesAmmo();
   }

   public boolean isOutOfAmmo(EntityLivingBase entity, ItemStack stack) {
      return this.usesAmmo()
         && IReloadableWeapon.getAmmo(stack) - (entity instanceof EntityPlayer ? FTPlayerData.getData((EntityPlayer)entity).ammoUsed : 0) <= 0;
   }

   public boolean hasPermission(EntityLivingBase entity) {
      return this.permission == null || SHHelper.hasPermission(entity, this.permission);
   }

   public int calculateDamage(float charge, boolean scoped, boolean headshot) {
      int i = this.damage;
      if (this.scope != null) {
         if (scoped) {
            i += this.scope.damageBonus;
         }

         if (headshot) {
            i += this.scope.headshotDamageBonus;
         }
      }

      return i > 0 ? Math.max(MathHelper.func_76141_d(i * charge), 1) : 0;
   }

   public int calculateDamage(ProjectileBehaviorFT behavior) {
      return this.calculateDamage(behavior.getCharge(), behavior.isScoped(), behavior.isHeadshot());
   }

   public void shoot(EntityLivingBase entity, ItemStack stack, float charge) {
      if (this.ammo != null && this.ammo.usesAmmo()) {
         int i = IReloadableWeapon.getAmmo(stack);
         if (--i < 0) {
            return;
         }

         if (!(this.activation instanceof ActivationAuto) || !(entity instanceof EntityPlayer)) {
            IReloadableWeapon.setAmmo(stack, i);
         } else if (entity.field_70170_p.field_72995_K) {
            IReloadableWeapon.setAmmo(stack, i);
         } else {
            FTPlayerData.getData((EntityPlayer)entity).ammoUsed++;
         }
      }

      Vec3 src = Vectors.getPosition(entity).func_72441_c(0.0, entity.func_70047_e(), 0.0);
      this.projectiles.forEach(t -> t.shoot(entity, this, src, charge));
      SplitShort side = SplitShort.RIGHT;
      if (this.holdingPose == HoldingPose.DUAL) {
         boolean flag = stack.func_77942_o() && stack.func_77978_p().func_74767_n("ShootLeft");
         if (!entity.field_70170_p.field_72995_K) {
            if (!stack.func_77942_o()) {
               stack.func_77982_d(new NBTTagCompound());
            }

            stack.func_77978_p().func_74757_a("ShootLeft", !flag);
         }

         if (flag) {
            side = SplitShort.LEFT;
         }
      }

      this.recoil.apply(entity, side);
      SFXGunShoot.execute(entity.field_70170_p, entity, side, 1.0F);
      if (!entity.field_70170_p.field_72995_K) {
         this.dispatchSoundAtEntity(entity, SoundTrigger.SHOOT);
      } else if (FiskHeroes.proxy.isClientPlayer(entity)) {
         HudElementTutorial.get().get(TutorialElementShoot.class).ifPresent(TutorialElement::close);
      }
   }

   public ItemStack create() {
      ItemStack stack = ItemFTWeapon.set(new ItemStack(FTItems.weapon), this);
      if (this.ammo != null && this.ammo.usesAmmo()) {
         IReloadableWeapon.setAmmo(stack, this.ammo.amount);
      }

      return stack;
   }

   public void trigger(EntityLivingBase entity, ItemStack stack) {
      boolean flag = FTHelper.hasNewWeaponControls(entity, stack);
      if (flag && !Vars.AIMING.get(entity)) {
         if (!entity.field_70170_p.field_72995_K && Vars.AIM_SPRINT_COOLDOWN.get(entity) == 0) {
            Vars.AIM_SPRINT_COOLDOWN.set(entity, (byte)(-(this.fisktag.sprintShootDelay + 1))).sync();
         }
      } else if (Vars.AIM_SPRINT_COOLDOWN.get(entity) >= -1) {
         this.activation.onItemRightClick(entity, stack, this);
         if (!entity.field_70170_p.field_72995_K && flag) {
            Vars.AIM_SPRINT_COOLDOWN.set(entity, (byte)this.fisktag.sprintDelay).sync();
         }
      }
   }

   public void onUpdate(Entity entity, ItemStack stack, boolean isHeld) {
      this.activation.onUpdate(entity, stack, this, isHeld);
      if (isHeld && entity.field_70170_p.field_72995_K && entity instanceof EntityLivingBase) {
         this.onUpdateClient((EntityLivingBase)entity);
      }
   }

   @SideOnly(Side.CLIENT)
   private void onUpdateClient(EntityLivingBase entity) {
      WeaponRenderer renderer = WeaponRenderer.get(this);
      if (renderer != null) {
         renderer.onClientTick(entity, this, Phase.START);
         renderer.onClientTick(entity, this, Phase.END);
      }
   }

   public int compareTo(FiskTagWeapon o) {
      return this.name.compareTo(o.name);
   }

   @Override
   public SoundDispatcher getDispatcher() {
      return this.dispatcher;
   }

   @Override
   public DispatchTargetFormat getFormat() {
      return DispatchTargetFormat.WEAPON;
   }

   @Override
   public void dispatchToBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, this.getName());
   }

   public static FiskTagWeapon fromBytes(ByteBuf buf) {
      return FiskTagWeaponRegistry.get(ByteBufUtils.readUTF8String(buf));
   }

   public static Optional<FiskTagWeapon> get(ItemStack stack) {
      return stack != null ? Optional.ofNullable(ItemFTWeapon.get(stack)) : Optional.empty();
   }

   public static class Adapter extends JsonTypeDeserializer<FiskTagWeapon> {
      public Adapter() {
      }

      public FiskTagWeapon deserialize(JsonReader in) throws IOException {
         List<ProjectileEntry> projectiles = new ArrayList<>();
         SoundDispatcher dispatcher = SoundDispatcher.EMPTY;
         String weaponName = null;
         Activation activation = ActivationType.NORMAL.activation.get();
         FTWeaponSettings sprint = FTWeaponSettings.DEFAULT;
         Recoil recoil = Recoil.DEFAULT;
         Spread spread = Spread.DEFAULT;
         Scope scope = null;
         Ammo ammo = null;
         Melee melee = null;
         DamageProfile damageProfile = null;
         String permission = null;
         HoldingPose pose = HoldingPose.DOUBLE;
         boolean isHidden = false;
         int cooldown = 20;
         int damage = 0;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("name") && in.peek() == JsonToken.STRING) {
                  weaponName = in.nextString();
                  continue;
               }

               if (name.equals("permission") && in.peek() == JsonToken.STRING) {
                  permission = in.nextString();
                  continue;
               }

               if (name.equals("holdingPose") && in.peek() == JsonToken.STRING) {
                  try {
                     pose = HoldingPose.valueOf(name = in.nextString());
                  } catch (IllegalArgumentException e) {
                     HeroPackEngine.warnWithPath("Unknown Weapon Holding Pose '{}'", name);
                  }
                  continue;
               }

               if (name.equals("isHidden") && in.peek() == JsonToken.BOOLEAN) {
                  isHidden = in.nextBoolean();
                  continue;
               }

               if (name.equals("cooldown") && in.peek() == JsonToken.NUMBER) {
                  cooldown = (int)in.nextDouble();
                  continue;
               }

               if (name.equals("damage") && in.peek() == JsonToken.NUMBER) {
                  damage = (int)in.nextDouble();
                  continue;
               }

               if (name.equals("activation")) {
                  activation = Activation.read(in);
                  continue;
               }

               if (name.equals("fisktag")) {
                  sprint = FTWeaponSettings.read(in);
                  continue;
               }

               if (name.equals("recoil")) {
                  recoil = Recoil.read(in);
                  continue;
               }

               if (name.equals("scope")) {
                  scope = Scope.read(in);
                  continue;
               }

               if (name.equals("ammo")) {
                  ammo = Ammo.read(in);
                  continue;
               }

               if (name.equals("spread")) {
                  spread = Spread.read(in);
                  continue;
               }

               if (name.equals("melee")) {
                  melee = Melee.read(in);
                  continue;
               }

               if (name.equals("damageProfile")) {
                  if ((damageProfile = DamageProfile.read(in)) != null) {
                     continue;
                  }
               } else {
                  if (name.equals("soundEvents")) {
                     dispatcher = SoundDispatcher.read(in);
                     continue;
                  }

                  if (name.equals("projectiles") && in.peek() == JsonToken.BEGIN_ARRAY) {
                     in.beginArray();

                     while (in.hasNext()) {
                        ProjectileEntry e = ProjectileEntry.read(in);
                        if (e != null) {
                           projectiles.add(e);
                        }
                     }

                     in.endArray();
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         return new FiskTagWeapon(
            weaponName,
            projectiles,
            dispatcher,
            permission,
            pose,
            isHidden,
            cooldown,
            damage,
            activation,
            sprint,
            recoil,
            scope,
            ammo,
            spread,
            melee,
            damageProfile
         );
      }
   }
}
