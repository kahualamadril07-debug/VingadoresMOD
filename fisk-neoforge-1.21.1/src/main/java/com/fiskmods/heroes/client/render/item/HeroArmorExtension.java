// Port fiel do ItemHeroArmor.getArmorModel original 1.7.10 (Fase 6r) - modelo do traje por slot.
// NOTA (1.21.1): no NeoForge 1.21.1 o hook e IClientItemExtensions.
// getHumanoidArmorModel(entity, stack, slot, original) - recebe a entidade,
// entao os campos de pose/dual do original sao portados fiéis; so o ramo
// Battlegear (integracao com outro mod, FiskHeroes.isBattlegearLoaded) fica
// omitido.
package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class HeroArmorExtension implements IClientItemExtensions {
   private final BuiltinItemRenderer renderer;

   public HeroArmorExtension(BuiltinItemRenderer renderer) {
      this.renderer = renderer;
   }

   // NOTA: sem @Override — o cache incremental do CI compilou contra um jar de
   // artefatos sem este metodo no default da interface (F6t); a sobrescrita segue
   // implicita onde o metodo existe (todas as versoes reais 21.1.x).
   public BlockEntityWithoutLevelRenderer getCustomRenderer() {
      return this.renderer;
   }

   @Override
   public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
      HeroRenderer renderer = HeroRenderer.get(ItemHeroArmor.get(stack), entity);
      renderer.bakeModel();
      ModelBipedMultiLayer model = renderer.model;
      int slot = switch (equipmentSlot) {
         case HEAD -> 0;
         case CHEST -> 1;
         case LEGS -> 2;
         case FEET -> 3;
         default -> 0;
      };
      model.armorSlot = slot;
      model.renderer = renderer;
      renderer.setupRenderLayers(model, slot);
      ItemStack heldItem = entity.getItemInHand(InteractionHand.MAIN_HAND);
      model.sneak = entity.isCrouching();
      model.isRiding = entity.isPassenger();
      model.isChild = entity.isBaby();
      model.itemRight = !heldItem.isEmpty() ? 1 : 0;
      model.itemLeft = IDualItem.test(heldItem) ? 1 : 0;
      if (entity instanceof Player player) {
         boolean usingItem = !heldItem.isEmpty() && player.isUsingItem();
         model.aimedBow = usingItem && heldItem.getUseAnimation() == UseAnim.BOW;
         model.itemRight = usingItem && heldItem.getUseAnimation() == UseAnim.BLOCK ? 3 : model.itemRight;
         model.itemLeft = usingItem && IDualItem.test(heldItem) && heldItem.getUseAnimation() == UseAnim.BLOCK ? 3 : model.itemLeft;
         // NOTA: ramo Battlegear (FiskHeroes.isBattlegearLoaded) omitido - integracao com outro mod
      } else {
         model.aimedBow = false;
      }

      return model;
   }
}
