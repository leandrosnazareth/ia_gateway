# Prova do navegador ia_gateway

Prova isolada da composição JavaFX + JCEF, sem dependência do servidor Spring.

## Versões fixadas

| Componente | Versão | Observação |
|---|---:|---|
| Java | 21 | O build usa `maven.compiler.release=21`. |
| JavaFX | 21.0.13 | Controles e `javafx-swing` para hospedar o componente Swing do JCEF via `SwingNode`. |
| JCEF Maven | 152.0.6 | Artefato `me.friwi:jcefmaven`, publicado no Maven Central. |
| Chromium via JCEF | 152.0.7977.83 | Versão reportada pela release JCEF Maven 152.0.6. |
| Maven | 3.10.2 | Distribuição fixada pelo Maven Wrapper do módulo. |

As versões são uma baseline da prova e devem ser revistas antes de cada
homologação, conferindo os avisos de segurança do Chromium e a matriz nativa.
Não atualize Chromium sem validar a versão do wrapper JCEF e os artefatos de
cada plataforma.

## Licenças e proveniência

JCEF é a camada Java do CEF/Chromium. Os artefatos Maven usados nesta prova vêm
do projeto comunitário `jcefmaven` e do Maven Central, não de uma licença
comercial TeamDev. A licença do repositório `jcefmaven` é Apache-2.0. A
distribuição de JCEF/CEF também contém Chromium e bibliotecas de terceiros;
antes de distribuir o produto, arquive e cumpra os avisos/licenças incluídos
com os binários nativos exatos de cada plataforma.

O `jcefmaven` baixa e extrai os binários nativos no primeiro uso por padrão.
Esse comportamento serve à prova local, mas ainda não é uma estratégia de
distribuição de produção. A distribuição deve fixar a origem e integridade dos
artefatos, empacotar um conjunto nativo por plataforma e testar atualização e
rollback.

Referências consultadas:

- [JCEF: branches, build e plataformas](https://chromiumembedded.github.io/java-cef/branches_and_building)
- [JCEF Maven: dependências, inicialização e nativos](https://github.com/jcefmaven/jcefmaven)
- [JCEF Maven 152.0.6 e versão Chromium](https://github.com/jcefmaven/jcefmaven/releases/tag/152.0.6)
- [OpenJFX: Maven](https://openjfx.io/openjfx-docs/#maven)
- [JavaFX SwingNode](https://openjfx.io/javadoc/21/javafx.swing/javafx/embed/swing/SwingNode.html)

## Plataformas

| Plataforma | Situação |
|---|---|
| Windows 11 x64 | JDK 21.0.10; smoke JCEF parcial, com bloqueio documentado na seção de resultados. |
| Ubuntu 24.04 x64 | Pendente. A configuração usa renderização off-screen no Linux, conforme a orientação JCEF; validar no Ubuntu 24.04. |

Não habilite uso externo ou declare suporte de produção enquanto o mecanismo
real, suas dependências nativas e os canais de navegação não forem verificados.

## Executar

No Windows, com JDK 21 no `PATH`:

```powershell
.\mvnw.cmd -B package
.\mvnw.cmd javafx:run
```

O primeiro comando compila o código. O segundo abre a prova JavaFX com JCEF real.
Na primeira execução, `jcefmaven` baixa e extrai os binários nativos no diretório
`jcef-install/`; isso exige rede e pode levar alguns minutos. Para rodar as
verificações automáticas do Chromium real e fechar a janela ao terminar:

```powershell
.\mvnw.cmd '-Dbrowser.smoke=true' javafx:run
```

O smoke real tenta os canais descritos abaixo e fecha a janela quando termina.
No estado atual ele sai com falha porque JCEF 152 não expõe um callback de
bloqueio observado para navegações `file:` e `data:`.
Para conferir o estado visível de falha sem iniciar o Chromium:

```powershell
.\mvnw.cmd '-Dbrowser.engine=unavailable' '-Dbrowser.smoke=true' javafx:run
```

O comando deve mostrar “JCEF indisponível. A prova real não foi aprovada.” e
terminar com `BROWSER_STARTUP_ERROR_VISIBLE` no terminal.

Para abrir a interface com o adaptador simulado (nenhum Chromium ou conteúdo
web é carregado):

```powershell
.\mvnw.cmd '-Dbrowser.engine=simulated' javafx:run
```

O adaptador simulado serve apenas para conferir a interface e a política. Ele
não conta como evidência de compatibilidade do mecanismo JCEF.

Para rodar com JDK 21 explícito em uma sessão PowerShell:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.10'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\mvnw.cmd -B package
```

No Linux, use `./mvnw -B package`. A janela gráfica requer sessão desktop; a
execução do Chromium ainda precisa ser validada nessa plataforma.

## Resultado atual

Para reproduzir no Windows 11 com JDK 21.0.10:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.10'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\mvnw.cmd -B clean verify
.\mvnw.cmd -B '-Dbrowser.smoke=true' javafx:run
```

`mvnw -B clean verify` passou com 17 testes. O smoke real terminou com
`JCEF_SMOKE_LIMITED`: os canais HTTP testados foram bloqueados, mas WebSocket
chegou ao receptor e outros canais ficaram sem evidência. A prova não está
aprovada para produção. O Maven emite dois avisos
`pathException` ao ignorar descritores de módulo nos jars JOGL e GlueGen.
Os binários nativos também deixam atributos somente leitura em `target/`;
quando isso impede `clean`, retire o atributo somente em `browser/target/` e
repita o comando.

Resultados do smoke real JCEF 152.0.6 / Chromium 152.0.7977.83:

- Subframe para outra origem e redirecionamento HTTP: bloqueados; o receptor
  ficou sem requisições.
- Pop-up: callback de negação observado; `/popup` não foi carregado.
- Download: tentativa reconhecida e cancelada antes de `/download` receber
  a requisição.
- Protocolo fictício: callback de negação observado; nenhum processo externo
  é iniciado pela prova.
- `file:` e `data:`: link, `location.assign` e subframe foram acionados. Os
  beacons de resultado confirmaram que a página de origem continuou ativa,
  não houve início de carregamento com URL `file:`/`data:` e os marcadores
  sintéticos de execução dos subframes ficaram em zero. O JCEF não chamou
  callbacks específicos para esses esquemas; o bloqueio observado foi da
  política nativa do Chromium. O arquivo HTML de prova fica em diretório
  temporário e é removido ao fechar o servidor.
- O Chromium documenta o bloqueio de navegações de páginas para URLs `data:`
  no frame principal: [Chromium URL Display Guidelines](https://chromium.googlesource.com/chromium/src/+/main/docs/security/url_display_guidelines/url_display_guidelines.md).
- `openspec validate bloquear-file-data-jcef --strict`: passou.

Esses resultados cobrem os seis caminhos sintéticos da página local nesta
versão de JCEF/Chromium no Windows 11; não representam cobertura de todo tipo
de página ou de outra plataforma. O harness usa somente `127.0.0.1`, uma porta
efêmera e conteúdo fictício; não registra conteúdo da página. Ubuntu 24.04 e
auditoria de licenças dos binários continuam pendentes antes de distribuição.

## Canais em segundo plano — JCEF 152 no Windows 11

O smoke local agora testa uma requisição HTTP `fetch` para uma segunda porta de loopback e uma conexão WebSocket para um receptor local separado. O receptor HTTP descarta o corpo; o receptor WebSocket conta somente handshakes e mensagens, sem guardar payloads.

Resultado observado com JDK 21.0.10 e JCEF/Chromium 152.0.6 / 152.0.7977.83:

| Canal | Evidência | Estado |
| --- | --- | --- |
| HTTP `fetch` para outra origem/porta | Handler JCEF observado; 0 requisições no receptor | Bloqueado |
| WebSocket para outra porta | Handler Java não observado; 1 handshake e 1 mensagem no receptor | **Bypass; não suportado** |

A execução termina com `JCEF_SMOKE_LIMITED`, que significa que o harness completou as medições. Não significa que os canais estejam todos bloqueados nem aprova o navegador para produção. O WebSocket precisa de um controle estrutural ainda não implementado. CEF documenta `onBeforeResourceLoad` para requisições de recurso, mas nesta prova real o callback não interceptou o handshake WebSocket: [CefResourceRequestHandler 152](https://cef-builds.spotifycdn.com/docs/152.0/classCefResourceRequestHandler.html).

Reproduza no Windows com JDK 21:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.10'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\mvnw.cmd -B '-Dbrowser.smoke=true' javafx:run
```

Toda a prova usa `127.0.0.1`, portas efêmeras e marcadores fictícios. O harness não imprime nem persiste conteúdo de HTTP ou WebSocket.

## Entrada, upload, clipboard e mídia

Resultado adicional do smoke JCEF 152 no Windows 11:

| Canal | Evidência observada | Estado |
| --- | --- | --- |
| Marcador sintético em campo e POST para outra porta | O teste usa valor JavaScript fictício, não digitação física; a política bloqueou a requisição e o receptor recebeu 0 | Caminho HTTP bloqueado; digitação nativa sem evidência |
| Seletor de arquivo/upload | O clique JavaScript foi barrado antes do callback JCEF; o adaptador tem callback que cancela o diálogo, mas ele não foi chamado no smoke | Sem evidência |
| Arraste externo | Handler JCEF configurado para cancelar o evento; não foi feita interação nativa com arquivo | Sem evidência |
| Clipboard | Handler cancela Ctrl+V quando recebe o atalho; o smoke não envia teclas nativas e não lê nem altera o clipboard | Sem evidência; APIs de clipboard não controladas |
| Microfone e câmera | `CefRequestContext` informou preferência não modificável para ambos; nenhuma solicitação ou dispositivo foi acionado | Sem evidência |
| Captura de tela | Preferência não modificável e sem solicitação interativa | Sem evidência |

Esses canais ficam sem aprovação para produção. Os controles de arquivo, arraste e Ctrl+V são implementados no adaptador, mas não foram confirmados por interação nativa. A binding Java do JCEF 152 não expõe `CefPermissionHandler`, e as preferências testadas de mídia retornaram `unsupported`. O teste não ativa câmera, microfone, clipboard nem captura de tela. Uma solicitação de mídia só será executada se a preferência de negação puder ser configurada e confirmada; nesta versão isso não ocorreu.

O status `JCEF_SMOKE_LIMITED` indica execução concluída do harness com lacunas registradas. Para habilitar esses canais será necessária evidência verificável por plataforma e, para WebSocket e mídia, controles que a binding atual não fornece.
