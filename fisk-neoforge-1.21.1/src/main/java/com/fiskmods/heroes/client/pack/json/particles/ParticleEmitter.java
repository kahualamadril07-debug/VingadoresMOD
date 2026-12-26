// Port fiel do original 1.7.10 (Fase 6m) - um emissor de particulas de um JsonParticles.
// NOTA (1.21.1): o ramo vanilla (EffectRenderer.addEffect por nome 1.7) vira
// particleEngine.createParticle via registro de tipos — nomes legados
// (reddust/mobSpell_*) sem equivalente direto retornam null.
package com.fiskmods.heroes.client.pack.json.particles;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.particle.ParticleConstructor;
import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class ParticleEmitter {
   private static final Pattern PATTERN = Pattern.compile("reddust|^mobSpell(?:|Ambient)_(\\d*\\.\\d+|\\d+)$");
   public final ParticleConstructor constructor;
   public final BodyPart anchor;
   public final PerspectiveArg<Integer> amount = new PerspectiveArg<>(1, JsonReader::nextInt);
   public final PerspectiveArg<float[]> offset = new PerspectiveArg<>(new float[3], JsonHelper::readArray3f);
   public final PerspectiveArg<float[]> motion = new PerspectiveArg<>(new float[3], JsonHelper::readArray3f);
   public final PerspectiveArg<float[]> randOffset = new PerspectiveArg<>(new float[3], JsonHelper::readArray3f);
   public final PerspectiveArg<float[]> randMotion = new PerspectiveArg<>(new float[3], JsonHelper::readArray3f);
   public final PerspectiveBoolean condition = new PerspectiveBoolean(true);
   public final PerspectiveBoolean mirror = new PerspectiveBoolean(false);
   public final PerspectiveBoolean lockFPYaw = new PerspectiveBoolean(false);
   public final boolean isRGB;

   private ParticleEmitter(JsonReader in) throws IOException {
      BodyPart part = null;
      String s = null;
      double maxDist = 64.0;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            JsonToken next = in.peek();
            if (name.equals("type") && next == JsonToken.STRING) {
               s = in.nextString();
               continue;
            }

            if (name.equals("anchor") && next == JsonToken.STRING) {
               part = BodyPart.getOrDefault(in.nextString(), null);
               continue;
            }

            if (name.equals("maxDistance") && next == JsonToken.NUMBER) {
               maxDist = in.nextDouble();
               continue;
            }

            switch (name) {
               case "amount":
                  this.amount.read(in, next);
                  continue;
               case "offset":
                  this.offset.read(in, next);
                  continue;
               case "motion":
                  this.motion.read(in, next);
                  continue;
               case "randOffset":
                  this.randOffset.read(in, next);
                  continue;
               case "randMotion":
                  this.randMotion.read(in, next);
                  continue;
               case "condition":
                  this.condition.read(in, next);
                  continue;
               case "mirror":
                  this.mirror.read(in, next);
                  continue;
               case "lockFPYaw":
                  this.lockFPYaw.read(in, next);
                  continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      this.anchor = part;

      try {
         if (s != null && s.startsWith("minecraft:")) {
            String s1 = s.substring(10);
            this.isRGB = PATTERN.matcher(s1).matches();
            this.constructor = (w, x, y, z, mx, my, mz) -> {
               net.minecraft.core.particles.ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.get(ResourceLocation.parse("minecraft:" + s1));
               return type instanceof net.minecraft.core.particles.SimpleParticleType simple
                  ? Minecraft.getInstance().particleEngine.createParticle(simple, x, y, z, mx, my, mz)
                  : null;
            };
         } else {
            SHParticleType type = SHParticleType.valueOf(s);
            double dist = maxDist;
            this.isRGB = type.isRGB;
            this.constructor = (w, x, y, z, mx, my, mz) -> SHParticlesClient.spawnParticleClient(type, x, y, z, mx, my, mz, dist);
         }
      } catch (Exception e) {
         throw new IOException(String.format("Unknown particle type: %s", s));
      }
   }

   public static ParticleEmitter read(JsonReader in) throws IOException {
      return new ParticleEmitter(in);
   }
}
