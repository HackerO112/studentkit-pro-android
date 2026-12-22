var e=`import { useEffect, useRef, useState } from 'react';
import { toast } from 'sonner';
import { ArrowLeft, ArrowRight, Circle, Download, Mic, Monitor, Plus, Printer, Square, Trash2, Undo2, Check } from 'lucide-react';
import { Button } from '@project/components/ui/button';
import { Input } from '@project/components/ui/input';
import { Textarea } from '@project/components/ui/textarea';
import { Slider } from '@project/components/ui/slider';
import { Label } from '@project/components/ui/label';
import { Card, Field, FileDrop, SegButtons } from '../components/kit';
import { baseName, canvasToBlob, download, fileToImage, fileToPreviewUrl, readAsDataUrl, loadImage } from '../lib/files';
import { uid, useStored } from '../lib/storage';
import { copy } from './dev';

/* ---------------- Kanban ---------------- */
const COLS = ['To do', 'Doing', 'Done'] as const;
type KCard = { id: string; title: string; col: number; tag: string };
export function KanbanBoard() {
  const [cards, setCards] = useStored<KCard[]>('kanban', [{ id: 'a', title: 'Finish DBMS practical 6', col: 0, tag: 'DBMS' }, { id: 'b', title: 'Read OS chapter 4', col: 1, tag: 'OS' }]);
  const [title, setTitle] = useState(''), [tag, setTag] = useState('');
  const add = () => { if (!title.trim()) return; setCards([...cards, { id: uid(), title: title.trim(), col: 0, tag: tag.trim() }]); setTitle(''); };
  const move = (id: string, d: number) => setCards(cards.map((c) => (c.id === id ? { ...c, col: Math.max(0, Math.min(2, c.col + d)) } : c)));
  return (
    <div className="space-y-4">
      <div className="flex flex-wrap gap-2"><Input value={title} onChange={(e) => setTitle(e.target.value)} onKeyDown={(e) => e.key === 'Enter' && add()} placeholder="New task…" className="w-full sm:max-w-sm" /><Input value={tag} onChange={(e) => setTag(e.target.value)} placeholder="Subject" className="min-w-0 flex-1 sm:w-36 sm:flex-none" /><Button onClick={add}><Plus className="mr-1 h-4 w-4" />Add</Button></div>
      <div className="grid gap-4 md:grid-cols-3">
        {COLS.map((name, ci) => (
          <div key={name} className="rounded-xl border bg-muted/50 p-3">
            <p className="mb-3 flex items-center justify-between text-sm font-semibold">{name}<span className="rounded-full bg-background px-2 text-xs">{cards.filter((c) => c.col === ci).length}</span></p>
            <div className="space-y-2">{cards.filter((c) => c.col === ci).map((c) => (
              <div key={c.id} className="group rounded-lg border bg-card p-3 shadow-sm">
                <p className={'text-sm ' + (ci === 2 ? 'text-muted-foreground line-through' : '')}>{c.title}</p>
                <div className="mt-2 flex items-center gap-1">{c.tag && <span className="rounded bg-accent px-1.5 py-0.5 text-[11px] text-accent-foreground">{c.tag}</span>}
                  <div className="ml-auto flex gap-1">
                    <Button size="icon" variant="ghost" className="h-9 w-9" disabled={ci === 0} onClick={() => move(c.id, -1)}><ArrowLeft className="h-3.5 w-3.5" /></Button>
                    <Button size="icon" variant="ghost" className="h-7 w-7" disabled={ci === 2} onClick={() => move(c.id, 1)}><ArrowRight className="h-3.5 w-3.5" /></Button>
                    <Button size="icon" variant="ghost" className="h-7 w-7 text-destructive" onClick={() => setCards(cards.filter((x) => x.id !== c.id))}><Trash2 className="h-3.5 w-3.5" /></Button></div></div>
              </div>))}</div>
          </div>
        ))}
      </div>
    </div>
  );
}

/* ---------------- Habit tracker ---------------- */
type Habit = { id: string; name: string; days: string[] };
const dayKey = (d: Date) => d.toISOString().slice(0, 10);
export function HabitTracker() {
  const [habits, setHabits] = useStored<Habit[]>('habits', [{ id: 'h1', name: 'Solve 2 DSA problems', days: [] }, { id: 'h2', name: 'Revise 30 min', days: [] }]);
  const [name, setName] = useState('');
  const days = Array.from({ length: 14 }, (_, i) => { const d = new Date(); d.setDate(d.getDate() - 13 + i); return d; });
  const streak = (h: Habit) => { let s = 0; const d = new Date(); if (!h.days.includes(dayKey(d))) d.setDate(d.getDate() - 1); while (h.days.includes(dayKey(d))) { s++; d.setDate(d.getDate() - 1); } return s; };
  const toggle = (id: string, k: string) => setHabits(habits.map((h) => (h.id === id ? { ...h, days: h.days.includes(k) ? h.days.filter((x) => x !== k) : [...h.days, k] } : h)));
  return (
    <div className="space-y-4">
      <div className="flex gap-2"><Input value={name} onChange={(e) => setName(e.target.value)} placeholder="New habit…" className="max-w-sm" onKeyDown={(e) => { if (e.key === 'Enter' && name.trim()) { setHabits([...habits, { id: uid(), name: name.trim(), days: [] }]); setName(''); } }} />
        <Button onClick={() => { if (name.trim()) { setHabits([...habits, { id: uid(), name: name.trim(), days: [] }]); setName(''); } }}><Plus className="mr-1 h-4 w-4" />Add</Button></div>
      <Card className="overflow-x-auto p-0"><table className="min-w-[540px] w-full text-sm"><thead><tr className="border-b"><th className="p-3 text-left">Habit</th>{days.map((d) => <th key={dayKey(d)} className="px-1 text-center text-[11px] font-normal text-muted-foreground">{d.toLocaleDateString(undefined, { weekday: 'narrow' })}<br />{d.getDate()}</th>)}<th className="px-3">Streak</th><th /></tr></thead>
        <tbody>{habits.map((h) => <tr key={h.id} className="border-b last:border-0"><td className="p-3 font-medium">{h.name}</td>
          {days.map((d) => { const k = dayKey(d), on = h.days.includes(k); return <td key={k} className="px-1 text-center"><button onClick={() => toggle(h.id, k)} className={'flex h-7 w-7 items-center justify-center rounded-md border transition ' + (on ? 'border-primary bg-primary text-primary-foreground' : 'hover:bg-muted')}>{on && <Check className="h-4 w-4" />}</button></td>; })}
          <td className="px-3 text-center font-bold">{streak(h)}</td><td><Button size="icon" variant="ghost" className="h-7 w-7" onClick={() => setHabits(habits.filter((x) => x.id !== h.id))}><Trash2 className="h-3.5 w-3.5" /></Button></td></tr>)}</tbody></table></Card>
    </div>
  );
}

/* ---------------- Exam countdown ---------------- */
type Exam = { id: string; name: string; at: string };
export function ExamCountdown() {
  const [exams, setExams] = useStored<Exam[]>('exams', []);
  const [name, setName] = useState(''), [at, setAt] = useState('');
  const [, tick] = useState(0);
  useEffect(() => { const i = setInterval(() => tick((x) => x + 1), 1000); return () => clearInterval(i); }, []);
  const sorted = [...exams].sort((a, b) => a.at.localeCompare(b.at));
  return (
    <div className="space-y-4">
      <div className="flex flex-wrap gap-2"><Input value={name} onChange={(e) => setName(e.target.value)} placeholder="Exam (e.g. CN mid-sem)" className="max-w-xs" /><Input type="datetime-local" value={at} onChange={(e) => setAt(e.target.value)} className="w-full sm:w-56" />
        <Button disabled={!name || !at} onClick={() => { setExams([...exams, { id: uid(), name, at }]); setName(''); setAt(''); }}><Plus className="mr-1 h-4 w-4" />Add</Button></div>
      <div className="grid gap-3 md:grid-cols-2 lg:grid-cols-3">
        {sorted.map((e) => { const ms = new Date(e.at).getTime() - Date.now(), past = ms < 0, a = Math.abs(ms);
          const parts = [Math.floor(a / 864e5), Math.floor(a / 36e5) % 24, Math.floor(a / 6e4) % 60, Math.floor(a / 1e3) % 60];
          return <Card key={e.id} className={past ? 'opacity-60' : ''}><div className="flex justify-between"><p className="font-semibold">{e.name}</p><Button size="icon" variant="ghost" className="h-7 w-7" onClick={() => setExams(exams.filter((x) => x.id !== e.id))}><Trash2 className="h-3.5 w-3.5" /></Button></div>
            <p className="text-xs text-muted-foreground">{new Date(e.at).toLocaleString()}</p>
            {past ? <p className="mt-3 text-sm">Done ✓</p> : <div className="mt-3 grid grid-cols-4 gap-2 text-center">{parts.map((p, i) => <div key={i} className="rounded-lg bg-muted p-2"><p className="font-mono text-2xl font-bold">{p}</p><p className="text-[10px] text-muted-foreground">{['days', 'hrs', 'min', 'sec'][i]}</p></div>)}</div>}</Card>; })}
        {!exams.length && <p className="text-sm text-muted-foreground">Add your exams to see live countdowns.</p>}
      </div>
    </div>
  );
}

/* ---------------- Budget ---------------- */
type Tx = { id: string; label: string; amount: number; cat: string; date: string };
const CATS = ['Food', 'Travel', 'Books', 'Rent', 'Fun', 'Income', 'Other'];
export function BudgetTracker() {
  const [txs, setTxs] = useStored<Tx[]>('budget', []);
  const [limit, setLimit] = useStored('budget-limit', 6000);
  const [label, setLabel] = useState(''), [amount, setAmount] = useState(''), [cat, setCat] = useState('Food');
  const month = new Date().toISOString().slice(0, 7);
  const cur = txs.filter((t) => t.date.startsWith(month));
  const spent = cur.filter((t) => t.cat !== 'Income').reduce((a, t) => a + t.amount, 0), income = cur.filter((t) => t.cat === 'Income').reduce((a, t) => a + t.amount, 0);
  const byCat = CATS.filter((c) => c !== 'Income').map((c) => [c, cur.filter((t) => t.cat === c).reduce((a, t) => a + t.amount, 0)] as const).filter(([, v]) => v > 0);
  const add = () => { const n = parseFloat(amount); if (!label || !n) return; setTxs([{ id: uid(), label, amount: n, cat, date: new Date().toISOString() }, ...txs]); setLabel(''); setAmount(''); };
  return (
    <div className="grid gap-4 lg:grid-cols-[1fr_320px]">
      <div className="space-y-3">
        <div className="flex flex-wrap gap-2"><Input value={label} onChange={(e) => setLabel(e.target.value)} placeholder="What for?" className="max-w-xs" /><Input type="number" value={amount} onChange={(e) => setAmount(e.target.value)} placeholder="₹" className="w-28" onKeyDown={(e) => e.key === 'Enter' && add()} />
          <select value={cat} onChange={(e) => setCat(e.target.value)} className="h-9 rounded-md border bg-background px-2 text-sm">{CATS.map((c) => <option key={c}>{c}</option>)}</select><Button onClick={add}><Plus className="mr-1 h-4 w-4" />Add</Button></div>
        <Card className="p-0">{cur.length ? cur.map((t) => <div key={t.id} className="flex items-center gap-3 border-b px-4 py-2.5 last:border-0"><span className="rounded bg-muted px-1.5 text-xs">{t.cat}</span><span className="flex-1 text-sm">{t.label}</span><span className="text-xs text-muted-foreground">{new Date(t.date).toLocaleDateString()}</span><span className={'font-mono text-sm ' + (t.cat === 'Income' ? 'text-primary' : '')}>{t.cat === 'Income' ? '+' : '−'}₹{t.amount.toLocaleString()}</span><Button size="icon" variant="ghost" className="h-7 w-7" onClick={() => setTxs(txs.filter((x) => x.id !== t.id))}><Trash2 className="h-3.5 w-3.5" /></Button></div>) : <p className="p-6 text-center text-sm text-muted-foreground">No entries this month yet.</p>}</Card>
      </div>
      <Card className="h-fit space-y-3"><p className="text-sm text-muted-foreground">This month</p><p className="text-3xl font-bold">₹{spent.toLocaleString()}</p>
        <div className="h-2 overflow-hidden rounded-full bg-muted"><div className={'h-full ' + (spent > limit ? 'bg-destructive' : 'bg-primary')} style={{ width: Math.min(100, (spent / limit) * 100) + '%' }} /></div>
        <p className="text-xs text-muted-foreground">{spent > limit ? 'Over budget by ₹' + (spent - limit).toLocaleString() : '₹' + (limit - spent).toLocaleString() + ' left of ₹' + limit.toLocaleString()} · Income ₹{income.toLocaleString()}</p>
        <Field label="Monthly budget (₹)"><Input type="number" value={limit} onChange={(e) => setLimit(+e.target.value)} /></Field>
        {byCat.map(([c, v]) => <div key={c} className="text-sm"><div className="flex justify-between"><span>{c}</span><span className="font-mono">₹{v.toLocaleString()}</span></div><div className="mt-1 h-1.5 rounded-full bg-muted"><div className="h-full rounded-full bg-primary/70" style={{ width: (v / spent) * 100 + '%' }} /></div></div>)}
        <Button size="sm" variant="outline" className="w-full" onClick={() => download(['date,label,category,amount', ...txs.map((t) => [t.date.slice(0, 10), '"' + t.label + '"', t.cat, t.amount].join(','))].join('\\n'), 'budget.csv')}>Export CSV</Button></Card>
    </div>
  );
}

/* ---------------- Whiteboard ---------------- */
export function Whiteboard() {
  const ref = useRef<HTMLCanvasElement>(null);
  const [color, setColor] = useState('#111827'), [size, setSize] = useState(4), [tool, setTool] = useState<'pen' | 'eraser'>('pen');
  const hist = useRef<ImageData[]>([]), drawing = useRef(false), last = useRef<[number, number]>([0, 0]);
  useEffect(() => { const c = ref.current!; c.width = 1600; c.height = 1000; const x = c.getContext('2d')!; x.fillStyle = '#fff'; x.fillRect(0, 0, c.width, c.height); }, []);
  const pos = (e: React.PointerEvent): [number, number] => { const r = ref.current!.getBoundingClientRect(); return [((e.clientX - r.left) / r.width) * 1600, ((e.clientY - r.top) / r.height) * 1000]; };
  const ctx = () => ref.current!.getContext('2d')!;
  return (
    <div className="space-y-3">
      <div className="flex flex-wrap items-center gap-2"><div className="w-44"><SegButtons value={tool} onChange={setTool} options={[{ value: 'pen', label: 'Pen' }, { value: 'eraser', label: 'Eraser' }]} /></div>
        {['#111827', '#dc2626', '#2563eb', '#16a34a', '#f59e0b'].map((c) => <button key={c} onClick={() => { setColor(c); setTool('pen'); }} className={'h-7 w-7 rounded-full border-2 ' + (color === c ? 'border-primary' : 'border-transparent')} style={{ background: c }} />)}
        <input type="color" value={color} onChange={(e) => setColor(e.target.value)} className="h-7 w-9" />
        <div className="flex w-40 items-center gap-2"><Label className="text-xs">{size}px</Label><Slider min={1} max={40} value={[size]} onValueChange={([v]) => setSize(v)} /></div>
        <Button size="sm" variant="outline" onClick={() => { const h = hist.current.pop(); if (h) ctx().putImageData(h, 0, 0); }}><Undo2 className="h-4 w-4" /></Button>
        <Button size="sm" variant="outline" onClick={() => { hist.current.push(ctx().getImageData(0, 0, 1600, 1000)); ctx().fillStyle = '#fff'; ctx().fillRect(0, 0, 1600, 1000); }}>Clear</Button>
        <Button size="sm" className="ml-auto" onClick={async () => download(await canvasToBlob(ref.current!), 'whiteboard.png')}><Download className="mr-1 h-4 w-4" />PNG</Button></div>
      <canvas ref={ref} className="aspect-[16/10] w-full touch-none rounded-xl border shadow-sm" style={{ cursor: 'crosshair' }}
        onPointerDown={(e) => { e.currentTarget.setPointerCapture(e.pointerId); hist.current.push(ctx().getImageData(0, 0, 1600, 1000)); if (hist.current.length > 30) hist.current.shift(); drawing.current = true; const p = pos(e); last.current = p; const x = ctx(); x.fillStyle = tool === 'eraser' ? '#fff' : color; x.beginPath(); x.arc(p[0], p[1], (tool === 'eraser' ? size * 2 : size / 2), 0, Math.PI * 2); x.fill(); }}
        onPointerMove={(e) => { if (!drawing.current) return; const p = pos(e), x = ctx(); x.strokeStyle = tool === 'eraser' ? '#fff' : color; x.lineWidth = tool === 'eraser' ? size * 4 : size; x.lineCap = 'round'; x.beginPath(); x.moveTo(...last.current); x.lineTo(...p); x.stroke(); last.current = p; }}
        onPointerUp={() => { drawing.current = false; }}
        onPointerCancel={() => { drawing.current = false; }} />
    </div>
  );
}

/* ---------------- Resume builder ---------------- */
type Resume = { name: string; title: string; email: string; phone: string; links: string; summary: string; education: string; skills: string; projects: string; experience: string; achievements: string };
const SAMPLE: Resume = { name: 'Priya Sharma', title: 'B.Tech CSE · Final year', email: 'priya@example.com', phone: '+91 98765 43210', links: 'github.com/priya · linkedin.com/in/priya', summary: 'Computer science student who enjoys building web apps and solving algorithmic problems.', education: 'B.Tech Computer Science | ABC Institute of Technology | 2023–2027 | CGPA 8.6\\nClass XII | XYZ School | 2023 | 92%', skills: 'C++, Python, JavaScript, React, SQL, Git', projects: 'Smart Attendance System | Face recognition attendance with Python & OpenCV\\nStudyHub | React + Firebase notes sharing app used by 300+ students', experience: 'Web Development Intern | TechCorp | Jun–Aug 2026 | Built dashboards in React; cut page load by 40%', achievements: 'Smart India Hackathon finalist 2025\\n450+ LeetCode problems solved' };
function Section({ t, lines }: { t: string; lines: string }) {
  if (!lines.trim()) return null;
  return <div className="mt-4"><h3 className="border-b border-neutral-300 pb-1 text-[13px] font-bold uppercase tracking-wider text-neutral-800">{t}</h3>
    {lines.split('\\n').filter(Boolean).map((l, i) => { const [a, ...rest] = l.split('|').map((s) => s.trim()); return <p key={i} className="mt-1.5 text-[12.5px] leading-snug text-neutral-700"><b className="text-neutral-900">{a}</b>{rest.length ? ' — ' + rest.join(' · ') : ''}</p>; })}</div>;
}
export function ResumeBuilder() {
  const [r, setR] = useStored<Resume>('resume', SAMPLE);
  const set = (k: keyof Resume) => (e: { target: { value: string } }) => setR({ ...r, [k]: e.target.value });
  const print = () => {
    const html = document.getElementById('resume-page')!.outerHTML;
    const styles = [...document.querySelectorAll('style,link[rel=stylesheet]')].map((n) => n.outerHTML).join('');
    const w = window.open('', '_blank'); if (!w) return toast.error('Allow pop-ups to print');
    w.document.write('<html><head><title>' + r.name + ' Resume</title>' + styles + '<style>@page{size:A4;margin:0}body{margin:0}#resume-page{box-shadow:none!important;width:210mm;min-height:297mm}</style></head><body>' + html + '</body></html>');
    w.document.close(); setTimeout(() => w.print(), 600);
  };
  const fields: [keyof Resume, string, boolean][] = [['name', 'Full name', false], ['title', 'Headline', false], ['email', 'Email', false], ['phone', 'Phone', false], ['links', 'Links', false], ['summary', 'Summary', true], ['education', 'Education (one per line, use | to separate)', true], ['skills', 'Skills', true], ['projects', 'Projects', true], ['experience', 'Experience', true], ['achievements', 'Achievements', true]];
  return (
    <div className="grid gap-4 lg:grid-cols-[380px_1fr]">
      <Card className="h-fit space-y-3">{fields.map(([k, l, long]) => <Field key={k} label={l}>{long ? <Textarea value={r[k]} onChange={set(k)} rows={3} /> : <Input value={r[k]} onChange={set(k)} />}</Field>)}
        <Button className="w-full" onClick={print}><Printer className="mr-2 h-4 w-4" />Download PDF (Print → Save as PDF)</Button></Card>
      <div className="overflow-auto rounded-xl bg-muted p-4">
        <div id="resume-page" className="mx-auto min-h-[1100px] w-[800px] bg-white p-12 font-sans text-neutral-900 shadow-lg">
          <h1 className="text-3xl font-bold">{r.name}</h1><p className="text-sm text-neutral-600">{r.title}</p>
          <p className="mt-1 text-xs text-neutral-600">{[r.email, r.phone, r.links].filter(Boolean).join(' · ')}</p>
          {r.summary && <p className="mt-4 text-[12.5px] text-neutral-700">{r.summary}</p>}
          <Section t="Education" lines={r.education} />{r.skills && <div className="mt-4"><h3 className="border-b border-neutral-300 pb-1 text-[13px] font-bold uppercase tracking-wider">Skills</h3><p className="mt-1.5 text-[12.5px] text-neutral-700">{r.skills}</p></div>}
          <Section t="Projects" lines={r.projects} /><Section t="Experience" lines={r.experience} /><Section t="Achievements" lines={r.achievements} />
        </div>
      </div>
    </div>
  );
}

/* ---------------- Recorders ---------------- */
function useRecorder(getStream: () => Promise<MediaStream>, type: string) {
  const [state, setState] = useState<'idle' | 'rec'>('idle'), [url, setUrl] = useState<string | null>(null), [secs, setSecs] = useState(0);
  const rec = useRef<MediaRecorder | null>(null), blob = useRef<Blob | null>(null);
  useEffect(() => { if (state !== 'rec') return; const i = setInterval(() => setSecs((s) => s + 1), 1000); return () => clearInterval(i); }, [state]);
  const start = async () => {
    try {
      const stream = await getStream(), chunks: Blob[] = [];
      const r = new MediaRecorder(stream); r.ondataavailable = (e) => chunks.push(e.data);
      r.onstop = () => { stream.getTracks().forEach((t) => t.stop()); blob.current = new Blob(chunks, { type: r.mimeType || type }); setUrl(URL.createObjectURL(blob.current)); setState('idle'); };
      stream.getVideoTracks()[0]?.addEventListener('ended', () => r.state === 'recording' && r.stop());
      r.start(); rec.current = r; setSecs(0); setUrl(null); setState('rec');
    } catch { toast.error('Permission denied or not supported'); }
  };
  return { state, url, secs, start, stop: () => rec.current?.stop(), blob };
}
const mmss = (s: number) => String(Math.floor(s / 60)).padStart(2, '0') + ':' + String(s % 60).padStart(2, '0');
export function ScreenRecorder() {
  const [mic, setMic] = useState(true);
  const [nativeRec, setNativeRec] = useState(false);
  const [nativeUrl, setNativeUrl] = useState<string | null>(null);
  const bridge = (window as any).AndroidBridge;
  const hasDisplayMedia = typeof navigator !== 'undefined' && !!navigator.mediaDevices?.getDisplayMedia;
  const r = useRecorder(async () => {
    const screen = await navigator.mediaDevices.getDisplayMedia({ video: true, audio: true });
    if (!mic) return screen;
    try { const m = await navigator.mediaDevices.getUserMedia({ audio: true }); return new MediaStream([...screen.getTracks(), ...m.getAudioTracks()]); } catch { return screen; }
  }, 'video/webm');
  if (!hasDisplayMedia && bridge?.startNativeScreenRecord) {
    (window as any).__skpOnScreenRecState = (recording: boolean, savedUrl: string | null) => {
      setNativeRec(recording);
      if (savedUrl) setNativeUrl(savedUrl);
    };
    return (
      <Card className="space-y-4">
        <div className="flex flex-wrap items-center gap-3">
          {nativeRec ? (
            <Button variant="destructive" onClick={() => bridge.stopNativeScreenRecord()}><Square className="mr-1 h-4 w-4" />Stop recording</Button>
          ) : (
            <Button onClick={() => bridge.startNativeScreenRecord(mic)}><Monitor className="mr-1 h-4 w-4" />Start screen recording</Button>
          )}
          <label className="flex items-center gap-2 text-sm min-h-[44px]"><input type="checkbox" checked={mic} onChange={(e) => setMic(e.target.checked)} disabled={nativeRec} />Include microphone</label>
        </div>
        {nativeUrl ? (
          <><video src={nativeUrl} controls className="w-full rounded-lg border bg-black" /><p className="text-xs text-muted-foreground">Saved to Downloads/StudentKitPro and available in the Files tab.</p></>
        ) : (
          <p className="text-sm text-muted-foreground">Record your Android screen cleanly with MediaProjection — saved directly to Downloads without watermarks.</p>
        )}
      </Card>
    );
  }
  return (
    <Card className="space-y-4">
      <div className="flex flex-wrap items-center gap-3">
        {r.state === 'rec' ? <Button variant="destructive" onClick={r.stop}><Square className="mr-1 h-4 w-4" />Stop · {mmss(r.secs)}</Button> : <Button onClick={r.start}><Monitor className="mr-1 h-4 w-4" />Start screen recording</Button>}
        <label className="flex items-center gap-2 text-sm"><input type="checkbox" checked={mic} onChange={(e) => setMic(e.target.checked)} disabled={r.state === 'rec'} />Include microphone</label>
      </div>
      {r.url ? <><video src={r.url} controls className="w-full rounded-lg border bg-black" /><Button variant="outline" onClick={() => r.blob.current && download(r.blob.current, 'recording.webm')}><Download className="mr-1 h-4 w-4" />Download video</Button></>
        : <p className="text-sm text-muted-foreground">Record your screen, a window or a tab for project demos and presentations. No watermark, no time limit, and nothing is uploaded.</p>}
    </Card>
  );
}
export function AudioRecorder() {
  const bridge = (window as any).AndroidBridge;
  const [nativeRec, setNativeRec] = useState(false);
  const [nativeSecs, setNativeSecs] = useState(0);
  const [nativeUrl, setNativeUrl] = useState<string | null>(null);
  useEffect(() => {
    if (!nativeRec) return;
    const t = setInterval(() => setNativeSecs((s) => s + 1), 1000);
    return () => clearInterval(t);
  }, [nativeRec]);
  const r = useRecorder(() => navigator.mediaDevices.getUserMedia({ audio: { echoCancellation: true, noiseSuppression: true } }), 'audio/webm');
  if (bridge?.startNativeAudioRecord && bridge?.stopNativeAudioRecord) {
    (window as any).__skpOnAudioRecState = (rec: boolean, url: string | null, err: string | null) => {
      setNativeRec(rec);
      if (rec) { setNativeSecs(0); setNativeUrl(null); }
      if (url) setNativeUrl(url);
      if (err) toast.error(err);
    };
    return (
      <Card className="flex flex-col items-center gap-4 py-10">
        <button onClick={() => (nativeRec ? bridge.stopNativeAudioRecord() : bridge.startNativeAudioRecord())} className={'flex h-24 w-24 items-center justify-center rounded-full text-primary-foreground shadow-lg transition ' + (nativeRec ? 'animate-pulse bg-destructive' : 'bg-primary hover:scale-105')}>{nativeRec ? <Square className="h-8 w-8" /> : <Mic className="h-9 w-9" />}</button>
        <p className="font-mono text-2xl">{nativeRec ? <span className="flex items-center gap-2"><Circle className="h-3 w-3 fill-destructive text-destructive" />{mmss(nativeSecs)}</span> : nativeUrl ? 'Recorded ' + mmss(nativeSecs) : 'Tap to record'}</p>
        {nativeUrl && <><audio src={nativeUrl} controls className="w-full max-w-md" /><p className="text-xs text-muted-foreground">Saved as M4A in Downloads & Studio Files tab.</p></>}
      </Card>
    );
  }
  return (
    <Card className="flex flex-col items-center gap-4 py-10">
      <button onClick={r.state === 'rec' ? r.stop : r.start} className={'flex h-24 w-24 items-center justify-center rounded-full text-primary-foreground shadow-lg transition ' + (r.state === 'rec' ? 'animate-pulse bg-destructive' : 'bg-primary hover:scale-105')}>{r.state === 'rec' ? <Square className="h-8 w-8" /> : <Mic className="h-9 w-9" />}</button>
      <p className="font-mono text-2xl">{r.state === 'rec' ? <span className="flex items-center gap-2"><Circle className="h-3 w-3 fill-destructive text-destructive" />{mmss(r.secs)}</span> : r.url ? 'Recorded ' + mmss(r.secs) : 'Tap to record'}</p>
      {r.url && <><audio src={r.url} controls className="w-full max-w-md" /><Button variant="outline" onClick={() => r.blob.current && download(r.blob.current, 'recording.webm')}><Download className="mr-1 h-4 w-4" />Download</Button></>}
    </Card>
  );
}

/* ---------------- Palette extractor ---------------- */
export function PaletteExtractor() {
  const [src, setSrc] = useState<string | null>(null), [colors, setColors] = useState<string[]>([]);
  const run = async (f: File) => {
    try {
      const url = await fileToPreviewUrl(f, 900);
      setSrc(url);
      const img = await loadImage(url), c = document.createElement('canvas'), s = Math.min(1, 160 / Math.max(img.width, img.height));
      c.width = Math.max(1, img.width * s); c.height = Math.max(1, img.height * s); const x = c.getContext('2d')!; x.drawImage(img, 0, 0, c.width, c.height);
      const d = x.getImageData(0, 0, c.width, c.height).data, buckets = new Map<string, [number, number, number, number]>();
      for (let i = 0; i < d.length; i += 4) { if (d[i + 3] < 128) continue; const k = (d[i] >> 5) + ',' + (d[i + 1] >> 5) + ',' + (d[i + 2] >> 5); const b = buckets.get(k) ?? [0, 0, 0, 0]; b[0] += d[i]; b[1] += d[i + 1]; b[2] += d[i + 2]; b[3]++; buckets.set(k, b); }
      const hex = (n: number) => Math.round(n).toString(16).padStart(2, '0');
      const picked: number[][] = [];
      for (const [r, g, b, n] of [...buckets.values()].sort((a, b) => b[3] - a[3])) { const col = [r / n, g / n, b / n]; if (picked.every((p) => Math.hypot(p[0] - col[0], p[1] - col[1], p[2] - col[2]) > 40)) picked.push(col); if (picked.length === 8) break; }
      setColors(picked.map((p) => '#' + p.map(hex).join('')));
    } catch {
      toast.error('Could not load image preview');
    }
  };
  return (
    <div className="space-y-4">
      <FileDrop accept="image/*" multiple={false} onFiles={(f) => run(f[0])} label="Drop an image to extract its colour palette" compact={!!src} />
      {src && <div className="grid gap-4 md:grid-cols-2"><img src={src} className="block max-h-96 w-full h-auto rounded-xl border object-contain" />
        <Card><div className="grid grid-cols-4 gap-2">{colors.map((c) => <button key={c} onClick={() => copy(c)} className="overflow-hidden rounded-lg border text-left"><div className="h-16" style={{ background: c }} /><p className="p-1.5 font-mono text-xs">{c}</p></button>)}</div>
          <Button size="sm" variant="outline" className="mt-3" onClick={() => copy(colors.map((c, i) => '--color-' + (i + 1) + ': ' + c + ';').join('\\n'))}>Copy as CSS variables</Button></Card></div>}
    </div>
  );
}

/* ---------------- Image cropper ---------------- */
export function ImageCropper() {
  const [file, setFile] = useState<File | null>(null), [img, setImg] = useState<HTMLImageElement | null>(null), [loading, setLoading] = useState(false);
  const [crop, setCrop] = useState({ x: 0.1, y: 0.1, w: 0.8, h: 0.8 }), [rot, setRot] = useState(0), [flip, setFlip] = useState(false);
  const [ratio, setRatio] = useState<'free' | '1' | '4:3' | '16:9' | '3:4'>('free');
  const frameRef = useRef<HTMLDivElement>(null);
  const [availW, setAvailW] = useState<number>(() =>
    typeof window !== 'undefined' ? Math.max(220, window.innerWidth - 48) : 320,
  );
  const box = useRef<HTMLDivElement>(null), drag = useRef<{ k: 'move' | 'size'; sx: number; sy: number; c: typeof crop } | null>(null);
  const load = async (f: File) => {
    setLoading(true);
    try {
      setFile(f);
      setImg(await fileToImage(f));
      setCrop({ x: 0.1, y: 0.1, w: 0.8, h: 0.8 });
      setRot(0);
    } catch {
      toast.error('Could not load image preview');
      setFile(null);
    } finally {
      setLoading(false);
    }
  };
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
  }, [img, rot]);
  const rw = img ? (rot % 180 ? img.height : img.width) : 1, rh = img ? (rot % 180 ? img.width : img.height) : 1;
  const ar = ratio === 'free' ? null : ratio === '1' ? 1 : (([a, b]) => a / b)(ratio.split(':').map(Number));
  const fix = (c: typeof crop) => { if (!ar) return c; const h = (c.w * rw) / ar / rh; return { ...c, h: Math.min(h, 1 - c.y) }; };
  const preview = useRef<HTMLCanvasElement>(null);
  useEffect(() => {
    if (!img || !preview.current) return;
    const c = preview.current, s = Math.min(1, 900 / Math.max(rw, rh)); c.width = Math.max(1, Math.round(rw * s)); c.height = Math.max(1, Math.round(rh * s));
    const x = c.getContext('2d')!; x.save(); x.translate(c.width / 2, c.height / 2); x.rotate((rot * Math.PI) / 180); if (flip) x.scale(-1, 1); x.drawImage(img, (-img.width * s) / 2, (-img.height * s) / 2, img.width * s, img.height * s); x.restore();
  }, [img, rot, flip, rw, rh]);
  const exportIt = async () => {
    if (!img || !file) return;
    const full = document.createElement('canvas'); full.width = rw; full.height = rh; const x = full.getContext('2d')!;
    x.translate(rw / 2, rh / 2); x.rotate((rot * Math.PI) / 180); if (flip) x.scale(-1, 1); x.drawImage(img, -img.width / 2, -img.height / 2);
    const out = document.createElement('canvas'); out.width = Math.round(crop.w * rw); out.height = Math.round(crop.h * rh);
    out.getContext('2d')!.drawImage(full, crop.x * rw, crop.y * rh, out.width, out.height, 0, 0, out.width, out.height);
    const type = (file.type === 'image/jpeg' || /\\.jpe?g$/i.test(file.name)) ? 'image/jpeg' : 'image/png';
    download(await canvasToBlob(out, type, 0.95), baseName(file.name) + '-cropped.' + (type === 'image/jpeg' ? 'jpg' : 'png'));
  };
  if (loading) return <div className="space-y-3 rounded-xl border bg-card p-4"><div className="h-64 w-full animate-pulse rounded-lg bg-muted" /><div className="h-4 w-48 animate-pulse rounded bg-muted" /></div>;
  if (!img) return <FileDrop accept="image/*" multiple={false} onFiles={(f) => load(f[0])} label="Drop an image to crop & rotate" />;
  const maxH = typeof window !== 'undefined' ? Math.max(260, Math.round(window.innerHeight * 0.58)) : 460;
  const boxW = Math.max(120, Math.min(availW, rw, Math.round((maxH * rw) / rh)));
  const boxH = Math.max(80, Math.round((boxW * rh) / rw));
  const onMove = (e: React.PointerEvent) => {
    const d = drag.current; if (!d) return; const r = box.current!.getBoundingClientRect(), dx = (e.clientX - d.sx) / r.width, dy = (e.clientY - d.sy) / r.height;
    if (d.k === 'move') setCrop({ ...d.c, x: Math.max(0, Math.min(1 - d.c.w, d.c.x + dx)), y: Math.max(0, Math.min(1 - d.c.h, d.c.y + dy)) });
    else setCrop(fix({ ...d.c, w: Math.max(0.05, Math.min(1 - d.c.x, d.c.w + dx)), h: Math.max(0.05, Math.min(1 - d.c.y, d.c.h + dy)) }));
  };
  return (
    <div className="grid gap-4 lg:grid-cols-[1fr_260px]">
      <div ref={frameRef} className="w-full rounded-xl bg-muted p-4">
        <div ref={box} className="relative mx-auto touch-none select-none overflow-hidden rounded-lg" style={{ width: \`\${boxW}px\`, height: \`\${boxH}px\` }} onPointerMove={onMove} onPointerUp={() => { drag.current = null; }} onPointerCancel={() => { drag.current = null; }}>
          <canvas ref={preview} className="block" style={{ width: \`\${boxW}px\`, height: \`\${boxH}px\` }} />
          <div className="absolute cursor-move border-2 border-primary shadow-[0_0_0_9999px_rgba(0,0,0,0.45)]" style={{ left: crop.x * 100 + '%', top: crop.y * 100 + '%', width: crop.w * 100 + '%', height: crop.h * 100 + '%' }}
            onPointerDown={(e) => { e.currentTarget.setPointerCapture(e.pointerId); drag.current = { k: (e.target as HTMLElement).dataset.h ? 'size' : 'move', sx: e.clientX, sy: e.clientY, c: crop }; }}>
            <div data-h="1" className="absolute -bottom-3.5 -right-3.5 flex h-8 w-8 cursor-nwse-resize items-center justify-center rounded-full border-2 border-primary bg-background shadow" />
          </div>
        </div>
      </div>
      <Card className="h-fit space-y-3">
        <Label>Aspect ratio</Label><div className="flex flex-wrap gap-1">{(['free', '1', '4:3', '16:9', '3:4'] as const).map((r) => <Button key={r} size="sm" variant={ratio === r ? 'default' : 'outline'} onClick={() => { setRatio(r); setTimeout(() => setCrop((c) => fix(c))); }}>{r === '1' ? '1:1' : r}</Button>)}</div>
        <div className="flex gap-2"><Button size="sm" variant="outline" onClick={() => setRot((rot + 270) % 360)}>⟲ 90°</Button><Button size="sm" variant="outline" onClick={() => setRot((rot + 90) % 360)}>⟳ 90°</Button><Button size="sm" variant="outline" onClick={() => setFlip(!flip)}>Flip</Button></div>
        <p className="font-mono text-xs text-muted-foreground">{Math.round(crop.w * rw)} × {Math.round(crop.h * rh)} px</p>
        <Button className="w-full" onClick={exportIt}><Download className="mr-2 h-4 w-4" />Crop & download</Button>
        <Button variant="ghost" className="w-full" onClick={() => setImg(null)}>Choose another image</Button>
      </Card>
    </div>
  );
}

/* ---------------- SVG to PNG ---------------- */
export function SvgToPng() {
  const [svg, setSvg] = useState('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><circle cx="50" cy="50" r="40" fill="#0ea5e9"/><text x="50" y="58" font-size="22" text-anchor="middle" fill="white" font-family="sans-serif">SK</text></svg>');
  const [scale, setScale] = useState(4), [name, setName] = useState('image');
  const url = 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(svg);
  const exportPng = async () => {
    try {
      const img = await loadImage(url), w = (img.naturalWidth || 300) * scale, h = (img.naturalHeight || 150) * scale;
      const c = document.createElement('canvas'); c.width = w; c.height = h; c.getContext('2d')!.drawImage(img, 0, 0, w, h);
      download(await canvasToBlob(c), name + '.png');
    } catch { toast.error('Invalid SVG'); }
  };
  return (
    <div className="grid gap-4 md:grid-cols-2">
      <div className="space-y-2"><FileDrop accept=".svg,image/svg+xml" multiple={false} compact onFiles={async (f) => { setSvg(await f[0].text()); setName(baseName(f[0].name)); }} label="Drop an SVG file or paste below" />
        <Textarea value={svg} onChange={(e) => setSvg(e.target.value)} rows={12} className="font-mono text-xs" /></div>
      <Card className="space-y-3"><div className="flex h-64 items-center justify-center rounded-lg bg-[repeating-conic-gradient(hsl(var(--muted))_0%_25%,transparent_0%_50%)] bg-[length:20px_20px]"><img src={url} className="max-h-56 max-w-full" alt="" /></div>
        <Label>Scale {scale}×</Label><Slider min={1} max={16} value={[scale]} onValueChange={([v]) => setScale(v)} />
        <Button className="w-full" onClick={exportPng}><Download className="mr-2 h-4 w-4" />Download PNG</Button></Card>
    </div>
  );
}
`;export{e as default};