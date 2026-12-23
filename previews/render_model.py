#!/usr/bin/env python3
"""Renderizador do modelo do jogador + trajes (textura real, luz e profundidade)."""
import json, math, sys
from PIL import Image, ImageDraw, ImageEnhance

ROOT = '/home/user/sentinela-incursao'
A = ROOT + '/sentinela-forge-1.20.1/src/main/resources/assets/sentinela'
OUT = ROOT + '/previews/renders'

W, H = 420, 520
SCALE = 15.5

# caixas do jogador vanilla (espaco do modelo, Y baixo) com UV da skin
PLAYER = [
    ('head', (-4, -8, -4), (8, 8, 8), (0, 0)),
    ('body', (-4, 0, -2), (8, 12, 4), (16, 16)),
    ('rarm', (-8, 0, -2), (4, 12, 4), (40, 16)),
    ('larm', (4, 0, -2), (4, 12, 4), (32, 48)),
    ('rleg', (-3.9, 12, -2), (4, 12, 4), (0, 16)),
    ('lleg', (0.1, 12, -2), (4, 12, 4), (16, 48)),
]

# offsets iguais ao SuitModels.java
TUNE = {'armrocket': (0, 0, 0), 'bulkchest': (0, 2, 0), 'cannons': (0, 3, -1.5)}

def suit_boxes():
    out = []
    for name in ['bulkchest', 'cannons', 'armrocket']:
        dx, dy, dz = TUNE[name]
        d0 = json.load(open(f'{A}/models/suit/{name}.json'))
        for b in d0['boxes']:
            x, y, z = b['pos']; dd = b['dim']
            maior = max(dd)
            cor = (222, 178, 70, 255) if maior <= 1.6 else (178, 38, 32, 255)  # detalhes = ouro, placas = vermelho
            out.append(((x + dx, y + dy, z + dz), (dd[0], dd[1], dd[2]), cor))
            out.append(((-x - dd[0] - dx, y + dy, z + dz), (dd[0], dd[1], dd[2]), cor))
    return out

# ---------------------------------------------------------------- faces
# cada face: 4 cantos geometricos na ORDEM (TL,TR,BR,BL) vistas de FORA
# + retangulo uv (u0,v0,u1,v1) na textura
def box_faces(pos, dim, uv):
    x, y, z = pos; w, h, d = dim; u, v = uv
    faces = []
    # front (-Z): ver de -Z, +X a direita
    faces.append(([(x, y, z), (x + w, y, z), (x + w, y + h, z), (x, y + h, z)],
                  (u + d, v + d, u + d + w, v + d + h), (0, 0, -1)))
    # back (+Z): ver de +Z, -X a direita
    faces.append(([(x + w, y, z + d), (x, y, z + d), (x, y + h, z + d), (x + w, y + h, z + d)],
                  (u + d + w + d, v + d, u + d + w + d + w, v + d + h), (0, 0, 1)))
    # right (-X): ver de -X, +Z a direita
    faces.append(([(x, y, z + d), (x, y, z), (x, y + h, z), (x, y + h, z + d)],
                  (u, v + d, u + d, v + d + h), (-1, 0, 0)))
    # left (+X): ver de +X, -Z a direita
    faces.append(([(x + w, y, z), (x + w, y, z + d), (x + w, y + h, z + d), (x + w, y + h, z)],
                  (u + d + w, v + d, u + d + w + d, v + d + h), (1, 0, 0)))
    # top (+Y): frente (-Z) na borda de baixo da textura
    faces.append(([(x, y, z), (x + w, y, z), (x + w, y, z + d), (x, y, z + d)],
                  (u + d, v, u + d + w, v + d), (0, -1, 0)))
    # bottom (-Y)
    faces.append(([(x, y + h, z + d), (x + w, y + h, z + d), (x + w, y + h, z), (x, y + h, z)],
                  (u + d + w, v, u + d + w + w, v + d), (0, 1, 0)))
    return faces

def solve8(src, dst):
    """homografia dst->src: 8 incognitas"""
    A_, b = [], []
    for (X, Y), (u, v) in zip(dst, src):
        A_.append([X, Y, 1, 0, 0, 0, -X * u, -Y * u]); b.append(u)
        A_.append([0, 0, 0, X, Y, 1, -X * v, -Y * v]); b.append(v)
    n = 8
    for i in range(n):
        piv = max(range(i, n), key=lambda r: abs(A_[r][i]))
        A_[i], A_[piv] = A_[piv], A_[i]; b[i], b[piv] = b[piv], b[i]
        for r in range(n):
            if r != i and A_[i][i] != 0:
                f = A_[r][i] / A_[i][i]
                for c in range(i, n): A_[r][c] -= f * A_[i][c]
                b[r] -= f * b[i]
    return [b[i] / A_[i][i] for i in range(n)]

LIGHT = (0.35, -0.8, -0.45)
LN = math.sqrt(sum(c * c for c in LIGHT)); LIGHT = tuple(c / LN for c in LIGHT)

def render(boxes, skin, yaw_deg, pitch_deg, suit_tex=None):
    """boxes: (pos, dim, uv, (tw,th)[, suit])"""
    img = Image.new('RGB', (W, H), (18, 20, 28))
    yaw = math.radians(yaw_deg); pitch = math.radians(pitch_deg)
    cy, sy = math.cos(yaw), math.sin(yaw)
    cp, sp = math.cos(pitch), math.sin(pitch)

    def proj(p):
        x, y, z = p
        X = x * cy + z * sy
        Zd = -x * sy + z * cy
        Y = y * cp - Zd * sp
        Z = y * sp + Zd * cp
        return (X * SCALE + W / 2, Y * SCALE + H / 2 + 10, Z)

    faces = []
    for item in boxes:
        if len(item) == 3:  # (pos, dim, cor_solida) = peca do traje
            pos, dim, cor = item
            for corners, rect, normal in box_faces(pos, dim, (0, 0)):
                pc = [proj(c) for c in corners]
                depth = sum(c[2] for c in pc) / 4
                nx, ny, nz = normal
                Zd = -nx * sy + nz * cy
                NY = ny * cp - Zd * sp
                NZ = ny * sp + Zd * cp
                NX = nx * cy + nz * sy
                bright = 0.58 + 0.42 * max(0.0, -(NX * LIGHT[0] + NY * LIGHT[1] + NZ * LIGHT[2]))
                faces.append((depth, pc, rect, (64, 64), bright, cor))
            continue
        pos, dim, uv = item[:3]
        (tw, th) = item[3][:2]
        tex = (suit_tex if suit_tex is not None else skin) if (len(item) > 4 and item[4] == 'suit') else skin
        for corners, rect, normal in box_faces(pos, dim, uv):
            pc = [proj(c) for c in corners]
            depth = sum(c[2] for c in pc) / 4
            nx, ny, nz = normal
            NY = ny * cp - (-nx * sy + nz * cy) * sp
            NZ = ny * sp + (-nx * sy + nz * cy) * cp
            NX = nx * cy + nz * sy
            bright = 0.58 + 0.42 * max(0.0, -(NX * LIGHT[0] + NY * LIGHT[1] + NZ * LIGHT[2]))
            faces.append((depth, pc, rect, (tw, th), bright, tex))

    faces.sort(key=lambda f: -f[0])  # longe primeiro
    for depth, pc, rect, (tw, th), bright, tex in faces:
        dst = [(p[0], p[1]) for p in pc]
        if isinstance(tex, tuple):  # cor solida (pecas do traje)
            c = tuple(min(255, int(v * bright)) for v in tex[:3])
            warped = Image.new('RGB', (W, H), c)
        else:
            u0, v0, u1, v1 = rect
            src = [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]
            try:
                coeffs = solve8(src, dst)
                warped = tex.transform((W, H), Image.PERSPECTIVE, coeffs, resample=Image.NEAREST)
            except ZeroDivisionError:
                continue
            warped = ImageEnhance.Brightness(warped).enhance(bright)
        mask = Image.new('L', (W, H), 0)
        ImageDraw.Draw(mask).polygon(dst, fill=255)
        img.paste(warped, (0, 0), mask)
    return img

def main():
    import os
    os.makedirs(OUT, exist_ok=True)
    jobs = [
        ('sentinela', f'{A}/textures/skins/sentinela.png', False),
        ('homem_de_ferro', f'{A}/textures/skins/homem_de_ferro.png', True),
    ]
    angulos = {'frente': 0, 'lado_dir': 90, 'costas': 180, 'tres_quartos': 45}
    suit_tex = Image.open(f'{A}/textures/suit/ferro_armor.png').convert('RGBA')
    for nome, skin_path, com_traje in jobs:
        skin = Image.open(skin_path).convert('RGBA')
        boxes = []
        for _, pos, dim, uv in PLAYER:
            boxes.append((pos, dim, uv, (64, 64)))
        if com_traje:
            boxes += suit_boxes()
        painel = Image.new('RGB', (W * 4, H), (12, 14, 20))
        for i, (rot, ang) in enumerate(angulos.items()):
            v = render(boxes, skin, ang, 14, suit_tex)
            ImageDraw.Draw(v).text((12, 10), f'{nome} — {rot}', fill=(255, 255, 255))
            painel.paste(v, (i * W, 0))
        painel.save(f'{OUT}/{nome}.png')
        print(f'{OUT}/{nome}.png')

if __name__ == '__main__':
    main()
