# Uso com Spring Boot e Thymeleaf

Os exemplos abaixo pressupõem um projeto Java existente com Spring MVC e Thymeleaf, configurado para servir recursos estáticos e páginas HTML. São trechos para integração. O pacote principal continua independente de Java.

## Opção 1 · Manter a navegação JavaScript

Copie o conteúdo da pasta `base` para `src/main/resources/static/portal/`. Inicie a aplicação e abra `/portal/index.html` dentro do contexto do sistema. Os scripts e folhas de estilo usam caminhos relativos. O fragmento `#modulo` é tratado pelo navegador.

Para obter dados do servidor, crie um endpoint que devolva JSON e faça a consulta em `mount`. Neste exemplo, a API está no caminho `/api/produtos` dentro do mesmo contexto, um nível acima de `portal`. Cada produto tem os campos `id` e `nome`.

```js
pages.push({
  id: 'produtos-api', name: 'Produtos', group: 'Gestão', icon: 'box',
  view: () => MGS.title('Produtos', 'Consulta ao servidor') +
    '<div class="box" id="produtos" aria-live="polite">Carregando…</div>',
  async mount() {
    const painel = MGS.$('produtos')
    try {
      const resposta = await fetch('../api/produtos', {
        headers: { Accept: 'application/json' }
      })
      if (!resposta.ok) throw new Error('Falha na consulta')
      const lista = await resposta.json()
      if (!Array.isArray(lista)) throw new Error('Formato inválido')
      const linhas = lista.map(p =>
        '<tr><td>' + MGS.esc(p.id) + '</td><td>' + MGS.esc(p.nome) + '</td></tr>'
      ).join('')
      painel.innerHTML = lista.length
        ? MGS.table(['Código', 'Produto'], linhas)
        : MGS.empty('Nenhum produto cadastrado')
    } catch {
      painel.textContent = 'Não foi possível consultar os produtos.'
    }
  }
})
```

Adicione o trecho antes de `MGS.start`. O objeto `painel` é capturado antes da consulta para que uma resposta tardia não escreva em outra rota.

## Opção 2 · Renderizar a página com Thymeleaf

Copie `base/css` para `src/main/resources/static/mgs/css` e `base/marca.svg` para `src/main/resources/static/mgs/marca.svg`. Copie [produtos.html](../exemplos/produtos.html) para `src/main/resources/templates/produtos.html`. Adicione este controlador no pacote de sua aplicação, ajustando a declaração de pacote. Os produtos são fictícios.

```java
package br.exemplo.portal;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProdutoController {
    public record Produto(long id, String nome, int quantidade) {}

    @GetMapping("/produtos")
    public String listar(Model model) {
        model.addAttribute("produtos", List.of(
            new Produto(1, "Monitor", 12),
            new Produto(2, "Teclado", 30)
        ));
        return "produtos";
    }
}
```

Acesse `/produtos` no contexto da aplicação. O exemplo utiliza `th:each` e `th:text` para montar a tabela no servidor. Ele reutiliza a aparência do painel sem inicializar o roteador. O script `js/app.js` recriaria o conteúdo de `main` se fosse carregado nessa página.

Ao expandir esta opção, extraia o menu e o cabeçalho para fragmentos e use `th:href` para as rotas MVC. Integre a identidade do usuário autenticado e aplique as permissões no servidor. Revise a política de CSRF do projeto antes de adicionar operações de escrita.
