#!/usr/bin/env python3
"""Galeria de modelos: entidades GeckoLib, planetas, pecas do traje e escudo."""
import json, math, os, sys
sys.path.insert(0, '/home/user/sentinela-incursao/previews')
from render_model import solve8, LIGHT
from PIL import Image, ImageDraw, ImageEnhance, ImageFilter

R = '/home/user/sentinela-incursao/sentinela-forge-1.20.1/src/main/resources/assets/sentinela'
OUT = '/home/user/sentinela-incursao/previews/renders'
W, H = 460, 360

# ------------------------------------------------------------------ pipeline
def render_faces(faces, yaw_deg, pitch_deg, scale, fundo=(14, 16, 24)):
    """faces: lista de (corners3d, rect_uv, normal, tex_ou_cor)"""
    img = Image.new('RGB', (W, H), fundo)
    yaw = math.radians(yaw_deg); pitch = math.radians(pitch_deg)
    cy, sy = math.cos(yaw), math.sin(yaw)
    cp, sp = math.cos(pitch), math.sin(pitch)

    def proj(p):
        x, y, z = p
        X = x * cy + z * sy
        Zd = -x * sy + z * cy
        Y = y * cp - Zd * sp
        Z = y * sp + Zd * cp
        return (X * scale + W / 2, Y * scale + H / 2, Z)

    draw = []
    for corners, rect, normal, tex in faces:
        pc = [proj(c) for c in corners]
        depth = sum(c[2] for c in pc) / 4
        nx, ny, nz = normal
        Zd = -nx * sy + nz * cy
        NY = ny * cp - Zd * sp
        NZ = ny * sp + Zd * cp
        NX = nx * cy + nz * sy
        bright = 0.72 + 0.28 * max(0.0, -(NX * LIGHT[0] + NY * LIGHT[1] + NZ * LIGHT[2]))
        draw.append((depth, pc, rect, tex, bright))
    draw.sort(key=lambda f: -f[0])

    for depth, pc, rect, tex, bright in draw:
        dst = [(p[0], p[1]) for p in pc]
        if isinstance(tex, tuple):  # cor solida
            c = tuple(min(255, int(v * bright)) for v in tex[:3])
            layer = Image.new('RGB', (W, H), c)
        else:
            u0, v0, u1, v1 = rect
            src = [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]
            try:
                coeffs = solve8(src, dst)
                layer = tex.transform((W, H), Image.PERSPECTIVE, coeffs, resample=Image.NEAREST)
            except ZeroDivisionError:
                continue
            layer = ImageEnhance.Brightness(layer).enhance(bright)
        mask = Image.new('L', (W, H), 0)
        ImageDraw.Draw(mask).polygon(dst, fill=255)
        img.paste(layer, (0, 0), mask)
    return img

# ------------------------------------------------------------------ geckolib
def geo_faces(path, tex, yoff=0.0, scale_model=1.0):
    d = json.load(open(path))
    g = d['minecraft:geometry'][0]
    faces = []
    for bone in g['bones']:
        for c in bone.get('cubes', []):
            ox, oy, oz = c['origin']
            w, h, dp = c['size']
            x, y, z = ox * scale_model, -(oy + h) * scale_model + yoff, oz * scale_model
            w, h, dp = w * scale_model, h * scale_model, dp * scale_model
            uvs = c.get('uv')
            if isinstance(uvs, dict):  # por face
                def rect(k):
                    u, v = uvs[k]['uv']; uw, vh = uvs[k]['uv_size']
                    return (u, v, u + uw, v + vh)
                fmap = {'north': rect('north'), 'south': rect('south'), 'west': rect('west'),
                        'east': rect('east'), 'up': rect('up'), 'down': rect('down')}
            else:
                u, v = uvs
                def un(u, v, w, h, dd):
                    return {'north': (u + dd, v + dd, u + dd + w, v + dd + h),
                            'south': (u + dd + w + dd, v + dd, u + dd + w + dd + w, v + dd + h),
                            'west': (u, v + dd, u + dd, v + dd + h),
                            'east': (u + dd + w, v + dd, u + dd + w + dd, v + dd + h),
                            'up': (u + dd, v, u + dd + w, v + dd),
                            'down': (u + dd + w, v, u + dd + w + w, v + dd)}
                fmap = un(u, v, w, h, dp)
            quad = {
                'north': ([(x, y, z), (x + w, y, z), (x + w, y + h, z), (x, y + h, z)], (0, 0, -1)),
                'south': ([(x + w, y, z + dp), (x, y, z + dp), (x, y + h, z + dp), (x + w, y + h, z + dp)], (0, 0, 1)),
                'west': ([(x, y, z + dp), (x, y, z), (x, y + h, z), (x, y + h, z + dp)], (-1, 0, 0)),
                'east': ([(x + w, y, z), (x + w, y, z + dp), (x + w, y + h, z + dp), (x + w, y + h, z)], (1, 0, 0)),
                'up': ([(x, y, z), (x + w, y, z), (x + w, y, z + dp), (x, y, z + dp)], (0, -1, 0)),
                'down': ([(x, y + h, z + dp), (x + w, y + h, z + dp), (x + w, y + h, z), (x, y + h, z)], (0, 1, 0)),
            }
            for k, (corners, n) in quad.items():
                faces.append((corners, fmap[k], n, tex))
    return faces

# ------------------------------------------------------------------ esferas
def sphere_faces(r, tex=None, cor=None, style='solid', seg=36, rings=24):
    if tex is not None:
        tex = ImageEnhance.Brightness(tex).enhance(1.35)
    faces = []
    for iy in range(rings):
        for ix in range(seg):
            t0, t1 = math.pi * iy / rings, math.pi * (iy + 1) / rings
            p0, p1 = 2 * math.pi * ix / seg, 2 * math.pi * (ix + 1) / seg
            def pt(th, ph):
                return (r * math.sin(th) * math.cos(ph), -r * math.cos(th), r * math.sin(th) * math.sin(ph))
            c = [pt(t0, p0), pt(t0, p1), pt(t1, p1), pt(t1, p0)]
            n = tuple(sum(p[i] for p in c) / 4 / r for i in range(3))
            if style == 'gas':
                k = (math.cos((iy / rings) * math.pi * 7) * 0.5 + 0.5) * 0.35 + 0.65
                col = tuple(min(255, int(v * 255 * k)) for v in cor)
                faces.append((c, None, n, col))
            elif style == 'sun':
                k = 0.75 + 0.25 * math.sin(iy / rings * math.pi)
                faces.append((c, None, n, (255, int(235 * k), int(150 * k))))
            elif tex:
                tw, th_ = tex.size
                rect = (ix / seg * tw, iy / rings * th_, (ix + 1) / seg * tw, (iy + 1) / rings * th_)
                faces.append((c, rect, n, tex))
            else:
                faces.append((c, None, n, tuple(int(v * 255) for v in cor)))
    return faces

def anel_faces(r_in, r_out, cor, seg=72):
    faces = []
    for ix in range(seg):
        p0, p1 = 2 * math.pi * ix / seg, 2 * math.pi * (ix + 1) / seg
        c = [(r_in * math.cos(p0), 0, r_in * math.sin(p0)), (r_out * math.cos(p0), 0, r_out * math.sin(p0)),
             (r_out * math.cos(p1), 0, r_out * math.sin(p1)), (r_in * math.cos(p1), 0, r_in * math.sin(p1))]
        faces.append((c, None, (0, -1, 0), cor))
    return faces

# ------------------------------------------------------------------ gerar
def main():
    ent = f'{R}/textures/entity'
    # --- entidades geckolib (2 angulos lado a lado)
    for nome, geo, texn, esc in [('missil', 'missil', 'missil.png', 17),
                                  ('soldado', 'soldado_da_terra_2', 'soldado_da_terra_2.png', 13),
                                  ('vazio', 'o_vazio', 'o_vazio.png', 13),
                                  ('sentinela', 'sentinela', 'sentinela.png', 13)]:
        tex = Image.open(f'{ent}/{texn}').convert('RGBA')
        faces = geo_faces(f'{R}/geo/entity/{geo}.geo.json', tex)
        painel = Image.new('RGB', (W * 2, H), (12, 14, 20))
        for i, ang in enumerate([35, 215]):
            v = render_faces(faces, ang, 16, esc)
            ImageDraw.Draw(v).text((12, 10), ['3/4 frente', '3/4 costas'][i], fill=(255, 255, 255))
            painel.paste(v, (i * W, 0))
        painel.save(f'{OUT}/gal_{nome}.png')
        print('gal_' + nome)

    # --- pecas do traje (individuais)
    suit_tex = Image.open(f'{R}/textures/suit/ferro_armor.png').convert('RGBA')
    painel = Image.new('RGB', (W * 3, H), (12, 14, 20))
    for i, nome in enumerate(['armrocket', 'bulkchest', 'cannons']):
        d0 = json.load(open(f'{R}/models/suit/{nome}.json'))
        faces = []
        for b in d0['boxes']:
            x, y, z = b['pos']; dd = b['dim']; u, v = b['uv']
            def un(u, v, w, h, d):
                return {'north': (u + d, v + d, u + d + w, v + d + h),
                        'south': (u + d + w + d, v + d, u + d + w + d + w, v + d + h),
                        'west': (u, v + d, u + d, v + d + h),
                        'east': (u + d + w, v + d, u + d + w + d, v + d + h),
                        'up': (u + d, v, u + d + w, v + d),
                        'down': (u + d + w, v, u + d + w + w, v + d)}
            fmap = un(u, v, dd[0], dd[1], dd[2])
            x2, y2, z2 = x, y, z
            quad = {
                'north': ([(x2, y2, z2), (x2 + dd[0], y2, z2), (x2 + dd[0], y2 + dd[1], z2), (x2, y2 + dd[1], z2)], (0, 0, -1)),
                'south': ([(x2 + dd[0], y2, z2 + dd[2]), (x2, y2, z2 + dd[2]), (x2, y2 + dd[1], z2 + dd[2]), (x2 + dd[0], y2 + dd[1], z2 + dd[2])], (0, 0, 1)),
                'west': ([(x2, y2, z2 + dd[2]), (x2, y2, z2), (x2, y2 + dd[1], z2), (x2, y2 + dd[1], z2 + dd[2])], (-1, 0, 0)),
                'east': ([(x2 + dd[0], y2, z2), (x2 + dd[0], y2, z2 + dd[2]), (x2 + dd[0], y2 + dd[1], z2 + dd[2]), (x2 + dd[0], y2 + dd[1], z2)], (1, 0, 0)),
                'up': ([(x2, y2, z2), (x2 + dd[0], y2, z2), (x2 + dd[0], y2, z2 + dd[2]), (x2, y2, z2 + dd[2])], (0, -1, 0)),
                'down': ([(x2, y2 + dd[1], z2 + dd[2]), (x2 + dd[0], y2 + dd[1], z2 + dd[2]), (x2 + dd[0], y2 + dd[1], z2), (x2, y2 + dd[1], z2)], (0, 1, 0)),
            }
            maior = max(dd)
            cor = (222, 178, 70) if maior <= 1.6 else (178, 38, 32)
            for k, (corners, n) in quad.items():
                faces.append((corners, fmap[k], n, cor))
        # centraliza aproximadamente
        v = render_faces(faces, 35, 16, 20)
        ImageDraw.Draw(v).text((12, 10), nome, fill=(255, 255, 255))
        painel.paste(v, (i * W, 0))
    painel.save(f'{OUT}/gal_pecas.png')
    print('gal_pecas')

    # --- planetas (folha do sistema) + terra 2 destaque
    terra2 = Image.open(f'{R}/textures/environment/terra2.png').convert('RGBA')
    corpos = [
        ('Sol', dict(style='sun', r=1.4), None),
        ('Mercúrio', dict(cor=(0.72, 0.62, 0.55)), None),
        ('Vênus', dict(cor=(0.88, 0.72, 0.42)), None),
        ('Terra', dict(tex=terra2), None),
        ('Marte', dict(cor=(0.78, 0.36, 0.22)), None),
        ('Júpiter', dict(style='gas', cor=(0.82, 0.70, 0.52)), None),
        ('Saturno', dict(cor=(0.86, 0.76, 0.55)), (0.82, 0.72, 0.5)),
        ('Urano', dict(cor=(0.55, 0.78, 0.82)), None),
        ('Netuno', dict(cor=(0.30, 0.42, 0.85)), None),
    ]
    painel = Image.new('RGB', (W * 3, H * 3), (8, 9, 16))
    for i, (nome, kw, anel) in enumerate(corpos):
        r = kw.pop('r', 1.0)
        faces = sphere_faces(95, **kw)
        if anel:
            faces += anel_faces(125, 175, tuple(int(v * 255) for v in anel))
        cel = render_faces(faces, 35, 18, 1.0, fundo=(8, 9, 16))
        if nome == 'Sol':
            glow = Image.new('RGB', (W, H), (8, 9, 16))
            gd = ImageDraw.Draw(glow)
            for rr, col in [(190, (60, 40, 12)), (160, (120, 80, 20)), (130, (200, 140, 40))]:
                gd.ellipse((W/2-rr, H/2-rr, W/2+rr, H/2+rr), fill=col)
            glow = glow.filter(ImageFilter.GaussianBlur(18))
            cel.paste(Image.blend(cel, glow, 0.0))
            base = Image.new('RGB', (W, H), (8, 9, 16))
            base.paste(glow, (0, 0))
            base.paste(cel, (0, 0), Image.new('L', (W, H), 255))
            cel = render_faces(faces, 35, 18, 1.0, fundo=(8, 9, 16))
        ImageDraw.Draw(cel).text((12, 10), nome, fill=(255, 255, 255))
        painel.paste(cel, ((i % 3) * W, (i // 3) * H))
    painel.save(f'{OUT}/gal_planetas.png')
    print('gal_planetas')

    # terra 2 destaque (a incursao!)
    faces = sphere_faces(130, tex=terra2, seg=30, rings=18)
    v = render_faces(faces, 35, 18, 1.15)
    ImageDraw.Draw(v).text((12, 10), 'TERRA 2 — o planeta da incursão', fill=(255, 220, 120))
    v.save(f'{OUT}/gal_terra2.png')
    print('gal_terra2')

    # --- escudo (esfera azul translucida estilo ShieldRenderer)
    faces = sphere_faces(110, cor=(0.25, 0.55, 1.0), seg=26, rings=16)
    v = render_faces(faces, 35, 18, 1.3)
    ImageDraw.Draw(v).text((12, 10), 'Escudo esférico (tecla F)', fill=(160, 200, 255))
    v.save(f'{OUT}/gal_escudo.png')
    print('gal_escudo')

if __name__ == '__main__':
    main()
