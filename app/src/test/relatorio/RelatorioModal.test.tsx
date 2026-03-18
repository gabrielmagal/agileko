import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import RelatorioModal from '../../pages/relatorio/RelatorioModal';
import type { RelatorioProjetoDto } from '../../services/api';

/* ── Mock da API ── */
const mockFetchRelatorioProjeto = vi.fn();
vi.mock('../../services/api', () => ({
  fetchRelatorioProjeto: (...args: unknown[]) => mockFetchRelatorioProjeto(...args),
}));

const RELATORIO: RelatorioProjetoDto = {
  projetoId: 1,
  projetoNome: 'Projeto Alpha',
  totalTarefas: 10,
  byStatus: { TODO: 3, IN_PROGRESS: 4, DONE: 3 },
  byPriority: { LOW: 2, MEDIUM: 5, HIGH: 2, CRITICAL: 1 },
};

describe('RelatorioModal', () => {
  const onClose = vi.fn();

  beforeEach(() => {
    mockFetchRelatorioProjeto.mockReset();
    onClose.mockReset();
  });

  it('exibe loading e depois os dados do relatório', async () => {
    mockFetchRelatorioProjeto.mockResolvedValueOnce(RELATORIO);
    render(<RelatorioModal token="fake-token" projetoId={1} onClose={onClose} />);

    // Loading aparece inicialmente
    expect(screen.getByText('Carregando…')).toBeInTheDocument();

    // Após carregar, exibe os dados
    expect(await screen.findByText('Projeto Alpha')).toBeInTheDocument();
    expect(screen.getByText('10')).toBeInTheDocument();
    expect(screen.getByText('tarefas no total')).toBeInTheDocument();
    expect(screen.queryByText('Carregando…')).not.toBeInTheDocument();
  });

  it('exibe barras de status com valores corretos', async () => {
    mockFetchRelatorioProjeto.mockResolvedValueOnce(RELATORIO);
    render(<RelatorioModal token="fake-token" projetoId={1} onClose={onClose} />);

    await screen.findByText('Projeto Alpha');

    // Labels de status nas barras
    expect(screen.getByText('A Fazer', { selector: '.rel-bar-label' })).toBeInTheDocument();
    expect(screen.getByText('Em Progresso', { selector: '.rel-bar-label' })).toBeInTheDocument();
    expect(screen.getByText('Concluído', { selector: '.rel-bar-label' })).toBeInTheDocument();
    expect(screen.getByText('Por Status')).toBeInTheDocument();

    // Valores (3 aparece 2x: TODO=3, DONE=3)
    const threes = screen.getAllByText('3', { selector: '.rel-bar-value' });
    expect(threes).toHaveLength(2);
    expect(screen.getByText('4', { selector: '.rel-bar-value' })).toBeInTheDocument();
  });

  it('exibe barras de prioridade com valores corretos', async () => {
    mockFetchRelatorioProjeto.mockResolvedValueOnce(RELATORIO);
    render(<RelatorioModal token="fake-token" projetoId={1} onClose={onClose} />);

    await screen.findByText('Projeto Alpha');

    expect(screen.getByText('Por Prioridade')).toBeInTheDocument();
    expect(screen.getByText('Baixa')).toBeInTheDocument();
    expect(screen.getByText('Média')).toBeInTheDocument();
    expect(screen.getByText('Alta')).toBeInTheDocument();
    expect(screen.getByText('Crítica')).toBeInTheDocument();
  });

  it('exibe donut de progresso com porcentagem correta', async () => {
    mockFetchRelatorioProjeto.mockResolvedValueOnce(RELATORIO);
    render(<RelatorioModal token="fake-token" projetoId={1} onClose={onClose} />);

    await screen.findByText('Projeto Alpha');

    // 3 DONE de 10 = 30%
    expect(screen.getByText('30%')).toBeInTheDocument();
    expect(screen.getByText('Progresso')).toBeInTheDocument();
  });

  it('não exibe donut quando totalTarefas é 0', async () => {
    mockFetchRelatorioProjeto.mockResolvedValueOnce({
      ...RELATORIO,
      totalTarefas: 0,
      byStatus: { TODO: 0, IN_PROGRESS: 0, DONE: 0 },
    });
    render(<RelatorioModal token="fake-token" projetoId={1} onClose={onClose} />);

    await screen.findByText('Projeto Alpha');

    expect(screen.queryByText('Progresso')).not.toBeInTheDocument();
  });

  it('exibe mensagem de erro quando API falha', async () => {
    mockFetchRelatorioProjeto.mockRejectedValueOnce(new Error('Erro ao gerar relatório.'));
    render(<RelatorioModal token="fake-token" projetoId={1} onClose={onClose} />);

    expect(await screen.findByText('Erro ao gerar relatório.')).toBeInTheDocument();
    expect(screen.queryByText('Projeto Alpha')).not.toBeInTheDocument();
  });

  it('fecha modal ao clicar no botão ×', async () => {
    mockFetchRelatorioProjeto.mockResolvedValueOnce(RELATORIO);
    const user = userEvent.setup();
    render(<RelatorioModal token="fake-token" projetoId={1} onClose={onClose} />);

    await screen.findByText('Projeto Alpha');
    await user.click(screen.getByText('×'));

    expect(onClose).toHaveBeenCalledTimes(1);
  });

  it('fecha modal ao clicar no overlay', async () => {
    mockFetchRelatorioProjeto.mockResolvedValueOnce(RELATORIO);
    const user = userEvent.setup();
    render(<RelatorioModal token="fake-token" projetoId={1} onClose={onClose} />);

    await screen.findByText('Projeto Alpha');

    // Clica no overlay (elemento com classe rel-overlay)
    const overlay = document.querySelector('.rel-overlay')!;
    await user.click(overlay);

    expect(onClose).toHaveBeenCalled();
  });

  it('não fecha ao clicar dentro do card', async () => {
    mockFetchRelatorioProjeto.mockResolvedValueOnce(RELATORIO);
    const user = userEvent.setup();
    render(<RelatorioModal token="fake-token" projetoId={1} onClose={onClose} />);

    await screen.findByText('Projeto Alpha');
    await user.click(screen.getByText('Projeto Alpha'));

    expect(onClose).not.toHaveBeenCalled();
  });

  it('chama API com token e projetoId corretos', async () => {
    mockFetchRelatorioProjeto.mockResolvedValueOnce(RELATORIO);
    render(<RelatorioModal token="my-token" projetoId={42} onClose={onClose} />);

    await screen.findByText('Projeto Alpha');

    expect(mockFetchRelatorioProjeto).toHaveBeenCalledWith('my-token', 42);
  });
});
