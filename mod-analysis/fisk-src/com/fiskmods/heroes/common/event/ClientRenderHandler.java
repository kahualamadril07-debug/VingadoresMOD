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
import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.RenderTickEvent;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent.FogColors;
import net.minecraftforge.client.event.RenderBlockOverlayEvent.OverlayType;
import net.minecraftforge.client.event.RenderPlayerEvent.Post;
import net.minecraftforge.client.event.RenderPlayerEvent.Pre;
import org.lwjgl.opengl.GL11;

public enum ClientRenderHandler {
   INSTANCE;

   public static EntityRenderItemPlayer fakePlayer;
   public static float renderTick;
   private final Minecraft mc = Minecraft.func_71410_x();
   private float prevGamma = -1.0F;

   ClientRenderHandler() {
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onFOVUpdate(FOVUpdateEvent event) {
      EntityPlayer player = event.entity;
      ItemStack heldItem = player.func_70694_bm();
      IAttributeInstance attr = player.func_110148_a(SharedMonsterAttributes.field_111263_d);
      AttributeModifier modifier = attr.func_111127_a(SHAttributes.UUID_SPEEDSTER_MOD);
      if (modifier != null) {
         attr.func_111124_b(modifier);
         double speed = attr.func_111126_e();
         attr.func_111121_a(modifier);
         event.newfov = player.field_71075_bZ.field_75100_b ? 1.1F : 1.0F;
         event.newfov = (float)(event.newfov * ((speed / player.field_71075_bZ.func_75094_b() + 1.0) / 2.0));
         double vel = SHClientUtils.getCurrMotion(player).func_72433_c();
         double topSpeed = Vars.SPEED.get(player) < 1 ? 1.0 : SpeedsterHelper.getPlayerTopSpeed(player) * 50.0F / 60.0F / 60.0F;
         event.newfov = (float)(event.newfov + 0.5 * Math.min(vel / topSpeed, 1.0));
         if (player.field_71075_bZ.func_75094_b() == 0.0F || Float.isNaN(event.newfov) || Float.isInfinite(event.newfov)) {
            event.newfov = 1.0F;
         }

         if (player.func_71039_bw() && player.func_71011_bu().func_77973_b() == Items.field_151031_f) {
            int i = player.func_71057_bx();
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
      if (player.func_71039_bw() && player.func_71011_bu().func_77973_b() == ModItems.compoundBow) {
         int i = player.func_71057_bx();
         float f1 = i / ArmorAttribute.BOW_DRAWBACK.get(player, 30.0F);
         if (f1 > 1.0F) {
            f1 = 1.0F;
         } else {
            f1 *= f1;
         }

         event.newfov *= 1.0F - f1 * 0.15F;
      }

      if (player.func_71039_bw() && player.func_71011_bu().func_77973_b() == Items.field_151031_f) {
         int i = player.func_71057_bx();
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
      if (this.mc.field_71474_y.field_74320_O == 0 && heldItem != null && (scope = IScopeWeapon.get(heldItem)).canUseScope(heldItem)) {
         float f = Vars.SCOPE_TIMER.interpolate(player);
         float zoom = scope.getScopeZoom(heldItem) * 0.8F;
         zoom -= 0.1F * Vars.RECOIL.interpolate(player);
         event.newfov = FiskMath.lerp(
            event.newfov,
            MathHelper.func_76131_a(1.0F - 0.9F * zoom, 0.1F, 1.0F),
            f * Math.abs(MathHelper.func_76134_b(player.func_70678_g(renderTick) * (float) Math.PI))
         );
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END) {
         if (this.mc.field_71439_g != null && !this.mc.func_147113_T()) {
            ASMHooksClient.onClientTick();
            PlayerPerspective.tick();
            if (this.mc.field_71439_g.field_71093_bK == ModDimensions.QUANTUM_REALM_ID && this.mc.field_71474_y.field_74362_aa < 2) {
               Random rand = new Random();
               double spread = 30.0;
               double f = 0.1;
               int i = 20 - this.mc.field_71474_y.field_74362_aa * 15;

               for (int j = 0; j < i; j++) {
                  SHParticleType.QUANTUM_PARTICLE
                     .spawn(
                        this.mc.field_71439_g.field_70165_t + (rand.nextDouble() * 2.0 - 1.0) * spread,
                        this.mc.field_71439_g.field_70163_u + (rand.nextDouble() * 2.0 - 1.0) * spread,
                        this.mc.field_71439_g.field_70161_v + (rand.nextDouble() * 2.0 - 1.0) * spread,
                        (rand.nextDouble() * 2.0 - 1.0) * f,
                        (rand.nextDouble() * 2.0 - 1.0) * f,
                        (rand.nextDouble() * 2.0 - 1.0) * f
                     );
               }
            }
         }

         if (this.mc.field_71441_e == null || this.mc.func_147113_T()) {
            if (this.mc.field_71474_y.field_151451_c > 16 && !FMLClientHandler.instance().hasOptifine() && !AngelicaCompat.isLoaded()) {
               this.mc.field_71474_y.field_151451_c = 16;
            }

            if (this.mc.field_71474_y.field_74350_i == 0) {
               this.mc.field_71474_y.field_74350_i = 120;
            }
         }

         if (GuiSuperheroesBook.fakePlayer != null && GuiSuperheroesBook.fakePlayer.field_70170_p == this.mc.field_71441_e) {
            GuiSuperheroesBook.fakePlayer.func_70071_h_();
         } else if (this.mc != null && this.mc.field_71441_e != null) {
            GuiSuperheroesBook.fakePlayer = new EntityBookPlayer(this.mc);
         }

         if (fakePlayer != null && fakePlayer.field_70170_p == this.mc.field_71441_e) {
            fakePlayer.func_70071_h_();
         } else if (this.mc != null && this.mc.field_71441_e != null) {
            fakePlayer = new EntityRenderItemPlayer(this.mc);
         }

         if (SHClientConfig.gameboiiAnimations && this.mc.field_71462_r instanceof GuiGameboii) {
            GameboiiButtons.update();
         }
      } else if (this.mc.field_71441_e != null) {
         if (!this.mc.func_147113_T()) {
            FlightMouseManager.update();
            GunEffectManager.update();
         }

         for (EntityPlayer player : this.mc.field_71441_e.field_73010_i) {
            SHClientUtils.updatePrevMotion(player);
         }
      }
   }

   @SubscribeEvent
   public void onRenderPlayerPre(Pre event) {
      AbstractClientPlayer player = (AbstractClientPlayer)event.entityPlayer;
      HeroIteration iter = HeroTracker.iter(player);
      if ((!Vars.INVISIBLE.get(player) || !(SHClientUtils.getInvisibility(player, this.mc.field_71439_g, iter) <= 0.0F))
         && (!(Vars.SHADOWFORM_TIMER.interpolate(player) >= 1.0F) || SHHelper.canPlayerSeeMartianInvis(this.mc.field_71439_g))
         && !StatusEffect.has(player, StatEffect.STEALTH)) {
         if (iter != null) {
            HeroRenderer renderer = HeroRenderer.get(iter, player);
            if (!renderer.shouldRenderDefaultModel(player, iter, true)) {
               for (ModelBiped model : new ModelBiped[]{event.renderer.field_77108_b, event.renderer.field_77111_i, event.renderer.field_77109_a}) {
                  model.field_78116_c.field_82908_p = 256.0F;
                  model.field_78114_d.field_82908_p = 256.0F;
                  model.field_78115_e.field_82908_p = 256.0F;
                  model.field_78112_f.field_82908_p = 256.0F;
                  model.field_78113_g.field_82908_p = 256.0F;
                  model.field_78123_h.field_82908_p = 256.0F;
                  model.field_78124_i.field_82908_p = 256.0F;
               }
            }
         }

         if (!(event.renderer.field_77109_a.field_78114_d instanceof ModelRendererHatLayer)) {
            for (int slot = 0; slot < 4; slot++) {
               HeroIteration iter1 = HeroTracker.getHeroIterFromArmor(player, 3 - slot);
               if (iter1 != null) {
                  HeroRenderer renderer = HeroRenderer.get(iter1, player);
                  if (renderer.fixHatLayer(player, slot)) {
                     event.renderer.field_77109_a.field_78114_d = new ModelRendererHatLayer(event.renderer.field_77109_a, renderer.model.hatLayer);
                     break;
                  }
               }
            }
         }

         for (ModelBiped model : new ModelBiped[]{event.renderer.field_77108_b, event.renderer.field_77111_i, event.renderer.field_77109_a}) {
            ItemStack stack = player.func_70694_bm();
            if (IDualItem.test(stack)) {
               model.field_78119_l = 1;
               if (player.func_71052_bv() > 0 && player.func_71011_bu() == stack) {
                  EnumAction enumaction = stack.func_77975_n();
                  if (enumaction == EnumAction.block) {
                     model.field_78119_l = 3;
                  } else if (enumaction == EnumAction.bow) {
                     model.field_78118_o = true;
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
      for (ModelBiped model : new ModelBiped[]{event.renderer.field_77108_b, event.renderer.field_77111_i, event.renderer.field_77109_a}) {
         model.field_78116_c.field_82908_p = 0.0F;
         model.field_78114_d.field_82908_p = 0.0F;
         model.field_78115_e.field_82908_p = 0.0F;
         model.field_78112_f.field_82908_p = 0.0F;
         model.field_78113_g.field_82908_p = 0.0F;
         model.field_78123_h.field_82908_p = 0.0F;
         model.field_78124_i.field_82908_p = 0.0F;
         model.field_78119_l = 0;
      }

      if (event.renderer.field_77109_a.field_78114_d instanceof ModelRendererHatLayer) {
         event.renderer.field_77109_a.field_78114_d = ((ModelRendererHatLayer)event.renderer.field_77109_a.field_78114_d).reset();
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onRenderPlayerSpecialsPre(net.minecraftforge.client.event.RenderPlayerEvent.Specials.Pre event) {
      AbstractClientPlayer player = (AbstractClientPlayer)event.entityPlayer;
      ModelBiped model = event.renderer.field_77109_a;
      HeroIteration iter = HeroTracker.iter(player);
      if ((Vars.INVISIBLE.get(player) || Vars.SHADOWFORM_TIMER.get(player) >= 1.0F) && !SHHelper.canPlayerSeeMartianInvis(this.mc.field_71439_g)) {
         event.setCanceled(true);
      } else {
         boolean prevRenderCape = event.renderCape;
         if (HeroTracker.getHeroFromArmor(player, 2) != null || HeroTracker.has(player)) {
            event.renderCape = false;
         }

         if (player instanceof EntityDisplayStandBaseClient || player instanceof EntityRenderItemPlayer) {
            for (ModelBiped model1 : new ModelBiped[]{event.renderer.field_77108_b, event.renderer.field_77111_i, event.renderer.field_77109_a}) {
               for (ModelRenderer modelRenderer : model1.field_78092_r) {
                  modelRenderer.field_78795_f = 0.0F;
                  modelRenderer.field_78796_g = 0.0F;
                  modelRenderer.field_78808_h = 0.0F;
               }
            }
         }

         Random random = new Random(player.func_145782_y() + 1);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

         for (IArrowData data : DataManager.getArrowsInEntity(player)) {
            if (data != null) {
               EntityTrickArrow arrow = data.getEntity(player.field_70170_p);
               if (arrow != null) {
                  GL11.glPushMatrix();
                  ModelRenderer modelrenderer = model.func_85181_a(random);
                  ModelBox modelbox = (ModelBox)modelrenderer.field_78804_l.get(random.nextInt(modelrenderer.field_78804_l.size()));
                  modelrenderer.func_78794_c(0.0625F);
                  float f1 = random.nextFloat();
                  float f2 = random.nextFloat();
                  float f3 = random.nextFloat();
                  float f4 = (modelbox.field_78252_a + (modelbox.field_78248_d - modelbox.field_78252_a) * f1) / 16.0F;
                  float f5 = (modelbox.field_78250_b + (modelbox.field_78249_e - modelbox.field_78250_b) * f2) / 16.0F;
                  float f6 = (modelbox.field_78251_c + (modelbox.field_78246_f - modelbox.field_78251_c) * f3) / 16.0F;
                  GL11.glTranslatef(f4, f5, f6);
                  f1 = f1 * 2.0F - 1.0F;
                  f2 = f2 * 2.0F - 1.0F;
                  f3 = f3 * 2.0F - 1.0F;
                  f1 *= -1.0F;
                  f2 *= -1.0F;
                  f3 *= -1.0F;
                  float f7 = MathHelper.func_76129_c(f1 * f1 + f3 * f3);
                  arrow.field_70126_B = arrow.field_70177_z = (float)(Math.atan2(f1, f3) * 180.0 / Math.PI);
                  arrow.field_70127_C = arrow.field_70125_A = (float)(Math.atan2(f2, f7) * 180.0 / Math.PI);
                  double d0 = 0.0;
                  double d1 = 0.0;
                  double d2 = 0.0;
                  float f8 = 0.0F;
                  RenderManager.field_78727_a.func_147940_a(arrow, d0, d1, d2, f8, 85.0F + event.partialRenderTick);
                  GL11.glPopMatrix();
               }
            }
         }

         if (iter != null && iter.hero.hasEnabledModifier(player, Modifier.SHAPE_SHIFTING)) {
            String disguise = Vars.DISGUISE.get(player);
            if (disguise != null) {
               ResourceLocation cape = GameProfileHelper.getCapeTexture(disguise);
               if (prevRenderCape && cape != null && !player.func_82150_aj() && !player.func_82238_cc()) {
                  float t = Vars.SHAPE_SHIFT_TIMER.get(player);
                  t = 1.0F - (t > 0.5F ? 1.0F - t : t) * 2.0F;
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, t);
                  this.mc.func_110434_K().func_110577_a(cape);
                  GL11.glPushMatrix();
                  GL11.glEnable(3042);
                  GL11.glBlendFunc(770, 771);
                  GL11.glAlphaFunc(516, 0.003921569F);
                  GL11.glTranslatef(0.0F, 0.0F, 0.125F);
                  double d3 = player.field_71091_bM
                     + (player.field_71094_bP - player.field_71091_bM) * event.partialRenderTick
                     - (player.field_70169_q + (player.field_70165_t - player.field_70169_q) * event.partialRenderTick);
                  double d4 = player.field_71096_bN
                     + (player.field_71095_bQ - player.field_71096_bN) * event.partialRenderTick
                     - (player.field_70167_r + (player.field_70163_u - player.field_70167_r) * event.partialRenderTick);
                  double d0 = player.field_71097_bO
                     + (player.field_71085_bR - player.field_71097_bO) * event.partialRenderTick
                     - (player.field_70166_s + (player.field_70161_v - player.field_70166_s) * event.partialRenderTick);
                  float f4 = player.field_70760_ar + (player.field_70761_aq - player.field_70760_ar) * event.partialRenderTick;
                  double d1 = MathHelper.func_76126_a(f4 * (float) Math.PI / 180.0F);
                  double d2 = -MathHelper.func_76134_b(f4 * (float) Math.PI / 180.0F);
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

                  float f8 = player.field_71107_bF + (player.field_71109_bG - player.field_71107_bF) * event.partialRenderTick;
                  f5 += MathHelper.func_76126_a((player.field_70141_P + (player.field_70140_Q - player.field_70141_P) * event.partialRenderTick) * 6.0F)
                     * 32.0F
                     * f8;
                  if (player.func_70093_af()) {
                     f5 += 25.0F;
                  }

                  GL11.glRotatef(6.0F + f6 / 2.0F + f5, 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(f7 / 2.0F, 0.0F, 0.0F, 1.0F);
                  GL11.glRotatef(-f7 / 2.0F, 0.0F, 1.0F, 0.0F);
                  GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                  model.func_78111_c(0.0625F);
                  GL11.glAlphaFunc(516, 0.1F);
                  GL11.glPopMatrix();
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRenderPlayerSpecialsPost(net.minecraftforge.client.event.RenderPlayerEvent.Specials.Post event) {
      SHRenderHooks.renderItemIn3rdPerson(event.entityPlayer, event.renderer.field_77109_a, event.partialRenderTick);
      EquipmentRenderer.render(event.entityPlayer, HeroTracker.iter(event.entity), event.renderer.field_77109_a, event.partialRenderTick);
   }

   @SubscribeEvent
   public void onRenderBlockOverlay(RenderBlockOverlayEvent event) {
      EntityPlayer player = event.player;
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
      boolean flag = !this.mc.func_147113_T()
         && this.mc.field_71441_e != null
         && this.mc.field_71441_e.field_73011_w.field_76574_g == ModDimensions.QUANTUM_REALM_ID;
      renderTick = event.renderTickTime;
      if (event.phase == Phase.START) {
         if (this.mc.field_71441_e != null) {
            ASMHooksClient.onRenderTick();
            PlayerPerspective.renderTick(this.mc, Vars.SCALE.interpolate(this.mc.field_71439_g), renderTick);
            if (this.prevGamma == -1.0F && flag) {
               this.prevGamma = this.mc.field_71474_y.field_74333_Y;
               this.mc.field_71474_y.field_74333_Y = 3.0F + this.mc.field_71474_y.field_74333_Y * 2.0F;
            }
         }
      } else if (this.prevGamma != -1.0F && !flag) {
         this.mc.field_71474_y.field_74333_Y = this.prevGamma;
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
