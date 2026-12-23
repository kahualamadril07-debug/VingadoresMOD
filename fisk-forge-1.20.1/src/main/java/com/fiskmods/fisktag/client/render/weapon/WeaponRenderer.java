package com.fiskmods.fisktag.client.render.weapon;

import com.fiskmods.fisktag.client.render.shader.SilhouetteShader;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.animation.fsk.BodyAnimation;
import com.fiskmods.heroes.client.pack.js.hero.AnimationHolder;
import com.fiskmods.heroes.client.pack.js.hero.BeamConstlnHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ModelHolder;
import com.fiskmods.heroes.client.pack.json.beam.JsonBeam;
import com.fiskmods.heroes.client.pack.json.hero.ResourceMap;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.common.PrioritizedExecutor;
import com.fiskmods.heroes.common.Triple;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.accessor.entity.JSEntityLiving;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraftforge.event.TickEvent.Phase;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.script.ScriptException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.ChatComponentText;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import org.lwjgl.opengl.GL11;

public class WeaponRenderer implements ResourceMap.Provider {
   public static final Map<String, WeaponRenderer> REGISTRY = new HashMap<>();
   protected static final PrioritizedExecutor ANIMATIONS = new PrioritizedExecutor();
   public static float overrideRed = 1.0F;
   public static float overrideGreen = 1.0F;
   public static float overrideBlue = 1.0F;
   public static float overrideAlpha = 1.0F;
   protected final Minecraft mc = Minecraft.getMinecraft();
   private final Map<ModelHolder, TblModelBase> modelOutlines = new HashMap<>();
   protected final JSWeaponRenderer js;
   public final String domain;
   private Exception caughtException;
   private byte warnTimer;

   public static void register(String key, WeaponRenderer value) {
      REGISTRY.put(key, value);
   }

   public static WeaponRenderer get(String key) {
      return key == null ? null : HeroPackLoader.loaded().get(() -> REGISTRY.get(key)).orElse(null);
   }

   public static WeaponRenderer get(FiskTagWeapon key) {
      return key == null ? null : HeroPackLoader.loaded().get(() -> REGISTRY.get(key.getName())).orElse(null);
   }

   public WeaponRenderer(String domain, JSWeaponRenderer js) {
      this.domain = domain;
      this.js = js;
   }

   @Override
   public ResourceLocation getResource(Entity entity, ItemStack stack, String key) {
      return this.js.getResources().getResource(entity, stack, key);
   }

   public void loadTextures(IResourceManager manager) throws IOException {
      this.js.load(manager, this.mc);
   }

   public void setupRender(LivingEntity entity, GLProxy proxy, String renderType, float scopeTimer, float recoil, boolean isLeftSide) {
      if (this.caughtException != null) {
         if (this.warnTimer == 20) {
            IChatComponent text1 = new ChatComponentText("Exception caught while executing FiskTag Weapon Renderer:");
            IChatComponent text2 = new ChatComponentText(this.caughtException.getLocalizedMessage());
            text1.getChatStyle().setColor(EnumChatFormatting.RED);
            text2.getChatStyle().setColor(EnumChatFormatting.RED);
            this.mc.thePlayer.addChatComponentMessage(text1);
            this.mc.thePlayer.addChatComponentMessage(text2);
            this.caughtException.printStackTrace();
            this.warnTimer = 0;
         }
      } else {
         try {
            this.js.getScript().invoke("render", this.js, JSEntityLiving.wrap(entity), proxy, renderType, scopeTimer, recoil, isLeftSide);
         } catch (NoSuchMethodException | ScriptException e) {
            this.caughtException = e;
            e.printStackTrace();
         }
      }
   }

   public void render(
      LivingEntity entity, ItemStack stack, FiskTagWeapon weapon, ItemRenderType renderType, float scopeTimer, float recoil, boolean isLeftSide
   ) {
      this.setupRender(entity, isLeftSide ? GLProxy.RENDER_MIRROR_X : GLProxy.RENDER, renderType.name(), scopeTimer, recoil, isLeftSide);
      if (this.js.modelHolder != null && this.js.opacity > 0.0F) {
         GL11.glColor4f(overrideRed, overrideGreen, overrideBlue, this.js.opacity * overrideAlpha);
         TexturePair tex = TexturePair.from(this, entity, this.js.modelHolder.texture);
         tex.render(() -> {
            HolderAccess.primeAndApply(this.js.modelHolder, entity);
            HolderAccess.render(this.js.modelHolder, false, 0.0625F);
         }, stack != null && stack.hasEffect(0));
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         WeaponLineEffect.renderAll(entity, stack, weapon, this.js);
      }
   }

   public void renderSilhouette(LivingEntity entity, ItemStack stack, int outlineColor, float alpha) {
      SilhouetteShader shader = SHResourceHandler.getSilhouetteShader();
      TblModelBase model;
      if (shader != null && this.js.modelHolder != null && (model = HolderAccess.getModel(this.js.modelHolder)) != null) {
         this.mc.getTextureManager().bindTexture(this.getResource(entity, stack, this.js.modelHolder.texture.get(0)));
         TblModelBase outline = this.modelOutlines.computeIfAbsent(this.js.modelHolder, k -> HolderAccess.get(this.js.modelHolder).inflated(1.0F).create());
         shader.start();
         GL11.glDepthMask(false);
         SHRenderHelper.setGlColor(outlineColor, alpha * alpha * alpha * alpha);
         outline.render(0.0625F);
         GL11.glDepthMask(true);
         GL11.glColor4f(0.0F, 0.0F, 0.0F, alpha);
         model.resetDefaults();
         model.render(0.0625F);
         shader.stop();
      }
   }

   public TblModelBase getModel() {
      return this.js.modelHolder != null ? HolderAccess.getModel(this.js.modelHolder) : null;
   }

   public void onClientTick(LivingEntity entity, FiskTagWeapon weapon, Phase phase) {
      if (phase == Phase.START && this.caughtException != null && ++this.warnTimer > 20) {
         this.warnTimer = 0;
      }

      this.js.getTickables().forEach(t -> HolderAccess.tick(t, entity, null, Integer.MAX_VALUE, phase));
   }

   public List<Triple<List<BeamConstlnHolder.Beam>, JsonBeam, Vec3>> getBeams(Entity entity) {
      return this.js.beams.stream().filter(t -> t.isActive(entity)).map(WeaponBeamRenderProp::toRenderData).collect(Collectors.toList());
   }

   public int getBeamColor(Entity entity) {
      return this.js.beams.stream().filter(t -> t.isActive(entity)).findFirst().map(t -> t.color.getHex()).orElse(-1);
   }

   public List<WeaponOverlay> getOverlays() {
      return this.js.overlays;
   }

   public WeaponCrosshair getCrosshair() {
      return this.js.crosshair;
   }

   public void drawCrosshair(int x, int y, float zLevel, float offset) {
      this.js.crosshair.draw(x, y, zLevel, offset);
   }

   public void applyAngles(
      LivingEntity entity,
      Vec3 motion,
      Vec3 look,
      ModelBiped model,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch
   ) {
      ANIMATIONS.clear();

      for (AnimationHolder anim : this.js.playerAnimations) {
         BodyAnimation bodyAnim;
         if (HolderAccess.isActive(anim, entity) && (bodyAnim = HolderAccess.get(anim)) != null) {
            float[] data = HolderAccess.getData(anim, entity);

            for (int i = 0; i < data.length; i++) {
               if (data[i] != 0.0F) {
                  ANIMATIONS.add(
                     anim.priority,
                     () -> bodyAnim.apply(model, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, motion, look, data)
                  );
                  break;
               }
            }
         }
      }

      ANIMATIONS.run();
   }
}
