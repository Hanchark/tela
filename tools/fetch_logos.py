#!/usr/bin/env python3
"""Tela 1.3.0: fill tvg-logo for YouTube entries with the channel's own avatar (og:image on yt3.googleusercontent.com).
Usage: python3 tools/fetch_logos.py app/src/main/assets/youtube.m3u   (rewrites in place; keeps existing logos)"""
import re, sys, urllib.request, concurrent.futures as cf
path = sys.argv[1]
lines = open(path, encoding='utf-8').read().split('\n')
UA = 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Safari/537.36'
def handle(url):
    p = url.split('youtube.com/', 1)[1].split('?')[0].strip('/').split('/')
    return '/'.join(p[:2]) if p[0] in ('channel', 'c', 'user') else p[0]
def avatar(h):
    try:
        req = urllib.request.Request('https://www.youtube.com/' + h, headers={'User-Agent': UA, 'Accept-Language': 'pt-BR', 'Cookie': 'CONSENT=YES+1'})
        html = urllib.request.urlopen(req, timeout=20).read(1_500_000).decode('utf-8', 'replace')
    except Exception as e:
        return None
    m = re.search(r'<meta property="og:image" content="(https://yt3\.googleusercontent\.com/[^"]+)"', html) or \
        re.search(r'<link itemprop="thumbnailUrl" href="(https://yt3\.googleusercontent\.com/[^"]+)"', html)
    if not m: return None
    u = m.group(1).replace('&amp;', '&')
    u = re.sub(r'=s\d+.*$', '=s240-c-k-c0x00ffffff-no-rj', u)
    try:  # verify the image itself answers
        r = urllib.request.urlopen(urllib.request.Request(u, headers={'User-Agent': UA}), timeout=15)
        if r.status != 200 or not r.headers.get('Content-Type', '').startswith('image'): return None
    except Exception:
        return None
    return u
idx = [i for i, l in enumerate(lines) if l.startswith('#EXTINF') and 'tvg-logo=' not in l and i + 1 < len(lines) and 'youtube.com/' in lines[i + 1]]
hs = sorted({handle(lines[i + 1]) for i in idx})
with cf.ThreadPoolExecutor(8) as ex: res = dict(zip(hs, ex.map(avatar, hs)))
n = 0
for i in idx:
    u = res.get(handle(lines[i + 1]))
    if u:
        lines[i] = lines[i].replace('#EXTINF:-1 ', '#EXTINF:-1 tvg-logo="%s" ' % u, 1); n += 1
open(path, 'w', encoding='utf-8').write('\n'.join(lines))
print('handles', len(hs), 'ok', sum(1 for v in res.values() if v), 'entries filled', n)
print('missing:', [h for h, v in res.items() if not v])
