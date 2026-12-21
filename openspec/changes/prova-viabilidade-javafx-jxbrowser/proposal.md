# Proposal

## Why

O diretório `browser` está vazio e ainda não há evidência local de que JavaFX e JCEF possam formar a base do navegador restrito do ia_gateway. Como não há licença JxBrowser disponível, uma prova com JCEF reduz o risco de inicialização, integração entre toolkits e controle de navegação antes de investir na moldura completa, abas e integração com o servidor.

## What Changes

- Criar uma prova desktop mínima em Java 21 que inicialize JavaFX e carregue o Chromium por um adaptador JCEF.
- Carregar uma página interna controlada e demonstrar uma regra de navegação que permita um destino de teste e negue outro.
- Instrumentar um receptor HTTP local e uma página de teste para verificar que conteúdo restrito não chega antes da decisão de liberação.
- Documentar como executar a prova, resultados observados, limites do teste e dependências de licença.
- Integrar o componente Swing do JCEF à janela JavaFX via `SwingNode`, isolando a dependência e as bibliotecas nativas em adaptador próprio.
- Manter uma substituição simulada apenas para desenvolvimento/teste quando os binários JCEF da plataforma não estiverem disponíveis; ela não conta como prova real.

## Capabilities

### New Capabilities

- `restricted-browser-navigation`: navegação desktop controlada com JavaFX e mecanismo Chromium encapsulado, incluindo decisão explícita de permitir ou negar destinos.
- `gated-browser-data-transfer`: comprovação de que conteúdo de teste não é entregue a um destino externo antes de uma liberação explícita.

### Modified Capabilities

Nenhuma.

## Impact

- Código novo da prova em `browser/`, sem acoplar o servidor Spring aos binários nativos do JCEF.
- Dependências JavaFX e JCEF/CEF, incluindo artefatos nativos da plataforma; verificar origem, licenças, manutenção e atualização do Chromium antes de fixar a distribuição.
- Página e receptor locais de teste, sem dados reais nem chamadas a provedores externos.
- Escopo da Fase 00 do `PROMPT_MGS_AI.md`; não inclui a experiência completa do navegador, autenticação OIDC, portal administrativo ou políticas de produção.
