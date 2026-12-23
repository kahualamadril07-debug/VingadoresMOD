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
import net.minecraftforge.fml.common.Optional.Interface;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import java.util.List;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.EnumAction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.locale.Language;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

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
      this.setMaxStackSize(1);
      this.setMaxDurability(1561);
      this.setHasSubtypes(true);
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.CAPS_SHIELD;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void applyItemAnimations(
      ModelBiped model,
      LivingEntity entity,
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
      if (entity instanceof Player && ((Player)entity).isUsingItem()) {
         model.bipedRightArm.rotateAngleX -= 1.1424779F;
         model.bipedRightArm.rotateAngleY = -0.9F;
      }
   }

   @Override
   public ShieldInfo getShieldInfo(ItemStack stack) {
      return ShieldInfo.DEFAULT;
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, Player player, List list, boolean advanced) {
      if (isElectromagnetic(stack)) {
         list.add(Language.translateToLocalFormatted("tooltip.shield.electromagnetic", new Object[0]));
      }
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item));
      list.add(setElectromagnetic(new ItemStack(item), true));
   }

   public boolean onBlockStartBreak(ItemStack itemstack, int x, int y, int z, Player player) {
      return player.capabilities.isCreativeMode;
   }

   @Override
   public boolean renderSheathed(boolean back) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, Player player) {
      return false;
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 72000;
   }

   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.block;
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      if (Vars.SHIELD_COOLDOWN.get(player) == 0 && SHHelper.hasPermission(player, "USE_SHIELD")) {
         player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
      }

      return stack;
   }

   public boolean onEntitySwing(LivingEntity entity, ItemStack stack) {
      Hero hero;
      ModifierEntry e;
      if (entity.worldObj.isRemote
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
   public void receive(Player sender, ItemStack stack, ByteBuf buf) {
      HeroIteration iter;
      ModifierEntry e;
      if (!sender.worldObj.isRemote
         && (iter = HeroTracker.iter(sender)) != null
         && (e = iter.hero.getEnabledModifier(sender, Modifier.SHIELD_THROWING)) != null) {
         sender.worldObj
            .spawnEntityInWorld(new EntityThrownShield(sender.worldObj, sender, iter, stack.copy(), e.get(PowerProperty.CAN_DO_GRIEFING)));
         sender.setCurrentItemOrArmor(0, null);
      }
   }

   public boolean isDamageable() {
      return true;
   }

   public int getItemEnchantability() {
      return 10;
   }

   public boolean getIsRepairable(ItemStack stack1, ItemStack stack2) {
      return stack2.getItem() == ModItems.vibraniumIngot || super.getIsRepairable(stack1, stack2);
   }

   public boolean hitEntity(ItemStack stack, LivingEntity entity1, LivingEntity entity2) {
      stack.damageItem(1, entity2);
      return true;
   }

   public boolean onBlockDestroyed(ItemStack stack, Level world, Block block, int x, int y, int z, LivingEntity entity) {
      if (block.getBlockHardness(world, x, y, z) != 0.0) {
         stack.damageItem(2, entity);
      }

      return true;
   }

   public Multimap getAttributeModifiers(ItemStack stack) {
      Multimap multimap = super.getAttributeModifiers(stack);
      multimap.put(Attributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(itemModifierUUID, "Weapon modifier", 6.0, 0));
      return multimap;
   }

   public static boolean isElectromagnetic(ItemStack stack) {
      return stack.hasTagCompound() && stack.getTagCompound().getBoolean("Electromagnetic");
   }

   public static ItemStack setElectromagnetic(ItemStack stack, boolean electromagnetic) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      stack.getTagCompound().setBoolean("Electromagnetic", electromagnetic);
      return stack;
   }
}
