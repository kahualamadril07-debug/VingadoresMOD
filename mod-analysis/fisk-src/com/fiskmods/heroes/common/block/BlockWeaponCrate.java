package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.FiskMath;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockWeaponCrate extends Block {
   private static final Map<ItemStack, Float> DROPS = new HashMap<>();
   private IIcon iconSide;

   public BlockWeaponCrate() {
      super(Material.field_151573_f);
      this.setHarvestLevel("pickaxe", 2);
   }

   public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
      ArrayList<ItemStack> list = new ArrayList<>();
      list.add(FiskMath.getWeighted(world.field_73012_v, DROPS).func_77946_l());
      return list;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      return side != 0 && side != 2 && side != 3 ? this.field_149761_L : this.iconSide;
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      this.field_149761_L = iconRegister.func_94245_a(this.func_149641_N() + "_0");
      this.iconSide = iconRegister.func_94245_a(this.func_149641_N() + "_1");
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
