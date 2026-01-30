import { apiClient } from './api';
import {
  Mercado,
  CreateMercadoRequest,
  UpdateMercadoRequest,
  MercadoFilters,
  PageResponse,
  ApiResponse,
} from '@/types';

export const mercadoService = {
  async listar(filters?: MercadoFilters): Promise<PageResponse<Mercado>> {
    const response = await apiClient.get<PageResponse<Mercado>>('/mercados', {
      params: filters,
    });
    return response.data;
  },

  async buscarPorId(id: number): Promise<Mercado> {
    const response = await apiClient.get<Mercado>(`/mercados/${id}`);
    return response.data;
  },

  async buscarProximos(
    latitude: number,
    longitude: number,
    raioKm: number = 10
  ): Promise<Mercado[]> {
    const response = await apiClient.get<Mercado[]>('/mercados/proximos', {
      params: { latitude, longitude, raioKm },
    });
    return response.data;
  },

  async criar(data: CreateMercadoRequest): Promise<Mercado> {
    const response = await apiClient.post<Mercado>('/mercados', data);
    return response.data;
  },

  async atualizar(id: number, data: UpdateMercadoRequest): Promise<Mercado> {
    const response = await apiClient.put<Mercado>(`/mercados/${id}`, data);
    return response.data;
  },

  async deletar(id: number): Promise<ApiResponse<void>> {
    const response = await apiClient.delete<ApiResponse<void>>(`/mercados/${id}`);
    return response.data;
  },

  async buscarPorCategoria(categoria: string): Promise<Mercado[]> {
    const response = await apiClient.get<Mercado[]>('/mercados/categoria', {
      params: { categoria },
    });
    return response.data;
  },

  async buscarPorCidade(cidade: string, estado: string): Promise<Mercado[]> {
    const response = await apiClient.get<Mercado[]>('/mercados/cidade', {
      params: { cidade, estado },
    });
    return response.data;
  },
};
