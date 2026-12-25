package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

/** Port fiel de BlockWeaponCrate (1.7.10). DROPS originais preservados (drop ponderado fiel na fase 3). */
public class BlockWeaponCrate extends Block {
   public static final Map<ItemStack, Float> DROPS = new HashMap<>();

   public BlockWeaponCrate() {
      this(-1.0F, -1.0F);
   }

   public BlockWeaponCrate(float hardness, float resistance) {
      super(Material.props(Material.ground, hardness, resistance, -1.0F, SoundType.STONE));
   }

   public BlockWeaponCrate setHarvestLvl(String toolClass, int level) {
      return this;
   }

   // fiel a register(): tabela de drops ponderados original (todos os valores preservados)
   public static void register() {
      DROPS.put(new ItemStack(ModItems.tacticalTonfa), 1.0F);
      DROPS.put(new ItemStack(ModItems.boStaff), 1.0F);
      DROPS.put(new ItemStack(ModItems.captainAmericasShield), 0.75F);
      DROPS.put(new ItemStack(ModItems.chronosRifle), 0.25F);
      DROPS.put(new ItemStack(ModItems.coldGun), 1.0F);
      DROPS.put(new ItemStack(ModItems.compoundBow), 1.0F);
      DROPS.put(new ItemStack(ModItems.katana), 1.0F);
      DROPS.put(new ItemStack(ModItems.chokuto), 1.0F);
      DROPS.put(new ItemStack(ModItems.scimitar), 1.0F);
      DROPS.put(new ItemStack(ModItems.grapplingGun), 1.0F);
      DROPS.put(new ItemStack(ModItems.heatGun), 1.0F);
      DROPS.put(new ItemStack(ModItems.quiver), 1.0F);
      DROPS.put(new ItemStack(ModItems.ripsGun), 0.5F);
      DROPS.put(new ItemStack(ModItems.ruptureScythe), 0.75F);
      DROPS.put(new ItemStack(ModItems.desertEagle), 1.5F);
      DROPS.put(new ItemStack(ModItems.beretta93r), 1.5F);
      DROPS.put(new ItemStack(ModItems.gunBase), 1.0F);
      DROPS.put(new ItemStack(ModItems.handle), 2.0F);
   }
}
