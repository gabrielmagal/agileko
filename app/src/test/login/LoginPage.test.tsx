import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import LoginPage from '../../pages/login/LoginPage';

/* ── Mocks ── */
const mockLogin = vi.fn();
vi.mock('../../context/AuthContext', () => ({
  useAuth: () => ({
    token: null,
    isAuthenticated: false,
    login: mockLogin,
    logout: vi.fn(),
  }),
}));

const mockCreateUsuario = vi.fn();
vi.mock('../../services/api', () => ({
  createUsuario: (...args: unknown[]) => mockCreateUsuario(...args),
}));

describe('LoginPage', () => {
  beforeEach(() => {
    mockLogin.mockReset();
    mockCreateUsuario.mockReset();
  });

  it('renderiza o formulário de login', () => {
    render(<LoginPage />);
    expect(screen.getByText('Bem-vindo')).toBeInTheDocument();
    expect(screen.getByPlaceholderText('seu@email.com')).toBeInTheDocument();
    expect(screen.getByPlaceholderText('••••••••')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Entrar' })).toBeInTheDocument();
  });

  it('realiza login com sucesso', async () => {
    mockLogin.mockResolvedValueOnce(undefined);
    const user = userEvent.setup();
    render(<LoginPage />);

    await user.type(screen.getByPlaceholderText('seu@email.com'), 'test@email.com');
    await user.type(screen.getByPlaceholderText('••••••••'), 'senha123');
    await user.click(screen.getByRole('button', { name: 'Entrar' }));

    await waitFor(() => {
      expect(mockLogin).toHaveBeenCalledWith('test@email.com', 'senha123');
    });
  });

  it('exibe erro ao falhar login', async () => {
    mockLogin.mockRejectedValueOnce(new Error('E-mail ou senha inválidos.'));
    const user = userEvent.setup();
    render(<LoginPage />);

    await user.type(screen.getByPlaceholderText('seu@email.com'), 'bad@email.com');
    await user.type(screen.getByPlaceholderText('••••••••'), 'wrong');
    await user.click(screen.getByRole('button', { name: 'Entrar' }));

    expect(await screen.findByText('E-mail ou senha inválidos.')).toBeInTheDocument();
  });

  it('alterna para modo cadastro', async () => {
    const user = userEvent.setup();
    render(<LoginPage />);

    await user.click(screen.getByText('Criar conta'));
    expect(screen.getByText('Criar Conta')).toBeInTheDocument();
    expect(screen.getByPlaceholderText('Seu nome')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Cadastrar' })).toBeInTheDocument();
  });

  it('realiza cadastro com sucesso', async () => {
    mockCreateUsuario.mockResolvedValueOnce(undefined);
    const user = userEvent.setup();
    render(<LoginPage />);

    await user.click(screen.getByText('Criar conta'));
    await user.type(screen.getByPlaceholderText('Seu nome'), 'João');
    await user.type(screen.getByPlaceholderText('seu@email.com'), 'joao@email.com');
    await user.type(screen.getByPlaceholderText('••••••••'), 'senha123');
    await user.click(screen.getByRole('button', { name: 'Cadastrar' }));

    await waitFor(() => {
      expect(mockCreateUsuario).toHaveBeenCalledWith({
        nome: 'João',
        email: 'joao@email.com',
        senha: 'senha123',
        profile: 'MEMBER',
      });
    });
    expect(await screen.findByText('Conta criada com sucesso! Faça login.')).toBeInTheDocument();
  });

  it('exibe erro ao falhar cadastro', async () => {
    mockCreateUsuario.mockRejectedValueOnce(new Error('E-mail já cadastrado.'));
    const user = userEvent.setup();
    render(<LoginPage />);

    await user.click(screen.getByText('Criar conta'));
    await user.type(screen.getByPlaceholderText('Seu nome'), 'João');
    await user.type(screen.getByPlaceholderText('seu@email.com'), 'dup@email.com');
    await user.type(screen.getByPlaceholderText('••••••••'), 'senha123');
    await user.click(screen.getByRole('button', { name: 'Cadastrar' }));

    expect(await screen.findByText('E-mail já cadastrado.')).toBeInTheDocument();
  });
});
