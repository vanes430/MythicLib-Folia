import zipfile, pathlib, re, struct, collections

SRC = zipfile.ZipFile('/root/plugin/MythicMobsPremium-5.12.1-SNAPSHOT_5866.jar')
names = set(SRC.namelist())

def class_refs(data):
    """Extract io/lumine/mythic/** class names referenced in a .class file (constant pool + raw scan)."""
    refs = set()
    # Parse constant pool for Utf8 entries that look like internal class names
    try:
        pos = 8  # skip magic + versions
        cp_count = struct.unpack('>H', data[pos:pos+2])[0]; pos += 2
        i = 1
        while i < cp_count:
            tag = data[pos]; pos += 1
            if tag == 1:  # Utf8
                ln = struct.unpack('>H', data[pos:pos+2])[0]; pos += 2
                s = data[pos:pos+ln].decode('utf-8', 'replace'); pos += ln
                refs.add(s)
            elif tag in (7, 8, 16, 19, 20): pos += 2
            elif tag in (9, 10, 11, 12, 17, 18): pos += 4
            elif tag in (3, 4): pos += 4
            elif tag in (5, 6): pos += 8; i += 1
            elif tag == 15: pos += 3
            else: break
            i += 1
    except Exception:
        pass
    # Raw scan fallback for signature strings etc.
    for m in re.finditer(rb'io/lumine/mythic/[A-Za-z0-9_/$]+', data):
        refs.add(m.group().decode())
    out = set()
    for r in refs:
        if r.startswith('io/lumine/mythic/') and not r.startswith('io/lumine/mythic/lib/'):
            # strip array/descriptor decorations
            r = r.split('[')[0].strip('L;()')
            if r.startswith('io/lumine/mythic/'):
                out.add(r)
    return out

def jar_path_for(class_name):
    return class_name.replace('.', '/') + '.class'

seeds = pathlib.Path('/tmp/opencode/mm-imports.txt').read_text().splitlines()
included = set()
queue = collections.deque()
for cls in seeds:
    queue.append(cls.replace('.', '/'))
while queue:
    internal = queue.popleft()
    if internal in included:
        continue
    path = internal + '.class'
    hits = [n for n in names if n == path or n.startswith(path[:-6] + '$')]
    if not hits:
        print('NOT FOUND in premium jar:', internal)
        continue
    included.add(internal)
    for h in hits:
        for ref in class_refs(SRC.read(h)):
            if ref not in included:
                queue.append(ref)

out = pathlib.Path('/tmp/opencode/mythicmobs-api-slim.jar')
picked = []
for internal in sorted(included):
    path = internal + '.class'
    picked.extend(n for n in names if n == path or n.startswith(path[:-6] + '$'))
with zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED) as z:
    for n in sorted(set(picked)):
        z.writestr(n, SRC.read(n))
print(f'closure: {len(included)} top-level classes, {len(set(picked))} class files, jar {out.stat().st_size//1024} KiB')
by_pkg = collections.Counter('/'.join(c.split('/')[:4]) for c in included)
for k, v in by_pkg.most_common(): print(' ', k, v)
