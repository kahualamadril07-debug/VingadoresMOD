package com.sentinela.client;
import com.sentinela.SentinelaMod;
import com.sentinela.entity.IncursionMobEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class IncursionMobRenderer<T extends IncursionMobEntity> extends GeoEntityRenderer<T> {
    public IncursionMobRenderer(EntityRendererFactory.Context context, String model) {
        super(context, new DefaultedEntityGeoModel<>(Identifier.of(SentinelaMod.MOD_ID, model)));
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.55f;
    }
}
