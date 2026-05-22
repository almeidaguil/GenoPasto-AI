# AI Service - GenoPasto AI

Módulo de inteligência artificial em Python FastAPI.

## Objetivo

Processar inferências genéticas, recomendações de inseminação e análise de dados para bovinos, ovinos e caprinos.

## Execução local

1. Acesse o diretório:
   ```bash
   cd ai-service
   ```
2. Crie e ative o ambiente virtual:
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
5. O serviço estará disponível em `http://localhost:8000`.
