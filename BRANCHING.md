# Branching Workflow - GenoPasto AI

Este repositório utiliza um fluxo de branches orientado à colaboração e entrega incremental.

## Branches principais

- `master` - linha principal de produção ou versão base inicial.
- `develop` - branch de integração contínua para desenvolvimento e testes.

## Branches de recurso

- `feature/<nome-do-recurso>` - usada para desenvolvimento de novas funcionalidades.
- `bugfix/<descrição>` - usada para correções de defeitos.
- `hotfix/<descrição>` - usada para correções urgentes em produção.

## Regras de uso

1. Crie `feature/` a partir de `develop`.
2. Faça commits pequenos e atômicos com mensagens claras.
3. Ao concluir a funcionalidade, abra um pull request para `develop`.
4. Quando `develop` estiver estável, faça merge em `master`.

## Exemplo de branch inicial

```bash
git checkout -b develop
git checkout -b feature/initial-structure
```

## Observação

Este modelo facilita o trabalho em equipe e mantém a linha principal (`master`) estável enquanto o desenvolvimento ocorre em `develop` e branches de funcionalidade.
