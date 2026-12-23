#!/usr/bin/env python3
"""Planetas realistas: render por pixel com ruido procedural, luz, sombra e aneis."""
import math, random
from PIL import Image, ImageDraw, ImageFilter, ImageChops

OUT = '/home/user/sentinela-incursao/previews/renders'

def fractal(w, h, seed, octaves=5, persist=0.55):
    random.seed(seed)
    acc = Image.new('L', (w, h), 0)
    amp_total = 0.0
    for o in range(octaves):
        s = min(w, max(4, 6 << o))
        small = Image.new('L', (s, max(4, h * s // w)))
        small.putdata([random.randint(0, 255) for _ in range(small.width * small.height)])
        up = small.resize((w, h), Image.BICUBIC)
        amp = persist ** o
        layer = up.point(lambda v: int(v * amp))
        acc = ImageChops.add(acc, layer)
        amp_total += amp
    return acc.point(lambda v: min(255, int(v / amp_total)))

def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))

def ramp(stops):
    """stops: [(pos, (r,g,b)), ...] -> funcao t->cor"""
    def f(t):
        t = max(0.0, min(1.0, t))
        for i in range(len(stops) - 1):
            p0, c0 = stops[i]; p1, c1 = stops[i + 1]
            if t <= p1:
                k = 0 if p1 == p0 else (t - p0) / (p1 - p0)
                return lerp(c0, c1, k)
        return stops[-1][1]
    return f

def equirect(noise, u, v):
    return noise.getpixel((int(u * noise.width) % noise.width, min(noise.height - 1, int(v * noise.height))))

def planeta(size, kind, seed, ring=False):
    r = size * 0.42
    cx = cy = size / 2
    img = Image.new('RGB', (size, size), (10, 11, 18))
    px = img.load()

    n1 = fractal(96, 48, seed)
    n2 = fractal(48, 24, seed + 7)
    L = (-0.5, -0.42, 0.76)
    ln = math.sqrt(sum(c * c for c in L)); L = tuple(c / ln for c in L)

    # paletas por tipo
    if kind == 'sun':
        pal = ramp([(0, (255, 120, 30)), (0.5, (255, 200, 90)), (1, (255, 245, 200))])
    elif kind == 'rock':
        pal = ramp([(0, (60, 55, 52)), (0.5, (130, 118, 108)), (1, (200, 190, 180))])
    elif kind == 'venus':
        pal = ramp([(0, (170, 130, 70)), (0.5, (225, 190, 130)), (1, (255, 235, 190))])
    elif kind == 'earth':
        pal = ramp([(0, (12, 40, 90)), (0.42, (25, 90, 160)), (0.5, (60, 140, 190)),
                    (0.55, (40, 110, 60)), (0.7, (90, 140, 70)), (0.85, (140, 120, 85)), (1, (235, 235, 240))])
    elif kind == 'terra2':
        pal = ramp([(0, (20, 30, 90)), (0.4, (40, 80, 170)), (0.5, (80, 130, 210)),
                    (0.56, (60, 160, 120)), (0.72, (120, 180, 120)), (0.86, (190, 170, 120)), (1, (250, 250, 255))])
    elif kind == 'mars':
        pal = ramp([(0, (110, 45, 25)), (0.5, (180, 85, 45)), (1, (235, 150, 100))])
    elif kind == 'gas':
        pal = ramp([(0, (120, 95, 65)), (0.5, (200, 175, 130)), (1, (245, 225, 190))])
    elif kind == 'saturn':
        pal = ramp([(0, (170, 145, 105)), (0.5, (220, 195, 150)), (1, (250, 235, 205))])
    elif kind == 'uranus':
        pal = ramp([(0, (110, 175, 190)), (0.5, (165, 215, 225)), (1, (220, 245, 250))])
    else:  # neptune
        pal = ramp([(0, (35, 55, 150)), (0.5, (75, 110, 210)), (1, (150, 185, 245))])

    for y in range(size):
        for x in range(size):
            nx = (x - cx) / r; ny = (y - cy) / r
            d2 = nx * nx + ny * ny
            if d2 > 1.0:
                continue
            nz = math.sqrt(1.0 - d2)
            u = math.atan2(nx, nz) / (2 * math.pi) + 0.5
            v = math.acos(max(-1, min(1, -ny))) / math.pi
            a = equirect(n1, u, v) / 255.0
            b = equirect(n2, u * 2 + 0.3, v * 2) / 255.0

            if kind == 'sun':
                t = 0.55 + 0.45 * a
                col = pal(t)
            elif kind in ('gas', 'saturn', 'uranus', 'neptune'):
                band = 0.5 + 0.5 * math.sin(v * math.pi * (9 if kind == 'gas' else 6) + a * 2.4)
                t = 0.25 + 0.6 * band * (0.75 + 0.25 * a)
                if kind == 'gas' and 0.62 < v < 0.72 and 0.25 < u < 0.42:  # grande mancha
                    t = min(1, t + 0.35)
                col = pal(t)
            elif kind == 'venus':
                col = pal(0.3 + 0.6 * (0.6 * a + 0.4 * b))
            else:
                t = 0.15 + 0.8 * (0.65 * a + 0.35 * b)
                if kind == 'earth' and t > 0.93:
                    t = 1.0  # gelo
                if kind == 'mars' and (v < 0.12 or v > 0.9):
                    t = 0.97  # calotas polares
                col = pal(t)

            lam = max(0.0, nx * L[0] + ny * L[1] + nz * L[2])
            limb = 0.62 + 0.38 * nz
            if kind == 'sun':
                k = (0.82 + 0.18 * lam) * (0.8 + 0.2 * nz)
                px[x, y] = tuple(min(255, int(c * k)) for c in col)
            else:
                amb = 0.10
                k = (amb + 0.95 * lam) * limb
                rr = tuple(min(255, int(c * k)) for c in col)
                spec = 0.0
                if kind in ('earth', 'terra2'):
                    spec = max(0.0, (nx * L[0] + ny * L[1] + nz * L[2]) ** 24) * 70 * nz
                rim = (1.0 - nz) ** 3 * 34 * max(0.0, lam + 0.25)
                px[x, y] = tuple(min(255, int(c + spec + rim)) for c in rr)

    # nuvens para terra/terra2
    if kind in ('earth', 'terra2'):
        nubes = fractal(80, 40, seed + 31, octaves=4)
        for y in range(size):
            for x in range(size):
                nx = (x - cx) / r; ny = (y - cy) / r
                d2 = nx * nx + ny * ny
                if d2 > 1.0:
                    continue
                nz = math.sqrt(1.0 - d2)
                u = math.atan2(nx, nz) / (2 * math.pi) + 0.5
                v = math.acos(max(-1, min(1, -ny))) / math.pi
                c = equirect(nubes, u + 0.13, v) / 255.0
                if c > 0.68:
                    lam = max(0.0, nx * L[0] + ny * L[1] + nz * L[2])
                    alpha = min(1.0, (c - 0.68) * 3.2) * (0.25 + 0.75 * lam)
                    base = px[x, y]
                    px[x, y] = tuple(int(base[i] + (245 - base[i]) * alpha) for i in range(3))

    # anel (saturno) por pixel
    if ring:
        r_in, r_out = r * 1.25, r * 2.15
        tilt = 0.22
        rimg = img.load()
        for y in range(size):
            for x in range(size):
                dx = x - cx; dy = (y - cy) / tilt
                rr = math.sqrt(dx * dx + dy * dy)
                if r_in <= rr <= r_out:
                    # sombra do planeta no anel
                    if dx * dx + (y - cy) ** 2 <= r * r and y < cy:
                        continue  # anel ATRAS do planeta (metade de cima)
                    k = (rr - r_in) / (r_out - r_in)
                    band = 0.55 + 0.45 * (0.5 + 0.5 * math.sin(k * 34))
                    shade = 0.75 + 0.25 * max(0.0, (-dx / max(rr, 1)) * -L[0] + 0.5)
                    dark = 0.25 if (dx > 0 and abs(y - cy) < r * 0.55 and dx < r * 1.6) else 1.0
                    col = tuple(min(255, int(c * band * shade * dark)) for c in (226, 205, 170))
                    rimg[x, y] = col
    return img

def main():
    sheet = Image.new('RGB', (3 * 300, 3 * 300), (10, 11, 18))
    dr = ImageDraw.Draw(sheet)
    corpos = [('Sol', 'sun', 1, False), ('Mercúrio', 'rock', 2, False), ('Vênus', 'venus', 3, False),
              ('Terra', 'earth', 4, False), ('Marte', 'mars', 5, False), ('Júpiter', 'gas', 6, False),
              ('Saturno', 'saturn', 7, True), ('Urano', 'uranus', 8, False), ('Netuno', 'neptune', 9, False)]
    for i, (nome, kind, seed, ring) in enumerate(corpos):
        im = planeta(280, kind, seed, ring)
        if kind == 'sun':
            fundo = Image.new('RGB', (280, 280), (10, 11, 18))
            gd = ImageDraw.Draw(fundo)
            for rr, col in [(138, (70, 45, 12)), (128, (140, 95, 25)), (118, (230, 175, 60))]:
                gd.ellipse((140 - rr, 140 - rr, 140 + rr, 140 + rr), fill=col)
            fundo = fundo.filter(ImageFilter.GaussianBlur(10))
            fundo.paste(im, (0, 0), im.convert('L').point(lambda v: 255 if v > 18 else 0))
            im = fundo
        sheet.paste(im, ((i % 3) * 300 + 10, (i // 3) * 300 + 16))
        dr.text(((i % 3) * 300 + 14, (i // 3) * 300 + 2), nome, fill=(255, 255, 255))
    sheet.save(f'{OUT}/novo_planetas.png')
    print('novo_planetas.png')

    t2 = planeta(520, 'terra2', 42)
    dr2 = ImageDraw.Draw(t2)
    dr2.text((14, 10), 'TERRA 2 — o planeta da incursão', fill=(255, 220, 120))
    t2.save(f'{OUT}/novo_terra2.png')
    print('novo_terra2.png')

if __name__ == '__main__':
    main()
