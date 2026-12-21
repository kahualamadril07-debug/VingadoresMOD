// Sentinela Viewer — abas Modelos / Efeitos / Céu
import * as THREE from 'three';
import { OrbitControls } from 'three/addons/controls/OrbitControls.js';
import { buildModel, applyBonePose } from './geo.js';
import { AnimationPlayer } from './anim.js';
import { FxPlayer, FX_LIST } from './particles.js';
import { SkyPlayer } from './sky.js';

const A = '/assets/sentinela/';
const MODELS = [
  { id: 'missil', name: 'Míssil Parasita', geo: 'geo/entity/missil.geo.json',
    anim: 'animations/entity/missil.animation.json',
    tex: 'textures/entity/missil.png', glow: 'textures/entity/missil_glowmask.png' },
  { id: 'soldado_da_terra_2', name: 'Soldado da Terra 2', geo: 'geo/entity/soldado_da_terra_2.geo.json',
    anim: 'animations/entity/soldado_da_terra_2.animation.json',
    tex: 'textures/entity/soldado_da_terra_2.png', glow: 'textures/entity/soldado_da_terra_2_glowmask.png' },
  { id: 'o_vazio', name: 'O Vazio', geo: 'geo/entity/o_vazio.geo.json',
    anim: 'animations/entity/o_vazio.animation.json',
    tex: 'textures/entity/o_vazio.png', glow: 'textures/entity/o_vazio_glowmask.png' },
  { id: 'sentinela', name: 'Sentinela (o mob)', geo: 'geo/entity/sentinela.geo.json',
    anim: 'animations/entity/sentinela.animation.json',
    tex: 'textures/entity/sentinela.png', glow: 'textures/entity/sentinela_glowmask.png' },
];

// ---------- renderer ----------
const viewport = document.getElementById('viewport');
const renderer = new THREE.WebGLRenderer({ antialias: true });
renderer.setSize(viewport.clientWidth, viewport.clientHeight);
renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
viewport.appendChild(renderer.domElement);

// ---------- cenas ----------
const modelScene = new THREE.Scene();
modelScene.background = new THREE.Color(0x0b0b12);
const modelCamera = new THREE.PerspectiveCamera(50, viewport.clientWidth / viewport.clientHeight, 0.1, 2000);
const modelControls = new OrbitControls(modelCamera, renderer.domElement);

const fxScene = new THREE.Scene();
fxScene.background = new THREE.Color(0x07060c);
const fxCamera = new THREE.PerspectiveCamera(50, viewport.clientWidth / viewport.clientHeight, 0.1, 2000);
fxCamera.position.set(0, 2, 11);
const fxControls = new OrbitControls(fxCamera, renderer.domElement);

const skyScene = new THREE.Scene();
const skyCamera = new THREE.PerspectiveCamera(60, viewport.clientWidth / viewport.clientHeight, 0.1, 2000);
skyCamera.position.set(0, 10, 34);
const skyControls = new OrbitControls(skyCamera, renderer.domElement);
skyControls.target.set(0, 12, -30);

// grade do modelo
const grid = new THREE.GridHelper(40, 40, 0x2d2650, 0x1b1730);
modelScene.add(grid);

// ---------- players ----------
const texLoader = new THREE.TextureLoader();
function loadTex(path) {
  const t = texLoader.load(A + path);
  t.magFilter = THREE.NearestFilter;
  t.minFilter = THREE.NearestFilter;
  t.colorSpace = THREE.SRGBColorSpace;
  return t;
}

const fx = new FxPlayer(fxScene);
const sky = new SkyPlayer(skyScene);

// cache de modelos
const modelCache = new Map(); // id -> {model, glowModel, animPlayer}
let active = null;            // entrada do cache atual
let playing = true;
let speed = 1;

async function loadModel(spec) {
  if (modelCache.has(spec.id)) return modelCache.get(spec.id);
  const [geoJson, animJson] = await Promise.all([
    fetch(A + spec.geo).then((r) => r.json()),
    fetch(A + spec.anim).then((r) => r.json()),
  ]);
  const tex = loadTex(spec.tex);
  const glowTex = loadTex(spec.glow);
  const model = buildModel(geoJson, tex, { glowTexture: glowTex });
  const animPlayer = new AnimationPlayer(animJson);
  const entry = { spec, model, animPlayer };
  modelCache.set(spec.id, entry);
  return entry;
}

function fitCamera(entry) {
  const box = new THREE.Box3().setFromObject(entry.model.root);
  const center = box.getCenter(new THREE.Vector3());
  const size = box.getSize(new THREE.Vector3());
  const d = Math.max(size.x, size.y, size.z) * 1.7 + 4;
  modelControls.target.copy(center);
  modelCamera.position.copy(center).add(new THREE.Vector3(d * 0.7, d * 0.5, d * 0.85));
  modelControls.update();
}

async function showModel(spec) {
  const entry = await loadModel(spec);
  if (active) modelScene.remove(active.model.root);
  active = entry;
  modelScene.add(entry.model.root);
  fitCamera(entry);

  // UI de animacoes
  const selAnim = document.getElementById('sel-anim');
  const list = document.getElementById('anim-list');
  selAnim.innerHTML = '';
  list.innerHTML = '';
  const names = entry.animPlayer.names();
  for (const n of names) {
    const o = document.createElement('option');
    o.value = n;
    o.textContent = n.replace(/^animation\.[^.]+\./, '');
    selAnim.appendChild(o);
    const chip = document.createElement('button');
    chip.className = 'chip';
    chip.textContent = n.replace(/^animation\.[^.]+\./, '');
    chip.onclick = () => {
      entry.animPlayer.play(n);
      playing = true;
      syncPlayBtn();
      selAnim.value = n;
      [...list.children].forEach((c) => c.classList.remove('active'));
      chip.classList.add('active');
    };
    list.appendChild(chip);
  }
  if (names.length) {
    entry.animPlayer.play(names.includes(`${'animation.' + spec.id + '.idle'}`) ? `animation.${spec.id}.idle` : names[0]);
    selAnim.value = entry.animPlayer.current.name;
    list.children[0]?.classList.add('active');
  }
}

// ---------- UI ----------
const $ = (id) => document.getElementById(id);

// tabs
document.querySelectorAll('.tab').forEach((btn) => {
  btn.onclick = () => {
    document.querySelectorAll('.tab').forEach((b) => b.classList.remove('active'));
    document.querySelectorAll('.panel').forEach((p) => p.classList.remove('active'));
    btn.classList.add('active');
    $('panel-' + btn.dataset.tab).classList.add('active');
    window.__tab = btn.dataset.tab;
  };
});

// modelos
const selModel = $('sel-model');
for (const m of MODELS) {
  const o = document.createElement('option');
  o.value = m.id;
  o.textContent = m.name;
  selModel.appendChild(o);
}
selModel.onchange = () => {
  const spec = MODELS.find((m) => m.id === selModel.value);
  showModel(spec);
};

$('sel-anim').onchange = (e) => {
  if (active) {
    active.animPlayer.play(e.target.value);
    playing = true;
    syncPlayBtn();
  }
};

function syncPlayBtn() {
  $('btn-play').textContent = playing ? '⏸ Pausar' : '▶ Tocar';
}
$('btn-play').onclick = () => {
  playing = !playing;
  if (active) active.animPlayer.playing = playing && !active.animPlayer.finished;
  if (active && playing && active.animPlayer.finished) {
    active.animPlayer.time = 0;
    active.animPlayer.finished = false;
    active.animPlayer.playing = true;
  }
  syncPlayBtn();
};
$('btn-restart').onclick = () => {
  if (active) {
    active.animPlayer.time = 0;
    active.animPlayer.finished = false;
    active.animPlayer.playing = true;
    playing = true;
    syncPlayBtn();
  }
};
$('speed').oninput = (e) => {
  speed = parseFloat(e.target.value);
  $('speed-val').textContent = speed.toFixed(1) + '×';
  if (active) active.animPlayer.speed = speed;
};
$('chk-glow').onchange = (e) => {
  if (active) active.model.glowMeshes.forEach((m) => (m.visible = e.target.checked));
};
$('chk-grid').onchange = (e) => (grid.visible = e.target.checked);
$('chk-rot').onchange = (e) => (modelControls.autoRotate = e.target.checked);
modelControls.autoRotateSpeed = 1.2;

// efeitos
const selFx = $('sel-fx');
for (const f of FX_LIST) {
  const o = document.createElement('option');
  o.value = f.id;
  o.textContent = f.name;
  selFx.appendChild(o);
}
function setFx(id) {
  fx.set(id);
  const f = FX_LIST.find((x) => x.id === id);
  $('fx-desc').textContent = f ? f.desc : '';
}
selFx.onchange = (e) => setFx(e.target.value);
$('btn-fx-replay').onclick = () => setFx(selFx.value);
$('fx-size').oninput = (e) => {
  fx.size = parseFloat(e.target.value);
  $('fx-size-val').textContent = fx.size.toFixed(1) + '×';
};
$('fx-speed').oninput = (e) => {
  fx.speed = parseFloat(e.target.value);
  $('fx-speed-val').textContent = fx.speed.toFixed(1) + '×';
};
$('chk-fx-loop').onchange = (e) => (fx.loop = e.target.checked);

// céu
$('sel-sky').onchange = (e) => sky.applyPreset(e.target.value);
$('fog').oninput = (e) => {
  sky.setFog(parseFloat(e.target.value));
  $('fog-val').textContent = parseFloat(e.target.value).toFixed(2);
};
$('stars').oninput = (e) => {
  sky.setStars(parseFloat(e.target.value));
  $('stars-val').textContent = parseFloat(e.target.value).toFixed(1) + '×';
};
$('chk-planet').onchange = (e) => sky.setPlanet(e.target.checked);
$('chk-sky-rot').onchange = (e) => (sky.orbit = e.target.checked);

// ---------- resize ----------
window.addEventListener('resize', () => {
  const w = viewport.clientWidth, h = viewport.clientHeight;
  renderer.setSize(w, h);
  for (const cam of [modelCamera, fxCamera, skyCamera]) {
    cam.aspect = w / h;
    cam.updateProjectionMatrix();
  }
});

// ---------- loop ----------
const clock = new THREE.Clock();
function animate() {
  requestAnimationFrame(animate);
  const dt = Math.min(clock.getDelta(), 0.1);
  const tab = window.__tab || 'modelos';

  if (tab === 'modelos' && active) {
    active.animPlayer.speed = speed;
    if (playing) active.animPlayer.update(dt);
    const pose = active.animPlayer.pose();
    for (const [boneName, p] of pose) {
      const bone = active.model.bones.get(boneName);
      if (bone) applyBonePose(bone, p.rot, p.pos, p.scale);
    }
    modelControls.update();
    renderer.render(modelScene, modelCamera);
  } else if (tab === 'efeitos') {
    fx.update(dt, fxCamera);
    fxControls.update();
    renderer.render(fxScene, fxCamera);
  } else if (tab === 'ceu') {
    sky.update(dt);
    skyControls.update();
    renderer.render(skyScene, skyCamera);
  } else {
    // aba modelos sem modelo carregado ainda (ou pausa)
    modelControls.update();
    renderer.render(modelScene, modelCamera);
  }
}

// ---------- boot ----------
(async () => {
  setFx('ring');
  sky.applyPreset('incursao');
  await showModel(MODELS[0]);
  $('loading').style.display = 'none';
  animate();
})();
