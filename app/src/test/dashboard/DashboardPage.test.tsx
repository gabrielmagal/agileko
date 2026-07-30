import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import DashboardPage from '../../pages/dashboard/DashboardPage';
import type { Tarefa, Projeto, Usuario, BoardColuna } from '../../services/api';

/* ── Mocks ── */
const mockLogout = vi.fn();
vi.mock('../../context/AuthContext', () => ({
  useAuth: () => ({
    token: 'fake-token',
    isAuthenticated: true,
    login: vi.fn(),
    logout: mockLogout,
  }),
}));

const mockSearchParams = new URLSearchParams();
vi.mock('react-router-dom', () => ({
  Link: ({ to, children, ...rest }: { to: string; children: React.ReactNode; className?: string }) =>
    <a href={to} {...rest}>{children}</a>,
  useSearchParams: () => [mockSearchParams, vi.fn()],
}));

vi.mock('../../pages/relatorio/RelatorioModal', () => ({
  default: ({ onClose }: { onClose: () => void }) => (
    <div data-testid="relatorio-modal"><button onClick={onClose}>Fechar</button></div>
  ),
}));

const mockFetchTarefas = vi.fn();
const mockFetchTarefasFiltro = vi.fn();
const mockCreateTarefa = vi.fn();
const mockUpdateTarefa = vi.fn();
const mockDeleteTarefa = vi.fn();
const mockUpdateTarefaStatus = vi.fn();
const mockMoverTarefaColuna = vi.fn();
const mockAtribuirResponsavel = vi.fn();
const mockFetchTarefaHistorico = vi.fn();
const mockFetchProjetos = vi.fn();
const mockFetchUsuarios = vi.fn();
const mockFetchColunas = vi.fn();
const mockCreateColuna = vi.fn();
const mockUpdateColuna = vi.fn();
const mockDeleteColuna = vi.fn();
const mockReordenarColunas = vi.fn();

vi.mock('../../services/api', () => ({
  fetchTarefas: (...args: unknown[]) => mockFetchTarefas(...args),
  fetchTarefasFiltro: (...args: unknown[]) => mockFetchTarefasFiltro(...args),
  createTarefa: (...args: unknown[]) => mockCreateTarefa(...args),
  updateTarefa: (...args: unknown[]) => mockUpdateTarefa(...args),
  deleteTarefa: (...args: unknown[]) => mockDeleteTarefa(...args),
  updateTarefaStatus: (...args: unknown[]) => mockUpdateTarefaStatus(...args),
  moverTarefaColuna: (...args: unknown[]) => mockMoverTarefaColuna(...args),
  atribuirResponsavel: (...args: unknown[]) => mockAtribuirResponsavel(...args),
  fetchTarefaHistorico: (...args: unknown[]) => mockFetchTarefaHistorico(...args),
  fetchProjetos: (...args: unknown[]) => mockFetchProjetos(...args),
  fetchUsuarios: (...args: unknown[]) => mockFetchUsuarios(...args),
  fetchColunas: (...args: unknown[]) => mockFetchColunas(...args),
  createColuna: (...args: unknown[]) => mockCreateColuna(...args),
  updateColuna: (...args: unknown[]) => mockUpdateColuna(...args),
  deleteColuna: (...args: unknown[]) => mockDeleteColuna(...args),
  reordenarColunas: (...args: unknown[]) => mockReordenarColunas(...args),
}));

const PROJETOS: Projeto[] = [
  { id: 1, nome: 'Projeto Alpha', descricao: '', membros: [] },
];

const USUARIOS: Usuario[] = [
  { id: 1, nome: 'Alice', email: 'alice@test.com', profile: 'ADMIN' },
];

const COLUNAS: BoardColuna[] = [
  { id: 10, nome: 'A Fazer', cor: '#818cf8', categoria: 'TODO', ordem: 0, limiteWip: null, projetoId: null },
  { id: 11, nome: 'Em Progresso', cor: '#fbbf24', categoria: 'IN_PROGRESS', ordem: 1, limiteWip: null, projetoId: null },
  { id: 12, nome: 'Concluído', cor: '#34d399', categoria: 'DONE', ordem: 2, limiteWip: null, projetoId: null },
];

const TAREFAS: Tarefa[] = [
  {
    id: 1, titulo: 'Tarefa TODO', descricao: 'Desc', status: 'TODO', coluna: null, prioridade: 'HIGH',
    dataCriacao: '2026-01-01', dataAtualizacao: '2026-01-01', prazo: null,
    responsavel: { id: 1, nome: 'Alice', email: 'alice@test.com' },
    projeto: { id: 1, nome: 'Projeto Alpha' },
  },
  {
    id: 2, titulo: 'Tarefa Em Progresso', descricao: '', status: 'IN_PROGRESS', coluna: COLUNAS[1], prioridade: 'MEDIUM',
    dataCriacao: '2026-01-01', dataAtualizacao: '2026-01-01', prazo: '2026-12-31T23:59',
    responsavel: null, projeto: null,
  },
  {
    id: 3, titulo: 'Tarefa Concluída', descricao: '', status: 'DONE', coluna: COLUNAS[2], prioridade: 'LOW',
    dataCriacao: '2026-01-01', dataAtualizacao: '2026-01-01', prazo: null,
    responsavel: null, projeto: null,
  },
];

describe('DashboardPage', () => {
  beforeEach(() => {
    mockFetchTarefas.mockReset().mockResolvedValue([...TAREFAS]);
    mockFetchTarefasFiltro.mockReset().mockResolvedValue([]);
    mockFetchProjetos.mockReset().mockResolvedValue([...PROJETOS]);
    mockFetchUsuarios.mockReset().mockResolvedValue({
      content: [...USUARIOS], totalPages: 1, totalElements: 1, number: 0, size: 10,
    });
    mockFetchColunas.mockReset().mockResolvedValue([...COLUNAS]);
    mockCreateTarefa.mockReset();
    mockUpdateTarefa.mockReset();
    mockDeleteTarefa.mockReset();
    mockUpdateTarefaStatus.mockReset();
    mockMoverTarefaColuna.mockReset();
    mockAtribuirResponsavel.mockReset();
    mockFetchTarefaHistorico.mockReset().mockResolvedValue([]);
    mockLogout.mockReset();
  });

  it('renderiza o kanban com tarefas por status', async () => {
    render(<DashboardPage />);

    expect(await screen.findByText('Tarefa TODO')).toBeInTheDocument();
    expect(screen.getByText('Tarefa Em Progresso')).toBeInTheDocument();
    expect(screen.getByText('Tarefa Concluída')).toBeInTheDocument();

    // Verifica colunas
    expect(screen.getByText('A Fazer')).toBeInTheDocument();
    expect(screen.getByText('Em Progresso')).toBeInTheDocument();
    expect(screen.getByText('Concluído')).toBeInTheDocument();
  });

  it('cria uma nova tarefa', async () => {
    const newTarefa: Tarefa = {
      id: 4, titulo: 'Tarefa Nova', descricao: 'Desc nova', status: 'TODO', prioridade: 'MEDIUM',
      dataCriacao: '2026-03-17', dataAtualizacao: '2026-03-17', prazo: null,
      responsavel: null, projeto: null,
    };
    mockCreateTarefa.mockResolvedValueOnce(newTarefa);
    mockFetchTarefas.mockResolvedValueOnce([...TAREFAS]).mockResolvedValueOnce([...TAREFAS, newTarefa]);

    const user = userEvent.setup();
    render(<DashboardPage />);

    await screen.findByText('Tarefa TODO');
    await user.click(screen.getByText('+ Nova Tarefa'));

    expect(screen.getByText('Nova Tarefa')).toBeInTheDocument();

    await user.type(screen.getByPlaceholderText('Título da tarefa'), 'Tarefa Nova');
    await user.type(screen.getByPlaceholderText('Descreva a tarefa…'), 'Desc nova');
    await user.click(screen.getByRole('button', { name: 'Salvar' }));

    await waitFor(() => {
      expect(mockCreateTarefa).toHaveBeenCalledWith('fake-token', expect.objectContaining({
        titulo: 'Tarefa Nova',
        descricao: 'Desc nova',
        status: 'TODO',
      }));
    });
  });

  it('edita uma tarefa ao clicar no card', async () => {
    const updatedTarefa = { ...TAREFAS[0], titulo: 'Tarefa Editada' };
    mockUpdateTarefa.mockResolvedValueOnce(updatedTarefa);
    mockFetchTarefas.mockResolvedValueOnce([...TAREFAS]).mockResolvedValueOnce([updatedTarefa, TAREFAS[1], TAREFAS[2]]);

    const user = userEvent.setup();
    render(<DashboardPage />);

    await screen.findByText('Tarefa TODO');

    // Clica no card para abrir edição
    await user.click(screen.getByText('Tarefa TODO'));

    expect(screen.getByText('Editar Tarefa')).toBeInTheDocument();
    expect(screen.getByDisplayValue('Tarefa TODO')).toBeInTheDocument();

    const tituloInput = screen.getByDisplayValue('Tarefa TODO');
    await user.clear(tituloInput);
    await user.type(tituloInput, 'Tarefa Editada');

    await user.click(screen.getByRole('button', { name: 'Salvar' }));

    await waitFor(() => {
      expect(mockUpdateTarefa).toHaveBeenCalledWith('fake-token', 1, expect.objectContaining({
        titulo: 'Tarefa Editada',
      }));
    });
  });

  it('exclui uma tarefa com confirmação', async () => {
    mockDeleteTarefa.mockResolvedValueOnce(undefined);

    const user = userEvent.setup();
    render(<DashboardPage />);

    await screen.findByText('Tarefa TODO');

    // Clica no botão de excluir do primeiro card
    const deleteButtons = screen.getAllByTitle('Excluir');
    await user.click(deleteButtons[0]);

    // Confirmação aparece
    const confirmGroup = screen.getByText('Sim').closest('span')!;
    await user.click(within(confirmGroup).getByText('Sim'));

    await waitFor(() => {
      expect(mockDeleteTarefa).toHaveBeenCalledWith('fake-token', 1);
    });
  });

  it('move tarefa de status via botão de seta', async () => {
    const moved = { ...TAREFAS[0], status: 'IN_PROGRESS' as const };
    mockUpdateTarefaStatus.mockResolvedValueOnce(moved);

    const user = userEvent.setup();
    render(<DashboardPage />);

    await screen.findByText('Tarefa TODO');

    // Clica na seta "Mover p/ Em Progresso" do card TODO (primeiro botão na ordem do DOM)
    const moveRightBtn = screen.getAllByTitle('Mover p/ Em Progresso')[0];
    await user.click(moveRightBtn);

    // Tarefa 1 pertence ao board do Projeto Alpha e a visão é "todos os projetos",
    // então o movimento é feito pela categoria da coluna de destino
    await waitFor(() => {
      expect(mockUpdateTarefaStatus).toHaveBeenCalledWith('fake-token', 1, 'IN_PROGRESS');
    });
  });

  it('exibe erro ao salvar tarefa', async () => {
    mockCreateTarefa.mockRejectedValueOnce(new Error('Prazo deve ser uma data futura'));
    const user = userEvent.setup();
    render(<DashboardPage />);

    await screen.findByText('Tarefa TODO');
    await user.click(screen.getByText('+ Nova Tarefa'));

    await user.type(screen.getByPlaceholderText('Título da tarefa'), 'Teste');
    await user.click(screen.getByRole('button', { name: 'Salvar' }));

    expect(await screen.findByText('Prazo deve ser uma data futura')).toBeInTheDocument();
  });

  it('cancela modal ao clicar Cancelar', async () => {
    const user = userEvent.setup();
    render(<DashboardPage />);

    await screen.findByText('Tarefa TODO');
    await user.click(screen.getByText('+ Nova Tarefa'));

    expect(screen.getByText('Nova Tarefa')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Cancelar' }));

    expect(screen.queryByText('Nova Tarefa')).not.toBeInTheDocument();
  });
});
