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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.GuiContainer;
import com.fiskmods.heroes.client.compat.EntityRenderer;
import com.fiskmods.heroes.client.compat.RenderPlayer;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.PlayerCapabilities;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.ServerChunkCache;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.GL11;

public class ASMHooksClient {
   private static final Pattern POTION_PATTERN = Pattern.compile("^mobSpell(?:|Ambient)_(\\d*\\.\\d+|\\d+)$");
   private static final Minecraft MC = Minecraft.getMinecraft();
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
      float f = SHReflection.getArmSwingAnimationEnd(MC.thePlayer);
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
      invertMouseKeys = MC.theWorld != null && FTHelper.hasNewWeaponControls(MC.thePlayer);
      if (MC.theWorld != null) {
         rightClickDelay = FiskTagWeapon.get(MC.thePlayer.getHeldItem()).map(t -> t.cooldown == 5 ? 3 : (t.cooldown < 4 ? 0 : -1)).orElse(-1);
      } else {
         rightClickDelay = -1;
      }
   }

   public static void onRenderTick() {
      intangible = Vars.INTANGIBLE.get(MC.thePlayer);
      shadowform = Vars.SHADOWFORM.get(MC.thePlayer);
      HeroIteration iter = HeroTracker.iter(MC.thePlayer);
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, MC.thePlayer);
         nightVision = renderer.getProp(RenderPropNightVision.class, MC.thePlayer);
         if (nightVision != null
            && (
               nightVision.firstPersonOnly && MC.gameSettings.thirdPersonView != 0
                  || nightVision.underwaterOnly && !MC.thePlayer.isInsideOfMaterial(Material.water)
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
            int x = Mth.floor_double(entity.posX);
            int z = Mth.floor_double(entity.posZ);
            int y = Mth.floor_double(entity.boundingBox.minY);
            int maxY = Mth.ceiling_double_int(entity.boundingBox.maxY);
            Block block = entity.worldObj.getBlock(x, y, z);

            while (block.getLightOpacity(entity.worldObj, x, y, z) > 0 && y < maxY) {
               y++;
            }

            return y;
         }

         if (Vars.SCALE.get(entity) < 1.0F || Vars.GLIDING.get(entity) || Vars.SHADOWFORM.get(entity)) {
            return Mth.floor_double(entity.boundingBox.minY);
         }
      }

      double d0 = (entity.boundingBox.maxY - entity.boundingBox.minY) * 0.66;
      return Mth.floor_double(entity.posY - entity.yOffset + d0);
   }

   public static float getShadowHeight(float result, Entity entity) {
      return result * Vars.SCALE.get(entity);
   }

   public static void applyPlayerRenderTranslation(RenderPlayer render, AbstractClientPlayer player, double x, double y, double z) {
      boolean isClientPlayer = player == MC.thePlayer;
      float scale = Vars.SCALE.interpolate(player);
      if (isClientPlayer) {
         GL11.glTranslatef(0.0F, 1.62F * (scale - 1.0F), 0.0F);
         GL11.glScalef(scale, scale, scale);
         GL11.glTranslatef(0.0F, player.yOffset - 1.62F, 0.0F);
      } else {
         GL11.glTranslatef((float)x, (float)y, (float)z);
         GL11.glScalef(scale, scale, scale);
         GL11.glTranslatef(-((float)x), -((float)y), -((float)z));
      }

      GL11.glTranslatef((float)x, (float)y, (float)z);
   }

   public static float getViewBobbing(float amount, Entity entity, float partialTicks) {
      return MC.gameSettings.thirdPersonView == 0 ? amount : amount * Vars.SCALE.get(entity);
   }

   public static float getDistanceWalked(float dist, Entity entity, float partialTicks) {
      return dist / ASMHooks.getModifiedEntityScale(entity);
   }

   public static float getScaledWalkSpeedForFOV(PlayerCapabilities capabilities, LocalPlayer player) {
      return capabilities.getWalkSpeed() * ASMHooks.getStrengthScale(player);
   }

   public static void updatePlayerMovementInput(LocalPlayer player) {
      if (SpectatorHandler.isSpectating(player)) {
         player.movementInput.moveStrafe = 0.0F;
         player.movementInput.moveForward = 0.0F;
         player.movementInput.jump = false;
         player.movementInput.sneak = false;
      }

      if (player.isUsingItem() && !player.isRiding()) {
         FiskTagWeapon weapon;
         if (player.getHeldItem() != null && (weapon = ItemFTWeapon.get(player.getHeldItem())) != null && weapon.activation instanceof ActivationSlowed) {
            float slow = ((ActivationSlowed)weapon.activation).getMoveSlowdown();
            if (slow < 1.0F) {
               float f = 0.2F / (1.0F - slow);
               player.movementInput.moveStrafe /= f;
               player.movementInput.moveForward /= f;
            } else {
               player.movementInput.moveStrafe = 0.0F;
               player.movementInput.moveForward = 0.0F;
            }
         }
      }
   }

   public static boolean disableSprinting(LocalPlayer player, boolean newState) {
      return newState && FTHelper.hasNewWeaponControls(player) && FTHelper.shouldDisableSprinting(player);
   }

   public static float getPotionParticleScale(String name) {
      Matcher m = POTION_PATTERN.matcher(name);
      return m.matches() ? Float.valueOf(m.group(1)) : 1.0F;
   }

   public static boolean hasStepParticles(Block block) {
      return block != FTBlocks.barrier
         || MC.thePlayer.getHeldItem() != null && MC.thePlayer.getHeldItem().getItem() == Item.getItemFromBlock(FTBlocks.barrier);
   }

   public static boolean shouldSideBeRendered(boolean result, Block block, BlockGetter world, int x, int y, int z, int side) {
      return result
         || shadowform && !(block instanceof BlockLeavesBase) && world.getBlock(x, y, z) instanceof BlockLeavesBase
         || intangible && !SHConfig.get().canPhase(block) && SHConfig.get().canPhase(world.getBlock(x, y, z));
   }

   public static float getInventoryPlayerScale(int scale, LivingEntity entity) {
      return scale / ASMHooks.getModifiedEntityScale(entity);
   }

   public static float getInventoryPlayerOffset(int offset, int originalScale, LivingEntity entity) {
      return offset;
   }

   public static float getInventoryPlayerOffsetPost(int offset, int originalScale, LivingEntity entity) {
      return entity.yOffset - 1.62F;
   }

   public static int handleCreativeTabScroll(int scroll, GuiContainerCreative gui) {
      if (scroll != 0 && gui.func_147056_g() == FiskHeroes.TAB_SUITS.getTabIndex()) {
         if (HeroPackLoader.INSTANCE.getVisiblePacks() > 1) {
            for (GuiButton b : SHReflection.buttonListField.get(gui)) {
               if (b.isMouseOver() && b instanceof GuiSuitFilterButton) {
                  CreativeTabFiskHeroes.filter = HeroPackLoader.INSTANCE.getPackFilter().cycle(Mth.clamp_int(scroll, -1, 1));
                  Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
                  Minecraft.getMinecraft().displayGuiScreen(gui);
                  return 0;
               }
            }
         }

         Slot slot = SHReflection.slotField.get(gui);
         if (slot != null && !(slot.inventory instanceof InventoryPlayer)) {
            ItemStack stack = slot.getStack();
            HeroIteration iter;
            if (stack != null && (iter = ItemHeroArmor.get(stack)) != null && iter.hero.getIterations().size() > 1) {
               String s = iter.hero.getName();
               int id = ItemHeroArmor.CREATIVE_TAB_ALT.getOrDefault(s, -1) + Mth.clamp_int(scroll, -1, 1);

               while (id >= iter.hero.getIterations().size() - 1) {
                  id -= iter.hero.getIterations().size();
               }

               while (id < -1) {
                  id += iter.hero.getIterations().size();
               }

               ItemHeroArmor.CREATIVE_TAB_ALT.put(s, id);
               Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.3F));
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

   public static double getScaledSneakOffset(LivingEntity entity, double result) {
      return result * Vars.SCALE.get(entity).floatValue();
   }

   public static void orientCameraPre(EntityRenderer entityRenderer, float partialTicks) {
      CameraHandler.orient(GLProxy.RENDER, partialTicks);
   }

   public static void orientCameraPost(EntityRenderer entityRenderer, float partialTicks) {
   }

   public static boolean renderFirstPersonArm(RenderPlayer render, Player player) {
      return RenderPlayerHand.renderFirstPersonArmPre(player, render);
   }

   public static void renderFirstPersonArmPost(RenderPlayer render, Player player) {
      RenderPlayerHand.renderFirstPersonArmPost(player, render);
   }

   public static int getBowIconTime(Player player, int time) {
      return (int)(ASMHooks.getDrawbackTime(player) * 20.0F / time);
   }

   public static int getSkyBlockTypeBrightness(int result, ServerChunkCache cache, EnumSkyBlock skyBlock, int x, int y, int z) {
      return preserveLightValues ? result : getSkyBlockTypeBrightness(result, ((IChunkCache)cache).getWorld(), skyBlock, x, y, z);
   }

   public static int getSkyBlockTypeBrightness(int result, Level world, EnumSkyBlock skyBlock, int x, int y, int z) {
      ShadowDome dome;
      return !preserveLightValues && skyBlock == EnumSkyBlock.Sky && (dome = ClientEventHandler.INSTANCE.getShadow(world, x + 0.5, y + 0.5, z + 0.5)) != null
         ? Mth.ceiling_float_int(FiskMath.lerp(result, Math.min(result, 2), dome.lightLevel))
         : result;
   }

   public static float getSoundRange(float result, ISound sound) {
      return sound instanceof IDistantSound ? ((IDistantSound)sound).getSoundRange() : result;
   }

   public static float getFPSwingProgress(float result, LivingEntity entity, float partialTicks) {
      float f = swingProgress - prevSwingProgress;
      if (f < 0.0F) {
         f++;
      }

      f = prevSwingProgress + f * partialTicks;
      return Math.max(result, f);
   }

   public static ItemStack getFPHeldItem(ItemStack result, LivingEntity entity) {
      return result;
   }

   public static void onPickBlock() {
      if (MC.objectMouseOver != null && MC.thePlayer.capabilities.isCreativeMode && MC.thePlayer.isSneaking()) {
         MovingObjectPosition target = MC.objectMouseOver;
         if (target.typeOfHit != MovingObjectType.BLOCK) {
            return;
         }

         int x = target.blockX;
         int y = target.blockY;
         int z = target.blockZ;
         TileEntityDisplayStandBase tile = BlockDisplayStand.getTile(MC.theWorld, x, y, z);
         if (tile == null && MC.theWorld.getTileEntity(x, y, z) instanceof TileEntityDisplayStandBase) {
            tile = (TileEntityDisplayStandBase)MC.theWorld.getTileEntity(x, y, z);
         }

         if (tile != null) {
            tile.sendToServer(buf -> buf.writeByte(0));
         }
      }
   }

   public static boolean disableLeftClick() {
      return Vars.SHIELD_BLOCKING.get(MC.thePlayer) || SHHelper.hasLeftClickKey(MC.thePlayer, ClientInputHandler.INSTANCE.getCurrentHero());
   }

   public static int getRightClickDelay(int defaultValue) {
      return rightClickDelay > -1 ? rightClickDelay : defaultValue;
   }

   public static KeyMapping getLeftClickKey(KeyMapping key) {
      return invertMouseKeys ? MC.gameSettings.keyBindUseItem : key;
   }

   public static KeyMapping getRightClickKey(KeyMapping key) {
      return invertMouseKeys ? MC.gameSettings.keyBindAttack : key;
   }

   public static boolean disableBlockDestruction() {
      return MC.thePlayer.capabilities.isCreativeMode && SHHelper.shouldDisableCreativeModeBlockBreaking(MC.thePlayer);
   }

   public static boolean hasNightVisionPotion(Player player) {
      return player.isPotionActive(MobEffect.nightVision);
   }

   public static boolean hasNightVisionOverride(boolean result) {
      return result || nightVision != null && nightVision.factor > 0.0F;
   }

   public static float getNightVisionAmount(float original, Player player, float partialTicks) {
      return nightVision != null ? Math.max(original, nightVision.factor) : original;
   }
}
