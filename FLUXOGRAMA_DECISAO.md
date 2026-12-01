# 🧭 FLUXOGRAMA DE DECISÃO — Bateu o Olho no Enunciado ➔ Resolveu!

> **Como usar os atalhos mágicos (`cola_...`) na pasta da prova:**
> 1. Quando baixar o `.zip` da prova e extrair numa pasta, **copie a pasta `.vscode` deste repositório para dentro da pasta da prova** (ou no VS Code vá em `File -> Add Folder to Workspace...` e adicione a pasta da prova junto com esta).
> 2. Dentro de qualquer arquivo `.java`, digite **`cola`** e aperte **`Ctrl + Espaço`**: vai abrir um menu com os **12 esqueletos prontos**! Aperte `Enter` e use `Tab` para pular de campo em campo.

---

## Passo 1: Olhe a ASSINATURA do método pedido na prova!

```mermaid
flowchart TD
    A["Olhe a classe onde você vai programar"] --> B{"É na classe ABB<K, V>?"}
    A --> C{"É na classe TabelaHash<K, V>?"}
    A --> D{"É na classe AVL ou pergunta se é AVL?"}

    B -->|Sim| B1{"Olhe os PARÂMETROS do método!"}
    B1 -->|"Recebe K chave (ou ch1, ch2)"| M1["🎯 MOLDE A: Busca por Chave K\n(digite cola_abb_chave)\nDesce SÓ p/ 1 lado com comparador.compare!"]
    B1 -->|"Recebe Predicate, Function,\nConsumer ou Comparator<V>"| M2["🎯 MOLDE B: Vasculhar Tudo\n(digite cola_abb_tudo ou cola_abb_todos_bool)\nDesce p/ ESQUERDA e DIREITA!"]
    B1 -->|"Recebe outra ABB<K, V>"| M3["🎯 MOLDE C: Duas Árvores\n(digite cola_abb_duas)\nCaminha junto em no1 e no2!"]
    B1 -->|"Retorna uma nova ABB<K, V>"| M4["🎯 MOLDE NOVA ABB\n(digite cola_abb_nova)\nInsere em Pré-Ordem!"]

    C -->|Sim| C1{"Olhe o atributo 'tabela' da classe!"}
    C1 -->|"Entrada<K, V>[] tabela\n(Vetor simples)"| H1[" Endereçamento Aberto\n(digite cola_hash_aberta)\nCheque: tabela[i] != null && tabela[i].isValid()"]
    C1 -->|"ABB<...>[] tabela\n(Vetor de árvores)"| H2[" Encadeamento em ABB\n(digite cola_hash_abb)\nCheque: !tabela[i].vazia()"]
    C1 -->|"Entrada<K, V>[][] tabela\n(Matriz 2D)"| H3[" Matriz de Compartimentos\nVeja TabelaHashMatriz.java (2 loops for i, j)"]

    D -->|Sim| D1["Veja AVL.java (rotações)\nou ehAVL() em ABBReceitasProva.java"]
```

---

## Passo 2: Tabela "Caiu Isso ➔ Copie Desta Receita Pronta"

Abra `src/arvore/ABBReceitasProva.java` (ou os arquivos de `src/hash/`) e aperte `Ctrl + F`:

| O enunciado pede para... | Método pronto para consultar | Atalho no VS Code |
| :--- | :--- | :--- |
| Contar folhas / nós que atendem `Predicate<V>` | `contarFolhasSe` | `cola_abb_tudo` |
| Saber se **todos** atendem `Predicate<V>` (parando na 1ª falha) | `todosSatisfazem` | `cola_abb_todos_bool` |
| Maior caminho até uma folha atendendo `Predicate<V>` | `qtdeNosMaiorCaminhoAtendeCondicao` | *(copie de `ABBReceitasProva`)* |
| Criar nova ABB só com quem atende `Predicate<V>` | `filtrar` | `cola_abb_nova` |
| Executar ação em ordem crescente (`Consumer<V>`) | `aplicarEmOrdem` | *(copie de `ABBReceitasProva`)* |
| Validar pai ≥ filhos extraindo número (`Function<V, Double>`) | `verificarHierarquia` | `cola_abb_todos_bool` |
| Achar menor e maior cálculo retornando vetor `V[]` | `minMaxProduto` | `cola_vetor_generico` |
| Achar próxima chave maior ou devolver padrão (`Supplier<V>`) | `obterSucessorOuPadrao` | *(copie de `ABBReceitasProva`)* |
| Contar itens menores e maiores com `Comparator<V>` | `contarMenoresMaiores` | *(copie de `ABBReceitasProva`)* |
| Contar filhos fora de ordem em relação ao pai (`Comparator<V>`) | `contarForaDeOrdem` | *(copie de `ABBReceitasProva`)* |
| Descobrir o **nível** de uma chave `K` | `nivel` | `cola_abb_chave` |
| Descobrir o **irmão** de uma chave `K` | `obterIrmao` | *(copie de `ABBReceitasProva`)* |
| Calcular **distância** (nós entre `chave1` e `chave2`) | `obterDistancia` | *(copie de `ABBReceitasProva`)* |
| Verificar se árvore é **estrita** (0 ou 2 filhos) | `verificarEstrita` | *(copie de `ABBReceitasProva`)* |
| Verificar se ABB está balanceada como **AVL** | `ehAVL` | *(copie de `ABBReceitasProva`)* |
| Verificar se ABB é **perfeita** | `ehPerfeita` | *(copie de `ABBReceitasProva`)* |
| Comparar duas árvores (`BiPredicate`, `V-equivalente`, `espelho`, `subárvore`) | `verificarEquivalencia` / `ehVequivalente` / `verificarEspelho` / `verificarSubarvore` | `cola_abb_duas` |
| Transformar `ABB<K, Lista<V>>` pegando o maior de cada lista | `extrairMaiores` + `Lista.obterMaior` | `cola_lista_loop` |
| Contar **colisões** na Tabela Hash | `TabelaHashAberta.qtdeColisoes` ou `TabelaHashEncadeada.qtdeColisoes` | `cola_hash_aberta` / `cola_hash_abb` |
| Converter **Hash ➔ ABB** ou **ABB ➔ Hash** | Construtor `ABBReceitasProva(hash)` / `TabelaHashAberta(abb)` | `cola_hash_aberta` |
| Achar chaves com valor repetido na Hash (`Lista<K>`) | `TabelaHashEncadeada.contemDuplicatas` | `cola_hash_abb` |
| Remover da Hash quem não atende `Predicate<V>` | `TabelaHashMatriz.removerQuemNaoAtende` | *(copie de `TabelaHashMatriz`)* |

---

## Passo 3: Checklist de 30 Segundos Antes de Entregar (Zero Erro de Compilação!)

1. **Olhou os nomes exatos dos getters no enunciado da prova?**
   - Na prova está `no.getEsquerda()` ou `no.getEsq()`?
   - Na `Entrada` está `getItem()` ou `getValor()`?
   - Na `Lista`/`ABB` está `getTamanho()` ou `tamanho()`?
2. **Usou `==`, `<` ou `>` em tipo genérico `K`, `V` ou `T`?**
   - Se sim, **TROQUE NA HORA**:
     - Chave `K` na ABB ➔ `comparador.compare(ch1, ch2) < 0` (ou `> 0`, `== 0`)
     - Igualdade de item `V` ➔ `item1.equals(item2)`
     - Ordem de `Comparable` ➔ `item1.compareTo(item2) > 0`
3. **Usou alguma interface funcional?** Confira o verbo certo:
   - `Predicate` / `BiPredicate` ➔ `.test(...)`
   - `Function` ➔ `.apply(...)`
   - `Consumer` ➔ `.accept(...)`
   - `Supplier` ➔ `.get()`
   - Faltou import no topo do arquivo? Digite `cola_imports` (`import java.util.function.*;`).
4. **O enunciado pediu exceção para árvore vazia ou chave inexistente?**
   - `if (vazia()) throw new IllegalStateException("Vazia!");`
   - `if (no == null) throw new IllegalArgumentException("Não encontrada!");`
