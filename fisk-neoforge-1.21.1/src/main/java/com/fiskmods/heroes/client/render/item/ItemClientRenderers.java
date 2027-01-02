package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.render.item.weapon.RenderItemBeretta93R;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemBoStaff;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemCapsShield;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemChronosRifle;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemColdGun;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemCompoundBow;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemDesertEagle;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemGrapplingGun;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemHeatGun;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemRipHuntersGun;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemRuptureScythe;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemScimitar;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemSword;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemTonfa;
import com.fiskmods.fisktag.client.render.item.RenderItemFTWeapon;
import com.fiskmods.fisktag.common.item.FTItems;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Registro dos renderers de item (fiel a ClientProxy.registerItemRenderers
 * do 1.7.10): mapeia cada item ao seu BuiltinItemRenderer via
 * RegisterClientExtensionsEvent. Os modelos JSON correspondentes usam o
 * parent builtin/entity, condicao para o ItemRenderer despachar ao renderer
 * customizado.
 *
 * <p>NOTAS (adiamentos desta fase):</p>
 * <ul>
 *   <li>mini_suit: o original desenhava o jogador fake (ClientRenderHandler
 *       .fakePlayer, ainda ausente no port) — sem renderer ate o lote hero.</li>
 *   <li>display_case: o port de ItemDisplayCase nao tem o casing (limites por
 *       material) — sem renderer ate o lote block completar o item.</li>
 *   <li>EQUIPPED_SUIT de varios renderers nao tem equivalente builtin
 *       (camada de render do jogador, lote hero).</li>
 * </ul>
 */
public final class ItemClientRenderers {

   private ItemClientRenderers() {
   }

   private static IClientItemExtensions ext(BuiltinItemRenderer renderer) {
      return new IClientItemExtensions() {
         @Override
         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return renderer;
         }
      };
   }

   private static Item resolve(Item direct, String id) {
      if (direct != null && direct != Items.AIR) {
         return direct;
      }
      return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("fiskheroes", id));
   }

   private static void reg(RegisterClientExtensionsEvent event, BuiltinItemRenderer renderer, Item direct, String id) {
      Item item = resolve(direct, id);
      if (item != null) {
         event.registerItem(ext(renderer), item);
      }
   }

   private static void regBlock(RegisterClientExtensionsEvent event, BuiltinItemRenderer renderer, Block block, String id) {
      reg(event, renderer, block != null ? block.asItem() : null, id);
   }

   /** Fiel: ClientProxy.registerItemRenderers (1.7.10), mesma ordem e mapeamento. */
   public static void register(RegisterClientExtensionsEvent event) {
      if (ModItems.heroArmor != null) {
         String[] pieces = new String[]{"helmet", "chestplate", "leggings", "boots"};
         for (int i = 0; i < ModItems.heroArmor.length; i++) {
            Item item = resolve(ModItems.heroArmor[i], "superhero_" + pieces[i]);
            if (item != null) {
               // fiel (Fase 6r): mesmo renderer de item + hook de modelo de armadura (getArmorModel original)
               event.registerItem(new HeroArmorExtension(RenderItemCharged.ChargeType.TACHYON.wrap(RenderItemSuperheroArmor.INSTANCE.renderer())), item);
            }
         }
      }
      reg(event, RenderItemFlashRing.INSTANCE.renderer(), ModItems.flashRing, "flash_ring");
      reg(event, RenderItemCompoundBow.INSTANCE.renderer(), ModItems.compoundBow, "compound_bow");
      reg(event, RenderItemHighlighted.QUIVER.renderer(), ModItems.quiver, "quiver");
      reg(event, RenderItemCapsShield.INSTANCE.renderer(), ModItems.captainAmericasShield, "captain_americas_shield");
      reg(event, RenderItemSword.KATANA.renderer(), ModItems.katana, "katana");
      reg(event, RenderItemSword.CHOKUTO.renderer(), ModItems.chokuto, "chokuto");
      reg(event, RenderItemFTWeapon.INSTANCE.renderer(), FTItems.weapon, "weapon");
      reg(event, RenderItemScimitar.INSTANCE.renderer(), ModItems.scimitar, "scimitar");
      reg(event, RenderItemTonfa.INSTANCE.renderer(), ModItems.tacticalTonfa, "tactical_tonfa");
      reg(event, RenderItemBoStaff.INSTANCE.renderer(), ModItems.boStaff, "bo_staff");
      reg(event, RenderItemRuptureScythe.INSTANCE.renderer(), ModItems.ruptureScythe, "ruptures_scythe");
      reg(event, RenderItemColdGun.INSTANCE.renderer(), ModItems.coldGun, "cold_gun");
      reg(event, RenderItemHeatGun.INSTANCE.renderer(), ModItems.heatGun, "heat_gun");
      reg(event, RenderItemRipHuntersGun.INSTANCE.renderer(), ModItems.ripsGun, "rip_hunters_gun");
      reg(event, RenderItemChronosRifle.INSTANCE.renderer(), ModItems.chronosRifle, "chronos_rifle");
      reg(event, RenderItemGrapplingGun.INSTANCE.renderer(), ModItems.grapplingGun, "grappling_gun");
      reg(event, RenderItemDesertEagle.INSTANCE.renderer(), ModItems.desertEagle, "desert_eagle");
      reg(event, RenderItemBeretta93R.INSTANCE.renderer(), ModItems.beretta93r, "beretta_93r");
      // NOTA: mini_suit adiado (fakePlayer) — ver javadoc da classe
      reg(event, RenderItemCharged.ChargeType.TACHYON.wrap(RenderItemTachyonPrototype.INSTANCE.renderer()), ModItems.tachyonPrototype, "tachyon_prototype");
      reg(event, RenderItemCharged.ChargeType.TACHYON.wrap(RenderItemTachyonDevice.INSTANCE.renderer()), ModItems.tachyonDevice, "tachyon_device");
      reg(event, RenderItemCharged.ChargeType.SUBATOMIC.wrap(null), ModItems.subatomicBattery, "subatomic_battery");
      // NOTA: display_case adiado (casing) — ver javadoc da classe
      reg(event, RenderItemGameboii.INSTANCE.renderer(), ModItems.gameboii, "gameboii");
      reg(event, RenderItemSmall.DRIVE.renderer(), ModItems.suitDrive, "suit_data_drive");
      reg(event, RenderItemSmall.BULLET.renderer(), ModItems.bullet, "bullet");
      reg(event, RenderItemHighlighted.AMMO_BAG.renderer(), ModItems.ammoBag, "ammo_bag");
      regBlock(event, RenderItemSuitFabricator.NORMAL.renderer(), ModBlocks.suitFabricator, "suit_fabricator");
      regBlock(event, RenderItemSuitFabricator.COSMIC.renderer(), ModBlocks.cosmicFabricator, "cosmic_suit_fabricator");
      regBlock(event, RenderItemTreadmill.INSTANCE.renderer(), ModBlocks.treadmill, "treadmill");
      regBlock(event, RenderItemDisplayStand.INSTANCE.renderer(), ModBlocks.displayStand, "display_stand");
      regBlock(event, RenderItemDisplayStand.INSTANCE.renderer(), ModBlocks.glassDisplayStand, "glass_display_stand");
      regBlock(event, RenderItemDisplayStand.INSTANCE.renderer(), ModBlocks.clayDisplayStand, "clay_display_stand");
      regBlock(event, RenderItemDisplayStand.INSTANCE.renderer(), ModBlocks.woodDisplayStand, "wood_display_stand");
      regBlock(event, RenderItemDisplayHologram.INSTANCE.renderer(), ModBlocks.displayHologram, "holographic_display_stand");
      regBlock(event, RenderItemPizza.INSTANCE.renderer(), ModBlocks.pizza, "pizza");
      regBlock(event, RenderItemPizzaBox.INSTANCE.renderer(), ModBlocks.boxedPizza, "boxed_pizza");
      regBlock(event, RenderItemBulletPress.INSTANCE.renderer(), ModBlocks.bulletPress, "bullet_press");
   }
}
