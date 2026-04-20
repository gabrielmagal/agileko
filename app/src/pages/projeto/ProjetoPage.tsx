import { useEffect, useRef, useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import RelatorioModal from '../relatorio/RelatorioModal';
import {
  fetchProjetos,
  createProjeto,
  updateProjeto,
  updateProjetoSettings,
  deleteProjeto,
  adicionarMembro,
  removerMembro,
  fetchUsuarios,
  type Projeto,
  type ProjetoSettings,
  type Usuario,
} from '../../services/api';
import './ProjetoPage.css';

const DEFAULT_PROJETO_SETTINGS: ProjetoSettings = {
  validarResponsavelMembroProjeto: true,
  validarLimiteWip: true,
  limiteWip: 5,
  validarTransicaoConcluidoParaTodo: true,
  validarFechamentoTarefaCriticaPorAdmin: true,
};

function buildProjetoSettingsForm(settings?: ProjetoSettings): ProjetoSettings {
  return {
    ...DEFAULT_PROJETO_SETTINGS,
    ...settings,
  };
}

export default function ProjetosPage() {
  const { token, logout, userEmail } = useAuth();
  const [projetos, setProjetos] = useState<Projeto[]>([]);
  const [usuarios, setUsuarios] = useState<Usuario[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  /* project modal */
  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState({ nome: '', descricao: '' });
  const [modalError, setModalError] = useState('');
  const [saving, setSaving] = useState(false);

  /* settings modal */
  const [settingsModalProject, setSettingsModalProject] = useState<Projeto | null>(null);
  const [settingsForm, setSettingsForm] = useState<ProjetoSettings>(DEFAULT_PROJETO_SETTINGS);
  const [settingsError, setSettingsError] = useState('');
  const [savingSettings, setSavingSettings] = useState(false);

  /* toast */
  const [toast, setToast] = useState('');
  const toastTimer = useRef<ReturnType<typeof setTimeout> | null>(null);

  /* members panel */
  const [membrosProjetoId, setMembrosProjetoId] = useState<number | null>(null);
  const [addingMembro, setAddingMembro] = useState(false);

  /* delete confirm */
  const [deletingId, setDeletingId] = useState<number | null>(null);

  /* relatorio */
  const [relatorioProjetoId, setRelatorioProjetoId] = useState<number | null>(null);

  function showToast(message: string) {
    setToast(message);
    if (toastTimer.current !== null) {
      clearTimeout(toastTimer.current);
    }
    toastTimer.current = setTimeout(() => setToast(''), 4000);
  }

  function load() {
    if (!token) return;
    setLoading(true);
    Promise.all([fetchProjetos(token), fetchUsuarios(token, 0, 100)])
      .then(([p, u]) => { setProjetos(p); setUsuarios(u.content); })
      .catch(err => {
        if (err instanceof Error && err.message === 'UNAUTHORIZED') logout();
        else setError(err instanceof Error ? err.message : 'Erro ao carregar.');
      })
      .finally(() => setLoading(false));
  }

  useEffect(() => { load(); }, [token]); // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => () => {
    if (toastTimer.current !== null) {
      clearTimeout(toastTimer.current);
    }
  }, []);

  /* ── project CRUD ── */

  function openCreate() {
    setEditingId(null);
    setForm({ nome: '', descricao: '' });
    setModalError('');
    setModalOpen(true);
  }

  function openEdit(p: Projeto) {
    setEditingId(p.id);
    setForm({ nome: p.nome, descricao: p.descricao });
    setModalError('');
    setModalOpen(true);
  }

  function openSettings(p: Projeto) {
    setSettingsModalProject(p);
    setSettingsForm(buildProjetoSettingsForm(p.settings));
    setSettingsError('');
  }

  async function handleSave(e: FormEvent) {
    e.preventDefault();
    if (!token) return;
    setSaving(true);
    setModalError('');
    try {
      if (editingId === null) {
        const newProject = await createProjeto(token, form);
        const currentUser = usuarios.find(u => u.email === userEmail);
        if (currentUser) {
          await adicionarMembro(token, newProject.id, currentUser.id);
        }
      } else {
        await updateProjeto(token, editingId, form);
      }
      setModalOpen(false);
      load();
    } catch (err) {
      if (err instanceof Error && err.message === 'UNAUTHORIZED') { logout(); return; }
      setModalError(err instanceof Error ? err.message : 'Erro ao salvar.');
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(id: number) {
    if (!token) return;
    try {
      await deleteProjeto(token, id);
      setDeletingId(null);
      load();
    } catch (err) {
      if (err instanceof Error && err.message === 'UNAUTHORIZED') { logout(); return; }
      setError(err instanceof Error ? err.message : 'Erro ao excluir.');
    }
  }

  async function handleSaveSettings(e: FormEvent) {
    e.preventDefault();
    if (!token || !settingsModalProject) return;

    if (settingsForm.limiteWip < 1) {
      setSettingsError('Limite WIP deve ser maior que zero.');
      return;
    }

    setSavingSettings(true);
    setSettingsError('');

    try {
      await updateProjetoSettings(token, settingsModalProject.id, settingsForm);
      setSettingsModalProject(null);
      showToast('Configurações do projeto salvas com sucesso.');
      load();
    } catch (err) {
      if (err instanceof Error && err.message === 'UNAUTHORIZED') { logout(); return; }
      setSettingsError(err instanceof Error ? err.message : 'Erro ao salvar configurações.');
    } finally {
      setSavingSettings(false);
    }
  }

  /* ── member management ── */

  const activeProject = projetos.find(p => p.id === membrosProjetoId);

  async function handleAddMembro(usuarioId: number) {
    if (!token || !membrosProjetoId) return;
    setAddingMembro(true);
    try {
      const updated = await adicionarMembro(token, membrosProjetoId, usuarioId);
      setProjetos(prev => prev.map(p => (p.id === updated.id ? updated : p)));
    } catch (err) {
      if (err instanceof Error && err.message === 'UNAUTHORIZED') { logout(); return; }
      setError(err instanceof Error ? err.message : 'Erro ao adicionar membro.');
    } finally {
      setAddingMembro(false);
    }
  }

  async function handleRemoveMembro(usuarioId: number) {
    if (!token || !membrosProjetoId) return;
    try {
      const updated = await removerMembro(token, membrosProjetoId, usuarioId);
      setProjetos(prev => prev.map(p => (p.id === updated.id ? updated : p)));
    } catch (err) {
      if (err instanceof Error && err.message === 'UNAUTHORIZED') { logout(); return; }
      setError(err instanceof Error ? err.message : 'Erro ao remover membro.');
    }
  }

  const memberIds = new Set(activeProject?.membros.map(m => m.id) ?? []);
  const availableUsers = usuarios.filter(u => !memberIds.has(u.id));

  return (
    <div className="dash-wrapper">
      <header className="dash-header">
        <h1 className="dash-brand">🚀 Projetos</h1>
        <nav className="dash-nav">
          <Link to="/usuario" className="dash-nav-link">Usuários</Link>
          <Link to="/projeto" className="dash-nav-link active">Projetos</Link>
          <Link to="/" className="dash-nav-link">Tarefas</Link>
        </nav>
        <button className="dash-logout" onClick={logout}>Sair</button>
      </header>

      <main className="proj-content">
        <div className="proj-toolbar">
          <h2 className="proj-section-title">Gerenciar Projetos</h2>
          <button className="proj-btn-new" onClick={openCreate}>+ Novo Projeto</button>
        </div>

        {loading && <p className="proj-msg">Carregando…</p>}
        {error && <p className="proj-msg proj-msg--error">{error}</p>}

        {!loading && !error && projetos.length === 0 && (
          <p className="proj-msg">Nenhum projeto encontrado.</p>
        )}

        <div className="proj-grid">
          {projetos.map(p => (
            <div key={p.id} className={`proj-card${membrosProjetoId === p.id ? ' proj-card--active' : ''}`}>
              <div className="proj-card-header">
                <h3 className="proj-card-title">{p.nome}</h3>
                <div className="proj-card-actions">
                  <button className="proj-icon-btn" onClick={() => openSettings(p)} title="Settings">
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09a1.65 1.65 0 0 0-1-1.51 1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09a1.65 1.65 0 0 0 1.51-1 1.65 1.65 0 0 0-.33-1.82L4.21 7.1a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33h.01a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51h.01a1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82v.01a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>
                  </button>
                  <button className="proj-icon-btn" onClick={() => openEdit(p)} title="Editar">
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M17 3a2.83 2.83 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5Z"/></svg>
                  </button>
                  {deletingId === p.id ? (
                    <span className="proj-confirm-del">
                      <button className="proj-btn-yes" onClick={() => handleDelete(p.id)}>Sim</button>
                      <button className="proj-btn-no" onClick={() => setDeletingId(null)}>Não</button>
                    </span>
                  ) : (
                    <button className="proj-icon-btn proj-icon-btn--danger" onClick={() => setDeletingId(p.id)} title="Excluir">
                      <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/><path d="M10 11v6"/><path d="M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/></svg>
                    </button>
                  )}
                </div>
              </div>

              {p.descricao && <p className="proj-card-desc">{p.descricao}</p>}

              <Link to={`/?projeto=${p.id}`} className="proj-btn-tarefas" title="Ver tarefas deste projeto">
                📋 Ver Tarefas
              </Link>

              <button className="proj-btn-tarefas proj-btn-relatorio" onClick={() => setRelatorioProjetoId(p.id)} title="Ver relatório deste projeto">
                📊 Relatório
              </button>

              <div className="proj-card-members">
                <div className="proj-members-label">
                  <span>Membros ({p.membros.length})</span>
                  <button
                    className="proj-btn-manage"
                    onClick={() => setMembrosProjetoId(membrosProjetoId === p.id ? null : p.id)}
                  >
                    {membrosProjetoId === p.id ? 'Fechar' : 'Gerenciar'}
                  </button>
                </div>
                <div className="proj-avatars">
                  {p.membros.slice(0, 5).map(m => (
                    <span key={m.id} className="proj-avatar" title={m.nome}>
                      {m.nome.charAt(0).toUpperCase()}
                    </span>
                  ))}
                  {p.membros.length > 5 && <span className="proj-avatar proj-avatar--more">+{p.membros.length - 5}</span>}
                </div>
              </div>

              {/* expanded member management */}
              {membrosProjetoId === p.id && (
                <div className="proj-members-panel">
                  <div className="proj-members-list">
                    <h4>Membros atuais</h4>
                    {p.membros.length === 0 && <p className="proj-members-empty">Nenhum membro.</p>}
                    {p.membros.map(m => (
                      <div key={m.id} className="proj-member-row">
                        <span className="proj-avatar-sm">{m.nome.charAt(0).toUpperCase()}</span>
                        <div className="proj-member-info">
                          <span className="proj-member-name">{m.nome}</span>
                          <span className="proj-member-email">{m.email}</span>
                        </div>
                        <button className="proj-btn-remove" onClick={() => handleRemoveMembro(m.id)} title="Remover">
                          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
                        </button>
                      </div>
                    ))}
                  </div>

                  {availableUsers.length > 0 && (
                    <div className="proj-members-add">
                      <h4>Adicionar membro</h4>
                      {availableUsers.map(u => (
                        <div key={u.id} className="proj-member-row">
                          <span className="proj-avatar-sm">{u.nome.charAt(0).toUpperCase()}</span>
                          <div className="proj-member-info">
                            <span className="proj-member-name">{u.nome}</span>
                            <span className="proj-member-email">{u.email}</span>
                          </div>
                          <button className="proj-btn-add" onClick={() => handleAddMembro(u.id)} disabled={addingMembro} title="Adicionar">
                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
                          </button>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>
          ))}
        </div>
      </main>

      {/* ─── Modal create/edit ─── */}
      {modalOpen && (
        <div className="modal-overlay" onClick={() => setModalOpen(false)}>
          <form className="modal-card" onClick={e => e.stopPropagation()} onSubmit={handleSave}>
            <h2 className="modal-title">{editingId === null ? 'Novo Projeto' : 'Editar Projeto'}</h2>

            {modalError && <div className="modal-error">{modalError}</div>}

            <label className="field">
              <span className="field-label">Nome</span>
              <div className="field-input-wrap">
                <input type="text" required placeholder="Nome do projeto" value={form.nome} onChange={e => setForm(f => ({ ...f, nome: e.target.value }))} />
              </div>
            </label>

            <label className="field">
              <span className="field-label">Descrição</span>
              <div className="field-input-wrap">
                <textarea
                  className="field-textarea"
                  required
                  placeholder="Descreva o projeto…"
                  rows={3}
                  value={form.descricao}
                  onChange={e => setForm(f => ({ ...f, descricao: e.target.value }))}
                />
              </div>
            </label>

            <div className="modal-actions">
              <button type="button" className="modal-btn-cancel" onClick={() => setModalOpen(false)}>Cancelar</button>
              <button type="submit" className="modal-btn-save" disabled={saving}>
                {saving ? <span className="spinner" /> : 'Salvar'}
              </button>
            </div>
          </form>
        </div>
      )}

      {settingsModalProject && (
        <div className="modal-overlay" onClick={() => setSettingsModalProject(null)}>
          <form className="modal-card modal-card--settings" onClick={e => e.stopPropagation()} onSubmit={handleSaveSettings}>
            <h2 className="modal-title">Settings do Projeto</h2>
            <p className="modal-subtitle">{settingsModalProject.nome}</p>

            {settingsError && <div className="modal-error">{settingsError}</div>}

            <div className="settings-grid">
              <label className="settings-toggle">
                <div>
                  <span className="settings-toggle-title">Responsável deve ser membro</span>
                  <span className="settings-toggle-desc">Impede atribuição de tarefa para quem não faz parte do projeto.</span>
                </div>
                <input
                  type="checkbox"
                  aria-label="Responsável deve ser membro"
                  checked={settingsForm.validarResponsavelMembroProjeto}
                  onChange={e => setSettingsForm(current => ({ ...current, validarResponsavelMembroProjeto: e.target.checked }))}
                />
              </label>

              <label className="settings-toggle">
                <div>
                  <span className="settings-toggle-title">Validar limite WIP</span>
                  <span className="settings-toggle-desc">Bloqueia excesso de tarefas em andamento acima do limite definido.</span>
                </div>
                <input
                  type="checkbox"
                  aria-label="Validar limite WIP"
                  checked={settingsForm.validarLimiteWip}
                  onChange={e => setSettingsForm(current => ({ ...current, validarLimiteWip: e.target.checked }))}
                />
              </label>

              <label className="field">
                <span className="field-label">Limite WIP</span>
                <div className="field-input-wrap">
                  <input
                    type="number"
                    aria-label="Limite WIP"
                    min={1}
                    value={settingsForm.limiteWip}
                    onChange={e => setSettingsForm(current => ({ ...current, limiteWip: Number(e.target.value) || 0 }))}
                  />
                </div>
              </label>

              <label className="settings-toggle">
                <div>
                  <span className="settings-toggle-title">Validar transição de Concluído para Todo</span>
                  <span className="settings-toggle-desc">Exige regra ativa para permitir retorno de tarefas concluídas ao backlog.</span>
                </div>
                <input
                  type="checkbox"
                  aria-label="Validar transição de Concluído para Todo"
                  checked={settingsForm.validarTransicaoConcluidoParaTodo}
                  onChange={e => setSettingsForm(current => ({ ...current, validarTransicaoConcluidoParaTodo: e.target.checked }))}
                />
              </label>

              <label className="settings-toggle">
                <div>
                  <span className="settings-toggle-title">Fechamento de tarefa crítica por admin</span>
                  <span className="settings-toggle-desc">Permite restringir o fechamento de tarefas críticas para administradores.</span>
                </div>
                <input
                  type="checkbox"
                  aria-label="Fechamento de tarefa crítica por admin"
                  checked={settingsForm.validarFechamentoTarefaCriticaPorAdmin}
                  onChange={e => setSettingsForm(current => ({ ...current, validarFechamentoTarefaCriticaPorAdmin: e.target.checked }))}
                />
              </label>
            </div>

            <div className="modal-actions">
              <button type="button" className="modal-btn-cancel" onClick={() => setSettingsModalProject(null)}>Cancelar</button>
              <button type="submit" className="modal-btn-save" disabled={savingSettings}>
                {savingSettings ? <span className="spinner" /> : 'Salvar'}
              </button>
            </div>
          </form>
        </div>
      )}

      {relatorioProjetoId !== null && token && (
        <RelatorioModal token={token} projetoId={relatorioProjetoId} onClose={() => setRelatorioProjetoId(null)} />
      )}

      {toast && (
        <div className="proj-toast" onClick={() => setToast('')}>
          <span className="proj-toast-icon">✓</span>
          <span className="proj-toast-msg">{toast}</span>
          <button className="proj-toast-close" aria-label="Fechar notificação">×</button>
        </div>
      )}
    </div>
  );
}
