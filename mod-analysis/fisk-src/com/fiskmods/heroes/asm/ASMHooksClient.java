package com.fiskmods.heroes.asm;

import com.fiskmods.fisktag.client.SpectatorHandler;
import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.activation.ActivationSlowed;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.CreativeTabFiskHeroes;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.CameraHandler;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.gui.GuiSuitFilterButton;
import com.fiskmods.heroes.client.render.entity.player.RenderPlayerHand;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.RenderPropNightVision;
import com.fiskmods.heroes.client.sound.IDistantSound;
import com.fiskmods.heroes.common.block.BlockDisplayStand;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.data.world.IChunkCache;
import com.fiskmods.heroes.common.data.world.ShadowDome;
import com.fiskmods.heroes.common.event.ClientEventHandler;
import com.fiskmods.heroes.common.event.ClientInputHandler;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class ASMHooksClient {
   private static final Pattern POTION_PATTERN = Pattern.compile("^mobSpell(?:|Ambient)_(\\d*\\.\\d+|\\d+)$");
   private static final Minecraft MC = Minecraft.func_71410_x();
   private static boolean intangible;
   private static boolean shadowform;
   private static int swingProgressInt;
   private static float swingProgress;
   private static float prevSwingProgress;
   public static boolean isSwingInProgress;
   public static boolean preserveLightValues;
   public static boolean invertMouseKeys;
   private static int rightClickDelay;
   public static RenderPropNightVision nightVision;
   public static float creativeScrollOverride = -1.0F;

   public ASMHooksClient() {
   }

   public static void onClientTick() {
      prevSwingProgress = swingProgress;
      float f = SHReflection.getArmSwingAnimationEnd(MC.field_71439_g);
      if (isSwingInProgress) {
         swingProgressInt++;
         if (swingProgressInt >= f) {
            swingProgressInt = 0;
            isSwingInProgress = false;
         }
      } else {
         swingProgressInt = 0;
      }

      swingProgress = swingProgressInt / f;
      invertMouseKeys = MC.field_71441_e != null && FTHelper.hasNewWeaponControls(MC.field_71439_g);
      if (MC.field_71441_e != null) {
         rightClickDelay = FiskTagWeapon.get(MC.field_71439_g.func_70694_bm()).map(t -> t.cooldown == 5 ? 3 : (t.cooldown < 4 ? 0 : -1)).orElse(-1);
      } else {
         rightClickDelay = -1;
      }
   }

   public static void onRenderTick() {
      intangible = Vars.INTANGIBLE.get(MC.field_71439_g);
      shadowform = Vars.SHADOWFORM.get(MC.field_71439_g);
      HeroIteration iter = HeroTracker.iter(MC.field_71439_g);
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, MC.field_71439_g);
         nightVision = renderer.getProp(RenderPropNightVision.class, MC.field_71439_g);
         if (nightVision != null
            && (
               nightVision.firstPersonOnly && MC.field_71474_y.field_74320_O != 0
                  || nightVision.underwaterOnly && !MC.field_71439_g.func_70055_a(Material.field_151586_h)
            )) {
            nightVision = null;
         }
      } else {
         nightVision = null;
      }
   }

   public static int getBrightnessY(Entity entity) {
      if (DataVar.isTracking(entity)) {
         if (Vars.INTANGIBLE.get(entity)) {
            int x = MathHelper.func_76128_c(entity.field_70165_t);
            int z = MathHelper.func_76128_c(entity.field_70161_v);
            int y = MathHelper.func_76128_c(entity.field_70121_D.field_72338_b);
            int maxY = MathHelper.func_76143_f(entity.field_70121_D.field_72337_e);
            Block block = entity.field_70170_p.func_147439_a(x, y, z);

            while (block.getLightOpacity(entity.field_70170_p, x, y, z) > 0 && y < maxY) {
               y++;
            }

            return y;
         }

         if (Vars.SCALE.get(entity) < 1.0F || Vars.GLIDING.get(entity) || Vars.SHADOWFORM.get(entity)) {
            return MathHelper.func_76128_c(entity.field_70121_D.field_72338_b);
         }
      }

      double d0 = (entity.field_70121_D.field_72337_e - entity.field_70121_D.field_72338_b) * 0.66;
      return MathHelper.func_76128_c(entity.field_70163_u - entity.field_70129_M + d0);
   }

   public static float getShadowHeight(float result, Entity entity) {
      return result * Vars.SCALE.get(entity);
   }

   public static void applyPlayerRenderTranslation(RenderPlayer render, AbstractClientPlayer player, double x, double y, double z) {
      boolean isClientPlayer = player == MC.field_71439_g;
      float scale = Vars.SCALE.interpolate(player);
      if (isClientPlayer) {
         GL11.glTranslatef(0.0F, 1.62F * (scale - 1.0F), 0.0F);
         GL11.glScalef(scale, scale, scale);
         GL11.glTranslatef(0.0F, player.field_70129_M - 1.62F, 0.0F);
      } else {
         GL11.glTranslatef((float)x, (float)y, (float)z);
         GL11.glScalef(scale, scale, scale);
         GL11.glTranslatef(-((float)x), -((float)y), -((float)z));
      }

      GL11.glTranslatef((float)x, (float)y, (float)z);
   }

   public static float getViewBobbing(float amount, Entity entity, float partialTicks) {
      return MC.field_71474_y.field_74320_O == 0 ? amount : amount * Vars.SCALE.get(entity);
   }

   public static float getDistanceWalked(float dist, Entity entity, float partialTicks) {
      return dist / ASMHooks.getModifiedEntityScale(entity);
   }

   public static float getScaledWalkSpeedForFOV(PlayerCapabilities capabilities, EntityPlayerSP player) {
      return capabilities.func_75094_b() * ASMHooks.getStrengthScale(player);
   }

   public static void updatePlayerMovementInput(EntityPlayerSP player) {
      if (SpectatorHandler.isSpectating(player)) {
         player.field_71158_b.field_78902_a = 0.0F;
         player.field_71158_b.field_78900_b = 0.0F;
         player.field_71158_b.field_78901_c = false;
         player.field_71158_b.field_78899_d = false;
      }

      if (player.func_71039_bw() && !player.func_70115_ae()) {
         FiskTagWeapon weapon;
         if (player.func_70694_bm() != null && (weapon = ItemFTWeapon.get(player.func_70694_bm())) != null && weapon.activation instanceof ActivationSlowed) {
            float slow = ((ActivationSlowed)weapon.activation).getMoveSlowdown();
            if (slow < 1.0F) {
               float f = 0.2F / (1.0F - slow);
               player.field_71158_b.field_78902_a /= f;
               player.field_71158_b.field_78900_b /= f;
            } else {
               player.field_71158_b.field_78902_a = 0.0F;
               player.field_71158_b.field_78900_b = 0.0F;
            }
         }
      }
   }

   public static boolean disableSprinting(EntityPlayerSP player, boolean newState) {
      return newState && FTHelper.hasNewWeaponControls(player) && FTHelper.shouldDisableSprinting(player);
   }

   public static float getPotionParticleScale(String name) {
      Matcher m = POTION_PATTERN.matcher(name);
      return m.matches() ? Float.valueOf(m.group(1)) : 1.0F;
   }

   public static boolean hasStepParticles(Block block) {
      return block != FTBlocks.barrier
         || MC.field_71439_g.func_70694_bm() != null && MC.field_71439_g.func_70694_bm().func_77973_b() == Item.func_150898_a(FTBlocks.barrier);
   }

   public static boolean shouldSideBeRendered(boolean result, Block block, IBlockAccess world, int x, int y, int z, int side) {
      return result
         || shadowform && !(block instanceof BlockLeavesBase) && world.func_147439_a(x, y, z) instanceof BlockLeavesBase
         || intangible && !SHConfig.get().canPhase(block) && SHConfig.get().canPhase(world.func_147439_a(x, y, z));
   }

   public static float getInventoryPlayerScale(int scale, EntityLivingBase entity) {
      return scale / ASMHooks.getModifiedEntityScale(entity);
   }

   public static float getInventoryPlayerOffset(int offset, int originalScale, EntityLivingBase entity) {
      return offset;
   }

   public static float getInventoryPlayerOffsetPost(int offset, int originalScale, EntityLivingBase entity) {
      return entity.field_70129_M - 1.62F;
   }

   public static int handleCreativeTabScroll(int scroll, GuiContainerCreative gui) {
      if (scroll != 0 && gui.func_147056_g() == FiskHeroes.TAB_SUITS.func_78021_a()) {
         if (HeroPackLoader.INSTANCE.getVisiblePacks() > 1) {
            for (GuiButton b : SHReflection.buttonListField.get(gui)) {
               if (b.func_146115_a() && b instanceof GuiSuitFilterButton) {
                  CreativeTabFiskHeroes.filter = HeroPackLoader.INSTANCE.getPackFilter().cycle(MathHelper.func_76125_a(scroll, -1, 1));
                  Minecraft.func_71410_x().func_147118_V().func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
                  Minecraft.func_71410_x().func_147108_a(gui);
                  return 0;
               }
            }
         }

         Slot slot = SHReflection.slotField.get(gui);
         if (slot != null && !(slot.field_75224_c instanceof InventoryPlayer)) {
            ItemStack stack = slot.func_75211_c();
            HeroIteration iter;
            if (stack != null && (iter = ItemHeroArmor.get(stack)) != null && iter.hero.getIterations().size() > 1) {
               String s = iter.hero.getName();
               int id = ItemHeroArmor.CREATIVE_TAB_ALT.getOrDefault(s, -1) + MathHelper.func_76125_a(scroll, -1, 1);

               while (id >= iter.hero.getIterations().size() - 1) {
                  id -= iter.hero.getIterations().size();
               }

               while (id < -1) {
                  id += iter.hero.getIterations().size();
               }

               ItemHeroArmor.CREATIVE_TAB_ALT.put(s, id);
               Minecraft.func_71410_x().func_147118_V().func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.3F));
               float f = SHReflection.currentScrollField.get(gui);
               creativeScrollOverride = f;
               SHReflection.setCurrentCreativeTab(gui, FiskHeroes.TAB_SUITS);
               creativeScrollOverride = -1.0F;
               return 0;
            } else {
               return scroll;
            }
         } else {
            return scroll;
         }
      } else {
         return scroll;
      }
   }

   public static double getScaledSneakOffset(EntityLivingBase entity, double result) {
      return result * Vars.SCALE.get(entity).floatValue();
   }

   public static void orientCameraPre(EntityRenderer entityRenderer, float partialTicks) {
      CameraHandler.orient(GLProxy.RENDER, partialTicks);
   }

   public static void orientCameraPost(EntityRenderer entityRenderer, float partialTicks) {
   }

   public static boolean renderFirstPersonArm(RenderPlayer render, EntityPlayer player) {
      return RenderPlayerHand.renderFirstPersonArmPre(player, render);
   }

   public static void renderFirstPersonArmPost(RenderPlayer render, EntityPlayer player) {
      RenderPlayerHand.renderFirstPersonArmPost(player, render);
   }

   public static int getBowIconTime(EntityPlayer player, int time) {
      return (int)(ASMHooks.getDrawbackTime(player) * 20.0F / time);
   }

   public static int getSkyBlockTypeBrightness(int result, ChunkCache cache, EnumSkyBlock skyBlock, int x, int y, int z) {
      return preserveLightValues ? result : getSkyBlockTypeBrightness(result, ((IChunkCache)cache).getWorld(), skyBlock, x, y, z);
   }

   public static int getSkyBlockTypeBrightness(int result, World world, EnumSkyBlock skyBlock, int x, int y, int z) {
      ShadowDome dome;
      return !preserveLightValues && skyBlock == EnumSkyBlock.Sky && (dome = ClientEventHandler.INSTANCE.getShadow(world, x + 0.5, y + 0.5, z + 0.5)) != null
         ? MathHelper.func_76123_f(FiskMath.lerp(result, Math.min(result, 2), dome.lightLevel))
         : result;
   }

   public static float getSoundRange(float result, ISound sound) {
      return sound instanceof IDistantSound ? ((IDistantSound)sound).getSoundRange() : result;
   }

   public static float getFPSwingProgress(float result, EntityLivingBase entity, float partialTicks) {
      float f = swingProgress - prevSwingProgress;
      if (f < 0.0F) {
         f++;
      }

      f = prevSwingProgress + f * partialTicks;
      return Math.max(result, f);
   }

   public static ItemStack getFPHeldItem(ItemStack result, EntityLivingBase entity) {
      return result;
   }

   public static void onPickBlock() {
      if (MC.field_71476_x != null && MC.field_71439_g.field_71075_bZ.field_75098_d && MC.field_71439_g.func_70093_af()) {
         MovingObjectPosition target = MC.field_71476_x;
         if (target.field_72313_a != MovingObjectType.BLOCK) {
            return;
         }

         int x = target.field_72311_b;
         int y = target.field_72312_c;
         int z = target.field_72309_d;
         TileEntityDisplayStandBase tile = BlockDisplayStand.getTile(MC.field_71441_e, x, y, z);
         if (tile == null && MC.field_71441_e.func_147438_o(x, y, z) instanceof TileEntityDisplayStandBase) {
            tile = (TileEntityDisplayStandBase)MC.field_71441_e.func_147438_o(x, y, z);
         }

         if (tile != null) {
            tile.sendToServer(buf -> buf.writeByte(0));
         }
      }
   }

   public static boolean disableLeftClick() {
      return Vars.SHIELD_BLOCKING.get(MC.field_71439_g) || SHHelper.hasLeftClickKey(MC.field_71439_g, ClientInputHandler.INSTANCE.getCurrentHero());
   }

   public static int getRightClickDelay(int defaultValue) {
      return rightClickDelay > -1 ? rightClickDelay : defaultValue;
   }

   public static KeyBinding getLeftClickKey(KeyBinding key) {
      return invertMouseKeys ? MC.field_71474_y.field_74313_G : key;
   }

   public static KeyBinding getRightClickKey(KeyBinding key) {
      return invertMouseKeys ? MC.field_71474_y.field_74312_F : key;
   }

   public static boolean disableBlockDestruction() {
      return MC.field_71439_g.field_71075_bZ.field_75098_d && SHHelper.shouldDisableCreativeModeBlockBreaking(MC.field_71439_g);
   }

   public static boolean hasNightVisionPotion(EntityPlayer player) {
      return player.func_70644_a(Potion.field_76439_r);
   }

   public static boolean hasNightVisionOverride(boolean result) {
      return result || nightVision != null && nightVision.factor > 0.0F;
   }

   public static float getNightVisionAmount(float original, EntityPlayer player, float partialTicks) {
      return nightVision != null ? Math.max(original, nightVision.factor) : original;
   }
}
