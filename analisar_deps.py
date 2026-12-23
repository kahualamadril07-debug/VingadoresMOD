#!/usr/bin/env python3
"""Analisa dependencias entre classes do mod (fontes descompilados)."""
import os, re, sys
from collections import defaultdict

SRC = 'mod-analysis/fisk-src'

def build_graph():
    imports = {}   # classe -> set(imports com.fiskmods)
    paths = {}     # classe -> caminho
    for root, dirs, files in os.walk(SRC):
        for f in files:
            if not f.endswith('.java'): continue
            p = os.path.join(root, f)
            rel = os.path.relpath(p, SRC)[:-5].replace('/', '.')
            paths[rel] = p
            src = open(p, encoding='utf-8', errors='replace').read()
            imps = set(re.findall(r'import\s+(?:static\s+)?((?:com\.fiskmods)\.[\w.]+);', src))
            imports[rel] = imps
    return imports, paths

def cls_of(imp, imports):
    """Reduz um import (possivelmente de classe interna) a classe top-level existente."""
    parts = imp.split('.')
    for i in range(len(parts), 0, -1):
        cand = '.'.join(parts[:i])
        if cand in imports: return cand
    return None

def closure(targets, imports):
    seen = set()
    stack = list(targets)
    missing_ext = defaultdict(int)
    while stack:
        c = stack.pop()
        if c in seen or c not in imports: continue
        seen.add(c)
        for imp in imports[c]:
            t = cls_of(imp, imports)
            if t and t not in seen:
                stack.append(t)
    return seen

if __name__ == '__main__':
    imports, paths = build_graph()
    print(f"total classes: {len(imports)}")
    if len(sys.argv) > 1:
        targets = []
        for a in sys.argv[1:]:
            matches = [c for c in imports if c.endswith(a)]
            targets.extend(matches)
        cl = closure(targets, imports)
        print(f"alvos: {targets}")
        print(f"fecho transitivo: {len(cl)} classes")
        bysize = sorted(cl)
        for c in bysize: print("  ", c)
