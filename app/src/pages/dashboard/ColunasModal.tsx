import { useState, type FormEvent } from 'react';
import {
  createColuna,
  updateColuna,
  deleteColuna,
  reordenarColunas,
  type BoardColuna,
  type StatusEnum,
} from '../../services/api';

const CATEGORIA_LABELS: Record<StatusEnum, string> = {
  TODO: 'A Fazer',
  IN_PROGRESS: 'Em Progresso',
  DONE: 'Concluído',
};

const CORES_SUGERIDAS = ['#818cf8', '#60a5fa', '#22d3ee', '#fbbf24', '#fb923c', '#f472b6', '#a78bfa', '#34d399'];

interface Props {
  token: string;
  projetoId: number | null;
  colunas: BoardColuna[];
  contagem: Map<number, number>;
  onChanged: () => void;
  onClose: () => void;
}

interface EditState {
  nome: string;
  cor: string;
  categoria: StatusEnum;
  limiteWip: string;
}

export default function ColunasModal({ token, projetoId, colunas, contagem, onChanged, onClose }: Props) {
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  /* edição inline */
  const [editingId, setEditingId] = useState<number | null>(null);
  const [edit, setEdit] = useState<EditState>({ nome: '', cor: '', categoria: 'TODO', limiteWip: '' });

  /* exclusão com destino */
  const [deletingId, setDeletingId] = useState<number | null>(null);
  const [destinoId, setDestinoId] = useState<string>('');

  /* nova coluna */
  const [novaNome, setNovaNome] = useState('');
  const [novaCategoria, setNovaCategoria] = useState<StatusEnum>('TODO');
  const [novaCor, setNovaCor] = useState(CORES_SUGERIDAS[0]);

  async function run(action: () => Promise<unknown>, keepEditing = false) {
    setBusy(true);
    setError('');
    try {
      await action();
      if (!keepEditing) {
        setEditingId(null);
        setDeletingId(null);
      }
      onChanged();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro.');
    } finally {
      setBusy(false);
    }
  }

  function startEdit(c: BoardColuna) {
    setEditingId(c.id);
    setDeletingId(null);
    setError('');
    setEdit({
      nome: c.nome,
      cor: c.cor,
      categoria: c.categoria,
      limiteWip: c.limiteWip != null ? String(c.limiteWip) : '',
    });
  }

  function saveEdit(e: FormEvent) {
    e.preventDefault();
    if (editingId === null) return;
    run(() => updateColuna(token, editingId, {
      nome: edit.nome,
      cor: edit.cor,
      categoria: edit.categoria,
      limiteWip: edit.limiteWip ? Number(edit.limiteWip) : null,
      projetoId,
    }));
  }

  function addColuna(e: FormEvent) {
    e.preventDefault();
    run(async () => {
      await createColuna(token, { nome: novaNome, cor: novaCor, categoria: novaCategoria, projetoId });
      setNovaNome('');
    });
  }

  function mover(index: number, dir: -1 | 1) {
    const ids = colunas.map(c => c.id);
    const alvo = index + dir;
    if (alvo < 0 || alvo >= ids.length) return;
    [ids[index], ids[alvo]] = [ids[alvo], ids[index]];
    run(() => reordenarColunas(token, ids));
  }

  function confirmarExclusao(c: BoardColuna) {
    const temTarefas = (contagem.get(c.id) ?? 0) > 0;
    run(() => deleteColuna(token, c.id, temTarefas && destinoId ? Number(destinoId) : null));
  }

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-card modal-card--wide" onClick={e => e.stopPropagation()}>
        <h2 className="modal-title">Colunas do board</h2>
        <p className="cols-subtitle">
          {projetoId ? 'Personalize as colunas deste projeto.' : 'Personalize as colunas do board geral (tarefas sem projeto).'}
        </p>

        {error && <div className="modal-error">{error}</div>}

        <div className="cols-list">
          {colunas.map((c, i) => (
            <div key={c.id} className="cols-item">
              {editingId === c.id ? (
                <form className="cols-edit-form" onSubmit={saveEdit}>
                  <div className="cols-edit-row">
                    <input
                      type="color"
                      className="cols-color-input"
                      value={edit.cor}
                      onChange={e => setEdit(f => ({ ...f, cor: e.target.value }))}
                      title="Cor da coluna"
                    />
                    <input
                      type="text"
                      className="cols-name-input"
                      value={edit.nome}
                      required
                      minLength={2}
                      maxLength={100}
                      onChange={e => setEdit(f => ({ ...f, nome: e.target.value }))}
                      placeholder="Nome da coluna"
                    />
                  </div>
                  <div className="cols-edit-row">
                    <select
                      className="cols-select"
                      value={edit.categoria}
                      onChange={e => setEdit(f => ({ ...f, categoria: e.target.value as StatusEnum }))}
                      title="Categoria (define as regras de fluxo)"
                    >
                      {(Object.keys(CATEGORIA_LABELS) as StatusEnum[]).map(s => (
                        <option key={s} value={s}>{CATEGORIA_LABELS[s]}</option>
                      ))}
                    </select>
                    <input
                      type="number"
                      className="cols-wip-input"
                      min={1}
                      placeholder="Limite WIP"
                      value={edit.limiteWip}
                      onChange={e => setEdit(f => ({ ...f, limiteWip: e.target.value }))}
                      title="Limite de tarefas na coluna (vazio = sem limite)"
                    />
                    <button type="submit" className="cols-btn cols-btn--primary" disabled={busy}>Salvar</button>
                    <button type="button" className="cols-btn" onClick={() => setEditingId(null)}>Cancelar</button>
                  </div>
                </form>
              ) : (
                <>
                  <span className="cols-swatch" style={{ background: c.cor }} />
                  <div className="cols-info">
                    <span className="cols-nome">{c.nome}</span>
                    <span className="cols-meta">
                      {CATEGORIA_LABELS[c.categoria]}
                      {c.limiteWip != null && ` · WIP ${c.limiteWip}`}
                      {` · ${contagem.get(c.id) ?? 0} tarefa(s)`}
                    </span>
                  </div>
                  <div className="cols-actions">
                    <button className="cols-icon-btn" disabled={i === 0 || busy} onClick={() => mover(i, -1)} title="Mover para a esquerda">↑</button>
                    <button className="cols-icon-btn" disabled={i === colunas.length - 1 || busy} onClick={() => mover(i, 1)} title="Mover para a direita">↓</button>
                    <button className="cols-icon-btn" onClick={() => startEdit(c)} title="Editar">✎</button>
                    <button
                      className="cols-icon-btn cols-icon-btn--danger"
                      disabled={colunas.length <= 1 || busy}
                      onClick={() => { setDeletingId(c.id); setEditingId(null); setDestinoId(''); setError(''); }}
                      title="Excluir"
                    >🗑</button>
                  </div>
                </>
              )}

              {deletingId === c.id && (
                <div className="cols-delete-confirm">
                  {(contagem.get(c.id) ?? 0) > 0 ? (
                    <>
                      <span>Mover {contagem.get(c.id)} tarefa(s) para:</span>
                      <select className="cols-select" value={destinoId} onChange={e => setDestinoId(e.target.value)}>
                        <option value="">Selecione…</option>
                        {colunas.filter(o => o.id !== c.id).map(o => (
                          <option key={o.id} value={o.id}>{o.nome}</option>
                        ))}
                      </select>
                      <button
                        className="cols-btn cols-btn--danger"
                        disabled={!destinoId || busy}
                        onClick={() => confirmarExclusao(c)}
                      >Excluir</button>
                    </>
                  ) : (
                    <>
                      <span>Excluir a coluna “{c.nome}”?</span>
                      <button className="cols-btn cols-btn--danger" disabled={busy} onClick={() => confirmarExclusao(c)}>Excluir</button>
                    </>
                  )}
                  <button className="cols-btn" onClick={() => setDeletingId(null)}>Cancelar</button>
                </div>
              )}
            </div>
          ))}
        </div>

        <form className="cols-add-form" onSubmit={addColuna}>
          <span className="cols-add-label">Nova coluna</span>
          <div className="cols-edit-row">
            <input
              type="color"
              className="cols-color-input"
              value={novaCor}
              onChange={e => setNovaCor(e.target.value)}
              title="Cor da coluna"
            />
            <input
              type="text"
              className="cols-name-input"
              placeholder="Ex.: Em Revisão"
              value={novaNome}
              required
              minLength={2}
              maxLength={100}
              onChange={e => setNovaNome(e.target.value)}
            />
            <select className="cols-select" value={novaCategoria} onChange={e => setNovaCategoria(e.target.value as StatusEnum)}>
              {(Object.keys(CATEGORIA_LABELS) as StatusEnum[]).map(s => (
                <option key={s} value={s}>{CATEGORIA_LABELS[s]}</option>
              ))}
            </select>
            <button type="submit" className="cols-btn cols-btn--primary" disabled={busy || !novaNome.trim()}>Adicionar</button>
          </div>
        </form>

        <div className="modal-actions">
          <button type="button" className="modal-btn-cancel" onClick={onClose}>Fechar</button>
        </div>
      </div>
    </div>
  );
}
