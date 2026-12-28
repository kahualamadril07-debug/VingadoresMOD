package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.item.IScrollAction;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

// fiel: ItemCompoundBow original (1.7.10) integral — arco composto: so saca com flecha no quiver e arco nao quebrado; tiro via ItemTrickArrow.getType(arrow).shoot com charge por BOW_DRAWBACK (30), sons bow + ITEM_BOW_SHOOT acima de 50%; scroll do mouse cicla Vars.SELECTED_ARROW (0..4) com quiver equipado; flag Broken em CUSTOM_DATA; dano +4, durabilidade 1500, reparo com graveto, enchantability 10
// NOTA (1.21.1): extends BowItem (use/releaseUsing modernos; getUseDuration 72000 herdado); som random.bow vira SoundEvents.ARROW_SHOOT; o encantamento SHEnchantments.infinity (Bottomless custom, datapack F7) vira Enchantments.INFINITY vanilla via lookupOrThrow; interfaces battlegear2 (IBattlegearSheathed/IOffhandWield) sem o mod — metodos preservados sem interface; onBlockStartBreak (gate criativo 1.7) sem hook moderno, omitido; icones quebrado/normal via assets F6; setHasSubtypes sem equivalente (padrao ItemCapsShield).
public class ItemCompoundBow extends BowItem implements IPunchWeapon, IScrollAction {
   public ItemCompoundBow() {
      super(
         new Item.Properties()
            .durability(1500)
            .stacksTo(1)
            .attributes(
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.ATTACK_DAMAGE,
                     new AttributeModifier(ResourceLocation.fromNamespaceAndPath("fiskheroes", "weapon_modifier"), 4.0, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.MAINHAND
                  )
                  .build()
            )
      );
   }

   // fiel: hasScrollAction original (cliente) — sneaking OU (heroi com ARCHERY habilitado + tecla QUIVER_CYCLE), e quiver equipado
   @Override
   @OnlyIn(Dist.CLIENT)
   public boolean hasScrollAction(Player player, ItemStack stack) {
      Hero hero;
      return (
            player.isCrouching()
               || (hero = HeroTracker.get(player)) != null && hero.hasEnabledModifier(player, Modifier.ARCHERY) && hero.isKeyPressed(player, "QUIVER_CYCLE")
         )
         && QuiverHelper.getEquippedQuiver(player) != null;
   }

   // fiel: onScroll original (cliente) — cicla a flecha selecionada entre 0 e 4
   @Override
   @OnlyIn(Dist.CLIENT)
   public void onScroll(Player player, ItemStack stack, int scroll) {
      byte b = Vars.SELECTED_ARROW.get(player);
      b = (byte)(b - scroll);

      while (b < 0) {
         b = (byte)(b + 5);
      }

      while (b >= 5) {
         b = (byte)(b - 5);
      }

      Vars.SELECTED_ARROW.set(player, b).sync();
   }

   // fiel: IBattlegearSheathed.renderSheathed — interface battlegear2 sem o mod no port, metodo preservado
   public boolean renderSheathed(boolean back) {
      return false;
   }

   // fiel: IOffhandWield.isOffhandWieldable — interface battlegear2 sem o mod no port, metodo preservado
   public boolean isOffhandWieldable(ItemStack stack, Player player) {
      return false;
   }

   // fiel: func_77624_a (addInformation) original — tooltip de quebrado
   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      if (isBroken(stack)) {
         tooltip.add(Component.translatable("tooltip.bow.broken").withStyle(ChatFormatting.ITALIC));
      }
   }

   // fiel: func_77615_a (onPlayerStoppedUsing) original — dispara a trick arrow do quiver
   @Override
   public void releaseUsing(ItemStack stack, Level level, LivingEntity entityLiving, int timeCharged) {
      if (entityLiving instanceof Player player) {
         ItemStack arrow = QuiverHelper.getArrowToFire(player);
         if (arrow != null) {
            int duration = this.getUseDuration(stack, entityLiving) - timeCharged;
            float f = duration / ArmorAttribute.BOW_DRAWBACK.get(entityLiving, 30.0F);
            f = Math.min((f * f + f * 2.0F) / 3.0F, 1.0F);
            if (f >= 0.1F) {
               level.playSound(null, player.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F / (level.random.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
               if (f > 0.5F) {
                  level.playSound(null, player.blockPosition(), SHSounds.ITEM_BOW_SHOOT.getEvent(), SoundSource.PLAYERS, f, 1.0F / (level.random.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
               }

               EntityTrickArrow entity;
               if ((entity = ItemTrickArrow.getType(arrow).shoot(level, player, null, stack, arrow, f)) != null) {
                  // fiel: stack.damageItem(1, player) — slot da mao em uso no moderno
                  stack.hurtAndBreak(1, player, player.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                  if (!player.getAbilities().instabuild) {
                     ItemStack quiverStack = QuiverHelper.getEquippedQuiver(player);
                     if (quiverStack != null) {
                        int i = quiverStack.getEnchantmentLevel(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.INFINITY));
                        if (i > 0 && level.random.nextFloat() < 0.1F * i) {
                           entity.setTrickPickupStatus(2);
                           return;
                        }
                     }

                     QuiverHelper.getQuiverInventory(player).consumeArrowItemStack();
                  }
               }
            }
         }
      }
   }

   // fiel: func_77659_a (onItemRightClick) original — so saca com flecha no quiver e arco nao quebrado
   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      ItemStack arrow = QuiverHelper.getArrowToFire(player);
      if (arrow != null && !isBroken(stack)) {
         player.startUsingItem(hand);
         return InteractionResultHolder.consume(stack);
      }

      return InteractionResultHolder.pass(stack);
   }

   // fiel: func_77619_b (getItemEnchantability) original
   @Override
   public int getEnchantmentValue() {
      return 10;
   }

   // fiel: func_82789_a (isRepairable) original — graveto repara
   @Override
   public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
      return repairCandidate.is(Items.STICK) || super.isValidRepairItem(stack, repairCandidate);
   }

   // fiel: func_77644_a (hitEntity) original
   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
      return true;
   }

   // fiel: func_150894_a (onBlockDestroyed) original — dano 2 ao minerar bloco com dureza != 0
   @Override
   public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
      if (state.getDestroySpeed(level, pos) != 0.0F) {
         stack.hurtAndBreak(2, miner, EquipmentSlot.MAINHAND);
      }

      return true;
   }

   // fiel: setBroken original (tag NBT "Broken" — CUSTOM_DATA no 1.21.1)
   public static ItemStack setBroken(ItemStack stack, boolean broken) {
      CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      tag.putBoolean("Broken", broken);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      return stack;
   }

   // fiel: isBroken original
   public static boolean isBroken(ItemStack stack) {
      return stack.has(DataComponents.CUSTOM_DATA)
         && stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean("Broken");
   }
}
