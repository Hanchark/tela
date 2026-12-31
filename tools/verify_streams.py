#!/usr/bin/env python3
"""Verify each starter-list stream: master playlist 200 -> first variant 200 -> first media segment 200."""
import sys, re, urllib.request, urllib.parse, ssl
UA = "Tela/1.0 (Android; Media3)"
import gzip
def get(u, n=None, t=20):
    r = urllib.request.urlopen(urllib.request.Request(u, headers={"User-Agent": UA}), timeout=t)
    b = r.read(n) if n else r.read()
    if b[:2] == b"\x1f\x8b":
        try: b = gzip.decompress(b)
        except Exception: pass
    return r.status, b, r.geturl()
def uris(text, base):
    out=[]
    for line in text.splitlines():
        line=line.strip()
        if line and not line.startswith('#'): out.append(urllib.parse.urljoin(base, line))
    for m in re.finditer(r'URI="([^"]+)"', text): pass
    return out
def check(u):
    try:
        st, body, final = get(u, 262144)
        text = body.decode('utf-8','replace')
        if not text.lstrip().startswith('#EXTM3U'):
            # progressive audio (e.g. mp3 icecast)
            return f"OK progressive ({len(body)} bytes read)"
        lst = uris(text, final)
        if '#EXT-X-STREAM-INF' in text:
            st2, b2, f2 = get(lst[0]); t2=b2.decode('utf-8','replace'); segs=uris(t2,f2)
        else: segs=lst
        if not segs: return "FAIL no segments"
        st3, b3, _ = get(segs[-1], 65536)
        return f"OK master {st} -> segment {st3} ({len(b3)} bytes)"
    except Exception as e:
        return f"FAIL {type(e).__name__}: {e}"
if __name__ == "__main__":
    src = sys.argv[1]
    name=None
    for line in open(src, encoding='utf-8'):
        line=line.strip()
        if line.startswith('#EXTINF'): name=line.split(',',1)[-1]
        elif line and not line.startswith('#'):
            print(f"{check(line):55s} | {name} | {line}", flush=True)
