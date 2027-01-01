package com.fiskmods.heroes.asm;

import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.sound.IDistantSound;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.client.CameraHandler;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.RenderPropNightVision;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.data.world.ShadowDome;
import com.fiskmods.heroes.common.event.ClientEventHandler;
import com.fiskmods.heroes.common.event.ClientInputHandler;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHReflection;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de ASMHooksClient (1.7.10): logica dos hooks de cliente
 * originalmente injetados por bytecode (transformers CT*). No 1.21.1 nao
 * ha coremod: onClientTick/onRenderTick sao chamados pelo
 * ClientRenderHandler; os demais metodos ficam disponiveis p/ wiring nos
 * pontos equivalentes (ver PORT-NEOFORGE.md, F5g).
 *
 * <p>NOTA: o campo estatico MC do original foi removido — a classe e
 * referenciada de codigo comum (InteractionWebSwing) e um clinit com
 * Minecraft quebraria o servidor dedicado.
 */
public class ASMHooksClient {
   private static final Pattern POTION_PATTERN = Pattern.compile("^mobSpell(?:|Ambient)_(\\d*\\.\\d+|\\d+)$");
   private static boolean intangible;
   private static boolean shadowform;
   private static int swingProgressInt;
   private static float swingProgress;
   private static float prevSwingProgress;
   public static boolean isSwingInProgress;
   public static boolean preserveLightValues;
   public static boolean invertMouseKeys;
   private static int rightClickDelay;
   // fiel: campo nightVision original (state do RenderPropNightVision ativo, lote F6cx)
   public static RenderPropNightVision nightVision;
   public static float creativeScrollOverride = -1.0F;

   public ASMHooksClient() {
   }

   public static void onClientTick() {
      Minecraft mc = Minecraft.getInstance();
      prevSwingProgress = swingProgress;
      if (mc.player != null) {
         float f = SHReflection.getArmSwingAnimationEnd(mc.player);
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
      }

      invertMouseKeys = mc.level != null && mc.player != null && FTHelper.hasNewWeaponControls(mc.player);
      if (mc.level != null && mc.player != null) {
         // NOTA (1.21.1): cooldown de FiskTagWeapon sem API no port (lote
         // fisktag) — delay vanilla ate la
         rightClickDelay = -1;
      } else {
         rightClickDelay = -1;
      }
   }

   public static void onRenderTick() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         intangible = Vars.INTANGIBLE.get(mc.player);
         shadowform = Vars.SHADOWFORM.get(mc.player);
      }
      if (mc.player != null) {
         HeroIteration iter = HeroTracker.iter(mc.player);
         if (iter != null) {
            HeroRenderer renderer = HeroRenderer.get(iter, mc.player);
            nightVision = renderer.getProp(RenderPropNightVision.class, mc.player);
            if (nightVision != null
               && (nightVision.firstPersonOnly && !mc.options.getCameraType().isFirstPerson()
                  || nightVision.underwaterOnly && !mc.player.isUnderWater())) {
               nightVision = null;
            }
         } else {
            nightVision = null;
         }
      }
   }

   public static int getBrightnessY(Entity entity) {
      if (DataVar.isTracking(entity)) {
         if (Vars.INTANGIBLE.get(entity)) {
            int x = Mth.floor(entity.getX());
            int z = Mth.floor(entity.getZ());
            int y = Mth.floor(entity.getBoundingBox().minY);
            int maxY = Mth.floor(entity.getBoundingBox().maxY);
            BlockState state = entity.level().getBlockState(new BlockPos(x, y, z));

            while (state.getLightBlock(entity.level(), new BlockPos(x, y, z)) > 0 && y < maxY) {
               y++;
               state = entity.level().getBlockState(new BlockPos(x, y, z));
            }

            return y;
         }

         if (Vars.SCALE.get(entity) < 1.0F || Vars.GLIDING.get(entity) || Vars.SHADOWFORM.get(entity)) {
            return Mth.floor(entity.getBoundingBox().minY);
         }
      }

      // NOTA (1.21.1): posY/eyeHeight do 1.7 aproximados por getY (pes)
      double d0 = (entity.getBoundingBox().maxY - entity.getBoundingBox().minY) * 0.66;
      return Mth.floor(entity.getY() + d0);
   }

   public static float getShadowHeight(float result, Entity entity) {
      return result * Vars.SCALE.get(entity);
   }

   // NOTA (1.21.1): GL imediato -> PoseStack (mesma matematica)
   public static void applyPlayerRenderTranslation(PoseStack pose, AbstractClientPlayer player, double x, double y, double z) {
      boolean isClientPlayer = player == Minecraft.getInstance().player;
      float scale = Vars.SCALE.interpolate(player);
      if (isClientPlayer) {
         pose.translate(0.0F, 1.62F * (scale - 1.0F), 0.0F);
         pose.scale(scale, scale, scale);
         pose.translate(0.0F, player.getEyeHeight() - 1.62F, 0.0F);
      } else {
         pose.translate((float) x, (float) y, (float) z);
         pose.scale(scale, scale, scale);
         pose.translate(-((float) x), -((float) y), -((float) z));
      }

      pose.translate((float) x, (float) y, (float) z);
   }

   public static float getViewBobbing(float amount, Entity entity, float partialTicks) {
      return Minecraft.getInstance().options.getCameraType().isFirstPerson() ? amount : amount * Vars.SCALE.get(entity);
   }

   public static float getDistanceWalked(float dist, Entity entity, float partialTicks) {
      return dist / ASMHooks.getModifiedEntityScale(entity);
   }

   public static float getScaledWalkSpeedForFOV(LocalPlayer player) {
      return player.getAbilities().getWalkingSpeed() * ASMHooks.getStrengthScale(player);
   }

   // NOTA (1.21.1): SpectatorHandler/ativacao de arma FiskTag sem port
   // (lote fisktag) — corpo vazio ate la
   public static void updatePlayerMovementInput(LocalPlayer player) {
   }

   // NOTA (1.21.1): FTHelper.shouldDisableSprinting sem port (lote fisktag)
   public static boolean disableSprinting(LocalPlayer player, boolean newState) {
      return newState;
   }

   public static float getPotionParticleScale(String name) {
      Matcher m = POTION_PATTERN.matcher(name);
      return m.matches() ? Float.valueOf(m.group(1)) : 1.0F;
   }

   // NOTA (1.21.1): FTBlocks.barrier do fisktag sem port — tudo tem particula
   public static boolean hasStepParticles(BlockState state) {
      return true;
   }

   public static boolean shouldSideBeRendered(boolean result, BlockState state, BlockGetter world, BlockPos pos, Direction side) {
      BlockState neighbor = world.getBlockState(pos.relative(side));
      return result
         || shadowform && !(state.getBlock() instanceof LeavesBlock) && neighbor.getBlock() instanceof LeavesBlock
         || intangible && !SHConfig.get().canPhase(state.getBlock()) && SHConfig.get().canPhase(neighbor.getBlock());
   }

   public static float getInventoryPlayerScale(int scale, LivingEntity entity) {
      return scale / ASMHooks.getModifiedEntityScale(entity);
   }

   public static float getInventoryPlayerOffset(int offset, int originalScale, LivingEntity entity) {
      return offset;
   }

   // NOTA (1.21.1): field_70129_M (eyeHeight 1.7) aproximado por getEyeHeight()
   public static float getInventoryPlayerOffsetPost(int offset, int originalScale, LivingEntity entity) {
      return entity.getEyeHeight() - 1.62F;
   }

   // NOTA (1.21.1): scroll criativo de suites (GuiContainerCreative +
   // reflection) sem equivalente direto — entra com o lote gui
   public static int handleCreativeTabScroll(int scroll, Object gui) {
      return scroll;
   }

   public static double getScaledSneakOffset(LivingEntity entity, double result) {
      return result * Vars.SCALE.get(entity).floatValue();
   }

   // fiel: orientCameraPre original — CameraHandler.orient no inicio da orientacao de camera
   // NOTA (1.21.1): o hook ASM vira chamada explicita em SHEntityRenderer.onRenderFramePre;
   // guarda de player nulo (o contexto ASM original garantia o jogador). A pose do GLProxy.RENDER
   // e temporaria ate o hook de camera aplicar a matriz (lote hero-render).
   public static void orientCameraPre(Object entityRenderer, float partialTicks) {
      if (Minecraft.getInstance().player != null) {
         CameraHandler.orient(GLProxy.RENDER, partialTicks);
      }
   }

   public static void orientCameraPost(Object entityRenderer, float partialTicks) {
   }

   // NOTA (1.21.1): RenderPlayerHand sem port (lote hero-render)
   public static boolean renderFirstPersonArm(Object render, Player player) {
      return false;
   }

   public static void renderFirstPersonArmPost(Object render, Player player) {
   }

   public static int getBowIconTime(Player player, int time) {
      return (int) (ASMHooks.getDrawbackTime(player) * 20.0F / time);
   }

   // NOTA (1.21.1): o overload ChunkCache do 1.7 sem equivalente (Level unico)
   public static int getSkyBlockTypeBrightness(int result, Level world, BlockPos pos) {
      ShadowDome dome;
      return !preserveLightValues
         && (dome = ClientEventHandler.INSTANCE.getShadow(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)) != null
         ? Mth.floor(FiskMath.lerp((float) result, Math.min(result, 2), dome.lightLevel))
         : result;
   }

   public static float getSoundRange(float result, SoundInstance sound) {
      return sound instanceof IDistantSound distant ? distant.getSoundRange() : result;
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

   // NOTA (1.21.1): clique central no display stand (sendToServer) sem
   // equivalente no port (TileEntityDisplayStandBase sem sendToServer)
   public static void onPickBlock() {
   }

   public static boolean disableLeftClick() {
      LocalPlayer player = Minecraft.getInstance().player;
      return player != null
         && (Vars.SHIELD_BLOCKING.get(player) || SHHelper.hasLeftClickKey(player, ClientInputHandler.INSTANCE.getCurrentHero()));
   }

   public static int getRightClickDelay(int defaultValue) {
      return rightClickDelay > -1 ? rightClickDelay : defaultValue;
   }

   // NOTA (1.21.1): field_74313_G assumido keyBindAttack
   public static KeyMapping getLeftClickKey(KeyMapping key) {
      return invertMouseKeys ? Minecraft.getInstance().options.keyAttack : key;
   }

   // NOTA (1.21.1): field_74312_F assumido keyBindUseItem
   public static KeyMapping getRightClickKey(KeyMapping key) {
      return invertMouseKeys ? Minecraft.getInstance().options.keyUse : key;
   }

   public static boolean disableBlockDestruction() {
      LocalPlayer player = Minecraft.getInstance().player;
      return player != null && player.isCreative() && SHHelper.shouldDisableCreativeModeBlockBreaking(player);
   }

   public static boolean hasNightVisionPotion(Player player) {
      return player.hasEffect(MobEffects.NIGHT_VISION);
   }

   // fiel: hasNightVisionOverride original
   public static boolean hasNightVisionOverride(boolean result) {
      return result || nightVision != null && nightVision.factor > 0.0F;
   }

   // fiel: getNightVisionAmount original
   public static float getNightVisionAmount(float original, Player player, float partialTicks) {
      return nightVision != null ? Math.max(original, nightVision.factor) : original;
   }
}
