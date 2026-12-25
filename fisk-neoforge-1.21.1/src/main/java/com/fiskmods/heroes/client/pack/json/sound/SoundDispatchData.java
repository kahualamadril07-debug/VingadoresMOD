package com.fiskmods.heroes.client.pack.json.sound;

/** Port fiel de SoundDispatchData (1.7.10): dados de despacho de som (rede na fase 7). */
public class SoundDispatchData {
   public final boolean self;
   public final SoundTrigger trigger;
   public final IDispatchTarget target;

   public SoundDispatchData(boolean self, SoundTrigger trigger, IDispatchTarget target) {
      this.self = self;
      this.trigger = trigger;
      this.target = target;
   }
}
