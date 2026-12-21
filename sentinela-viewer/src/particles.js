// Aba Efeitos: reproduz as texturas de environment do mod como efeitos animados.
// texturas reais: /assets/sentinela/textures/environment/{ring,streak,glow,grid,terra2_fire}.png
import * as THREE from 'three';

const TEX = '/assets/sentinela/textures/environment/';

function loadTex(loader, name) {
  const t = loader.load(TEX + name + '.png');
  t.magFilter = THREE.NearestFilter;
  t.minFilter = THREE.NearestFilter;
  t.colorSpace = THREE.SRGBColorSpace;
  return t;
}

export const FX_LIST = [
  { id: 'ring', name: 'Anel do Force Field', desc: 'O anel de energia que se expande ao redor do Total (ring.png).' },
  { id: 'streak', name: 'Rastro / Muzzle', desc: 'O rastro de energia dos ataques e do boost do míssil (streak.png).' },
  { id: 'glow', name: 'Halo de Energia', desc: 'O brilho suave dos núcleos e da aura do parasita (glow.png).' },
  { id: 'grid', name: 'Grade do Campo', desc: 'A grade esférica do force field de proteção (grid.png).' },
  { id: 'terra2_fire', name: 'Fogo da Terra 2', desc: 'O planeta em chamas visto durante o ritual (terra2_fire.png).' },
];

export class FxPlayer {
  constructor(scene) {
    this.scene = scene;
    this.loader = new THREE.TextureLoader();
    this.group = new THREE.Group();
    scene.add(this.group);
    this.tex = {
      ring: loadTex(this.loader, 'ring'),
      streak: loadTex(this.loader, 'streak'),
      glow: loadTex(this.loader, 'glow'),
      grid: loadTex(this.loader, 'grid'),
      terra2_fire: loadTex(this.loader, 'terra2_fire'),
    };
    this.current = null;
    this.t = 0;
    this.speed = 1;
    this.size = 1;
    this.loop = true;
  }

  set(id) {
    this.dispose();
    this.t = 0;
    const g = this.group;
    const S = () => this.size;

    if (id === 'ring') {
      // anel horizontal expandindo + 2 aneis em atraso
      this.rings = [];
      for (let i = 0; i < 3; i++) {
        const m = new THREE.Mesh(
          new THREE.PlaneGeometry(4, 4),
          new THREE.MeshBasicMaterial({
            map: this.tex.ring, transparent: true, depthWrite: false,
            blending: THREE.AdditiveBlending, side: THREE.DoubleSide,
          }),
        );
        m.rotation.x = -Math.PI / 2;
        g.add(m);
        this.rings.push(m);
      }
    } else if (id === 'streak') {
      // rastro disparando na diagonal, repetindo
      const m = new THREE.Mesh(
        new THREE.PlaneGeometry(6, 1.6),
        new THREE.MeshBasicMaterial({
          map: this.tex.streak, transparent: true, depthWrite: false,
          blending: THREE.AdditiveBlending, side: THREE.DoubleSide,
        }),
      );
      m.rotation.z = Math.PI / 6;
      g.add(m);
      this.streak = m;
    } else if (id === 'glow') {
      // halo pulsante (2 camadas)
      this.glows = [];
      for (let i = 0; i < 2; i++) {
        const m = new THREE.Mesh(
          new THREE.PlaneGeometry(5, 5),
          new THREE.MeshBasicMaterial({
            map: this.tex.glow, transparent: true, depthWrite: false,
            blending: THREE.AdditiveBlending, side: THREE.DoubleSide,
          }),
        );
        g.add(m);
        this.glows.push(m);
      }
    } else if (id === 'grid') {
      // casca esférica de grade girando
      const m = new THREE.Mesh(
        new THREE.SphereGeometry(3, 24, 16),
        new THREE.MeshBasicMaterial({
          map: this.tex.grid, transparent: true, depthWrite: false,
          blending: THREE.AdditiveBlending, side: THREE.DoubleSide, opacity: 0.85,
        }),
      );
      g.add(m);
      this.grid = m;
    } else if (id === 'terra2_fire') {
      // planeta em chamas: esfera com scroll de fogo + halo
      const fire = new THREE.Mesh(
        new THREE.SphereGeometry(3, 32, 24),
        new THREE.MeshBasicMaterial({ map: this.tex.terra2_fire }),
      );
      g.add(fire);
      const halo = new THREE.Mesh(
        new THREE.PlaneGeometry(11, 11),
        new THREE.MeshBasicMaterial({
          map: this.tex.glow, transparent: true, depthWrite: false,
          blending: THREE.AdditiveBlending, opacity: 0.7, side: THREE.DoubleSide,
        }),
      );
      g.add(halo);
      this.fire = fire;
      this.halo = halo;
    }
    this.current = id;
  }

  dispose() {
    for (const c of [...this.group.children]) {
      c.geometry?.dispose();
      c.material?.dispose();
      this.group.remove(c);
    }
    this.rings = this.streak = this.glows = this.grid = this.fire = this.halo = null;
    this.current = null;
  }

  update(dt, camera) {
    if (!this.current) return;
    this.t += dt * this.speed;
    const t = this.t;
    const S = this.size;

    if (this.rings) {
      const period = 2.2;
      this.rings.forEach((m, i) => {
        const u = ((t / period + i / 3) % 1);
        const s = (0.4 + u * 2.6) * S;
        m.scale.set(s, s, 1);
        m.material.opacity = (1 - u) * 0.9;
      });
    }
    if (this.streak) {
      const period = 1.6;
      const u = (t % period) / period;
      this.streak.position.x = (-3 + u * 6) * S;
      this.streak.scale.set(1.6 * S, S, 1);
      this.streak.material.opacity = Math.sin(u * Math.PI);
    }
    if (this.glows) {
      this.glows.forEach((m, i) => {
        const pulse = 1 + 0.18 * Math.sin(t * (2 + i) + i * 1.7);
        const s = (2.6 + i * 1.4) * pulse * S;
        m.scale.set(s, s, 1);
        m.material.opacity = (0.75 - i * 0.3) * (0.8 + 0.2 * Math.sin(t * 3 + i));
        if (camera) m.quaternion.copy(camera.quaternion);
      });
    }
    if (this.grid) {
      this.grid.rotation.y = t * 0.35;
      this.grid.rotation.x = Math.sin(t * 0.2) * 0.25;
      const pulse = 1 + 0.05 * Math.sin(t * 2.2);
      this.grid.scale.setScalar(pulse * S);
    }
    if (this.fire) {
      this.fire.rotation.y = t * 0.3;
      this.fire.scale.setScalar(S);
      // scroll do fogo
      const map = this.fire.material.map;
      map.wrapS = map.wrapT = THREE.RepeatWrapping;
      map.offset.y = -t * 0.12;
      this.halo.scale.setScalar((1.2 + 0.1 * Math.sin(t * 2)) * S * 3.4);
      if (camera) this.halo.quaternion.copy(camera.quaternion);
    }

    if (!this.loop && this.current !== 'ring' && t > 3) {
      // efeitos one-shot param no fim (ring/grid/glow sao ciclicos)
    }
  }
}
