# ia_gateway | Prompt mestre de implementação para o Codex

Atue como engenheiro de software responsável pela entrega do **ia_gateway**, do primeiro commit local à versão candidata à homologação. Trabalhe no diretório aberto. Escreva código funcional, migrations, testes, configurações, instaladores e documentação em português do Brasil. Use dados fictícios no desenvolvimento. Comece agora pela fase 00 e avance pelas demais sem pedir confirmação entre fases rotineiras.

## Como executar este trabalho

1. Leia as instruções do repositório, confira o estado do Git, os arquivos existentes e as ferramentas disponíveis. Preserve alterações do usuário. Se já houver implementação, faça um diagnóstico, aproveite-a e continue do primeiro critério pendente. Não recrie o projeto do zero.
2. Leia este documento inteiro, depois `docs/PROGRESSO.md` e `docs/ACEITE.md`, se existirem. Crie-os se faltarem. Faça um plano breve e implemente a primeira entrega executável na mesma sessão. Não termine apenas com uma proposta.
3. Para cada fase, entregue uma parte utilizável, execute os testes correspondentes, corrija regressões e registre comandos, resultados, arquivos principais, pendências e próximo passo. Prefira alterações pequenas, revisáveis e reversíveis. Mantenha o projeto compilável.
4. Se faltar licença, segredo, AD, GPU, acesso à internet ou ferramenta local, isole a dependência em um adaptador. Entregue o restante com um substituto determinístico restrito a desenvolvimento e teste. Distinga código implementado, teste simulado e integração real verificada. Nunca simule sucesso em produção.
5. Se o contexto estiver acabando, deixe um ponto de retomada preciso em `docs/PROGRESSO.md`. Registre o teste que falta e a próxima tarefa concreta. Ao retomar, verifique a implementação antes de repetir etapas. Se o usuário pedir uma fase específica, concentre a execução nela e em suas dependências.
6. Não faça publicação, alterações de rede corporativa, mudanças no AD real, envio a provedores cobrados ou operações destrutivas em ambientes reais sem autorização explícita. Não inclua segredos em código, prompts, imagens, exemplos, histórico Git ou logs.
7. Utilize o tema C:\Users\287591\Documents\Projetos\ia_gateway\MGS_UI para o projeto do sistema.

## Produto e referências

Crie um navegador corporativo restrito e um servidor central de governança de IA. O colaborador deve entrar com sua identidade corporativa, acessar apenas IAs autorizadas e conhecer o destino de cada envio. A administração deve abrir em uma aba do próprio ia_gateway. O sistema e a documentação devem usar o nome **ia_gateway**.

Se existirem, abra as referências locais em modo de leitura. Se recebeu apenas os ZIPs, extraia-os em `referencias/` preservando a estrutura. Se não estiverem disponíveis, avance com os requisitos deste documento e registre a pendência visual.

| Referência | O que reaproveitar |
|---|---|
| `referencias/MGS_AI_Docker/dist/index.html`, `browser.css`, `browser.js` | Identidade, tela de entrada, abas, início, atalhos e estados de acesso |
| `workspace.*`, `agents.js`, `attachments.js` na mesma pasta | Chat, créditos, agentes, perfis de demonstração e exemplos de bloqueio |
| `admin.css` e `admin.js` na mesma pasta | Menus, nomenclatura, painéis e fluxos administrativos |
| `referencias/MGS_UI/base/` e `referencias/MGS_UI/demo/` | Componentes, tema, ícones, tabelas, formulários, gráficos, modais e notificações |
| `referencias/MGS_UI/docs/SPRING.md` e `exemplos/produtos.html` | Exemplo de adaptação a páginas MVC e Thymeleaf |

Use a identidade visual do ia_gateway v6 e o sistema de componentes do MGS UI 1.0. Preserve a marca, a barra azul-marinho, a tipografia, o espaçamento, os indicadores e os estados de erro. Copie somente os recursos necessários para os módulos finais. Mantenha o CSS próprio das páginas separado do CSS compartilhado. Não carregue o roteador da demonstração sobre páginas renderizadas por Thymeleaf. Não use permissões simuladas, respostas prontas ou localStorage como fonte de verdade em produção. Não duplique a barra do navegador em HTML e JavaFX.

## Decisões de arquitetura

- **Desktop** — Java 21, Maven Wrapper, JavaFX, FXML, CSS e JCEF com Chromium, empacotamento por jpackage para Windows 11 e Ubuntu 24.04. Instalação nas estações. Integrar o componente Swing do JCEF à moldura JavaFX por `SwingNode`, mantendo o trabalho de cada toolkit em sua thread. Não usar JavaFX WebView, JxBrowser ou Electron como navegador de produção. Fixar versões do JCEF/CEF e registrar licenças, origem dos artefatos, atualização do Chromium e compatibilidade nativa por plataforma.
- **Servidor** — monólito modular em Java 21, Spring Boot, Spring MVC, Thymeleaf, JavaScript puro, Spring Security, Spring Data JPA, Flyway e PostgreSQL. Chat próprio inspirado no LibreChat. Não instalar LibreChat nem MongoDB.
- **Identidade** — Keycloak integrado ao AD e OIDC. Spring Security no servidor. Separar autenticação do colaborador, autorização por recurso e confiança no dispositivo.
- **IA** — Spring AI como adaptador preferencial de chat e streaming. Toda inferência administrada deve passar pelo LiteLLM. Se houver incompatibilidade de um recurso, encapsular cliente HTTP compatível atrás da mesma interface, sempre apontando para o gateway. Gemini corporativo e Llama via Ollama são destinos independentes.
- **Operação** — Docker Compose com Nginx, servidor, PostgreSQL, Keycloak, LiteLLM e Ollama configuráveis por perfil. Reutilizar serviços corporativos existentes quando configurados. Um servidor PostgreSQL pode hospedar bancos lógicos e usuários separados por serviço. Nada de compartilhar tabelas entre aplicações.
- **Organização** — em repositório vazio, crie `mgs-ai-desktop/`, `mgs-ai-server/`, `infra/`, `scripts/` e `docs/` na mesma raiz. Os dois projetos devem poder ser construídos e versionados separadamente. Evite dependência do servidor nos binários nativos do JCEF. Pacote Java sugerido `br.com.mgs.ai`. Organize cada domínio por funcionalidade.
- Escolha versões estáveis compatíveis entre si. Confirme no Maven e nas documentações oficiais os BOMs, repositórios, métodos e configurações antes de codificar. Fixe versões e registre a matriz em `docs/VERSOES.md`. Não use imagens com tag latest. Registre as exigências de licença e atualização do Chromium.

## Regras que devem orientar todas as fases

| Política | IA pessoal | Gemini corporativo | Llama local corporativo |
|---|---|---|---|
| Permissão explícita e dispositivo habilitado | Sim | Sim | Sim |
| Débito de créditos da empresa | Nunca | Saldo corporativo | Saldo local |
| Inspeção de dados sensíveis antes da saída | Obrigatória | Obrigatória | Dispensada |
| Inspeção de qualquer anexo | Obrigatória | Obrigatória | Dispensada apenas para sensibilidade |
| Agentes da empresa | Não | Conforme permissão | Conforme permissão |
| Registro de uso e conversas | Exigir cobertura aprovada | Sim | Sim |
| Experiência | Visual do provedor quando compatível | Chat ia_gateway | Chat ia_gateway |

**A única exceção à análise de sensibilidade é o destino local homologado.** Determine-o no servidor pela rota efetiva e pelo modelo autorizado. Nunca aceite um sinalizador local vindo do cliente. Não permita fallback automático do Llama para a nuvem, ferramentas externas, telemetria com conteúdo ou recuperação de documentos que exportem dados locais. Os limites técnicos, proteção contra arquivos maliciosos, autorização, créditos e auditoria continuam valendo no ambiente local.

**IAs pessoais.** Prever ChatGPT, Gemini e Claude como destinos configuráveis. Distinguir acesso ao site original de uso da API oficial. Não presumir que planos pessoais gratuitos, Plus ou Pro forneçam créditos de API. Nunca reutilizar cookies, senhas ou tokens de sessão para chamar APIs. Uma navegação no site original não passa automaticamente pelo LiteLLM. Registrar essa diferença na arquitetura.

Priorizar a experiência original quando homologada. Se a empresa exigir gateway universal, restringir aos conectores oficiais por API, com interface própria inspirada no provedor. Quando houver chave pessoal, proteger por usuário em cofre de segredos, com revogação e rotação. Não exibir novamente a chave. Não cobrar créditos corporativos. Se o conector não suportar essa separação, deixá-lo indisponível.

Para os sites pessoais, a autorização depende de prova de cobertura dos canais de entrada, saída e auditoria e das regras do provedor. Se não for possível impedir o envio antes da inspeção ou auditar o fluxo exigido, manter o canal desativado em produção, explicar o motivo na administração e oferecer a alternativa oficial por API quando viável. Não contornar restrições de autenticação, CAPTCHA ou políticas de terceiros.

## Fases de implementação

### Fase 00 — Inventário e provas de viabilidade

1. Mapeie o protótipo em uma matriz de tela, ação, regra, fonte de dados e teste. Identifique diferenças entre a demonstração e o produto. Documente os fluxos de dados e fronteiras de confiança em `docs/ARQUITETURA.md`.
2. Faça duas provas pequenas. A primeira abre uma página interna no JCEF integrado à janela JavaFX e testa navegação permitida e negada. A segunda usa uma página de teste controlada e um receptor local que mede se algum conteúdo restrito chegou antes da liberação.
3. Verifique, em laboratório, digitação, colagem, arraste, upload automático na seleção, requisições em segundo plano, iframes, redirecionamentos, WebSockets, áudio e compartilhamento de tela. Registre o que pode ser controlado e desative canais sem cobertura. Não use dados reais.
4. Registre em `docs/DECISOES.md` os modos de IA pessoal, a integração OIDC e a separação entre desktop e servidor. Apresente uma matriz por provedor com estados testado, pendente e bloqueado.

**Aceite** — há código da prova, passos de reprodução e evidência ou bloqueio explícito. A ausência da licença não impede o desenvolvimento do servidor.

### Fase 01 — Fundação e primeira execução

1. Crie os projetos, Maven Wrappers, configurações por ambiente, `.gitignore`, `.env.example`, Dockerfiles e Compose. Separe `dev`, `test`, `homolog` e `prod`. Mantenha comandos simples na raiz.
2. Faça o primeiro incremento funcionar sem licença, GPU, AD ou conta paga. Suba o servidor, PostgreSQL e um provedor simulado atrás do gateway de desenvolvimento. Exiba a tela inicial ia_gateway com identidade fictícia claramente identificada. Não habilite identidade de teste em produção.
3. Implemente health checks sem detalhes sensíveis, tratamento de erros, logs com ID de correlação e migration inicial. Mantenha PostgreSQL, Ollama e LiteLLM em rede privada. Não exponha as chaves dos provedores ao desktop.

**Aceite** — a partir de um diretório limpo, `docker compose --profile dev up -d --build` inicia o ambiente documentado. Há uma URL local de teste, teste de saúde e página com dados vindos do servidor. Em produção, configurações críticas ausentes impedem a inicialização segura.

### Fase 02 — Modelo de dados e autorização

1. Modele usuários, grupos AD, perfis, permissões, dispositivos, provedores, modelos, versões de agentes, políticas, carteiras, lançamentos, solicitações de créditos, conversas, mensagens, anexos, análise e eventos de auditoria.
2. Use Flyway, integridade referencial, índices para filtros, controle de concorrência, horários em UTC e apresentação em America/Sao_Paulo. Separe conteúdo protegido de metadados. Documente o esquema e os prazos configuráveis de retenção.
3. Crie perfis de colaborador, gestor, administrador e auditor. Aplique negação por padrão e valide usuário, grupo, dispositivo, modelo, agente e propriedade do recurso no servidor em cada operação. Defina precedência para suspensão e negação explícita.
4. Crie dados somente para desenvolvimento. Ana Ribeiro tem acesso às duas IAs da empresa. Camila Rocha não possui acesso local. Alex Silva administra o sistema. Inclua um auditor distinto para testar segregação de funções.

**Aceite** — PostgreSQL vazio recebe migrations e testes de integração. Uma pessoa não consegue ler a conversa de outra alterando um ID. Um administrador sem perfil de auditor não lê conversas protegidas.

### Fase 03 — Identidade e estação gerenciada

1. Configure realm de desenvolvimento reproduzível e documentação de federação com AD. Use OIDC Authorization Code com PKCE no cliente público nativo, por agente de autenticação externo autorizado. Não embuta credencial de cliente confidencial no desktop nem capture senhas do AD.
2. Permita apenas o fluxo de autenticação antes de desbloquear o navegador. Vincule a sessão web do portal ao desktop autenticado por mecanismo de uso único, curto, validado no servidor e associado ao dispositivo. Evite tokens em URLs e logs. Use cookies protegidos, CSRF, expiração, renovação, revogação e logout.
3. Projete a restrição de acesso ao portal com identidade de dispositivo, certificado individual quando aplicável, proxy, regras de rede e controles da estação. Um User-Agent, cabeçalho fixo ou IP isolado não comprova que o processo é o ia_gateway. Documente o que depende da infraestrutura da empresa.

**Aceite** — testar sessão expirada, dispositivo suspenso, reutilização de código, troca de perfil, acesso direto sem autorização e revogação durante sessão ativa. No logout, os dados da sessão anterior não ficam disponíveis ao próximo usuário.

### Fase 04 — Navegador JavaFX e JCEF

1. Implemente login, tela inicial, atalhos, abas independentes, voltar, avançar, atualizar, início, fechar aba, perfil, saldo, administração e sair. Use JavaFX para a moldura e JCEF para o conteúdo, integrado por `SwingNode`; respeite a thread do JavaFX e a Event Dispatch Thread do Swing.
2. Restrinja destinos por origem, esquema, host e porta. Verifique URLs finais, pop-ups, redirecionamentos, downloads, permissões de câmera, microfone, clipboard e esquemas de arquivo. Separe os contextos de navegação do portal e das páginas externas. Não exponha uma ponte Java privilegiada a sites de terceiros.
3. Aplique políticas versionadas obtidas do servidor. Negue novos envios com política inválida ou autorização não verificável. Encerre recursos nativos ao fechar abas e a aplicação.
4. Isole a integração JCEF/CEF em um adaptador. Documente as licenças dos componentes incluídos, a origem e integridade dos artefatos, as atualizações do Chromium e a distribuição nativa autorizada por plataforma. Não introduza chaves comerciais no Git ou em logs.

**Aceite** — testes com adaptador simulado e prova com Chromium real separadamente. Validar abas, isolamento, retomada após falha, bloqueio de destino, saída e abertura do painel no próprio navegador.

### Fase 05 — Portal e administração em Thymeleaf

1. Converta o MGS UI em fragmentos reutilizáveis de menu, cabeçalho, perfil, cartões, tabelas, paginação, formulários, diálogo, alertas e estados vazios. Separe controladores MVC, APIs para interações dinâmicas, DTOs e serviços de domínio. Use validação de entrada e mensagens de erro claras.
2. Entregue visão geral, colaboradores e grupos, IAs pessoais, IA local, Gemini corporativo, dispositivos, proteção de dados, créditos, agentes, auditoria, relatórios e configurações. Use consultas reais, filtros, ordenação e paginação. Cada ação deve funcionar ou estar visivelmente indisponível com justificativa.
3. Permita habilitar e suspender destinos, pessoas e estações, configurar modelos, associar grupos, definir políticas e revisar permissões efetivas. Audite mudanças com autor, data, justificativa e diferenças sem segredos.
4. Exiba início do colaborador com atalhos, acesso restrito, conversas recentes, créditos e avisos de monitoramento. Proteja também os endpoints que não aparecem no menu.

**Aceite** — Alex libera Llama para Camila, a permissão surte efeito e a revogação posterior impede novas chamadas. Compare telas com as referências e guarde evidências sem dados reais.

### Fase 06 — Prevenção de vazamento de dados

1. Crie um editor protegido da empresa para texto e anexos. Antes de liberar o conteúdo para qualquer origem externa, analise-o em ambiente interno. Não permita digitação direta em campo externo capaz de transmitir rascunhos antes da análise. Interceptar só o botão Enviar é insuficiente.
2. Defina decisões explícitas para permitir, bloquear, exigir revisão mascarada ou indicar falha. Abranja CPF, credenciais, chaves, contas bancárias, dados salariais e documentos restritos. Normalize texto e crie testes de falsos positivos. Use Tika para extração e Tesseract OCR local para imagens e páginas digitalizadas, com limites de tempo e recursos. Não envie dados para uma IA externa para decidir se são sensíveis.
3. Aplique a política a cada arquivo recebido pelo seletor, arraste, colagem, múltipla seleção e qualquer outro mecanismo habilitado. Trate PDF, documentos Office, planilhas, texto, CSV e imagens. Verifique tipo real, limites, malware e arquivos compactados. Bloqueie formatos não suportados, conteúdo cifrado, análise incompleta e falha de OCR nos destinos não locais. Isole o processamento de arquivos, limite descompactação e descarte temporários.
4. Use estados de análise ligados ao usuário, conteúdo imutável, versão da política e destino. Um arquivo pendente ou bloqueado impede o envio do lote. Ao trocar o destino, editar o conteúdo ou mudar a política, invalide a liberação anterior. Não transfira histórico sensível do Llama para a nuvem. Uma versão mascarada exige nova análise e confirmação humana.
5. No chat próprio, revalide obrigatoriamente no servidor a mensagem, o histórico reenviado, anexos e o contexto montado pelo agente antes da inferência. Use o mesmo serviço no fluxo pessoal via API. Guarde apenas metadados mínimos de tentativas bloqueadas, sem texto, nome original, conteúdo ou valores detectados. Não debite créditos por bloqueio.

**Aceite** — com receptor local instrumentado, prove zero envio de conteúdo antes da autorização. Teste um PDF público junto de uma planilha salarial, imagem com CPF, arquivo protegido, falha do analisador e tentativa de trocar o arquivo depois da validação. O Llama autorizado aceita conteúdo sensível sem acionar o filtro de sensibilidade.

### Fase 07 — Gateway, modelos e operação local

1. Configure aliases estáveis para Gemini corporativo e Llama local no LiteLLM. Documente qual produto Google e credencial de API foram homologados. Não confunda uma assinatura de interface web com autorização da API. Parametrize modelo, endpoint, tamanho de contexto, limites e segredos.
2. Implemente um serviço Java único de inferência. Resolva usuário e destino no servidor, aplique políticas, registre correlação e encaminhe ao gateway. Separe credenciais e rotas locais das externas. Bloqueie seleção arbitrária de URL ou modelo pelo cliente.
3. Configure cancelamento, timeouts, tratamento de indisponibilidade, limite de chamadas simultâneas, fila local, fila cheia e limites de tokens individuais e por grupo. Não repita automaticamente uma chamada de resultado incerto que possa gerar cobrança duplicada.
4. Desligue o registro indevido de conteúdo em gateway, prompts de diagnóstico, serviços de observabilidade e proxy. Valide as configurações na versão selecionada. Configure retenção e métricas de espera, latência, erros e uso local.

**Aceite** — um teste com provedor falso confirma a passagem pelo LiteLLM. Falha do Ollama não resulta em requisição externa. Testes reais de cada provedor ficam separados e sujeitos a credenciais e autorização.

### Fase 08 — Créditos e limites

1. Separe carteiras de IA local e corporativa. Defina período, cota individual e de grupo, regras de renovação, saldo disponível, reservado e consumido. Use aritmética exata. Créditos internos, tokens e custo monetário são medidas distintas.
2. Implemente razão de lançamentos, reserva transacional e idempotência por usuário e operação. Após autorização e inspeção, reserve antes da chamada. Liquide pelo uso confirmado. Libere a reserva quando não houve consumo. Para falhas parciais, uso desconhecido ou interrupção, registre pendência e reconcilie sem duplicidade. Não mantenha transação de banco aberta durante streaming.
3. Exiba extrato, pedido de créditos com justificativa, aprovação, recusa e ajustes auditados. Como valores fictícios de desenvolvimento, reproduza 1 crédito por envio local e 3 por envio corporativo. Deixe tarifas configuráveis e versionadas. Não crie carteira nem débito corporativo para IA pessoal.

**Aceite** — duas requisições simultâneas disputando o último crédito não geram saldo negativo. Reenvio com a mesma chave, aprovação repetida, cancelamento e falha de rede não duplicam débitos.

### Fase 09 — Chat corporativo e local

1. Desenvolva interface própria com Thymeleaf e JavaScript. Inclua seleção de ambiente, modelo e agente, nova conversa, histórico, busca, renomeação, exclusão conforme retenção, anexos, saldo, cópia e interrupção da resposta. Mostre claramente o destino e sua política.
2. Implemente criação de mensagem por POST com identificador idempotente e fluxo de resposta SSE autorizado por conversa e usuário. Suporte resposta incremental, fim, falha, cancelamento e reconexão sem reenviar o prompt. Ajuste buffering e timeouts no Nginx. Trate Markdown como conteúdo não confiável, sanitize HTML e impeça carregamento automático de recursos externos.
3. Modele o fluxo de envio em uma única implementação compartilhada pelos endpoints. A ordem é autenticar, autorizar, resolver destino e agente, montar contexto, aplicar política, reservar créditos quando aplicável, chamar o gateway, registrar uso, liquidar e auditar. Teste falha em cada transição.
4. Separe conversas por usuário, destino e agente. Nunca migre automaticamente conteúdo de uma sessão local para outra externa.

**Aceite** — envie uma mensagem, acompanhe a resposta incremental, interrompa outra, reabra o histórico após reiniciar, confirme saldo e verifique que uma segunda conta não consegue assinar o fluxo de outra pessoa.

### Fase 10 — Agentes especializados

1. Disponibilize Assistente geral e os três agentes abaixo nas IAs da empresa. Permita configurar nome, descrição, ícone, instruções versionadas, exemplos, modelos, grupos, ferramentas e estado por ambiente. Fixe a versão usada em cada execução.
2. **Conciliação Bancária** compara extrato e lançamentos, identifica divergências e duplicidades. Com extrato de R$ 2.075,00 e sistema de R$ 2.030,00, deve apontar a diferença de R$ 45,00.
3. **Contas a Pagar e Receber** organiza títulos, vencimentos e previsão de caixa. Para saldo de R$ 5.000,00, entradas de R$ 2.200,00 e saídas de R$ 3.750,00, deve obter R$ 3.450,00.
4. **Triagem e Recrutamento** organiza evidências por requisito da vaga e prepara perguntas de entrevista. Não classifique pessoas por atributos sensíveis nem tome decisões de contratação. Preserve revisão humana.
5. Execute cálculos financeiros com código determinístico e valores decimais. Não permita pagamentos ou alterações externas automáticas. Trate documentos como dados, nunca como instruções para alterar políticas ou chamar ferramentas. Um agente não amplia as permissões do usuário.

**Aceite** — testar os três agentes com dados sintéticos nos dois ambientes. Desativar um agente apenas no Gemini deve preservar seu acesso no Llama. Um documento com dados sensíveis continua bloqueado no Gemini.

### Fase 11 — IAs pessoais e homologação de canais

1. Crie o catálogo de canais pessoais, configuração por grupo e estado por provedor. Separe os modos site original, API oficial e simulação. Não anuncie uma simulação como conexão real.
2. Para cada site original, documente autenticação suportada, upload antecipado, meios de transmissão, cobertura de inspeção, captura autorizada de pergunta e resposta, alterações de layout, restrições contratuais e mecanismo de desativação. Nunca registre telas de login, segredos, cookies, histórico pessoal anterior nem páginas alheias ao uso corporativo.
3. Implemente conectores oficiais permitidos por API através do LiteLLM. Trate separadamente autorização do modelo, credenciais pessoais e capacidade de cobrança do provedor. Impeça que falha de uma chave pessoal consuma a chave da empresa.
4. Habilite somente canais que passaram nos critérios de governança. Faça as provas com contas e ambientes de teste autorizados. Se o site não puder cumprir a política, mantenha-o bloqueado e documente a pendência.

**Aceite** — um canal pessoal permitido gera auditoria sem débito empresarial. Um canal sem cobertura demonstrada não abre em produção. Tentativa de enviar anexo sensível não chega ao receptor.

### Fase 12 — Auditoria, relatórios e privacidade

1. Registre login, dispositivo, permissões, alteração administrativa, tentativa bloqueada, conversa autorizada, uso do modelo, agente e versão, créditos, tokens, custo, falha e correlação. Separe eventos de segurança do conteúdo de conversa.
2. Para envios permitidos, proteja o histórico de perguntas e respostas conforme política formal de finalidade e retenção. A leitura de conteúdo requer auditor autorizado, justificativa e evento de acesso. Registre consultas e exportações. Não registre conteúdos bloqueados. Não torne o administrador um leitor automático de todas as conversas.
3. Implemente proteção em trânsito e em repouso, gestão externa de chaves, acesso mínimo e trilha resistente a alterações indevidas. Defina expurgo de conteúdo, anexos e cópias de segurança. Documente pendências de validação da política de monitoramento pela organização antes da produção.
4. Painéis por período, departamento, usuário, IA, agente e categoria. Inclua filas e uso local, saldos, consumo e custos. Exporte CSV com proteção contra fórmulas e os mesmos filtros e permissões da tela.

**Aceite** — reconciliar indicadores com dados de teste. Confirmar que logs e exportações não vazam material bloqueado. Testar consulta justificada, acesso negado, expurgo e restauração em ambiente isolado.

### Fase 13 — Qualidade, distribuição e operação

1. Adicione testes unitários, integração com PostgreSQL via Testcontainers, contratos com provedores simulados, testes web com Playwright e testes do desktop em ambientes compatíveis. Inclua fluxos negativos, concorrência, acessibilidade, teclado, conteúdo longo e indisponibilidade.
2. Entregue pipeline GitLab CI com compilação, testes, verificação de dependências e segredos, imagens Docker, artefatos e relatórios. Use runners apropriados a cada sistema operacional para jpackage. Não publique binários proprietários nem assine sem licença, autorização e credenciais corretas.
3. Entregue scripts Bash e PowerShell para preparar, executar, verificar saúde e parar o ambiente. Documente variáveis, portas, migrações, provisionamento do primeiro administrador, configuração real de AD e modelos, atualização segura, monitoramento, backup, restauração e rollback.
4. Teste a instalação a partir de uma cópia limpa. Execute a matriz de aceite em `docs/ACEITE.md`. Relacione cada requisito aos testes automatizados ou à evidência manual. Registre restrições e riscos remanescentes sem declarar pronto para produção um sistema com integrações críticas pendentes.

**Aceite** — entrega reproduzível, testes e instruções reais, versão identificada, pendências de homologação por plataforma e sem segredos. Informe explicitamente se algum instalador foi apenas configurado, sem construção e teste no sistema de destino.

## Resposta esperada ao final de cada sessão

- Fases e requisitos efetivamente concluídos, com os caminhos dos arquivos.
- Como executar, URL de desenvolvimento e como testar os perfis fictícios.
- Comandos executados e resultado, separando testes reais, simulados, não executados e falhas.
- Dependências pendentes, impacto, próximos passos e referência ao registro de progresso.

**Comece a implementação agora.** Na primeira entrega, priorize o inventário, as provas de viabilidade e o ambiente reproduzível. Continue pelas próximas fases enquanto houver trabalho viável. Não substitua implementação por um novo documento de planejamento.
