# 🏗️ Arquitetura Frontend - Netflix Mercados

## 📋 Resumo

Arquitetura frontend completa em **React + TypeScript** integrada com o backend Spring Boot.

## 🎯 Estrutura Criada

### 📦 Configuração Base
```
frontend/
├── package.json          ✅ Dependências configuradas
├── tsconfig.json         ✅ TypeScript configurado
├── vite.config.ts        ✅ Vite + proxy API
├── index.html            ✅ HTML base
└── .gitignore            ✅ Ignorar node_modules
```

### 🔧 Tipos TypeScript (`src/types/`)
- ✅ User, Auth (login, register, tokens)
- ✅ Mercado (CRUD completo)
- ✅ Horario, DiasSemana
- ✅ Avaliacao, Comentario
- ✅ Promocao, Favorito
- ✅ Notificacao
- ✅ ApiResponse, PageResponse
- ✅ Filtros e Coordenadas

### 🌐 Serviços API (`src/services/`)
- ✅ **api.ts** - Cliente Axios com interceptors JWT
- ✅ **auth.service.ts** - Login, registro, logout, refresh token
- ✅ **mercado.service.ts** - CRUD, busca por proximidade
- ✅ **avaliacao.service.ts** - Avaliar mercados
- ✅ **favorito.service.ts** - Favoritar mercados
- ✅ **promocao.service.ts** - Listar promoções

### 🎨 Componentes (`src/components/`)

#### Common
- ✅ **PrivateRoute** - Proteção de rotas autenticadas
- ✅ **Loading** - Componente de carregamento

#### Layout
- ✅ **Header** - Navegação principal com menu
- ✅ **Layout** - Estrutura padrão (Header + Content + Footer)

### 📱 Páginas (`src/pages/`)
- ✅ **Home** - Landing page com destaques
- ✅ **Login** - Autenticação de usuários
- ✅ **Register** - Cadastro de novos usuários

### 🔐 Contextos (`src/contexts/`)
- ✅ **AuthContext** - Gerenciamento global de autenticação
  - Estado do usuário
  - Login/Logout/Registro
  - Verificação de autenticação

### 🛠️ Utilitários (`src/utils/`)
- ✅ Formatação (CEP, telefone, distância, datas)
- ✅ Cálculo de distância geográfica
- ✅ Listas (estados, categorias)
- ✅ Tratamento de erros

### 🎨 Estilos
- ✅ Design moderno com gradientes
- ✅ Totalmente responsivo
- ✅ Cores do tema: #667eea (roxo) e #764ba2
- ✅ Animações suaves
- ✅ Mobile-first

## 🚀 Funcionalidades Implementadas

### ✅ Autenticação JWT
- Login com email/senha
- Registro de novos usuários
- Refresh token automático
- Logout seguro
- Persistência em localStorage

### ✅ Proteção de Rotas
- Redirecionamento para login quando não autenticado
- PrivateRoute para rotas protegidas
- Estado de loading durante verificação

### ✅ Integração com Backend
- Proxy configurado (Vite)
- Interceptors para adicionar JWT
- Tratamento de erros 401
- Refresh automático de tokens

### ✅ UI/UX Profissional
- Header com navegação
- Footer institucional
- Loading states
- Mensagens de erro
- Design responsivo

## 📊 Fluxo de Dados

```
Componente
    ↓
Context (Auth, etc)
    ↓
Service (API)
    ↓
Axios Client (Interceptors)
    ↓
Backend API (Spring Boot)
```

## 🔄 Ciclo de Autenticação

```
1. Usuário faz login
2. Backend retorna JWT + Refresh Token
3. Tokens salvos no localStorage
4. Interceptor adiciona JWT em todas requisições
5. Se 401: tenta refresh token
6. Se refresh OK: retenta requisição original
7. Se refresh falha: redireciona para login
```

## 🗺️ Rotas Configuradas

| Rota | Componente | Proteção | Descrição |
|------|-----------|----------|-----------|
| `/` | Home | Pública | Landing page |
| `/login` | Login | Pública | Autenticação |
| `/register` | Register | Pública | Cadastro |
| `/mercados` | - | Pública | Lista mercados |
| `/mercados/:id` | - | Pública | Detalhes |
| `/favoritos` | - | Privada | Favoritos |
| `/perfil` | - | Privada | Perfil |
| `/promocoes` | - | Pública | Promoções |

## 🎯 Próximas Implementações

### Páginas Pendentes
- [ ] MercadosPage (lista + mapa + filtros)
- [ ] MercadoDetailPage (detalhes completos)
- [ ] PromocoesPage (todas promoções)
- [ ] FavoritosPage (mercados favoritos)
- [ ] PerfilPage (editar perfil)

### Componentes Pendentes
- [ ] MercadoCard (card reutilizável)
- [ ] MapView (mapa com Leaflet)
- [ ] AvaliacaoList (lista de avaliações)
- [ ] AvaliacaoForm (criar avaliação)
- [ ] PromocaoCard (card de promoção)
- [ ] FiltrosMercado (sidebar filtros)

### Features Avançadas
- [ ] Geolocalização do navegador
- [ ] Busca em tempo real
- [ ] Infinite scroll
- [ ] Cache de dados
- [ ] WebSocket (notificações)
- [ ] PWA (offline support)
- [ ] Dark mode
- [ ] Testes unitários

## 🛠️ Como Usar

### 1. Instalar dependências
```bash
cd frontend
npm install
```

### 2. Configurar ambiente
```bash
cp .env.example .env
```

### 3. Rodar desenvolvimento
```bash
npm run dev
```

### 4. Build produção
```bash
npm run build
```

## 📦 Dependências Principais

```json
{
  "react": "^18.2.0",
  "react-router-dom": "^6.22.0",
  "axios": "^1.6.5",
  "leaflet": "^1.9.4",
  "react-leaflet": "^4.2.1",
  "react-icons": "^5.0.1",
  "typescript": "^5.3.3",
  "vite": "^5.1.0"
}
```

## 🎨 Padrão de Cores

- **Primary**: #667eea (Roxo)
- **Secondary**: #764ba2 (Roxo escuro)
- **Background**: #f5f5f5 (Cinza claro)
- **Text**: #2d3748 (Cinza escuro)
- **Success**: #10b981 (Verde)
- **Error**: #ef4444 (Vermelho)
- **Warning**: #f59e0b (Amarelo)

## 📱 Responsividade

- **Mobile**: < 768px
- **Tablet**: 768px - 1024px
- **Desktop**: > 1024px

## ✨ Destaques da Arquitetura

1. **Type Safety**: 100% TypeScript
2. **Modular**: Componentes reutilizáveis
3. **Escalável**: Estrutura organizada
4. **Performance**: Vite (HMR rápido)
5. **Segurança**: JWT + Refresh Token
6. **DX**: Path aliases configurados
7. **Clean Code**: Separação de responsabilidades

---

**Status**: ✅ Arquitetura base completa e pronta para desenvolvimento!
