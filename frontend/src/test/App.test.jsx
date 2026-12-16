import { afterEach, describe, expect, it, vi } from 'vitest';
import { cleanup, render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import App from '../main.jsx';

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

function response(data, status = 200) {
  return { ok: status < 400, status, json: async () => data };
}

const initialData = {
  '/api/voyages': [{
    id: 1, reference: 'VOY-2026-001', titre: 'Évasion à Djerba',
    dateDepart: '2027-02-08', dateRetour: '2027-02-15', prix: 520, capacite: 30,
    agence: { id: 1, nom: 'Evasion Tunisie' },
    destination: { id: 1, nom: 'Djerba', pays: 'Tunisie' },
  }, {
    id: 2, reference: 'VOY-2026-002', titre: 'Escapade à Paris',
    dateDepart: '2027-03-08', dateRetour: '2027-03-15', prix: 820, capacite: 20,
    agence: { id: 1, nom: 'Evasion Tunisie' },
    destination: { id: 2, nom: 'Paris', pays: 'France' },
  }],
  '/api/reservations': [],
  '/api/destinations': [{ id: 1, nom: 'Djerba', pays: 'Tunisie', prixBase: 450 }],
  '/api/clients': [],
  '/api/agences': [{ id: 1, nom: 'Evasion Tunisie' }],
};

function apiMock(overrides = {}) {
  return vi.fn(async (url, options = {}) => {
    if (options.method === 'POST') return response({ id: 10 }, 201);
    if (overrides[url]) return overrides[url]();
    return response(initialData[url] ?? []);
  });
}

describe('interface de gestion des voyages', () => {
  it('affiche les voyages reçus du backend et les cartes de synthèse', async () => {
    vi.stubGlobal('fetch', apiMock());
    render(<App />);

    await screen.findAllByText('Évasion à Djerba');
    const table = within(screen.getByRole('table'));
    expect(table.getByText('Évasion à Djerba')).toBeInTheDocument();
    expect(table.getByText('Djerba')).toBeInTheDocument();
    expect(table.getByText(/520/)).toBeInTheDocument();
    expect(screen.getByText('Clients fidèles')).toBeInTheDocument();
  });

  it('recherche les voyages par titre, destination, pays ou référence', async () => {
    const user = userEvent.setup();
    vi.stubGlobal('fetch', apiMock());
    render(<App />);

    await screen.findAllByText('Évasion à Djerba');
    const table = within(screen.getByRole('table'));
    const search = screen.getByRole('textbox', { name: 'Rechercher voyages' });

    await user.type(search, 'Tunisie');
    expect(table.getByText('Évasion à Djerba')).toBeInTheDocument();
    expect(table.queryByText('Escapade à Paris')).not.toBeInTheDocument();

    await user.clear(search);
    await user.type(search, 'Escapade à Paris');
    expect(table.getByText('Escapade à Paris')).toBeInTheDocument();
    expect(table.queryByText('Évasion à Djerba')).not.toBeInTheDocument();

    await user.clear(search);
    await user.type(search, 'VOY-2026-002');
    expect(table.getByText('Escapade à Paris')).toBeInTheDocument();
    expect(table.queryByText('Évasion à Djerba')).not.toBeInTheDocument();
  });

  it('ouvre le formulaire et crée un voyage via l’API', async () => {
    const user = userEvent.setup();
    const fetchMock = apiMock();
    vi.stubGlobal('fetch', fetchMock);
    render(<App />);

    await user.click(await screen.findByRole('button', { name: 'Ajouter un voyage' }));
    expect(screen.getByRole('dialog')).toBeInTheDocument();
    await user.type(screen.getByLabelText(/Référence/), 'VOY-TEST-01');
    await user.type(screen.getByLabelText(/Nom du voyage/), 'Séjour à Tozeur');
    await user.type(screen.getByLabelText(/Date de départ/), '2027-04-10');
    await user.type(screen.getByLabelText(/Date de retour/), '2027-04-15');
    await user.type(screen.getByLabelText(/Prix/), '400');
    await user.type(screen.getByLabelText(/Nombre de places/), '12');
    await user.selectOptions(screen.getByLabelText(/Agence/), '1');
    await user.selectOptions(screen.getByLabelText(/Destination/), '1');
    await user.click(screen.getByRole('button', { name: 'Enregistrer' }));

    await waitFor(() => expect(fetchMock).toHaveBeenCalledWith('/api/voyages', expect.objectContaining({
      method: 'POST',
      body: expect.stringContaining('"reference":"VOY-TEST-01"'),
    })));
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument();
  });

  it('signale clairement si le backend est indisponible', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('Failed to fetch')));
    render(<App />);
    expect(await screen.findByRole('alert')).toHaveTextContent('Vérifiez que le backend répond');
  });
});
