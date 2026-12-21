// Teste de sanidade do parser (roda em Node, sem WebGL)
import { readFileSync } from 'fs';
import { buildModel } from '../src/geo.js';
import { AnimationPlayer } from '../src/anim.js';

const BASE = new URL('../../sentinela-forge-1.20.1/src/main/resources/assets/sentinela/', import.meta.url);
const files = ['missil', 'soldado_da_terra_2', 'o_vazio', 'sentinela'];

for (const name of files) {
  const geoJson = JSON.parse(readFileSync(new URL(`geo/entity/${name}.geo.json`, BASE)));
  const animJson = JSON.parse(readFileSync(new URL(`animations/entity/${name}.animation.json`, BASE)));
  const model = buildModel(geoJson, null);
  const anim = new AnimationPlayer(animJson);

  let verts = 0, uvBad = 0, faces = 0;
  for (const [, bone] of model.bones) {
    for (const mesh of bone.meshGroup.children) {
      if (!mesh.geometry?.attributes?.uv) continue;
      const uv = mesh.geometry.attributes.uv.array;
      const pos = mesh.geometry.attributes.position.array;
      verts += pos.length / 3;
      faces += pos.length / 9 / 2;
      for (let i = 0; i < uv.length; i++) {
        if (uv[i] < -0.001 || uv[i] > 1.001) uvBad++;
      }
    }
  }

  // avalia cada animacao em 3 pontos
  let animOk = true;
  for (const an of anim.names()) {
    anim.play(an);
    for (const t of [0, anim.current.length / 2, anim.current.length]) {
      anim.time = t;
      const pose = anim.pose();
      for (const [, p] of pose) {
        for (const arr of [p.rot, p.pos, p.scale]) {
          if (arr && arr.some((v) => !Number.isFinite(v))) animOk = false;
        }
      }
    }
  }

  const box = { min: [Infinity, Infinity, Infinity], max: [-Infinity, -Infinity, -Infinity] };
  model.root.updateMatrixWorld(true);
  for (const [, bone] of model.bones) {
    for (const mesh of bone.meshGroup.children) {
      if (!mesh.geometry?.attributes?.position) continue;
      const a = mesh.geometry.attributes.position.array;
      for (let i = 0; i < a.length; i += 3) {
        const v = { x: a[i], y: a[i + 1], z: a[i + 2] };
        // aplica matriz do mundo
        const e = bone.meshGroup.matrixWorld.elements;
        const x = e[0] * v.x + e[4] * v.y + e[8] * v.z + e[12];
        const y = e[1] * v.x + e[5] * v.y + e[9] * v.z + e[13];
        const z = e[2] * v.x + e[6] * v.y + e[10] * v.z + e[14];
        box.min = [Math.min(box.min[0], x), Math.min(box.min[1], y), Math.min(box.min[2], z)];
        box.max = [Math.max(box.max[0], x), Math.max(box.max[1], y), Math.max(box.max[2], z)];
      }
    }
  }

  console.log(`${name}: bones=${model.bones.size} tris=${faces} verts=${verts} uvForaDe[0,1]=${uvBad} anims=${anim.names().length} animOk=${animOk}`);
  console.log(`   bbox x[${box.min[0].toFixed(1)},${box.max[0].toFixed(1)}] y[${box.min[1].toFixed(1)},${box.max[1].toFixed(1)}] z[${box.min[2].toFixed(1)},${box.max[2].toFixed(1)}]`);
}
console.log('OK');
