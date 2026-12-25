import { insetOf, layField } from './promenade.geometry';

const WIDTH = 800;
const HEIGHT = 900;
const ROW = 52;
const band = HEIGHT - 2 * insetOf(WIDTH);

describe('layField', () => {
  it('should give each wave the share of the income it spent', () => {
    const { waves } = layField(
      [
        { key: 'a', value: 500 },
        { key: 'b', value: 100 },
      ],
      1000,
      WIDTH,
      HEIGHT,
      ROW,
    );

    expect(waves[0].thickness).toBeCloseTo(band / 2);
    expect(waves[1].thickness).toBeCloseTo(band / 10);
  });

  it('should keep proportions and labels apart when there is no income', () => {
    const slices = [900, 60, 30, 10].map((value, index) => ({
      key: `${index}`,
      value,
    }));

    const { waves } = layField(slices, 0, WIDTH, HEIGHT, ROW);

    expect(waves[0].thickness / waves[1].thickness).toBeCloseTo(15);
    for (let index = 1; index < waves.length; index++) {
      const distance = waves[index].right - waves[index - 1].right;
      expect(distance).toBeGreaterThanOrEqual(ROW - 0.001);
    }
    expect(waves[3].right).toBeLessThan(HEIGHT - insetOf(WIDTH));
  });
});
