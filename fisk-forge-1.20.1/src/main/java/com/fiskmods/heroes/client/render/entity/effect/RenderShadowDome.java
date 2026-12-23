package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.client.model.ModelSphere;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropShadowDome;
import com.fiskmods.heroes.common.entity.effect.EntityShadowDome;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderShadowDome extends Render {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/entity/shadow_dome.png");
   private final Map<Integer, ModelSphere> models = new HashMap<>();

   public RenderShadowDome() {
   }

   private ModelSphere getModel(float radius, int[] shape) {
      return this.models.computeIfAbsent(Objects.hash(radius, shape[0], shape[1]), k -> new ModelSphere(radius, shape[0], shape[1]));
   }

   public void render(EntityShadowDome entity, double x, double y, double z, float f, float partialTicks) {
      LivingEntity caster = entity.getCaster();
      HeroIteration iter = HeroTracker.iter(caster);
      TexturePair texture = TexturePair.of(TEXTURE);
      int[] shape = new int[]{36, 18};
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, caster);
         RenderPropShadowDome prop = renderer.getProp(RenderPropShadowDome.class, caster);
         if (prop != null) {
            texture = TexturePair.from(renderer, caster, prop.texture).orElse(texture);
            shape = PropAccess.getShape(prop);
         }
      }

      ModelSphere model = this.getModel(entity.getRadius(), shape);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y + entity.height / 2.0F, (float)z);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      GL11.glBlendFunc(768, 1);
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glScalef(-1.0F, 0.5F, -1.0F);
      GL11.glTranslatef((entity.ticksExisted + partialTicks) / 200.0F % 1.0F, 1.0F - entity.getCastTimer(partialTicks), 0.0F);
      texture.render(() -> model.render(1.0F));
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      GL11.glPopMatrix();
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.render((EntityShadowDome)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }
}
