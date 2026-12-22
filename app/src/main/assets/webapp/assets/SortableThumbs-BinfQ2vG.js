var e=`import { DndContext, closestCenter, MouseSensor, TouchSensor, useSensor, useSensors, type DragEndEvent } from '@dnd-kit/core';
import { SortableContext, arrayMove, rectSortingStrategy, useSortable } from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';
import { X, RotateCw, FileText, ChevronLeft, ChevronRight } from 'lucide-react';

export type ThumbItem = { id: string; name: string; thumb?: string; rotation?: number };

function Thumb({
  item, index, total, onRemove, onRotate, onMove,
}: { item: ThumbItem; index: number; total: number; onRemove: () => void; onRotate?: () => void; onMove: (d: -1 | 1) => void }) {
  const { attributes, listeners, setNodeRef, transform, transition, isDragging } = useSortable({ id: item.id });
  return (
    <div
      ref={setNodeRef}
      style={{ transform: CSS.Transform.toString(transform), transition }}
      className={\`group relative select-none touch-manipulation rounded-lg border bg-card p-2 shadow-sm \${isDragging ? 'z-10 opacity-80 ring-2 ring-primary' : ''}\`}
      {...attributes}
      {...listeners}
    >
      <div className="flex aspect-[3/4] min-h-[140px] w-full items-center justify-center overflow-hidden rounded-md bg-muted">
        {item.thumb ? (
          <img src={item.thumb} alt={item.name} className="block max-h-full max-w-full object-contain transition-transform" style={{ transform: \`rotate(\${item.rotation ?? 0}deg)\` }} draggable={false} />
        ) : (
          <FileText className="h-8 w-8 text-muted-foreground" />
        )}
      </div>
      <div className="mt-1.5 flex items-center gap-1 text-xs">
        <span className="rounded bg-muted px-1.5 font-mono">{index + 1}</span>
        <span className="min-w-0 flex-1 truncate">{item.name}</span>
      </div>
      <div className="mt-1.5 flex items-center justify-between gap-1">
        <button type="button" disabled={index === 0} onPointerDown={(e) => e.stopPropagation()} onClick={() => onMove(-1)} className="flex h-8 w-8 items-center justify-center rounded border bg-background disabled:opacity-35" aria-label="Move earlier">
          <ChevronLeft className="h-3.5 w-3.5" />
        </button>
        {onRotate && (
          <button type="button" onPointerDown={(e) => e.stopPropagation()} onClick={onRotate} className="flex h-8 w-8 items-center justify-center rounded border bg-background" aria-label="Rotate">
            <RotateCw className="h-3.5 w-3.5" />
          </button>
        )}
        <button type="button" disabled={index === total - 1} onPointerDown={(e) => e.stopPropagation()} onClick={() => onMove(1)} className="flex h-8 w-8 items-center justify-center rounded border bg-background disabled:opacity-35" aria-label="Move later">
          <ChevronRight className="h-3.5 w-3.5" />
        </button>
        <button type="button" onPointerDown={(e) => e.stopPropagation()} onClick={onRemove} className="flex h-8 w-8 items-center justify-center rounded border bg-background text-destructive" aria-label="Remove">
          <X className="h-3.5 w-3.5" />
        </button>
      </div>
    </div>
  );
}

export default function SortableThumbs<T extends ThumbItem>({
  items, onChange, onRotate,
}: { items: T[]; onChange: (items: T[]) => void; onRotate?: (id: string) => void }) {
  const sensors = useSensors(
    useSensor(MouseSensor, { activationConstraint: { distance: 6 } }),
    useSensor(TouchSensor, { activationConstraint: { delay: 200, tolerance: 6 } }),
  );
  const onDragEnd = (e: DragEndEvent) => {
    if (!e.over || e.active.id === e.over.id) return;
    const from = items.findIndex((i) => i.id === e.active.id);
    const to = items.findIndex((i) => i.id === e.over!.id);
    onChange(arrayMove(items, from, to));
  };
  if (!items.length) return null;
  return (
    <DndContext sensors={sensors} collisionDetection={closestCenter} onDragEnd={onDragEnd}>
      <SortableContext items={items.map((i) => i.id)} strategy={rectSortingStrategy}>
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-4 md:grid-cols-5">
          {items.map((it, i) => (
            <Thumb
              key={it.id}
              item={it}
              index={i}
              total={items.length}
              onRemove={() => onChange(items.filter((x) => x.id !== it.id))}
              onRotate={onRotate ? () => onRotate(it.id) : undefined}
              onMove={(d) => {
                const target = i + d;
                if (target >= 0 && target < items.length) onChange(arrayMove(items, i, target));
              }}
            />
          ))}
        </div>
      </SortableContext>
    </DndContext>
  );
}
`;export{e as default};