var e=`import { useEffect, useMemo, useRef, useState } from 'react';
import { toast } from 'sonner';
import { Download, Mic, Play, Square, Pause, RotateCcw } from 'lucide-react';
import { Button } from '@project/components/ui/button';
import { Input } from '@project/components/ui/input';
import { Textarea } from '@project/components/ui/textarea';
import { Slider } from '@project/components/ui/slider';
import { Label } from '@project/components/ui/label';
import { Markdown } from '@project/components/markdown';
import { Card, Field, SegButtons } from '../components/kit';
import { canvasToBlob, download } from '../lib/files';
import { useStored } from '../lib/storage';
import { Out, Row } from './dev';

/* ---------------- Markdown editor ---------------- */
export function MarkdownPreview() {
  const [md, setMd] = useStored('md-editor', '# Lab Report\\n\\n## Aim\\nTo implement **binary search**.\\n\\n| Input | Output |\\n|---|---|\\n| 5 | Found |\\n\\n\`\`\`c\\nint mid = (lo + hi) / 2;\\n\`\`\`\\n\\n- [x] Code\\n- [ ] Viva');
  return (
    <div className="space-y-3">
      <div className="flex gap-2"><Button size="sm" variant="outline" onClick={() => download(md, 'notes.md')}><Download className="mr-1 h-4 w-4" />.md</Button>
        <Button size="sm" variant="outline" onClick={() => { const w = window.open('', '_blank'); if (!w) return; w.document.write('<title>Print</title><body style="font-family:system-ui;max-width:780px;margin:40px auto">' + (document.getElementById('md-out')?.innerHTML ?? '') + '</body>'); w.document.close(); w.print(); }}>Print / PDF</Button></div>
      <div className="grid gap-3 md:grid-cols-2">
        <Textarea value={md} onChange={(e) => setMd(e.target.value)} className="min-h-[240px] md:min-h-[520px] font-mono text-sm" />
        <div id="md-out" className="min-h-[240px] md:min-h-[520px] overflow-auto rounded-md border bg-card p-5"><Markdown>{md}</Markdown></div>
      </div>
    </div>
  );
}

/* ---------------- Code playground ---------------- */
export function CodePlayground() {
  const [html, setHtml] = useStored('pg-html', '<h1>Hello 👋</h1>\\n<button id="b">Click me</button>');
  const [css, setCss] = useStored('pg-css', 'body { font-family: system-ui; padding: 24px; }\\nh1 { color: #0ea5e9; }');
  const [js, setJs] = useStored('pg-js', "document.getElementById('b').onclick = () => console.log('Clicked at', new Date().toLocaleTimeString());");
  const [tab, setTab] = useState<'html' | 'css' | 'js'>('html');
  const [logs, setLogs] = useState<string[]>([]);
  const [doc, setDoc] = useState('');
  useEffect(() => {
    const t = setTimeout(() => {
      setLogs([]);
      const bridge = "<script>['log','error','warn'].forEach(k=>{const o=console[k];console[k]=(...a)=>{parent.postMessage({__pg:1,m:a.map(x=>typeof x==='object'?JSON.stringify(x):String(x)).join(' ')},'*');o(...a)}});window.onerror=(m)=>parent.postMessage({__pg:1,m:'Error: '+m},'*');<\\/script>";
      setDoc('<!doctype html><html><head><style>' + css + '</style>' + bridge + '</head><body>' + html + '<script>' + js.replace(/<\\/script>/g, '<\\\\/script>') + '<\\/script></body></html>');
    }, 400);
    return () => clearTimeout(t);
  }, [html, css, js]);
  useEffect(() => {
    const on = (e: MessageEvent) => { if (e.data?.__pg) setLogs((l) => [...l, e.data.m].slice(-100)); };
    window.addEventListener('message', on);
    return () => window.removeEventListener('message', on);
  }, []);
  const val = { html, css, js }[tab], set = { html: setHtml, css: setCss, js: setJs }[tab];
  return (
    <div className="grid gap-3 lg:grid-cols-2">
      <div className="space-y-2">
        <div className="flex items-center gap-2"><div className="w-56"><SegButtons value={tab} onChange={setTab} options={[{ value: 'html', label: 'HTML' }, { value: 'css', label: 'CSS' }, { value: 'js', label: 'JS' }]} /></div>
          <Button size="sm" variant="outline" className="ml-auto" onClick={() => download(doc, 'index.html')}><Download className="mr-1 h-4 w-4" />index.html</Button></div>
        <Textarea value={val} onChange={(e) => set(e.target.value)} spellCheck={false} className="min-h-[240px] md:min-h-[420px] font-mono text-xs" onKeyDown={(e) => { if (e.key === 'Tab') { e.preventDefault(); const t = e.currentTarget, s = t.selectionStart; set(val.slice(0, s) + '  ' + val.slice(t.selectionEnd)); requestAnimationFrame(() => t.setSelectionRange(s + 2, s + 2)); } }} />
      </div>
      <div className="space-y-2">
        <iframe title="Preview" sandbox="allow-scripts allow-modals" srcDoc={doc} className="h-[320px] w-full rounded-md border bg-white" />
        <div className="h-[140px] overflow-auto rounded-md border bg-muted p-2 font-mono text-xs"><p className="mb-1 text-muted-foreground">Console</p>{logs.map((l, i) => <p key={i} className={l.startsWith('Error') ? 'text-destructive' : ''}>› {l}</p>)}</div>
      </div>
    </div>
  );
}

/* ---------------- Code screenshot ---------------- */
const THEMES = { Midnight: ['#0f172a', '#e2e8f0', 'linear-gradient(135deg,#06b6d4,#3b82f6)'], Sunset: ['#1c1917', '#fde68a', 'linear-gradient(135deg,#f97316,#db2777)'], Forest: ['#052e16', '#d9f99d', 'linear-gradient(135deg,#22c55e,#14b8a6)'], Paper: ['#ffffff', '#1e293b', 'linear-gradient(135deg,#e2e8f0,#cbd5e1)'] } as const;
type Theme = keyof typeof THEMES;
const KW = /\\b(function|return|const|let|var|if|else|for|while|class|import|from|export|def|int|void|public|static|new|include|printf|print|struct|true|false|null|None)\\b/g;
export function CodeImage() {
  const [code, setCode] = useState('#include <stdio.h>\\n\\nint main() {\\n    printf("Hello, World!\\\\n");\\n    return 0;\\n}');
  const [theme, setTheme] = useState<Theme>('Midnight');
  const [pad, setPad] = useState(48), [title, setTitle] = useState('main.c');
  const [bg, fg, grad] = THEMES[theme];
  const render = async () => {
    const lines = code.split('\\n'), fs = 28, lh = fs * 1.5, ctx0 = document.createElement('canvas').getContext('2d')!;
    ctx0.font = fs + 'px "JetBrains Mono", Consolas, monospace';
    const w = Math.max(600, ...lines.map((l) => ctx0.measureText(l).width + 64)), h = lines.length * lh + 120;
    const c = document.createElement('canvas'); c.width = w + pad * 4; c.height = h + pad * 4;
    const x = c.getContext('2d')!;
    const g = x.createLinearGradient(0, 0, c.width, c.height); const stops = grad.match(/#\\w{6}/g)!; g.addColorStop(0, stops[0]); g.addColorStop(1, stops[1]);
    x.fillStyle = g; x.fillRect(0, 0, c.width, c.height);
    x.fillStyle = bg; x.shadowColor = 'rgba(0,0,0,.35)'; x.shadowBlur = 40; x.beginPath(); x.roundRect(pad * 2, pad * 2, w, h, 20); x.fill(); x.shadowBlur = 0;
    ['#ff5f57', '#febc2e', '#28c840'].forEach((col, i) => { x.fillStyle = col; x.beginPath(); x.arc(pad * 2 + 32 + i * 30, pad * 2 + 34, 9, 0, 7); x.fill(); });
    x.fillStyle = fg; x.globalAlpha = 0.6; x.font = '22px system-ui'; x.textAlign = 'center'; x.fillText(title, pad * 2 + w / 2, pad * 2 + 42); x.globalAlpha = 1; x.textAlign = 'left';
    x.font = ctx0.font; x.fillStyle = fg; lines.forEach((l, i) => x.fillText(l, pad * 2 + 32, pad * 2 + 100 + i * lh));
    download(await canvasToBlob(c), (title || 'code') + '.png');
  };
  const highlighted = code.split('\\n').map((l, i) => <div key={i}>{l.split(KW).map((p, j) => (j % 2 ? <span key={j} style={{ color: grad.match(/#\\w{6}/g)![0] }}>{p}</span> : p)) || ' '}</div>);
  return (
    <div className="grid gap-4 lg:grid-cols-[1fr_280px]">
      <div className="overflow-auto rounded-xl" style={{ background: grad, padding: pad }}>
        <div className="rounded-xl p-5 shadow-2xl" style={{ background: bg, color: fg }}>
          <div className="mb-3 flex items-center gap-2"><span className="h-3 w-3 rounded-full bg-[#ff5f57]" /><span className="h-3 w-3 rounded-full bg-[#febc2e]" /><span className="h-3 w-3 rounded-full bg-[#28c840]" /><span className="flex-1 text-center text-xs opacity-60">{title}</span></div>
          <pre className="font-mono text-sm leading-relaxed">{highlighted}</pre>
        </div>
      </div>
      <Card className="space-y-3"><Textarea value={code} onChange={(e) => setCode(e.target.value)} rows={8} className="font-mono text-xs" />
        <Field label="Title"><Input value={title} onChange={(e) => setTitle(e.target.value)} /></Field>
        <div className="grid grid-cols-2 gap-1">{(Object.keys(THEMES) as Theme[]).map((t) => <Button key={t} size="sm" variant={t === theme ? 'default' : 'outline'} onClick={() => setTheme(t)}>{t}</Button>)}</div>
        <Label>Padding {pad}px</Label><Slider min={16} max={96} value={[pad]} onValueChange={([v]) => setPad(v)} />
        <Button className="w-full" onClick={render}><Download className="mr-2 h-4 w-4" />Export PNG</Button></Card>
    </div>
  );
}

/* ---------------- Morse ---------------- */
const MORSE: Record<string, string> = { A: '.-', B: '-...', C: '-.-.', D: '-..', E: '.', F: '..-.', G: '--.', H: '....', I: '..', J: '.---', K: '-.-', L: '.-..', M: '--', N: '-.', O: '---', P: '.--.', Q: '--.-', R: '.-.', S: '...', T: '-', U: '..-', V: '...-', W: '.--', X: '-..-', Y: '-.--', Z: '--..', '0': '-----', '1': '.----', '2': '..---', '3': '...--', '4': '....-', '5': '.....', '6': '-....', '7': '--...', '8': '---..', '9': '----.', '.': '.-.-.-', ',': '--..--', '?': '..--..', '!': '-.-.--', '/': '-..-.', '@': '.--.-.' };
const REV = Object.fromEntries(Object.entries(MORSE).map(([k, v]) => [v, k]));
export function MorseCode() {
  const [t, setT] = useState('SOS HELP');
  const isMorse = /^[.\\-/\\s]+$/.test(t.trim());
  const out = isMorse ? t.trim().split(/\\s*\\/\\s*|\\s{3,}/).map((w) => w.split(/\\s+/).map((c) => REV[c] ?? '?').join('')).join(' ') : t.toUpperCase().split(' ').map((w) => [...w].map((c) => MORSE[c] ?? '').filter(Boolean).join(' ')).join(' / ');
  const play = async () => {
    const morse = isMorse ? t : out, ac = new AudioContext(); if (ac.state === 'suspended') await ac.resume(); const u = 0.08; let time = ac.currentTime;
    for (const ch of morse) {
      if (ch === '.' || ch === '-') { const o = ac.createOscillator(); o.frequency.value = 650; o.connect(ac.destination); o.start(time); time += ch === '.' ? u : u * 3; o.stop(time); time += u; }
      else time += u * 2;
    }
  };
  return <div className="space-y-3"><p className="text-sm text-muted-foreground">Type text or Morse (use / between words). Detected: <b>{isMorse ? 'Morse → text' : 'text → Morse'}</b></p>
    <Textarea value={t} onChange={(e) => setT(e.target.value)} rows={4} className="font-mono" /><Out value={out} rows={4} /><Button variant="outline" onClick={play}><Play className="mr-1 h-4 w-4" />Play sound</Button></div>;
}

/* ---------------- Readability ---------------- */
const syl = (w: string) => { w = w.toLowerCase().replace(/[^a-z]/g, ''); if (w.length <= 3) return 1; w = w.replace(/(?:[^laeiouy]es|ed|[^laeiouy]e)$/, '').replace(/^y/, ''); return Math.max(1, (w.match(/[aeiouy]{1,2}/g) ?? []).length); };
export function ReadabilityChecker() {
  const [t, setT] = useState('The mitochondria is the powerhouse of the cell. It produces energy through a process called cellular respiration, which converts glucose into usable ATP molecules.');
  const s = useMemo(() => {
    const sentences = t.split(/[.!?]+/).filter((x) => x.trim()), words: string[] = t.match(/[A-Za-z']+/g) ?? [];
    const sy = words.reduce((a: number, w) => a + syl(w), 0), W = words.length || 1, S = sentences.length || 1;
    const fre = 206.835 - 1.015 * (W / S) - 84.6 * (sy / W), fk = 0.39 * (W / S) + 11.8 * (sy / W) - 15.59;
    const complex = words.filter((w) => syl(w) >= 3).length, fog = 0.4 * (W / S + 100 * (complex / W));
    const long = sentences.filter((x) => (x.match(/[A-Za-z']+/g) ?? []).length > 25);
    const passive = (t.match(/\\b(is|are|was|were|be|been|being)\\s+\\w+ed\\b/gi) ?? []).length;
    return { fre, fk, fog, W, S, long, passive, adverbs: (t.match(/\\b\\w+ly\\b/gi) ?? []).length };
  }, [t]);
  const label = s.fre >= 70 ? 'Easy' : s.fre >= 50 ? 'Fairly difficult' : s.fre >= 30 ? 'Difficult (college)' : 'Very difficult';
  return (
    <div className="grid gap-4 md:grid-cols-[1fr_300px]">
      <Textarea value={t} onChange={(e) => setT(e.target.value)} className="min-h-[220px] md:min-h-[420px]" />
      <Card><p className="text-4xl font-bold">{Math.round(s.fre)}</p><p className="mb-3 text-sm text-muted-foreground">Flesch reading ease · {label}</p>
        <Row k="Grade level (Flesch-Kincaid)" v={s.fk.toFixed(1)} /><Row k="Gunning Fog" v={s.fog.toFixed(1)} /><Row k="Words / sentences" v={s.W + ' / ' + s.S} />
        <Row k="Very long sentences" v={String(s.long.length)} /><Row k="Passive voice (approx.)" v={String(s.passive)} /><Row k="Adverbs" v={String(s.adverbs)} /></Card>
    </div>
  );
}

/* ---------------- Text to speech ---------------- */
export function TextToSpeech() {
  const [t, setT] = useState('Welcome to StudentKit. Paste your notes here and listen while you revise.');
  const [voices, setVoices] = useState<SpeechSynthesisVoice[]>([]);
  const [voice, setVoice] = useState(''), [rate, setRate] = useState(1), [pitch, setPitch] = useState(1);
  const [speaking, setSpeaking] = useState(false);
  useEffect(() => { const l = () => setVoices(speechSynthesis.getVoices()); l(); speechSynthesis.onvoiceschanged = l; return () => { speechSynthesis.cancel(); }; }, []);
  const speak = () => {
    speechSynthesis.cancel(); const u = new SpeechSynthesisUtterance(t);
    const v = voices.find((x) => x.name === voice); if (v) u.voice = v; u.rate = rate; u.pitch = pitch;
    u.onend = () => setSpeaking(false); setSpeaking(true); speechSynthesis.speak(u);
  };
  const bridgeSpeak = (window as any).AndroidBridge?.ttsSpeak;
  if (!('speechSynthesis' in window) || (voices.length === 0 && bridgeSpeak)) {
    if (!bridgeSpeak) return <Card>Speech synthesis unavailable on this device.</Card>;
    return (
      <div className="grid gap-4 md:grid-cols-[1fr_280px]">
        <Textarea value={t} onChange={(e) => setT(e.target.value)} className="min-h-[240px]" />
        <Card className="space-y-3">
          <Label>Speed {rate.toFixed(1)}x</Label>
          <Slider min={0.5} max={2} step={0.1} value={[rate]} onValueChange={([v]) => setRate(v)} />
          <Label>Pitch {pitch.toFixed(1)}</Label>
          <Slider min={0.5} max={2} step={0.1} value={[pitch]} onValueChange={([v]) => setPitch(v)} />
          <div className="flex gap-2">
            <Button className="flex-1" onClick={() => { setSpeaking(true); bridgeSpeak(t, rate, pitch); }}><Play className="mr-1 h-4 w-4" />Speak</Button>
            <Button variant="outline" onClick={() => { (window as any).AndroidBridge?.ttsStop?.(); setSpeaking(false); }}><Square className="h-4 w-4" /></Button>
          </div>
        </Card>
      </div>
    );
  }
  return (
    <div className="grid gap-4 md:grid-cols-[1fr_280px]">
      <Textarea value={t} onChange={(e) => setT(e.target.value)} className="min-h-[360px]" />
      <Card className="space-y-3">
        <Field label="Voice"><select value={voice} onChange={(e) => setVoice(e.target.value)} className="h-9 w-full rounded-md border bg-background px-2 text-sm"><option value="">Default</option>{voices.map((v) => <option key={v.name} value={v.name}>{v.name} ({v.lang})</option>)}</select></Field>
        <Label>Speed {rate.toFixed(1)}×</Label><Slider min={0.5} max={2} step={0.1} value={[rate]} onValueChange={([v]) => setRate(v)} />
        <Label>Pitch {pitch.toFixed(1)}</Label><Slider min={0.5} max={2} step={0.1} value={[pitch]} onValueChange={([v]) => setPitch(v)} />
        <div className="flex gap-2"><Button className="flex-1" onClick={speak}><Play className="mr-1 h-4 w-4" />{speaking ? 'Restart' : 'Speak'}</Button>
          <Button variant="outline" onClick={() => (speechSynthesis.paused ? speechSynthesis.resume() : speechSynthesis.pause())}><Pause className="h-4 w-4" /></Button>
          <Button variant="outline" onClick={() => { speechSynthesis.cancel(); setSpeaking(false); }}><Square className="h-4 w-4" /></Button></div>
      </Card>
    </div>
  );
}

/* ---------------- Speech to text ---------------- */
type SR = { lang: string; continuous: boolean; interimResults: boolean; start: () => void; stop: () => void; onresult: (e: { resultIndex: number; results: { isFinal: boolean; 0: { transcript: string } }[] & { length: number } }) => void; onend: () => void; onerror: (e: { error: string }) => void };
export function SpeechToText() {
  const [text, setText] = useStored('dictation', '');
  const [interim, setInterim] = useState(''), [on, setOn] = useState(false), [lang, setLang] = useState('en-IN');
  const rec = useRef<SR | null>(null);
  const Ctor = (window as unknown as { SpeechRecognition?: new () => SR; webkitSpeechRecognition?: new () => SR }).SpeechRecognition ?? (window as unknown as { webkitSpeechRecognition?: new () => SR }).webkitSpeechRecognition;
  const start = () => {
    if (!Ctor) return;
    const r = new Ctor(); r.lang = lang; r.continuous = true; r.interimResults = true;
    r.onresult = (e) => { let fin = '', tmp = ''; for (let i = e.resultIndex; i < e.results.length; i++) { const x = e.results[i]; if (x.isFinal) fin += x[0].transcript; else tmp += x[0].transcript; } if (fin) setText((p) => (p ? p + ' ' : '') + fin.trim()); setInterim(tmp); };
    r.onend = () => { setOn(false); setInterim(''); }; r.onerror = (e) => toast.error('Mic error: ' + e.error);
    r.start(); rec.current = r; setOn(true);
  };
  if (!Ctor) return <Card>Speech recognition needs Chrome, Edge or Safari.</Card>;
  return (
    <div className="space-y-3">
      <div className="flex flex-wrap items-center gap-2">
        <Button onClick={on ? () => rec.current?.stop() : start} variant={on ? 'destructive' : 'default'}>{on ? <><Square className="mr-1 h-4 w-4" />Stop</> : <><Mic className="mr-1 h-4 w-4" />Start dictation</>}</Button>
        <select value={lang} onChange={(e) => setLang(e.target.value)} className="h-9 rounded-md border bg-background px-2 text-sm">{[['en-IN', 'English (India)'], ['en-US', 'English (US)'], ['hi-IN', 'Hindi'], ['ta-IN', 'Tamil'], ['te-IN', 'Telugu'], ['mr-IN', 'Marathi'], ['bn-IN', 'Bengali'], ['es-ES', 'Spanish']].map(([v, l]) => <option key={v} value={v}>{l}</option>)}</select>
        {on && <span className="flex items-center gap-1 text-sm text-destructive"><span className="h-2 w-2 animate-pulse rounded-full bg-destructive" />Listening…</span>}
        <Button size="sm" variant="outline" className="ml-auto" onClick={() => download(text, 'dictation.txt')}>Download</Button><Button size="sm" variant="ghost" onClick={() => setText('')}>Clear</Button>
      </div>
      <Textarea value={text + (interim ? ' ' + interim : '')} onChange={(e) => setText(e.target.value)} className="min-h-[380px] text-base" placeholder="Your words appear here…" />
    </div>
  );
}

/* ---------------- Typing test ---------------- */
const PASSAGES = ['The quick brown fox jumps over the lazy dog while students prepare for their final examinations with focus and determination.', 'Algorithms are step by step procedures for solving problems. Efficient algorithms save time and memory, which matters at scale.', 'Practice makes progress. Typing faster means spending less time on assignments and more time understanding the concepts behind them.'];
export function TypingTest() {
  const [best, setBest] = useStored('typing-best', 0);
  const [text, setText] = useState(PASSAGES[0]), [typed, setTyped] = useState(''), [start, setStart] = useState<number | null>(null), [now, setNow] = useState(Date.now());
  const done = typed.length >= text.length;
  useEffect(() => { if (!start || done) return; const i = setInterval(() => setNow(Date.now()), 200); return () => clearInterval(i); }, [start, done]);
  const mins = start ? ((done ? now : Date.now()) - start) / 60000 : 0;
  const correct = [...typed].filter((c, i) => c === text[i]).length;
  const wpm = mins > 0 ? Math.round(correct / 5 / mins) : 0, acc = typed.length ? Math.round((correct / typed.length) * 100) : 100;
  useEffect(() => { if (done && wpm > best) { setBest(wpm); toast.success('New best: ' + wpm + ' WPM!'); } }, [done]); // eslint-disable-line react-hooks/exhaustive-deps
  const reset = () => { setText(PASSAGES[Math.floor(Math.random() * PASSAGES.length)]); setTyped(''); setStart(null); };
  return (
    <div className="space-y-4">
      <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">{[['WPM', wpm], ['Accuracy', acc + '%'], ['Time', Math.round(mins * 60) + 's'], ['Best', best + ' WPM']].map(([k, v]) => <Card key={k as string} className="p-4"><p className="text-xs text-muted-foreground">{k}</p><p className="text-2xl font-bold">{v}</p></Card>)}</div>
      <Card className="font-mono text-lg leading-relaxed">{[...text].map((c, i) => <span key={i} className={i < typed.length ? (typed[i] === c ? 'text-primary' : 'rounded bg-destructive/20 text-destructive') : i === typed.length ? 'border-b-2 border-primary' : 'text-muted-foreground'}>{c}</span>)}</Card>
      <Textarea autoFocus value={typed} disabled={done} onChange={(e) => { if (!start) setStart(Date.now()); setTyped(e.target.value.slice(0, text.length)); setNow(Date.now()); }} placeholder="Start typing to begin…" className="font-mono" onPaste={(e) => e.preventDefault()} />
      <Button variant="outline" onClick={reset}><RotateCcw className="mr-1 h-4 w-4" />New passage</Button>
    </div>
  );
}
`;export{e as default};