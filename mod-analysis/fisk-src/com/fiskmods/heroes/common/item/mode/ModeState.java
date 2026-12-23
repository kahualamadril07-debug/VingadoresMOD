package com.fiskmods.heroes.common.item.mode;

import com.fiskmods.heroes.client.hud.HudElementItemModeDial;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.proxy.ClientProxy;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.function.BiPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;

public class ModeState<T extends Enum<T>> {
   public static final String TAG_MODE = "Mode";
   private final T[] values;
   private final BiPredicate<EntityPlayer, ItemStack> predicate;
   public int color;
   public int iconX;
   public int iconY;
   @SideOnly(Side.CLIENT)
   private HudElementItemModeDial hud;

   public ModeState(T[] array, BiPredicate<EntityPlayer, ItemStack> p) {
      this.values = array;
      this.predicate = p;
      if (FMLCommonHandler.instance().getSide().isClient()) {
         this.initClient();
      }
   }

   @SideOnly(Side.CLIENT)
   private void initClient() {
      this.hud = new HudElementItemModeDial(Minecraft.func_71410_x(), this);
      ClientProxy.guiOverlay.add(this.hud);
   }

   @SideOnly(Side.CLIENT)
   public HudElementItemModeDial getHud() {
      return this.hud;
   }

   public ModeState<T> set(int c, int x, int y) {
      this.color = c;
      this.iconX = x;
      this.iconY = y;
      return this;
   }

   public boolean test(EntityPlayer player, ItemStack stack) {
      return this.predicate.test(player, stack);
   }

   public int size() {
      return this.values.length;
   }

   public T valueOf(int index) {
      return this.values[index];
   }

   public int clamp(int index) {
      return MathHelper.func_76125_a(index, 0, this.values.length - 1);
   }

   public int getIndex(ItemStack stack) {
      return stack.func_77942_o() ? this.clamp(stack.func_77978_p().func_74771_c("Mode")) : 0;
   }

   public T get(int index) {
      return this.valueOf(this.clamp(index));
   }

   public T get(ItemStack stack) {
      return this.valueOf(this.getIndex(stack));
   }

   public int set(ItemStack stack, int index) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      int var3;
      stack.func_77978_p().func_74774_a("Mode", (byte)(var3 = this.clamp(index)));
      return var3;
   }

   public int set(ItemStack stack, T value) {
      return this.set(stack, value.ordinal());
   }

   public static boolean gunPred(EntityPlayer player, ItemStack stack, Item item, String permission) {
      Hero hero;
      return stack != null
         && stack.func_77973_b() == item
         && player.func_70093_af()
         && !Vars.AIMING.get(player)
         && Vars.RECOIL.get(player) == 0.0F
         && (hero = HeroTracker.get(player)) != null
         && hero.hasPermission(player, permission);
   }

   public static <T extends Enum<T>> ModeState<T> createGunMode(T[] array, Item item, String permission) {
      return new ModeState<>(array, (p, s) -> gunPred(p, s, item, permission));
   }
}
