import { useEffect, useMemo, useState, useCallback, useRef, type FormEvent, type DragEvent } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  fetchTarefas,
  fetchTarefasFiltro,
  createTarefa,
  updateTarefa,
  deleteTarefa,
  updateTarefaStatus,
  moverTarefaColuna,
  atribuirResponsavel,
  fetchTarefaHistorico,
  fetchProjetos,
  fetchUsuarios,
  fetchColunas,
  type Tarefa,
  type TarefaHistorico,
  type TarefaRequest,
  type TarefaFiltroParams,
  type StatusEnum,
  type PrioridadeEnum,
  type Projeto,
  type Usuario,
  type BoardColuna,
} from '../../services/api';
import RelatorioModal from '../relatorio/RelatorioModal';
import ColunasModal from './ColunasModal';
import './DashboardPage.css';

const PRIORIDADE_LABELS: Record<PrioridadeEnum, string> = {
  LOW: 'Baixa',
  MEDIUM: 'Média',
  HIGH: 'Alta',
  CRITICAL: 'Crítica',
};

const CAMPO_LABELS: Record<string, string> = {
  status: 'Status',
  responsavel: 'Responsável',
  titulo: 'Título',
  descricao: 'Descrição',
  prioridade: 'Prioridade',
  prazo: 'Prazo',
  projeto: 'Projeto',
  coluna: 'Coluna',
};

function translateCampo(campo: string) {
  return CAMPO_LABELS[campo.toLowerCase()] ?? campo;
}

function translateValor(campo: string, valor: string | null): string {
  if (!valor) return '—';
  const c = campo.toLowerCase();
  if (c === 'status') return { TODO: 'A Fazer', IN_PROGRESS: 'Em Progresso', DONE: 'Concluído' }[valor] ?? valor;
  if (c === 'prioridade') return { LOW: 'Baixa', MEDIUM: 'Média', HIGH: 'Alta', CRITICAL: 'Crítica' }[valor] ?? valor;
  return valor;
}

function nowLocal() {
  const d = new Date();
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

function formatDateTime(iso: string) {
  return new Date(iso).toLocaleString('pt-BR', {
    day: '2-digit', month: 'short', year: 'numeric',
    hour: '2-digit', minute: '2-digit',
  });
}

const emptyForm: TarefaRequest = {
  titulo: '',
  descricao: '',
  status: 'TODO',
  colunaId: null,
  prioridade: 'MEDIUM',
  prazo: null,
  responsavelId: null,
  projetoId: null,
};

export default function DashboardPage() {
  const { token, logout, userEmail } = useAuth();
  const [searchParams] = useSearchParams();
  const [tarefas, setTarefas] = useState<Tarefa[]>([]);
  const [projetos, setProjetos] = useState<Projeto[]>([]);
  const [usuarios, setUsuarios] = useState<Usuario[]>([]);
  const [colunas, setColunas] = useState<BoardColuna[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  /* filters */
  const [filtroTexto, setFiltroTexto] = useState('');
  const [filtroProjeto, setFiltroProjeto] = useState<string>(searchParams.get('projeto') ?? '');
  const [filtroPrioridade, setFiltroPrioridade] = useState<string>('');
  const [filtroResponsavel, setFiltroResponsavel] = useState<string>('');
  const [filtersActive, setFiltersActive] = useState(false);

  const boardProjetoId = filtroProjeto ? Number(filtroProjeto) : null;

  /* modal */
  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState<TarefaRequest>(emptyForm);
  const [formColunas, setFormColunas] = useState<BoardColuna[]>([]);
  const [modalError, setModalError] = useState('');
  const [saving, setSaving] = useState(false);

  /* modal tabs / histórico */
  const [modalTab, setModalTab] = useState<'detalhes' | 'historico'>('detalhes');
  const [historico, setHistorico] = useState<TarefaHistorico[]>([]);
  const [historicoLoading, setHistoricoLoading] = useState(false);

  /* delete */
  const [deletingId, setDeletingId] = useState<number | null>(null);

  /* relatorio / colunas */
  const [relatorioOpen, setRelatorioOpen] = useState(false);
  const [colunasOpen, setColunasOpen] = useState(false);

  /* toast */
  const [toast, setToast] = useState('');
  const toastTimer = useRef<ReturnType<typeof setTimeout> | null>(null);
  function showToast(msg: string) {
    setToast(msg);
    if (toastTimer.current !== null) {
      clearTimeout(toastTimer.current);
    }
    toastTimer.current = setTimeout(() => setToast(''), 5000);
  }

  /* drag & drop */
  const [draggingId, setDraggingId] = useState<number | null>(null);
  const [dropTarget, setDropTarget] = useState<number | null>(null);
  const dragRef = useRef(false);

  const loadTarefas = useCallback(async () => {
    if (!token) return;
    setLoading(true);
    setError('');
    try {
      const filtro: TarefaFiltroParams = {};
      if (filtroTexto) filtro.texto = filtroTexto;
      if (filtroProjeto) filtro.projetoId = Number(filtroProjeto);
      if (filtroPrioridade) filtro.prioridade = filtroPrioridade as PrioridadeEnum;
      if (filtroResponsavel) filtro.responsavelId = Number(filtroResponsavel);

      const hasFilter = Object.keys(filtro).length > 0;
      setFiltersActive(hasFilter);
      const data = hasFilter
        ? await fetchTarefasFiltro(token, filtro)
        : await fetchTarefas(token);
      setTarefas(data);
    } catch (err) {
      if (err instanceof Error && err.message === 'UNAUTHORIZED') { logout(); return; }
      setError(err instanceof Error ? err.message : 'Erro ao carregar tarefas.');
    } finally {
      setLoading(false);
    }
  }, [token, logout, filtroTexto, filtroProjeto, filtroPrioridade, filtroResponsavel]);

  const loadColunas = useCallback(async () => {
    if (!token) return;
    try {
      const data = await fetchColunas(token, boardProjetoId);
      setColunas(data);
    } catch (err) {
      if (err instanceof Error && err.message === 'UNAUTHORIZED') { logout(); return; }
      showToast(err instanceof Error ? err.message : 'Erro ao carregar colunas.');
    }
  }, [token, logout, boardProjetoId]);

  useEffect(() => {
    if (!token) return;
    Promise.all([fetchProjetos(token), fetchUsuarios(token)])
      .then(([p, u]) => { setProjetos(p); setUsuarios(u.content); })
      .catch(() => {});
  }, [token]);

  useEffect(() => { loadTarefas(); }, [loadTarefas]);
  useEffect(() => { loadColunas(); }, [loadColunas]);

  /* agrupamento por coluna:
     - tarefa do board atual → coluna dela;
     - tarefa de outro board (visão "todos os projetos") → primeira coluna com a mesma categoria. */
  const cardsPorColuna = useMemo(() => {
    const map = new Map<number, Tarefa[]>();
    colunas.forEach(c => map.set(c.id, []));
    for (const t of tarefas) {
      let alvo: BoardColuna | undefined;
      if (t.coluna) {
        alvo = colunas.find(c => c.id === t.coluna!.id);
      }
      if (!alvo) {
        alvo = colunas.find(c => c.categoria === t.status) ?? colunas[0];
      }
      if (alvo) map.get(alvo.id)!.push(t);
    }
    return map;
  }, [tarefas, colunas]);

  const contagemPorColuna = useMemo(() => {
    const map = new Map<number, number>();
    cardsPorColuna.forEach((cards, id) => map.set(id, cards.length));
    return map;
  }, [cardsPorColuna]);

  /* mover tarefa para coluna */
  async function handleMoverParaColuna(t: Tarefa, col: BoardColuna, autoAssign = false) {
    if (!token) return;
    try {
      const mesmoBoard = (t.projeto?.id ?? null) === boardProjetoId;
      let updated = mesmoBoard
        ? await moverTarefaColuna(token, t.id, col.id)
        : await updateTarefaStatus(token, t.id, col.categoria);
      if (autoAssign) {
        const currentUser = usuarios.find(u => u.email === userEmail);
        if (currentUser) {
          updated = await atribuirResponsavel(token, t.id, currentUser.id);
        }
      }
      setTarefas(prev => prev.map(x => (x.id === updated.id ? updated : x)));
    } catch (err) {
      if (err instanceof Error && err.message === 'UNAUTHORIZED') { logout(); return; }
      showToast(err instanceof Error ? err.message : 'Erro.');
    }
  }

  /* CRUD */
  function openCreate(coluna?: BoardColuna) {
    setEditingId(null);
    setModalTab('detalhes');
    setForm({
      ...emptyForm,
      status: coluna?.categoria ?? 'TODO',
      colunaId: coluna?.id ?? null,
      prazo: nowLocal(),
      projetoId: boardProjetoId,
    });
    setFormColunas(colunas);
    setModalError('');
    setModalOpen(true);
  }

  function openEdit(t: Tarefa) {
    setEditingId(t.id);
    setModalTab('detalhes');
    setHistorico([]);
    setForm({
      titulo: t.titulo,
      descricao: t.descricao,
      status: t.status,
      colunaId: t.coluna?.id ?? null,
      prioridade: t.prioridade,
      prazo: t.prazo ? t.prazo.slice(0, 10) : null,
      responsavelId: t.responsavel?.id ?? null,
      projetoId: t.projeto?.id ?? null,
    });
    setModalError('');
    setModalOpen(true);
    if (token) {
      fetchColunas(token, t.projeto?.id ?? null)
        .then(setFormColunas)
        .catch(() => setFormColunas([]));
    }
  }

  function handleFormProjetoChange(projetoId: number | null) {
    setForm(f => ({ ...f, projetoId, colunaId: null }));
    if (token) {
      fetchColunas(token, projetoId)
        .then(setFormColunas)
        .catch(() => setFormColunas([]));
    }
  }

  function handleFormColunaChange(colunaId: number | null) {
    const coluna = formColunas.find(c => c.id === colunaId);
    setForm(f => ({
      ...f,
      colunaId,
      status: coluna?.categoria ?? f.status,
    }));
  }

  async function handleSave(e: FormEvent) {
    e.preventDefault();
    if (!token) return;
    setSaving(true);
    setModalError('');
    try {
      if (editingId === null) {
        await createTarefa(token, form);
      } else {
        await updateTarefa(token, editingId, form);
      }
      setModalOpen(false);
      loadTarefas();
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
      await deleteTarefa(token, id);
      setDeletingId(null);
      setTarefas(prev => prev.filter(t => t.id !== id));
    } catch (err) {
      if (err instanceof Error && err.message === 'UNAUTHORIZED') { logout(); return; }
      showToast(err instanceof Error ? err.message : 'Erro ao excluir.');
    }
  }

  async function loadHistorico() {
    if (!token || !editingId) return;
    setHistoricoLoading(true);
    try {
      const data = await fetchTarefaHistorico(token, editingId);
      setHistorico(data);
    } catch (err) {
      if (err instanceof Error && err.message === 'UNAUTHORIZED') { logout(); return; }
      showToast(err instanceof Error ? err.message : 'Erro ao carregar histórico.');
    } finally {
      setHistoricoLoading(false);
    }
  }

  /* drag & drop handlers */
  function onDragStart(e: DragEvent, t: Tarefa) {
    dragRef.current = true;
    setDraggingId(t.id);
    e.dataTransfer.effectAllowed = 'move';
    e.dataTransfer.setData('text/plain', String(t.id));
  }
  function onDragEnd() {
    setDraggingId(null);
    setDropTarget(null);
    setTimeout(() => { dragRef.current = false; }, 0);
  }
  function onDragOver(e: DragEvent, colId: number) {
    e.preventDefault();
    e.dataTransfer.dropEffect = 'move';
    setDropTarget(colId);
  }
  function onDragLeave(e: DragEvent, colId: number) {
    const related = e.relatedTarget as Node | null;
    const current = e.currentTarget as Node;
    if (!related || !current.contains(related)) {
      if (dropTarget === colId) setDropTarget(null);
    }
  }
  function onDrop(e: DragEvent, col: BoardColuna) {
    e.preventDefault();
    setDropTarget(null);
    const id = Number(e.dataTransfer.getData('text/plain'));
    const tarefa = tarefas.find(t => t.id === id);
    if (!tarefa) return;
    const colunaAtualId = tarefa.coluna?.id ?? colunas.find(c => c.categoria === tarefa.status)?.id;
    if (colunaAtualId === col.id) return;
    const autoAssign = tarefa.status === 'TODO' && tarefa.responsavel === null && col.categoria !== 'TODO';
    handleMoverParaColuna(tarefa, col, autoAssign);
  }

  function clearFilters() {
    setFiltroTexto('');
    setFiltroProjeto('');
    setFiltroPrioridade('');
    setFiltroResponsavel('');
  }

  function formatDate(iso: string | null) {
    if (!iso) return null;
    return new Date(iso).toLocaleDateString('pt-BR', { day: '2-digit', month: 'short' });
  }

  function isOverdue(t: Tarefa) {
    return !!t.prazo && t.status !== 'DONE' && t.prazo.slice(0, 10) < nowLocal();
  }

  return (
    <div className="dash-wrapper">
      <header className="dash-header">
        <h1 className="dash-brand">📋 Tarefas</h1>
        <nav className="dash-nav">
          <Link to="/usuario" className="dash-nav-link">Usuários</Link>
          <Link to="/projeto" className="dash-nav-link">Projetos</Link>
          <Link to="/" className="dash-nav-link active">Tarefas</Link>
        </nav>
        <button className="dash-logout" onClick={logout}>Sair</button>
      </header>

      {/* ─── Filter bar ─── */}
      <div className="kb-filters">
        <div className="kb-filters-row">
          <div className="kb-search-wrap">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
            <input
              type="text"
              className="kb-search"
              placeholder="Buscar tarefas…"
              value={filtroTexto}
              onChange={e => setFiltroTexto(e.target.value)}
            />
          </div>
          <select className="kb-filter-select" value={filtroProjeto} onChange={e => setFiltroProjeto(e.target.value)}>
            <option value="">Todos os projetos</option>
            {projetos.map(p => <option key={p.id} value={p.id}>{p.nome}</option>)}
          </select>
          <select className="kb-filter-select" value={filtroPrioridade} onChange={e => setFiltroPrioridade(e.target.value)}>
            <option value="">Todas prioridades</option>
            <option value="CRITICAL">Crítica</option>
            <option value="HIGH">Alta</option>
            <option value="MEDIUM">Média</option>
            <option value="LOW">Baixa</option>
          </select>
          <select className="kb-filter-select" value={filtroResponsavel} onChange={e => setFiltroResponsavel(e.target.value)}>
            <option value="">Todos responsáveis</option>
            {usuarios.map(u => <option key={u.id} value={u.id}>{u.nome}</option>)}
          </select>
          {filtersActive && (
            <button className="kb-clear-btn" onClick={clearFilters}>Limpar</button>
          )}
          <button className="kb-cols-btn" onClick={() => setColunasOpen(true)} title="Gerenciar colunas do board">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><rect x="3" y="3" width="7" height="18" rx="1"/><rect x="14" y="3" width="7" height="12" rx="1"/></svg>
            Colunas
          </button>
          {filtroProjeto && (
            <button className="kb-report-btn" onClick={() => setRelatorioOpen(true)} title="Relatório do projeto">📊 Relatório</button>
          )}
          <button className="kb-new-btn" onClick={() => openCreate()}>+ Nova Tarefa</button>
        </div>
      </div>

      {/* ─── Kanban board ─── */}
      <main className="kb-board">
        {loading && <p className="kb-msg">Carregando…</p>}
        {error && <p className="kb-msg kb-msg--error">{error}</p>}

        {!loading && (
          <div className="kb-columns">
            {colunas.map((col, colIndex) => {
              const cards = cardsPorColuna.get(col.id) ?? [];
              const overLimit = col.limiteWip != null && cards.length >= col.limiteWip;
              return (
                <div
                  key={col.id}
                  className={`kb-col${dropTarget === col.id ? ' kb-col--drop-target' : ''}`}
                  style={{ ['--col-accent' as string]: col.cor }}
                  onDragOver={e => onDragOver(e, col.id)}
                  onDragLeave={e => onDragLeave(e, col.id)}
                  onDrop={e => onDrop(e, col)}
                >
                  <div className="kb-col-header">
                    <span className="kb-col-dot" style={{ background: col.cor }} />
                    <span className="kb-col-title" title={`Categoria: ${translateValor('status', col.categoria)}`}>{col.nome}</span>
                    <span className={`kb-col-count${overLimit ? ' kb-col-count--over' : ''}`}>
                      {cards.length}{col.limiteWip != null ? `/${col.limiteWip}` : ''}
                    </span>
                    <button className="kb-col-add" onClick={() => openCreate(col)} title="Criar tarefa nesta coluna">+</button>
                  </div>

                  <div className="kb-col-body">
                    {cards.map(t => (
                      <div
                        key={t.id}
                        className={`kb-card${draggingId === t.id ? ' kb-card--dragging' : ''}`}
                        draggable
                        onDragStart={e => onDragStart(e, t)}
                        onDragEnd={onDragEnd}
                        onClick={() => { if (!dragRef.current) openEdit(t); }}
                      >
                        {/* priority stripe */}
                        <div className={`kb-card-stripe kb-pri-${t.prioridade.toLowerCase()}`} />

                        <div className="kb-card-body">
                          <div className="kb-card-top">
                            {t.projeto && <span className="kb-card-project">{t.projeto.nome}</span>}
                            <span className={`kb-card-pri kb-pri-${t.prioridade.toLowerCase()}`}>
                              {PRIORIDADE_LABELS[t.prioridade]}
                            </span>
                          </div>

                          <h4 className="kb-card-title">{t.titulo}</h4>
                          {t.descricao && <p className="kb-card-desc">{t.descricao}</p>}

                          <div className="kb-card-meta">
                            {t.prazo && (
                              <span className={`kb-card-date${isOverdue(t) ? ' kb-card-date--overdue' : ''}`} title={`Prazo: ${t.prazo}`}>
                                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
                                {formatDate(t.prazo)}
                              </span>
                            )}
                            {t.responsavel && (
                              <span className="kb-card-assignee" title={t.responsavel.email}>
                                <span className="kb-avatar-xs">{t.responsavel.nome.charAt(0).toUpperCase()}</span>
                                {t.responsavel.nome}
                              </span>
                            )}
                          </div>

                          {/* actions */}
                          <div className="kb-card-actions" onClick={e => e.stopPropagation()}>
                            {colIndex > 0 && (
                              <button
                                className="kb-card-btn"
                                onClick={() => handleMoverParaColuna(t, colunas[colIndex - 1])}
                                title={`Mover p/ ${colunas[colIndex - 1].nome}`}
                              >
                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><polyline points="15 18 9 12 15 6"/></svg>
                              </button>
                            )}
                            {colIndex < colunas.length - 1 && (
                              <button
                                className="kb-card-btn"
                                onClick={() => {
                                  const destino = colunas[colIndex + 1];
                                  const autoAssign = t.status === 'TODO' && t.responsavel === null && destino.categoria !== 'TODO';
                                  handleMoverParaColuna(t, destino, autoAssign);
                                }}
                                title={`Mover p/ ${colunas[colIndex + 1].nome}`}
                              >
                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><polyline points="9 18 15 12 9 6"/></svg>
                              </button>
                            )}
                            {deletingId === t.id ? (
                              <span className="kb-confirm-del">
                                <button className="kb-btn-yes" onClick={() => handleDelete(t.id)}>Sim</button>
                                <button className="kb-btn-no" onClick={() => setDeletingId(null)}>Não</button>
                              </span>
                            ) : (
                              <button className="kb-card-btn kb-card-btn--danger" onClick={() => setDeletingId(t.id)} title="Excluir">
                                <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6"/><path d="M10 11v6"/><path d="M14 11v6"/></svg>
                              </button>
                            )}
                          </div>
                        </div>
                      </div>
                    ))}
                    {cards.length === 0 && (
                      <p className="kb-empty">Sem tarefas</p>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </main>

      {/* ─── Modal create/edit ─── */}
      {modalOpen && (
        <div className="modal-overlay" onClick={() => setModalOpen(false)}>
          <form className="modal-card modal-card--wide" onClick={e => e.stopPropagation()} onSubmit={handleSave}>
            <h2 className="modal-title">{editingId === null ? 'Nova Tarefa' : 'Editar Tarefa'}</h2>

            {editingId !== null && (
              <div className="modal-tabs">
                <button
                  type="button"
                  className={`modal-tab${modalTab === 'detalhes' ? ' modal-tab--active' : ''}`}
                  onClick={() => setModalTab('detalhes')}
                >Detalhes</button>
                <button
                  type="button"
                  className={`modal-tab${modalTab === 'historico' ? ' modal-tab--active' : ''}`}
                  onClick={() => { setModalTab('historico'); loadHistorico(); }}
                >Histórico</button>
              </div>
            )}

            {/* ── Detalhes tab ── */}
            {modalTab === 'detalhes' && (
              <>
                {modalError && <div className="modal-error">{modalError}</div>}

                <label className="field">
                  <span className="field-label">Título</span>
                  <div className="field-input-wrap">
                    <input type="text" required placeholder="Título da tarefa" value={form.titulo} onChange={e => setForm(f => ({ ...f, titulo: e.target.value }))} />
                  </div>
                </label>

                <label className="field">
                  <span className="field-label">Descrição</span>
                  <div className="field-input-wrap">
                    <textarea className="field-textarea" placeholder="Descreva a tarefa…" rows={3} value={form.descricao} onChange={e => setForm(f => ({ ...f, descricao: e.target.value }))} />
                  </div>
                </label>

                <div className="modal-row">
                  <label className="field field--half">
                    <span className="field-label">Coluna</span>
                    <div className="field-input-wrap">
                      <select
                        className="field-select"
                        value={form.colunaId ?? ''}
                        onChange={e => handleFormColunaChange(e.target.value ? Number(e.target.value) : null)}
                      >
                        {form.colunaId == null && <option value="">Automática</option>}
                        {formColunas.map(c => <option key={c.id} value={c.id}>{c.nome}</option>)}
                      </select>
                    </div>
                  </label>
                  <label className="field field--half">
                    <span className="field-label">Prioridade</span>
                    <div className="field-input-wrap">
                      <select className="field-select" value={form.prioridade} onChange={e => setForm(f => ({ ...f, prioridade: e.target.value as PrioridadeEnum }))}>
                        <option value="LOW">Baixa</option>
                        <option value="MEDIUM">Média</option>
                        <option value="HIGH">Alta</option>
                        <option value="CRITICAL">Crítica</option>
                      </select>
                    </div>
                  </label>
                </div>

                <div className="modal-row">
                  <label className="field field--half">
                    <span className="field-label">Projeto</span>
                    <div className="field-input-wrap">
                      <select className="field-select" value={form.projetoId ?? ''} onChange={e => handleFormProjetoChange(e.target.value ? Number(e.target.value) : null)} disabled={editingId === null && !!filtroProjeto}>
                        <option value="">Nenhum</option>
                        {projetos.map(p => <option key={p.id} value={p.id}>{p.nome}</option>)}
                      </select>
                    </div>
                  </label>
                  <label className="field field--half">
                    <span className="field-label">Responsável</span>
                    <div className="field-input-wrap">
                      <select className="field-select" value={form.responsavelId ?? ''} onChange={e => setForm(f => ({ ...f, responsavelId: e.target.value ? Number(e.target.value) : null }))}>
                        <option value="">Nenhum</option>
                        {usuarios.map(u => <option key={u.id} value={u.id}>{u.nome}</option>)}
                      </select>
                    </div>
                  </label>
                </div>

                <label className="field">
                  <span className="field-label">Prazo</span>
                  <div className="field-input-wrap">
                    <input type="date" lang="pt-BR" className="field-date" value={form.prazo ?? ''} onChange={e => setForm(f => ({ ...f, prazo: e.target.value || null }))} />
                  </div>
                </label>

                <div className="modal-actions">
                  <button type="button" className="modal-btn-cancel" onClick={() => setModalOpen(false)}>Cancelar</button>
                  <button type="submit" className="modal-btn-save" disabled={saving}>
                    {saving ? <span className="spinner" /> : 'Salvar'}
                  </button>
                </div>
              </>
            )}

            {/* ── Histórico tab ── */}
            {modalTab === 'historico' && (
              <>
                <div className="modal-historico">
                  {historicoLoading && <p className="modal-hist-empty">Carregando…</p>}
                  {!historicoLoading && historico.length === 0 && (
                    <p className="modal-hist-empty">Nenhum histórico registrado.</p>
                  )}
                  {historico.map(h => (
                    <div key={h.id} className="hist-item">
                      <div className="hist-item-header">
                        <span className="hist-avatar">
                          {h.alteradoPor ? h.alteradoPor.nome.charAt(0).toUpperCase() : '?'}
                        </span>
                        <div className="hist-item-info">
                          <span className="hist-nome">{h.alteradoPor?.nome ?? 'Sistema'}</span>
                          <span className="hist-data">{formatDateTime(h.dataAlteracao)}</span>
                        </div>
                        <span className="hist-campo">{translateCampo(h.campo)}</span>
                      </div>
                      <div className="hist-item-change">
                        <span className="hist-val hist-val--old">{translateValor(h.campo, h.valorAnterior)}</span>
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" className="hist-arrow"><line x1="5" y1="12" x2="19" y2="12"/><polyline points="12 5 19 12 12 19"/></svg>
                        <span className="hist-val hist-val--new">{translateValor(h.campo, h.valorNovo)}</span>
                      </div>
                    </div>
                  ))}
                </div>
                <div className="modal-actions">
                  <button type="button" className="modal-btn-cancel" onClick={() => setModalOpen(false)}>Fechar</button>
                </div>
              </>
            )}
          </form>
        </div>
      )}

      {/* ─── Colunas ─── */}
      {colunasOpen && token && (
        <ColunasModal
          token={token}
          projetoId={boardProjetoId}
          colunas={colunas}
          contagem={contagemPorColuna}
          onChanged={() => { loadColunas(); loadTarefas(); }}
          onClose={() => setColunasOpen(false)}
        />
      )}

      {/* ─── Relatório ─── */}
      {relatorioOpen && filtroProjeto && token && (
        <RelatorioModal token={token} projetoId={Number(filtroProjeto)} onClose={() => setRelatorioOpen(false)} />
      )}

      {/* ─── Toast ─── */}
      {toast && (
        <div className="kb-toast" onClick={() => setToast('')}>
          <span className="kb-toast-icon">⚠️</span>
          <span className="kb-toast-msg">{toast}</span>
          <button className="kb-toast-close">×</button>
        </div>
      )}
    </div>
  );
}
