var e=`import { useEffect, useRef, useState } from 'react';
import QRCode from 'qrcode';
import { toast } from 'sonner';
import { Download, Undo2, X } from 'lucide-react';
import { Button } from '@project/components/ui/button';
import { Input } from '@project/components/ui/input';
import { Slider } from '@project/components/ui/slider';
import { Textarea } from '@project/components/ui/textarea';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@project/components/ui/select';
import { ActionButton, Card, Field, FileDrop, PrivacyNote, SegButtons, SideTitle, ToolLayout } from '../components/kit';
import { baseName, canvasToBlob, dataUrlBytes, download, downloadZip, fileToImage, fileToPreviewUrl, isImageFile, readAsDataUrl } from '../lib/files';
import { uid } from '../lib/storage';

type Fmt = 'image/jpeg' | 'image/png' | 'image/webp';
const EXT: Record<Fmt, string> = { 'image/jpeg': 'jpg', 'image/png': 'png', 'image/webp': 'webp' };
type ImgItem = { id: string; file: File; url: string };

function useImageList() {
  const [items, setItems] = useState<ImgItem[]>([]);
  const [loading, setLoading] = useState(false);
  const add = async (f: File[]) => {
    const valid = f.filter(isImageFile);
    if (!valid.length) {
      toast.error('Select PNG, JPG, or WEBP image files');
      return;
    }
    setLoading(true);
    try {
      const built = await Promise.all(valid.map(async (file) => ({
        id: uid(),
        file,
        url: await fileToPreviewUrl(file, 360).catch(() => readAsDataUrl(file).catch(() => '')),
      })));
      setItems((l) => [...l, ...built]);
    } finally {
      setLoading(false);
    }
  };
  return { items, loading, add, remove: (id: string) => setItems((l) => l.filter((i) => i.id !== id)), clear: () => setItems([]) };
}

function ImageGrid({ items, loading, remove, extra }: { items: ImgItem[]; loading?: boolean; remove: (id: string) => void; extra?: (i: ImgItem) => string }) {
  if (!items.length && !loading) return null;
  return (
    <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
      {items.map((i) => (
        <div key={i.id} className="relative rounded-lg border bg-card p-2">
          <div className="checker flex w-full items-center justify-center overflow-hidden rounded" style={{ height: '132px' }}>
            {i.url ? (
              <img src={i.url} alt={i.file.name} className="block max-h-full max-w-full object-contain" />
            ) : (
              <span className="px-2 text-center text-xs text-muted-foreground">Preview ready on export</span>
            )}
          </div>
          <p className="mt-1 truncate text-xs">{i.file.name}</p>
          <p className="text-xs text-muted-foreground">{(i.file.size / 1024).toFixed(0)} KB{extra ? \` → \${extra(i)}\` : ''}</p>
          <button type="button" onClick={() => remove(i.id)} className="absolute right-1.5 top-1.5 flex h-8 w-8 items-center justify-center rounded-full border bg-background shadow" aria-label="Remove"><X className="h-3.5 w-3.5" /></button>
        </div>
      ))}
      {loading && (
        <div className="space-y-2 rounded-lg border bg-card p-2">
          <div className="w-full animate-pulse rounded bg-muted" style={{ height: '132px' }} />
          <div className="h-3 w-3/4 animate-pulse rounded bg-muted" />
        </div>
      )}
    </div>
  );
}

async function processImage(file: File, o: { maxW?: number; maxH?: number; fmt: Fmt; quality: number; targetKb?: number }) {
  const img = await fileToImage(file);
  let s = Math.min(1, o.maxW ? o.maxW / img.naturalWidth : 1, o.maxH ? o.maxH / img.naturalHeight : 1);
  const render = async (scale: number, q: number) => {
    const c = document.createElement('canvas');
    c.width = Math.max(1, Math.round(img.naturalWidth * scale));
    c.height = Math.max(1, Math.round(img.naturalHeight * scale));
    const ctx = c.getContext('2d')!;
    if (o.fmt === 'image/jpeg') { ctx.fillStyle = '#fff'; ctx.fillRect(0, 0, c.width, c.height); }
    ctx.drawImage(img, 0, 0, c.width, c.height);
    return canvasToBlob(c, o.fmt, q);
  };
  let q = o.quality;
  let blob = await render(s, q);
  if (o.targetKb && o.fmt !== 'image/png') {
    for (let i = 0; i < 14 && blob.size / 1024 > o.targetKb; i++) {
      if (q > 0.35) q -= 0.08;
      else s *= 0.85;
      blob = await render(s, q);
    }
  }
  return blob;
}

export function ImageCompressor() {
  const { items, loading, add, remove } = useImageList();
  const [quality, setQuality] = useState(75);
  const [maxW, setMaxW] = useState('');
  const [target, setTarget] = useState('');
  const [fmt, setFmt] = useState<Fmt>('image/jpeg');
  const [busy, setBusy] = useState(false);
  const run = async () => {
    setBusy(true);
    try {
      const outs: { name: string; data: Blob | Uint8Array }[] = [];
      let before = 0, after = 0;
      for (const i of items) {
        const b = await processImage(i.file, { maxW: Number(maxW) || undefined, fmt, quality: quality / 100, targetKb: Number(target) || undefined });
        before += i.file.size; after += b.size;
        outs.push({ name: \`\${baseName(i.file.name)}_small.\${EXT[fmt]}\`, data: b });
      }
      await downloadZip(outs, 'compressed_images.zip');
      toast.success(\`\${(before / 1024).toFixed(0)} KB → \${(after / 1024).toFixed(0)} KB\`);
    } catch (e) { toast.error((e as Error).message); } finally { setBusy(false); }
  };
  return (
    <ToolLayout
      main={<><FileDrop accept="image/*" onFiles={add} /><ImageGrid items={items} loading={loading} remove={remove} /></>}
      side={
        <>
          <SideTitle>Settings</SideTitle>
          <div className="space-y-4">
            <Field label="Target size (KB)" hint="e.g. 50 for exam portals. Leave blank to use quality."><Input type="number" value={target} onChange={(e) => setTarget(e.target.value)} /></Field>
            <Field label={\`Quality \${quality}%\`}><Slider value={[quality]} min={10} max={100} step={5} onValueChange={(v) => setQuality(v[0])} /></Field>
            <Field label="Max width (px)"><Input type="number" placeholder="Original" value={maxW} onChange={(e) => setMaxW(e.target.value)} /></Field>
            <Field label="Format"><SegButtons value={fmt} onChange={setFmt} options={[{ value: 'image/jpeg', label: 'JPG' }, { value: 'image/webp', label: 'WEBP' }, { value: 'image/png', label: 'PNG' }]} /></Field>
          </div>
          <ActionButton busy={busy} disabled={!items.length} onClick={run}>Compress & download</ActionButton>
          <PrivacyNote />
        </>
      }
    />
  );
}

export function ImageConverter() {
  const { items, loading, add, remove } = useImageList();
  const [fmt, setFmt] = useState<Fmt>('image/png');
  const [busy, setBusy] = useState(false);
  return (
    <ToolLayout
      main={<><FileDrop accept="image/*" onFiles={add} /><ImageGrid items={items} loading={loading} remove={remove} /></>}
      side={
        <>
          <SideTitle>Convert to</SideTitle>
          <SegButtons value={fmt} onChange={setFmt} options={[{ value: 'image/png', label: 'PNG' }, { value: 'image/jpeg', label: 'JPG' }, { value: 'image/webp', label: 'WEBP' }]} />
          <ActionButton busy={busy} disabled={!items.length} onClick={async () => {
            setBusy(true);
            try {
              const outs: { name: string; data: Blob | Uint8Array }[] = [];
              for (const i of items) outs.push({ name: \`\${baseName(i.file.name)}.\${EXT[fmt]}\`, data: await processImage(i.file, { fmt, quality: 0.92 }) });
              await downloadZip(outs, 'converted_images.zip');
            } catch (e) { toast.error((e as Error).message); } finally { setBusy(false); }
          }}>Convert & download</ActionButton>
          <PrivacyNote />
        </>
      }
    />
  );
}

// Fill masked pixels by repeatedly averaging known neighbours (simple diffusion inpainting).
function inpaint(ctx: CanvasRenderingContext2D, mask: Uint8Array, w: number, h: number) {
  let minX = w, minY = h, maxX = -1, maxY = -1, remaining = 0;
  for (let y = 0; y < h; y++) {
    const row = y * w;
    for (let x = 0; x < w; x++) {
      if (mask[row + x]) {
        remaining++;
        if (x < minX) minX = x;
        if (x > maxX) maxX = x;
        if (y < minY) minY = y;
        if (y > maxY) maxY = y;
      }
    }
  }
  if (!remaining) return false;
  minX = Math.max(0, minX - 2);
  minY = Math.max(0, minY - 2);
  maxX = Math.min(w - 1, maxX + 2);
  maxY = Math.min(h - 1, maxY + 2);
  const bw = maxX - minX + 1, bh = maxY - minY + 1;
  const img = ctx.getImageData(minX, minY, bw, bh);
  const d = img.data;
  const m = new Uint8Array(bw * bh);
  for (let y = 0; y < bh; y++) {
    const srcOff = (minY + y) * w + minX;
    const dstOff = y * bw;
    for (let x = 0; x < bw; x++) m[dstOff + x] = mask[srcOff + x];
  }
  for (let pass = 0; pass < 400 && remaining > 0; pass++) {
    const fill: [number, number, number, number][] = [];
    for (let y = 0; y < bh; y++)
      for (let x = 0; x < bw; x++) {
        const i = y * bw + x;
        if (!m[i]) continue;
        let r = 0, g = 0, b = 0, n = 0;
        for (let dy = -1; dy <= 1; dy++)
          for (let dx = -1; dx <= 1; dx++) {
            const nx = x + dx, ny = y + dy;
            if (nx < 0 || ny < 0 || nx >= bw || ny >= bh) continue;
            const j = ny * bw + nx;
            if (m[j]) continue;
            r += d[j * 4]; g += d[j * 4 + 1]; b += d[j * 4 + 2]; n++;
          }
        if (n >= 2 || (n && pass > 40)) fill.push([i, r / n, g / n, b / n]);
      }
    for (const [i, r, g, b] of fill) { d[i * 4] = r; d[i * 4 + 1] = g; d[i * 4 + 2] = b; d[i * 4 + 3] = 255; m[i] = 0; }
    remaining -= fill.length;
    if (!fill.length) break;
  }
  ctx.putImageData(img, minX, minY);
  return true;
}

export function ImageWatermarkRemover() {
  const [file, setFile] = useState<File | null>(null);
  const [status, setStatus] = useState<'idle' | 'loading' | 'ready' | 'error'>('idle');
  const [errMsg, setErrMsg] = useState('');
  const [reloadTick, setReloadTick] = useState(0);
  const [loadedImg, setLoadedImg] = useState<HTMLImageElement | null>(null);
  const [dims, setDims] = useState<{ w: number; h: number } | null>(null);
  const [brush, setBrush] = useState(24);
  const [busy, setBusy] = useState(false);
  const [hasMask, setHasMask] = useState(false);
  const frameRef = useRef<HTMLDivElement>(null);
  const [availW, setAvailW] = useState<number>(() =>
    typeof window !== 'undefined' ? Math.max(220, window.innerWidth - 48) : 320,
  );
  const base = useRef<HTMLCanvasElement>(null);
  const maskC = useRef<HTMLCanvasElement>(null);
  const history = useRef<ImageData[]>([]);
  const drawing = useRef(false);
  const lastPt = useRef<[number, number] | null>(null);

  useEffect(() => {
    const el = frameRef.current;
    if (!el) return;
    const measure = () => {
      const style = window.getComputedStyle(el);
      const pad = parseFloat(style.paddingLeft || '0') + parseFloat(style.paddingRight || '0');
      const w = Math.floor(el.clientWidth - pad);
      if (w > 40) setAvailW(w);
    };
    measure();
    const ro = typeof ResizeObserver !== 'undefined' ? new ResizeObserver(measure) : null;
    ro?.observe(el);
    window.addEventListener('resize', measure);
    return () => {
      ro?.disconnect();
      window.removeEventListener('resize', measure);
    };
  }, [dims]);

  useEffect(() => {
    if (!file) {
      setStatus('idle');
      setLoadedImg(null);
      setDims(null);
      setHasMask(false);
      return;
    }
    let cancelled = false;
    setStatus('loading');
    setErrMsg('');
    setLoadedImg(null);
    setDims(null);
    setHasMask(false);
    fileToImage(file)
      .then((img) => {
        if (cancelled) return;
        const nw = img.naturalWidth || img.width;
        const nh = img.naturalHeight || img.height;
        if (!nw || !nh) throw new Error('Image dimensions are empty');
        const maxEdge = typeof window !== 'undefined' && window.innerWidth < 768 ? 1280 : 1600;
        const s = Math.min(1, maxEdge / Math.max(nw, nh));
        const w = Math.max(1, Math.round(nw * s));
        const h = Math.max(1, Math.round(nh * s));
        setDims({ w, h });
        setLoadedImg(img);
        setStatus('ready');
      })
      .catch((e) => {
        if (cancelled) return;
        const msg = (e as Error)?.message || 'Could not decode selected image';
        setErrMsg(msg);
        setStatus('error');
        toast.error(msg);
      });
    return () => { cancelled = true; };
  }, [file, reloadTick]);

  useEffect(() => {
    if (status !== 'ready' || !loadedImg || !dims || !base.current || !maskC.current) return;
    base.current.width = dims.w;
    base.current.height = dims.h;
    maskC.current.width = dims.w;
    maskC.current.height = dims.h;
    const bctx = base.current.getContext('2d')!;
    bctx.clearRect(0, 0, dims.w, dims.h);
    bctx.drawImage(loadedImg, 0, 0, dims.w, dims.h);
    maskC.current.getContext('2d')!.clearRect(0, 0, dims.w, dims.h);
    history.current = [];
    setHasMask(false);
  }, [status, loadedImg, dims]);

  const toCanvasPt = (e: React.PointerEvent): [number, number] | null => {
    const c = maskC.current;
    if (!c) return null;
    const r = c.getBoundingClientRect();
    if (!r.width || !r.height) return null;
    return [((e.clientX - r.left) / r.width) * c.width, ((e.clientY - r.top) / r.height) * c.height];
  };

  const paintStroke = (pt: [number, number], prev: [number, number] | null) => {
    const c = maskC.current;
    if (!c) return;
    const r = c.getBoundingClientRect();
    const ctx = c.getContext('2d')!;
    const strokeW = Math.max(2, (brush * c.width) / Math.max(1, r.width));
    ctx.strokeStyle = '#ef4444';
    ctx.fillStyle = '#ef4444';
    ctx.lineCap = 'round';
    ctx.lineJoin = 'round';
    ctx.lineWidth = strokeW;
    if (!prev) {
      ctx.beginPath();
      ctx.arc(pt[0], pt[1], strokeW / 2, 0, Math.PI * 2);
      ctx.fill();
    } else {
      ctx.beginPath();
      ctx.moveTo(prev[0], prev[1]);
      ctx.lineTo(pt[0], pt[1]);
      ctx.stroke();
    }
    setHasMask(true);
  };

  const clearMask = () => {
    if (!maskC.current) return;
    maskC.current.getContext('2d')!.clearRect(0, 0, maskC.current.width, maskC.current.height);
    setHasMask(false);
  };

  const erase = () => {
    if (!base.current || !maskC.current) return;
    setBusy(true);
    setTimeout(() => {
      try {
        const c = base.current!, mc = maskC.current!;
        const ctx = c.getContext('2d')!;
        const snap = ctx.getImageData(0, 0, c.width, c.height);
        const md = mc.getContext('2d')!.getImageData(0, 0, c.width, c.height).data;
        const mask = new Uint8Array(c.width * c.height);
        for (let i = 0; i < mask.length; i++) mask[i] = md[i * 4 + 3] > 0 ? 1 : 0;
        const changed = inpaint(ctx, mask, c.width, c.height);
        if (!changed) {
          toast.info('Paint over the watermark with your finger first');
        } else {
          history.current.push(snap);
          mc.getContext('2d')!.clearRect(0, 0, c.width, c.height);
          setHasMask(false);
        }
      } finally {
        setBusy(false);
      }
    }, 16);
  };

  return (
    <ToolLayout
      main={
        !file ? (
          <FileDrop accept="image/*" multiple={false} onFiles={(f) => setFile(f[0])} label="Tap to choose an image or drop here" />
        ) : status === 'loading' ? (
          <div className="space-y-3 rounded-xl border bg-card p-4">
            <div className="h-64 w-full animate-pulse rounded-lg bg-muted" />
            <div className="h-4 w-48 animate-pulse rounded bg-muted" />
          </div>
        ) : status === 'error' ? (
          <div className="space-y-3 rounded-xl border border-destructive/40 bg-destructive/5 p-5 text-sm">
            <p className="font-semibold text-destructive">Could not display image preview</p>
            <p className="text-muted-foreground">{errMsg || 'Please retry or pick another PNG/JPG photo.'}</p>
            <div className="flex flex-wrap gap-2">
              <Button size="sm" onClick={() => setReloadTick((n) => n + 1)}>Retry</Button>
              <Button size="sm" variant="outline" onClick={() => setFile(null)}>Choose another image</Button>
            </div>
          </div>
        ) : dims ? (() => {
          const maxH = typeof window !== 'undefined' ? Math.max(260, Math.round(window.innerHeight * 0.58)) : 460;
          const boxW = Math.max(120, Math.min(availW, dims.w, Math.round((maxH * dims.w) / dims.h)));
          const boxH = Math.max(80, Math.round((boxW * dims.h) / dims.w));
          return (
          <div ref={frameRef} className="w-full rounded-xl border bg-muted/30 p-2 sm:p-4">
            <div
              className="checker relative mx-auto overflow-hidden rounded-lg border shadow-sm"
              style={{ width: \`\${boxW}px\`, height: \`\${boxH}px\` }}
            >
              <canvas ref={base} className="block" style={{ width: \`\${boxW}px\`, height: \`\${boxH}px\` }} />
              <canvas
                ref={maskC}
                className="absolute inset-0 block cursor-crosshair touch-none opacity-55"
                style={{ width: \`\${boxW}px\`, height: \`\${boxH}px\` }}
                onPointerDown={(e) => {
                  drawing.current = true;
                  (e.target as HTMLElement).setPointerCapture(e.pointerId);
                  const pt = toCanvasPt(e);
                  if (pt) { paintStroke(pt, null); lastPt.current = pt; }
                }}
                onPointerMove={(e) => {
                  if (!drawing.current) return;
                  const pt = toCanvasPt(e);
                  if (pt) { paintStroke(pt, lastPt.current); lastPt.current = pt; }
                }}
                onPointerUp={() => { drawing.current = false; lastPt.current = null; }}
                onPointerCancel={() => { drawing.current = false; lastPt.current = null; }}
              />
            </div>
          </div>
          );
        })() : null
      }
      side={
        <>
          <SideTitle>Brush</SideTitle>
          <p className="mb-3 text-sm text-muted-foreground">Paint over the watermark, then press Erase. Repeat for leftover marks.</p>
          <Field label={\`Brush size \${brush}px\`}><Slider value={[brush]} min={6} max={80} onValueChange={(v) => setBrush(v[0])} /></Field>
          <div className="mt-4 grid grid-cols-2 gap-2">
            <Button disabled={status !== 'ready' || busy || !hasMask} onClick={erase}>{busy ? 'Erasing…' : 'Erase marked'}</Button>
            <Button variant="outline" disabled={status !== 'ready'} onClick={() => {
              const h = history.current.pop();
              if (h && base.current) base.current.getContext('2d')!.putImageData(h, 0, 0);
              clearMask();
            }}><Undo2 className="mr-1 h-4 w-4" />Undo</Button>
          </div>
          {file && (
            <div className="mt-3 flex items-center gap-4">
              <button className="text-sm text-primary hover:underline" onClick={() => setFile(null)}>Change image</button>
              {hasMask && <button className="text-sm text-muted-foreground hover:text-foreground hover:underline" onClick={clearMask}>Clear brush</button>}
            </div>
          )}
          <ActionButton disabled={status !== 'ready' || busy} onClick={async () => {
            if (!base.current || !file) return;
            download(await canvasToBlob(base.current, 'image/png'), \`\${baseName(file.name)}_clean.png\`);
          }}>Download</ActionButton>
          <p className="mt-2 text-xs text-muted-foreground">For use on your own images.</p>
          <PrivacyNote />
        </>
      }
    />
  );
}

export function BackgroundRemover() {
  const [file, setFile] = useState<File | null>(null);
  const [origUrl, setOrigUrl] = useState<string | null>(null);
  const [tol, setTol] = useState(40);
  const [out, setOut] = useState<string | null>(null);
  const [bg, setBg] = useState<'transparent' | string>('transparent');
  const [busy, setBusy] = useState(false);
  const [errMsg, setErrMsg] = useState('');
  const [reloadTick, setReloadTick] = useState(0);

  useEffect(() => {
    if (!file) { setOrigUrl(null); setErrMsg(''); return; }
    let cancelled = false;
    setOrigUrl(null);
    fileToPreviewUrl(file, 900)
      .then((u) => { if (!cancelled) setOrigUrl(u); })
      .catch(() => {
        if (!cancelled) {
          setErrMsg('Could not read original image');
          toast.error('Could not read original image');
        }
      });
    return () => { cancelled = true; };
  }, [file, reloadTick]);

  const process = async () => {
    if (!file) return;
    setBusy(true);
    setErrMsg('');
    try {
      const img = await fileToImage(file);
      const maxEdge = typeof window !== 'undefined' && window.innerWidth < 768 ? 800 : 1600;
      const s = Math.min(1, maxEdge / Math.max(img.naturalWidth, img.naturalHeight));
      const c = document.createElement('canvas');
      c.width = Math.max(1, Math.round(img.naturalWidth * s));
      c.height = Math.max(1, Math.round(img.naturalHeight * s));
      const ctx = c.getContext('2d')!;
      ctx.drawImage(img, 0, 0, c.width, c.height);
      const { width: w, height: h } = c;
      const data = ctx.getImageData(0, 0, w, h);
      const d = data.data;
      const nPx = w * h;
      const seen = new Uint8Array(nPx);
      const seeded = new Uint8Array(nPx);
      const seedRgb = new Uint8Array(nPx * 3);
      const stack = new Int32Array(nPx);
      let top = 0;
      const pushSeed = (idx: number, sr: number, sg: number, sb: number) => {
        if (seen[idx] || seeded[idx]) return;
        seeded[idx] = 1;
        seedRgb[idx * 3] = sr;
        seedRgb[idx * 3 + 1] = sg;
        seedRgb[idx * 3 + 2] = sb;
        stack[top++] = idx;
      };
      for (let x = 0; x < w; x++) {
        const btm = (h - 1) * w + x;
        pushSeed(x, d[x * 4], d[x * 4 + 1], d[x * 4 + 2]);
        pushSeed(btm, d[btm * 4], d[btm * 4 + 1], d[btm * 4 + 2]);
      }
      for (let y = 0; y < h; y++) {
        const lft = y * w;
        const rgt = y * w + w - 1;
        pushSeed(lft, d[lft * 4], d[lft * 4 + 1], d[lft * 4 + 2]);
        pushSeed(rgt, d[rgt * 4], d[rgt * 4 + 1], d[rgt * 4 + 2]);
      }
      const t2 = tol * tol * 3;
      while (top > 0) {
        const i = stack[--top];
        if (seen[i]) continue;
        seen[i] = 1;
        const dr = d[i * 4] - seedRgb[i * 3];
        const dg = d[i * 4 + 1] - seedRgb[i * 3 + 1];
        const db = d[i * 4 + 2] - seedRgb[i * 3 + 2];
        if (dr * dr + dg * dg + db * db > t2) continue;
        d[i * 4 + 3] = 0;
        const sr = seedRgb[i * 3], sg = seedRgb[i * 3 + 1], sb = seedRgb[i * 3 + 2];
        const x = i % w, y = (i / w) | 0;
        if (x > 0) pushSeed(i - 1, sr, sg, sb);
        if (x < w - 1) pushSeed(i + 1, sr, sg, sb);
        if (y > 0) pushSeed(i - w, sr, sg, sb);
        if (y < h - 1) pushSeed(i + w, sr, sg, sb);
      }
      // soften the edge
      for (let i = 0; i < nPx; i++) {
        if (d[i * 4 + 3] === 0) continue;
        const x = i % w, y = (i / w) | 0;
        let clear = 0;
        if (x > 0 && d[(i - 1) * 4 + 3] === 0) clear++;
        if (x < w - 1 && d[(i + 1) * 4 + 3] === 0) clear++;
        if (y > 0 && d[(i - w) * 4 + 3] === 0) clear++;
        if (y < h - 1 && d[(i + w) * 4 + 3] === 0) clear++;
        if (clear) d[i * 4 + 3] = 255 - clear * 50;
      }
      ctx.putImageData(data, 0, 0);
      if (bg !== 'transparent') {
        const c2 = document.createElement('canvas'); c2.width = w; c2.height = h;
        const x2 = c2.getContext('2d')!; x2.fillStyle = bg; x2.fillRect(0, 0, w, h); x2.drawImage(c, 0, 0);
        return setOut(c2.toDataURL('image/png'));
      }
      setOut(c.toDataURL('image/png'));
    } catch {
      setErrMsg('Could not process this image');
      toast.error('Could not process this image');
    } finally {
      setBusy(false);
    }
  };
  useEffect(() => { process(); /* eslint-disable-next-line react-hooks/exhaustive-deps */ }, [file, tol, bg, reloadTick]);
  return (
    <ToolLayout
      main={!file ? <FileDrop accept="image/*" multiple={false} onFiles={(f) => setFile(f[0])} /> : errMsg && !origUrl && !out ? (
        <div className="space-y-3 rounded-xl border border-destructive/40 bg-destructive/5 p-5 text-sm">
          <p className="font-semibold text-destructive">Could not display image preview</p>
          <p className="text-muted-foreground">{errMsg}</p>
          <div className="flex flex-wrap gap-2">
            <Button size="sm" onClick={() => setReloadTick((n) => n + 1)}>Retry</Button>
            <Button size="sm" variant="outline" onClick={() => { setFile(null); setOut(null); setErrMsg(''); }}>Choose another image</Button>
          </div>
        </div>
      ) : (
        <div className="grid gap-3 sm:grid-cols-2">
          {origUrl ? <img src={origUrl} alt="Original" className="block max-h-80 w-full h-auto rounded-xl border object-contain" /> : <div className="h-52 w-full animate-pulse rounded-xl bg-muted" />}
          {out ? <img src={out} alt="Result" className="checker block max-h-80 w-full h-auto rounded-xl border object-contain" /> : busy ? <div className="h-52 w-full animate-pulse rounded-xl bg-muted" /> : null}
        </div>
      )}
      side={
        <>
          <SideTitle>Background</SideTitle>
          <p className="mb-3 text-sm text-muted-foreground">Works best on photos with a plain or evenly lit background, like a wall or sheet of paper.</p>
          <Field label={\`Tolerance \${tol}\`}><Slider value={[tol]} min={5} max={120} onValueChange={(v) => setTol(v[0])} /></Field>
          <Field label="Replace with">
            <div className="flex gap-2">
              {['transparent', '#ffffff', '#dbeafe', '#fee2e2'].map((c) => (
                <button key={c} onClick={() => setBg(c)} className={\`h-8 w-8 rounded-md border-2 \${c === 'transparent' ? 'checker' : ''} \${bg === c ? 'border-primary' : ''}\`} style={c !== 'transparent' ? { background: c } : {}} aria-label={c} />
              ))}
            </div>
          </Field>
          {file && <button className="mt-3 text-sm text-primary hover:underline" onClick={() => { setFile(null); setOut(null); }}>Change image</button>}
          <ActionButton disabled={!out} onClick={() => out && download(new Blob([dataUrlBytes(out)], { type: 'image/png' }), \`\${baseName(file!.name)}_nobg.png\`)}>Download PNG</ActionButton>
          <PrivacyNote />
        </>
      }
    />
  );
}

export function QrCodeGenerator() {
  const [type, setType] = useState<'url' | 'text' | 'wifi'>('url');
  const [text, setText] = useState('https://');
  const [ssid, setSsid] = useState('');
  const [pass, setPass] = useState('');
  const [fg, setFg] = useState('#0f172a');
  const [size, setSize] = useState(512);
  const [url, setUrl] = useState('');
  const value = type === 'wifi' ? \`WIFI:T:WPA;S:\${ssid};P:\${pass};;\` : text;
  useEffect(() => {
    if (!value.trim()) return setUrl('');
    QRCode.toDataURL(value, { width: size, margin: 2, color: { dark: fg, light: '#ffffff' }, errorCorrectionLevel: 'M' }).then(setUrl).catch(() => setUrl(''));
  }, [value, fg, size]);
  return (
    <ToolLayout
      main={
        <Card className="space-y-4">
          <SegButtons value={type} onChange={setType} options={[{ value: 'url', label: 'Link' }, { value: 'text', label: 'Text' }, { value: 'wifi', label: 'Wi-Fi' }]} />
          {type === 'wifi' ? (
            <div className="grid gap-3 sm:grid-cols-2">
              <Field label="Network name"><Input value={ssid} onChange={(e) => setSsid(e.target.value)} /></Field>
              <Field label="Password"><Input value={pass} onChange={(e) => setPass(e.target.value)} /></Field>
            </div>
          ) : type === 'url' ? <Input value={text} onChange={(e) => setText(e.target.value)} /> : <Textarea value={text} onChange={(e) => setText(e.target.value)} />}
          <div className="grid gap-3 sm:grid-cols-2">
            <Field label="Color"><Input type="color" value={fg} onChange={(e) => setFg(e.target.value)} className="h-10 p-1" /></Field>
            <Field label="Size">
              <Select value={String(size)} onValueChange={(v) => setSize(Number(v))}>
                <SelectTrigger><SelectValue /></SelectTrigger>
                <SelectContent>{[256, 512, 1024].map((s) => <SelectItem key={s} value={String(s)}>{s} px</SelectItem>)}</SelectContent>
              </Select>
            </Field>
          </div>
        </Card>
      }
      side={
        <>
          <SideTitle>Preview</SideTitle>
          {url ? <img src={url} alt="QR code" className="mx-auto w-full max-w-[260px] rounded-lg border" /> : <p className="text-sm text-muted-foreground">Enter something to encode.</p>}
          <ActionButton disabled={!url} onClick={() => url && download(new Blob([dataUrlBytes(url)], { type: 'image/png' }), 'qr-code.png')}><Download className="mr-1 h-4 w-4" />Download PNG</ActionButton>
        </>
      }
    />
  );
}

const PHOTO_SIZES = {
  'in-passport': { label: 'India passport/visa (35×45 mm)', w: 35, h: 45 },
  'us-passport': { label: 'US passport (2×2 in)', w: 51, h: 51 },
  'uk-passport': { label: 'UK/EU passport (35×45 mm)', w: 35, h: 45 },
  'stamp': { label: 'Stamp size (20×25 mm)', w: 20, h: 25 },
  'exam': { label: 'Exam form (3.5×4.5 cm, 300 DPI)', w: 35, h: 45 },
} as const;

export function PassportPhoto() {
  const [file, setFile] = useState<File | null>(null);
  const [img, setImg] = useState<HTMLImageElement | null>(null);
  const [loadingImg, setLoadingImg] = useState(false);
  const [kind, setKind] = useState<keyof typeof PHOTO_SIZES>('in-passport');
  const [zoom, setZoom] = useState(1);
  const [off, setOff] = useState({ x: 0, y: 0 });
  const [bg, setBg] = useState('#ffffff');
  const [copies, setCopies] = useState('8');
  const prev = useRef<HTMLCanvasElement>(null);
  const drag = useRef<{ x: number; y: number } | null>(null);
  const sz = PHOTO_SIZES[kind];
  const DPI = 300;
  const pw = Math.round((sz.w / 25.4) * DPI), ph = Math.round((sz.h / 25.4) * DPI);
  const previewW = 256;
  const previewH = Math.round((previewW * ph) / pw);

  useEffect(() => {
    if (!file) { setImg(null); setLoadingImg(false); return; }
    let cancelled = false;
    setImg(null);
    setLoadingImg(true);
    fileToImage(file)
      .then((loaded) => { if (!cancelled) setImg(loaded); })
      .catch(() => { if (!cancelled) { toast.error('Could not open photo'); setFile(null); } })
      .finally(() => { if (!cancelled) setLoadingImg(false); });
    return () => { cancelled = true; };
  }, [file]);
  const drawTo = (c: HTMLCanvasElement) => {
    if (!img) return;
    c.width = pw; c.height = ph;
    const ctx = c.getContext('2d')!;
    ctx.fillStyle = bg; ctx.fillRect(0, 0, pw, ph);
    const s = Math.max(pw / img.naturalWidth, ph / img.naturalHeight) * zoom;
    const w = img.naturalWidth * s, h = img.naturalHeight * s;
    ctx.drawImage(img, (pw - w) / 2 + off.x * pw, (ph - h) / 2 + off.y * ph, w, h);
    ctx.strokeStyle = '#bbb'; ctx.lineWidth = 2; ctx.strokeRect(0, 0, pw, ph);
  };
  useEffect(() => { if (prev.current) drawTo(prev.current); /* eslint-disable-next-line react-hooks/exhaustive-deps */ }, [img, kind, zoom, off, bg, pw, ph]);

  const single = async () => { const c = document.createElement('canvas'); drawTo(c); download(await canvasToBlob(c, 'image/jpeg', 0.95), 'passport_photo.jpg'); };
  const sheet = async () => {
    const one = document.createElement('canvas'); drawTo(one);
    const W = 6 * DPI, H = 4 * DPI, gap = 30;
    const cols = Math.floor((W - gap) / (pw + gap)), rows = Math.floor((H - gap) / (ph + gap));
    const n = Math.min(Number(copies) || 1, cols * rows);
    const c = document.createElement('canvas'); c.width = W; c.height = H;
    const ctx = c.getContext('2d')!; ctx.fillStyle = '#fff'; ctx.fillRect(0, 0, W, H);
    for (let k = 0; k < n; k++) ctx.drawImage(one, gap + (k % cols) * (pw + gap), gap + Math.floor(k / cols) * (ph + gap));
    download(await canvasToBlob(c, 'image/jpeg', 0.95), 'passport_sheet_4x6.jpg');
  };
  return (
    <ToolLayout
      main={!file ? <FileDrop accept="image/*" multiple={false} onFiles={(f) => setFile(f[0])} label="Drop a front-facing photo" /> : loadingImg ? (
        <div className="space-y-3 rounded-xl border bg-card p-4">
          <div className="mx-auto h-72 w-56 animate-pulse rounded-lg bg-muted" />
          <div className="mx-auto h-4 w-48 animate-pulse rounded bg-muted" />
        </div>
      ) : (
        <Card className="flex flex-col items-center gap-3">
          <canvas ref={prev} style={{ width: \`\${previewW}px\`, height: \`\${previewH}px\` }} className="block cursor-move touch-none rounded shadow-md"
            onPointerDown={(e) => { drag.current = { x: e.clientX, y: e.clientY }; (e.target as HTMLElement).setPointerCapture(e.pointerId); }}
            onPointerMove={(e) => { if (!drag.current) return; const r = (e.target as HTMLElement).getBoundingClientRect(); setOff((o) => ({ x: o.x + (e.clientX - drag.current!.x) / r.width, y: o.y + (e.clientY - drag.current!.y) / r.height })); drag.current = { x: e.clientX, y: e.clientY }; }}
            onPointerUp={() => (drag.current = null)}
            onPointerCancel={() => (drag.current = null)} />
          <p className="text-xs text-muted-foreground">Drag to position. Keep the face centred, about 70% of the height.</p>
          <button className="text-sm text-primary hover:underline" onClick={() => { setFile(null); setImg(null); }}>Change photo</button>
        </Card>
      )}
      side={
        <>
          <SideTitle>Photo size</SideTitle>
          <div className="space-y-4">
            <Select value={kind} onValueChange={(v) => setKind(v as keyof typeof PHOTO_SIZES)}>
              <SelectTrigger><SelectValue /></SelectTrigger>
              <SelectContent>{Object.entries(PHOTO_SIZES).map(([k, v]) => <SelectItem key={k} value={k}>{v.label}</SelectItem>)}</SelectContent>
            </Select>
            <Field label={\`Zoom \${zoom.toFixed(2)}×\`}><Slider value={[zoom]} min={1} max={3} step={0.02} onValueChange={(v) => setZoom(v[0])} /></Field>
            <Field label="Background fill"><Input type="color" value={bg} onChange={(e) => setBg(e.target.value)} className="h-10 p-1" /></Field>
            <Field label="Copies on 4×6 sheet"><Input type="number" value={copies} onChange={(e) => setCopies(e.target.value)} /></Field>
          </div>
          <ActionButton disabled={!img} onClick={sheet}>Download print sheet</ActionButton>
          <Button variant="outline" className="mt-2 w-full" disabled={!img} onClick={single}>Download single photo</Button>
          <PrivacyNote />
        </>
      }
    />
  );
}
`;export{e as default};