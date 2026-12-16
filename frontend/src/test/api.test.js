import { describe, expect, it, vi } from 'vitest';
import { apiRequest, ressources, valeurLigne } from '../api.js';

describe('apiRequest', () => {
  it('sends JSON requests and returns the response body', async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      status: 201,
      json: async () => ({ id: 8 }),
    });
    vi.stubGlobal('fetch', fetchMock);

    await expect(apiRequest('/api/voyages', {
      method: 'POST',
      body: JSON.stringify({ titre: 'Djerba' }),
    })).resolves.toEqual({ id: 8 });
    expect(fetchMock).toHaveBeenCalledWith('/api/voyages', expect.objectContaining({
      headers: { 'Content-Type': 'application/json' },
    }));
  });

  it('surfaces backend errors and handles no-content responses', async () => {
    vi.stubGlobal('fetch', vi.fn()
      .mockResolvedValueOnce({ ok: false, status: 409, json: async () => ({ message: 'Capacité dépassée.' }) })
      .mockResolvedValueOnce({ ok: true, status: 204 }));

    await expect(apiRequest('/api/reservations')).rejects.toThrow('Capacité dépassée.');
    await expect(apiRequest('/api/reservations/2', { method: 'DELETE' })).resolves.toBeNull();
  });

  it('formats related reservation values and exposes all five API resources', () => {
    expect(valeurLigne({ client: { prenom: 'Amira', nom: 'Ben Ali' } }, 'client')).toBe('Amira Ben Ali');
    expect(Object.keys(ressources)).toEqual(['voyages', 'reservations', 'destinations', 'clients', 'agences']);
  });
});
