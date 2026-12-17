import { describe,it,expect } from 'vitest';
import { diasRenta } from './models';
describe('Cálculo de periodo',()=>{
  it('cobra un día al iniciar y terminar el mismo día',()=>expect(diasRenta('2026-12-17','2026-12-17')).toBe(1));
  it('incluye ambas fechas',()=>expect(diasRenta('2026-12-17','2026-12-19')).toBe(3));
  it('rechaza un periodo invertido',()=>expect(diasRenta('2026-12-19','2026-12-17')).toBe(0));
});
