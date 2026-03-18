import { useState, type FormEvent } from 'react';
import { useAuth } from '../../context/AuthContext';
import { createUsuario } from '../../services/api';
import './LoginPage.css';

export default function LoginPage() {
  const { login } = useAuth();
  const [isRegister, setIsRegister] = useState(false);

  const [nome, setNome] = useState('');
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);

  function toggleMode() {
    setIsRegister(v => !v);
    setError('');
    setSuccess('');
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);
    try {
      if (isRegister) {
        await createUsuario({ nome, email, senha, profile: 'MEMBER' });
        setSuccess('Conta criada com sucesso! Faça login.');
        setIsRegister(false);
        setNome('');
        setSenha('');
      } else {
        await login(email, senha);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erro desconhecido.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-wrapper">
      <div className="blob blob-1" />
      <div className="blob blob-2" />
      <div className="blob blob-3" />

      <form className="login-card" onSubmit={handleSubmit}>
        <div className="login-icon">
          {isRegister ? (
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
              <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
              <circle cx="9" cy="7" r="4" />
              <line x1="19" y1="8" x2="19" y2="14" />
              <line x1="22" y1="11" x2="16" y2="11" />
            </svg>
          ) : (
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
              <path d="M9 11V7a3 3 0 0 1 6 0v4" />
              <rect x="5" y="11" width="14" height="10" rx="2" />
              <circle cx="12" cy="16" r="1" />
            </svg>
          )}
        </div>

        <h1 className="login-title">{isRegister ? 'Criar Conta' : 'Bem-vindo'}</h1>
        <p className="login-subtitle">
          {isRegister ? 'Preencha os dados para se cadastrar' : 'Faça login para acessar suas tarefas'}
        </p>

        {error && <div className="login-error" role="alert">{error}</div>}
        {success && <div className="login-success" role="status">{success}</div>}

        {isRegister && (
          <label className="field">
            <span className="field-label">Nome</span>
            <div className="field-input-wrap">
              <svg className="field-icon" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
                <circle cx="12" cy="7" r="4" />
              </svg>
              <input
                type="text"
                required
                placeholder="Seu nome"
                autoComplete="name"
                value={nome}
                onChange={e => setNome(e.target.value)}
              />
            </div>
          </label>
        )}

        <label className="field">
          <span className="field-label">E-mail</span>
          <div className="field-input-wrap">
            <svg className="field-icon" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <rect x="2" y="4" width="20" height="16" rx="2" />
              <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
            </svg>
            <input
              type="email"
              required
              placeholder="seu@email.com"
              autoComplete="email"
              value={email}
              onChange={e => setEmail(e.target.value)}
            />
          </div>
        </label>

        <label className="field">
          <span className="field-label">Senha</span>
          <div className="field-input-wrap">
            <svg className="field-icon" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
              <path d="M7 11V7a5 5 0 0 1 10 0v4" />
            </svg>
            <input
              type={showPassword ? 'text' : 'password'}
              required
              placeholder="••••••••"
              autoComplete={isRegister ? 'new-password' : 'current-password'}
              value={senha}
              onChange={e => setSenha(e.target.value)}
            />
            <button
              type="button"
              className="toggle-pw"
              aria-label={showPassword ? 'Ocultar senha' : 'Mostrar senha'}
              onClick={() => setShowPassword(v => !v)}
            >
              {showPassword ? (
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94" />
                  <path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19" />
                  <line x1="1" y1="1" x2="23" y2="23" />
                </svg>
              ) : (
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                  <circle cx="12" cy="12" r="3" />
                </svg>
              )}
            </button>
          </div>
        </label>

        <button className="login-btn" type="submit" disabled={loading}>
          {loading ? <span className="spinner" /> : isRegister ? 'Cadastrar' : 'Entrar'}
        </button>

        <p className="login-toggle">
          {isRegister ? 'Já tem uma conta?' : 'Não tem conta?'}{' '}
          <button type="button" className="login-toggle-btn" onClick={toggleMode}>
            {isRegister ? 'Fazer login' : 'Criar conta'}
          </button>
        </p>
      </form>
    </div>
  );
}
