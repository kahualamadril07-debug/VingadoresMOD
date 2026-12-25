package com.fiskmods.heroes.common.hero.power;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.util.function.BiFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de PowerHud (1.7.10) — declaracoes fieis usadas pelo nucleo dos poderes (read/getType/getData).
 * Renderizacao completa (SHResourceHandler/BoolData/FloatData — cliente) na fase 4.
 */
public class PowerHud {
   private final PowerHud.Type type;
   public final Object data;
   public final ResourceLocation texture;
   public final BiFunction<HeroIteration, Entity, Vec3> color;
   public Object condition;
   public float fade;
   public float prevFade;
   public float variable;
   public float prevVariable;
   public float target;

   private PowerHud(PowerHud.Type type, Object data, Object condition, ResourceLocation texture, BiFunction<HeroIteration, Entity, Vec3> color) {
      this.type = type;
      this.data = data;
      this.condition = condition;
      this.texture = texture;
      this.color = color;
   }

   public PowerHud.Type getType() {
      return this.type;
   }

   public static PowerHud read(JsonReader in) throws IOException {
      // fiel: leitura do HUD JSON (fase 4 — cliente)
      return null;
   }

   public static enum Type {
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
