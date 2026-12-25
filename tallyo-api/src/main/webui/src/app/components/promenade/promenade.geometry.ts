export interface Slice {
  key: string;
  value: number;
}

export interface Wave {
  key: string;
  thickness: number;
  left: number;
  right: number;
}

export interface Field {
  width: number;
  height: number;
  inset: number;
  waves: Wave[];
  /** False when the waves had to shrink, so the white no longer measures the balance. */
  exact: boolean;
}

export interface Edge {
  left: number;
  right: number;
}

export interface Swell {
  width: number;
  amplitude: number;
}

const STEPS = 72;
const WAVELENGTH = 270;
const CALM_FROM = 0.42;
const COURSE = 12;

export const insetOf = (width: number) =>
  Math.min(84, Math.max(40, width * 0.11));

const thicknessOf = (value: number, total: number, band: number) =>
  total > 0 ? (value / total) * band : 0;

/** Smallest height in which every label has its own row. */
export const leastHeight = (count: number, width: number, row: number) =>
  2 * insetOf(width) + count * row;

/**
 * The band between the insets is worth all the income; what is not covered by waves is the balance.
 * When the labels need more room than the balance leaves, all waves shrink by the same factor.
 */
export function layField(
  slices: Slice[],
  income: number,
  width: number,
  height: number,
  row: number,
): Field {
  const inset = insetOf(width);
  const band = height - 2 * inset;
  const total = Math.max(income, sumOf(slices));
  const sizesAt = (scale: number) =>
    slices.map(({ value }) => thicknessOf(value, total, band) * scale);
  const neededAt = (scale: number) =>
    sizesAt(scale)
      .map((size) => Math.max(row, size))
      .reduce(add, 0);
  let scale = 1;
  while (scale > 0.02 && neededAt(scale) > band) {
    scale -= 0.02;
  }
  const sizes = sizesAt(scale);
  const rows = sizes.map((size) => Math.max(row, size));
  const gap = (band - sizes.reduce(add, 0)) / (slices.length + 1);
  const rowGap = Math.max(
    0,
    (band - rows.reduce(add, 0)) / (slices.length + 1),
  );
  let left = inset + gap;
  let right = inset + rowGap;
  const waves = slices.map(({ key }, index) => {
    const wave = {
      key,
      thickness: sizes[index],
      left: left + sizes[index] / 2,
      right: right + rows[index] / 2,
    };
    left += sizes[index] + gap;
    right += rows[index] + rowGap;
    return wave;
  });
  return { width, height, inset, waves, exact: scale === 1 };
}

const heightAt = (edge: Edge, x: number, { width, amplitude }: Swell) => {
  const calm = smooth((x / width - CALM_FROM) / (1 - CALM_FROM));
  const swell = Math.sin((x / WAVELENGTH) * 2 * Math.PI);
  return (
    edge.left + (edge.right - edge.left) * calm + swell * amplitude * (1 - calm)
  );
};

export function wavePath(
  top: Edge,
  bottom: Edge,
  swell: Swell,
  length = swell.width,
  rounding = 0,
): string {
  const along = (edge: Edge) =>
    Array.from({ length: STEPS + 1 }, (_, step) => {
      const x = (length * step) / STEPS;
      return point(x, heightAt(edge, x, swell));
    });
  if (rounding === 0) {
    return `M${along(top).join('L')}L${along(bottom).reverse().join('L')}Z`;
  }
  const upper = heightAt(top, length, swell);
  const lower = heightAt(bottom, length, swell);
  const radius = Math.min(rounding, (lower - upper) / 2);
  const straight = Math.ceil((radius / length) * STEPS);
  const end =
    `Q${point(length, upper)} ${point(length, upper + radius)}` +
    `L${point(length, lower - radius)}` +
    `Q${point(length, lower)} ${point(length - radius, lower)}`;
  return `M${along(top).slice(0, -straight).join('L')}L${point(length - radius, upper)}${end}L${along(bottom).slice(0, -straight).reverse().join('L')}Z`;
}

/** Courses of stones that follow the wave and end at its edges, always the same for the same band. */
export function layStones(
  top: Edge,
  bottom: Edge,
  swell: Swell,
  length: number,
  salt: number,
): { joints: string; worn: string } {
  const courses = Math.max(
    1,
    Math.round(
      Math.max(bottom.left - top.left, bottom.right - top.right) / COURSE,
    ),
  );
  const between = (part: number): Edge => ({
    left: top.left + (bottom.left - top.left) * part,
    right: top.right + (bottom.right - top.right) * part,
  });
  let joints = '';
  let worn = '';
  for (let course = 0; course < courses; course++) {
    const upper = between(course / courses);
    const lower = between((course + 1) / courses);
    let stone = 0;
    let start: [number, number] | null = null;
    let x = noise(course, 0, salt) * COURSE;
    while (x < length - COURSE / 2) {
      const lean = noise(stone, course, salt + 1) * 5;
      const foot = Math.min(length, Math.max(0, x + lean));
      const head = Math.max(0, x);
      const joint = `${point(head, heightAt(upper, head, swell))}L${point(foot, heightAt(lower, foot, swell))}`;
      joints += `M${joint}`;
      if (start && noise(stone, course, salt + 2) > 0.38) {
        worn += `M${point(start[0], heightAt(upper, start[0], swell))}L${joint}L${point(start[1], heightAt(lower, start[1], swell))}Z`;
      }
      start = [head, foot];
      x += COURSE * (1.15 + noise(stone, course, salt + 3) * 0.9);
      stone++;
    }
    if (course > 0) {
      const line: string[] = [];
      for (let at = 0; at <= length; at += 11) {
        const rough = noise(Math.round(at / 11), course, salt + 4) * 2.6;
        line.push(point(at, heightAt(upper, at, swell) + rough));
      }
      line.push(point(length, heightAt(upper, length, swell)));
      joints += `M${line.join('L')}`;
    }
  }
  return { joints, worn };
}

const point = (x: number, y: number) => `${x.toFixed(1)} ${y.toFixed(1)}`;

const add = (a: number, b: number) => a + b;

const sumOf = (slices: Slice[]) =>
  slices.reduce((sum, { value }) => sum + value, 0);

const smooth = (value: number) => {
  const t = Math.min(1, Math.max(0, value));
  return t * t * (3 - 2 * t);
};

function noise(column: number, row: number, salt: number): number {
  let hash =
    Math.imul(column + 7 * salt, 0x9e3779b1) ^ Math.imul(row + 3, 0x85ebca6b);
  hash = Math.imul(hash ^ (hash >>> 15), 0xc2b2ae35);
  return ((hash ^ (hash >>> 13)) >>> 0) / 0xffffffff - 0.5;
}
