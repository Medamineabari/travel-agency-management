export async function apiRequest(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers,
    },
  });

  if (!response.ok) {
    let message = `La requête a échoué (${response.status}).`;
    try {
      const error = await response.json();
      message = error.message || message;
    } catch {
      // Some error responses have no JSON body.
    }
    throw new Error(message);
  }

  if (response.status === 204) return null;
  return response.json();
}

export const ressources = {
  voyages: {
    label: 'Voyages',
    singulier: 'voyage',
    icon: 'plane',
    endpoint: '/api/voyages',
    columns: [
      ['reference', 'Référence'],
      ['titre', 'Voyage'],
      ['destination.nom', 'Destination'],
      ['dateDepart', 'Départ'],
      ['dateRetour', 'Retour'],
      ['prix', 'Prix'],
      ['capacite', 'Places'],
    ],
    fields: [
      ['reference', 'Référence', 'text', true],
      ['titre', 'Nom du voyage', 'text', true],
      ['dateDepart', 'Date de départ', 'date', true],
      ['dateRetour', 'Date de retour', 'date', true],
      ['prix', 'Prix (TND)', 'number', true],
      ['capacite', 'Nombre de places', 'number', true],
      ['agenceId', 'Agence', 'agence', true],
      ['destinationId', 'Destination', 'destination', true],
    ],
  },
  reservations: {
    label: 'Réservations',
    singulier: 'réservation',
    icon: 'ticket',
    endpoint: '/api/reservations',
    columns: [
      ['numero', 'N° réservation'],
      ['client', 'Client'],
      ['voyage', 'Voyage'],
      ['nombreVoyageurs', 'Voyageurs'],
      ['statut', 'Statut'],
    ],
    fields: [
      ['numero', 'Numéro', 'text', true],
      ['nombreVoyageurs', 'Nombre de voyageurs', 'number', true],
      ['statut', 'Statut', 'statut', true],
      ['clientId', 'Client', 'client', true],
      ['voyageId', 'Voyage', 'voyage', true],
    ],
  },
  destinations: {
    label: 'Destinations',
    singulier: 'destination',
    icon: 'map',
    endpoint: '/api/destinations',
    columns: [
      ['nom', 'Destination'],
      ['pays', 'Pays'],
      ['description', 'À découvrir'],
      ['prixBase', 'À partir de'],
    ],
    fields: [
      ['nom', 'Nom', 'text', true],
      ['pays', 'Pays', 'text', true],
      ['description', 'Description', 'textarea', false],
      ['prixBase', 'Prix de base (TND)', 'number', false],
    ],
  },
  clients: {
    label: 'Clients',
    singulier: 'client',
    icon: 'users',
    endpoint: '/api/clients',
    columns: [
      ['nom', 'Nom'],
      ['prenom', 'Prénom'],
      ['email', 'Adresse e-mail'],
      ['telephone', 'Téléphone'],
      ['dateInscription', 'Inscrit·e le'],
    ],
    fields: [
      ['nom', 'Nom', 'text', true],
      ['prenom', 'Prénom', 'text', true],
      ['email', 'Adresse e-mail', 'email', true],
      ['telephone', 'Téléphone', 'tel', false],
      ['dateInscription', 'Date d’inscription', 'date', false],
    ],
  },
  agences: {
    label: 'Agences',
    singulier: 'agence',
    icon: 'building',
    endpoint: '/api/agences',
    columns: [
      ['nom', 'Agence'],
      ['adresse', 'Adresse'],
      ['email', 'Adresse e-mail'],
      ['telephone', 'Téléphone'],
    ],
    fields: [
      ['nom', 'Nom de l’agence', 'text', true],
      ['adresse', 'Adresse', 'text', true],
      ['email', 'Adresse e-mail', 'email', true],
      ['telephone', 'Téléphone', 'tel', false],
    ],
  },
};

export function valeurLigne(row, key) {
  if (key === 'client') return `${row.client?.prenom ?? ''} ${row.client?.nom ?? ''}`.trim();
  if (key === 'voyage') return row.voyage?.titre ?? '—';
  return key.split('.').reduce((value, part) => value?.[part], row) ?? '—';
}

export function valeurChamp(field, row) {
  const [key, , type] = field;
  if (type === 'agence') return row.agence?.id ?? '';
  if (type === 'destination') return row.destination?.id ?? '';
  if (type === 'client') return row.client?.id ?? '';
  if (type === 'voyage') return row.voyage?.id ?? '';
  return row[key] ?? '';
}
