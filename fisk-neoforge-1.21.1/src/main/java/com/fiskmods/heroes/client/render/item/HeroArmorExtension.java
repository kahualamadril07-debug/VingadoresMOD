// Port fiel do ItemHeroArmor.getArmorModel original 1.7.10 (Fase 6r) - modelo do traje por slot.
// NOTA (1.21.1): o hook do NeoForge (IClientItemExtensions.getArmorModel) nao
// recebe a entidade - os campos de pose/dual dependentes da entidade do
// original (isChild/sneak/heldItem/bow/block e o ramo Battlegear) ficam
// omitidos: o HumanoidModel.setupAnim vanilla cobre a pose a partir da
// entidade/modelo retornado; HeroRenderer.get recebe entidade null (DEFAULT
// p/ vanity nao se aplica, como no getArmorModel de displays do original).
package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class HeroArmorExtension implements IClientItemExtensions {
   private final BuiltinItemRenderer renderer;

   public HeroArmorExtension(BuiltinItemRenderer renderer) {
      this.renderer = renderer;
   }

   @Override
   public BlockEntityWithoutLevelRenderer getCustomRenderer() {
      return this.renderer;
   }

   @Override
   public HumanoidModel<?> getArmorModel(EquipmentSlot slot, ItemStack stack, HumanoidModel<?> model) {
      HeroRenderer renderer = HeroRenderer.get(ItemHeroArmor.get(stack), null);
      renderer.bakeModel();
      ModelBipedMultiLayer m = renderer.model;
      int armorSlot = switch (slot) {
         case HEAD -> 0;
         case CHEST -> 1;
         case LEGS -> 2;
         case FEET -> 3;
         default -> 0;
      };
      m.armorSlot = armorSlot;
      m.renderer = renderer;
      renderer.setupRenderLayers(m, armorSlot);
      return m;
   }
}
