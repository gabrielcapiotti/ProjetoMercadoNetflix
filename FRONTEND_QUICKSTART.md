# 🚀 Guia Rápido - Frontend Netflix Mercados

## Instalação e Execução

### 1. Instalar dependências
```bash
cd frontend
npm install
```

### 2. Configurar variáveis de ambiente
```bash
cp .env.example .env
```

### 3. Iniciar servidor de desenvolvimento
```bash
npm run dev
```

O frontend estará rodando em: **http://localhost:3000**

## Scripts Disponíveis

- `npm run dev` - Inicia servidor de desenvolvimento
- `npm run build` - Build para produção
- `npm run preview` - Preview do build de produção
- `npm run lint` - Executa linter

## Estrutura Criada

✅ **Configuração**
- package.json com todas as dependências
- TypeScript configurado (tsconfig.json)
- Vite configurado com proxy para API
- ESLint para qualidade de código

✅ **Tipos TypeScript**
- Interfaces para todas as entidades
- Tipos para requisições e respostas
- Enums para valores fixos

✅ **Serviços**
- API Client com interceptors
- AuthService (login, registro, logout)
- MercadoService (CRUD completo)
- AvaliacaoService
- FavoritoService
- PromocaoService

✅ **Contextos**
- AuthContext para gerenciar autenticação global
- Estado de usuário logado
- Funções de login/logout/registro

✅ **Componentes**
- PrivateRoute (proteção de rotas)
- Loading (componente de carregamento)
- Header (navegação principal)
- Layout (estrutura padrão)

✅ **Páginas**
- Home (página inicial)
- Login (autenticação)
- Register (cadastro)

✅ **Utilitários**
- Formatação de dados (CEP, telefone, distância)
- Cálculo de distância geográfica
- Helpers para erros e validações

## Próximos Passos

### Páginas a Criar:
1. **MercadosPage** - Lista com mapa e filtros
2. **MercadoDetailPage** - Detalhes, avaliações, horários
3. **PromocoesPage** - Lista de promoções
4. **FavoritosPage** - Mercados favoritos do usuário
5. **PerfilPage** - Perfil e configurações

### Componentes Adicionais:
- MercadoCard (card de mercado)
- MapView (visualização de mapa)
- AvaliacaoForm (formulário de avaliação)
- FiltrosMercado (filtros de busca)

### Funcionalidades:
- [ ] Geolocalização do usuário
- [ ] Busca por proximidade
- [ ] Favoritar mercados
- [ ] Avaliar mercados
- [ ] Ver promoções
- [ ] WebSocket para notificações

## Arquitetura

```
Frontend (React + TypeScript)
    ↓
API Client (Axios + Interceptors)
    ↓
Backend API (Spring Boot)
    ↓
Banco de Dados (H2/PostgreSQL)
```

## Features Implementadas

✅ Sistema de autenticação JWT
✅ Refresh token automático
✅ Proteção de rotas
✅ Design responsivo
✅ Integração completa com backend
✅ Tipagem TypeScript em toda aplicação
✅ Estilos modernos e profissionais
✅ Estrutura escalável e organizada

## Tecnologias

- React 18 + TypeScript
- Vite (build ultra-rápido)
- React Router v6
- Axios
- Leaflet (mapas)
- React Icons
- CSS Modules

---

🎯 **Pronto para desenvolvimento!** Execute `npm run dev` e comece a codar!
