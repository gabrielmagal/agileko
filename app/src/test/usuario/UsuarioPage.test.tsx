import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import type { ReactNode } from 'react';
import UsuariosPage from '../../pages/usuario/UsuarioPage';
import type { Usuario } from '../../services/api';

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
  Link: ({ to, children, ...rest }: { to: string; children: ReactNode; className?: string }) =>
    <a href={to} {...rest}>{children}</a>,
}));

const mockFetchUsuarios = vi.fn();
const mockCreateUsuario = vi.fn();
const mockUpdateUsuario = vi.fn();
const mockDeleteUsuario = vi.fn();

vi.mock('../../services/api', () => ({
  fetchUsuarios: (...args: unknown[]) => mockFetchUsuarios(...args),
  createUsuario: (...args: unknown[]) => mockCreateUsuario(...args),
  updateUsuario: (...args: unknown[]) => mockUpdateUsuario(...args),
  deleteUsuario: (...args: unknown[]) => mockDeleteUsuario(...args),
}));

const USUARIOS: Usuario[] = [
  { id: 1, nome: 'Alice', email: 'alice@test.com', profile: 'ADMIN' },
  { id: 2, nome: 'Bob', email: 'bob@test.com', profile: 'MEMBER' },
];

describe('UsuariosPage', () => {
  beforeEach(() => {
    mockFetchUsuarios.mockReset().mockResolvedValue({
      content: [...USUARIOS],
      totalPages: 2,
      totalElements: 12,
      number: 0,
      size: 10,
    });
    mockCreateUsuario.mockReset().mockResolvedValue(undefined);
    mockUpdateUsuario.mockReset().mockResolvedValue(undefined);
    mockDeleteUsuario.mockReset().mockResolvedValue(undefined);
    mockLogout.mockReset();
  });

  it('lista usuários ao carregar', async () => {
    render(<UsuariosPage />);
    expect(await screen.findByText('Alice')).toBeInTheDocument();
    expect(screen.getByText('Bob')).toBeInTheDocument();
    expect(screen.getByText('alice@test.com')).toBeInTheDocument();
    expect(mockFetchUsuarios).toHaveBeenCalledWith('fake-token', 0, 10);
  });

  it('exibe mensagem quando não há usuários', async () => {
    mockFetchUsuarios.mockResolvedValueOnce({
      content: [],
      totalPages: 0,
      totalElements: 0,
      number: 0,
      size: 10,
    });
    render(<UsuariosPage />);
    expect(await screen.findByText('Nenhum usuário encontrado.')).toBeInTheDocument();
  });

  it('cria um novo usuário', async () => {
    const user = userEvent.setup();
    render(<UsuariosPage />);

    await screen.findByText('Alice');

    await user.click(screen.getByText('+ Novo Usuário'));
    expect(screen.getByText('Novo Usuário')).toBeInTheDocument();

    await user.type(screen.getByPlaceholderText('Nome completo'), 'Carlos');
    await user.type(screen.getByPlaceholderText('email@exemplo.com'), 'carlos@test.com');
    await user.type(screen.getByPlaceholderText('••••••••'), 'senha456');

    // Update lista after create
    mockFetchUsuarios.mockResolvedValueOnce({
      content: [
        ...USUARIOS,
        { id: 3, nome: 'Carlos', email: 'carlos@test.com', profile: 'MEMBER' },
      ],
      totalPages: 2,
      totalElements: 13,
      number: 0,
      size: 10,
    });

    await user.click(screen.getByRole('button', { name: 'Salvar' }));

    await waitFor(() => {
      expect(mockCreateUsuario).toHaveBeenCalledWith({
        nome: 'Carlos',
        email: 'carlos@test.com',
        senha: 'senha456',
        profile: 'MEMBER',
      });
    });
  });

  it('edita um usuário existente', async () => {
    const user = userEvent.setup();
    render(<UsuariosPage />);

    await screen.findByText('Alice');

    // Clica no botão de editar do primeiro usuário
    const editButtons = screen.getAllByTitle('Editar');
    await user.click(editButtons[0]);

    expect(screen.getByText('Editar Usuário')).toBeInTheDocument();
    expect(screen.getByDisplayValue('Alice')).toBeInTheDocument();
    expect(screen.getByDisplayValue('alice@test.com')).toBeInTheDocument();

    // Limpa e digita novo nome
    const nomeInput = screen.getByDisplayValue('Alice');
    await user.clear(nomeInput);
    await user.type(nomeInput, 'Alice Updated');

    mockFetchUsuarios.mockResolvedValueOnce({
      content: [
        { id: 1, nome: 'Alice Updated', email: 'alice@test.com', profile: 'ADMIN' },
        USUARIOS[1],
      ],
      totalPages: 2,
      totalElements: 12,
      number: 0,
      size: 10,
    });

    await user.click(screen.getByRole('button', { name: 'Salvar' }));

    await waitFor(() => {
      expect(mockUpdateUsuario).toHaveBeenCalledWith('fake-token', 1, {
        nome: 'Alice Updated',
        email: 'alice@test.com',
        profile: 'ADMIN',
      });
    });
  });

  it('exclui um usuário com confirmação', async () => {
    const user = userEvent.setup();
    render(<UsuariosPage />);

    await screen.findByText('Alice');

    // Clica no botão de excluir do primeiro usuário
    const deleteButtons = screen.getAllByTitle('Excluir');
    await user.click(deleteButtons[0]);

    // Confirmação aparece
    expect(screen.getByText('Excluir?')).toBeInTheDocument();

    mockFetchUsuarios.mockResolvedValueOnce({
      content: [USUARIOS[1]],
      totalPages: 1,
      totalElements: 1,
      number: 0,
      size: 10,
    });

    await user.click(screen.getByText('Sim'));

    await waitFor(() => {
      expect(mockDeleteUsuario).toHaveBeenCalledWith('fake-token', 1);
    });
  });

  it('cancela exclusão ao clicar Não', async () => {
    const user = userEvent.setup();
    render(<UsuariosPage />);

    await screen.findByText('Alice');

    const deleteButtons = screen.getAllByTitle('Excluir');
    await user.click(deleteButtons[0]);

    const confirmGroup = screen.getByText('Excluir?').parentElement!;
    await user.click(within(confirmGroup).getByText('Não'));

    expect(mockDeleteUsuario).not.toHaveBeenCalled();
    expect(screen.queryByText('Excluir?')).not.toBeInTheDocument();
  });

  it('exibe erro da API ao criar usuário', async () => {
    mockCreateUsuario.mockRejectedValueOnce(new Error('E-mail já cadastrado.'));
    const user = userEvent.setup();
    render(<UsuariosPage />);

    await screen.findByText('Alice');
    await user.click(screen.getByText('+ Novo Usuário'));

    await user.type(screen.getByPlaceholderText('Nome completo'), 'Dup');
    await user.type(screen.getByPlaceholderText('email@exemplo.com'), 'alice@test.com');
    await user.type(screen.getByPlaceholderText('••••••••'), 'senha');
    await user.click(screen.getByRole('button', { name: 'Salvar' }));

    expect(await screen.findByText('E-mail já cadastrado.')).toBeInTheDocument();
  });

  it('permite alterar itens por página', async () => {
    const user = userEvent.setup();
    render(<UsuariosPage />);

    await screen.findByText('Alice');
    mockFetchUsuarios.mockResolvedValueOnce({
      content: [...USUARIOS],
      totalPages: 1,
      totalElements: 12,
      number: 0,
      size: 20,
    });

    await user.selectOptions(screen.getByLabelText('Itens por página'), '20');

    await waitFor(() => {
      expect(mockFetchUsuarios).toHaveBeenCalledWith('fake-token', 0, 20);
    });
  });
});
