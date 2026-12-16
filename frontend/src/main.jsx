import React, { useCallback, useEffect, useMemo, useState } from 'react';
import {
  ArrowUpRight, Building2, CalendarDays, Check,
  CircleHelp, Compass, Globe2, LoaderCircle, MapPin, Menu,
  Plane, Plus, Search, Sparkles, Ticket, Trash2, Users, X,
} from 'lucide-react';
import { apiRequest, ressources, valeurChamp, valeurLigne } from './api.js';

const icones = {
  plane: Plane,
  ticket: Ticket,
  map: MapPin,
  users: Users,
  building: Building2,
};

const aujourdHui = new Date().toISOString().slice(0, 10);
const monnaie = new Intl.NumberFormat('fr-TN', { style: 'currency', currency: 'TND', maximumFractionDigits: 0 });

function initials(nom = '') {
  return nom.split(/\s+/).filter(Boolean).slice(0, 2).map((part) => part[0]).join('').toUpperCase();
}

function dateCourte(value) {
  if (!value || value === '—') return '—';
  const date = new Date(`${value}T00:00:00`);
  return new Intl.DateTimeFormat('fr-FR', { day: 'numeric', month: 'short', year: 'numeric' }).format(date);
}

function Formulaire({ resourceKey, item, donnees, onClose, onSave }) {
  const config = ressources[resourceKey];
  const editing = Boolean(item);
  const [values, setValues] = useState(() => Object.fromEntries(
    config.fields.map((field) => [field[0], editing ? valeurChamp(field, item) : '']),
  ));
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  async function submit(event) {
    event.preventDefault();
    setSaving(true);
    setError('');
    const body = Object.fromEntries(Object.entries(values).map(([key, value]) => {
      if (value === '') return [key, null];
      const field = config.fields.find(([fieldKey]) => fieldKey === key);
      if (field?.[2] === 'number' || ['agenceId', 'destinationId', 'clientId', 'voyageId'].includes(key)) {
        return [key, Number(value)];
      }
      return [key, value];
    }));
    try {
      await onSave(resourceKey, item?.id, body);
      onClose();
    } catch (saveError) {
      setError(saveError.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="modal-backdrop" onMouseDown={(event) => event.target === event.currentTarget && onClose()}>
      <section className="modal-card" role="dialog" aria-modal="true" aria-labelledby="modal-title">
        <div className="modal-heading">
          <div>
            <span className="eyebrow">{editing ? 'MODIFICATION' : 'NOUVELLE ENTRÉE'}</span>
            <h2 id="modal-title">{editing ? 'Modifier' : 'Ajouter'} {config.singulier}</h2>
          </div>
          <button className="icon-button" aria-label="Fermer" onClick={onClose}><X size={19} /></button>
        </div>
        <form onSubmit={submit}>
          <div className="form-grid">
            {config.fields.map(([key, label, type, required]) => {
              const choices = {
                agence: donnees.agences.map((agence) => [agence.id, agence.nom]),
                destination: donnees.destinations.map((destination) => [destination.id, `${destination.nom}, ${destination.pays}`]),
                client: donnees.clients.map((client) => [client.id, `${client.prenom} ${client.nom}`]),
                voyage: donnees.voyages.map((voyage) => [voyage.id, voyage.titre]),
                statut: [['CONFIRMEE', 'Confirmée'], ['ANNULEE', 'Annulée']],
              };
              return (
                <label className={`field ${type === 'textarea' ? 'field-wide' : ''}`} key={key}>
                  <span>{label}{required && <i> *</i>}</span>
                  {choices[type] ? (
                    <select required={required} value={values[key]} onChange={(event) => setValues({ ...values, [key]: event.target.value })}>
                      <option value="">Choisir…</option>
                      {choices[type].map(([value, name]) => <option key={value} value={value}>{name}</option>)}
                    </select>
                  ) : type === 'textarea' ? (
                    <textarea rows="3" value={values[key]} onChange={(event) => setValues({ ...values, [key]: event.target.value })} />
                  ) : (
                    <input
                      type={type}
                      required={required}
                      min={type === 'number' ? '0' : undefined}
                      step={key === 'prix' || key === 'prixBase' ? '0.01' : '1'}
                      value={values[key]}
                      onChange={(event) => setValues({ ...values, [key]: event.target.value })}
                    />
                  )}
                </label>
              );
            })}
          </div>
          {error && <p className="form-error" role="alert">{error}</p>}
          <div className="modal-actions">
            <button type="button" className="button button-muted" onClick={onClose}>Annuler</button>
            <button type="submit" className="button button-primary" disabled={saving}>
              {saving ? <LoaderCircle className="spin" size={17} /> : <Check size={17} />}
              {saving ? 'Enregistrement…' : 'Enregistrer'}
            </button>
          </div>
        </form>
      </section>
    </div>
  );
}

function App() {
  const [active, setActive] = useState('voyages');
  const [data, setData] = useState({ voyages: [], reservations: [], destinations: [], clients: [], agences: [] });
  const [loading, setLoading] = useState(true);
  const [connected, setConnected] = useState(false);
  const [pageError, setPageError] = useState('');
  const [query, setQuery] = useState('');
  const [modal, setModal] = useState(null);
  const [mobileNav, setMobileNav] = useState(false);
  const [notice, setNotice] = useState('');

  const reload = useCallback(async () => {
    setPageError('');
    try {
      const entries = await Promise.all(Object.entries(ressources).map(async ([key, config]) => [
        key, await apiRequest(config.endpoint),
      ]));
      setData(Object.fromEntries(entries));
      setConnected(true);
    } catch (error) {
      setConnected(false);
      setPageError(`${error.message} Vérifiez que le backend répond à http://localhost:8080.`);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { reload(); }, [reload]);

  const currentConfig = ressources[active];
  const rows = data[active] ?? [];
  const filtered = useMemo(() => {
    const needle = query.trim().toLocaleLowerCase('fr');
    if (!needle) return rows;
    return rows.filter((row) => {
      const values = active === 'voyages'
        ? [row.reference, row.titre, row.destination?.nom, row.destination?.pays]
        : currentConfig.columns.map(([key]) => valeurLigne(row, key));
      return values.some((value) => String(value ?? '').toLocaleLowerCase('fr').includes(needle));
    });
  }, [active, currentConfig, query, rows]);

  const upcoming = useMemo(() => data.voyages
    .filter((voyage) => voyage.dateDepart >= aujourdHui)
    .sort((a, b) => a.dateDepart.localeCompare(b.dateDepart))
    .slice(0, 3), [data.voyages]);

  async function save(resourceKey, id, body) {
    const config = ressources[resourceKey];
    await apiRequest(id ? `${config.endpoint}/${id}` : config.endpoint, {
      method: id ? 'PUT' : 'POST',
      body: JSON.stringify(body),
    });
    await reload();
    setNotice(`${config.singulier[0].toUpperCase()}${config.singulier.slice(1)} ${id ? 'modifié' : 'ajouté'} avec succès.`);
    window.setTimeout(() => setNotice(''), 3500);
  }

  async function remove(row) {
    const title = row.titre || row.nom || row.numero || row.reference || `#${row.id}`;
    if (!window.confirm(`Supprimer « ${title} » ?`)) return;
    try {
      await apiRequest(`${currentConfig.endpoint}/${row.id}`, { method: 'DELETE' });
      await reload();
      setNotice(`${currentConfig.singulier[0].toUpperCase()}${currentConfig.singulier.slice(1)} supprimé.`);
      window.setTimeout(() => setNotice(''), 3500);
    } catch (error) {
      setPageError(error.message);
    }
  }

  const stats = [
    { title: 'Voyages programmés', value: data.voyages.length, note: 'Toutes destinations', icon: Plane, color: 'mint' },
    { title: 'Destinations', value: data.destinations.length, note: 'À découvrir', icon: Globe2, color: 'peach' },
    { title: 'Réservations', value: data.reservations.length, note: 'Toutes périodes', icon: Ticket, color: 'lavender' },
    { title: 'Clients fidèles', value: data.clients.length, note: 'Dans votre carnet', icon: Users, color: 'butter' },
  ];

  function chooseResource(key) {
    setActive(key);
    setQuery('');
    setMobileNav(false);
  }

  return (
    <div className="app-shell">
      {mobileNav && <button className="mobile-backdrop" aria-label="Fermer le menu" onClick={() => setMobileNav(false)} />}
      <aside className={`sidebar ${mobileNav ? 'sidebar-open' : ''}`}>
        <a className="brand" href="#" onClick={(event) => { event.preventDefault(); chooseResource('voyages'); }}>
          <span className="brand-mark"><Compass size={23} strokeWidth={2} /></span>
          <span><b>evasion</b><small>AGENCE DE VOYAGE</small></span>
        </a>
        <p className="nav-caption">MENU PRINCIPAL</p>
        <nav className="main-nav" aria-label="Navigation principale">
          {Object.entries(ressources).map(([key, config]) => {
            const Icon = icones[config.icon];
            return (
              <button key={key} className={`nav-item ${active === key ? 'nav-active' : ''}`} onClick={() => chooseResource(key)}>
                <Icon size={18} /><span>{config.label}</span><small>{data[key].length}</small>
              </button>
            );
          })}
        </nav>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <button className="icon-button menu-button" aria-label="Ouvrir le menu" onClick={() => setMobileNav(true)}><Menu size={21} /></button>
          <div className="topbar-right">
            <span className={`online-status ${connected ? '' : 'offline-status'}`}><i /> {connected ? 'API connectée' : 'API hors ligne'}</span>
          </div>
        </header>

        <div className="page-content">
          <section className="welcome-row">
            <div>
              <div className="eyebrow welcome-eyebrow"><Sparkles size={14} /> VOTRE PROCHAINE ESCAPADE</div>
              <h1>{active === 'voyages' ? <>Le voyage commence <em>ici.</em></> : currentConfig.label}</h1>
              <p className="page-subtitle">{active === 'voyages' ? 'Toutes vos belles destinations, au même endroit.' : `Gérez vos ${currentConfig.label.toLocaleLowerCase('fr')} en toute simplicité.`}</p>
            </div>
            <button className="button button-primary add-button" onClick={() => setModal({ resourceKey: active })}>
            <Plus size={18} /> Ajouter {active === 'voyages' || active === 'clients' ? 'un' : 'une'} {currentConfig.singulier}
            </button>
          </section>

          {pageError && (
            <div className="alert" role="alert">
              <span><CircleHelp size={19} /> {pageError}</span>
              <button className="button button-muted" onClick={reload}>Réessayer</button>
            </div>
          )}
          {notice && <div className="notice" role="status"><Check size={17} />{notice}<button aria-label="Fermer le message" onClick={() => setNotice('')}><X size={16} /></button></div>}

          {active === 'voyages' && (
            <section className="stats-grid" aria-label="Résumé de l’agence">
              {stats.map((stat) => {
                const Icon = stat.icon;
                return (
                  <article className="stat-card" key={stat.title}>
                    <div className="stat-top"><span className={`stat-icon ${stat.color}`}><Icon size={19} /></span><span className="stat-trend"><ArrowUpRight size={13} /> actif</span></div>
                    <b className="stat-value">{loading ? '—' : stat.value}</b>
                    <span className="stat-title">{stat.title}</span>
                    <span className="stat-note">{stat.note}</span>
                  </article>
                );
              })}
            </section>
          )}

          <section className="table-section">
            <div className="section-heading">
              <div>
                <span className="eyebrow">{active === 'voyages' ? 'ORGANISEZ VOTRE PROCHAINE AVENTURE' : 'GESTION DE VOTRE AGENCE'}</span>
                <h2>{active === 'voyages' ? 'Tous les voyages' : `${['destinations', 'agences', 'reservations'].includes(active) ? 'Toutes les' : 'Tous les'} ${currentConfig.label.toLocaleLowerCase('fr')}`} <span className="count-badge">{rows.length}</span></h2>
              </div>
              <label className="search-box">
                <Search size={17} />
                <input
                  aria-label={`Rechercher ${currentConfig.label.toLocaleLowerCase('fr')}`}
                  placeholder={active === 'voyages' ? 'Voyage, destination ou référence…' : 'Rechercher…'}
                  value={query}
                  onChange={(event) => setQuery(event.target.value)}
                />
              </label>
            </div>
            <div className="data-card">
              <div className="table-wrap">
                <table>
                  <thead><tr>{currentConfig.columns.map(([, label]) => <th key={label}>{label}</th>)}<th className="actions-heading">Actions</th></tr></thead>
                  <tbody>
                    {loading ? (
                      <tr><td className="empty-state" colSpan={currentConfig.columns.length + 1}><LoaderCircle className="spin" size={22} /> Chargement de vos données…</td></tr>
                    ) : filtered.length === 0 ? (
                      <tr><td className="empty-state" colSpan={currentConfig.columns.length + 1}>
                        <span className="empty-illustration"><Compass size={23} /></span>
                        <b>{query ? 'Aucun résultat trouvé' : 'Le carnet de voyage est vide'}</b>
                        <span>{query ? 'Essayez un autre mot-clé.' : 'Ajoutez une première entrée pour commencer.'}</span>
                      </td></tr>
                    ) : filtered.map((row) => (
                      <tr key={row.id}>
                        {currentConfig.columns.map(([key]) => {
                          const value = valeurLigne(row, key);
                          if (key === 'destination.nom') return <td key={key}><span className="destination-cell"><span className="destination-dot"><MapPin size={14} /></span><span><b>{value}</b><small>{row.destination?.pays}</small></span></span></td>;
                          if (key === 'prix' || key === 'prixBase') return <td key={key}><b className="price">{monnaie.format(Number(value) || 0)}</b></td>;
                          if (key === 'dateDepart' || key === 'dateRetour' || key === 'dateInscription') return <td key={key}><span className="date-cell"><CalendarDays size={14} />{dateCourte(value)}</span></td>;
                          if (key === 'statut') return <td key={key}><span className={`status-chip ${row.statut === 'CONFIRMEE' ? 'status-confirmed' : 'status-cancelled'}`}><i />{row.statut === 'CONFIRMEE' ? 'Confirmée' : 'Annulée'}</span></td>;
                          if (key === 'client') return <td key={key}><span className="person-cell"><span className="mini-avatar">{initials(value)}</span><b>{value}</b></span></td>;
                          if (key === 'voyage') return <td key={key}><span className="journey-cell"><Plane size={14} />{value}</span></td>;
                          if (key === 'nom' && active === 'clients') return <td key={key}><span className="person-cell"><span className="mini-avatar">{initials(`${row.prenom} ${row.nom}`)}</span><b>{value}</b></span></td>;
                          if (key === 'titre') return <td key={key}><span className="journey-cell"><b>{value}</b></span></td>;
                          if (key === 'description') return <td key={key}><span className="description-cell">{value}</span></td>;
                          return <td key={key}>{value}</td>;
                        })}
                        <td><div className="row-actions">
                          <button aria-label={`Modifier ${row.titre || row.nom || row.numero || row.reference}`} onClick={() => setModal({ resourceKey: active, item: row })}>Modifier</button>
                          <button aria-label={`Supprimer ${row.titre || row.nom || row.numero || row.reference}`} className="delete-action" onClick={() => remove(row)}><Trash2 size={15} /></button>
                        </div></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <div className="table-footer"><span>Affichage de <b>{filtered.length}</b> sur <b>{rows.length}</b> résultat{rows.length > 1 ? 's' : ''}</span></div>
            </div>
          </section>

          {active === 'voyages' && (
            <section className="upcoming-section">
              <div className="upcoming-heading">
                <div><span className="eyebrow">À L’HORIZON</span><h2>Prochains départs</h2></div>
              </div>
              {upcoming.length ? <div className="upcoming-grid">{upcoming.map((trip, index) => (
                <article className={`trip-card trip-${index}`} key={trip.id}>
                  <div className="trip-art"><span>{trip.destination?.pays || 'Voyage'}</span><Globe2 size={49} strokeWidth={1.1} /></div>
                  <div className="trip-info"><span className="trip-date"><CalendarDays size={13} /> {dateCourte(trip.dateDepart)}</span><b>{trip.titre}</b><span><MapPin size={13} /> {trip.destination?.nom}</span></div>
                  <div className="trip-price"><b>{monnaie.format(Number(trip.prix) || 0)}</b><small>par personne</small></div>
                </article>
              ))}</div> : <div className="no-upcoming">Pas encore de départ programmé. <button onClick={() => setModal({ resourceKey: 'voyages' })}>Créer un voyage</button></div>}
            </section>
          )}

          <footer className="page-footer"><span><span className="footer-mark"><Compass size={14} /></span> Faites de chaque départ une belle histoire.</span><span>Évasion · Agence de voyage</span></footer>
        </div>
      </main>
      {modal && <Formulaire resourceKey={modal.resourceKey} item={modal.item} donnees={data} onClose={() => setModal(null)} onSave={save} />}
    </div>
  );
}

export default App;
