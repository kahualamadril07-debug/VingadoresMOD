// Parser de geometria GeckoLib/Bedrock (.geo.json) -> hierarquia THREE.js
// Convencoes validadas (formato 1.12.0):
//   - cubo: origin [x0,y0,z0] + size [w,h,d] (espaco do modelo, px)
//   - uv por face: {face:{uv:[u,v], uv_size:[w,h]}} (u,v = topo-esquerda, v cresce pra baixo)
//   - ordem dos vertices por face (ordem do canto da textura TL,TR,BR,BL):
//       WEST =[trb,tlb,blb,brb]  EAST =[tlf,trf,brf,blf]
//       NORTH=[tlb,tlf,blf,blb]  SOUTH=[trf,trb,brb,brf]
//       UP   =[trb,trf,tlf,tlb]  DOWN =[blb,blf,brf,brb]
//   - triangulos: fan (0,1,2),(0,2,3)
//   - osso: pivot absoluto; mundo = ...·T(pivot_p)·R_p·T(-pivot_p)·T(pivot_b)·R_b·T(-pivot_b)
//     hierarquia equivalente: boneNode.pos = pivot - pivotParent ; rotNode(R) ; mesh.pos = -pivot
//   - rotacao de osso/cubo em graus, ordem ZYX (R = Rz·Ry·Rx)
import * as THREE from 'three';

const FACES = {
  west:  ['trb', 'tlb', 'blb', 'brb'],
  east:  ['tlf', 'trf', 'brf', 'blf'],
  north: ['tlb', 'tlf', 'blf', 'blb'],
  south: ['trf', 'trb', 'brb', 'brf'],
  up:    ['trb', 'trf', 'tlf', 'tlb'],
  down:  ['blb', 'blf', 'brf', 'brb'],
};

function rotZYXMatrix(rx, ry, rz) {
  const m = new THREE.Matrix4();
  const mx = new THREE.Matrix4().makeRotationX(rx);
  const my = new THREE.Matrix4().makeRotationY(ry);
  const mz = new THREE.Matrix4().makeRotationZ(rz);
  return m.multiplyMatrices(mz, my).multiply(mx); // Rz·Ry·Rx
}

function cubeCorners(origin, size) {
  const [x0, y0, z0] = origin;
  const [x1, y1, z1] = [origin[0] + size[0], origin[1] + size[1], origin[2] + size[2]];
  return {
    blb: [x0, y0, z0], brb: [x0, y0, z1],
    tlb: [x0, y1, z0], trb: [x0, y1, z1],
    tlf: [x1, y1, z0], trf: [x1, y1, z1],
    blf: [x1, y0, z0], brf: [x1, y0, z1],
  };
}

function buildCubeGeometry(cube, texW, texH) {
  const corners = cubeCorners(cube.origin, cube.size);

  // rotacao do cubo (ausente nos modelos atuais, mas suportada): gira em torno do centro
  if (cube.rotation && cube.rotation.some((v) => v !== 0)) {
    const rad = cube.rotation.map((d) => (d * Math.PI) / 180);
    const m = rotZYXMatrix(rad[0], rad[1], rad[2]);
    const center = [
      cube.origin[0] + cube.size[0] / 2,
      cube.origin[1] + cube.size[1] / 2,
      cube.origin[2] + cube.size[2] / 2,
    ];
    const v = new THREE.Vector3();
    for (const k of Object.keys(corners)) {
      v.set(...corners[k]).sub(new THREE.Vector3(...center)).applyMatrix4(m).add(new THREE.Vector3(...center));
      corners[k] = [v.x, v.y, v.z];
    }
  }

  const pos = [];
  const uv = [];
  const uvMap = cube.uv || {};

  for (const [face, names] of Object.entries(FACES)) {
    const spec = uvMap[face];
    if (!spec) continue; // face sem uv = nao renderiza
    const [u, v] = spec.uv || [0, 0];
    const [ws, hs] = spec.uv_size || [0, 0];
    // cantos da textura TL,TR,BR,BL (espaco do atlas; v do GL = 1 - v_tex)
    const tl = [u / texW, 1 - v / texH];
    const tr = [(u + ws) / texW, 1 - v / texH];
    const br = [(u + ws) / texW, 1 - (v + hs) / texH];
    const bl = [u / texW, 1 - (v + hs) / texH];
    const uvs = [tl, tr, br, bl];

    const verts = names.map((n) => corners[n]);
    // fan (0,1,2),(0,2,3)
    for (const i of [0, 1, 2, 0, 2, 3]) {
      pos.push(...verts[i]);
      uv.push(...uvs[i]);
    }
  }

  const g = new THREE.BufferGeometry();
  g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3));
  g.setAttribute('uv', new THREE.Float32BufferAttribute(uv, 2));
  g.computeVertexNormals();
  return g;
}

export function buildModel(geoJson, texture, { glowTexture = null } = {}) {
  const geom = geoJson['minecraft:geometry'][0];
  const desc = geom.description;
  const texW = desc.texture_width || 64;
  const texH = desc.texture_height || 64;

  const matOpts = {
    map: texture,
    side: THREE.DoubleSide,
    alphaTest: 0.35,
    transparent: false,
  };
  const material = new THREE.MeshBasicMaterial(matOpts);
  const glowMaterial = glowTexture
    ? new THREE.MeshBasicMaterial({
        map: glowTexture,
        side: THREE.DoubleSide,
        transparent: true,
        alphaTest: 0.05,
        blending: THREE.AdditiveBlending,
        depthWrite: false,
      })
    : null;

  const root = new THREE.Group();
  const bones = new Map(); // name -> {rotNode, meshGroup, boneNode, restRot:[3], pivot, parent}

  // 1a passada: cria nos
  for (const b of geom.bones) {
    const boneNode = new THREE.Group();
    const rotNode = new THREE.Group();
    rotNode.matrixAutoUpdate = false;
    const meshGroup = new THREE.Group();
    rotNode.add(meshGroup);
    boneNode.add(rotNode);
    bones.set(b.name, {
      spec: b,
      boneNode,
      rotNode,
      meshGroup,
      pivot: b.pivot || [0, 0, 0],
      parent: b.parent || null,
      restRot: b.rotation || [0, 0, 0],
    });
  }

  // 2a passada: hierarquia (boneNode.pos = pivot - pivotParent)
  for (const [name, bone] of bones) {
    const parent = bone.parent ? bones.get(bone.parent) : null;
    const pp = parent ? parent.pivot : [0, 0, 0];
    bone.boneNode.position.set(
      bone.pivot[0] - pp[0],
      bone.pivot[1] - pp[1],
      bone.pivot[2] - pp[2],
    );
    bone.meshGroup.position.set(-bone.pivot[0], -bone.pivot[1], -bone.pivot[2]);
    if (parent) parent.boneNode.add(bone.boneNode);
    else root.add(bone.boneNode);

    // rot de repouso
    const r = bone.restRot.map((d) => (d * Math.PI) / 180);
    bone.rotNode.matrix.copy(rotZYXMatrix(r[0], r[1], r[2]));
    bone.restRotRad = r;
  }

  // 3a passada: cubos
  const glowMeshes = [];
  for (const [name, bone] of bones) {
    for (const cube of bone.spec.cubes || []) {
      const geo = buildCubeGeometry(cube, texW, texH);
      const mesh = new THREE.Mesh(geo, material);
      bone.meshGroup.add(mesh);
      if (glowMaterial) {
        const glowMesh = new THREE.Mesh(geo, glowMaterial);
        glowMesh.position.y += 0.012; // leve offset contra z-fighting
        bone.meshGroup.add(glowMesh);
        glowMeshes.push(glowMesh);
      }
    }
  }

  return {
    root,
    bones,       // Map name -> bone info
    glowMeshes,  // meshes da glowmask (toggle de visibilidade)
    texW,
    texH,
    material,
    identifier: desc.identifier || '',
  };
}

// Aplica pose de animacao (graus) sobre o osso
export function applyBonePose(bone, rotDeg, posArr, scaleArr) {
  const rx = bone.restRotRad[0] + (rotDeg ? (rotDeg[0] * Math.PI) / 180 : 0);
  const ry = bone.restRotRad[1] + (rotDeg ? (rotDeg[1] * Math.PI) / 180 : 0);
  const rz = bone.restRotRad[2] + (rotDeg ? (rotDeg[2] * Math.PI) / 180 : 0);
  bone.rotNode.matrix.copy(rotZYXMatrix(rx, ry, rz));
  if (posArr) {
    bone.meshGroup.position.set(
      -bone.pivot[0] + posArr[0],
      -bone.pivot[1] + posArr[1],
      -bone.pivot[2] + posArr[2],
    );
  }
  if (scaleArr) {
    bone.rotNode.matrix.scale(new THREE.Vector3(scaleArr[0], scaleArr[1], scaleArr[2]));
    bone.rotNode.matrixAutoUpdate = false;
    // scale embutida na matriz do rotNode: precisa recompor pos da mesh em funcao disso?
    // meshGroup esta dentro de rotNode; escala da matriz ja afeta os filhos ✓
  }
}
