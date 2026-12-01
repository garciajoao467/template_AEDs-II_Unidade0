# 🚀 COLA RÁPIDA — PROVA 3 DE AEDs II (Java p/ quem sabe Python)

> **Deixe este arquivo e o [`FLUXOGRAMA_DECISAO.md`](./FLUXOGRAMA_DECISAO.md) abertos no VS Code durante a prova!**
> 💡 **Atalhos automáticos no VS Code:** copie a pasta `.vscode` deste repositório para a pasta da prova, digite **`cola`** dentro de qualquer `.java` e aperte `Ctrl + Espaço`!

---

## 🗺️ 1. Onde está cada coisa neste repositório?

| Se cair na prova... | Abra este arquivo |
| :--- | :--- |
| **ABB limpa** (`inserir`, `pesquisar`, `remover`, caminhamentos) | `src/arvore/ABB.java` |
| **Qualquer questão customizada em ABB** (nível, irmão, distância, espelho, `Predicate`, `Function`, `Supplier`, `Consumer`, `BiPredicate`, `ehAVL`, etc.) | `src/arvore/ABBReceitasProva.java` |
| **AVL** (`altura`, `fatorBalanceamento`, rotações simples e duplas) | `src/arvore/AVL.java` e `src/arvore/No.java` |
| **Tabela Hash com Rehash Linear/Quadrático** (`Entrada[]`, `isValid`, `qtdeColisoes`, converter Hash ↔ ABB) | `src/hash/TabelaHashAberta.java` |
| **Tabela Hash com Vetor de ABBs** (`ABB[]`, `qtdeColisoes`, `contemDuplicatas`) | `src/hash/TabelaHashEncadeada.java` |
| **Tabela Hash Matriz** (`Entrada[][]`, `removerQuemNaoAtende`) | `src/hash/TabelaHashMatriz.java` |
| **Lista Encadeada Flexível** (`Celula<T>`, `Lista<E>`, `obterMaior`) | `src/lista/Lista.java` |
| **Ler `.txt` com `;`**, criar `Comparator`, `Comparable`, `equals`, `hashCode` e `QuickSort<T>` | `src/modelo_prova/GuiaPraticoProva.java` e `ProdutoEvento.java` |

---

## 🧠 2. Entendendo Genéricos `<K, V>`, `<T>`, `<E>` (O que travou na Prova 1!)

No Python, os tipos são invisíveis: `def inserir(self, chave, item):`.
No Java, quando uma classe quer funcionar para **qualquer tipo de objeto**, ela coloca "apelidos" entre `< >` no nome da classe:

- `public class ABB<K, V>`
  - **`K` (Key / Chave):** o tipo do código usado para organizar e buscar (ex: `Integer`, `String`).
  - **`V` (Value / Item):** o tipo do objeto guardado dentro do nó (ex: `Ingresso`, `Produto`, `Funcionario`).
- `public class Lista<E>` ou `Celula<T>`:
  - **`E` / `T` (Elemento / Tipo):** o tipo guardado na lista (ex: `Lista<K>` = lista de chaves; `Lista<Produto>` = lista de produtos).

### ⚠️ REGRA DE OURO: NUNCA use `<`, `>`, `<=`, `>=` ou `==` em tipos genéricos (`K`, `V`, `T`)!
Em Python você faz `if a < b:` ou `if a == b:`. Em Java, `K`, `V` e `T` são objetos, então `<` **NÃO COMPILA** e `==` compara endereço de memória (dá bug!).

Use **SEMPRE** uma destas 3 formas (olhe o enunciado para saber qual):

| Situação no enunciado | Como escrever em Java | Equivalente em Python |
| :--- | :--- | :--- |
| **1. Comparar chaves `K` na ABB** (ou quando tem `Comparator comparador`) | `comparador.compare(a, b) < 0`  *(a menor que b)*<br>`comparador.compare(a, b) > 0`  *(a maior que b)*<br>`comparador.compare(a, b) == 0` *(a igual a b)* | `a < b`<br>`a > b`<br>`a == b` |
| **2. Enunciado pede `compareTo`** (tipo `Comparable`) | `a.compareTo(b) < 0` *(menor)*<br>`a.compareTo(b) > 0` *(maior)*<br>`a.compareTo(b) == 0` *(igual)* | `a < b`<br>`a > b`<br>`a == b` |
| **3. Enunciado pede igualdade de itens/chaves (`equals`)** | `a.equals(b)` *(ou `a != null && a.equals(b)`)* | `a == b` |

> 💡 **Macete mental infalível para `compare` e `compareTo`:**
> Imagine trocar o `.compare(a, b)` pelo sinal que você quer em relação ao **`0`**:
> - Quer saber se `a < b`?  ➔ `comparador.compare(a, b) < 0`
> - Quer saber se `a <= b`? ➔ `comparador.compare(a, b) <= 0`
> - Quer saber se `a > b`?  ➔ `comparador.compare(a, b) > 0`
> - Quer saber se `a == b`? ➔ `comparador.compare(a, b) == 0`

---

## ⚡ 3. As 5 Interfaces Funcionais da Professora Isabela (`java.util.function.*`)

A professora adora passar funções por parâmetro! Em Python você simplesmente chama `func(item)`. Em Java, cada tipo de função tem um **nome de método próprio** para ser executada!

Se precisar importar no topo do arquivo, basta 1 linha que libera todas elas:
```java
import java.util.function.*;
```

| Tipo do Parâmetro | O que ela faz (Python) | Como CHAMAR dentro da ABB/Hash | Como PASSAR lá no `App.java` (Lambda) |
| :--- | :--- | :--- | :--- |
| **`Predicate<V> cond`** | Recebe 1 item `V`, devolve `boolean` (`True`/`False`) | `if (cond.test(no.getItem()))` | `arvore.filtrar(p -> p.getPreco() > 50.0)` |
| **`BiPredicate<V, V> crit`** | Recebe 2 itens `(a, b)`, devolve `boolean` | `if (crit.test(no1.getItem(), no2.getItem()))` | `arvore.verificarEquivalencia(outra, (a, b) -> a.getCodigo() == b.getCodigo())` |
| **`Function<V, Double> ext`** | Recebe `V`, extrai/calcula um `Double` (ou `Integer`) | `double val = ext.apply(no.getItem());` | `arvore.verificarHierarquia(f -> f.getSalario())` |
| **`Consumer<V> acao`** | Recebe `V`, executa algo e não retorna nada (`void`) | `acao.accept(no.getItem());` | `arvore.aplicarEmOrdem(item -> System.out.println(item))` |
| **`Supplier<V> padrao`** | Não recebe nada `()`, fabrica e devolve um `V` padrão | `return padrao.get();` | `arvore.obterSucessorOuPadrao(300, () -> new Faixa("Sem faixa", 0))` |

---

## 💣 4. As 5 Pegadinhas do Java na Hora da Prova (Salva-Vidas!)

### Pegadinha 1: Criar um vetor de tipo genérico `V[]`
Se o método retorna `public V[] minMaxProduto(...)`:
```java
// ❌ ERRADO (Não compila em Java: "Cannot create a generic array of V"):
V[] resposta = new V[2];

// ✅ CERTO (Cria Object[] e faz cast para V[]):
@SuppressWarnings("unchecked")
V[] resposta = (V[]) new Object[2];
resposta[0] = menorItem;
resposta[1] = maiorItem;
return resposta;
```
E se precisar criar vetor de outra classe genérica (ex: na `TabelaHash`):
```java
this.tabela = (Entrada<K, V>[]) new Entrada[tam];
// ou vetor de ABB:
this.tabela = (ABB<K, V>[]) new ABB[tam];
```

### Pegadinha 2: Lançar exceções SEM sofrer com `import`
Quando o enunciado diz *"Caso a árvore esteja vazia ou a chave não exista, uma exceção adequada deve ser lançada"*:
- **`IllegalStateException`** e **`IllegalArgumentException`** já vêm embutidas no Java (**NÃO precisam de `import` nenhum!**):
```java
if (vazia()) {
    throw new IllegalStateException("A árvore está vazia!");
}
if (no == null) {
    throw new IllegalArgumentException("Chave não encontrada!"); // ou NoSuchElementException (import java.util.NoSuchElementException;)
}
```

### Pegadinha 3: Nome dos métodos de `No<K, V>` e `Entrada<K, V>`
Olhe SEMPRE o quadrinho de código que a professora coloca no enunciado!
- Em algumas questões, o `No<K, V>` tem `getEsquerda()` / `getDireita()`. Em outras, tem `getEsq()` / `getDir()`!
- Em algumas questões, a `Entrada<K, V>` tem `getItem()`. Em outras, tem `getValor()`!
- Em algumas questões, a `Lista<E>` ou `ABB` tem `getTamanho()`. Em outras, tem `tamanho()`!

### Pegadinha 4: "Proibido adicionar parâmetros ou variáveis globais!"
Quase toda questão de árvore exige **dois métodos**:
1. O método `public` (que o usuário chama sem conhecer o `No` interno): verifica se `vazia()` e chama o recursivo passando `this.raiz`.
2. O método `private ...Rec(No<K, V> no, ...)`: faz a recursão de verdade!

Se precisar devolver **duas coisas ao mesmo tempo** na recursão sem criar atributo global:
- Devolva um vetor `new int[]{contMenores, contMaiores}` (Ex. 2 Lista 1)
- Devolva `(V[]) new Object[]{menor, maior}` (Ex. 2 Lista 2)
- Use um número negativo especial como código de falha: ex: `-2` quando subárvore não é AVL em `alturaSeAVLRec` (Ex. 3 Lista 1) ou `-1` quando caminho falhou (Ex. 6 Lista 2).

### Pegadinha 5: `Comparador` customizado em 3 linhas
Se a prova pedir para criar uma classe `ComparadorPorNome` ou `ComparadorPorValor` (igual na Prova 1):
```java
import java.util.Comparator;

public class ComparadorPorNome implements Comparator<Ingresso> {
    @Override
    public int compare(Ingresso a, Ingresso b) {
        // Para String:
        int cmp = a.getNome().compareToIgnoreCase(b.getNome());
        if (cmp != 0) return cmp; // se já desempatou, retorna!

        // Para double: Double.compare(x, y) | Para int: Integer.compare(x, y) | Para LocalDate: x.compareTo(y)
        return Double.compare(a.getPreco(), b.getPreco());
    }
}
```

---

## 🌳 5. Os 3 Moldes Universais de Recursão em ABB

Qualquer questão de ABB na prova cai em **UM** destes 3 moldes:

### Molde A — Buscar UMA chave `K` (Caminha só para 1 lado, usa `comparador.compare`)
> *Usado em: `pesquisar`, `nivel(K chave)`, `obterIrmao(K chave)`, `obterSucessorOuPadrao`, `obterDistancia`.*
```java
private int exemploBuscaChaveRec(No<K, V> no, K chave) {
    if (no == null) {
        throw new IllegalArgumentException("Chave não encontrada!");
    }
    int cmp = comparador.compare(chave, no.getChave());
    if (cmp == 0) {
        return 0; // Achou o nó!
    } else if (cmp < 0) {
        return 1 + exemploBuscaChaveRec(no.getEsquerda(), chave); // Vai SÓ pra esquerda
    } else {
        return 1 + exemploBuscaChaveRec(no.getDireita(), chave);  // Vai SÓ pra direita
    }
}
```

### Molde B — Olhar TODOS os itens `V` da árvore (Caminha para os 2 lados!)
> *Usado quando a condição é sobre o **item `V`** (que não está ordenado na ABB!), contar folhas, somar, filtrar, `Predicate<V>`, `Function<V, Double>`, `Comparator<V>`.*
```java
private int exemploVasculharTudoRec(No<K, V> no, Predicate<V> cond) {
    if (no == null) {
        return 0; // Caso base: nó vazio soma 0 (ou true se for booleano!)
    }

    int contaAtual = cond.test(no.getItem()) ? 1 : 0;

    return contaAtual
         + exemploVasculharTudoRec(no.getEsquerda(), cond)
         + exemploVasculharTudoRec(no.getDireita(), cond);
}
```

### Molde C — Comparar DUAS árvores ao mesmo tempo (`no1` e `no2`)
> *Usado em: `ehVequivalente`, `verificarEquivalencia`, `verificarEspelho`, `saoIdenticas`.*
```java
private boolean compararDuasRec(No<K, V> no1, No<K, V> no2) {
    if (no1 == null && no2 == null) return true;  // Ambas acabaram juntas -> IGUAIS!
    if (no1 == null || no2 == null) return false; // Só uma acabou -> ESTRUTURAS DIFERENTES!

    // Para árvores normais: esq com esq, dir com dir.
    // (Se for ESPELHO: troque para no1.getEsq com no2.getDir e no1.getDir com no2.getEsq!)
    return no1.getItem().equals(no2.getItem())
        && compararDuasRec(no1.getEsquerda(), no2.getEsquerda())
        && compararDuasRec(no1.getDireita(), no2.getDireita());
}
```

---

## ⚖️ 6. Resumo Relâmpago: AVL e Tabela Hash

### Rotações AVL (`FB = altura(esq) - altura(dir)`)
- **Nó folha** tem altura `0`; **`null`** tem altura `-1`; **pai** tem `1 + Math.max(altEsq, altDir)`.
- Desbalanceou quando `FB == +2` (esquerda pesada) ou `FB == -2` (direita pesada):
  1. **Linha Esquerda-Esquerda** (`pai +2` e `filhoEsq >= 0`) ➔ **Rotação Simples à Direita**
  2. **Joelho Esquerda-Direita** (`pai +2` e `filhoEsq < 0`) ➔ **Rotação Dupla Esquerda-Direita** (filho p/ esq, pai p/ dir)
  3. **Linha Direita-Direita** (`pai -2` e `filhoDir <= 0`) ➔ **Rotação Simples à Esquerda**
  4. **Joelho Direita-Esquerda** (`pai -2` e `filhoDir > 0`) ➔ **Rotação Dupla Direita-Esquerda** (filho p/ dir, pai p/ esq)

### Tabela Hash — Cuidados Essenciais
1. **Endereçamento Aberto (`Entrada<K, V>[] tabela` com `boolean valid`)**:
   - Quando percorre a tabela inteira (`for (int i = 0; i < tabela.length; i++)`), **SEMPRE** cheque os dois:
     `if (tabela[i] != null && tabela[i].isValid())`!
   - Como saber se `tabela[i]` sofreu colisão na inserção?
     Basta testar: `if (funcaoHash(tabela[i].getChave(), 0) != i) colisoes++;`!
2. **Encadeamento Separado com Vetor de ABBs (`ABB<K, V>[] tabela`)**:
   - Cada posição `tabela[i]` já é uma `ABB` inicializada no construtor!
   - Quantas colisões ocorreram em `tabela[i]`? Se `!tabela[i].vazia()`, ocorreram `tabela[i].getTamanho() - 1` colisões (o 1º elemento entrou na raiz sem colidir; todos os demais colidiram naquela posição!).
