// Player de animacoes GeckoLib (.animation.json)
// Formato: animations{"animation.<ns>.<nome>":{animation_length,loop,bones:{osso:{rotation|position|scale:{"<t>":{vector,easing}}}}}}
// loop: true | false | "hold_on_last_frame"
// interpolacao: wrapRotation (caminho curto, multiplo de 360) + easing do keyframe inicial do trecho

function channelKeyframes(channelObj) {
  const frames = [];
  for (const [t, val] of Object.entries(channelObj)) {
    const vector = Array.isArray(val) ? val : (val && val.vector) || [0, 0, 0];
    const easing = (!Array.isArray(val) && val && val.easing) || 'linear';
    frames.push({ t: parseFloat(t), vector: [...vector], easing });
  }
  frames.sort((a, b) => a.t - b.t);
  return frames;
}

function ease(u, easing) {
  switch ((easing || '').toLowerCase()) {
    case 'step':
      return u >= 1 ? 1 : 0;
    case 'catmullrom':
    case 'ease_in_out':
    case 'easeinout':
      return u * u * (3 - 2 * u); // smoothstep (aprox. catmullrom)
    case 'ease_in':
    case 'easein':
      return u * u;
    case 'ease_out':
    case 'easeout':
      return 1 - (1 - u) * (1 - u);
    case 'linear':
    default:
      return u;
  }
}

// wrapRotation: leva `next` para o multiplo de 360 mais proximo de `prev`
function wrapRotation(prev, next) {
  return prev + ((((next - prev) % 360) + 540) % 360) - 180;
}

function evalChannel(frames, t, isRotation) {
  if (frames.length === 0) return null;
  if (t <= frames[0].t) return frames[0].vector;
  const last = frames[frames.length - 1];
  if (t >= last.t) return last.vector;

  let i = 0;
  while (i < frames.length - 1 && frames[i + 1].t <= t) i++;
  const a = frames[i];
  const b = frames[i + 1];
  const span = b.t - a.t;
  const u = span > 0 ? ease((t - a.t) / span, a.easing) : 1;

  const out = [0, 0, 0];
  for (let k = 0; k < 3; k++) {
    let bv = b.vector[k];
    if (isRotation) bv = wrapRotation(a.vector[k], bv);
    out[k] = a.vector[k] + (bv - a.vector[k]) * u;
  }
  return out;
}

export class AnimationPlayer {
  constructor(animJson) {
    this.animations = {};
    const raw = (animJson && animJson.animations) || {};
    for (const [name, anim] of Object.entries(raw)) {
      const channels = {}; // bone -> {rotation, position, scale} (frames)
      for (const [bone, ch] of Object.entries(anim.bones || {})) {
        const entry = {};
        if (ch.rotation) entry.rotation = channelKeyframes(ch.rotation);
        if (ch.position) entry.position = channelKeyframes(ch.position);
        if (ch.scale) entry.scale = channelKeyframes(ch.scale);
        channels[bone] = entry;
      }
      this.animations[name] = {
        name,
        length: anim.animation_length || 0,
        loop: anim.loop === undefined ? false : anim.loop,
        channels,
      };
    }
    this.current = null;
    this.time = 0;
    this.speed = 1;
    this.playing = true;
    this.finished = false;
  }

  names() {
    return Object.keys(this.animations).sort();
  }

  play(name) {
    if (this.animations[name]) {
      this.current = this.animations[name];
      this.time = 0;
      this.finished = false;
      this.playing = true;
    }
  }

  update(dt) {
    if (!this.current || !this.playing) return;
    this.time += dt * this.speed;
    const len = this.current.length;
    if (len <= 0) return;
    if (this.time > len) {
      if (this.current.loop === true) {
        this.time = this.time % len;
      } else {
        // false ou "hold_on_last_frame": segura no fim
        this.time = len;
        this.finished = true;
        this.playing = false;
      }
    }
  }

  // pose atual -> Map bone -> {rot, pos, scale} (graus / unidades do modelo)
  pose() {
    const out = new Map();
    if (!this.current) return out;
    for (const [bone, ch] of Object.entries(this.current.channels)) {
      const entry = {};
      if (ch.rotation) entry.rot = evalChannel(ch.rotation, this.time, true);
      if (ch.position) entry.pos = evalChannel(ch.position, this.time, false);
      if (ch.scale) entry.scale = evalChannel(ch.scale, this.time, false);
      out.set(bone, entry);
    }
    return out;
  }
}
