import {
  Component,
  DestroyRef,
  ElementRef,
  afterNextRender,
  computed,
  effect,
  inject,
  input,
  output,
  signal,
  untracked,
} from '@angular/core';
import { DecimalPipe, formatNumber } from '@angular/common';
import { categoryName } from '../../categories';
import {
  Edge,
  Field,
  Slice,
  leastHeight,
  insetOf,
  layStones,
  layField,
  wavePath,
} from './promenade.geometry';

const LAY_DURATION = 900;

@Component({
  selector: 'app-promenade',
  imports: [DecimalPipe],
  templateUrl: './promenade.component.html',
  styleUrl: './promenade.component.scss',
})
export class PromenadeComponent {
  /** Null draws an even pavement with no meaning, for loading and signed-out pages. */
  slices = input<Slice[] | null>(null);
  income = input(0);
  selected = input<string | null>(null);
  hidden = input(false);
  picked = output<string>();

  readonly name = categoryName;

  pointed = signal<string | null>(null);
  private size = signal({ width: 0, height: 0, growing: false });
  private field = signal<Field | null>(null);
  private frame = 0;

  labelled = computed(() => !!this.slices()?.length);
  private meaningful = computed(
    () => this.slices() !== null && (this.labelled() || this.income() > 0),
  );
  spent = computed(() =>
    (this.slices() ?? []).reduce((sum, { value }) => sum + value, 0),
  );
  /** The balance in words, because the white alone does not say what it is. */
  legend = computed(() => {
    if (!this.meaningful()) {
      return null;
    }
    const left = this.income() - this.spent();
    const amount = this.hidden()
      ? '••••'
      : formatNumber(Math.abs(left), 'pt-BR', '1.2-2');
    if (left < 0) {
      const over = `Saiu ${amount} a mais do que entrou`;
      return this.field()?.exact === false
        ? `${over}. O branco só separa as ondas.`
        : over;
    }
    return this.field()?.exact === false
      ? `Ficou ${amount} (branco fora de escala)`
      : `Em branco, ficou ${amount} (${percent(left, this.income())})`;
  });
  row = computed(() => (this.size().width < 560 ? 44 : 52));
  labelWidth = computed(() => (this.size().width < 560 ? 164 : 180));
  length = computed(() =>
    this.labelled()
      ? this.size().width - this.labelWidth() - 14
      : this.size().width,
  );

  private target = computed(() => {
    const { width, height, growing } = this.size();
    if (width === 0) {
      return null;
    }
    const slices = this.slices();
    if (slices === null || !this.meaningful()) {
      const even = Array.from({ length: 5 }, (_, index) => ({
        key: `even-${index}`,
        value: 1,
      }));
      return layField(even, 10, width, height, 0);
    }
    const row = this.row();
    let fitting = Math.max(height, leastHeight(slices.length, width, row));
    const tallest = growing ? fitting * 1.25 : fitting;
    let field = layField(slices, this.income(), width, fitting, row);
    while (!field.exact && fitting + 10 <= tallest) {
      fitting += 10;
      field = layField(slices, this.income(), width, fitting, row);
    }
    return field;
  });

  drawing = computed(() => {
    const field = this.field();
    if (!field) {
      return null;
    }
    const { width, height, inset, waves } = field;
    const length = this.length();
    const swell = {
      width: this.labelled() ? length : width * 2.4,
      amplitude: insetOf(width) * 0.62,
    };
    const flat = (y: number): Edge => ({ left: y, right: y });
    const shaped = waves.map(({ key, thickness, left, right }, index) => {
      const half = Math.max(thickness, 1.5) / 2;
      const top = { left: left - half, right: right - half };
      const bottom = { left: left + half, right: right + half };
      return {
        key,
        right,
        top,
        bottom,
        path: wavePath(top, bottom, swell, length, this.labelled() ? 12 : 0),
        stones: layStones(top, bottom, swell, length, 10 * index),
      };
    });
    const ground = { top: flat(inset), bottom: flat(height - inset) };
    const tops = [ground.top, ...shaped.map(({ bottom }) => bottom)];
    const bottoms = [...shaped.map(({ top }) => top), ground.bottom];
    const white = tops.map((top, index) =>
      layStones(top, bottoms[index], swell, width, 1000 + 10 * index),
    );
    return {
      width,
      height,
      inset,
      ground: wavePath(ground.top, ground.bottom, swell, width),
      waves: shaped,
      white: {
        joints: white.map(({ joints }) => joints).join(''),
        worn: white.map(({ worn }) => worn).join(''),
      },
    };
  });

  labels = computed(() => {
    const whole = Math.max(this.income(), this.spent());
    const values = new Map(this.slices()?.map((s) => [s.key, s.value]));
    return (this.drawing()?.waves ?? [])
      .filter(({ key }) => values.has(key))
      .map(({ key, right }) => ({
        key,
        top: right,
        value: values.get(key)!,
        share: percent(values.get(key)!, whole),
      }));
  });

  constructor() {
    const host: HTMLElement = inject(ElementRef).nativeElement;
    const destroyRef = inject(DestroyRef);
    afterNextRender(() => {
      const observer = new ResizeObserver(([entry]) => {
        const { width, height } = entry.contentRect;
        const room = parseFloat(
          getComputedStyle(host).getPropertyValue('--room'),
        );
        this.size.set({
          width: Math.ceil(width),
          height: room || height,
          growing: room > 0,
        });
      });
      observer.observe(host);
      destroyRef.onDestroy(() => observer.disconnect());
    });
    destroyRef.onDestroy(() => cancelAnimationFrame(this.frame));
    effect(() => {
      const target = this.target();
      if (target) {
        untracked(() => this.lay(target));
      }
    });
  }

  private lay(target: Field) {
    cancelAnimationFrame(this.frame);
    const from = this.field();
    const still = matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (!from || from.width !== target.width || still) {
      this.field.set(target);
      return;
    }
    const start = performance.now();
    const origins = target.waves.map(
      (wave, index) =>
        from.waves.find(({ key }) => key === wave.key) ??
        from.waves[Math.min(index, from.waves.length - 1)] ?? {
          ...wave,
          thickness: 0,
        },
    );
    const step = (now: number) => {
      const elapsed = Math.min(1, Math.max(0, (now - start) / LAY_DURATION));
      const eased = 1 - Math.pow(1 - elapsed, 4);
      const mix = (a: number, b: number) => a + (b - a) * eased;
      this.field.set({
        ...target,
        height: mix(from.height, target.height),
        waves: target.waves.map((wave, index) => ({
          key: wave.key,
          thickness: mix(origins[index].thickness, wave.thickness),
          left: mix(origins[index].left, wave.left),
          right: mix(origins[index].right, wave.right),
        })),
      });
      if (elapsed < 1) {
        this.frame = requestAnimationFrame(step);
      }
    };
    this.frame = requestAnimationFrame(step);
  }
}

function percent(value: number, whole: number) {
  const share = Math.round((value / whole) * 100);
  return value > 0 && share < 1 ? 'menos de 1%' : `${share}%`;
}
