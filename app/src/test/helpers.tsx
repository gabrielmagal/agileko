import { vi } from 'vitest';
import type { ReactNode } from 'react';

/* ── Mock do AuthContext ── */
export const mockLogin = vi.fn();
export const mockLogout = vi.fn();

export function createAuthContextValue(overrides?: { token?: string | null; isAuthenticated?: boolean }) {
  return {
    token: overrides?.token ?? 'fake-token',
    isAuthenticated: overrides?.isAuthenticated ?? true,
    login: mockLogin,
    logout: mockLogout,
  };
}

/* ── Mock do react-router-dom ── */
export const mockNavigate = vi.fn();
export const mockSearchParams = new URLSearchParams();

export function mockReactRouter() {
  vi.mock('react-router-dom', async () => {
    const actual = await vi.importActual<typeof import('react-router-dom')>('react-router-dom');
    return {
      ...actual,
      useNavigate: () => mockNavigate,
      useSearchParams: () => [mockSearchParams, vi.fn()],
      Link: ({ to, children, ...rest }: { to: string; children: ReactNode; [k: string]: unknown }) => {
        const { className, ...safeRest } = rest as { className?: string; [k: string]: unknown };
        return <a href={to} className={className as string} {...safeRest}>{children}</a>;
      },
    };
  });
}

/* ── Helper para resetar mocks ── */
export function resetAllMocks() {
  mockLogin.mockReset();
  mockLogout.mockReset();
  mockNavigate.mockReset();
}
