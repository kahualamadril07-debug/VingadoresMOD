package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.animation.AnimationEntry;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.animation.fsk.BodyAnimation;
import com.fiskmods.heroes.client.model.IAnimatedItem;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.js.hero.AnimationEventHolder;
import com.fiskmods.heroes.client.pack.js.hero.AnimationHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.effect.js.EffectAccess;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectChest;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectJS;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectPipeline;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectRenderer;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.common.PrioritizedExecutor;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import net.minecraftforge.event.TickEvent.Phase;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.script.ScriptException;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.ChatComponentText;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class HeroRendererJS extends HeroRenderer {
   public static final PrioritizedExecutor ANIMATIONS = new PrioritizedExecutor();
   private final JSHeroRenderer js;
   private HeroEffectChest chest;
   private Exception caughtException;
   private byte warnTimer;

   public HeroRendererJS(String domain, JSHeroRenderer js) {
      super(domain);
      this.js = js;
   }

   public HeroRendererJS(String domain, JSHeroRenderer js, ModelBipedMultiLayer modelBiped) {
      super(domain, modelBiped);
      this.js = js;
   }

   @Override
   public void loadTextures(IResourceManager manager) throws IOException {
      if (FiskHeroes.isAprilFirst) {
         this.chest = new HeroEffectChest();
         this.chest.setExtrude(2.5F);
         this.chest.setYOffset(5.5F);
         this.js.effects.add(this.chest);
         HolderAccess.load(this.chest, manager);
      }

      this.js.load(manager, this.mc);
   }

   @Override
   public ResourceLocation getResource(Entity entity, ItemStack stack, String key) {
      return this.js.getResources().getResource(entity, stack, key);
   }

   @Override
   public ResourceLocation getTexture(ItemStack stack, Entity entity, int slot) {
      return this.js.texture != null
         ? (
            this.defaultTex[slot][0] = this.js
               .getResources()
               .getResource(entity, stack, this.js.texture.apply(JSEntity.wrap(entity), SlotType.values()[slot].name()))
         )
         : null;
   }

   @Override
   public ResourceLocation getLightsTexture(Entity entity, int slot) {
      return this.js.lights != null
         ? (
            this.defaultTex[slot][1] = this.js
               .getResources()
               .getResource(entity, slot, this.js.lights.apply(JSEntity.wrap(entity), SlotType.values()[slot].name()))
         )
         : null;
   }

   @Override
   public String[] getItemIcons() {
      return this.js.itemIcons;
   }

   @Override
   public void setupRenderLayers(ModelBiped model, int slot) {
      for (BodyPart part : BodyPart.values()) {
         part.getPart(model).showModel = this.showModel(part, slot);
      }
   }

   @Override
   public boolean showModel(BodyPart part, int slot) {
      return this.js.showModel[part.ordinal()][slot];
   }

   @Override
   public boolean fixHatLayer(Player player, int slot) {
      return this.js.fixHatLayer[slot];
   }

   @Override
   public void preRender(Entity entity, boolean hand) {
      if (this.caughtException != null) {
         if (this.warnTimer == 20) {
            IChatComponent text1 = new ChatComponentText("Exception caught while executing Hero Renderer:");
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
            SlotType slot = SlotType.values()[this.model.armorSlot];
            this.js.effects.forEach(t -> EffectAccess.contextualize(t, this));
            this.js.getScript().invoke("render", JSEntity.wrap(entity), slot.name(), hand);
            if (!hand && slot == SlotType.CHESTPLATE && this.chest != null) {
               this.chest.render();
            }
         } catch (NoSuchMethodException | ScriptException e) {
            this.caughtException = e;
            e.printStackTrace();
         }
      }
   }

   @Override
   public void postRenderBody(Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      if (this.caughtException == null && !HeroEffectPipeline.isEmpty()) {
         try {
            HeroEffectPipeline.State state = HeroEffectPipeline.get();
            SlotType slot = SlotType.values()[this.model.armorSlot];
            this.model.renderer = this;
            state.get(this.model.armorSlot)
               .forEach(
                  t -> t.render(
                     this, this.model, entity, pass, f, f1, f2, f3, f4, scale, false, slot, () -> this.model.renderBody(entity, pass, f, f1, f2, f3, f4, scale)
                  )
               );
            if (this.model.armorSlot == state.lastSlot && state.getLast() != null) {
               this.model.bipedHead.showModel = true;
               this.model.bipedBody.showModel = true;
               this.model.bipedRightArm.showModel = true;
               this.model.bipedLeftArm.showModel = true;
               this.model.bipedRightLeg.showModel = true;
               this.model.bipedLeftLeg.showModel = true;
               state.getLast()
                  .forEach(
                     t -> t.render(
                        this,
                        this.model,
                        entity,
                        pass,
                        f,
                        f1,
                        f2,
                        f3,
                        f4,
                        scale,
                        false,
                        slot,
                        () -> this.model.renderBody(entity, pass, f, f1, f2, f3, f4, scale)
                     )
                  );
               if (pass == 0) {
                  this.setupRenderLayers(this.model, this.model.armorSlot);
               }
            }
         } catch (Exception e) {
            this.caughtException = e;
            e.printStackTrace();
         }
      }
   }

   @Override
   public void postRenderArm(Player player, ItemStack stack, HeroIteration iter, int slot, int pass, List<Runnable>[] renderQueue) {
      if (this.caughtException == null && !HeroEffectPipeline.isEmpty()) {
         try {
            HeroEffectPipeline.State state = HeroEffectPipeline.get();
            List<Runnable> queue = renderQueue != null ? renderQueue[pass] : null;
            SlotType slotType = SlotType.values()[slot];
            this.model.renderer = this;
            this.queueOrRenderArm(state, slotType, player, pass, queue, t -> t.get(slot));
            if (this.model.armorSlot == state.lastSlot && state.getLast() != null) {
               this.model.bipedRightArm.showModel = true;
               this.queueOrRenderArm(state, slotType, player, pass, queue, HeroEffectPipeline.State::getLast);
               if (pass == 0) {
                  this.model.bipedRightArm.showModel = this.showModel(BodyPart.RIGHT_ARM, slot);
               }
            }
         } catch (Exception e) {
            this.caughtException = e;
            e.printStackTrace();
         }
      }
   }

   private void queueOrRenderArm(
      HeroEffectPipeline.State state,
      SlotType slotType,
      Player player,
      int pass,
      List<Runnable> queue,
      Function<HeroEffectPipeline.State, List<HeroEffectRenderer>> func
   ) {
      state.queueOrRender(
         func.apply(state),
         queue,
         t -> t.render(this, this.model, player, pass, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, true, slotType, () -> this.model.renderArm(player, pass, 0.0625F))
      );
   }

   @Override
   public void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (phase == Phase.START && (slot < 0 || slot == iter.hero.getCorePieceOfSet()) && this.caughtException != null && ++this.warnTimer > 20) {
         this.warnTimer = 0;
      }

      this.js.properties.forEach(t -> PropAccess.onClientTick(t, entity, iter, slot, phase));
      this.js.getTickables().forEach(t -> HolderAccess.tick(t, entity, iter, slot, phase));
   }

   public void commitEffect(HeroEffectRenderer effect, boolean last) {
      if (!HeroEffectPipeline.isEmpty()) {
         HeroEffectPipeline.get().commit(effect, this.model.armorSlot, last);
      }
   }

   @Override
   public boolean hasEffect(Class type) {
      return this.js.effects.stream().anyMatch(type::isInstance);
   }

   public <T extends HeroEffectJS> T getEffect(Class<T> type) {
      return (T)this.js.effects.stream().filter(type::isInstance).findFirst().orElse(null);
   }

   @Override
   public <T extends HeroRenderProp> Stream<T> getPropStream(Class<T> type, Predicate<T> p) {
      Stream<T> s = (Stream<T>)this.js.properties.stream().filter(type::isInstance);
      return p != null ? s.filter(p) : s;
   }

   @Override
   public BodyAnimation[] getAnimations(Entity entity, String key) {
      AnimationEventHolder event = this.js.animationEvents.get(key);
      return event != null
         ? HolderAccess.getAnimations(event)
            .stream()
            .filter(t -> t != null && HolderAccess.isActive(t, entity))
            .map(HolderAccess::get)
            .toArray(BodyAnimation[]::new)
         : null;
   }

   @Override
   public Collection<AnimationHolder> getCustomAnimations() {
      return this.js.customAnimations.values();
   }

   @Override
   public Float getDefaultAnimationPriority(DefaultAnimation anim) {
      return this.js.defaultAnimPriorities.get(anim);
   }

   public void collectAnimations(Entity entity, AnimationState state, BiConsumer<BodyAnimation, float[]> custom, BiConsumer<AnimationEntry, Float> event) {
      ANIMATIONS.clear();

      for (AnimationHolder anim : this.getCustomAnimations()) {
         BodyAnimation bodyAnim;
         if (HolderAccess.isActive(anim, entity) && (bodyAnim = HolderAccess.get(anim)) != null) {
            float[] data = HolderAccess.getData(anim, entity);

            for (int i = 0; i < data.length; i++) {
               if (data[i] != 0.0F) {
                  ANIMATIONS.add(anim.priority, () -> custom.accept(bodyAnim, data));
                  break;
               }
            }
         }
      }

      for (AnimationEntry entry : state) {
         ANIMATIONS.add(entry.priority, () -> event.accept(entry, entry.getTimer(entity)));
      }
   }

   @Override
   public void applyAngles(
      LivingEntity entity,
      Vec3 motion,
      Vec3 look,
      boolean pre,
      ModelBiped model,
      AnimationState state,
      ItemStack heldItem,
      float aiming,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch
   ) {
      if (!pre) {
         this.collectAnimations(
            entity,
            state,
            (anim, data) -> anim.apply(model, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, motion, look, data),
            (entry, data) -> this.applyAnimation(
               entity, entry, model, data, motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch
            )
         );
         this.applyOptionalDefaultAnim(DefaultAnimation.SWING, () -> ModelHelper.applySwingAnimations(model, entity));
         this.applyOptionalDefaultAnim(DefaultAnimation.AIMING, () -> ModelHelper.applyAimedBowAnimation(model, ticks));
         if (heldItem != null && heldItem.getItem() instanceof IAnimatedItem) {
            IAnimatedItem animatedItem = (IAnimatedItem)heldItem.getItem();
            this.applyOptionalDefaultAnim(
               animatedItem.getAnimationType(heldItem),
               () -> animatedItem.applyItemAnimations(
                  model, entity, heldItem, motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, aiming
               )
            );
         }

         ANIMATIONS.run();
      }
   }

   private void applyOptionalDefaultAnim(DefaultAnimation anim, Runnable runnable) {
      Float f = this.getDefaultAnimationPriority(anim);
      if (f != null) {
         ANIMATIONS.add(f, runnable);
      }
   }

   @Override
   public void applyRotations(
      LivingEntity entity,
      Vec3 motion,
      Vec3 look,
      GLProxy gl,
      AnimationState state,
      float scale,
      float limbSwing,
      float limbSwingAmount,
      float ticks,
      float renderYawOffset,
      float rotationYaw,
      float rotationPitch
   ) {
      this.collectAnimations(
         entity,
         state,
         (anim, data) -> anim.apply(motion, look, gl, scale, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, data),
         (entry, data) -> this.applyAnimation(
            entity, entry, gl, scale, data, motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch
         )
      );
      ANIMATIONS.run();
   }

   @Override
   public void applyFirstPerson(Player player, Vec3 motion, Vec3 look, AnimationState state, ItemStack stack, float ticks) {
      this.collectAnimations(
         player,
         state,
         (anim, data) -> anim.applyFirstPerson(motion, look, ticks, data),
         (entry, data) -> this.applyAnimationFP(player, entry, data, motion, look, ticks)
      );
      ANIMATIONS.run();
   }

   @Override
   protected void applyAnimation(Entity entity, AnimationEntry entry, float data, Consumer<BodyAnimation> c) {
      if (data != 0.0F) {
         if (entry.currentAnimation != null) {
            c.accept(entry.currentAnimation);
         } else {
            AnimationEventHolder event = this.js.animationEvents.get(entry.anim.key);
            if (event != null) {
               AnimationHolder anim = HolderAccess.getRandom(event, entity);
               if (anim != null) {
                  entry.currentAnimation = HolderAccess.get(anim);
                  entry.priority = anim.priority;
                  c.accept(entry.currentAnimation);
               }
            }
         }
      }
   }
}
