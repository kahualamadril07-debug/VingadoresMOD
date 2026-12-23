package com.fiskmods.fisktag.common.game;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;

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
      this.edges = MathHelper.func_76125_a(edges, 0, 255);
   }

   public ControlPointInfo(String unlocalizedName) {
      this(unlocalizedName, 1.0F, 2.0F, 24);
   }

   public ControlPointInfo(NBTTagCompound nbt) {
      this(
         nbt.func_150297_b("Name", 8) ? nbt.func_74779_i("Name") : null, nbt.func_74760_g("Range"), nbt.func_74760_g("Height"), nbt.func_74771_c("Edges") & 255
      );
   }

   public ControlPointInfo(ByteBuf buf) {
      this(ByteBufUtils.readUTF8String(buf), buf.readFloat(), buf.readFloat(), buf.readByte() & 255);
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      if (this.unlocalizedName != null) {
         nbt.func_74778_a("Name", this.unlocalizedName);
      }

      nbt.func_74776_a("Range", this.range);
      nbt.func_74776_a("Height", this.height);
      nbt.func_74774_a("Edges", (byte)this.edges);
      return nbt;
   }

   public void toBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, this.unlocalizedName != null ? this.unlocalizedName : "");
      buf.writeFloat(this.range);
      buf.writeFloat(this.height);
      buf.writeByte(this.edges);
   }

   public String getUnlocalizedName() {
      return this.unlocalizedName;
   }

   public String getLocalizedName() {
      return StatCollector.func_74838_a(this.getUnlocalizedName());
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
