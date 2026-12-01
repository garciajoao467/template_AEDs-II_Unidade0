# Kit de Estudos e Consulta — AEDs II (Prova 3: ABB, AVL, Tabela Hash e Lista)

Repositório organizado com todas as estruturas genéricas em Java (`<K, V>`, `<T>`, `<E>`), receitas comentadas das listas de exercícios e tradução direta **Python ➔ Java**.

## 📌 Acesso Rápido na Prova

1. **[FLUXOGRAMA_DECISAO.md](./FLUXOGRAMA_DECISAO.md)** — **Bateu o olho no enunciado ➔ achou a solução!** Fluxograma por tipo de questão + como ativar os 12 atalhos `cola_...` do VS Code (`.vscode/java.code-snippets`).
2. **[COLA_RAPIDA_PROVA3.md](./COLA_RAPIDA_PROVA3.md)** — Resumo de Genéricos (`Comparator`, `Comparable`, `equals`), tabela das 5 interfaces funcionais (`Predicate`, `BiPredicate`, `Function`, `Consumer`, `Supplier`), pegadinhas do Java e moldes de recursão.
3. **[Guia_Java_vs_Python.md](./Guia_Java_vs_Python.md)** — Sintaxe básica do Java comparada com Python (`for`, `if`, arrays, classes, `Scanner`).

## 📂 Estrutura do Código (`src/`)

- **`src/arvore/`**
  - `IMapeamento.java` — Interface `<K, V>` padrão da disciplina.
  - `No.java` — Nó genérico `<K, V>` com suporte a ABB e AVL (`altura` e `fatorBalanceamento`).
  - `ABB.java` — Árvore Binária de Busca enxuta e completa (`inserir`, `pesquisar`, `remover`, caminhamentos).
  - `AVL.java` — Árvore AVL com balanceamento automático e as 4 rotações documentadas.
  - `ABBReceitasProva.java` — **Todas as questões das listas de ABB/Hash resolvidas e comentadas!**
- **`src/hash/`**
  - `Entrada.java` — Par chave-valor com controle de remoção lógica (`valid`).
  - `TabelaHashAberta.java` — Rehash linear/quadrático (`Entrada<K, V>[]`), `qtdeColisoes()`, conversão ABB ↔ Hash.
  - `TabelaHashEncadeada.java` — Encadeamento separado com vetor de ABBs (`ABB<K, V>[]`), `qtdeColisoes()`, `contemDuplicatas()`.
  - `TabelaHashMatriz.java` — Matriz de compartimentos (`Entrada<K, V>[][]`), `removerQuemNaoAtende(Predicate<V>)`.
- **`src/lista/`**
  - `Celula.java` e `Lista.java` — Lista encadeada flexível com sentinela e `obterMaior()`.
- **`src/modelo_prova/`**
  - `ProdutoEvento.java` — Classe modelo com `Comparable`, `equals` e `hashCode`.
  - `GuiaPraticoProva.java` — Leitura de `.txt` com `;`, classes `Comparator` e exemplos práticos de Lambdas.
  - `QuickSortGenerico.java` — `QuickSort<T>` genérico com `Comparator<T>`.
- **`src/App.java`** — Menu interativo + bateria automática de testes de todas as estruturas.

## ▶️ Como Compilar e Testar no Terminal

```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp bin App --test
```
