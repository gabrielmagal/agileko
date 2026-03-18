import { useEffect, useState } from 'react';
import { fetchRelatorioProjeto, type RelatorioProjetoDto } from '../../services/api';

export function useRelatorioData(token: string, projetoId: number) {
  const [data, setData] = useState<RelatorioProjetoDto | null>(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchRelatorioProjeto(token, projetoId)
      .then(setData)
      .catch(err => setError(err instanceof Error ? err.message : 'Erro ao carregar relatório.'))
      .finally(() => setLoading(false));
  }, [token, projetoId]);

  return { data, error, loading };
}
