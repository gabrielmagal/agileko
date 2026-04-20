import { useEffect, useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  fetchUsuarios,
  createUsuario,
  updateUsuario,
  deleteUsuario,
  type Usuario,
  type ProfileEnum,
} from '../../services/api';
import './UsuarioPage.css';

interface FormData {
  nome: string;
  email: string;
  senha: string;
  profile: ProfileEnum;
}

const emptyForm: FormData = { nome: '', email: '', senha: '', profile: 'MEMBER' };

export default function UsuariosPage() {
  const { token, logout } = useAuth();
  const [usuarios, setUsuarios] = useState<Usuario[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  /* paginação */
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);

  /* modal state */
  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState<FormData>(emptyForm);
  const [modalError, setModalError] = useState('');
  const [saving, setSaving] = useState(false);

  /* confirm delete */
  const [deletingId, setDeletingId] = useState<number | null>(null);

  function loadUsuarios(p = page, s = size) {
    if (!token) return;
    setLoading(true);
    fetchUsuarios(token, p, s)
      .then(res => {
        setUsuarios(res.content);
        setTotalPages(res.totalPages);
        setTotalElements(res.totalElements);
        setPage(res.number);
        setSize(res.size);
      })
      .catch(err => {
        if (err instanceof Error && err.message === 'UNAUTHORIZED') logout();
        else setError(err instanceof Error ? err.message : 'Erro ao carregar usuários.');
      })
      .finally(() => setLoading(false));
  }

  useEffect(() => { loadUsuarios(); }, [token]); // eslint-disable-line react-hooks/exhaustive-deps

  function openCreate() {
    setEditingId(null);
    setForm(emptyForm);
    setModalError('');
    setModalOpen(true);
  }

  function openEdit(u: Usuario) {
    setEditingId(u.id);
    setForm({ nome: u.nome, email: u.email, senha: '', profile: u.profile });
    setModalError('');
    setModalOpen(true);
  }

  async function handleSave(e: FormEvent) {
    e.preventDefault();
    if (!token) return;
    setSaving(true);
    setModalError('');
    try {
      if (editingId === null) {
        await createUsuario({ nome: form.nome, email: form.email, senha: form.senha, profile: form.profile });
      } else {
        const payload: Record<string, unknown> = { nome: form.nome, email: form.email, profile: form.profile };
        if (form.senha) payload.senha = form.senha;
        await updateUsuario(token, editingId, payload as Partial<{ nome: string; email: string; senha: string; profile: ProfileEnum }>);
      }
      setModalOpen(false);
      loadUsuarios();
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
      await deleteUsuario(token, id);
      setDeletingId(null);
      loadUsuarios();
    } catch (err) {
      if (err instanceof Error && err.message === 'UNAUTHORIZED') { logout(); return; }
      setError(err instanceof Error ? err.message : 'Erro ao excluir.');
    }
  }

  const profileLabel = (p: ProfileEnum) => (p === 'ADMIN' ? 'Admin' : 'Membro');

  return (
    <div className="dash-wrapper">
      <header className="dash-header">
        <h1 className="dash-brand">👤 Usuários</h1>
        <nav className="dash-nav">
          <Link to="/usuario" className="dash-nav-link active">Usuários</Link>
          <Link to="/projeto" className="dash-nav-link">Projetos</Link>
          <Link to="/" className="dash-nav-link">Tarefas</Link>
        </nav>
        <button className="dash-logout" onClick={logout}>Sair</button>
      </header>

      <main className="usr-content">
        <div className="usr-toolbar">
          <h2 className="usr-section-title">Gerenciar Usuários</h2>
          <button className="usr-btn-new" onClick={openCreate}>+ Novo Usuário</button>
        </div>

        {loading && <p className="usr-msg">Carregando…</p>}
        {error && <p className="usr-msg usr-msg--error">{error}</p>}

        {!loading && !error && usuarios.length === 0 && (
          <p className="usr-msg">Nenhum usuário encontrado.</p>
        )}

        {!loading && usuarios.length > 0 && (
          <div className="usr-table-wrap">
            <table className="usr-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Nome</th>
                  <th>E-mail</th>
                  <th>Perfil</th>
                  <th>Ações</th>
                </tr>
              </thead>
              <tbody>
                {usuarios.map(u => (
                  <tr key={u.id}>
                    <td className="usr-col-id">{u.id}</td>
                    <td className="usr-col-name">{u.nome}</td>
                    <td className="usr-col-email">{u.email}</td>
                    <td className="usr-col-profile">
                      <span className={`usr-badge ${u.profile.toLowerCase()}`}>
                        {profileLabel(u.profile)}
                      </span>
                    </td>
                    <td className="usr-actions">
                      <button className="usr-btn-edit" onClick={() => openEdit(u)} title="Editar">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M17 3a2.83 2.83 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5Z"/></svg>
                      </button>
                      {deletingId === u.id ? (
                        <span className="usr-confirm-delete">
                          <span>Excluir?</span>
                          <button className="usr-btn-yes" onClick={() => handleDelete(u.id)}>Sim</button>
                          <button className="usr-btn-no" onClick={() => setDeletingId(null)}>Não</button>
                        </span>
                      ) : (
                        <button className="usr-btn-delete" onClick={() => setDeletingId(u.id)} title="Excluir">
                          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/><path d="M10 11v6"/><path d="M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/></svg>
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            <div className="usr-pagination">
              <div className="usr-pg-summary">
                <span className="usr-pg-total">Total: <b>{totalElements}</b></span>
                <span className="usr-pg-info">Página <b>{page + 1}</b> de <b>{totalPages}</b></span>
              </div>
              <div className="usr-pg-controls">
                <label className="usr-pg-size">
                  <span>Itens por página</span>
                  <select
                    aria-label="Itens por página"
                    className="usr-pg-select"
                    value={size}
                    onChange={e => { setSize(Number(e.target.value)); loadUsuarios(0, Number(e.target.value)); }}
                  >
                    {[5, 10, 20, 50].map(s => <option key={s} value={s}>{s}</option>)}
                  </select>
                </label>
                <div className="usr-pg-nav">
                  <button className="usr-pg-btn" disabled={page === 0} onClick={() => loadUsuarios(page - 1, size)}>&lt; Anterior</button>
                  <button className="usr-pg-btn" disabled={page + 1 >= totalPages} onClick={() => loadUsuarios(page + 1, size)}>Próxima &gt;</button>
                </div>
              </div>
            </div>
          </div>
        )}
      </main>

      {modalOpen && (
        <div className="modal-overlay" onClick={() => setModalOpen(false)}>
          <form className="modal-card" onClick={e => e.stopPropagation()} onSubmit={handleSave}>
            <h2 className="modal-title">{editingId === null ? 'Novo Usuário' : 'Editar Usuário'}</h2>

            {modalError && <div className="modal-error">{modalError}</div>}

            <label className="field">
              <span className="field-label">Nome</span>
              <div className="field-input-wrap">
                <input type="text" required placeholder="Nome completo" value={form.nome} onChange={e => setForm(f => ({ ...f, nome: e.target.value }))} />
              </div>
            </label>

            <label className="field">
              <span className="field-label">E-mail</span>
              <div className="field-input-wrap">
                <input type="email" required placeholder="email@exemplo.com" value={form.email} onChange={e => setForm(f => ({ ...f, email: e.target.value }))} />
              </div>
            </label>

            <label className="field">
              <span className="field-label">Senha {editingId !== null && <span className="field-hint">(deixe vazio para não alterar)</span>}</span>
              <div className="field-input-wrap">
                <input type="password" placeholder="••••••••" required={editingId === null} value={form.senha} onChange={e => setForm(f => ({ ...f, senha: e.target.value }))} />
              </div>
            </label>

            <label className="field">
              <span className="field-label">Perfil</span>
              <div className="field-input-wrap">
                <select className="field-select" value={form.profile} onChange={e => setForm(f => ({ ...f, profile: e.target.value as ProfileEnum }))}>
                  <option value="MEMBER">Membro</option>
                  <option value="ADMIN">Administrador</option>
                </select>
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
    </div>
  );
}
