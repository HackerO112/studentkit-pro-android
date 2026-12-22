var e=`import type { LucideIcon } from 'lucide-react';
import {
  Merge, Scissors, Images, LayoutGrid, Hash, Droplets, Eraser, Stamp, PenLine, FileImage, Minimize2, LockOpen, Lock,
  FileText, FileType2, FileOutput, BookOpen, Code2, BookMarked, Quote, ListOrdered, GraduationCap, CalendarCheck,
  ClipboardList, Timer, CalendarDays, Layers, StickyNote, ImageDown, RefreshCw, Brush, Signature, QrCode, UserSquare,
  Wand2, Braces, Regex, KeyRound, GitCompare, Type, CaseSensitive, PencilRuler,
  Send, Camera, FileCode2, KeySquare, Fingerprint, Binary, Link2, Clock, Palette, Paintbrush, SquareStack, Ruler, Database, Sheet,
  CalendarClock, ShieldCheck, Network, LockKeyhole, AlignLeft, Radio, BookOpenCheck, Volume2, Mic, Keyboard, Calculator,
  LineChart as LineChartIcon, Sigma, Grid3x3, BarChart3, Scale, Percent, ToggleLeft, Columns3, Flame, Hourglass, Wallet, PenTool,
  FileUser, Monitor, Pipette, Crop,
} from 'lucide-react';

export const CATEGORIES = ['PDF', 'Documents', 'Practical File', 'Study', 'Math', 'Images', 'Code', 'Text'] as const;
export type Category = (typeof CATEGORIES)[number];

export type Tool = {
  id: string;
  name: string;
  desc: string;
  category: Category;
  icon: LucideIcon;
  keywords?: string;
  related?: string[];
};

export const TOOLS: Tool[] = [
  { id: 'pdf-image-editor', name: 'PDF & Image Editor', desc: 'Edit text with matched colour, draw, whiteout, add images', category: 'PDF', icon: PencilRuler, keywords: 'edit modify change text color match whiteout annotate draw image photo' },
  { id: 'merge-pdf', name: 'Merge PDF', desc: 'Combine PDFs and images into one file', category: 'PDF', icon: Merge, keywords: 'join combine' },
  { id: 'split-pdf', name: 'Split PDF', desc: 'Extract page ranges or every page', category: 'PDF', icon: Scissors, keywords: 'extract separate' },
  { id: 'images-to-pdf', name: 'Images to PDF', desc: 'Photos & screenshots to one PDF', category: 'PDF', icon: Images, keywords: 'jpg png photo convert' },
  { id: 'organize-pdf', name: 'Organize Pages', desc: 'Reorder, rotate and delete pages', category: 'PDF', icon: LayoutGrid, keywords: 'rotate delete reorder sort' },
  { id: 'page-numbers', name: 'Add Page Numbers', desc: 'Number every page', category: 'PDF', icon: Hash },
  { id: 'watermark-pdf', name: 'Watermark PDF', desc: 'Stamp text across pages', category: 'PDF', icon: Droplets },
  { id: 'watermark-remover-pdf', name: 'PDF Watermark Remover', desc: 'Strip watermark layers from your PDFs', category: 'PDF', icon: Eraser, keywords: 'remove clean' },
  { id: 'stamp-pdf', name: 'Stamp PDF', desc: 'Place your saved stamps on pages', category: 'PDF', icon: Stamp, keywords: 'seal approve' },
  { id: 'sign-pdf', name: 'Sign PDF', desc: 'Draw or type a signature', category: 'PDF', icon: PenLine, keywords: 'signature esign' },
  { id: 'pdf-to-images', name: 'PDF to Images', desc: 'Export pages as PNG or JPG', category: 'PDF', icon: FileImage, keywords: 'jpg png convert' },
  { id: 'compress-pdf', name: 'Compress PDF', desc: 'Shrink file size for portals', category: 'PDF', icon: Minimize2, keywords: 'reduce size smaller' },
  { id: 'unlock-pdf', name: 'Unlock PDF', desc: 'Remove a password you know', category: 'PDF', icon: LockOpen, keywords: 'password decrypt' },
  { id: 'protect-pdf', name: 'Protect PDF', desc: 'Add a password to a PDF', category: 'PDF', icon: Lock, keywords: 'password encrypt secure' },
  { id: 'word-to-pdf', name: 'Word to PDF', desc: 'Convert DOCX files to PDF', category: 'Documents', icon: FileText, keywords: 'docx doc convert' },
  { id: 'pdf-to-word', name: 'PDF to Word', desc: 'Editable DOCX from a PDF', category: 'Documents', icon: FileType2, keywords: 'docx convert edit' },
  { id: 'pdf-to-text', name: 'PDF to Text', desc: 'Copy all text out of a PDF', category: 'Documents', icon: FileOutput, keywords: 'extract txt' },
  { id: 'practical-file', name: 'Practical File Builder', desc: 'Lab file with cover, index & experiments', category: 'Practical File', icon: BookOpen, keywords: 'lab record experiment' },
  { id: 'code-to-pdf', name: 'Code to PDF', desc: 'Programs with line numbers, print-ready', category: 'Practical File', icon: Code2, keywords: 'program print' },
  { id: 'cover-page', name: 'Cover Page Maker', desc: 'Assignment & project front pages', category: 'Practical File', icon: BookMarked, keywords: 'front title' },
  { id: 'citation', name: 'Citation Generator', desc: 'APA, MLA & IEEE references', category: 'Practical File', icon: Quote, keywords: 'reference bibliography' },
  { id: 'index-page', name: 'Index Page Maker', desc: 'Contents table for your file', category: 'Practical File', icon: ListOrdered, keywords: 'contents table' },
  { id: 'cgpa', name: 'CGPA Calculator', desc: 'SGPA per semester and overall CGPA', category: 'Study', icon: GraduationCap, keywords: 'sgpa gpa grades percentage' },
  { id: 'attendance', name: 'Attendance Calculator', desc: 'How many you can skip or must attend', category: 'Study', icon: CalendarCheck, keywords: 'bunk 75' },
  { id: 'assignments', name: 'Assignment Tracker', desc: 'Deadlines, subjects and progress', category: 'Study', icon: ClipboardList, keywords: 'deadline todo homework' },
  { id: 'pomodoro', name: 'Pomodoro Timer', desc: 'Focus sessions with a streak', category: 'Study', icon: Timer, keywords: 'focus timer' },
  { id: 'timetable', name: 'Timetable Maker', desc: 'Weekly class schedule', category: 'Study', icon: CalendarDays, keywords: 'schedule class' },
  { id: 'flashcards', name: 'Flashcards', desc: 'Decks you can flip and revise', category: 'Study', icon: Layers, keywords: 'revise memorize' },
  { id: 'notes', name: 'Quick Notes', desc: 'Autosaving notes', category: 'Study', icon: StickyNote },
  { id: 'image-compressor', name: 'Image Compressor & Resizer', desc: 'Shrink photos for upload limits', category: 'Images', icon: ImageDown, keywords: 'resize reduce kb' },
  { id: 'image-converter', name: 'Image Converter', desc: 'PNG, JPG and WEBP', category: 'Images', icon: RefreshCw, keywords: 'convert format' },
  { id: 'image-watermark-remover', name: 'Image Watermark Remover', desc: 'Brush over marks to erase them', category: 'Images', icon: Brush, keywords: 'remove erase clean' },
  { id: 'stamp-studio', name: 'Stamp Studio', desc: 'Design seals & stamps, place them anywhere', category: 'Images', icon: Stamp, keywords: 'seal stamp maker' },
  { id: 'signature-maker', name: 'Signature Maker', desc: 'Transparent PNG signature', category: 'Images', icon: Signature, keywords: 'sign' },
  { id: 'qr-code', name: 'QR Code Generator', desc: 'Links, text and Wi-Fi QR codes', category: 'Images', icon: QrCode },
  { id: 'passport-photo', name: 'Passport Photo Maker', desc: 'Crop to size and print a sheet', category: 'Images', icon: UserSquare, keywords: 'id photo' },
  { id: 'background-remover', name: 'Background Remover', desc: 'Remove plain backgrounds', category: 'Images', icon: Wand2, keywords: 'transparent' },
  { id: 'json-formatter', name: 'JSON Formatter', desc: 'Beautify, minify and validate', category: 'Code', icon: Braces },
  { id: 'regex-tester', name: 'Regex Tester', desc: 'Live matches and groups', category: 'Code', icon: Regex },
  { id: 'password-generator', name: 'Password Generator', desc: 'Strong random passwords', category: 'Code', icon: KeyRound },
  { id: 'text-compare', name: 'Text Compare', desc: 'Line-by-line differences', category: 'Text', icon: GitCompare, keywords: 'diff' },
  { id: 'word-counter', name: 'Word Counter', desc: 'Words, characters, reading time', category: 'Text', icon: Type },
  { id: 'case-converter', name: 'Case Converter', desc: 'UPPER, lower, Title, camelCase', category: 'Text', icon: CaseSensitive },
  // ---- Pro tools students usually pay for ----
  { id: 'api-tester', name: 'API Tester', desc: 'Send HTTP requests. Postman alternative', category: 'Code', icon: Send, keywords: 'postman rest http request insomnia pro' },
  { id: 'code-playground', name: 'Code Playground', desc: 'Live HTML/CSS/JS with console. CodePen alternative', category: 'Code', icon: Code2, keywords: 'codepen jsfiddle html css javascript run pro' },
  { id: 'code-image', name: 'Code Screenshot', desc: 'Beautiful code images. Carbon/ray.so alternative', category: 'Code', icon: Camera, keywords: 'carbon rayso snippet image share pro' },
  { id: 'markdown-editor', name: 'Markdown Editor', desc: 'Live preview, export & print. Typora alternative', category: 'Code', icon: FileCode2, keywords: 'typora md notes readme pro' },
  { id: 'jwt-decoder', name: 'JWT Decoder', desc: 'Inspect token header & payload', category: 'Code', icon: KeySquare, keywords: 'token auth pro' },
  { id: 'hash-generator', name: 'Hash Generator', desc: 'SHA-1, SHA-256, SHA-512', category: 'Code', icon: Fingerprint, keywords: 'sha checksum crypto pro' },
  { id: 'base64', name: 'Base64 Encode/Decode', desc: 'Unicode-safe Base64', category: 'Code', icon: Binary, keywords: 'encode decode pro' },
  { id: 'url-encoder', name: 'URL Encoder', desc: 'Encode / decode URL components', category: 'Code', icon: Link2, keywords: 'percent encode pro' },
  { id: 'uuid-generator', name: 'UUID Generator', desc: 'Bulk random v4 UUIDs', category: 'Code', icon: Hash, keywords: 'guid id pro' },
  { id: 'timestamp', name: 'Timestamp Converter', desc: 'Unix time ↔ dates', category: 'Code', icon: Clock, keywords: 'epoch unix date pro' },
  { id: 'base-converter', name: 'Number Base Converter', desc: 'Binary, octal, decimal, hex', category: 'Code', icon: Binary, keywords: 'binary hex octal pro' },
  { id: 'text-binary', name: 'Text ↔ Binary', desc: 'Text to binary, hex & bytes', category: 'Code', icon: Binary, keywords: 'ascii utf8 pro' },
  { id: 'color-converter', name: 'Color Converter', desc: 'HEX, RGB, HSL & shades', category: 'Code', icon: Palette, keywords: 'colour hex rgb hsl pro' },
  { id: 'gradient', name: 'CSS Gradient Generator', desc: 'Visual gradients, copy CSS', category: 'Code', icon: Paintbrush, keywords: 'css background pro' },
  { id: 'box-shadow', name: 'Box Shadow Generator', desc: 'Tune shadows, copy CSS', category: 'Code', icon: SquareStack, keywords: 'css shadow pro' },
  { id: 'css-units', name: 'CSS Unit Converter', desc: 'px ↔ rem, vw, pt', category: 'Code', icon: Ruler, keywords: 'rem em px pro' },
  { id: 'sql-formatter', name: 'SQL Formatter', desc: 'Readable SQL queries', category: 'Code', icon: Database, keywords: 'query dbms beautify pro' },
  { id: 'csv-json', name: 'CSV ↔ JSON', desc: 'Convert data both ways', category: 'Code', icon: Sheet, keywords: 'excel convert data pro' },
  { id: 'json-to-ts', name: 'JSON to TypeScript', desc: 'Generate interfaces from JSON', category: 'Code', icon: Braces, keywords: 'types interface pro' },
  { id: 'cron', name: 'Cron Explainer', desc: 'Cron expressions in plain English', category: 'Code', icon: CalendarClock, keywords: 'schedule crontab pro' },
  { id: 'chmod', name: 'Chmod Calculator', desc: 'Linux file permissions', category: 'Code', icon: ShieldCheck, keywords: 'linux unix permission pro' },
  { id: 'subnet', name: 'IP Subnet Calculator', desc: 'CIDR, mask, host range', category: 'Code', icon: Network, keywords: 'networking cidr ip computer networks pro' },
  { id: 'text-encrypt', name: 'Text Encrypt / Decrypt', desc: 'AES-256 password-protected notes', category: 'Code', icon: LockKeyhole, keywords: 'aes secret cipher pro' },
  { id: 'lorem', name: 'Lorem Ipsum Generator', desc: 'Placeholder paragraphs', category: 'Text', icon: AlignLeft, keywords: 'dummy text pro' },
  { id: 'slug', name: 'Slug Generator', desc: 'URL & filename-safe text', category: 'Text', icon: Link2, keywords: 'kebab snake pro' },
  { id: 'morse', name: 'Morse Code Translator', desc: 'Text ↔ Morse with sound', category: 'Text', icon: Radio, keywords: 'morse pro' },
  { id: 'readability', name: 'Readability Checker', desc: 'Grade level & clarity. Hemingway alternative', category: 'Text', icon: BookOpenCheck, keywords: 'hemingway grammarly writing score pro' },
  { id: 'text-to-speech', name: 'Text to Speech', desc: 'Listen to notes. NaturalReader alternative', category: 'Text', icon: Volume2, keywords: 'tts read aloud speechify pro' },
  { id: 'speech-to-text', name: 'Speech to Text', desc: 'Dictate in many languages. Otter alternative', category: 'Text', icon: Mic, keywords: 'dictation voice typing transcribe otter pro' },
  { id: 'typing-test', name: 'Typing Speed Test', desc: 'WPM & accuracy with best score', category: 'Text', icon: Keyboard, keywords: 'typing wpm practice pro' },
  { id: 'scientific-calc', name: 'Scientific Calculator', desc: 'Trig, logs, factorials, history', category: 'Math', icon: Calculator, keywords: 'calculator casio pro' },
  { id: 'graphing', name: 'Graphing Calculator', desc: 'Plot functions. Desmos alternative', category: 'Math', icon: LineChartIcon, keywords: 'desmos plot graph function pro' },
  { id: 'equation-solver', name: 'Equation Solver', desc: 'Quadratic & linear systems. Symbolab alternative', category: 'Math', icon: Sigma, keywords: 'symbolab photomath solve quadratic pro' },
  { id: 'matrix', name: 'Matrix Calculator', desc: 'Determinant, inverse, multiply', category: 'Math', icon: Grid3x3, keywords: 'linear algebra pro' },
  { id: 'statistics', name: 'Statistics Calculator', desc: 'Mean, median, SD, quartiles', category: 'Math', icon: BarChart3, keywords: 'mean median mode standard deviation pro' },
  { id: 'unit-converter', name: 'Unit Converter', desc: '10 categories of units', category: 'Math', icon: Scale, keywords: 'convert length mass temperature pro' },
  { id: 'percentage', name: 'Percentage Calculator', desc: 'Percent of, change & marks', category: 'Math', icon: Percent, keywords: 'percent marks pro' },
  { id: 'prime-factor', name: 'Prime Factorizer', desc: 'Factors, divisors, GCD & LCM', category: 'Math', icon: Hash, keywords: 'hcf lcm gcd prime pro' },
  { id: 'truth-table', name: 'Truth Table Generator', desc: 'Boolean logic, minterms', category: 'Math', icon: ToggleLeft, keywords: 'digital logic boolean kmap pro' },
  { id: 'kanban', name: 'Kanban Board', desc: 'To do / Doing / Done. Trello alternative', category: 'Study', icon: Columns3, keywords: 'trello notion tasks board pro' },
  { id: 'habits', name: 'Habit Tracker', desc: 'Daily habits with streaks', category: 'Study', icon: Flame, keywords: 'streak routine pro' },
  { id: 'exam-countdown', name: 'Exam Countdown', desc: 'Live countdowns to every exam', category: 'Study', icon: Hourglass, keywords: 'timer exam date pro' },
  { id: 'budget', name: 'Student Budget Tracker', desc: 'Monthly spending & limits', category: 'Study', icon: Wallet, keywords: 'expense money finance pro' },
  { id: 'whiteboard', name: 'Whiteboard', desc: 'Sketch & explain. Miro alternative', category: 'Study', icon: PenTool, keywords: 'miro draw sketch board pro' },
  { id: 'resume', name: 'Resume Builder', desc: 'Clean A4 resume to PDF. Zety alternative', category: 'Practical File', icon: FileUser, keywords: 'cv zety resume job internship pro' },
  { id: 'screen-recorder', name: 'Screen Recorder', desc: 'Record demos, no watermark. Loom alternative', category: 'Images', icon: Monitor, keywords: 'loom record screen video pro' },
  { id: 'audio-recorder', name: 'Voice Recorder', desc: 'Record lectures & vivas', category: 'Images', icon: Mic, keywords: 'audio record pro' },
  { id: 'palette', name: 'Palette Extractor', desc: 'Pull colours from any image', category: 'Images', icon: Pipette, keywords: 'colour palette coolors pro' },
  { id: 'image-cropper', name: 'Image Cropper', desc: 'Crop, rotate & flip', category: 'Images', icon: Crop, keywords: 'crop rotate pro' },
  { id: 'svg-to-png', name: 'SVG to PNG', desc: 'Rasterise SVG at any scale', category: 'Images', icon: FileImage, keywords: 'vector convert pro' },
];

export const toolById = (id: string) => TOOLS.find((t) => t.id === id);

const RELATED: Record<string, string[]> = {
  'merge-pdf': ['organize-pdf', 'compress-pdf', 'page-numbers'],
  'images-to-pdf': ['image-compressor', 'merge-pdf', 'compress-pdf'],
  'stamp-pdf': ['stamp-studio', 'sign-pdf', 'watermark-pdf'],
  'stamp-studio': ['stamp-pdf', 'signature-maker', 'sign-pdf'],
  'sign-pdf': ['signature-maker', 'stamp-pdf', 'merge-pdf'],
  'practical-file': ['code-to-pdf', 'cover-page', 'index-page'],
  'attendance': ['cgpa', 'timetable', 'assignments'],
};

export function relatedTools(t: Tool) {
  const ids = RELATED[t.id] ?? TOOLS.filter((x) => x.category === t.category && x.id !== t.id).map((x) => x.id);
  return ids.slice(0, 3).map(toolById).filter(Boolean) as Tool[];
}

export function searchTools(q: string) {
  const s = q.trim().toLowerCase();
  if (!s) return TOOLS;
  const terms = s.split(/\\s+/);
  return TOOLS.filter((t) => {
    const hay = \`\${t.name} \${t.desc} \${t.category} \${t.keywords ?? ''}\`.toLowerCase();
    return terms.every((x) => hay.includes(x));
  });
}
`;export{e as default};