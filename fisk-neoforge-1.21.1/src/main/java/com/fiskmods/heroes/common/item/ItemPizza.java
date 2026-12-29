package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.model.IAnimatedItem;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

// fiel: ItemPizza original (1.7.10) integral — item-bloco da pizza (simples/caixa) com colocação
// customizada (1.7): neve fina vira topo sem deslocar; videira/grama curta/arbusto morto recebem a
// pizza na própria célula; demais blocos deslocam pela face clicada. Nome ".empty" p/ caixa vazia
// (dano > 7), tooltip com as linhas da pizza e animação HOLD_PIZZA.
// NOTA (1.21.1): setHasSubtypes(boxed?4:1)/setNoRepair/setMaxDamage(0) viram os padrões modernos
// (sem durabilidade = sem barra de dano; variantes criativas por dano = evento F7). O onPostPlace
// (func_149714_e) do original é omitido: nenhum dos dois blocos sobrescreve o gancho.
public class ItemPizza extends BlockItem implements IAnimatedItem {
   public static final String TAG_PIZZA = "Pizza";
   public final boolean isBoxed; // fiel: flag boxed do original

   public ItemPizza(Block block, boolean boxed) {
      super(block, new Item.Properties());
      this.isBoxed = boxed;
   }

   @Override
   public DefaultAnimation getAnimationType(ItemStack stack) {
      return DefaultAnimation.PIZZA;
   }

   @Override
   public void applyItemAnimations(
      HumanoidModel<?> model,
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
      model.rightArm.xRot -= (float) (Math.PI / 10);
   }

   // fiel: func_77667_c (nome na mão) — caixa com dano > 7 (vazia) ganha o sufixo ".empty"
   @Override
   public Component getName(ItemStack stack) {
      return Component.translatable(this.getDescriptionId(stack) + (this.isBoxed && stack.getDamageValue() > 7 ? ".empty" : ""));
   }

   // fiel: addInformation (tooltip) — linhas de efeito/ingredientes da pizza embutida
   @OnlyIn(Dist.CLIENT)
   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      Pizza pizza = get(stack);
      if (pizza != null) {
         pizza.addInformation(tooltip);
      }
   }

   // fiel: func_77648_a (onItemUse) — colocação customizada da pizza (ver nota da classe)
   @Override
   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      if (level.isClientSide()) {
         return InteractionResult.SUCCESS;
      }

      Player player = context.getPlayer();
      ItemStack stack = context.getItemInHand();
      BlockPos pos = context.getClickedPos();
      Direction side = context.getClickedFace();
      BlockState clickedState = level.getBlockState(pos);
      Block clickedBlock = clickedState.getBlock();
      if (clickedBlock == Blocks.SNOW && clickedState.getValue(SnowLayerBlock.LAYERS) == 1) {
         side = Direction.UP;
      } else if (clickedBlock != Blocks.VINE && clickedBlock != Blocks.SHORT_GRASS && clickedBlock != Blocks.DEADBUSH) {
         pos = pos.relative(side);
      }

      if (player == null || !player.mayUseItemAt(pos, side, stack)) {
         return InteractionResult.PASS;
      }

      if (stack.isEmpty()) {
         return InteractionResult.PASS;
      }

      Block block = this.getBlock();
      BlockHitResult hit = new BlockHitResult(context.getClickLocation(), side, pos, false);
      BlockState placedState = block.getStateForPlacement(new BlockPlaceContext(player, context.getHand(), stack, hit));
      BlockState existing = level.getBlockState(pos);
      // fiel: func_147472_a (canPlace) — célula substituível, mesmo bloco ou suporte válido
      if (placedState != null && (existing.canBeReplaced() || existing.getBlock() == block || placedState.canSurvive(level, pos))) {
         if (level.setBlock(pos, placedState, 3)) {
            if (level.getBlockState(pos).getBlock() == block) {
               block.setPlacedBy(level, pos, placedState, player, stack);
            }

            SoundType soundType = placedState.getSoundType(level, pos, player);
            level.playSound(player, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, soundType.getPlaceSound(), (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
            stack.shrink(1);
         }
      }

      return InteractionResult.SUCCESS;
   }

   // fiel: ItemPizza.get original — leitura da tag "Pizza" (CUSTOM_DATA no 1.21.1)
   public static Pizza get(ItemStack stack) {
      net.minecraft.world.item.component.CustomData data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
      return data != null ? Pizza.readFromNBT(data.copyTag().getCompound("Pizza")) : null;
   }

   public static ItemStack set(ItemStack stack, Pizza pizza) {
      if (pizza != null) {
         net.minecraft.world.item.component.CustomData data = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY);
         net.minecraft.nbt.CompoundTag nbt = data.copyTag();
         net.minecraft.nbt.CompoundTag pizzaTag = new net.minecraft.nbt.CompoundTag();
         pizza.writeToNBT(pizzaTag);
         nbt.put(TAG_PIZZA, pizzaTag);
         stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(nbt));
      }

      return stack;
   }
}
