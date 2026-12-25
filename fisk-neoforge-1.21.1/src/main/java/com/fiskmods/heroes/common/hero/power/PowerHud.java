package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.pack.json.BoolData;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.Dist;

/** Port fiel integral de PowerHud (1.7.10): elemento de HUD de poder lido do JSON do heropack. */
public class PowerHud {
   private final PowerHud.Type type;
   public final FloatData data;
   public final ResourceLocation texture;
   public final BiFunction<HeroIteration, Entity, Vec3> color;
   public BoolData condition = BoolData.NULL;
   public float fade;
   public float prevFade;
   public float variable;
   public float prevVariable;
   public float target;

   private PowerHud(PowerHud.Type type, FloatData data, BoolData condition, ResourceLocation texture, BiFunction<HeroIteration, Entity, Vec3> color) {
      this.type = type;
      this.data = data;
      this.condition = condition;
      this.texture = texture;
      this.color = color;
   }

   public PowerHud.Type getType() {
      return this.type;
   }

   public Vec3 getColor(Player player, HeroIteration iter, Vec3 defColor) {
      return this.color != null ? this.color.apply(iter, player) : defColor;
   }

   public float getData(Player player) {
      return this.data.get(player, 0.0F);
   }

   public boolean shouldRender(LivingEntity player) {
      return this.condition.get(player, true);
   }

   // fiel: fade 0.2F por tick; DIAL aproxima variable de target com lerp /3.0F
   public void onUpdate(LivingEntity player) {
      HeroPackLoader.loaded().ifPresent(() -> {
         if (this.type.hasFade()) {
            this.prevFade = this.fade;
            this.prevVariable = this.variable;
            if (this.shouldRender(player)) {
               if (this.fade < 1.0F) {
                  this.fade = Math.min(this.fade + 0.2F, 1.0F);
               }
            } else if (this.fade > 0.0F) {
               this.fade = Math.max(this.fade - 0.2F, 0.0F);
            }
         } else {
            this.fade = 0.0F;
         }

         if (this.type == PowerHud.Type.DIAL) {
            this.variable = this.variable + (this.target - this.variable) / 3.0F;
            if (Math.abs(this.variable) < 0.001) {
               this.variable = 0.0F;
            }
         } else {
            this.variable = 0.0F;
         }
      }, () -> {
         this.fade = 0.0F;
         this.variable = 0.0F;
      });
   }

   public static PowerHud read(JsonReader in) throws IOException {
      PowerHud.Type type = null;
      FloatData data = null;
      BoolData condition = BoolData.NULL;
      ResourceLocation texture = null;
      BiFunction<HeroIteration, Entity, Vec3> color = null;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("type") && in.peek() == JsonToken.STRING) {
               type = PowerHud.Type.valueOf(in.nextString());
               continue;
            }

            if (FMLEnvironment.dist == Dist.CLIENT) {
               if (name.equals("data")) {
                  data = FloatData.read(in);
                  if (data == FloatData.NULL) {
                     data = null;
                  }
                  continue;
               }

               if (name.equals("condition")) {
                  condition = BoolData.read(in);
                  continue;
               }

               if (name.equals("texture") && in.peek() == JsonToken.STRING) {
                  SHResourceHandler.loadAndListen(texture = ResourceLocation.parse(in.nextString()));
                  continue;
               }

               if (name.equals("color")) {
                  color = readColor(in);
                  continue;
               }
            }
         }

         in.skipValue();
      }

      in.endObject();
      return type != null && data != null ? new PowerHud(type, data, condition, texture, color) : null;
   }

   private static BiFunction<HeroIteration, Entity, Vec3> readColor(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.NUMBER) {
         Vec3 v = SHRenderHelper.getColorFromHex((int)in.nextDouble());
         return (iter, entity) -> v;
      }

      if (in.peek() == JsonToken.STRING) {
         String s = in.nextString();
         if (s.matches("^\\w+?:\\w+$")) {
            Class c = HeroRenderProp.get(s);
            return c != null ? (iter, entity) -> AbstractRenderPropColor.get(iter, entity, c, SHRenderHelper.RED) : (iter, entity) -> SHRenderHelper.RED;
         }

         try {
            Vec3 v = SHRenderHelper.getColorFromHex(Integer.decode(s));
            return (iter, entity) -> v;
         } catch (NumberFormatException e) {
            throw new IOException(e);
         }
      } else {
         in.skipValue();
         return null;
      }
   }

   public enum Type {
      CHARGE,
      PROGRESS,
      CIRCLE,
      DIAL;

      Type() {
      }

      public boolean hasFade() {
         return this == DIAL;
      }

      public static PowerHud.Type get(String key) {
         try {
            return valueOf(key);
         } catch (IllegalArgumentException e) {
            return null;
         }
      }
   }
}
