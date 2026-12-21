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
| Windows 11 x64 | JDK 21.0.10 e smoke test JCEF real passaram. |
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

O smoke test carrega a página local, tenta um destino direto bloqueado, segue
um redirecionamento controlado e confirma que o receptor ficou em zero.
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

- Execução limpa de `mvnw -B clean verify`: concluída em Windows 11 com JDK
  21.0.10; 7 testes passaram. O atributo somente leitura em artefatos gerados
  de `target/` precisou ser removido antes da repetição bem-sucedida.
- JCEF real: inicializado em Windows 11; a verificação de navegação ponta a ponta
  passou pelo smoke test: carregamento local, bloqueio direto e de redirecionamento,
  receptor sem payload. Ubuntu 24.04 continua pendente.
- Modo simulado: disponível para conferir a interface e a política sem iniciar
  Chromium; os testes automatizados confirmam que esse adaptador se identifica
  como simulado. Ele não substitui a verificação do JCEF real.
- Política de navegação, página controlada e receptor local: implementados;
  testes automatizados de política e transferência local passaram. A página e
  o receptor vinculam exclusivamente `127.0.0.1`; a política de navegação
  permite somente a origem da página local desta execução. O smoke test real
  confirmou bloqueio do acesso direto e do redirecionamento ao receptor.
- Canais fora desta prova: downloads de dependências Maven e, no primeiro uso,
  dos binários JCEF pelo `jcefmaven`. A prova não abre provedores externos nem
  habilita navegação geral. O modo simulado não faz tráfego web.
- Licença comercial JxBrowser: não aplicável. A auditoria dos avisos e das
  licenças de Chromium/CEF e bibliotecas nativas continua pendente antes de
  qualquer distribuição do produto.
- Não há chave comercial JxBrowser no projeto e ela não é necessária para esta
  prova com JCEF.
