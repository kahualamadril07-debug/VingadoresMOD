package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.asm.ASMHooksClient;
import com.fiskmods.heroes.client.FlightMouseManager;
import com.fiskmods.heroes.client.GunEffectManager;
import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.gui.GuiGameboii;
import com.fiskmods.heroes.client.gui.GuiSuperheroesBook;
import com.fiskmods.heroes.client.model.ModelRendererHatLayer;
import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.render.equipment.EquipmentRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.arrow.IArrowData;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.data.type.PlayerPerspective;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import com.fiskmods.heroes.common.entity.player.EntityBookPlayer;
import com.fiskmods.heroes.common.entity.player.EntityDisplayStandBaseClient;
import com.fiskmods.heroes.common.entity.player.EntityRenderItemPlayer;
import com.fiskmods.heroes.common.gameboii.GameboiiButtons;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.common.item.weapon.IScopeWeapon;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.compat.AngelicaCompat;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.GameProfileHelper;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.client.compat.FMLClientHandler;
import com.fiskmods.heroes.common.compat.EventPriority;
import com.fiskmods.heroes.common.compat.SubscribeEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.ClientTickEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import com.fiskmods.heroes.common.compat.event.TickEvent.RenderTickEvent;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.ModelBox;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import com.fiskmods.heroes.client.compat.RenderManager;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import com.fiskmods.heroes.common.compat.IAttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.event.FOVUpdateEvent;
import com.fiskmods.heroes.client.compat.event.RenderBlockOverlayEvent;
import com.fiskmods.heroes.client.compat.event.EntityViewRenderEvent.FogColors;
import com.fiskmods.heroes.client.compat.event.RenderBlockOverlayEvent.OverlayType;
import com.fiskmods.heroes.client.compat.event.RenderPlayerEvent.Post;
import com.fiskmods.heroes.client.compat.event.RenderPlayerEvent.Pre;
import com.fiskmods.heroes.client.compat.GL11;

public enum ClientRenderHandler {
   INSTANCE;

   public static EntityRenderItemPlayer fakePlayer;
   public static float renderTick;
   private final Minecraft mc = Minecraft.getInstance();
   private float prevGamma = -1.0F;

   ClientRenderHandler() {
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onFOVUpdate(FOVUpdateEvent event) {
      Player player = event.entity;
      ItemStack heldItem = player.getMainHandItem();
      IAttributeInstance attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
      AttributeModifier modifier = attr.getModifier(SHAttributes.UUID_SPEEDSTER_MOD);
      if (modifier != null) {
         attr.removeModifier(modifier);
         double speed = attr.getAttributeValue();
         attr.applyModifier(modifier);
         event.newfov = player.getAbilities.flying ? 1.1F : 1.0F;
         event.newfov = (float)(event.newfov * ((speed / player.getAbilities.getWalkSpeed() + 1.0) / 2.0));
         double vel = SHClientUtils.getCurrMotion(player).length();
         double topSpeed = Vars.SPEED.get(player) < 1 ? 1.0 : SpeedsterHelper.getPlayerTopSpeed(player) * 50.0F / 60.0F / 60.0F;
         event.newfov = (float)(event.newfov + 0.5 * Math.min(vel / topSpeed, 1.0));
         if (player.getAbilities.getWalkSpeed() == 0.0F || Float.isNaN(event.newfov) || Float.isInfinite(event.newfov)) {
            event.newfov = 1.0F;
         }

         if (player.isUsingItem() && player.getUseItem().getItem() == Items.bow) {
            int i = player.getUseItemRemainingTicks();
            float f1 = i / 20.0F;
            if (f1 > 1.0F) {
               f1 = 1.0F;
            } else {
               f1 *= f1;
            }

            event.newfov *= 1.0F - f1 * 0.15F;
         }
      }

      if (SpeedsterHelper.isOnTreadmill(player)) {
         event.newfov += 0.5F;
      }

      event.newfov = event.newfov + Vars.WEB_SWINGING_TIMER.interpolate(player) * 0.5F * (1.0F - Vars.WEB_RAPPEL_TIMER.interpolate(player));
      if (player.isUsingItem() && player.getUseItem().getItem() == ModItems.compoundBow) {
         int i = player.getUseItemRemainingTicks();
         float f1 = i / ArmorAttribute.BOW_DRAWBACK.get(player, 30.0F);
         if (f1 > 1.0F) {
            f1 = 1.0F;
         } else {
            f1 *= f1;
         }

         event.newfov *= 1.0F - f1 * 0.15F;
      }

      if (player.isUsingItem() && player.getUseItem().getItem() == Items.bow) {
         int i = player.getUseItemRemainingTicks();
         float f1 = i / 20.0F;
         if (f1 > 1.0F) {
            f1 = 1.0F;
         } else {
            f1 *= f1;
         }

         event.newfov /= 1.0F - f1 * 0.15F;
         f1 = i / ASMHooks.getDrawbackTime(player);
         if (f1 > 1.0F) {
            f1 = 1.0F;
         } else {
            f1 *= f1;
         }

         event.newfov *= 1.0F - f1 * 0.15F;
      }

      IScopeWeapon scope;
      if (this.mc.gameSettings.thirdPersonView == 0 && heldItem != null && (scope = IScopeWeapon.get(heldItem)).canUseScope(heldItem)) {
         float f = Vars.SCOPE_TIMER.interpolate(player);
         float zoom = scope.getScopeZoom(heldItem) * 0.8F;
         zoom -= 0.1F * Vars.RECOIL.interpolate(player);
         event.newfov = FiskMath.lerp(
            event.newfov,
            Mth.clamp(1.0F - 0.9F * zoom, 0.1F, 1.0F),
            f * Math.abs(Mth.cos(player.getSwingProgress(renderTick) * (float) Math.PI))
         );
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END) {
         if (this.mc.player != null && !this.mc.isGamePaused()) {
            ASMHooksClient.onClientTick();
            PlayerPerspective.tick();
            if (this.mc.player.dimension == ModDimensions.QUANTUM_REALM_ID && this.mc.gameSettings.particleSetting < 2) {
               Random random = new Random();
               double spread = 30.0;
               double f = 0.1;
               int i = 20 - this.mc.gameSettings.particleSetting * 15;

               for (int j = 0; j < i; j++) {
                  SHParticleType.QUANTUM_PARTICLE
                     .spawn(
                        this.mc.player.getX() + (random.nextDouble() * 2.0 - 1.0) * spread,
                        this.mc.player.getY() + (random.nextDouble() * 2.0 - 1.0) * spread,
                        this.mc.player.getZ() + (random.nextDouble() * 2.0 - 1.0) * spread,
                        (random.nextDouble() * 2.0 - 1.0) * f,
                        (random.nextDouble() * 2.0 - 1.0) * f,
                        (random.nextDouble() * 2.0 - 1.0) * f
                     );
               }
            }
         }

         if (this.mc.theWorld == null || this.mc.isGamePaused()) {
            if (this.mc.gameSettings.renderDistanceChunks > 16 && !FMLClientHandler.instance().hasOptifine() && !AngelicaCompat.isLoaded()) {
               this.mc.gameSettings.renderDistanceChunks = 16;
            }

            if (this.mc.gameSettings.limitFramerate == 0) {
               this.mc.gameSettings.limitFramerate = 120;
            }
         }

         if (GuiSuperheroesBook.fakePlayer != null && GuiSuperheroesBook.fakePlayer.level == this.mc.theWorld) {
            GuiSuperheroesBook.fakePlayer.onUpdate();
         } else if (this.mc != null && this.mc.theWorld != null) {
            GuiSuperheroesBook.fakePlayer = new EntityBookPlayer(this.mc);
         }

         if (fakePlayer != null && fakePlayer.level == this.mc.theWorld) {
            fakePlayer.onUpdate();
         } else if (this.mc != null && this.mc.theWorld != null) {
            fakePlayer = new EntityRenderItemPlayer(this.mc);
         }

         if (SHClientConfig.gameboiiAnimations && this.mc.currentScreen instanceof GuiGameboii) {
            GameboiiButtons.update();
         }
      } else if (this.mc.theWorld != null) {
         if (!this.mc.isGamePaused()) {
            FlightMouseManager.update();
            GunEffectManager.update();
         }

         for (Player player : this.mc.theWorld.players()) {
            SHClientUtils.updatePrevMotion(player);
         }
      }
   }

   @SubscribeEvent
   public void onRenderPlayerPre(Pre event) {
      AbstractClientPlayer player = (AbstractClientPlayer)event.entityPlayer;
      HeroIteration iter = HeroTracker.iter(player);
      if ((!Vars.INVISIBLE.get(player) || !(SHClientUtils.getInvisibility(player, this.mc.player, iter) <= 0.0F))
         && (!(Vars.SHADOWFORM_TIMER.interpolate(player) >= 1.0F) || SHHelper.canPlayerSeeMartianInvis(this.mc.player))
         && !StatusEffect.has(player, StatEffect.STEALTH)) {
         if (iter != null) {
            HeroRenderer renderer = HeroRenderer.get(iter, player);
            if (!renderer.shouldRenderDefaultModel(player, iter, true)) {
               for (ModelBiped model : new ModelBiped[]{event.renderer.modelArmorChestplate, event.renderer.modelArmor, event.renderer.modelBipedMain}) {
                  model.bipedHead.offsetY = 256.0F;
                  model.bipedHeadwear.offsetY = 256.0F;
                  model.bipedBody.offsetY = 256.0F;
                  model.bipedRightArm.offsetY = 256.0F;
                  model.bipedLeftArm.offsetY = 256.0F;
                  model.bipedRightLeg.offsetY = 256.0F;
                  model.bipedLeftLeg.offsetY = 256.0F;
               }
            }
         }

         if (!(event.renderer.modelBipedMain.bipedHeadwear instanceof ModelRendererHatLayer)) {
            for (int slot = 0; slot < 4; slot++) {
               HeroIteration iter1 = HeroTracker.getHeroIterFromArmor(player, 3 - slot);
               if (iter1 != null) {
                  HeroRenderer renderer = HeroRenderer.get(iter1, player);
                  if (renderer.fixHatLayer(player, slot)) {
                     event.renderer.modelBipedMain.bipedHeadwear = new ModelRendererHatLayer(event.renderer.modelBipedMain, renderer.model.hatLayer);
                     break;
                  }
               }
            }
         }

         for (ModelBiped model : new ModelBiped[]{event.renderer.modelArmorChestplate, event.renderer.modelArmor, event.renderer.modelBipedMain}) {
            ItemStack stack = player.getMainHandItem();
            if (IDualItem.test(stack)) {
               model.heldItemLeft = 1;
               if (player.getItemInUseCount() > 0 && player.getUseItem() == stack) {
                  UseAnim enumaction = stack.getItemUseAction();
                  if (enumaction == UseAnim.block) {
                     model.heldItemLeft = 3;
                  } else if (enumaction == UseAnim.bow) {
                     model.aimedBow = true;
                  }
               }
            }
         }
      } else {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onRenderPlayerPost(Post event) {
      for (ModelBiped model : new ModelBiped[]{event.renderer.modelArmorChestplate, event.renderer.modelArmor, event.renderer.modelBipedMain}) {
         model.bipedHead.offsetY = 0.0F;
         model.bipedHeadwear.offsetY = 0.0F;
         model.bipedBody.offsetY = 0.0F;
         model.bipedRightArm.offsetY = 0.0F;
         model.bipedLeftArm.offsetY = 0.0F;
         model.bipedRightLeg.offsetY = 0.0F;
         model.bipedLeftLeg.offsetY = 0.0F;
         model.heldItemLeft = 0;
      }

      if (event.renderer.modelBipedMain.bipedHeadwear instanceof ModelRendererHatLayer) {
         event.renderer.modelBipedMain.bipedHeadwear = ((ModelRendererHatLayer)event.renderer.modelBipedMain.bipedHeadwear).reset();
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onRenderPlayerSpecialsPre(com.fiskmods.heroes.client.compat.event.RenderPlayerEvent.Specials.Pre event) {
      AbstractClientPlayer player = (AbstractClientPlayer)event.entityPlayer;
      ModelBiped model = event.renderer.modelBipedMain;
      HeroIteration iter = HeroTracker.iter(player);
      if ((Vars.INVISIBLE.get(player) || Vars.SHADOWFORM_TIMER.get(player) >= 1.0F) && !SHHelper.canPlayerSeeMartianInvis(this.mc.player)) {
         event.setCanceled(true);
      } else {
         boolean prevRenderCape = event.renderCape;
         if (HeroTracker.getHeroFromArmor(player, 2) != null || HeroTracker.has(player)) {
            event.renderCape = false;
         }

         if (player instanceof EntityDisplayStandBaseClient || player instanceof EntityRenderItemPlayer) {
            for (ModelBiped model1 : new ModelBiped[]{event.renderer.modelArmorChestplate, event.renderer.modelArmor, event.renderer.modelBipedMain}) {
               for (ModelRenderer modelRenderer : model1.boxList) {
                  modelRenderer.rotateAngleX = 0.0F;
                  modelRenderer.rotateAngleY = 0.0F;
                  modelRenderer.rotateAngleZ = 0.0F;
               }
            }
         }

         Random random = new Random(player.getId() + 1);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

         for (IArrowData data : DataManager.getArrowsInEntity(player)) {
            if (data != null) {
               EntityTrickArrow arrow = data.getEntity(player.level);
               if (arrow != null) {
                  GL11.glPushMatrix();
                  ModelRenderer modelrenderer = model.getRandomModelBox(random);
                  ModelBox modelbox = (ModelBox)modelrenderer.cubeList.get(random.nextInt(modelrenderer.cubeList.size()));
                  modelrenderer.postRender(0.0625F);
                  float f1 = random.nextFloat();
                  float f2 = random.nextFloat();
                  float f3 = random.nextFloat();
                  float f4 = (modelbox.posX1 + (modelbox.posX2 - modelbox.posX1) * f1) / 16.0F;
                  float f5 = (modelbox.posY1 + (modelbox.posY2 - modelbox.posY1) * f2) / 16.0F;
                  float f6 = (modelbox.posZ1 + (modelbox.posZ2 - modelbox.posZ1) * f3) / 16.0F;
                  GL11.glTranslatef(f4, f5, f6);
                  f1 = f1 * 2.0F - 1.0F;
                  f2 = f2 * 2.0F - 1.0F;
                  f3 = f3 * 2.0F - 1.0F;
                  f1 *= -1.0F;
                  f2 *= -1.0F;
                  f3 *= -1.0F;
                  float f7 = Mth.sqrt(f1 * f1 + f3 * f3);
                  arrow.yRotO = arrow.yRot = (float)(Math.atan2(f1, f3) * 180.0 / Math.PI);
                  arrow.xRotO = arrow.xRot = (float)(Math.atan2(f2, f7) * 180.0 / Math.PI);
                  double d0 = 0.0;
                  double d1 = 0.0;
                  double d2 = 0.0;
                  float f8 = 0.0F;
                  RenderManager.instance.renderEntityWithPosYaw(arrow, d0, d1, d2, f8, 85.0F + event.partialRenderTick);
                  GL11.glPopMatrix();
               }
            }
         }

         if (iter != null && iter.hero.hasEnabledModifier(player, Modifier.SHAPE_SHIFTING)) {
            String disguise = Vars.DISGUISE.get(player);
            if (disguise != null) {
               ResourceLocation cape = GameProfileHelper.getCapeTexture(disguise);
               if (prevRenderCape && cape != null && !player.isInvisible() && !player.getHideCape()) {
                  float t = Vars.SHAPE_SHIFT_TIMER.get(player);
                  t = 1.0F - (t > 0.5F ? 1.0F - t : t) * 2.0F;
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, t);
                  this.mc.getTextureManager().bindTexture(cape);
                  GL11.glPushMatrix();
                  GL11.glEnable(3042);
                  GL11.glBlendFunc(770, 771);
                  GL11.glAlphaFunc(516, 0.003921569F);
                  GL11.glTranslatef(0.0F, 0.0F, 0.125F);
                  double d3 = player.field_71091_bM
                     + (player.field_71094_bP - player.field_71091_bM) * event.partialRenderTick
                     - (player.xo + (player.getX() - player.xo) * event.partialRenderTick);
                  double d4 = player.field_71096_bN
                     + (player.field_71095_bQ - player.field_71096_bN) * event.partialRenderTick
                     - (player.yo + (player.getY() - player.yo) * event.partialRenderTick);
                  double d0 = player.field_71097_bO
                     + (player.field_71085_bR - player.field_71097_bO) * event.partialRenderTick
                     - (player.zo + (player.getZ() - player.zo) * event.partialRenderTick);
                  float f4 = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * event.partialRenderTick;
                  double d1 = Mth.sin(f4 * (float) Math.PI / 180.0F);
                  double d2 = -Mth.cos(f4 * (float) Math.PI / 180.0F);
                  float f5 = (float)d4 * 10.0F;
                  if (f5 < -6.0F) {
                     f5 = -6.0F;
                  }

                  if (f5 > 32.0F) {
                     f5 = 32.0F;
                  }

                  float f6 = (float)(d3 * d1 + d0 * d2) * 100.0F;
                  float f7 = (float)(d3 * d2 - d0 * d1) * 100.0F;
                  if (f6 < 0.0F) {
                     f6 = 0.0F;
                  }

                  float f8 = player.prevCameraYaw + (player.cameraYaw - player.prevCameraYaw) * event.partialRenderTick;
                  f5 += Mth.sin((player.prevDistanceWalkedModified + (player.distanceWalkedModified - player.prevDistanceWalkedModified) * event.partialRenderTick) * 6.0F)
                     * 32.0F
                     * f8;
                  if (player.isShiftKeyDown()) {
                     f5 += 25.0F;
                  }

                  GL11.glRotatef(6.0F + f6 / 2.0F + f5, 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(f7 / 2.0F, 0.0F, 0.0F, 1.0F);
                  GL11.glRotatef(-f7 / 2.0F, 0.0F, 1.0F, 0.0F);
                  GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                  model.renderCloak(0.0625F);
                  GL11.glAlphaFunc(516, 0.1F);
                  GL11.glPopMatrix();
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRenderPlayerSpecialsPost(com.fiskmods.heroes.client.compat.event.RenderPlayerEvent.Specials.Post event) {
      SHRenderHooks.renderItemIn3rdPerson(event.entityPlayer, event.renderer.modelBipedMain, event.partialRenderTick);
      EquipmentRenderer.render(event.entityPlayer, HeroTracker.iter(event.entity), event.renderer.modelBipedMain, event.partialRenderTick);
   }

   @SubscribeEvent
   public void onRenderBlockOverlay(RenderBlockOverlayEvent event) {
      Player player = event.player;
      Hero hero = HeroTracker.get(player);
      if (hero != null) {
         if (event.overlayType == OverlayType.BLOCK && Vars.INTANGIBLE.get(player) && hero.hasActiveModifier(player, Modifier.INTANGIBILITY)) {
            event.setCanceled(true);
         } else if (event.overlayType == OverlayType.FIRE && hero.hasActiveModifier(player, Modifier.FIRE_IMMUNITY)) {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public void onRenderTick(RenderTickEvent event) {
      boolean flag = !this.mc.isGamePaused()
         && this.mc.theWorld != null
         && this.mc.theWorld.provider.dimensionId == ModDimensions.QUANTUM_REALM_ID;
      renderTick = event.renderTickTime;
      if (event.phase == Phase.START) {
         if (this.mc.theWorld != null) {
            ASMHooksClient.onRenderTick();
            PlayerPerspective.renderTick(this.mc, Vars.SCALE.interpolate(this.mc.player), renderTick);
            if (this.prevGamma == -1.0F && flag) {
               this.prevGamma = this.mc.gameSettings.gammaSetting;
               this.mc.gameSettings.gammaSetting = 3.0F + this.mc.gameSettings.gammaSetting * 2.0F;
            }
         }
      } else if (this.prevGamma != -1.0F && !flag) {
         this.mc.gameSettings.gammaSetting = this.prevGamma;
         this.prevGamma = -1.0F;
      }
   }

   @SubscribeEvent
   public void onFogColors(FogColors event) {
      float f;
      if (ASMHooksClient.nightVision != null && (f = ASMHooksClient.nightVision.factor * ASMHooksClient.nightVision.fogStrength) > 0.0F) {
         float f1 = 1.0F / event.red;
         if (f1 > 1.0F / event.green) {
            f1 = 1.0F / event.green;
         }

         if (f1 > 1.0F / event.blue) {
            f1 = 1.0F / event.blue;
         }

         event.red = event.red * (1.0F - f) + event.red * f1 * f;
         event.green = event.green * (1.0F - f) + event.green * f1 * f;
         event.blue = event.blue * (1.0F - f) + event.blue * f1 * f;
      }
   }
}
