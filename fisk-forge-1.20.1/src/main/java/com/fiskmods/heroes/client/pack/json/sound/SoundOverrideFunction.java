package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.heroes.client.pack.js.JSObject;
import com.fiskmods.heroes.client.pack.js.JSObjectReader;
import com.fiskmods.heroes.pack.accessor.JSSound;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.util.FiskServerUtils;
import javax.script.ScriptException;
import net.minecraft.world.level.entity.Entity;

public class SoundOverrideFunction extends JSObject<SoundOverrideFunction, ISoundOverrideFunction> {
   public static final JSObjectReader<SoundOverrideFunction> READER = new JSObjectReader<>(
      SoundOverrideFunction::new, "sound override function", "events/sounds/"
   );

   public SoundOverrideFunction(String raw) throws ScriptException {
      super(ISoundOverrideFunction.class, raw);
   }

   public boolean continuePlaying(Entity entity, MovingSoundEvent sound) {
      return FiskServerUtils.getAsBoolean(this.object.continuePlaying(JSEntity.wrap(entity), JSSound.wrap(sound)), false);
   }
}
