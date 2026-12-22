var e=`import * as pdfjs from 'pdfjs-dist';
import workerUrl from 'pdfjs-dist/build/pdf.worker.min.mjs?url';
import JSZip from 'jszip';

pdfjs.GlobalWorkerOptions.workerSrc = workerUrl;

export type PdfDoc = pdfjs.PDFDocumentProxy;

export async function fileBytes(f: Blob) {
  return new Uint8Array(await f.arrayBuffer());
}

let inProcessWorkerPromise: Promise<void> | null = null;
async function ensureInProcessPdfWorker() {
  const g = globalThis as { pdfjsWorker?: unknown };
  if (g.pdfjsWorker) return;
  if (!inProcessWorkerPromise) {
    inProcessWorkerPromise = import('pdfjs-dist/build/pdf.worker.min.mjs').then((mod) => {
      g.pdfjsWorker = mod;
    });
  }
  await inProcessWorkerPromise;
}

export async function openPdf(data: Uint8Array, password?: string): Promise<PdfDoc> {
  const isApk = typeof window !== 'undefined' && Boolean((window as { AndroidBridge?: unknown }).AndroidBridge);
  if (isApk) {
    await ensureInProcessPdfWorker();
    return pdfjs.getDocument({ data: data.slice(), password }).promise;
  }
  try {
    return await pdfjs.getDocument({ data: data.slice(), password }).promise;
  } catch (e) {
    if ((e as Error)?.name === 'PasswordException') throw e;
    await ensureInProcessPdfWorker();
    return pdfjs.getDocument({ data: data.slice(), password }).promise;
  }
}

export async function renderPage(doc: PdfDoc, n: number, scale: number) {
  const page = await doc.getPage(n);
  const vp = page.getViewport({ scale });
  const canvas = document.createElement('canvas');
  canvas.width = Math.ceil(vp.width);
  canvas.height = Math.ceil(vp.height);
  const ctx = canvas.getContext('2d')!;
  ctx.fillStyle = '#fff';
  ctx.fillRect(0, 0, canvas.width, canvas.height);
  await page.render({ canvasContext: ctx, viewport: vp }).promise;
  return canvas;
}

export async function renderPageToWidth(doc: PdfDoc, n: number, width: number) {
  const page = await doc.getPage(n);
  const base = page.getViewport({ scale: 1 });
  return renderPage(doc, n, width / base.width);
}

export async function pdfThumb(file: Blob, width = 220) {
  const doc = await openPdf(await fileBytes(file));
  const c = await renderPageToWidth(doc, 1, width);
  return c.toDataURL('image/jpeg', 0.7);
}

export function canvasToBlob(c: HTMLCanvasElement, type = 'image/png', q = 0.92): Promise<Blob> {
  return new Promise((res, rej) => c.toBlob((b) => (b ? res(b) : rej(new Error('Could not encode image'))), type, q));
}

export function loadImage(src: string): Promise<HTMLImageElement> {
  return new Promise((res, rej) => {
    const img = new Image();
    img.onload = async () => {
      if (typeof img.decode === 'function') {
        await img.decode().catch(() => {});
      }
      res(img);
    };
    img.onerror = () => rej(new Error('Could not read image'));
    img.src = src;
  });
}

export const isImageFile = (f: File) =>
  f.type.startsWith('image/') || /\\.(png|jpe?g|webp|gif|bmp|svg|heic|avif)$/i.test(f.name || '');

export async function fileToImage(f: Blob) {
  const url = URL.createObjectURL(f);
  try {
    return await loadImage(url);
  } catch {
    const dataUrl = await readAsDataUrl(f);
    return await loadImage(dataUrl);
  } finally {
    setTimeout(() => URL.revokeObjectURL(url), 500);
  }
}

export async function fileToPreviewUrl(f: Blob, maxEdge = 0): Promise<string> {
  if (!maxEdge) return readAsDataUrl(f);
  const img = await fileToImage(f);
  const w0 = img.naturalWidth || img.width || 1;
  const h0 = img.naturalHeight || img.height || 1;
  const s = Math.min(1, maxEdge / Math.max(w0, h0));
  const c = document.createElement('canvas');
  c.width = Math.max(1, Math.round(w0 * s));
  c.height = Math.max(1, Math.round(h0 * s));
  c.getContext('2d')!.drawImage(img, 0, 0, c.width, c.height);
  return c.toDataURL('image/png');
}

export function readAsDataUrl(f: Blob): Promise<string> {
  return new Promise((res, rej) => {
    const r = new FileReader();
    r.onload = () => res(r.result as string);
    r.onerror = rej;
    r.readAsDataURL(f);
  });
}

export function dataUrlBytes(dataUrl: string) {
  const b = atob(dataUrl.split(',')[1]);
  const out = new Uint8Array(b.length);
  for (let i = 0; i < b.length; i++) out[i] = b.charCodeAt(i);
  return out;
}

export function download(data: Blob | Uint8Array | string, name: string, type = 'application/octet-stream') {
  const mime = data instanceof Blob && data.type ? data.type : typeof data === 'string' ? 'text/plain' : type;
  const blob =
    data instanceof Blob ? data : typeof data === 'string' ? new Blob([data], { type: 'text/plain' }) : new Blob([data as BlobPart], { type: mime });
  const bridge = (window as unknown as { AndroidBridge?: {
    beginSave?: (n: string, m: string) => string;
    appendSaveChunk?: (id: string, b64: string) => void;
    finishSave?: (id: string) => void;
  } }).AndroidBridge;
  if (bridge?.beginSave && bridge.appendSaveChunk && bridge.finishSave) {
    const saveId = bridge.beginSave(name, mime);
    const CHUNK = 196608;
    (async () => {
      try {
        for (let offset = 0; offset < blob.size; offset += CHUNK) {
          const slice = blob.slice(offset, offset + CHUNK);
          const dataUrl = await readAsDataUrl(slice);
          const b64 = dataUrl.slice(dataUrl.indexOf(',') + 1);
          bridge.appendSaveChunk!(saveId, b64);
        }
        bridge.finishSave!(saveId);
      } catch {
        // Ignore cancelled write
      }
    })();
    return;
  }
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = name;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 4000);
}

export async function downloadZip(files: { name: string; data: Blob | Uint8Array }[], zipName: string) {
  if (files.length === 1) return download(files[0].data, files[0].name, 'application/pdf');
  const zip = new JSZip();
  files.forEach((f) => zip.file(f.name, f.data));
  download(await zip.generateAsync({ type: 'blob' }), zipName);
}

export const baseName = (n: string) => n.replace(/\\.[^.]+$/, '');

export function parseRanges(input: string, max: number): number[][] {
  return input
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean)
    .map((part) => {
      const [a, b] = part.split('-').map((x) => parseInt(x.trim(), 10));
      const start = Math.max(1, Math.min(max, a || 1));
      const end = Math.max(start, Math.min(max, isNaN(b) ? start : b));
      return Array.from({ length: end - start + 1 }, (_, i) => start + i);
    });
}
`;export{e as default};