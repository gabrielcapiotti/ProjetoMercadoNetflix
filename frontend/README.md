# Netflix Mercados - Frontend

Frontend da aplicação Netflix Mercados desenvolvido em React + TypeScript com Vite.

## 🚀 Tecnologias

- **React 18** - Biblioteca UI
- **TypeScript** - Tipagem estática
- **Vite** - Build tool e dev server
- **React Router** - Roteamento
- **Axios** - Cliente HTTP
- **Leaflet** - Mapas interativos
- **React Icons** - Ícones

## 📁 Estrutura do Projeto

```
frontend/
├── public/              # Arquivos estáticos
├── src/
│   ├── components/      # Componentes reutilizáveis
│   │   ├── common/      # Componentes comuns (Loading, etc)
│   │   ├── layout/      # Layout (Header, Footer)
│   │   └── mercado/     # Componentes específicos de mercado
│   ├── contexts/        # Contextos React (Auth, etc)
│   ├── pages/           # Páginas da aplicação
│   ├── services/        # Serviços de API
│   ├── types/           # Tipos TypeScript
│   ├── utils/           # Funções utilitárias
│   ├── App.tsx          # Componente principal
│   ├── main.tsx         # Entry point
│   └── index.css        # Estilos globais
├── package.json
├── tsconfig.json
├── vite.config.ts
└── README.md
```

## 🛠️ Instalação

```bash
# Instalar dependências
npm install

# Iniciar servidor de desenvolvimento
npm run dev

# Build para produção
npm run build

# Preview do build
npm run preview
```

## ⚙️ Configuração

Crie um arquivo `.env` na raiz do projeto frontend:

```env
VITE_API_URL=http://localhost:8080/api
```

## 🌐 Rotas

- `/` - Home
- `/login` - Login
- `/register` - Cadastro
- `/mercados` - Lista de mercados
- `/mercados/:id` - Detalhes do mercado
- `/promocoes` - Promoções ativas
- `/favoritos` - Mercados favoritos (requer autenticação)
- `/perfil` - Perfil do usuário (requer autenticação)

## 🔐 Autenticação

A aplicação utiliza JWT (JSON Web Tokens) para autenticação:

- Token de acesso armazenado no localStorage
- Interceptor axios adiciona token automaticamente nas requisições
- Refresh token automático quando o token expira
- Redirecionamento para login quando não autenticado

## 🎨 Componentes Principais

### AuthContext
Gerencia estado de autenticação global:
- Login/Logout
- Registro de usuário
- Verificação de autenticação

### Layout
Estrutura padrão das páginas com Header e Footer

### PrivateRoute
Componente para proteger rotas que requerem autenticação

## 📡 Serviços

### API Client
Cliente axios configurado com:
- Base URL da API
- Interceptors para autenticação
- Tratamento de erros
- Refresh token automático

### Serviços Disponíveis
- `authService` - Autenticação
- `mercadoService` - CRUD de mercados
- `avaliacaoService` - Avaliações
- `favoritoService` - Favoritos
- `promocaoService` - Promoções

## 🗺️ Mapas

Utiliza Leaflet + React Leaflet para:
- Exibir mercados no mapa
- Geolocalização do usuário
- Busca por proximidade
- Marcadores interativos

## 📱 Responsividade

Design totalmente responsivo:
- Mobile-first approach
- Breakpoints: 768px, 1024px
- Componentes adaptáveis

## 🎯 Próximos Passos

- [ ] Adicionar testes unitários
- [ ] Implementar página de mercados com mapa
- [ ] Adicionar filtros avançados
- [ ] Implementar WebSocket para notificações
- [ ] PWA (Progressive Web App)
- [ ] Dark mode

## 📄 Licença

Este projeto está sob a licença MIT.
