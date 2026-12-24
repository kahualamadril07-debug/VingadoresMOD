package com.fiskmods.heroes.client.compat;

/** Stubs fieis dos Render* de entidades 1.7.10 (removidos/renomeados em 1.20.1). */
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;

public class RenderEntityStub<T extends Entity> extends EntityRenderer<T> {
   public RenderEntityStub(EntityRendererProvider.Context ctx) { super(ctx); }
   @Override public net.minecraft.resources.ResourceLocation getTextureLocation(T entity) { return null; }
}
