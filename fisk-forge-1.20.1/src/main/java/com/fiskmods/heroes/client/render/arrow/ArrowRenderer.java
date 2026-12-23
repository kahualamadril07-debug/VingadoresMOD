package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.client.model.item.ModelArrow;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJson;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectArchery;
import com.fiskmods.heroes.client.render.item.weapon.LiveryRenderer;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskSimpleRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.resources.ResourceLocation;

public class ArrowRenderer extends FiskRegistryEntry<ArrowRenderer> {
   public static final FiskSimpleRegistry<ArrowRenderer> REGISTRY = new FiskSimpleRegistry<>("fiskheroes", "normal");
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/heroes/arrow/arrow.png");
   protected static final ModelArrow MODEL = new ModelArrow();
   protected static Minecraft mc = Minecraft.getMinecraft();
   protected static ItemRenderer itemRenderer = new ItemRenderer(mc);

   public ArrowRenderer() {
   }

   public static void register(String key, ArrowRenderer value) {
      REGISTRY.putObject(key, value);
   }

   public static void register(ArrowType key, ArrowRenderer value) {
      register(key.delegate.name(), value);
   }

   public static ArrowRenderer get(String key) {
      return REGISTRY.getObject(key);
   }

   public static ArrowRenderer get(ArrowType key) {
      return get(key.delegate.name());
   }

   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      HeroIteration iter = HeroIteration.get(arrow.getHero());
      Entity shooter = arrow.getShooter();
      TexturePair texture = TexturePair.NULL;
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, shooter);
         if (renderer instanceof HeroRendererJson) {
            HeroEffectArchery effect = renderer.getEffect(HeroEffectArchery.class, shooter);
            if (effect != null) {
               texture = TexturePair.from(renderer, shooter, effect.textureArrow);
            }
         } else {
            texture = LiveryRenderer.getLivery(shooter, renderer, "ARROW");
         }
      }

      texture.orElse(TexturePair.of(TEXTURE)).render(() -> MODEL.render(0.0625F));
   }

   public void preRender(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
   }
}
