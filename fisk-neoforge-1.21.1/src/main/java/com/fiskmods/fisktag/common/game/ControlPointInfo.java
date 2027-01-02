package com.fiskmods.fisktag.common.game;

import com.fiskmods.heroes.util.SaveHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Port fiel de ControlPointInfo (fisktag 1.7.10): parâmetros de um ponto de controle (nome/range/height/edges). */
public class ControlPointInfo {
   public static final ControlPointInfo EMPTY = new ControlPointInfo((String)null);
   private final String unlocalizedName;
   private final float range;
   private final float height;
   private final int edges;

   public ControlPointInfo(String name, float range, float height, int edges) {
      this.unlocalizedName = name != null && name.isEmpty() ? null : name;
      this.range = range;
      this.height = height;
      this.edges = Mth.clamp(edges, 0, 255);
   }

   public ControlPointInfo(String unlocalizedName) {
      this(unlocalizedName, 1.0F, 2.0F, 24);
   }

   public ControlPointInfo(CompoundTag nbt) {
      this(
         nbt.contains("Name", net.minecraft.nbt.Tag.TAG_STRING) ? nbt.getString("Name") : null, nbt.getFloat("Range"), nbt.getFloat("Height"), nbt.getByte("Edges") & 255
      );
   }

   public ControlPointInfo(ByteBuf buf) {
      this(SaveHelper.readUTF8String(buf), buf.readFloat(), buf.readFloat(), buf.readByte() & 255);
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      if (this.unlocalizedName != null) {
         nbt.putString("Name", this.unlocalizedName);
      }

      nbt.putFloat("Range", this.range);
      nbt.putFloat("Height", this.height);
      nbt.putByte("Edges", (byte)this.edges);
      return nbt;
   }

   public void toBytes(ByteBuf buf) {
      SaveHelper.writeUTF8String(buf, this.unlocalizedName != null ? this.unlocalizedName : "");
      buf.writeFloat(this.range);
      buf.writeFloat(this.height);
      buf.writeByte(this.edges);
   }

   public String getUnlocalizedName() {
      return this.unlocalizedName;
   }

   public String getLocalizedName() {
      return Component.translatable(this.getUnlocalizedName()).getString();
   }

   public float getRange() {
      return this.range + 0.5F;
   }

   public float getHeight() {
      return this.height;
   }

   public int getEdges() {
      return this.edges;
   }

   public static ControlPointInfo read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.STRING) {
         return new ControlPointInfo(in.nextString());
      }

      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      }

      String unlocalizedName = null;
      float range = 1.0F;
      float height = 2.0F;
      int edges = 24;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("name") && in.peek() == JsonToken.STRING) {
               unlocalizedName = in.nextString();
               continue;
            }

            if (name.equals("range") && in.peek() == JsonToken.NUMBER) {
               range = (float)in.nextDouble();
               continue;
            }

            if (name.equals("height") && in.peek() == JsonToken.NUMBER) {
               height = (float)in.nextDouble();
               continue;
            }

            if (name.equals("edges") && in.peek() == JsonToken.NUMBER) {
               edges = (int)in.nextDouble();
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new ControlPointInfo(unlocalizedName, range, height, edges);
   }
}
