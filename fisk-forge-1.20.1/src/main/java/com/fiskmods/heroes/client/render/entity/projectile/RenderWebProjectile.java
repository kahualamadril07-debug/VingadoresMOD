package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.RenderPropWebs;
import com.fiskmods.heroes.common.entity.projectile.AbstractEntityWeb;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.function.Function;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.Render;
import com.fiskmods.heroes.client.compat.TextureUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.common.compat.ForgeDirection;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderWebProjectile extends Render {
   private static final int[] ROT_MATRIX = new int[]{0, 0, 2, 0, 3, 1};
   private final Function<RenderPropWebs, MultiTexture> textureFunc;
   private final TexturePair defaultTexture;
   private final float webSize;

   public RenderWebProjectile(float size, Function<RenderPropWebs, MultiTexture> func, ResourceLocation defTex) {
      this.webSize = size;
      this.textureFunc = func;
      this.defaultTexture = TexturePair.of(defTex);
   }

   public RenderWebProjectile() {
      this(8.0F, t -> t.textureSmall, RenderWebRope.TEXTURE);
   }

   public void doRender(AbstractEntityWeb entity, double x, double y, double z, float f, float partialTicks) {
      Tessellator tessellator = Tessellator.instance;
      ForgeDirection dir = ForgeDirection.getOrientation(entity.blockSide);
      float grapple = SHRenderHelper.interpolate(entity.grappleTimer, entity.prevGrappleTimer);
      float in = FiskMath.lerp(8.0F, -1.5F, grapple) / 16.0F;
      float w = FiskMath.lerp(2.0F, this.webSize, grapple) / 32.0F;
      float alpha = 1.0F - (entity.ticksExisted + partialTicks - 20.0F) / (entity.getLifespan() - 20);
      Entity shooter = entity.getShooter();
      HeroIteration iter = HeroTracker.iter(shooter);
      TexturePair texture = HeroRenderProp.get(
            iter, shooter, RenderPropWebs.class, (r, p) -> TexturePair.from(r, shooter, this.textureFunc.apply(p)), TexturePair.NULL
         )
         .orElse(this.defaultTexture);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y + entity.height / 2.0F, (float)z);
      this.rotateEntity(entity, dir, partialTicks);
      GL11.glRotatef(entity.getEntityId() * 20, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, 0.0F, -0.05875F);
      SHRenderHelper.setupRenderHero(false);
      RenderHelper.enableStandardItemLighting();
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glEnable(32826);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
      texture.render(() -> this.render(entity, tessellator, dir, w, in));
      GL11.glDisable(32826);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
      RenderHelper.enableStandardItemLighting();
      SHRenderHelper.finishRenderHero(false);
   }

   public void render(AbstractEntityWeb entity, Tessellator tessellator, ForgeDirection dir, float w, float in) {
      TextureUtil.func_152777_a(false, false, 1.0F);
      tessellator.startDrawingQuads();
      if (!entity.inGround) {
         tessellator.setNormal(0.0F, 1.0F, 0.0F);
      } else {
         tessellator.setNormal(dir.offsetX, dir.offsetY, dir.offsetZ);
      }

      tessellator.addVertexWithUV(-w, 0.0, in, 0.0, 0.5);
      tessellator.addVertexWithUV(0.0, 0.0, 0.0, 0.5, 0.5);
      tessellator.addVertexWithUV(0.0, w, in, 0.5, 0.0);
      tessellator.addVertexWithUV(-w, w, in, 0.0, 0.0);
      tessellator.addVertexWithUV(w, 0.0, in, 1.0, 0.5);
      tessellator.addVertexWithUV(w, w, in, 1.0, 0.0);
      tessellator.addVertexWithUV(0.0, w, in, 0.5, 0.0);
      tessellator.addVertexWithUV(0.0, 0.0, 0.0, 0.5, 0.5);
      tessellator.addVertexWithUV(-w, 0.0, in, 0.0, 0.5);
      tessellator.addVertexWithUV(-w, -w, in, 0.0, 1.0);
      tessellator.addVertexWithUV(0.0, -w, in, 0.5, 1.0);
      tessellator.addVertexWithUV(0.0, 0.0, 0.0, 0.5, 0.5);
      tessellator.addVertexWithUV(0.0, -w, in, 0.5, 1.0);
      tessellator.addVertexWithUV(w, -w, in, 1.0, 1.0);
      tessellator.addVertexWithUV(w, 0.0, in, 1.0, 0.5);
      tessellator.addVertexWithUV(0.0, 0.0, 0.0, 0.5, 0.5);
      tessellator.draw();
      TextureUtil.func_147945_b();
   }

   public void rotateEntity(AbstractEntityWeb entity, ForgeDirection dir, float partialTicks) {
      if (entity.inGround) {
         if (dir.offsetY != 0) {
            GL11.glRotatef(-90 * dir.offsetY, 1.0F, 0.0F, 0.0F);
         } else {
            GL11.glRotatef(90 * ROT_MATRIX[dir.ordinal()], 0.0F, 1.0F, 0.0F);
         }
      } else {
         GL11.glRotatef(SHRenderHelper.interpolate(entity.rotationYaw, entity.prevRotationYaw) + 180.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(SHRenderHelper.interpolate(entity.rotationPitch, entity.prevRotationPitch), 1.0F, 0.0F, 0.0F);
      }
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.doRender((AbstractEntityWeb)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }
}
