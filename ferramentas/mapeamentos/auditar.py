#!/usr/bin/env python3
"""Audita todos os imports da arvore do port contra: arvore do port + MojMap 1.20.1 + Forge conhecido."""
import os, re, sys

BASE = os.path.dirname(os.path.abspath(__file__))
SRC = 'fisk-forge-1.20.1/src/main/java'

# classes existentes no MojMap 1.20.1 (nomes totalmente qualificados com pacote)
moj = set()
cur = None
for line in open(os.path.join(BASE, 'client-1.20.1.txt')):
    if line.startswith('#'): continue
    if not line.startswith('    '):
        m = re.match(r'(.+) -> (.+):', line.strip())
        if m:
            nome = m.group(1)
            # MojMap usa pontos nos pacotes, $ nas internas
            moj.add(nome.replace('.', '/').replace('$', '.').replace('/', '.') if False else nome.replace('$', '.'))
            # guardar tambem o nome "externo"
            moj.add(nome.split('$')[0])

# classes existentes na arvore do port
port = set()
for root, dirs, files in os.walk(SRC):
    for f in files:
        if f.endswith('.java'):
            rel = os.path.relpath(os.path.join(root, f), SRC)[:-5].replace('/', '.')
            port.add(rel)
            # classes internas declaradas no arquivo
            txt = open(os.path.join(root, f), encoding='utf-8', errors='replace').read()
            for m in re.finditer(r'\b(?:class|interface|enum)\s+(\w+)', txt):
                port.add(rel.rsplit('.', 1)[0] + '.' + m.group(1) if False else rel.rsplit('.', 1)[0] + '.' + m.group(1))

# pacotes conhecidos do Forge/modern (lista de prefixos validos)
FORGE_OK = (
    'net.minecraftforge.', 'com.mojang.', 'org.apache.', 'com.google.',
    'io.netty.', 'javax.', 'java.', 'it.unimi.', 'org.slf4j.', 'com.fiskmods.',
    'mods.battlegear2.', 'paulscode.', 'org.lwjgl.', 'com.electronwill.',
    'org.objectweb.asm.', 'net.md_5.',
)

faltando = {}
for root, dirs, files in os.walk(SRC):
    for f in files:
        if not f.endswith('.java'): continue
        p = os.path.join(root, f)
        txt = open(p, encoding='utf-8', errors='replace').read()
        for m in re.finditer(r'^import\s+(?:static\s+)?([\w.]+)\.(\w+|\*);', txt, re.M):
            pkg, cls = m.groups()
            full = pkg + '.' + cls
            if cls == '*': continue
            if any(full.startswith(pre) for pre in FORGE_OK) and not full.startswith('net.minecraft.'):
                # forge/google/etc: assumir ok (erros de API aparecem no compilador)
                if full.startswith('com.fiskmods.'):
                    if full not in port:
                        faltando.setdefault(full, []).append(p)
                continue
            if full.startswith('net.minecraft.'):
                # vanilla: conferir no mojmap (nome com $ possivel)
                if full in moj or full in port:
                    continue
                faltando.setdefault(full, []).append(p)

print(f"imports suspeitos: {len(faltando)}")
from collections import Counter
c = Counter()
for k in faltando: c[k] = len(faltando[k])
for k, n in c.most_common(80):
    print(f"{n:4d}  {k}")
