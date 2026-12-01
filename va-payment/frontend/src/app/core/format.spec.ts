import { describe, expect, it } from 'vitest';
import { groupVa, rupiah } from './format';

describe('format', () => {
  it('formats rupiah with Indonesian separators', () => {
    expect(rupiah(125000)).toBe('Rp125.000,00');
  });

  it('groups a VA number in fours', () => {
    expect(groupVa('8808147613743643')).toBe('8808 1476 1374 3643');
  });
});
