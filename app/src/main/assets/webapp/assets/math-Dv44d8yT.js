var e=`import { useMemo, useState } from 'react';
import { CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis, ReferenceLine } from 'recharts';
import { Plus, X } from 'lucide-react';
import { Button } from '@project/components/ui/button';
import { Input } from '@project/components/ui/input';
import { Textarea } from '@project/components/ui/textarea';
import { Label } from '@project/components/ui/label';
import { Card, Field, SegButtons } from '../components/kit';
import { Row } from './dev';

/* ---------- safe expression compiler ---------- */
const FUNCS: Record<string, (x: number) => number> = {
  sin: Math.sin, cos: Math.cos, tan: Math.tan, asin: Math.asin, acos: Math.acos, atan: Math.atan,
  sinh: Math.sinh, cosh: Math.cosh, tanh: Math.tanh, sqrt: Math.sqrt, cbrt: Math.cbrt, abs: Math.abs,
  ln: Math.log, log: Math.log10, log2: Math.log2, exp: Math.exp, floor: Math.floor, ceil: Math.ceil, round: Math.round,
};
const fact = (n: number) => { if (n < 0 || n % 1) return NaN; let r = 1; for (let i = 2; i <= n; i++) r *= i; return r; };
type Fn = (v: Record<string, number>) => number;

export function compile(src: string, deg = false): Fn {
  const toks = src.replace(/×/g, '*').replace(/÷/g, '/').match(/\\d*\\.?\\d+(?:e[+-]?\\d+)?|[a-zA-Z_]\\w*|\\*\\*|[-+*/^%()!,]/g) ?? [];
  if (toks.join('') !== src.replace(/\\s+/g, '').replace(/×/g, '*').replace(/÷/g, '/')) throw new Error('Unexpected character');
  let i = 0;
  const peek = () => toks[i], next = () => toks[i++];
  const trig = new Set(['sin', 'cos', 'tan']), inv = new Set(['asin', 'acos', 'atan']);
  const primary = (): Fn => {
    const t = next();
    if (t === undefined) throw new Error('Incomplete expression');
    if (t === '(') { const e = expr(); if (next() !== ')') throw new Error('Missing )'); return e; }
    if (t === '-') { const a = unary(); return (v) => -a(v); }
    if (t === '+') return unary();
    if (/^[\\d.]/.test(t)) { const n = parseFloat(t); return () => n; }
    if (t === 'pi' || t === 'π') return () => Math.PI;
    if (t === 'e') return () => Math.E;
    if (FUNCS[t]) {
      const f = FUNCS[t], a = peek() === '(' ? primary() : unary();
      if (deg && trig.has(t)) return (v) => f((a(v) * Math.PI) / 180);
      if (deg && inv.has(t)) return (v) => (f(a(v)) * 180) / Math.PI;
      return (v) => f(a(v));
    }
    if (/^[a-zA-Z_]\\w*$/.test(t)) return (v) => { if (!(t in v)) throw new Error('Unknown name ' + t); return v[t]; };
    throw new Error('Unexpected ' + t);
  };
  const postfix = (): Fn => { let a = primary(); while (peek() === '!') { next(); const b = a; a = (v) => fact(b(v)); } return a; };
  const power = (): Fn => { const a = postfix(); if (peek() === '^' || peek() === '**') { next(); const b = unary(); return (v) => a(v) ** b(v); } return a; };
  const unary = (): Fn => (peek() === '-' ? (next(), ((a) => (v: Record<string, number>) => -a(v))(unary())) : power());
  const term = (): Fn => {
    let a = unary();
    for (;;) {
      const t = peek();
      if (t === '*' || t === '/' || t === '%') { next(); const b = unary(), l = a; a = t === '*' ? (v) => l(v) * b(v) : t === '/' ? (v) => l(v) / b(v) : (v) => l(v) % b(v); }
      else if (t && (t === '(' || /^[a-zA-Z_\\d.]/.test(t))) { const b = unary(), l = a; a = (v) => l(v) * b(v); } // implicit multiply: 2x, 3(…)
      else return a;
    }
  };
  const expr = (): Fn => {
    let a = term();
    while (peek() === '+' || peek() === '-') { const op = next(), b = term(), l = a; a = op === '+' ? (v) => l(v) + b(v) : (v) => l(v) - b(v); }
    return a;
  };
  const f = expr();
  if (i < toks.length) throw new Error('Unexpected ' + toks[i]);
  return f;
}
const fmt = (n: number) => (Number.isFinite(n) ? +n.toPrecision(12) + '' : String(n));

export function ScientificCalculator() {
  const [e, setE] = useState('sqrt(2)^2 + sin(30) + 5!');
  const [deg, setDeg] = useState<'deg' | 'rad'>('deg');
  const [hist, setHist] = useState<string[]>([]);
  let res = '';
  try { res = e.trim() ? fmt(compile(e, deg === 'deg')({})) : ''; } catch (err) { res = (err as Error).message; }
  const keys = ['7', '8', '9', '/', 'sin(', 'cos(', '4', '5', '6', '*', 'tan(', 'sqrt(', '1', '2', '3', '-', 'ln(', 'log(', '0', '.', '(', ')', '^', '!', 'pi', 'e', '%', '+'];
  return (
    <div className="grid gap-4 md:grid-cols-[1fr_260px]">
      <Card className="space-y-3">
        <div className="flex items-center justify-between"><div className="w-full sm:w-44"><SegButtons value={deg} onChange={setDeg} options={[{ value: 'deg', label: 'DEG' }, { value: 'rad', label: 'RAD' }]} /></div></div>
        <Input value={e} onChange={(x) => setE(x.target.value)} onKeyDown={(k) => { if (k.key === 'Enter' && res) { setHist([e + ' = ' + res, ...hist].slice(0, 20)); setE(res); } }} className="h-12 font-mono text-lg" />
        <p className="text-right font-mono text-3xl font-bold">{res}</p>
        <div className="grid grid-cols-4 gap-1.5 sm:grid-cols-6">
          {keys.map((k) => <Button key={k} variant="outline" className="font-mono" onClick={() => setE(e + k)}>{k.replace('(', '')}</Button>)}
          <Button variant="outline" className="col-span-2" onClick={() => setE(e.slice(0, -1))}>⌫</Button>
          <Button variant="outline" className="col-span-2" onClick={() => setE('')}>Clear</Button>
          <Button className="col-span-2" onClick={() => { if (res) { setHist([e + ' = ' + res, ...hist].slice(0, 20)); setE(res); } }}>=</Button>
        </div>
      </Card>
      <Card><p className="mb-2 text-sm font-semibold">History</p>{hist.length ? hist.map((h, i) => <p key={i} className="truncate border-b py-1.5 font-mono text-xs">{h}</p>) : <p className="text-sm text-muted-foreground">Press = to save results</p>}</Card>
    </div>
  );
}

const COLORS = ['hsl(var(--chart-1))', 'hsl(var(--chart-2))', 'hsl(var(--chart-3))', 'hsl(var(--chart-4))', 'hsl(var(--chart-5))'];
export function GraphingCalculator() {
  const [fns, setFns] = useState(['sin(x)', 'x^2/10']);
  const [min, setMin] = useState(-10), [max, setMax] = useState(10);
  const { data, errs } = useMemo(() => {
    const errs: string[] = [];
    const comp = fns.map((f, i) => { try { return compile(f); } catch (e) { errs[i] = (e as Error).message; return null; } });
    const data = Array.from({ length: 401 }, (_, k) => {
      const x = min + ((max - min) * k) / 400, row: Record<string, number | null> = { x: +x.toFixed(4) };
      comp.forEach((c, i) => { let y: number | null = null; try { y = c ? c({ x }) : null; } catch { y = null; } row['f' + i] = y !== null && Number.isFinite(y) && Math.abs(y) < 1e6 ? y : null; });
      return row;
    });
    return { data, errs };
  }, [fns, min, max]);
  return (
    <div className="grid gap-4 lg:grid-cols-[300px_1fr]">
      <Card className="space-y-2">
        {fns.map((f, i) => (
          <div key={i}><div className="flex items-center gap-2"><span className="h-3 w-3 shrink-0 rounded-full" style={{ background: COLORS[i % 5] }} /><span className="font-mono text-sm">y=</span>
            <Input value={f} onChange={(e) => setFns(fns.map((x, j) => (j === i ? e.target.value : x)))} className="h-8 font-mono" />
            <Button size="icon" variant="ghost" className="h-10 w-10" onClick={() => setFns(fns.filter((_, j) => j !== i))}><X className="h-4 w-4" /></Button></div>
            {errs[i] && <p className="pl-5 text-xs text-destructive">{errs[i]}</p>}</div>
        ))}
        {fns.length < 5 && <Button size="sm" variant="outline" onClick={() => setFns([...fns, ''])}><Plus className="mr-1 h-4 w-4" />Add function</Button>}
        <div className="grid grid-cols-2 gap-2 pt-2"><Field label="x min"><Input type="number" value={min} onChange={(e) => setMin(+e.target.value)} /></Field><Field label="x max"><Input type="number" value={max} onChange={(e) => setMax(+e.target.value)} /></Field></div>
        <p className="text-xs text-muted-foreground">Supports sin, cos, tan, sqrt, ln, log, abs, exp, ^, pi, e and implicit multiply (2x).</p>
      </Card>
      <Card className="h-[320px] sm:h-[460px]">
        <ResponsiveContainer><LineChart data={data}><CartesianGrid strokeDasharray="3 3" className="stroke-border" />
          <XAxis dataKey="x" type="number" domain={[min, max]} tick={{ fontSize: 11 }} /><YAxis tick={{ fontSize: 11 }} domain={['auto', 'auto']} />
          <ReferenceLine x={0} className="stroke-muted-foreground" /><ReferenceLine y={0} className="stroke-muted-foreground" /><Tooltip formatter={(v: number) => fmt(v)} />
          {fns.map((_, i) => <Line key={i} dataKey={'f' + i} name={fns[i]} stroke={COLORS[i % 5]} dot={false} strokeWidth={2} connectNulls={false} isAnimationActive={false} />)}
        </LineChart></ResponsiveContainer>
      </Card>
    </div>
  );
}

function solveLinear(A: number[][], b: number[]) {
  const n = A.length, M = A.map((r, i) => [...r, b[i]]);
  for (let c = 0; c < n; c++) {
    let p = c; for (let r = c + 1; r < n; r++) if (Math.abs(M[r][c]) > Math.abs(M[p][c])) p = r;
    if (Math.abs(M[p][c]) < 1e-12) return null;
    [M[c], M[p]] = [M[p], M[c]];
    for (let r = 0; r < n; r++) if (r !== c) { const f = M[r][c] / M[c][c]; for (let k = c; k <= n; k++) M[r][k] -= f * M[c][k]; }
  }
  return M.map((r, i) => r[n] / r[i]);
}
export function EquationSolver() {
  const [kind, setKind] = useState<'quad' | 'lin2' | 'lin3'>('quad');
  const [q, setQ] = useState([1, -3, 2]);
  const [m, setM] = useState([[2, 1, 1, 5], [1, -1, 2, 3], [3, 2, -1, 4]]);
  const n = kind === 'lin2' ? 2 : 3;
  const quad = () => {
    const [a, b, c] = q; if (!a) return b ? ['x = ' + fmt(-c / b)] : ['No unique solution'];
    const d = b * b - 4 * a * c;
    if (d >= 0) return ['x₁ = ' + fmt((-b + Math.sqrt(d)) / (2 * a)), 'x₂ = ' + fmt((-b - Math.sqrt(d)) / (2 * a)), 'Discriminant = ' + fmt(d)];
    const re = fmt(-b / (2 * a)), im = fmt(Math.sqrt(-d) / (2 * a));
    return ['x₁ = ' + re + ' + ' + im + 'i', 'x₂ = ' + re + ' − ' + im + 'i', 'Discriminant = ' + fmt(d)];
  };
  const lin = () => { const s = solveLinear(m.slice(0, n).map((r) => r.slice(0, n)), m.slice(0, n).map((r) => r[3])); return s ? s.map((v, i) => 'xyz'[i] + ' = ' + fmt(v)) : ['No unique solution']; };
  const NumIn = ({ v, on }: { v: number; on: (n: number) => void }) => <Input type="number" value={v} onChange={(e) => on(+e.target.value)} className="h-9 w-20 font-mono" />;
  return (
    <Card className="max-w-2xl space-y-4">
      <SegButtons value={kind} onChange={setKind} options={[{ value: 'quad', label: 'ax² + bx + c = 0' }, { value: 'lin2', label: '2 linear equations' }, { value: 'lin3', label: '3 linear equations' }]} />
      {kind === 'quad' ? (
        <div className="flex flex-wrap items-center gap-2 font-mono"><NumIn v={q[0]} on={(x) => setQ([x, q[1], q[2]])} />x² +<NumIn v={q[1]} on={(x) => setQ([q[0], x, q[2]])} />x +<NumIn v={q[2]} on={(x) => setQ([q[0], q[1], x])} />= 0</div>
      ) : m.slice(0, n).map((r, i) => (
        <div key={i} className="flex flex-wrap items-center gap-2 font-mono">
          {r.slice(0, n).map((v, j) => <span key={j} className="flex items-center gap-1">{j > 0 && '+'}<NumIn v={v} on={(x) => setM(m.map((rr, ii) => (ii === i ? rr.map((c, jj) => (jj === j ? x : c)) : rr)))} />{'xyz'[j]}</span>)}
          = <NumIn v={r[3]} on={(x) => setM(m.map((rr, ii) => (ii === i ? rr.map((c, jj) => (jj === 3 ? x : c)) : rr)))} />
        </div>
      ))}
      <div className="rounded-lg bg-muted p-3 font-mono">{(kind === 'quad' ? quad() : lin()).map((s) => <p key={s}>{s}</p>)}</div>
    </Card>
  );
}

const parseM = (t: string) => t.trim().split('\\n').map((r) => r.trim().split(/[\\s,]+/).map(Number));
const showM = (m: number[][]) => m.map((r) => r.map((v) => fmt(+v.toFixed(10)).padStart(10)).join(' ')).join('\\n');
function det(m: number[][]): number { const n = m.length; if (n === 1) return m[0][0]; let d = 0; for (let j = 0; j < n; j++) d += (j % 2 ? -1 : 1) * m[0][j] * det(m.slice(1).map((r) => r.filter((_, k) => k !== j))); return d; }
function inverse(m: number[][]) { const n = m.length; return m[0].map((_, j) => solveLinear(m, m.map((__, i) => (i === j ? 1 : 0)))).every(Boolean) ? (() => { const cols = m[0].map((_, j) => solveLinear(m, m.map((__, i) => (i === j ? 1 : 0)))!); return Array.from({ length: n }, (_, i) => cols.map((c) => c[i])); })() : null; }
const mul = (a: number[][], b: number[][]) => a.map((r) => b[0].map((_, j) => r.reduce((s, v, k) => s + v * b[k][j], 0)));
export function MatrixCalculator() {
  const [a, setA] = useState('2 1 0\\n1 3 1\\n0 1 4'), [b, setB] = useState('1 0 0\\n0 1 0\\n0 0 1');
  const [op, setOp] = useState<'det' | 'inv' | 'tr' | 'mul' | 'add'>('det');
  let out = '';
  try {
    const A = parseM(a), B = parseM(b);
    if (A.flat().some(isNaN)) throw new Error('Matrix A has non-numbers');
    const sq = A.every((r) => r.length === A.length);
    if (op === 'det') out = sq ? fmt(det(A)) : 'A must be square';
    else if (op === 'inv') { const I = sq ? inverse(A) : null; out = I ? showM(I) : 'Not invertible (or not square)'; }
    else if (op === 'tr') out = showM(A[0].map((_, j) => A.map((r) => r[j])));
    else if (op === 'mul') out = A[0].length === B.length ? showM(mul(A, B)) : 'Columns of A must equal rows of B';
    else out = A.length === B.length && A[0].length === B[0].length ? showM(A.map((r, i) => r.map((v, j) => v + B[i][j]))) : 'A and B must be the same size';
  } catch (e) { out = (e as Error).message; }
  return (
    <div className="space-y-3">
      <SegButtons value={op} onChange={setOp} options={[{ value: 'det', label: 'Determinant' }, { value: 'inv', label: 'Inverse' }, { value: 'tr', label: 'Transpose' }, { value: 'mul', label: 'A × B' }, { value: 'add', label: 'A + B' }]} />
      <div className="grid gap-3 md:grid-cols-3">
        <Field label="Matrix A (rows on lines)"><Textarea value={a} onChange={(e) => setA(e.target.value)} rows={8} className="font-mono" /></Field>
        <Field label="Matrix B"><Textarea value={b} onChange={(e) => setB(e.target.value)} rows={8} className="font-mono" disabled={op !== 'mul' && op !== 'add'} /></Field>
        <Field label="Result"><pre className="min-h-[180px] overflow-auto rounded-md border bg-muted p-3 font-mono text-sm">{out}</pre></Field>
      </div>
    </div>
  );
}

export function StatisticsCalculator() {
  const [t, setT] = useState('78, 85, 92, 67, 85, 90, 73, 88');
  const xs = t.split(/[\\s,;]+/).map(Number).filter((n) => !isNaN(n) && t.trim() !== '');
  if (!xs.length) return <Card><Textarea value={t} onChange={(e) => setT(e.target.value)} rows={4} /><p className="mt-2 text-sm text-muted-foreground">Enter numbers separated by commas or spaces.</p></Card>;
  const n = xs.length, s = [...xs].sort((a, b) => a - b), mean = xs.reduce((a, b) => a + b, 0) / n;
  const med = n % 2 ? s[(n - 1) / 2] : (s[n / 2 - 1] + s[n / 2]) / 2;
  const freq = new Map<number, number>(); xs.forEach((x) => freq.set(x, (freq.get(x) ?? 0) + 1));
  const top = Math.max(...freq.values()), modes = [...freq].filter(([, c]) => c === top && top > 1).map(([v]) => v);
  const ss = xs.reduce((a, x) => a + (x - mean) ** 2, 0);
  const q = (p: number) => { const i = (n - 1) * p, lo = Math.floor(i); return s[lo] + (s[Math.ceil(i)] - s[lo]) * (i - lo); };
  return (
    <div className="grid gap-4 md:grid-cols-2">
      <Textarea value={t} onChange={(e) => setT(e.target.value)} rows={10} className="font-mono" />
      <Card>
        <Row k="Count" v={String(n)} /><Row k="Sum" v={fmt(mean * n)} /><Row k="Mean" v={fmt(mean)} /><Row k="Median" v={fmt(med)} /><Row k="Mode" v={modes.length ? modes.join(', ') : 'None'} />
        <Row k="Min / Max" v={s[0] + ' / ' + s[n - 1]} /><Row k="Range" v={fmt(s[n - 1] - s[0])} /><Row k="Q1 / Q3" v={fmt(q(0.25)) + ' / ' + fmt(q(0.75))} />
        <Row k="Std dev (population)" v={fmt(Math.sqrt(ss / n))} /><Row k="Std dev (sample)" v={n > 1 ? fmt(Math.sqrt(ss / (n - 1))) : '—'} /><Row k="Variance (sample)" v={n > 1 ? fmt(ss / (n - 1)) : '—'} />
      </Card>
    </div>
  );
}

const UNITS: Record<string, Record<string, number>> = {
  Length: { m: 1, km: 1000, cm: 0.01, mm: 0.001, mi: 1609.344, yd: 0.9144, ft: 0.3048, in: 0.0254 },
  Mass: { kg: 1, g: 0.001, mg: 1e-6, t: 1000, lb: 0.45359237, oz: 0.028349523 },
  Area: { 'm²': 1, 'km²': 1e6, 'cm²': 1e-4, hectare: 1e4, acre: 4046.8564, 'ft²': 0.09290304 },
  Volume: { L: 1, mL: 0.001, 'm³': 1000, gal: 3.785411784, cup: 0.2365882 },
  Speed: { 'm/s': 1, 'km/h': 1 / 3.6, mph: 0.44704, knot: 0.514444 },
  Time: { s: 1, ms: 0.001, min: 60, h: 3600, day: 86400, week: 604800 },
  Data: { B: 1, KB: 1024, MB: 1024 ** 2, GB: 1024 ** 3, TB: 1024 ** 4, bit: 0.125 },
  Energy: { J: 1, kJ: 1000, cal: 4.184, kcal: 4184, kWh: 3.6e6, eV: 1.602176634e-19 },
  Pressure: { Pa: 1, kPa: 1000, bar: 1e5, atm: 101325, psi: 6894.757, mmHg: 133.322 },
  Temperature: { '°C': 0, '°F': 0, K: 0 },
};
const toC = (v: number, u: string) => (u === '°F' ? ((v - 32) * 5) / 9 : u === 'K' ? v - 273.15 : v);
const fromC = (c: number, u: string) => (u === '°F' ? (c * 9) / 5 + 32 : u === 'K' ? c + 273.15 : c);
export function UnitConverter() {
  const [cat, setCat] = useState('Length'), [v, setV] = useState(1), [from, setFrom] = useState('m');
  const units = UNITS[cat];
  const conv = (u: string) => (cat === 'Temperature' ? fromC(toC(v, from), u) : (v * units[from]) / units[u]);
  return (
    <div className="space-y-3">
      <div className="flex flex-wrap gap-1">{Object.keys(UNITS).map((c) => <Button key={c} size="sm" variant={c === cat ? 'default' : 'outline'} onClick={() => { setCat(c); setFrom(Object.keys(UNITS[c])[0]); }}>{c}</Button>)}</div>
      <Card className="max-w-xl">
        <div className="flex gap-2"><Input type="number" value={v} onChange={(e) => setV(+e.target.value)} className="font-mono" />
          <select value={from} onChange={(e) => setFrom(e.target.value)} className="rounded-md border bg-background px-2 text-sm">{Object.keys(units).map((u) => <option key={u}>{u}</option>)}</select></div>
        <div className="mt-3">{Object.keys(units).filter((u) => u !== from).map((u) => <Row key={u} k={u} v={fmt(conv(u))} />)}</div>
      </Card>
    </div>
  );
}

export function PercentageCalculator() {
  const [a, setA] = useState(18), [b, setB] = useState(25), [c, setC] = useState(450), [d, setD] = useState(500), [e, setE] = useState(80), [f, setF] = useState(100);
  const N = ({ v, on }: { v: number; on: (n: number) => void }) => <Input type="number" value={v} onChange={(x) => on(+x.target.value)} className="h-9 w-28 font-mono" />;
  return (
    <div className="grid max-w-3xl gap-3">
      <Card className="flex flex-wrap items-center gap-2 text-sm">What is <N v={a} on={setA} /> % of <N v={b} on={setB} /> ? <b className="font-mono text-lg">{fmt((a / 100) * b)}</b></Card>
      <Card className="flex flex-wrap items-center gap-2 text-sm"><N v={c} on={setC} /> is what % of <N v={d} on={setD} /> ? <b className="font-mono text-lg">{fmt((c / d) * 100)}%</b></Card>
      <Card className="flex flex-wrap items-center gap-2 text-sm">% change from <N v={e} on={setE} /> to <N v={f} on={setF} /> : <b className="font-mono text-lg">{fmt(((f - e) / e) * 100)}%</b></Card>
      <Card className="text-sm">Marks to percentage: {c} / {d} = <b className="font-mono">{fmt((c / d) * 100)}%</b> · CGPA × 9.5 rule: {fmt(((c / d) * 100) / 9.5)} CGPA</Card>
    </div>
  );
}

function factorize(n: number) { const f: number[] = []; for (let p = 2; p * p <= n; p++) while (n % p === 0) { f.push(p); n /= p; } if (n > 1) f.push(n); return f; }
const gcd = (a: number, b: number): number => (b ? gcd(b, a % b) : Math.abs(a));
export function PrimeFactor() {
  const [n, setN] = useState(360), [m, setM] = useState(84);
  const ok = Number.isInteger(n) && n > 1 && n < 1e15;
  const f = ok ? factorize(n) : [];
  const grouped = [...new Set(f)].map((p) => p + (f.filter((x) => x === p).length > 1 ? '^' + f.filter((x) => x === p).length : '')).join(' × ');
  const divisors = ok && n < 1e8 ? Array.from({ length: Math.floor(Math.sqrt(n)) }, (_, i) => i + 1).filter((d) => n % d === 0).flatMap((d) => (d * d === n ? [d] : [d, n / d])).sort((x, y) => x - y) : [];
  return (
    <div className="grid gap-4 md:grid-cols-2">
      <Card><Field label="Number"><Input type="number" value={n} onChange={(e) => setN(+e.target.value)} className="font-mono" /></Field>
        {ok ? <div className="mt-3"><Row k="Prime?" v={f.length === 1 ? 'Yes ✓' : 'No'} /><Row k="Factorization" v={grouped} /><Row k="Divisors" v={divisors.length ? divisors.length + '' : '—'} /><p className="mt-2 max-h-32 overflow-auto font-mono text-xs text-muted-foreground">{divisors.join(', ')}</p></div> : <p className="mt-2 text-sm text-destructive">Enter a whole number greater than 1</p>}</Card>
      <Card><Field label="Second number (for GCD / LCM)"><Input type="number" value={m} onChange={(e) => setM(+e.target.value)} className="font-mono" /></Field>
        <div className="mt-3"><Row k="GCD / HCF" v={fmt(gcd(n, m))} /><Row k="LCM" v={fmt(Math.abs(n * m) / gcd(n, m))} /></div></Card>
    </div>
  );
}

export function TruthTable() {
  const [expr, setExpr] = useState('(A AND B) OR NOT C');
  const res = useMemo(() => {
    const js = expr.replace(/\\bAND\\b|&&|·|∧/gi, '&').replace(/\\bOR\\b|\\|\\||∨|\\+/gi, '|').replace(/\\bXOR\\b|⊕/gi, '^').replace(/\\bNOT\\b|¬|~/gi, '!').replace(/'/g, '');
    if (/[^A-Z&|^!()\\s01]/.test(js)) return { err: 'Use single capital letters for variables and AND, OR, XOR, NOT' };
    const vars = [...new Set(js.match(/[A-Z]/g) ?? [])].sort();
    if (vars.length > 8) return { err: 'Up to 8 variables' };
    try {
      const fn = new Function(...vars, 'return (' + js + ') ? 1 : 0;') as (...a: number[]) => number;
      const rows = Array.from({ length: 2 ** vars.length }, (_, i) => { const vals = vars.map((_, j) => (i >> (vars.length - 1 - j)) & 1); return [...vals, fn(...vals)]; });
      const minterms = rows.map((r, i) => (r[r.length - 1] ? i : -1)).filter((i) => i >= 0);
      return { vars, rows, minterms };
    } catch { return { err: 'Invalid expression' }; }
  }, [expr]);
  return (
    <div className="space-y-3">
      <Input value={expr} onChange={(e) => setExpr(e.target.value)} className="font-mono text-lg" />
      {'err' in res ? <p className="text-sm text-destructive">{res.err}</p> : (
        <div className="grid gap-4 md:grid-cols-[auto_1fr]">
          <Card className="overflow-auto p-0"><table className="text-center font-mono text-sm"><thead className="bg-muted"><tr>{res.vars!.map((v) => <th key={v} className="px-4 py-2">{v}</th>)}<th className="px-4 py-2 text-primary">Out</th></tr></thead>
            <tbody>{res.rows!.map((r, i) => <tr key={i} className="border-t">{r.map((v, j) => <td key={j} className={'px-4 py-1.5 ' + (j === r.length - 1 ? 'font-bold ' + (v ? 'text-primary' : 'text-muted-foreground') : '')}>{v}</td>)}</tr>)}</tbody></table></Card>
          <Card className="h-fit"><Label>Canonical forms</Label><p className="mt-2 font-mono text-sm">Σm({res.minterms!.join(', ')})</p><p className="font-mono text-sm">ΠM({res.rows!.map((_, i) => i).filter((i) => !res.minterms!.includes(i)).join(', ')})</p></Card>
        </div>
      )}
    </div>
  );
}
`;export{e as default};