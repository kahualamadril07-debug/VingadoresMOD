package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.util.SaveHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

// fiel: ItemTrickArrow original (1.7.10) integral — ItemFood por tipo: comer dispara o onEaten do ArrowType
// com a entrega fiel dos resultados; item embutido na flecha (ArrowItem) serializado no stack
// NOTA (1.21.1): o SaveHelper.getOrCreateTag do stub não persistia (cópia desconectada) — a chave ArrowItem
// migra p/ CUSTOM_DATA (molde ItemCapsShield). Ícones/cores por passe (getItemIcon/getColor/registerIcons)
// viram modelo/tints (assets F6) e os subitens da aba criativa aguardam o evento de registro (F7);
// ArrowType.addInformation/getListItems/getPageLink ainda não existem no ArrowType do port (lote arrowtype).
public class ItemTrickArrow extends Item implements IItemListEntry {
   public static final String NO_ENTITY = "NoEntity";

   public ItemTrickArrow() {
      super(new Item.Properties().food(new FoodProperties.Builder().nutrition(0).saturationModifier(0.0F).alwaysEdible().build()));
   }

   // fiel: getType original — tipo pelo valor de dano do stack
   public static ArrowType getType(ItemStack stack) {
      return ArrowType.getArrowById(stack.getDamageValue());
   }

   // fiel: getItem original — item embutido, com a migração FireworksItem -> ArrowItem na leitura
   public static ItemStack getItem(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         CustomData data = stack.get(DataComponents.CUSTOM_DATA);
         if (data != null) {
            CompoundTag tag = data.copyTag();
            if (tag.contains("FireworksItem")) {
               tag.put("ArrowItem", tag.getCompound("FireworksItem"));
               tag.remove("FireworksItem");
               stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }

            if (tag.contains("ArrowItem")) {
               return SaveHelper.loadItemStack(tag.getCompound("ArrowItem"));
            }
         }
      }

      return null;
   }

   // fiel: setItem original — null remove o item embutido; senão grava a cópia serializada
   public static void setItem(ItemStack stack, ItemStack item) {
      if (item == null) {
         CustomData data = stack.get(DataComponents.CUSTOM_DATA);
         if (data != null) {
            CompoundTag tag = data.copyTag();
            if (tag.contains("ArrowItem")) {
               tag.remove("ArrowItem");
               stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }
         }
      } else {
         CustomData data = stack.get(DataComponents.CUSTOM_DATA);
         CompoundTag tag = data != null ? data.copyTag() : new CompoundTag();
         tag.put("ArrowItem", SaveHelper.saveItemStack(item));
         stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      }
   }

   // fiel: func_77659_a (onItemRightClick) — só tipos comestíveis começam a comer
   @Override
   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (getType(stack).isEdible(stack, player)) {
         player.startUsingItem(hand);
         return InteractionResultHolder.success(stack);
      }

      return InteractionResultHolder.pass(stack);
   }

   // fiel: func_77654_b (onItemUseFinish) — stats/arroto se o uso for EAT; onEaten do tipo com a entrega
   // fiel (result[0] assume a mão se o stack esvaziar; demais resultados vão p/ o inventário)
   @Override
   public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
      if (!(entity instanceof Player player)) {
         return stack;
      }

      ArrowType type = getType(stack);
      if (this.getUseAnimation(stack) == UseAnim.EAT) {
         player.getFoodData().eat(type.getHealAmount(stack), type.getSaturationModifier(stack));
         level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
      }

      ItemStack[] result = type.onEaten(stack, level, player);
      if (!player.getAbilities().instabuild) {
         if (result.length > 0) {
            for (int i = 1; i < result.length; i++) {
               player.getInventory().add(result[i]);
            }

            stack.shrink(1);
            if (stack.isEmpty()) {
               return result[0];
            }

            player.getInventory().add(result[0]);
         } else {
            stack.shrink(1);
         }
      }

      return stack;
   }

   // fiel: func_77661_b (getItemUseAction)
   @Override
   public UseAnim getUseAnimation(ItemStack stack) {
      return getType(stack).getItemUseAction(stack);
   }

   // fiel: func_77626_a (getMaxItemUseDuration)
   @Override
   public int getUseDuration(ItemStack stack, LivingEntity entity) {
      return getType(stack).getMaxItemUseDuration(stack);
   }

   // fiel: func_77624_a (addInformation) — NOTA: o addInformation por tipo ainda não existe no ArrowType
   // do port (lote arrowtype); a linha NoEntity (avançado) é fiel
   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, context, tooltip, flag);
      if (flag.isAdvanced()) {
         CustomData data = stack.get(DataComponents.CUSTOM_DATA);
         if (data != null && data.copyTag().getBoolean(NO_ENTITY)) {
            tooltip.add(Component.translatable("tooltip.trickArrow.noEntity").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
         }
      }
   }

   // fiel: func_77667_c (nome por tipo)
   @Override
   public Component getName(ItemStack stack) {
      return Component.translatable("item.arrow_" + getType(stack).getRegistryName().getPath());
   }

   // fiel: hasEffect(stack, pass) — NOTA: os passes 1.7 viram o foil único moderno (passe 0)
   @Override
   public boolean isFoil(ItemStack stack) {
      return getType(stack).hasEffect(stack, 0);
   }

   // fiel: getListItems (livro) — NOTA: ArrowType.getListItems ainda não existe no port (GUI do livro F7)
   @Override
   public void getListItems(Item item, CreativeModeTab tab, List list) {
   }

   // fiel: getPageLink (livro) — NOTA: idem no ArrowType do port
   @Override
   public String getPageLink(ItemStack stack) {
      return "";
   }
}
