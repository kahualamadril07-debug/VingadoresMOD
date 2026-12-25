package com.fiskmods.heroes.common.item.mode;

import com.fiskmods.heroes.client.hud.HudElementItemModeDial;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SaveHelper;
import java.util.function.BiPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLLoader;

/** Port fiel integral de ModeState (1.7.10): estado de modo do item (NBT "Mode"). */
public class ModeState<T extends Enum<T>> {
   public static final String TAG_MODE = "Mode";
   private final T[] values;
   private final BiPredicate<Player, ItemStack> predicate;
   public int color;
   public int iconX;
   public int iconY;
   @OnlyIn(Dist.CLIENT)
   private HudElementItemModeDial hud;

   public ModeState(T[] array, BiPredicate<Player, ItemStack> p) {
      this.values = array;
      this.predicate = p;
      if (FMLLoader.getDist().isClient()) {
         this.initClient();
      }
   }

   @OnlyIn(Dist.CLIENT)
   private void initClient() {
      this.hud = new HudElementItemModeDial(Minecraft.getInstance(), this);
      com.fiskmods.heroes.common.proxy.ClientProxy.getGuiOverlay().add(this.hud);
   }

   @OnlyIn(Dist.CLIENT)
   public HudElementItemModeDial getHud() {
      return this.hud;
   }

   public ModeState<T> set(int c, int x, int y) {
      this.color = c;
      this.iconX = x;
      this.iconY = y;
      return this;
   }

   public boolean test(Player player, ItemStack stack) {
      return this.predicate.test(player, stack);
   }

   public int size() {
      return this.values.length;
   }

   public T valueOf(int index) {
      return this.values[index];
   }

   public int clamp(int index) {
      return Mth.clamp(index, 0, this.values.length - 1);
   }

   public int getIndex(ItemStack stack) {
      return !stack.isEmpty() ? this.clamp(SaveHelper.getOrCreateTag(stack).getInt("Mode")) : 0;
   }

   public T get(int index) {
      return this.valueOf(this.clamp(index));
   }

   public T get(ItemStack stack) {
      return this.valueOf(this.getIndex(stack));
   }

   public int set(ItemStack stack, int index) {
      int var3;
      SaveHelper.getOrCreateTag(stack).putByte("Mode", (byte)(var3 = this.clamp(index)));
      return var3;
   }

   public int set(ItemStack stack, T value) {
      return this.set(stack, value.ordinal());
   }

   public static boolean gunPred(Player player, ItemStack stack, Item item, String permission) {
      Hero hero;
      return stack != null
         && stack.getItem() == item
         && player.isCrouching()
         && !Vars.AIMING.get(player)
         && Vars.RECOIL.get(player) == 0.0F
         && (hero = HeroTracker.get(player)) != null
         && hero.hasPermission(player, permission);
   }

   public static <T extends Enum<T>> ModeState<T> createGunMode(T[] array, Item item, String permission) {
      return new ModeState<>(array, (p, s) -> gunPred(p, s, item, permission));
   }
}
