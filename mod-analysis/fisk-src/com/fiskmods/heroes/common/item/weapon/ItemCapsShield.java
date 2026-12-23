package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.model.IAnimatedItem;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityThrownShield;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.item.IBattlegearSheathed;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.MessageItemTrigger;
import com.fiskmods.heroes.common.shield.ShieldInfo;
import com.fiskmods.heroes.common.shield.ShieldInfoProvider;
import com.fiskmods.heroes.util.SHHelper;
import com.google.common.collect.Multimap;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.block.Block;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

@Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IOffhandWield")
public class ItemCapsShield
   extends ItemUntextured
   implements IPunchWeapon,
   IBattlegearSheathed,
   IOffhandWield,
   MessageItemTrigger.IItemDataCallback,
   IAnimatedItem,
   ShieldInfoProvider {
   public static final String TAG_STEALTH = "Stealth";
   public static final String TAG_EM = "Electromagnetic";
   public static final String KEY = "SHIELD_THROW";

   public ItemCapsShield() {
      this.func_77625_d(1);
      this.func_77656_e(1561);
      this.func_77627_a(true);
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.CAPS_SHIELD;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void applyItemAnimations(
      ModelBiped model,
      EntityLivingBase entity,
      ItemStack stack,
      Vec3 motion,
      Vec3 look,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch,
      float aiming
   ) {
      if (entity instanceof EntityPlayer && ((EntityPlayer)entity).func_71039_bw()) {
         model.field_78112_f.field_78795_f -= 1.1424779F;
         model.field_78112_f.field_78796_g = -0.9F;
      }
   }

   @Override
   public ShieldInfo getShieldInfo(ItemStack stack) {
      return ShieldInfo.DEFAULT;
   }

   @SideOnly(Side.CLIENT)
   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
      if (isElectromagnetic(stack)) {
         list.add(StatCollector.func_74837_a("tooltip.shield.electromagnetic", new Object[0]));
      }
   }

   @SideOnly(Side.CLIENT)
   public void func_150895_a(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item));
      list.add(setElectromagnetic(new ItemStack(item), true));
   }

   public boolean onBlockStartBreak(ItemStack itemstack, int x, int y, int z, EntityPlayer player) {
      return player.field_71075_bZ.field_75098_d;
   }

   @Override
   public boolean renderSheathed(boolean back) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, EntityPlayer player) {
      return false;
   }

   public int func_77626_a(ItemStack stack) {
      return 72000;
   }

   public EnumAction func_77661_b(ItemStack stack) {
      return EnumAction.block;
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      if (Vars.SHIELD_COOLDOWN.get(player) == 0 && SHHelper.hasPermission(player, "USE_SHIELD")) {
         player.func_71008_a(stack, this.func_77626_a(stack));
      }

      return stack;
   }

   public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
      Hero hero;
      ModifierEntry e;
      if (entity.field_70170_p.field_72995_K
         && FiskHeroes.proxy.isClientPlayer(entity)
         && CooldownContainer.Cooldown.SHIELD_THROW.available(entity)
         && (hero = HeroTracker.get(entity)) != null
         && (e = hero.getEnabledModifier(entity, Modifier.SHIELD_THROWING)) != null
         && hero.isKeyPressed(entity, "SHIELD_THROW")) {
         this.sendToServer(stack, buf -> {});
         e.broadcastSoundAtEntity(entity, SoundTrigger.THROW);
         CooldownContainer.Cooldown.SHIELD_THROW.set(entity, e);
      }

      return false;
   }

   @Override
   public void receive(EntityPlayer sender, ItemStack stack, ByteBuf buf) {
      HeroIteration iter;
      ModifierEntry e;
      if (!sender.field_70170_p.field_72995_K
         && (iter = HeroTracker.iter(sender)) != null
         && (e = iter.hero.getEnabledModifier(sender, Modifier.SHIELD_THROWING)) != null) {
         sender.field_70170_p
            .func_72838_d(new EntityThrownShield(sender.field_70170_p, sender, iter, stack.func_77946_l(), e.get(PowerProperty.CAN_DO_GRIEFING)));
         sender.func_70062_b(0, null);
      }
   }

   public boolean func_77645_m() {
      return true;
   }

   public int func_77619_b() {
      return 10;
   }

   public boolean func_82789_a(ItemStack stack1, ItemStack stack2) {
      return stack2.func_77973_b() == ModItems.vibraniumIngot || super.func_82789_a(stack1, stack2);
   }

   public boolean func_77644_a(ItemStack stack, EntityLivingBase entity1, EntityLivingBase entity2) {
      stack.func_77972_a(1, entity2);
      return true;
   }

   public boolean func_150894_a(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase entity) {
      if (block.func_149712_f(world, x, y, z) != 0.0) {
         stack.func_77972_a(2, entity);
      }

      return true;
   }

   public Multimap getAttributeModifiers(ItemStack stack) {
      Multimap multimap = super.getAttributeModifiers(stack);
      multimap.put(SharedMonsterAttributes.field_111264_e.func_111108_a(), new AttributeModifier(field_111210_e, "Weapon modifier", 6.0, 0));
      return multimap;
   }

   public static boolean isElectromagnetic(ItemStack stack) {
      return stack.func_77942_o() && stack.func_77978_p().func_74767_n("Electromagnetic");
   }

   public static ItemStack setElectromagnetic(ItemStack stack, boolean electromagnetic) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      stack.func_77978_p().func_74757_a("Electromagnetic", electromagnetic);
      return stack;
   }
}
