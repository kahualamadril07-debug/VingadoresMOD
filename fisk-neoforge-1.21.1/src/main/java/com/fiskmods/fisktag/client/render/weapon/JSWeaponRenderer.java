package com.fiskmods.fisktag.client.render.weapon;

import com.fiskmods.heroes.client.pack.js.JSRendererClass;
import com.fiskmods.heroes.client.pack.js.hero.AnimationHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ModelHolder;
import com.fiskmods.heroes.client.pack.js.hero.TickableResource;
import com.fiskmods.heroes.client.pack.json.hero.ResourceMap;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.js.JSClassReader;
import com.fiskmods.heroes.pack.js.JSScript;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.script.ScriptException;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;

/** Port fiel de JSWeaponRenderer (fisktag 1.7.10): renderer JS das armas do fisktag.
 *  NOTA (1.21.1): IResourceManager vira ResourceManager (molde JSRendererClass). */
@Accessor
public class JSWeaponRenderer extends JSRendererClass<JSWeaponRenderer> {
   public static final String RENDERER_DIR = "renderers/fisktag/weapons/";
   public static final String TEXTURE_DIR = "textures/fisktag/weapons/";
   public static final JSClassReader<JSWeaponRenderer> READER = new JSClassReader<>(JSWeaponRenderer::new, "renderers/fisktag/weapons/");
   ModelHolder modelHolder;
   public float opacity = 1.0F;
   public final WeaponCrosshair crosshair = new WeaponCrosshair();
   final List<WeaponBeamRenderProp> beams = new ArrayList<>();
   final List<WeaponLineEffect> lines = new ArrayList<>();
   final List<WeaponOverlay> overlays = new ArrayList<>();
   final List<AnimationHolder> playerAnimations = new ArrayList<>();

   private JSWeaponRenderer(ResourceManager manager, String s, JSWeaponRenderer parent) throws ScriptException {
      super(manager, s, parent);
   }

   @Override
   protected void load(ResourceManager manager, Minecraft mc) throws IOException {
      super.load(manager, mc);
      HolderAccess.load(this.crosshair, manager);
   }

   @Override
   protected void onInit() {
      super.onInit();
      HolderAccess.init(this.crosshair);
   }

   JSScript getScript() {
      return this.script;
   }

   ResourceMap getResources() {
      return this.resources;
   }

   List<TickableResource> getTickables() {
      return this.tickables;
   }

   @Override
   protected JSClassReader<JSWeaponRenderer> getReader() {
      return READER;
   }

   @Override
   protected String getTextureDir() {
      return "textures/fisktag/weapons/";
   }

   @Accessor.ParamNames("model")
   @Accessor.ParamDescs("The model resource object")
   @Accessor.Desc("Sets the model to render.")
   public void setModel(ModelHolder obj) {
      this.modelHolder = obj;
   }

   public WeaponBeamRenderProp bindBeamProperty() {
      this.assertInit("bindBeamProperty");
      WeaponBeamRenderProp prop = new WeaponBeamRenderProp();
      this.beams.add(prop);
      return prop;
   }

   public WeaponOverlay bindOverlay() {
      this.assertInit("bindOverlay");
      WeaponOverlay overlay = new WeaponOverlay();
      this.overlays.add(overlay);
      return overlay;
   }

   public WeaponLineEffect createLineEffect() {
      this.assertInit("createLineEffect");
      WeaponLineEffect effect = new WeaponLineEffect();
      this.lines.add(effect);
      return effect;
   }

   @Accessor.ParamNames("value")
   @Accessor.ParamDescs("The animation resource object")
   @Accessor.Desc("Binds the specified player animation to the weapon.\n\nCan only be invoked during the init() phase.")
   public void addPlayerAnimation(AnimationHolder value) {
      this.assertInit("addPlayerAnimation");
      this.playerAnimations.add(value);
      HolderAccess.addDependant(value);
   }
}
