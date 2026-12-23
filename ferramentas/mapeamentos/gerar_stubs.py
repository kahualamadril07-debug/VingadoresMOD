#!/usr/bin/env python3
"""Gera stubs compat 1.7.10 extraindo membros usados (varredura em uma passada)."""
import os, re
from collections import defaultdict

SRC = 'fisk-forge-1.20.1/src/main/java'
OUT = 'fisk-forge-1.20.1/src/main/java/com/fiskmods/heroes/client/compat'

ALVOS = ['ModelRenderer','ModelBase','ModelBox','PositionTextureVertex','ModelBiped',
    'OpenGlHelper','RenderHelper','RenderBlocks','EntityRenderer','ItemRenderer',
    'TextureMap','TextureUtil','TileEntityRendererDispatcher','TileEntitySpecialRenderer',
    'PositionedSoundRecord','MovingSound','SkinManager','Render','RenderManager',
    'RenderItem','RenderLiving','RenderPlayer','EntityFX','Gui','GuiScreen','GuiButton',
    'GuiContainer','GuiYesNo']

texts = []
for root, dirs, files in os.walk(SRC):
    for f in files:
        if f.endswith('.java'):
            texts.append(open(os.path.join(root, f), encoding='utf-8', errors='replace').read())

# 1. nomes de variaveis por classe (uma passada)
var2cls = {}
cls_set = set(ALVOS)
decl_re = re.compile(r'\b(' + '|'.join(ALVOS) + r')\s+(\w+)\b')
cast_re = re.compile(r'\((' + '|'.join(ALVOS) + r')\s+(\w+)\)')
for txt in texts:
    for m in decl_re.finditer(txt):
        var2cls[m.group(2)] = m.group(1)
    for m in cast_re.finditer(txt):
        var2cls[m.group(2)] = m.group(1)

static_calls = defaultdict(set)
inst_calls = defaultdict(set)
field_uses = defaultdict(set)
ret_types = {}
extends_cls = defaultdict(bool)

class_alt = '|'.join(ALVOS)
static_re = re.compile(r'\b(' + class_alt + r')\.(\w+)')
new_re = re.compile(r'new\s+(' + class_alt + r')\s*\(')
ext_re = re.compile(r'extends\s+(' + class_alt + r')\b')
const_re = re.compile(r'\b(' + class_alt + r')\.([A-Z][A-Z0-9_]+)\b')
inst_re = re.compile(r'\b(\w+)\.(\w+)\s*(\()?')

def arity_at(txt, ini):
    nivel = 1; i = ini; virgs = 0
    while i < len(txt) and nivel > 0:
        c = txt[i]
        if c == '(': nivel += 1
        elif c == ')': nivel -= 1
        elif c == ',' and nivel == 1: virgs += 1
        i += 1
    return 0 if i-1 == ini else virgs + 1

def infer_ret(antes, cls, nome):
    if re.search(r'\b(if|while)\s*\(\s*!?$', antes) or re.search(r'&&\s*!?$|\|\|\s*!?$|return\s+!?$', antes):
        ret_types[(cls, nome)] = 'boolean'
        return
    mt = re.search(r'\b(int|float|double|long|boolean|String|char|byte|short)\s+\w+\s*=\s*$', antes)
    if mt:
        ret_types[(cls, nome)] = mt.group(1)

for txt in texts:
    for m in static_re.finditer(txt):
        cls, nome = m.groups()
        if txt[m.end():m.end()+1] == '(':
            ar = arity_at(txt, m.end()+1)
            static_calls[cls].add((nome, ar))
            infer_ret(txt[max(0,m.start()-40):m.start()], cls, nome)
    for m in new_re.finditer(txt):
        cls = m.group(1)
        ar = arity_at(txt, m.end())
        static_calls[cls].add(('<init>', ar))
    for m in ext_re.finditer(txt):
        extends_cls[m.group(1)] = True
    for m in const_re.finditer(txt):
        field_uses[m.group(1)].add(('static', m.group(2)))
    for m in inst_re.finditer(txt):
        var, nome, par = m.groups()
        cls = var2cls.get(var)
        if cls is None: continue
        if par == '(':
            ar = arity_at(txt, m.end())
            inst_calls[cls].add((nome, ar))
            infer_ret(txt[max(0,m.start()-40):m.start()], cls, nome)
        else:
            field_uses[cls].add(('inst', nome))

def corpo(rt):
    if rt == 'Object': return 'return null;'
    if rt == 'boolean': return 'return false;'
    if rt == 'String': return 'return null;'
    return 'return 0;'

def gen_stub(cls):
    out = ['package com.fiskmods.heroes.client.compat;', '',
           f'/** Stub fiel da API 1.7.10 de {cls} (removida no 1.20.1). Corpos no-op; render real na fase 6. */']
    out.append(f'public class {cls} {{')
    ctors = set(a for (n, a) in static_calls[cls] if n == '<init>') or {0}
    for a in sorted(ctors):
        out.append(f'   public {cls}(' + ', '.join(f'Object p{i}' for i in range(a)) + ') {}')
    vistos = set()
    for (n, a) in sorted(static_calls[cls]):
        if n == '<init>' or (n, a) in vistos: continue
        vistos.add((n, a))
        rt = ret_types.get((cls, n), 'Object')
        out.append(f'   public static {rt} {n}(' + ', '.join(f'Object p{i}' for i in range(a)) + f') {{ {corpo(rt)} }}')
    vistos = set()
    for (n, a) in sorted(inst_calls[cls]):
        if (n, a) in vistos: continue
        vistos.add((n, a))
        rt = ret_types.get((cls, n), 'Object')
        out.append(f'   public {rt} {n}(' + ', '.join(f'Object p{i}' for i in range(a)) + f') {{ {corpo(rt)} }}')
    for (t, c) in sorted(field_uses[cls]):
        if t == 'static':
            out.append(f'   public static int {c} = 0;')
    campos_inst = set(c for (t, c) in field_uses[cls] if t == 'inst')
    for c in sorted(campos_inst):
        out.append(f'   public Object {c} = null;')
    out.append('}')
    return '\n'.join(out) + '\n'

os.makedirs(OUT, exist_ok=True)
gerados = 0
for cls in ALVOS:
    path = os.path.join(OUT, cls + '.java')
    if os.path.exists(path): continue
    open(path, 'w').write(gen_stub(cls))
    gerados += 1
    print(f"{cls}: static={len(static_calls[cls])} inst={len(inst_calls[cls])} fields={len(field_uses[cls])}")
print("gerados:", gerados)
