const API_BASE = import.meta.env.VITE_API_BASE;

export function decodeTokenPayload<T = Record<string, unknown>>(token: string): T | null {
  try {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(base64)) as T;
  } catch {
    return null;
  }
}

async function handleApiError(res: Response, fallback: string): Promise<never> {
  if (res.status === 401 || res.status === 403) throw new Error('UNAUTHORIZED');
  try {
    const body = await res.json();
    if (body?.message) {
      if (typeof body.message === 'string') {
        throw new Error(body.message);
      }
      if (typeof body.message === 'object') {
        const msgs = Object.values(body.message).filter(Boolean).join('; ');
        if (msgs) throw new Error(msgs);
      }
    }
  } catch (e) {
    if (e instanceof Error && e.message !== 'UNAUTHORIZED' && e.message !== fallback) {
      if (e.message) throw e;
    }
  }
  throw new Error(fallback);
}

interface LoginRequest {
  email: string;
  senha: string;
}

interface LoginResponse {
  token: string;
}

export async function login(data: LoginRequest): Promise<LoginResponse> {
  const res = await fetch(`${API_BASE}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });

  if (!res.ok) {
    if (res.status === 401) throw new Error('E-mail ou senha inválidos.');
    await handleApiError(res, 'Erro ao fazer login.');
  }

  return res.json() as Promise<LoginResponse>;
}

export type ProfileEnum = 'ADMIN' | 'MEMBER';

export interface CreateUsuarioRequest {
  nome: string;
  email: string;
  senha: string;
  profile: ProfileEnum;
}

export interface Usuario {
  id: number;
  nome: string;
  email: string;
  senha?: string;
  profile: ProfileEnum;
}

export interface UsuarioPage {
  content: Usuario[];
  totalPages: number;
  totalElements: number;
  number: number;
  size: number;
}

export async function fetchUsuarios(token: string, page = 0, size = 10): Promise<UsuarioPage> {
  const res = await fetch(`${API_BASE}/usuario?page=${page}&size=${size}`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao buscar usuários.');
  return await res.json();
}

export async function fetchUsuario(token: string, id: number): Promise<Usuario> {
  const res = await fetch(`${API_BASE}/usuario/${id}`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao buscar usuário.');
  return res.json() as Promise<Usuario>;
}

export async function createUsuario(data: CreateUsuarioRequest): Promise<void> {
  const res = await fetch(`${API_BASE}/usuario`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) await handleApiError(res, 'Erro ao criar usuário.');
}

export async function updateUsuario(token: string, id: number, data: Partial<CreateUsuarioRequest>): Promise<void> {
  const res = await fetch(`${API_BASE}/usuario/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
    body: JSON.stringify(data),
  });
  if (!res.ok) await handleApiError(res, 'Erro ao atualizar usuário.');
}

export async function deleteUsuario(token: string, id: number): Promise<void> {
  const res = await fetch(`${API_BASE}/usuario/${id}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao excluir usuário.');
}

export type StatusEnum = 'TODO' | 'IN_PROGRESS' | 'DONE';
export type PrioridadeEnum = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export interface BoardColuna {
  id: number;
  nome: string;
  cor: string;
  categoria: StatusEnum;
  ordem: number;
  limiteWip: number | null;
  projetoId: number | null;
}

export interface BoardColunaRequest {
  nome: string;
  cor?: string | null;
  categoria: StatusEnum;
  limiteWip?: number | null;
  projetoId?: number | null;
}

export async function fetchColunas(token: string, projetoId?: number | null): Promise<BoardColuna[]> {
  const query = projetoId != null ? `?projetoId=${projetoId}` : '';
  const res = await fetch(`${API_BASE}/coluna${query}`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao buscar colunas.');
  return res.json() as Promise<BoardColuna[]>;
}

export async function createColuna(token: string, data: BoardColunaRequest): Promise<BoardColuna> {
  const res = await fetch(`${API_BASE}/coluna`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
    body: JSON.stringify(data),
  });
  if (!res.ok) await handleApiError(res, 'Erro ao criar coluna.');
  return res.json() as Promise<BoardColuna>;
}

export async function updateColuna(token: string, id: number, data: BoardColunaRequest): Promise<BoardColuna> {
  const res = await fetch(`${API_BASE}/coluna/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
    body: JSON.stringify(data),
  });
  if (!res.ok) await handleApiError(res, 'Erro ao atualizar coluna.');
  return res.json() as Promise<BoardColuna>;
}

export async function reordenarColunas(token: string, colunaIds: number[]): Promise<BoardColuna[]> {
  const res = await fetch(`${API_BASE}/coluna/reordenar`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
    body: JSON.stringify(colunaIds),
  });
  if (!res.ok) await handleApiError(res, 'Erro ao reordenar colunas.');
  return res.json() as Promise<BoardColuna[]>;
}

export async function deleteColuna(token: string, id: number, destinoId?: number | null): Promise<void> {
  const query = destinoId != null ? `?destinoId=${destinoId}` : '';
  const res = await fetch(`${API_BASE}/coluna/${id}${query}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao excluir coluna.');
}

export interface ResponsavelDto {
  id: number;
  nome: string;
  email: string;
}

export interface ProjetoResumoDto {
  id: number;
  nome: string;
}

export interface Tarefa {
  id: number;
  titulo: string;
  descricao: string;
  status: StatusEnum;
  coluna: BoardColuna | null;
  prioridade: PrioridadeEnum;
  dataCriacao: string;
  dataAtualizacao: string;
  prazo: string | null;
  responsavel: ResponsavelDto | null;
  projeto: ProjetoResumoDto | null;
}

export interface TarefaRequest {
  titulo: string;
  descricao: string;
  status: StatusEnum;
  colunaId?: number | null;
  prioridade: PrioridadeEnum;
  prazo?: string | null;
  responsavelId?: number | null;
  projetoId?: number | null;
}

export interface TarefaFiltroParams {
  texto?: string;
  status?: StatusEnum;
  prioridade?: PrioridadeEnum;
  responsavelId?: number;
  projetoId?: number;
  ordenarPor?: string;
  direcao?: string;
}

export async function fetchTarefas(token: string): Promise<Tarefa[]> {
  const res = await fetch(`${API_BASE}/tarefa`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao buscar tarefas.');
  const body = await res.json();
  return Array.isArray(body) ? body : body.content ?? [];
}

export async function fetchTarefasFiltro(token: string, filtro: TarefaFiltroParams): Promise<Tarefa[]> {
  const params = new URLSearchParams();
  for (const [k, v] of Object.entries(filtro)) {
    if (v !== undefined && v !== null && v !== '') params.append(k, String(v));
  }
  const res = await fetch(`${API_BASE}/tarefa/filtrar?${params}`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao buscar tarefas.');
  const body = await res.json();
  return Array.isArray(body) ? body : body.content ?? [];
}

export async function createTarefa(token: string, data: TarefaRequest): Promise<Tarefa> {
  const res = await fetch(`${API_BASE}/tarefa`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
    body: JSON.stringify(data),
  });
  if (!res.ok) await handleApiError(res, 'Erro ao criar tarefa.');
  return res.json() as Promise<Tarefa>;
}

export async function updateTarefa(token: string, id: number, data: TarefaRequest): Promise<Tarefa> {
  const res = await fetch(`${API_BASE}/tarefa/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
    body: JSON.stringify(data),
  });
  if (!res.ok) await handleApiError(res, 'Erro ao atualizar tarefa.');
  return res.json() as Promise<Tarefa>;
}

export async function deleteTarefa(token: string, id: number): Promise<void> {
  const res = await fetch(`${API_BASE}/tarefa/${id}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao excluir tarefa.');
}

export async function updateTarefaStatus(token: string, id: number, status: StatusEnum): Promise<Tarefa> {
  const res = await fetch(`${API_BASE}/tarefa/${id}/status?status=${status}`, {
    method: 'PATCH',
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao atualizar status.');
  return res.json() as Promise<Tarefa>;
}

export async function moverTarefaColuna(token: string, id: number, colunaId: number): Promise<Tarefa> {
  const res = await fetch(`${API_BASE}/tarefa/${id}/coluna?colunaId=${colunaId}`, {
    method: 'PATCH',
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao mover tarefa.');
  return res.json() as Promise<Tarefa>;
}

export interface TarefaHistorico {
  id: number;
  tarefaId: number;
  tarefaTitulo: string;
  alteradoPor: ResponsavelDto | null;
  dataAlteracao: string;
  campo: string;
  valorAnterior: string | null;
  valorNovo: string | null;
}

export async function fetchTarefaHistorico(token: string, tarefaId: number): Promise<TarefaHistorico[]> {
  const res = await fetch(`${API_BASE}/tarefa/${tarefaId}/historico`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao buscar histórico.');
  return res.json() as Promise<TarefaHistorico[]>;
}

export async function atribuirResponsavel(token: string, id: number, responsavelId: number | null): Promise<Tarefa> {
  const url = responsavelId !== null
    ? `${API_BASE}/tarefa/${id}/responsavel?responsavelId=${responsavelId}`
    : `${API_BASE}/tarefa/${id}/responsavel`;
  const res = await fetch(url, {
    method: 'PATCH',
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao atribuir responsável.');
  return res.json() as Promise<Tarefa>;
}

export interface MembroDto {
  id: number;
  nome: string;
  email: string;
}

export interface ProjetoSettings {
  validarResponsavelMembroProjeto: boolean;
  validarLimiteWip: boolean;
  limiteWip: number;
  validarTransicaoConcluidoParaTodo: boolean;
  validarFechamentoTarefaCriticaPorAdmin: boolean;
}

export interface Projeto {
  id: number;
  nome: string;
  descricao: string;
  membros: MembroDto[];
  settings?: ProjetoSettings;
}

export interface ProjetoRequest {
  nome: string;
  descricao: string;
}

export async function fetchProjetos(token: string): Promise<Projeto[]> {
  const res = await fetch(`${API_BASE}/projeto`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao buscar projetos.');
  const body = await res.json();
  return Array.isArray(body) ? body : body.content ?? [];
}

export async function fetchProjeto(token: string, id: number): Promise<Projeto> {
  const res = await fetch(`${API_BASE}/projeto/${id}`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao buscar projeto.');
  return res.json() as Promise<Projeto>;
}

export async function createProjeto(token: string, data: ProjetoRequest): Promise<Projeto> {
  const res = await fetch(`${API_BASE}/projeto`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
    body: JSON.stringify(data),
  });
  if (!res.ok) await handleApiError(res, 'Erro ao criar projeto.');
  return res.json() as Promise<Projeto>;
}

export async function updateProjeto(token: string, id: number, data: ProjetoRequest): Promise<Projeto> {
  const res = await fetch(`${API_BASE}/projeto/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
    body: JSON.stringify(data),
  });
  if (!res.ok) await handleApiError(res, 'Erro ao atualizar projeto.');
  return res.json() as Promise<Projeto>;
}

export async function updateProjetoSettings(token: string, id: number, data: ProjetoSettings): Promise<void> {
  const res = await fetch(`${API_BASE}/projeto/${id}/settings`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
    body: JSON.stringify(data),
  });
  if (!res.ok) await handleApiError(res, 'Erro ao atualizar configurações do projeto.');
}

export async function deleteProjeto(token: string, id: number): Promise<void> {
  const res = await fetch(`${API_BASE}/projeto/${id}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao excluir projeto.');
}

export async function adicionarMembro(token: string, projetoId: number, usuarioId: number): Promise<Projeto> {
  const res = await fetch(`${API_BASE}/projeto/${projetoId}/membros/${usuarioId}`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao adicionar membro.');
  return res.json() as Promise<Projeto>;
}

export async function removerMembro(token: string, projetoId: number, usuarioId: number): Promise<Projeto> {
  const res = await fetch(`${API_BASE}/projeto/${projetoId}/membros/${usuarioId}`, {
    method: 'DELETE',
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao remover membro.');
  return res.json() as Promise<Projeto>;
}

export interface RelatorioProjetoDto {
  projetoId: number;
  projetoNome: string;
  totalTarefas: number;
  byStatus: Record<string, number>;
  byPriority: Record<string, number>;
  byColuna?: Record<string, number>;
}

export async function fetchRelatorioProjeto(token: string, projetoId: number): Promise<RelatorioProjetoDto> {
  const res = await fetch(`${API_BASE}/tarefa/projeto/${encodeURIComponent(projetoId)}/relatorio`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) await handleApiError(res, 'Erro ao gerar relatório.');
  return res.json() as Promise<RelatorioProjetoDto>;
}
