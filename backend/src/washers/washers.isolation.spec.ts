import { NotFoundException } from '@nestjs/common';
import { WashersService } from './washers.service';

// El servicio es real. Este adaptador evalúa sus filtros sobre filas en memoria.
// No sustituye una ejecución HTTP ni prueba las políticas de Supabase desplegadas.
function fixture(ignoreOwner = false) {
  const rows = ['A', 'B'].map(owner => ({ id: `washer-${owner}`, user_id: owner,
    name: `Prueba ${owner}`, type: 'FRONT_LOAD', capacity_kg: 7, energy_label: 'A',
    water_usage_liters: 45, default_spin_rpm: 1200, is_primary: false, retired_at: null }));
  const client = { from(table: string) {
    if (table !== 'washers') throw new Error('Unexpected table');
    const filters: Array<[string, unknown]> = []; let payload: any;
    const run = () => {
      const selected = rows.filter(row => filters.every(([k,v]) =>
        ignoreOwner && k === 'user_id' ? true : (row as any)[k] === v));
      if (payload) selected.forEach(row => Object.assign(row, payload));
      return selected.map(row => ({ ...row }));
    };
    const q: any = {
      select: () => q, eq: (k: string,v: unknown) => { filters.push([k,v]); return q; },
      is: (k: string,v: unknown) => { filters.push([k,v]); return q; },
      update: (v: any) => { payload = v; return q; },
      order: async () => ({ data: run(), error: null }),
      maybeSingle: async () => ({ data: run()[0] ?? null, error: null }),
    }; return q;
  }};
  return { rows, service: new WashersService({ getClient: () => client } as any) };
}
const user = (id: string) => ({ id, email: `${id}@example.invalid` });
const edit = { name: 'Intento cruzado', type: 'TOP_LOAD' };
describe('K-06 aislamiento de lavarropas en servicio real con persistencia simulada', () => {
  it('A y B solo reciben sus propias filas', async () => {
    const { service } = fixture();
    expect((await service.listWashers(user('A'))).map(x => x.id)).toEqual(['washer-A']);
    expect((await service.listWashers(user('B'))).map(x => x.id)).toEqual(['washer-B']);
  });
  it.each([['A','B'],['B','A']])('%s no modifica por ID el lavarropas de %s', async (actor, owner) => {
    const { service, rows } = fixture(); const before = JSON.stringify(rows);
    await expect(service.updateWasher(user(actor), `washer-${owner}`, edit)).rejects.toBeInstanceOf(NotFoundException);
    expect(JSON.stringify(rows)).toBe(before);
  });
  it.each([['A','B'],['B','A']])('%s no retira por ID el lavarropas de %s', async (actor, owner) => {
    const { service, rows } = fixture(); const before = JSON.stringify(rows);
    await expect(service.deleteWasher(user(actor), `washer-${owner}`)).rejects.toBeInstanceOf(NotFoundException);
    expect(JSON.stringify(rows)).toBe(before);
  });
  it('el propietario sí puede modificar y retirar su fila sin tocar la ajena', async () => {
    const { service, rows } = fixture(); const other = JSON.stringify(rows[1]);
    expect((await service.updateWasher(user('A'), 'washer-A', edit)).name).toBe(edit.name);
    await service.deleteWasher(user('A'), 'washer-A');
    expect(rows[0].retired_at).not.toBeNull();
    expect(JSON.stringify(rows[1])).toBe(other);
  });
  it('control negativo: ignorar el filtro de propietario permite detectar la fuga', async () => {
    const { service } = fixture(true);
    expect((await service.listWashers(user('A'))).map(x => x.id)).toContain('washer-B');
    await expect(service.updateWasher(user('A'), 'washer-B', edit)).resolves.toHaveProperty('name', edit.name);
  });
});

