var e=`import { useEffect, useMemo, useState, type ReactNode } from 'react';
import { toast } from 'sonner';
import { Copy, RefreshCw, Send } from 'lucide-react';
import { Button } from '@project/components/ui/button';
import { Input } from '@project/components/ui/input';
import { Textarea } from '@project/components/ui/textarea';
import { Slider } from '@project/components/ui/slider';
import { Label } from '@project/components/ui/label';
import { Card, Field, SegButtons } from '../components/kit';
import { download } from '../lib/files';

export const copy = (t: string) => { navigator.clipboard.writeText(t); toast.success('Copied'); };

export function Out({ value, label, mono = true, rows }: { value: string; label?: string; mono?: boolean; rows?: number }) {
  return (
    <div className="space-y-1.5">
      <div className="flex items-center justify-between">
        {label && <Label className="text-sm">{label}</Label>}
        <Button size="sm" variant="ghost" className="ml-auto h-7" disabled={!value} onClick={() => copy(value)}><Copy className="mr-1 h-3.5 w-3.5" />Copy</Button>
      </div>
      <Textarea readOnly value={value} rows={rows ?? 8} className={mono ? 'font-mono text-xs' : ''} />
    </div>
  );
}

export function Row({ k, v }: { k: ReactNode; v: string }) {
  return (
    <div className="flex items-center justify-between gap-3 border-b py-2 last:border-0">
      <span className="text-sm text-muted-foreground">{k}</span>
      <button className="truncate text-right font-mono text-sm hover:text-primary" title="Copy" onClick={() => copy(v)}>{v}</button>
    </div>
  );
}

function TwoWay({ enc, dec, sample }: { enc: (s: string) => string; dec: (s: string) => string; sample: string }) {
  const [mode, setMode] = useState<'enc' | 'dec'>('enc');
  const [input, setInput] = useState(sample);
  const out = useMemo(() => { try { return (mode === 'enc' ? enc : dec)(input); } catch (e) { return 'Error: ' + (e as Error).message; } }, [input, mode, enc, dec]);
  return (
    <div className="space-y-3">
      <div className="w-full sm:w-64"><SegButtons value={mode} onChange={setMode} options={[{ value: 'enc', label: 'Encode' }, { value: 'dec', label: 'Decode' }]} /></div>
      <div className="grid gap-3 md:grid-cols-2">
        <Textarea value={input} onChange={(e) => setInput(e.target.value)} rows={12} className="font-mono text-xs" />
        <Out value={out} rows={12} />
      </div>
    </div>
  );
}

const b64e = (s: string) => btoa(String.fromCharCode(...new TextEncoder().encode(s)));
const b64d = (s: string) => new TextDecoder().decode(Uint8Array.from(atob(s.trim()), (c) => c.charCodeAt(0)));
export const Base64Tool = () => <TwoWay enc={b64e} dec={b64d} sample="Hello StudentKit!" />;
export const UrlEncoder = () => <TwoWay enc={encodeURIComponent} dec={decodeURIComponent} sample="https://example.com/?q=data structures & algo" />;

export function JwtDecoder() {
  const [t, setT] = useState('eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IlByaXlhIiwiaWF0IjoxNzAwMDAwMDAwfQ.sig');
  const parts = useMemo(() => {
    const p = t.trim().split('.');
    const dec = (s?: string) => { try { return JSON.stringify(JSON.parse(b64d((s ?? '').replace(/-/g, '+').replace(/_/g, '/'))), null, 2); } catch { return 'Invalid segment'; } };
    return { h: dec(p[0]), p: dec(p[1]) };
  }, [t]);
  const exp = useMemo(() => { try { const j = JSON.parse(parts.p); return j.exp ? new Date(j.exp * 1000).toLocaleString() : 'No expiry'; } catch { return ''; } }, [parts]);
  return (
    <div className="space-y-3">
      <Textarea value={t} onChange={(e) => setT(e.target.value)} rows={4} className="font-mono text-xs" placeholder="Paste a JWT" />
      <p className="text-sm text-muted-foreground">Expires: {exp}. Decoding happens locally; the signature is not verified.</p>
      <div className="grid gap-3 md:grid-cols-2"><Out label="Header" value={parts.h} /><Out label="Payload" value={parts.p} /></div>
    </div>
  );
}

export function HashGenerator() {
  const [text, setText] = useState('password123');
  const [hashes, setHashes] = useState<Record<string, string>>({});
  useEffect(() => {
    const data = new TextEncoder().encode(text);
    Promise.all(['SHA-1', 'SHA-256', 'SHA-384', 'SHA-512'].map(async (a) => [a, [...new Uint8Array(await crypto.subtle.digest(a, data))].map((b) => b.toString(16).padStart(2, '0')).join('')] as const))
      .then((r) => setHashes(Object.fromEntries(r)));
  }, [text]);
  return (
    <div className="space-y-3">
      <Textarea value={text} onChange={(e) => setText(e.target.value)} rows={4} />
      <Card>{Object.entries(hashes).map(([k, v]) => <Row key={k} k={k} v={v} />)}</Card>
    </div>
  );
}

export function UuidGenerator() {
  const [n, setN] = useState(5);
  const [ids, setIds] = useState<string[]>([]);
  const gen = () => setIds(Array.from({ length: n }, () => crypto.randomUUID()));
  useEffect(gen, [n]);
  return (
    <div className="space-y-3">
      <div className="flex items-center gap-3"><Label>Count: {n}</Label><Slider className="w-56" min={1} max={100} value={[n]} onValueChange={([v]) => setN(v)} /><Button size="sm" variant="outline" onClick={gen}><RefreshCw className="mr-1 h-4 w-4" />New</Button></div>
      <Out value={ids.join('\\n')} rows={12} />
    </div>
  );
}

export function TimestampConverter() {
  const [ts, setTs] = useState(String(Math.floor(Date.now() / 1000)));
  const [iso, setIso] = useState(new Date().toISOString().slice(0, 16));
  const n = Number(ts), d = new Date(n > 1e11 ? n : n * 1000);
  const back = new Date(iso);
  return (
    <div className="grid gap-4 md:grid-cols-2">
      <Card><Field label="Unix timestamp (s or ms)"><Input value={ts} onChange={(e) => setTs(e.target.value)} className="font-mono" /></Field>
        <div className="mt-3">{isNaN(d.getTime()) ? <p className="text-sm text-destructive">Invalid</p> : <>
          <Row k="Local" v={d.toLocaleString()} /><Row k="UTC" v={d.toUTCString()} /><Row k="ISO 8601" v={d.toISOString()} /></>}</div>
        <Button size="sm" variant="outline" className="mt-3" onClick={() => setTs(String(Math.floor(Date.now() / 1000)))}>Now</Button></Card>
      <Card><Field label="Date & time"><Input type="datetime-local" value={iso} onChange={(e) => setIso(e.target.value)} /></Field>
        <div className="mt-3">{!isNaN(back.getTime()) && <><Row k="Seconds" v={String(Math.floor(back.getTime() / 1000))} /><Row k="Milliseconds" v={String(back.getTime())} /></>}</div></Card>
    </div>
  );
}

const PREFIX: Record<string, string> = { '2': '0b', '8': '0o', '10': '', '16': '0x' };
export function BaseConverter() {
  const [v, setV] = useState('255');
  const [base, setBase] = useState<'2' | '8' | '10' | '16'>('10');
  let n: bigint | null = null;
  try { n = BigInt(PREFIX[base] + (v.trim() || '0')); } catch { n = null; }
  return (
    <div className="space-y-3">
      <div className="w-full sm:w-80"><SegButtons value={base} onChange={setBase} options={[{ value: '2', label: 'Bin' }, { value: '8', label: 'Oct' }, { value: '10', label: 'Dec' }, { value: '16', label: 'Hex' }]} /></div>
      <Input value={v} onChange={(e) => setV(e.target.value)} className="font-mono" />
      <Card>{n === null ? <p className="text-sm text-destructive">Not a valid base-{base} number</p> : <>
        <Row k="Binary" v={n.toString(2)} /><Row k="Octal" v={n.toString(8)} /><Row k="Decimal" v={n.toString(10)} /><Row k="Hexadecimal" v={n.toString(16).toUpperCase()} /></>}</Card>
    </div>
  );
}

function hexToRgb(h: string) { const m = h.replace('#', ''); const f = m.length === 3 ? m.split('').map((c) => c + c).join('') : m; const n = parseInt(f, 16); return [(n >> 16) & 255, (n >> 8) & 255, n & 255]; }
function rgbToHsl(r: number, g: number, b: number) {
  r /= 255; g /= 255; b /= 255;
  const mx = Math.max(r, g, b), mn = Math.min(r, g, b), l = (mx + mn) / 2; let h = 0, s = 0;
  if (mx !== mn) { const d = mx - mn; s = l > 0.5 ? d / (2 - mx - mn) : d / (mx + mn); h = mx === r ? (g - b) / d + (g < b ? 6 : 0) : mx === g ? (b - r) / d + 2 : (r - g) / d + 4; h *= 60; }
  return [Math.round(h), Math.round(s * 100), Math.round(l * 100)];
}
export function ColorConverter() {
  const [hex, setHex] = useState('#0ea5e9');
  const ok = /^#?([0-9a-f]{3}|[0-9a-f]{6})$/i.test(hex);
  const [r, g, b] = ok ? hexToRgb(hex) : [0, 0, 0];
  const [h, s, l] = rgbToHsl(r, g, b);
  const shades = [90, 75, 60, 45, 30, 15].map((L) => 'hsl(' + h + ' ' + s + '% ' + L + '%)');
  return (
    <div className="grid gap-4 md:grid-cols-2">
      <Card><div className="flex gap-2"><input type="color" value={ok ? (hex.startsWith('#') ? hex : '#' + hex) : '#000000'} onChange={(e) => setHex(e.target.value)} className="h-10 w-14 rounded border" /><Input value={hex} onChange={(e) => setHex(e.target.value)} className="font-mono" /></div>
        <div className="mt-3"><Row k="HEX" v={hex.toUpperCase()} /><Row k="RGB" v={'rgb(' + r + ', ' + g + ', ' + b + ')'} /><Row k="HSL" v={'hsl(' + h + ', ' + s + '%, ' + l + '%)'} /><Row k="Tailwind var" v={h + ' ' + s + '% ' + l + '%'} /></div></Card>
      <Card><p className="mb-2 text-sm font-semibold">Shades (click to copy)</p><div className="grid grid-cols-3 gap-2 sm:grid-cols-6">{shades.map((c) => <button key={c} onClick={() => copy(c)} className="aspect-square rounded-md border" style={{ background: c }} />)}</div></Card>
    </div>
  );
}

export function GradientGenerator() {
  const [a, setA] = useState('#06b6d4'), [b, setB] = useState('#a3e635'), [angle, setAngle] = useState(135);
  const grad = 'linear-gradient(' + angle + 'deg, ' + a + ', ' + b + ')';
  return (
    <div className="grid gap-4 md:grid-cols-2">
      <div className="h-72 rounded-xl border" style={{ background: grad }} />
      <Card className="space-y-3"><div className="flex gap-3"><input type="color" value={a} onChange={(e) => setA(e.target.value)} className="h-10 w-full rounded" /><input type="color" value={b} onChange={(e) => setB(e.target.value)} className="h-10 w-full rounded" /></div>
        <Label>Angle {angle}°</Label><Slider min={0} max={360} value={[angle]} onValueChange={([v]) => setAngle(v)} /><Out value={'background: ' + grad + ';'} rows={3} /></Card>
    </div>
  );
}

function S({ l, v, set, min, max }: { l: string; v: number; set: (n: number) => void; min: number; max: number }) {
  return <div><Label className="text-xs">{l}: {v}</Label><Slider min={min} max={max} value={[v]} onValueChange={([n]) => set(n)} /></div>;
}
export function BoxShadowGenerator() {
  const [x, setX] = useState(0), [y, setY] = useState(12), [blur, setBlur] = useState(32), [spread, setSpread] = useState(-8), [alpha, setAlpha] = useState(25);
  const val = x + 'px ' + y + 'px ' + blur + 'px ' + spread + 'px rgba(0,0,0,' + alpha / 100 + ')';
  return (
    <div className="grid gap-4 md:grid-cols-2">
      <div className="flex h-72 items-center justify-center rounded-xl bg-muted"><div className="h-32 w-48 rounded-xl bg-card" style={{ boxShadow: val }} /></div>
      <Card className="space-y-3"><S l="X" v={x} set={setX} min={-50} max={50} /><S l="Y" v={y} set={setY} min={-50} max={50} /><S l="Blur" v={blur} set={setBlur} min={0} max={100} /><S l="Spread" v={spread} set={setSpread} min={-50} max={50} /><S l="Opacity %" v={alpha} set={setAlpha} min={0} max={100} /><Out value={'box-shadow: ' + val + ';'} rows={2} /></Card>
    </div>
  );
}

export function CssUnitConverter() {
  const [px, setPx] = useState(24), [root, setRoot] = useState(16), [vw, setVw] = useState(1440);
  return (
    <Card className="max-w-xl space-y-3">
      <div className="grid grid-cols-1 gap-3 sm:grid-cols-3"><Field label="Pixels"><Input type="number" value={px} onChange={(e) => setPx(+e.target.value)} /></Field><Field label="Root font px"><Input type="number" value={root} onChange={(e) => setRoot(+e.target.value)} /></Field><Field label="Viewport px"><Input type="number" value={vw} onChange={(e) => setVw(+e.target.value)} /></Field></div>
      <Row k="rem / em" v={+(px / root).toFixed(4) + 'rem'} /><Row k="vw" v={+((px / vw) * 100).toFixed(4) + 'vw'} /><Row k="pt" v={+(px * 0.75).toFixed(3) + 'pt'} /><Row k="Tailwind spacing" v={String(+(px / 4).toFixed(2))} />
    </Card>
  );
}

const SQL_KW = ['SELECT', 'FROM', 'WHERE', 'LEFT JOIN', 'RIGHT JOIN', 'INNER JOIN', 'GROUP BY', 'ORDER BY', 'HAVING', 'LIMIT', 'INSERT INTO', 'VALUES', 'UPDATE', 'SET', 'DELETE FROM', 'AND', 'OR', 'ON', 'UNION'];
function formatSql(q: string) {
  let s = q.replace(/\\s+/g, ' ').trim();
  for (const k of SQL_KW) s = s.replace(new RegExp('\\\\b' + k.split(' ').join('\\\\s+') + '\\\\b', 'gi'), '\\n' + k);
  return s.split('\\n').map((l) => l.trim()).filter(Boolean)
    .map((l) => (/^(AND|OR|ON)\\b/.test(l) ? '  ' + l : l.replace(/,\\s*/g, ',\\n  '))).join('\\n');
}
export function SqlFormatter() {
  const [q, setQ] = useState('select id, name, marks from students s left join results r on s.id = r.sid where marks > 80 and year = 3 order by marks desc limit 10');
  const out = useMemo(() => formatSql(q), [q]);
  return <div className="grid gap-3 md:grid-cols-2"><Textarea value={q} onChange={(e) => setQ(e.target.value)} rows={14} className="font-mono text-xs" /><Out value={out} rows={14} /></div>;
}

function parseCsv(t: string) {
  const rows: string[][] = []; let row: string[] = [], cell = '', q = false;
  for (let i = 0; i < t.length; i++) {
    const c = t[i];
    if (q) { if (c === '"' && t[i + 1] === '"') { cell += '"'; i++; } else if (c === '"') q = false; else cell += c; }
    else if (c === '"') q = true; else if (c === ',') { row.push(cell); cell = ''; } else if (c === '\\n' || c === '\\r') { if (c === '\\r' && t[i + 1] === '\\n') i++; row.push(cell); rows.push(row); row = []; cell = ''; } else cell += c;
  }
  if (cell || row.length) { row.push(cell); rows.push(row); }
  return rows;
}
const csvEsc = (v: unknown) => { const s = v == null ? '' : typeof v === 'object' ? JSON.stringify(v) : String(v); return /[",\\n]/.test(s) ? '"' + s.replace(/"/g, '""') + '"' : s; };
export function CsvJson() {
  const [mode, setMode] = useState<'c2j' | 'j2c'>('c2j');
  const [input, setInput] = useState('name,roll,marks\\nPriya,21,92\\nRaj,22,85');
  const out = useMemo(() => {
    try {
      if (mode === 'c2j') { const [h, ...r] = parseCsv(input.trim()); return JSON.stringify(r.map((x) => Object.fromEntries(h.map((k, i) => [k, isNaN(+x[i]) || x[i] === '' ? x[i] : +x[i]]))), null, 2); }
      const arr = JSON.parse(input) as Record<string, unknown>[]; const keys = [...new Set(arr.flatMap(Object.keys))];
      return [keys.join(','), ...arr.map((o) => keys.map((k) => csvEsc(o[k])).join(','))].join('\\n');
    } catch (e) { return 'Error: ' + (e as Error).message; }
  }, [input, mode]);
  return (
    <div className="space-y-3">
      <div className="flex flex-wrap items-center gap-3"><div className="w-full sm:w-64"><SegButtons value={mode} onChange={setMode} options={[{ value: 'c2j', label: 'CSV → JSON' }, { value: 'j2c', label: 'JSON → CSV' }]} /></div>
        <Button size="sm" variant="outline" onClick={() => download(out, mode === 'c2j' ? 'data.json' : 'data.csv')}>Download</Button></div>
      <div className="grid gap-3 md:grid-cols-2"><Textarea value={input} onChange={(e) => setInput(e.target.value)} rows={14} className="font-mono text-xs" /><Out value={out} rows={14} /></div>
    </div>
  );
}

function toTs(v: unknown, name: string, out: string[]): string {
  if (Array.isArray(v)) return v.length ? toTs(v[0], name.replace(/s$/, ''), out) + '[]' : 'unknown[]';
  if (v === null) return 'null';
  if (typeof v === 'object') {
    const n = name.charAt(0).toUpperCase() + name.slice(1);
    const body = Object.entries(v as object).map(([k, x]) => '  ' + (/^[a-z_$][\\w$]*$/i.test(k) ? k : JSON.stringify(k)) + ': ' + toTs(x, k, out) + ';').join('\\n');
    out.push('export interface ' + n + ' {\\n' + body + '\\n}'); return n;
  }
  return typeof v;
}
export function JsonToTs() {
  const [input, setInput] = useState('{"id":1,"name":"Priya","subjects":[{"code":"CS301","credits":4}],"active":true}');
  const out = useMemo(() => { try { const o: string[] = []; toTs(JSON.parse(input), 'Root', o); return o.join('\\n\\n'); } catch (e) { return 'Error: ' + (e as Error).message; } }, [input]);
  return <div className="grid gap-3 md:grid-cols-2"><Textarea value={input} onChange={(e) => setInput(e.target.value)} rows={14} className="font-mono text-xs" /><Out value={out} rows={14} /></div>;
}

const DOW = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
function cronPart(p: string, unit: string, names?: string[]) {
  if (p === '*') return 'every ' + unit;
  if (p.startsWith('*/')) return 'every ' + p.slice(2) + ' ' + unit + 's';
  const nm = (x: string) => (names ? names[+x] ?? x : x);
  if (p.includes('-')) { const [a, b] = p.split('-'); return unit + 's ' + nm(a) + ' to ' + nm(b); }
  return unit + ' ' + p.split(',').map(nm).join(', ');
}
export function CronExplainer() {
  const [c, setC] = useState('30 9 * * 1-5');
  const p = c.trim().split(/\\s+/);
  const text = p.length !== 5 ? 'A cron expression needs 5 fields: minute hour day-of-month month day-of-week'
    : 'At ' + cronPart(p[0], 'minute') + ', ' + cronPart(p[1], 'hour') + ', on ' + cronPart(p[2], 'day') + ', in ' + cronPart(p[3], 'month') + ', on ' + cronPart(p[4], 'weekday', DOW) + '.';
  return (
    <Card className="max-w-2xl space-y-3"><Input value={c} onChange={(e) => setC(e.target.value)} className="font-mono text-lg" />
      <p className="rounded-lg bg-muted p-3 text-sm">{text}</p>
      <div className="flex flex-wrap gap-2">{['0 * * * *', '*/15 * * * *', '0 0 * * *', '30 9 * * 1-5', '0 0 1 * *'].map((x) => <Button key={x} size="sm" variant="outline" className="font-mono" onClick={() => setC(x)}>{x}</Button>)}</div></Card>
  );
}

const LOREM = 'lorem ipsum dolor sit amet consectetur adipiscing elit sed do eiusmod tempor incididunt ut labore et dolore magna aliqua enim ad minim veniam quis nostrud exercitation ullamco laboris nisi aliquip ex ea commodo consequat duis aute irure in reprehenderit voluptate velit esse cillum fugiat nulla pariatur excepteur sint occaecat cupidatat non proident sunt culpa qui officia deserunt mollit anim id est laborum'.split(' ');
const rnd = (n: number) => Math.floor(Math.random() * n);
function para() {
  return Array.from({ length: 4 + rnd(3) }, () => { const w = Array.from({ length: 8 + rnd(8) }, () => LOREM[rnd(LOREM.length)]).join(' '); return w[0].toUpperCase() + w.slice(1) + '.'; }).join(' ');
}
export function LoremIpsum() {
  const [n, setN] = useState(3), [seed, setSeed] = useState(0);
  // eslint-disable-next-line react-hooks/exhaustive-deps
  const out = useMemo(() => Array.from({ length: n }, para).join('\\n\\n'), [n, seed]);
  return <div className="space-y-3"><div className="flex items-center gap-3"><Label>Paragraphs: {n}</Label><Slider className="w-56" min={1} max={20} value={[n]} onValueChange={([v]) => setN(v)} /><Button size="sm" variant="outline" onClick={() => setSeed(seed + 1)}><RefreshCw className="mr-1 h-4 w-4" />Regenerate</Button></div><Out value={out} mono={false} rows={14} /></div>;
}

export function SlugGenerator() {
  const [t, setT] = useState('My Final Year Project: Smart Attendance System!');
  const base = t.normalize('NFKD').replace(/[\\u0300-\\u036f]/g, '').toLowerCase().replace(/[^a-z0-9]+/g, ' ').trim();
  return <Card className="max-w-2xl"><Input value={t} onChange={(e) => setT(e.target.value)} /><div className="mt-3"><Row k="kebab-case" v={base.replace(/ /g, '-')} /><Row k="snake_case" v={base.replace(/ /g, '_')} /><Row k="filename" v={base.replace(/ /g, '-') + '.pdf'} /></div></Card>;
}

type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
export function ApiTester() {
  const [method, setMethod] = useState<Method>('GET');
  const [url, setUrl] = useState('https://jsonplaceholder.typicode.com/todos/1');
  const [headers, setHeaders] = useState('{\\n  "Content-Type": "application/json"\\n}');
  const [body, setBody] = useState('');
  const [res, setRes] = useState<{ status: string; time: number; body: string } | null>(null);
  const [busy, setBusy] = useState(false);
  const send = async () => {
    setBusy(true); const t0 = performance.now();
    try {
      const r = await fetch(url, { method, headers: headers.trim() ? JSON.parse(headers) : undefined, body: method === 'GET' ? undefined : body || undefined });
      const txt = await r.text(); let pretty = txt; try { pretty = JSON.stringify(JSON.parse(txt), null, 2); } catch { /* not json */ }
      setRes({ status: r.status + ' ' + r.statusText, time: Math.round(performance.now() - t0), body: pretty });
    } catch (e) { setRes({ status: 'Request failed', time: Math.round(performance.now() - t0), body: (e as Error).message + '\\n\\nThe API may block browser requests (CORS).' }); }
    finally { setBusy(false); }
  };
  return (
    <div className="space-y-3">
      <div className="flex flex-wrap gap-2"><div className="w-full sm:w-72"><SegButtons value={method} onChange={setMethod} options={(['GET', 'POST', 'PUT', 'DELETE'] as Method[]).map((m) => ({ value: m, label: m }))} /></div>
        <Input value={url} onChange={(e) => setUrl(e.target.value)} className="min-w-0 w-full flex-1 font-mono sm:min-w-64" /><Button onClick={send} disabled={busy}><Send className="mr-1 h-4 w-4" />Send</Button></div>
      <div className="grid gap-3 md:grid-cols-2"><Field label="Headers (JSON)"><Textarea value={headers} onChange={(e) => setHeaders(e.target.value)} rows={5} className="font-mono text-xs" /></Field>
        <Field label="Body"><Textarea value={body} onChange={(e) => setBody(e.target.value)} rows={5} className="font-mono text-xs" disabled={method === 'GET'} /></Field></div>
      {res && <><p className="text-sm font-semibold">{res.status} · {res.time} ms</p><Out value={res.body} rows={14} /></>}
    </div>
  );
}

function BinaryDecode() {
  const [b, setB] = useState('01001000 01101001');
  let out = ''; try { out = new TextDecoder().decode(new Uint8Array(b.trim().split(/\\s+/).map((x) => parseInt(x, 2)))); } catch { out = 'Invalid'; }
  return <Card><Field label="Binary → text"><Input value={b} onChange={(e) => setB(e.target.value)} className="font-mono" /></Field><p className="mt-2 font-mono">{out}</p></Card>;
}
export function TextBinary() {
  const [t, setT] = useState('Hi CS!');
  const bytes = [...new TextEncoder().encode(t)];
  return (
    <div className="space-y-3"><Textarea value={t} onChange={(e) => setT(e.target.value)} rows={3} />
      <div className="grid gap-3 md:grid-cols-3"><Out label="Binary" value={bytes.map((b) => b.toString(2).padStart(8, '0')).join(' ')} /><Out label="Hex" value={bytes.map((b) => b.toString(16).padStart(2, '0')).join(' ')} /><Out label="Byte values" value={bytes.join(' ')} /></div>
      <BinaryDecode /></div>
  );
}

export function ChmodCalculator() {
  const [bits, setBits] = useState([true, true, true, true, false, true, true, false, true]);
  const who = ['Owner', 'Group', 'Others'], perm = ['Read', 'Write', 'Execute'];
  const oct = [0, 1, 2].map((g) => (bits[g * 3] ? 4 : 0) + (bits[g * 3 + 1] ? 2 : 0) + (bits[g * 3 + 2] ? 1 : 0)).join('');
  const sym = bits.map((b, i) => (b ? 'rwx'[i % 3] : '-')).join('');
  return (
    <Card className="max-w-xl">
      <table className="w-full text-sm"><thead><tr><th />{perm.map((p) => <th key={p} className="py-2">{p}</th>)}</tr></thead>
        <tbody>{who.map((w, g) => <tr key={w}><td className="py-2 font-semibold">{w}</td>{perm.map((_, p) => <td key={p} className="text-center"><input type="checkbox" className="h-4 w-4" checked={bits[g * 3 + p]} onChange={() => setBits(bits.map((b, i) => (i === g * 3 + p ? !b : b)))} /></td>)}</tr>)}</tbody></table>
      <div className="mt-3"><Row k="Octal" v={oct} /><Row k="Symbolic" v={sym} /><Row k="Command" v={'chmod ' + oct + ' file'} /></div>
    </Card>
  );
}

const ipStr = (n: number) => [24, 16, 8, 0].map((sh) => (n >>> sh) & 255).join('.');
function subnet(cidr: string) {
  const m = cidr.trim().match(/^(\\d+)\\.(\\d+)\\.(\\d+)\\.(\\d+)\\/(\\d+)$/);
  if (!m || m.slice(1, 5).some((x) => +x > 255) || +m[5] > 32) return null;
  const ip = m.slice(1, 5).reduce((a, x) => a * 256 + +x, 0) >>> 0, pre = +m[5];
  const mask = pre === 0 ? 0 : (0xffffffff << (32 - pre)) >>> 0, net = (ip & mask) >>> 0, bc = (net | ~mask) >>> 0;
  const hosts = pre >= 31 ? 2 ** (32 - pre) : 2 ** (32 - pre) - 2;
  return { net: ipStr(net), bc: ipStr(bc), mask: ipStr(mask), wild: ipStr(~mask >>> 0), first: ipStr(pre >= 31 ? net : net + 1), last: ipStr(pre >= 31 ? bc : bc - 1), hosts };
}
export function SubnetCalculator() {
  const [cidr, setCidr] = useState('192.168.10.37/26');
  const r = useMemo(() => subnet(cidr), [cidr]);
  return (
    <Card className="max-w-xl"><Input value={cidr} onChange={(e) => setCidr(e.target.value)} className="font-mono" placeholder="10.0.0.1/24" />
      <div className="mt-3">{!r ? <p className="text-sm text-destructive">Enter an IPv4 address with prefix, e.g. 10.0.0.1/24</p> : <>
        <Row k="Network" v={r.net} /><Row k="Broadcast" v={r.bc} /><Row k="Subnet mask" v={r.mask} /><Row k="Wildcard" v={r.wild} /><Row k="Host range" v={r.first + ' – ' + r.last} /><Row k="Usable hosts" v={r.hosts.toLocaleString()} /></>}</div></Card>
  );
}

async function aesKey(pass: string, salt: Uint8Array) {
  const base = await crypto.subtle.importKey('raw', new TextEncoder().encode(pass), 'PBKDF2', false, ['deriveKey']);
  return crypto.subtle.deriveKey({ name: 'PBKDF2', salt: salt as BufferSource, iterations: 150000, hash: 'SHA-256' }, base, { name: 'AES-GCM', length: 256 }, false, ['encrypt', 'decrypt']);
}
export function TextEncrypt() {
  const [mode, setMode] = useState<'enc' | 'dec'>('enc');
  const [text, setText] = useState(''), [pass, setPass] = useState(''), [out, setOut] = useState('');
  const run = async () => {
    try {
      if (mode === 'enc') {
        const salt = crypto.getRandomValues(new Uint8Array(16)), iv = crypto.getRandomValues(new Uint8Array(12));
        const ct = new Uint8Array(await crypto.subtle.encrypt({ name: 'AES-GCM', iv }, await aesKey(pass, salt), new TextEncoder().encode(text)));
        setOut(btoa(String.fromCharCode(...salt, ...iv, ...ct)));
      } else {
        const all = Uint8Array.from(atob(text.trim()), (c) => c.charCodeAt(0));
        const pt = await crypto.subtle.decrypt({ name: 'AES-GCM', iv: all.slice(16, 28) }, await aesKey(pass, all.slice(0, 16)), all.slice(28));
        setOut(new TextDecoder().decode(pt));
      }
    } catch { toast.error(mode === 'dec' ? 'Wrong password or damaged text' : 'Could not encrypt'); }
  };
  return (
    <div className="space-y-3">
      <div className="w-full sm:w-64"><SegButtons value={mode} onChange={(m) => { setMode(m); setOut(''); }} options={[{ value: 'enc', label: 'Encrypt' }, { value: 'dec', label: 'Decrypt' }]} /></div>
      <Textarea value={text} onChange={(e) => setText(e.target.value)} rows={6} placeholder={mode === 'enc' ? 'Secret note…' : 'Paste encrypted text'} />
      <div className="flex gap-2"><Input type="password" value={pass} onChange={(e) => setPass(e.target.value)} placeholder="Password" className="max-w-xs" /><Button disabled={!text || !pass} onClick={run}>{mode === 'enc' ? 'Encrypt' : 'Decrypt'}</Button></div>
      <Out value={out} rows={6} />
      <p className="text-xs text-muted-foreground">AES-256-GCM with a password-derived key. Nothing leaves your device. If you forget the password, the text can't be recovered.</p>
    </div>
  );
}
`;export{e as default};