import { apiClient } from './api';
import { Avaliacao, CreateAvaliacaoRequest } from '@/types';

export const avaliacaoService = {
  async listarPorMercado(mercadoId: number): Promise<Avaliacao[]> {
    const response = await apiClient.get<Avaliacao[]>(`/avaliacoes/mercado/${mercadoId}`);
    return response.data;
  },

  async criar(data: CreateAvaliacaoRequest): Promise<Avaliacao> {
    const response = await apiClient.post<Avaliacao>('/avaliacoes', data);
    return response.data;
  },

  async atualizar(id: number, data: Partial<CreateAvaliacaoRequest>): Promise<Avaliacao> {
    const response = await apiClient.put<Avaliacao>(`/avaliacoes/${id}`, data);
    return response.data;
  },

  async deletar(id: number): Promise<void> {
    await apiClient.delete(`/avaliacoes/${id}`);
  },

  async minhasAvaliacoes(): Promise<Avaliacao[]> {
    const response = await apiClient.get<Avaliacao[]>('/avaliacoes/minhas');
    return response.data;
  },
};
