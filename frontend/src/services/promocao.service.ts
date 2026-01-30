import { apiClient } from './api';
import { Promocao, CreatePromocaoRequest } from '@/types';

export const promocaoService = {
  async listarAtivas(): Promise<Promocao[]> {
    const response = await apiClient.get<Promocao[]>('/promocoes/ativas');
    return response.data;
  },

  async listarPorMercado(mercadoId: number): Promise<Promocao[]> {
    const response = await apiClient.get<Promocao[]>(`/promocoes/mercado/${mercadoId}`);
    return response.data;
  },

  async buscarPorId(id: number): Promise<Promocao> {
    const response = await apiClient.get<Promocao>(`/promocoes/${id}`);
    return response.data;
  },

  async criar(data: CreatePromocaoRequest): Promise<Promocao> {
    const response = await apiClient.post<Promocao>('/promocoes', data);
    return response.data;
  },

  async atualizar(id: number, data: Partial<CreatePromocaoRequest>): Promise<Promocao> {
    const response = await apiClient.put<Promocao>(`/promocoes/${id}`, data);
    return response.data;
  },

  async deletar(id: number): Promise<void> {
    await apiClient.delete(`/promocoes/${id}`);
  },
};
