import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import ProjetosPage from '../../pages/projeto/ProjetoPage';
import type { Projeto, Usuario } from '../../services/api';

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

vi.mock('react-router-dom', () => ({
  Link: ({ to, children, ...rest }: { to: string; children: React.ReactNode; className?: string }) =>
    <a href={to} {...rest}>{children}</a>,
}));

vi.mock('../relatorio/RelatorioModal', () => ({
  default: ({ onClose }: { onClose: () => void }) => (
    <div data-testid="relatorio-modal"><button onClick={onClose}>Fechar</button></div>
  ),
}));

const mockFetchProjetos = vi.fn();
const mockFetchUsuarios = vi.fn();
const mockCreateProjeto = vi.fn();
const mockUpdateProjeto = vi.fn();
const mockDeleteProjeto = vi.fn();
const mockAdicionarMembro = vi.fn();
const mockRemoverMembro = vi.fn();

vi.mock('../../services/api', () => ({
  fetchProjetos: (...args: unknown[]) => mockFetchProjetos(...args),
  fetchUsuarios: (...args: unknown[]) => mockFetchUsuarios(...args),
  createProjeto: (...args: unknown[]) => mockCreateProjeto(...args),
  updateProjeto: (...args: unknown[]) => mockUpdateProjeto(...args),
  deleteProjeto: (...args: unknown[]) => mockDeleteProjeto(...args),
  adicionarMembro: (...args: unknown[]) => mockAdicionarMembro(...args),
  removerMembro: (...args: unknown[]) => mockRemoverMembro(...args),
}));

const USUARIOS: Usuario[] = [
  { id: 1, nome: 'Alice', email: 'alice@test.com', profile: 'ADMIN' },
  { id: 2, nome: 'Bob', email: 'bob@test.com', profile: 'MEMBER' },
  { id: 3, nome: 'Carlos', email: 'carlos@test.com', profile: 'MEMBER' },
];

const PROJETOS: Projeto[] = [
  { id: 1, nome: 'Projeto Alpha', descricao: 'Desc alpha', membros: [{ id: 1, nome: 'Alice', email: 'alice@test.com' }] },
  { id: 2, nome: 'Projeto Beta', descricao: 'Desc beta', membros: [] },
];

describe('ProjetosPage', () => {
  beforeEach(() => {
    mockFetchProjetos.mockReset().mockResolvedValue([...PROJETOS]);
    mockFetchUsuarios.mockReset().mockResolvedValue([...USUARIOS]);
    mockCreateProjeto.mockReset().mockResolvedValue({ id: 3, nome: 'Novo', descricao: 'Desc', membros: [] });
    mockUpdateProjeto.mockReset().mockResolvedValue({ ...PROJETOS[0], nome: 'Alpha Updated' });
    mockDeleteProjeto.mockReset().mockResolvedValue(undefined);
    mockAdicionarMembro.mockReset();
    mockRemoverMembro.mockReset();
    mockLogout.mockReset();
  });

  it('lista projetos ao carregar', async () => {
    render(<ProjetosPage />);
    expect(await screen.findByText('Projeto Alpha')).toBeInTheDocument();
    expect(screen.getByText('Projeto Beta')).toBeInTheDocument();
    expect(screen.getByText('Desc alpha')).toBeInTheDocument();
  });

  it('exibe mensagem quando não há projetos', async () => {
    mockFetchProjetos.mockResolvedValueOnce([]);
    render(<ProjetosPage />);
    expect(await screen.findByText('Nenhum projeto encontrado.')).toBeInTheDocument();
  });

  it('cria um novo projeto', async () => {
    const user = userEvent.setup();
    render(<ProjetosPage />);

    await screen.findByText('Projeto Alpha');
    await user.click(screen.getByText('+ Novo Projeto'));

    expect(screen.getByText('Novo Projeto')).toBeInTheDocument();

    await user.type(screen.getByPlaceholderText('Nome do projeto'), 'Projeto Gamma');
    await user.type(screen.getByPlaceholderText('Descreva o projeto…'), 'Nova descrição');

    mockFetchProjetos.mockResolvedValueOnce([
      ...PROJETOS,
      { id: 3, nome: 'Projeto Gamma', descricao: 'Nova descrição', membros: [] },
    ]);

    await user.click(screen.getByRole('button', { name: 'Salvar' }));

    await waitFor(() => {
      expect(mockCreateProjeto).toHaveBeenCalledWith('fake-token', {
        nome: 'Projeto Gamma',
        descricao: 'Nova descrição',
      });
    });
  });

  it('edita um projeto existente', async () => {
    const user = userEvent.setup();
    render(<ProjetosPage />);

    await screen.findByText('Projeto Alpha');

    const editButtons = screen.getAllByTitle('Editar');
    await user.click(editButtons[0]);

    expect(screen.getByText('Editar Projeto')).toBeInTheDocument();
    expect(screen.getByDisplayValue('Projeto Alpha')).toBeInTheDocument();

    const nomeInput = screen.getByDisplayValue('Projeto Alpha');
    await user.clear(nomeInput);
    await user.type(nomeInput, 'Alpha Renomeado');

    mockFetchProjetos.mockResolvedValueOnce([
      { ...PROJETOS[0], nome: 'Alpha Renomeado' },
      PROJETOS[1],
    ]);

    await user.click(screen.getByRole('button', { name: 'Salvar' }));

    await waitFor(() => {
      expect(mockUpdateProjeto).toHaveBeenCalledWith('fake-token', 1, {
        nome: 'Alpha Renomeado',
        descricao: 'Desc alpha',
      });
    });
  });

  it('exclui um projeto com confirmação', async () => {
    const user = userEvent.setup();
    render(<ProjetosPage />);

    await screen.findByText('Projeto Alpha');

    const deleteButtons = screen.getAllByTitle('Excluir');
    await user.click(deleteButtons[0]);

    const confirmGroup = screen.getByText('Sim').closest('span')!;

    mockFetchProjetos.mockResolvedValueOnce([PROJETOS[1]]);

    await user.click(within(confirmGroup).getByText('Sim'));

    await waitFor(() => {
      expect(mockDeleteProjeto).toHaveBeenCalledWith('fake-token', 1);
    });
  });

  it('cancela exclusão ao clicar Não', async () => {
    const user = userEvent.setup();
    render(<ProjetosPage />);

    await screen.findByText('Projeto Alpha');

    const deleteButtons = screen.getAllByTitle('Excluir');
    await user.click(deleteButtons[0]);

    await user.click(screen.getByText('Não'));
    expect(mockDeleteProjeto).not.toHaveBeenCalled();
  });

  it('adiciona membro a um projeto', async () => {
    mockAdicionarMembro.mockResolvedValueOnce({
      ...PROJETOS[0],
      membros: [
        { id: 1, nome: 'Alice', email: 'alice@test.com' },
        { id: 2, nome: 'Bob', email: 'bob@test.com' },
      ],
    });

    const user = userEvent.setup();
    render(<ProjetosPage />);

    await screen.findByText('Projeto Alpha');

    // Abre o painel de membros do primeiro projeto
    const gerenciarButtons = screen.getAllByText('Gerenciar');
    await user.click(gerenciarButtons[0]);

    // Bob deve aparecer como disponível para adicionar
    const addButtons = screen.getAllByTitle('Adicionar');
    await user.click(addButtons[0]);

    await waitFor(() => {
      expect(mockAdicionarMembro).toHaveBeenCalledWith('fake-token', 1, expect.any(Number));
    });
  });

  it('remove membro de um projeto', async () => {
    mockRemoverMembro.mockResolvedValueOnce({
      ...PROJETOS[0],
      membros: [],
    });

    const user = userEvent.setup();
    render(<ProjetosPage />);

    await screen.findByText('Projeto Alpha');

    const gerenciarButtons = screen.getAllByText('Gerenciar');
    await user.click(gerenciarButtons[0]);

    const removeButtons = screen.getAllByTitle('Remover');
    await user.click(removeButtons[0]);

    await waitFor(() => {
      expect(mockRemoverMembro).toHaveBeenCalledWith('fake-token', 1, 1);
    });
  });

  it('exibe erro da API ao criar projeto', async () => {
    mockCreateProjeto.mockRejectedValueOnce(new Error('Nome já existe.'));
    const user = userEvent.setup();
    render(<ProjetosPage />);

    await screen.findByText('Projeto Alpha');
    await user.click(screen.getByText('+ Novo Projeto'));

    await user.type(screen.getByPlaceholderText('Nome do projeto'), 'Dup');
    await user.type(screen.getByPlaceholderText('Descreva o projeto…'), 'Desc');
    await user.click(screen.getByRole('button', { name: 'Salvar' }));

    expect(await screen.findByText('Nome já existe.')).toBeInTheDocument();
  });
});
