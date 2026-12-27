package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.model.IAnimatedItem;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.entity.projectile.EntityThrownShield;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.MessageItemTrigger;
import com.fiskmods.heroes.common.shield.ShieldInfo;
import com.fiskmods.heroes.common.shield.ShieldInfoProvider;
import com.google.common.collect.Multimap;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// fiel: ItemCapsShield original (1.7.10) integral — escudo do Capitao America: bloqueia (cooldown/permissao), arremessa com a tecla SHIELD_THROW (swing→servidor spawna EntityThrownShield e limpa a mao), dano +6, reparo com vibranium, variante Electromagnetic (tooltip/aba criativa), animacao BLOCK_CAPS_SHIELD
// NOTA (1.21.1): interfaces battlegear2 (IBattlegearSheathed/IOffhandWield) sem o mod — metodos preservados sem interface; onBlockStartBreak (gate criativo 1.7) sem hook moderno, omitido; permissao via hero.hasPermission (padrao das armas do port; SHHelper.hasPermission nao existe no port); hasSubtypes/isFull3D sem equivalente; getAttributeModifiers vira ItemAttributeModifiers (component) no ctor.
public class ItemCapsShield extends ItemUntextured implements IPunchWeapon, MessageItemTrigger.IItemDataCallback, IAnimatedItem, ShieldInfoProvider {
   public static final String TAG_STEALTH = "Stealth";
   public static final String TAG_EM = "Electromagnetic";
   public static final String KEY = "SHIELD_THROW";

   public ItemCapsShield() {
      super(
         new Item.Properties()
            .durability(1561)
            .stacksTo(1)
            .attributes(
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.ATTACK_DAMAGE,
                     new AttributeModifier(ResourceLocation.fromNamespaceAndPath("fiskheroes", "weapon_modifier"), 6.0, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.MAINHAND
                  )
                  .build()
            )
      );
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.CAPS_SHIELD;
   }

   // fiel: applyItemAnimations original adaptado (ModelBiped→HumanoidModel; campo do original: braço esquerdo erguido ao bloquear)
   @net.neoforged.api.distmarker.OnlyIn(net.neoforged.api.distmarker.Dist.CLIENT)
   @Override
   public void applyItemAnimations(
      net.minecraft.client.model.HumanoidModel<?> model,
      LivingEntity entity,
      ItemStack stack,
      net.minecraft.world.phys.Vec3 motion,
      net.minecraft.world.phys.Vec3 look,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch,
      float aiming
   ) {
      if (entity instanceof Player player && player.isUsingItem()) {
         model.leftArm.xRot -= 1.1424779F;
         model.leftArm.yRot = -0.9F;
      }
   }

   @Override
   public ShieldInfo getShieldInfo(ItemStack stack) {
      return ShieldInfo.DEFAULT;
   }

   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, context, tooltip, flag);
      if (isElectromagnetic(stack)) {
         tooltip.add(Component.translatable("tooltip.shield.electromagnetic"));
      }
   }

   // fiel: onBlockStartBreak original omitido (sem hook no 1.21.1) — ver NOTA no cabecalho

   public boolean renderSheathed(boolean back) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, Player player) {
      return false;
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return 72000;
   }

   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BLOCK;
   }

   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      Hero hero = HeroTracker.get(player);
      if (Vars.SHIELD_COOLDOWN.get(player) == 0 && hero != null && hero.hasPermission(player, "USE_SHIELD")) {
         player.startUsingItem(hand);
      }

      return InteractionResultHolder.pass(stack);
   }

   // fiel: onEntitySwing original (sem hook na API de itens 1.21.1 — API preservada, como ItemGun)
   public boolean onEntitySwing(LivingEntity entity, ItemStack stack) {
      if (entity.level().isClientSide()
         && FiskHeroes.proxy.isClientPlayer(entity)
         && CooldownContainer.Cooldown.SHIELD_THROW.available(entity)) {
         Hero hero = HeroTracker.get(entity);
         if (hero != null) {
            ModifierEntry e = hero.getEnabledModifier(entity, Modifier.SHIELD_THROWING);
            if (e != null && hero.isKeyPressed(entity, KEY)) {
               this.sendToServer(stack, buf -> {
               });
               e.broadcastSoundAtEntity(entity, SoundTrigger.THROW);
               CooldownContainer.Cooldown.SHIELD_THROW.set(entity, e);
            }
         }
      }

      return false;
   }

   @Override
   public void receive(Player sender, ItemStack stack, ByteBuf buf) {
      if (!sender.level().isClientSide()) {
         HeroIteration iter = HeroTracker.iter(sender);
         if (iter != null) {
            ModifierEntry e = iter.hero.getEnabledModifier(sender, Modifier.SHIELD_THROWING);
            if (e != null) {
               EntityThrownShield thrown = new EntityThrownShield(SHEntities.THROWN_SHIELD.get(), sender.level());
               thrown.initThrow(sender, iter, stack.copy(), e.get(PowerProperty.CAN_DO_GRIEFING));
               sender.level().addFreshEntity(thrown);
               sender.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
         }
      }
   }

   @Override
   public int getEnchantmentValue() {
      return 10;
   }

   @Override
   public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
      return repairCandidate.is(ModItems.vibraniumIngot) || super.isValidRepairItem(stack, repairCandidate);
   }

   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
      return true;
   }

   @Override
   public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
      if (state.getDestroySpeed(level, pos) != 0.0F) {
         stack.hurtAndBreak(2, miner, EquipmentSlot.MAINHAND);
      }

      return true;
   }

   // fiel: isElectromagnetic/setElectromagnetic originais via CUSTOM_DATA (tag "Electromagnetic")
   public static boolean isElectromagnetic(ItemStack stack) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      return data != null && data.copyTag().getBoolean(TAG_EM);
   }

   public static ItemStack setElectromagnetic(ItemStack stack, boolean electromagnetic) {
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(setElectromagneticTag(stack, electromagnetic)));
      return stack;
   }

   private static net.minecraft.nbt.CompoundTag setElectromagneticTag(ItemStack stack, boolean electromagnetic) {
      CustomData data = stack.get(DataComponents.CUSTOM_DATA);
      net.minecraft.nbt.CompoundTag tag = data != null ? data.copyTag() : new net.minecraft.nbt.CompoundTag();
      tag.putBoolean(TAG_EM, electromagnetic);
      return tag;
   }
}
