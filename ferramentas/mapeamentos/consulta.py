#!/usr/bin/env python3
"""Consulta o MojMap 1.20.1 oficial (client-1.20.1.txt)."""
import re, sys, os
BASE = os.path.dirname(os.path.abspath(__file__))
f = open(os.path.join(BASE, 'client-1.20.1.txt'))
classes = {}      # simple name -> full path
members = {}      # full class -> [(type/name obf, mojmap)]
cur = None
for line in f:
    if line.startswith('#'): continue
    if not line.startswith('    '):
        m = re.match(r'(.+) -> (.+):', line.strip())
        if m:
            classes[m.group(1).split('/')[-1].split('.')[-1]] = m.group(1)
            cur = m.group(1)
            members[cur] = []
    else:
        members[cur].append(line.strip())
q = sys.argv[1]
if q in classes:
    print("CLASSE:", classes[q])
    if len(sys.argv) > 2:
        pat = sys.argv[2]
        for m in members[classes[q]]:
            if pat.lower() in m.lower(): print("  ", m)
else:
    hits = [k for k in classes if q.lower() in k.lower()]
    print("nao exata; parecidas:", hits[:15])
