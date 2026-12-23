package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.heroes.FiskHeroes;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import java.util.function.Function;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class SoundDispatchData {
   public final SoundTrigger trigger;
   public final IDispatchTarget target;
   private boolean includeSender;
   private IDispatchContext context;
   private Function<World, ?> contextFunc;

   public SoundDispatchData(boolean includeSender, SoundTrigger trigger, IDispatchTarget target) {
      this.includeSender = includeSender;
      this.trigger = trigger;
      this.target = target;
   }

   public SoundDispatchData(SoundTrigger trigger, IDispatchTarget target) {
      this(true, trigger, target);
   }

   public SoundDispatchData(ByteBuf buf) {
      this.trigger = SoundTrigger.values()[MathHelper.func_76125_a(buf.readByte() & 255, 0, SoundTrigger.values().length - 1)];
      int i = buf.readByte();
      this.includeSender = (i & 1) == 1;
      this.target = DispatchTargetFormat.values()[i >> 4 & 15].fromBytes(buf);
      DispatchContextType contextType = DispatchContextType.values()[i >> 1 & 7];
      if (contextType != DispatchContextType.NONE) {
         this.contextFunc = contextType.fromBytes(buf);
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.trigger.ordinal() & 0xFF);
      int i = (this.target.getFormat().ordinal() & 15) << 4;
      if (this.includeSender) {
         i |= 1;
      }

      if (this.context != null) {
         i |= (this.context.getContextType().ordinal() & 7) << 1;
      }

      buf.writeByte(i);
      this.target.dispatchToBytes(buf);
      if (this.context != null) {
         this.context.serializeContext(buf);
      }
   }

   public SoundDispatchData contextualize(IDispatchContext context) {
      this.context = context;
      return this;
   }

   public SoundDispatchData excludeSender() {
      this.includeSender = false;
      return this;
   }

   public boolean shouldIncludeSender() {
      return this.includeSender;
   }

   public boolean isApplicable(Entity source, Side side) {
      return side.isServer() || this.includeSender || !FiskHeroes.proxy.isClientPlayer(source);
   }

   public Object getContext(World world) {
      return this.contextFunc != null ? this.contextFunc.apply(world) : (this.context != null ? this.context.createContext() : null);
   }

   public void dispatch(Entity entity) {
      this.target.getDispatcherSafe(this.trigger).dispatchAtEntity(entity, this);
   }

   public void dispatch(World world, double x, double y, double z) {
      this.target.getDispatcherSafe(this.trigger).dispatchAt(world, x, y, z, this);
   }

   public void broadcastSoundAtEntity(Entity entity) {
      this.target.getDispatcherSafe(this.trigger).broadcastAtEntity(entity, this);
   }
}
