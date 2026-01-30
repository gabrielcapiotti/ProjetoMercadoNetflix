// ==================== AUTH TYPES ====================
export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  fullName: string;
  email: string;
  password: string;
  phoneNumber?: string;
  username?: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: User;
}

export interface User {
  id: number;
  fullName: string;
  email: string;
  phoneNumber?: string;
  roles: string[];
  ativo: boolean;
  createdAt: string;
  updatedAt: string;
}

// ==================== MERCADO TYPES ====================
export interface Mercado {
  id: number;
  nome: string;
  endereco: string;
  bairro: string;
  cidade: string;
  estado: string;
  cep: string;
  telefone?: string;
  latitude: number;
  longitude: number;
  descricao?: string;
  categorias: string[];
  ativo: boolean;
  avaliacaoMedia?: number;
  totalAvaliacoes: number;
  distanciaKm?: number;
  horarios?: Horario[];
  createdAt: string;
  updatedAt: string;
}

export interface CreateMercadoRequest {
  nome: string;
  endereco: string;
  bairro: string;
  cidade: string;
  estado: string;
  cep: string;
  telefone?: string;
  latitude: number;
  longitude: number;
  descricao?: string;
  categorias: string[];
}

export interface UpdateMercadoRequest extends CreateMercadoRequest {}

// ==================== HORÁRIO TYPES ====================
export interface Horario {
  id: number;
  mercadoId: number;
  diaSemana: DiaSemana;
  horaAbertura: string;
  horaFechamento: string;
  fechado: boolean;
}

export enum DiaSemana {
  SEGUNDA = 'SEGUNDA',
  TERCA = 'TERCA',
  QUARTA = 'QUARTA',
  QUINTA = 'QUINTA',
  SEXTA = 'SEXTA',
  SABADO = 'SABADO',
  DOMINGO = 'DOMINGO',
}

export interface CreateHorarioRequest {
  mercadoId: number;
  diaSemana: DiaSemana;
  horaAbertura: string;
  horaFechamento: string;
  fechado: boolean;
}

// ==================== AVALIAÇÃO TYPES ====================
export interface Avaliacao {
  id: number;
  mercadoId: number;
  mercadoNome: string;
  userId: number;
  userName: string;
  nota: number;
  comentario?: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateAvaliacaoRequest {
  mercadoId: number;
  nota: number;
  comentario?: string;
}

// ==================== PROMOÇÃO TYPES ====================
export interface Promocao {
  id: number;
  mercadoId: number;
  mercadoNome: string;
  titulo: string;
  descricao: string;
  desconto?: number;
  dataInicio: string;
  dataFim: string;
  ativo: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CreatePromocaoRequest {
  mercadoId: number;
  titulo: string;
  descricao: string;
  desconto?: number;
  dataInicio: string;
  dataFim: string;
}

// ==================== FAVORITO TYPES ====================
export interface Favorito {
  id: number;
  userId: number;
  mercadoId: number;
  mercado: Mercado;
  createdAt: string;
}

// ==================== COMENTÁRIO TYPES ====================
export interface Comentario {
  id: number;
  mercadoId: number;
  userId: number;
  userName: string;
  conteudo: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateComentarioRequest {
  mercadoId: number;
  conteudo: string;
}

// ==================== NOTIFICAÇÃO TYPES ====================
export interface Notificacao {
  id: number;
  userId: number;
  titulo: string;
  mensagem: string;
  tipo: TipoNotificacao;
  lida: boolean;
  createdAt: string;
}

export enum TipoNotificacao {
  PROMOCAO = 'PROMOCAO',
  AVISO = 'AVISO',
  SISTEMA = 'SISTEMA',
}

// ==================== API RESPONSE TYPES ====================
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface PageResponse<T> {
  content: T[];
  pageable: {
    pageNumber: number;
    pageSize: number;
    offset: number;
  };
  totalElements: number;
  totalPages: number;
  last: boolean;
  first: boolean;
  numberOfElements: number;
  size: number;
  number: number;
  empty: boolean;
}

// ==================== FILTERS TYPES ====================
export interface MercadoFilters {
  nome?: string;
  cidade?: string;
  estado?: string;
  categoria?: string;
  latitude?: number;
  longitude?: number;
  raioKm?: number;
  page?: number;
  size?: number;
  sort?: string;
}

// ==================== COORDINATES ====================
export interface Coordinates {
  latitude: number;
  longitude: number;
}
