var e=`import { lazy, type ComponentType, type LazyExoticComponent } from 'react';

type Mod = Record<string, unknown>;
const pick = (loader: () => Promise<Mod>, name: string) =>
  lazy(() => loader().then((m) => ({ default: m[name] as ComponentType })));

const pdfCore = () => import('./pdfCore');
const pdfMore = () => import('./pdfMore');
const stamps = () => import('./stamps');
const docs = () => import('./docs');
const practical = () => import('./practical');
const study = () => import('./study');
const images = () => import('./images');
const code = () => import('./code');
const editor = () => import('./editor');
const dev = () => import('./dev');
const math = () => import('./math');
const creative = () => import('./creative');
const prod = () => import('./productivity');

const PRO: [string, () => Promise<Mod>, string][] = [
  ['base64', dev, 'Base64Tool'], ['url-encoder', dev, 'UrlEncoder'], ['jwt-decoder', dev, 'JwtDecoder'], ['hash-generator', dev, 'HashGenerator'],
  ['uuid-generator', dev, 'UuidGenerator'], ['timestamp', dev, 'TimestampConverter'], ['base-converter', dev, 'BaseConverter'], ['color-converter', dev, 'ColorConverter'],
  ['gradient', dev, 'GradientGenerator'], ['box-shadow', dev, 'BoxShadowGenerator'], ['css-units', dev, 'CssUnitConverter'], ['sql-formatter', dev, 'SqlFormatter'],
  ['csv-json', dev, 'CsvJson'], ['json-to-ts', dev, 'JsonToTs'], ['cron', dev, 'CronExplainer'], ['lorem', dev, 'LoremIpsum'], ['slug', dev, 'SlugGenerator'],
  ['api-tester', dev, 'ApiTester'], ['text-binary', dev, 'TextBinary'], ['chmod', dev, 'ChmodCalculator'], ['subnet', dev, 'SubnetCalculator'], ['text-encrypt', dev, 'TextEncrypt'],
  ['scientific-calc', math, 'ScientificCalculator'], ['graphing', math, 'GraphingCalculator'], ['equation-solver', math, 'EquationSolver'], ['matrix', math, 'MatrixCalculator'],
  ['statistics', math, 'StatisticsCalculator'], ['unit-converter', math, 'UnitConverter'], ['percentage', math, 'PercentageCalculator'], ['prime-factor', math, 'PrimeFactor'], ['truth-table', math, 'TruthTable'],
  ['markdown-editor', creative, 'MarkdownPreview'], ['code-playground', creative, 'CodePlayground'], ['code-image', creative, 'CodeImage'], ['morse', creative, 'MorseCode'],
  ['readability', creative, 'ReadabilityChecker'], ['text-to-speech', creative, 'TextToSpeech'], ['speech-to-text', creative, 'SpeechToText'], ['typing-test', creative, 'TypingTest'],
  ['kanban', prod, 'KanbanBoard'], ['habits', prod, 'HabitTracker'], ['exam-countdown', prod, 'ExamCountdown'], ['budget', prod, 'BudgetTracker'], ['whiteboard', prod, 'Whiteboard'],
  ['resume', prod, 'ResumeBuilder'], ['screen-recorder', prod, 'ScreenRecorder'], ['audio-recorder', prod, 'AudioRecorder'], ['palette', prod, 'PaletteExtractor'],
  ['image-cropper', prod, 'ImageCropper'], ['svg-to-png', prod, 'SvgToPng'],
];

export const TOOL_COMPONENTS: Record<string, LazyExoticComponent<ComponentType>> = {
  'pdf-image-editor': pick(editor, 'PdfImageEditor'),
  'merge-pdf': pick(pdfCore, 'MergePdf'),
  'split-pdf': pick(pdfCore, 'SplitPdf'),
  'images-to-pdf': pick(pdfCore, 'ImagesToPdf'),
  'organize-pdf': pick(pdfCore, 'OrganizePdf'),
  'pdf-to-images': pick(pdfCore, 'PdfToImages'),
  'page-numbers': pick(pdfMore, 'PageNumbers'),
  'watermark-pdf': pick(pdfMore, 'WatermarkPdf'),
  'watermark-remover-pdf': pick(pdfMore, 'WatermarkRemoverPdf'),
  'compress-pdf': pick(pdfMore, 'CompressPdf'),
  'unlock-pdf': pick(pdfMore, 'UnlockPdf'),
  'protect-pdf': pick(pdfMore, 'ProtectPdf'),
  'stamp-pdf': pick(stamps, 'StampPdf'),
  'sign-pdf': pick(stamps, 'SignPdf'),
  'stamp-studio': pick(stamps, 'StampStudio'),
  'signature-maker': pick(stamps, 'SignatureMaker'),
  'word-to-pdf': pick(docs, 'WordToPdf'),
  'pdf-to-word': pick(docs, 'PdfToWord'),
  'pdf-to-text': pick(docs, 'PdfToText'),
  'practical-file': pick(practical, 'PracticalFile'),
  'code-to-pdf': pick(practical, 'CodeToPdf'),
  'cover-page': pick(practical, 'CoverPage'),
  citation: pick(practical, 'Citation'),
  'index-page': pick(practical, 'IndexPage'),
  cgpa: pick(study, 'CgpaCalculator'),
  attendance: pick(study, 'AttendanceCalculator'),
  assignments: pick(study, 'AssignmentTracker'),
  pomodoro: pick(study, 'PomodoroTimer'),
  timetable: pick(study, 'TimetableMaker'),
  flashcards: pick(study, 'Flashcards'),
  notes: pick(study, 'QuickNotes'),
  'image-compressor': pick(images, 'ImageCompressor'),
  'image-converter': pick(images, 'ImageConverter'),
  'image-watermark-remover': pick(images, 'ImageWatermarkRemover'),
  'qr-code': pick(images, 'QrCodeGenerator'),
  'passport-photo': pick(images, 'PassportPhoto'),
  'background-remover': pick(images, 'BackgroundRemover'),
  'json-formatter': pick(code, 'JsonFormatter'),
  'regex-tester': pick(code, 'RegexTester'),
  'password-generator': pick(code, 'PasswordGenerator'),
  'text-compare': pick(code, 'TextCompare'),
  'word-counter': pick(code, 'WordCounter'),
  'case-converter': pick(code, 'CaseConverter'),
  ...Object.fromEntries(PRO.map(([id, l, n]) => [id, pick(l, n)])),
};
`;export{e as default};