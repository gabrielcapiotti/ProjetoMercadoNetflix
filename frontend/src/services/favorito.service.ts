import { apiClient } from './api';
import { Favorito, Mercado } from '@/types';

export const favoritoService = {
  async listar(): Promise<Favorito[]> {
    const response = await apiClient.get<Favorito[]>('/favoritos');
    return response.data;
  },

  async adicionar(mercadoId: number): Promise<Favorito> {
    const response = await apiClient.post<Favorito>('/favoritos', { mercadoId });
    return response.data;
  },

  async remover(mercadoId: number): Promise<void> {
    await apiClient.delete(`/favoritos/mercado/${mercadoId}`);
  },

  async isFavorito(mercadoId: number): Promise<boolean> {
    try {
      const response = await apiClient.get<boolean>(`/favoritos/mercado/${mercadoId}/is-favorito`);
      return response.data;
    } catch {
      return false;
    }
  },
};
