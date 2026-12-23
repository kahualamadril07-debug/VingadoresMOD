package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.Level;

public class BlockWeaponCrate extends Block {
   private static final Map<ItemStack, Float> DROPS = new HashMap<>();
   private IIcon iconSide;

   public BlockWeaponCrate() {
      super(com.fiskmods.heroes.common.compat.Material.props(com.fiskmods.heroes.common.compat.Material.iron));
      this.setHarvestLevel("pickaxe", 2);
   }

   public ArrayList<ItemStack> getDrops(Level world, int x, int y, int z, int metadata, int fortune) {
      ArrayList<ItemStack> list = new ArrayList<>();
      list.add(FiskMath.getWeighted(world.random, DROPS).copy());
      return list;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(int side, int metadata) {
      return side != 0 && side != 2 && side != 3 ? this.blockIcon : this.iconSide;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon(this.getTextureName() + "_0");
      this.iconSide = iconRegister.registerIcon(this.getTextureName() + "_1");
   }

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
      DROPS.put(new ItemStack(ModItems.swordBlade, 1, 0), 1.0F);
      DROPS.put(new ItemStack(ModItems.swordBlade, 1, 1), 1.0F);
      DROPS.put(new ItemStack(ModItems.rifleBase), 0.75F);
   }
}
