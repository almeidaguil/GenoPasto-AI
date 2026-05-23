# GenoPasto AI

Projeto para o Hackathon Expoagro Crateús 2026 focado em gestão de dados genéticos e inteligência artificial para inseminação artificial de bovinos, ovinos e caprinos.

## Stack Tecnológica

- Backend: Java Spring Boot
- AI Service: Python FastAPI
- Frontend: React
- Banco de dados: PostgreSQL (sugerido)
- Infraestrutura local: Docker Compose opcional para serviços integrados

## Arquitetura Macro do Sistema

O sistema é composto por três módulos principais:

1. **Backend** (`backend`)
   - API RESTful em Java Spring Boot
   - Gerencia autenticação, autorização, persistência de dados e orquestração de fluxos de negócios
   - Conecta-se ao banco de dados e ao serviço de IA

2. **AI Service** (`ai-service`)
   - Serviço em Python FastAPI
   - Processa modelos de inferência de genética e recomendações de inseminação
   - Expõe endpoints específicos para inferência e análise de dados genéticos

3. **Frontend** (`frontend`)
   - Aplicação em React
   - Interface de gestão de rebanho, visualização de resultados e controle operacional
   - Consome APIs do backend para apresentar dados e acionar processos

### Fluxo de Dados

- O frontend envia requisições ao backend.
- O backend valida, processa e persiste dados no banco.
- Quando necessário, o backend chama o AI Service para avaliações genéticas e recomendações.
- Os resultados retornam ao frontend para análise e acompanhamento.

## Como Rodar Localmente

### Backend (Java Spring Boot)

1. Acesse o diretório do backend:
   ```bash
   cd backend
   ```
2. Configure as variáveis de ambiente ou o arquivo `application.yml` com a conexão do banco de dados.
3. Execute o projeto com Maven ou Gradle:
   ```bash
   ./mvnw spring-boot:run
   ```
   ou
   ```bash
   ./gradlew bootRun
   ```
4. Acesse a API em `http://localhost:8080`.

### AI Service (Python FastAPI)

1. Acesse o diretório do serviço de IA:
   ```bash
   cd ai-service
   ```
2. Crie e ative um ambiente virtual Python:
   ```bash
   python -m venv venv
   .\\venv\\Scripts\\activate
   ```
3. Instale dependências:
   ```bash
   pip install -r requirements.txt
   ```
4. Inicie o serviço:
   ```bash
   uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
   ```
5. Acesse a API em `http://localhost:8000`.

### Frontend (React)

1. Acesse o diretório do frontend:
   ```bash
   cd frontend
   ```
2. Instale dependências:
   ```bash
   npm install
   ```
3. Inicie a aplicação:
   ```bash
   npm start
   ```
4. Acesse a aplicação em `http://localhost:3000`.

## Compliance

### LGPD

O projeto busca cumprir os princípios da Lei Geral de Proteção de Dados (LGPD):

- coleta apenas dos dados necessários para o propósito do serviço;
- transparência no uso e tratamento de dados de bovinos, ovinos e caprinos;
- segurança das informações com controle de acesso e conexões seguras;
- retenção mínima de dados de acordo com requisitos operacionais e regulatórios.

### Licença

Este projeto é distribuído sob a licença **GNU General Public License v3.0**.

## Estrutura de Pastas Sugerida

- `backend/` - serviço Java Spring Boot
- `frontend/` - aplicativo React
- `ai-service/` - serviço Python FastAPI
- `docs/` - documentação adicional e diagramas
- `infra/` - scripts e configurações de infraestrutura e orquestração

## Contato

- Hackathon: Expoagro Crateús 2026
- Projeto: GenoPasto AI
- Objetivo: otimizar inseminação artificial em bovinos, ovinos e caprinos usando genética e IA

## Branch workflow (convencao de merges)

Regras práticas para garantir estabilidade antes de promover código:

- Sempre testar localmente antes de mesclar em `master`.
- Após concluir uma tarefa/feature, rode os testes/builds; se tudo passar, faça merge na `master`.
- Depois de validar `master`, você pode mesclar `master` em `develop` (novamente rodando os testes).

Para automatizar esse fluxo, use o script PowerShell `scripts/ci_merge.ps1`:

Exemplo: rodar validação e mesclar a branch `feature/xyz` em `master`:

```powershell
.\scripts\ci_merge.ps1 -Branch feature/xyz
```

Exemplo: mesclar em `master` e ainda integrar `develop` após validação:

```powershell
.\scripts\ci_merge.ps1 -Branch feature/xyz -MergeDevelop
```

O script executa as validações disponíveis (frontend build, backend tests via `mvnw` ou `mvn`) e aborta o merge se algo falhar. Se o seu ambiente não tiver Maven instalado localmente, inclua o wrapper `mvnw` no `backend` ou instale Maven.
