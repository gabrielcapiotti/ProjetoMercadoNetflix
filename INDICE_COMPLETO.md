# 📚 ÍNDICE COMPLETO DE DOCUMENTAÇÃO - Netflix Mercados

**Versão:** 1.0  
**Data:** 30/01/2026

---

## 🎯 Qual documento devo ler?

Escolha baseado no seu perfil:

### 👨‍💼 **Gerente de Projeto / Product Owner**
- [README.md](README.md) - Visão geral do projeto
- [QUICK_START.md](QUICK_START.md) - Como começar rapidamente

### 👨‍💻 **Desenvolvedor Frontend/Mobile**
1. **[GUIA_PRATICO_USO_API.md](GUIA_PRATICO_USO_API.md)** ⭐ LEIA PRIMEIRO
   - Como chamar cada endpoint
   - Exemplos com curl e código
   - Tratamento de erros
   - Padrões de resposta

2. [FUNCIONALIDADES_COMPLETAS.md](FUNCIONALIDADES_COMPLETAS.md)
   - Entender cada funcionalidade
   - Fluxos de negócio
   - Validações esperadas

### 👨‍💼 **Desenvolvedor Backend/Java**
1. **[GUIA_TECNICO_ARQUITETURA.md](GUIA_TECNICO_ARQUITETURA.md)** ⭐ LEIA PRIMEIRO
   - Arquitetura em camadas
   - Padrões de design
   - Fluxo de dados completo
   - Como adicionar novos endpoints

2. [FUNCIONALIDADES_COMPLETAS.md](FUNCIONALIDADES_COMPLETAS.md)
   - Entender cada serviço
   - Modelos de dados (Entities)
   - Validações de negócio

3. [GUIA_SETUP_CONFIGURACAO.md](GUIA_SETUP_CONFIGURACAO.md)
   - Setup local
   - Configuração de variáveis
   - Troubleshooting

### 🚀 **DevOps / Infraestrutura**
1. **[GUIA_SETUP_CONFIGURACAO.md](GUIA_SETUP_CONFIGURACAO.md)** ⭐ LEIA PRIMEIRO
   - Setup de servidor
   - Docker e Docker Compose
   - CI/CD com GitHub Actions
   - Monitoramento

2. [README.md](README.md)
   - Requisitos do sistema
   - Dependências

### 🔍 **QA / Tester**
1. [GUIA_PRATICO_USO_API.md](GUIA_PRATICO_USO_API.md)
   - Endpoints para testar
   - Casos de uso
   - Validações

2. [FUNCIONALIDADES_COMPLETAS.md](FUNCIONALIDADES_COMPLETAS.md)
   - Fluxos de negócio
   - Erros esperados
   - Regras de validação

---

## 📖 Todos os Documentos

### Documentação de Funcionalidades

| Documento | Descrição | Públicoalvo |
|-----------|-----------|-----------|
| [**FUNCIONALIDADES_COMPLETAS.md**](FUNCIONALIDADES_COMPLETAS.md) | Documentação completa de cada funcionalidade com exemplos detalhados | Todos |
| [GUIA_PRATICO_USO_API.md](GUIA_PRATICO_USO_API.md) | Guia step-by-step para usar a API com exemplos práticos | Devs Frontend/Mobile/3ª parte |
| [GUIA_TECNICO_ARQUITETURA.md](GUIA_TECNICO_ARQUITETURA.md) | Arquitetura interna, padrões de design e fluxo de dados | Devs Backend |

### Documentação de Setup e Deploy

| Documento | Descrição | Públicoalvo |
|-----------|-----------|-----------|
| [GUIA_SETUP_CONFIGURACAO.md](GUIA_SETUP_CONFIGURACAO.md) | Setup local, Docker, CI/CD, produção | DevOps, Devs Backend |
| [README.md](README.md) | Visão geral do projeto e requisitos | Todos |
| [QUICK_START.md](QUICK_START.md) | Como começar em 5 minutos | Iniciantes |

### Documentação de Endpoints

| Documento | Descrição | Endpoints |
|-----------|-----------|-----------|
| [API_ENDPOINTS_MAP.md](API_ENDPOINTS_MAP.md) | Mapa de todos os endpoints | Todos |
| [AUTENTICACAO_ENDPOINTS.md](AUTENTICACAO_ENDPOINTS.md) | Autenticação | /auth/* |
| [MERCADO_ENDPOINTS.md](MERCADO_ENDPOINTS.md) | Mercados | /api/mercados/* |
| [AVALIACAO_ENDPOINTS.md](AVALIACAO_ENDPOINTS.md) | Avaliações | /api/avaliacoes/* |
| [COMENTARIO_ENDPOINTS.md](COMENTARIO_ENDPOINTS.md) | Comentários | /api/comentarios/* |
| [FAVORITO_ENDPOINTS.md](FAVORITO_ENDPOINTS.md) | Favoritos | /api/favoritos/* |
| [PROMOCAO_ENDPOINTS.md](PROMOCAO_ENDPOINTS.md) | Promoções | /api/promocoes/* |
| [HORARIO_ENDPOINTS.md](HORARIO_ENDPOINTS.md) | Horários | /api/horarios/* |
| [NOTIFICACAO_ENDPOINTS.md](NOTIFICACAO_ENDPOINTS.md) | Notificações | /api/notificacoes/* |

### Documentação de Fases

| Documento | Status | Escopo |
|-----------|--------|--------|
| [FASE_2.1_RESUMO.md](FASE_2.1_RESUMO.md) | ✅ Completa | Estrutura base + Auth |
| [FASE_2.2_RESUMO.md](FASE_2.2_RESUMO.md) | ✅ Completa | Mercados |
| [FASE_2.3_RESUMO.md](FASE_2.3_RESUMO.md) | ✅ Completa | Avaliações + Comentários |
| [FASE_2.4_RESUMO.md](FASE_2.4_RESUMO.md) | ✅ Completa | Favoritos |
| [FASE_2.5_RESUMO.md](FASE_2.5_RESUMO.md) | ✅ Completa | Notificações |
| [FASE_2.6_RESUMO.md](FASE_2.6_RESUMO.md) | ✅ Completa | Promoções |
| [FASE_2.7_RESUMO.md](FASE_2.7_RESUMO.md) | ✅ Completa | Horários |

### Documentação de Desenvolvimento

| Documento | Descrição |
|-----------|-----------|
| [DEVELOPMENT_SUMMARY.md](DEVELOPMENT_SUMMARY.md) | Resumo do que foi desenvolvido |
| [DEVELOPMENT_CHECKLIST.md](DEVELOPMENT_CHECKLIST.md) | Checklist de desenvolvimento |
| [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md) | Estrutura de pastas do projeto |
| [ROADMAP_FASES_3_A_6.md](ROADMAP_FASES_3_A_6.md) | Próximas fases (3-6) |

---

## 🎓 Guias Temáticos

### Começar do Zero

Se você nunca trabalhou com o projeto:

1. Leia [README.md](README.md) - Entenda o escopo geral
2. Leia [QUICK_START.md](QUICK_START.md) - Setup rápido
3. **Se for Frontend:** Leia [GUIA_PRATICO_USO_API.md](GUIA_PRATICO_USO_API.md)
4. **Se for Backend:** Leia [GUIA_TECNICO_ARQUITETURA.md](GUIA_TECNICO_ARQUITETURA.md)

### Implementar Nova Funcionalidade

1. Entenda a funcionalidade em [FUNCIONALIDADES_COMPLETAS.md](FUNCIONALIDADES_COMPLETAS.md)
2. **Backend:** Siga padrão em [GUIA_TECNICO_ARQUITETURA.md](GUIA_TECNICO_ARQUITETURA.md)
3. **Frontend:** Use exemplos em [GUIA_PRATICO_USO_API.md](GUIA_PRATICO_USO_API.md)
4. Teste com exemplos de curl no mesmo documento

### Deploy em Produção

1. Siga [GUIA_SETUP_CONFIGURACAO.md](GUIA_SETUP_CONFIGURACAO.md) - Seção "Configuração em Produção"
2. Configure Docker em "Docker e Docker Compose"
3. Configure CI/CD em "CI/CD com GitHub Actions"
4. Teste em staging antes de produção

### Troubleshooting

Procure em [GUIA_SETUP_CONFIGURACAO.md](GUIA_SETUP_CONFIGURACAO.md) - Seção "Troubleshooting"

---

## 📊 Estrutura de Arquivos

```
ProjetoMercadoNetflix/
├── 📚 DOCUMENTAÇÃO
│   ├── README.md                          ← Leia primeiro
│   ├── QUICK_START.md                     ← Setup rápido
│   ├── FUNCIONALIDADES_COMPLETAS.md       ⭐ Guia definitivo de funcionalidades
│   ├── GUIA_PRATICO_USO_API.md           ⭐ Como usar a API
│   ├── GUIA_TECNICO_ARQUITETURA.md       ⭐ Arquitetura interna
│   ├── GUIA_SETUP_CONFIGURACAO.md        ⭐ Setup e deploy
│   ├── API_ENDPOINTS_MAP.md
│   ├── AUTENTICACAO_ENDPOINTS.md
│   ├── MERCADO_ENDPOINTS.md
│   ├── [outros _ENDPOINTS.md]
│   ├── FASE_2.X_RESUMO.md
│   ├── PROJECT_STRUCTURE.md
│   └── DEVELOPMENT_*.md
│
├── 🔧 CONFIGURAÇÃO
│   ├── pom.xml                            ← Dependências Maven
│   ├── Dockerfile                         ← Imagem Docker
│   ├── docker-compose.yml                 ← Orquestração
│   ├── .gitignore
│   └── .github/
│       └── workflows/
│           └── deploy.yml                 ← CI/CD
│
├── 📝 CÓDIGO
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   │   └── com/projetonetflixmercados/
│       │   │       ├── controller/        ← Controllers REST
│       │   │       ├── service/           ← Lógica de negócio
│       │   │       ├── repository/        ← Acesso a dados
│       │   │       ├── entity/            ← Modelos JPA
│       │   │       ├── dto/               ← Data Transfer Objects
│       │   │       ├── validator/         ← Validações
│       │   │       ├── converter/         ← Conversões Entity ↔ DTO
│       │   │       ├── exception/         ← Exceções customizadas
│       │   │       ├── security/          ← JWT, UserPrincipal
│       │   │       ├── config/            ← Configurações Spring
│       │   │       └── websocket/         ← WebSocket (se houver)
│       │   └── resources/
│       │       ├── application.properties ← Configuração
│       │       └── db/migration/          ← Scripts SQL
│       └── test/                          ← Testes
│
└── 🎨 FRONTEND (se separado)
    └── frontend/
        ├── src/
        │   ├── pages/                     ← Componentes de página
        │   ├── components/                ← Componentes reutilizáveis
        │   ├── services/                  ← Chamadas à API
        │   ├── hooks/                     ← React hooks
        │   ├── context/                   ← Context API
        │   ├── types/                     ← TypeScript interfaces
        │   └── styles/                    ← Estilos CSS/Tailwind
        └── package.json
```

---

## 🔗 Links Rápidos

### Swagger UI
- Local: http://localhost:8080/api/swagger-ui.html
- Documentação interativa de todos os endpoints

### H2 Console (Desenvolvimento)
- Local: http://localhost:8080/api/h2-console
- Gerenciador visual do banco H2

### Frontend
- Local: http://localhost:3000 ou http://localhost:3002

### Repositório GitHub
- https://github.com/gabrielcapiotti/ProjetoMercadoNetflix

---

## 🤝 Contribuindo

Se você vai contribuir com código:

1. **Crie uma branch:** `git checkout -b feature/sua-funcionalidade`
2. **Siga os padrões:** Leia [GUIA_TECNICO_ARQUITETURA.md](GUIA_TECNICO_ARQUITETURA.md)
3. **Documente:** Atualize [FUNCIONALIDADES_COMPLETAS.md](FUNCIONALIDADES_COMPLETAS.md)
4. **Teste:** Crie testes em `src/test/java`
5. **Commit:** `git commit -m "feat: descrição da funcionalidade"`
6. **Push:** `git push origin feature/sua-funcionalidade`
7. **Pull Request:** Crie PR para main

---

## 📞 Suporte

### Temos Dúvidas Sobre:

**Funcionalidades?**
→ Veja [FUNCIONALIDADES_COMPLETAS.md](FUNCIONALIDADES_COMPLETAS.md)

**Como usar a API?**
→ Veja [GUIA_PRATICO_USO_API.md](GUIA_PRATICO_USO_API.md)

**Arquitetura e código?**
→ Veja [GUIA_TECNICO_ARQUITETURA.md](GUIA_TECNICO_ARQUITETURA.md)

**Setup e deploy?**
→ Veja [GUIA_SETUP_CONFIGURACAO.md](GUIA_SETUP_CONFIGURACAO.md)

**Problema específico?**
→ Veja seção Troubleshooting em [GUIA_SETUP_CONFIGURACAO.md](GUIA_SETUP_CONFIGURACAO.md)

---

## ✅ Checklist de Leitura

Marque conforme você lê:

### Backend Developer
- [ ] README.md
- [ ] GUIA_TECNICO_ARQUITETURA.md
- [ ] FUNCIONALIDADES_COMPLETAS.md
- [ ] GUIA_SETUP_CONFIGURACAO.md
- [ ] (Opcional) Documentos de endpoints específicos

### Frontend Developer
- [ ] README.md
- [ ] GUIA_PRATICO_USO_API.md
- [ ] FUNCIONALIDADES_COMPLETAS.md
- [ ] (Opcional) GUIA_TECNICO_ARQUITETURA.md

### DevOps
- [ ] README.md
- [ ] GUIA_SETUP_CONFIGURACAO.md
- [ ] Docker e Docker Compose
- [ ] CI/CD com GitHub Actions

### QA/Tester
- [ ] README.md
- [ ] FUNCIONALIDADES_COMPLETAS.md
- [ ] GUIA_PRATICO_USO_API.md
- [ ] DEVELOPMENT_CHECKLIST.md

---

## 📝 Última Atualização

- **Data:** 30/01/2026
- **Versão:** 1.0
- **Documentações adicionadas:** 4 novos guias completos
- **Total de páginas:** 50+

---

**Obrigado por usar Netflix Mercados! 🎉**
