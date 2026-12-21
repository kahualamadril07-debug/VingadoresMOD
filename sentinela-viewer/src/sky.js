// Aba Céu: gradientes + estrelas + Terra 2 (texturas reais do mod)
import * as THREE from 'three';

const TEX = '/assets/sentinela/textures/environment/';

const PRESETS = {
  incursao: {
    top: 0x1a0508, bottom: 0x7a1408, fog: 0x3a0a06, fogDensity: 0.055,
    star: 0xffb090, starOpacity: 0.5, planet: true,
  },
  crepusculo: {
    top: 0x2a0f2e, bottom: 0xc2472a, fog: 0x51202e, fogDensity: 0.035,
    star: 0xffe0c0, starOpacity: 0.35, planet: true,
  },
  vazio: {
    top: 0x020208, bottom: 0x0a0a1a, fog: 0x05050d, fogDensity: 0.012,
    star: 0xbfc8ff, starOpacity: 1.0, planet: true,
  },
};

function gradientTexture(topHex, bottomHex) {
  const c = document.createElement('canvas');
  c.width = 2; c.height = 256;
  const ctx = c.getContext('2d');
  const g = ctx.createLinearGradient(0, 0, 0, 256);
  g.addColorStop(0, '#' + topHex.toString(16).padStart(6, '0'));
  g.addColorStop(1, '#' + bottomHex.toString(16).padStart(6, '0'));
  ctx.fillStyle = g;
  ctx.fillRect(0, 0, 2, 256);
  const t = new THREE.CanvasTexture(c);
  t.colorSpace = THREE.SRGBColorSpace;
  return t;
}

export class SkyPlayer {
  constructor(scene) {
    this.scene = scene;
    this.group = new THREE.Group();
    scene.add(this.group);

    // abóbada com gradiente
    this.dome = new THREE.Mesh(
      new THREE.SphereGeometry(120, 32, 20),
      new THREE.MeshBasicMaterial({ side: THREE.BackSide, depthWrite: false }),
    );
    this.group.add(this.dome);

    // estrelas
    const N = 900;
    const pos = new Float32Array(N * 3);
    for (let i = 0; i < N; i++) {
      const v = new THREE.Vector3().randomDirection().multiplyScalar(100 + Math.random() * 15);
      pos.set([v.x, Math.abs(v.y) * 0.9 - 5, v.z], i * 3);
    }
    const g = new THREE.BufferGeometry();
    g.setAttribute('position', new THREE.BufferAttribute(pos, 3));
    this.starMat = new THREE.PointsMaterial({
      color: 0xbfc8ff, size: 0.9, sizeAttenuation: true,
      transparent: true, opacity: 1, depthWrite: false,
    });
    this.stars = new THREE.Points(g, this.starMat);
    this.group.add(this.stars);

    // Terra 2 (planeta em chamas) + halo
    const loader = new THREE.TextureLoader();
    const planetTex = loader.load(TEX + 'terra2.png');
    planetTex.colorSpace = THREE.SRGBColorSpace;
    planetTex.magFilter = THREE.NearestFilter;
    this.planet = new THREE.Mesh(
      new THREE.CircleGeometry(16, 48),
      new THREE.MeshBasicMaterial({ map: planetTex, transparent: true, depthWrite: false }),
    );
    this.planet.position.set(-42, 22, -85);
    this.group.add(this.planet);

    const glowTex = loader.load(TEX + 'glow.png');
    glowTex.colorSpace = THREE.SRGBColorSpace;
    this.planetGlow = new THREE.Mesh(
      new THREE.PlaneGeometry(60, 60),
      new THREE.MeshBasicMaterial({
        map: glowTex, transparent: true, opacity: 0.55,
        blending: THREE.AdditiveBlending, depthWrite: false,
      }),
    );
    this.planetGlow.position.copy(this.planet.position).add(new THREE.Vector3(0, 0, -0.5));
    this.group.add(this.planetGlow);

    // estrelas cadentes / riscos (streak.png) distantes
    const streakTex = loader.load(TEX + 'streak.png');
    streakTex.colorSpace = THREE.SRGBColorSpace;
    this.streaks = [];
    for (let i = 0; i < 3; i++) {
      const m = new THREE.Mesh(
        new THREE.PlaneGeometry(18, 2.2),
        new THREE.MeshBasicMaterial({
          map: streakTex, transparent: true, opacity: 0,
          blending: THREE.AdditiveBlending, depthWrite: false,
        }),
      );
      m.position.set(-40 + i * 35, 18 + i * 12, -70 - i * 8);
      m.rotation.z = -0.5 - i * 0.25;
      this.group.add(m);
      this.streaks.push(m);
    }

    this.t = 0;
    this.orbit = true;
    this.fogAmount = 0.5;
    this.applyPreset('incursao');
  }

  applyPreset(name) {
    const p = PRESETS[name] || PRESETS.incursao;
    this.preset = p;
    if (this.dome.material.map) this.dome.material.map.dispose();
    this.dome.material.map = gradientTexture(p.top, p.bottom);
    this.dome.material.needsUpdate = true;
    this.scene.fog = new THREE.FogExp2(p.fog, p.fogDensity * this.fogAmount * 2);
    this.starMat.color.setHex(p.star);
    this.starMat.opacity = p.starOpacity;
  }

  setFog(v) {
    this.fogAmount = v;
    if (this.preset) {
      this.scene.fog = new THREE.FogExp2(this.preset.fog, this.preset.fogDensity * v * 2);
    }
  }

  setStars(v) {
    this.starMat.opacity = Math.min(1, this.preset.starOpacity * v);
    this.starMat.size = 0.55 + v * 0.45;
  }

  setPlanet(on) {
    this.planet.visible = this.planetGlow.visible = on;
  }

  update(dt) {
    this.t += dt;
    if (this.orbit) {
      this.group.rotation.y += dt * 0.012;
    }
    this.stars.rotation.y += dt * 0.004;
    // riscos ocasionais
    this.streaks.forEach((m, i) => {
      const u = (this.t * 0.13 + i * 0.37) % 1;
      m.material.opacity = u < 0.25 ? Math.sin((u / 0.25) * Math.PI) * 0.8 : 0;
      m.position.x += dt * 6;
      if (m.position.x > 60) m.position.x = -60;
    });
  }
}
