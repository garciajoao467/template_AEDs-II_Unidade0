package arvore;

import hash.TabelaHashAberta;
import lista.Lista;

import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * BANCO DE RECEITAS DE PROVA - TODAS AS QUESTÕES DAS LISTAS DE ABB E HASH!
 *
 * DICA DE USO NA PROVA:
 * Aperte Ctrl + F neste arquivo e busque por palavras-chave do enunciado:
 * - "Predicate"      -> contarFolhasSe, todosSatisfazem, filtrar, qtdeNosMaiorCaminhoAtendeCondicao
 * - "BiPredicate"    -> verificarEquivalencia
 * - "Function"       -> verificarHierarquia, minMaxProduto
 * - "Consumer"       -> aplicarEmOrdem
 * - "Supplier"       -> obterSucessorOuPadrao
 * - "Comparator<V>"  -> contarMenoresMaiores, contarForaDeOrdem
 * - "distancia"      -> obterDistancia
 * - "irmao" / "nivel"-> obterIrmao, nivel
 * - "espelho"        -> verificarEspelho, verificarSubarvore, ehVequivalente
 * - "estrita" / "AVL"-> verificarEstrita, ehAVL, ehPerfeita
 * - "TabelaHash"     -> construtor ABB(TabelaHashAberta), exportarParaMapa, coletarChavesPorItem
 */
public class ABBReceitasProva<K, V> extends ABB<K, V> {

    public ABBReceitasProva() {
        super();
    }

    public ABBReceitasProva(Comparator<K> comparador) {
        super(comparador);
    }

    /**
     * LISTA 2 - EXERCÍCIO 7:
     * Construtor que recebe uma TabelaHash (rehash quadrático) e cria uma ABB
     * sem remover entradas da hash e sem usar getters/setters de atributos privados.
     */
    public ABBReceitasProva(TabelaHashAberta<K, V> tabelaHash) {
        super();
        if (tabelaHash == null || tabelaHash.vazia()) {
            throw new IllegalArgumentException("Tabela hash nula ou vazia!");
        }
        tabelaHash.copiarEntradasParaABB(this);
    }

    // =========================================================================
    // BLOCO 1: PROPRIEDADES ESTRUTURAIS DA ÁRVORE (Estrita, AVL, Perfeita)
    // =========================================================================

    /**
     * LISTA 1 - EXERCÍCIO 1:
     * Verifica se a árvore é ESTRITA (todo nó tem exatamente 0 ou 2 filhos; nenhum tem só 1 filho).
     */
    public boolean verificarEstrita() {
        return verificarEstritaRec(this.raiz);
    }

    private boolean verificarEstritaRec(No<K, V> no) {
        if (no == null) {
            return true; // Árvore vazia é estrita
        }
        // Nó folha (0 filhos) -> válido!
        if (no.getEsquerda() == null && no.getDireita() == null) {
            return true;
        }
        // Nó com 2 filhos -> ambos os lados precisam ser estritos!
        if (no.getEsquerda() != null && no.getDireita() != null) {
            return verificarEstritaRec(no.getEsquerda()) && verificarEstritaRec(no.getDireita());
        }
        // Sobrou o caso de ter APENAS 1 filho -> NÃO é estrita!
        return false;
    }

    /**
     * LISTA 1 - EXERCÍCIO 3:
     * Verifica se esta ABB é uma AVL válida (para todo nó, |altEsq - altDir| <= 1).
     * Truque sem variável global: o método recursivo retorna a altura real (>= -1) se for AVL,
     * ou retorna -2 como código de erro se encontrar qualquer nó desbalanceado!
     */
    public boolean ehAVL() {
        return alturaSeAVLRec(this.raiz) != -2;
    }

    private int alturaSeAVLRec(No<K, V> no) {
        if (no == null) {
            return -1; // Altura de nó nulo por convenção é -1
        }

        int altEsq = alturaSeAVLRec(no.getEsquerda());
        if (altEsq == -2) return -2; // Já falhou na esquerda, propaga erro

        int altDir = alturaSeAVLRec(no.getDireita());
        if (altDir == -2) return -2; // Já falhou na direita, propaga erro

        if (Math.abs(altEsq - altDir) > 1) {
            return -2; // Desbalanceou neste nó!
        }

        return 1 + Math.max(altEsq, altDir);
    }

    /**
     * LISTA 1 - EXERCÍCIO 14:
     * Verifica se a ABB é PERFEITA (todos os nós internos têm 2 filhos e todas as folhas estão no mesmo nível).
     */
    public boolean ehPerfeita() {
        int nivelFolhas = profundidadeEsquerdaRec(this.raiz);
        return ehPerfeitaRec(this.raiz, nivelFolhas, 0);
    }

    private int profundidadeEsquerdaRec(No<K, V> no) {
        if (no == null) return -1;
        return 1 + profundidadeEsquerdaRec(no.getEsquerda());
    }

    private boolean ehPerfeitaRec(No<K, V> no, int nivelFolhas, int nivelAtual) {
        if (no == null) {
            return true;
        }
        // Se é folha, precisa estar exatamente no mesmo nível da folha mais à esquerda
        if (no.getEsquerda() == null && no.getDireita() == null) {
            return nivelAtual == nivelFolhas;
        }
        // Se tem apenas 1 filho, não é perfeita
        if (no.getEsquerda() == null || no.getDireita() == null) {
            return false;
        }
        // Tem 2 filhos: verifica os dois aumentando nivelAtual + 1
        return ehPerfeitaRec(no.getEsquerda(), nivelFolhas, nivelAtual + 1)
                && ehPerfeitaRec(no.getDireita(), nivelFolhas, nivelAtual + 1);
    }

    // =========================================================================
    // BLOCO 2: BUSCA DE CAMINHO, NÍVEL, IRMÃO, SUCESSOR E DISTÂNCIA
    // =========================================================================

    /**
     * LISTA 1 - EXERCÍCIO 5:
     * Retorna o nível de uma chave (raiz = 0, filhos = 1...).
     * Se árvore vazia -> retorna -1. Se chave não encontrada -> lança exceção!
     */
    public int nivel(K chave) {
        if (vazia()) {
            return -1;
        }
        return nivelRec(this.raiz, chave);
    }

    private int nivelRec(No<K, V> no, K chave) {
        if (no == null) {
            throw new NoSuchElementException("Chave não encontrada na ABB: " + chave);
        }

        int cmp = comparador.compare(chave, no.getChave());
        if (cmp == 0) {
            return 0;
        } else if (cmp < 0) {
            return 1 + nivelRec(no.getEsquerda(), chave);
        } else {
            return 1 + nivelRec(no.getDireita(), chave);
        }
    }

    /**
     * LISTA 1 - EXERCÍCIO 16:
     * Retorna o item do nó IRMÃO da chave informada (mesmo pai).
     * Lança exceção se: vazia, chave é a raiz, chave não existe, ou nó não tem irmão.
     */
    public V obterIrmao(K chave) {
        if (vazia()) {
            throw new IllegalStateException("Árvore vazia!");
        }
        if (comparador.compare(chave, this.raiz.getChave()) == 0) {
            throw new IllegalArgumentException("A chave informada é a raiz e não possui irmão!");
        }
        return obterIrmaoRec(this.raiz, chave);
    }

    private V obterIrmaoRec(No<K, V> pai, K chave) {
        int cmp = comparador.compare(chave, pai.getChave());

        if (cmp < 0) {
            No<K, V> filhoEsq = pai.getEsquerda();
            if (filhoEsq == null) {
                throw new NoSuchElementException("Chave não encontrada: " + chave);
            }
            // Verifica se o filho esquerdo já é a chave procurada
            if (comparador.compare(chave, filhoEsq.getChave()) == 0) {
                if (pai.getDireita() == null) {
                    throw new NoSuchElementException("O nó encontrado não possui irmão!");
                }
                return pai.getDireita().getItem();
            }
            return obterIrmaoRec(filhoEsq, chave);
        } else {
            No<K, V> filhoDir = pai.getDireita();
            if (filhoDir == null) {
                throw new NoSuchElementException("Chave não encontrada: " + chave);
            }
            // Verifica se o filho direito já é a chave procurada
            if (comparador.compare(chave, filhoDir.getChave()) == 0) {
                if (pai.getEsquerda() == null) {
                    throw new NoSuchElementException("O nó encontrado não possui irmão!");
                }
                return pai.getEsquerda().getItem();
            }
            return obterIrmaoRec(filhoDir, chave);
        }
    }

    /**
     * LISTA 2 - EXERCÍCIO 3:
     * Retorna a quantidade de nós/arestas existentes entre duas chaves na ABB.
     * Se alguma das chaves não existir, lança exceção.
     *
     * TRUQUE GENIAL SEM CRIAR OUTRO MÉTODO:
     * - Quando ch1 e ch2 são menores que `no`, o ancestral comum está na ESQUERDA.
     * - Quando ch1 e ch2 são maiores que `no`, o ancestral comum está na DIREITA.
     * - Quando elas se separam em `no` (ancestral comum mais baixo - LCA):
     *   chamamos `obterDistanciaRec(ch1, ch1, no)` que, quando recebe chaves iguais,
     *   conta quantos passos existem de `no` até `ch1`!
     *
     * Obs: `passosAteCh1 + passosAteCh2` é a distância em arestas.
     * Se o enunciado pedir estritamente os nós INTERMEDIÁRIOS (excluindo as duas pontas),
     * basta subtrair 1 quando ch1 != ch2 (veja o comentário no retorno!).
     */
    public int obterDistancia(K chave1, K chave2) {
        if (vazia()) {
            throw new IllegalStateException("Árvore vazia!");
        }
        // Garante que AMBAS existem (se alguma não existir, pesquisar já lança NoSuchElementException!)
        pesquisar(chave1);
        pesquisar(chave2);

        if (comparador.compare(chave1, chave2) == 0) {
            return 0;
        }
        return obterDistanciaRec(chave1, chave2, this.raiz);
    }

    private int obterDistanciaRec(K ch1, K ch2, No<K, V> no) {
        int cmp1 = comparador.compare(ch1, no.getChave());
        int cmp2 = comparador.compare(ch2, no.getChave());

        // Caso especial: quando passamos ch1 == ch2, estamos contando os passos de `no` até `ch1`!
        if (comparador.compare(ch1, ch2) == 0) {
            if (cmp1 == 0) return 0;
            return 1 + obterDistanciaRec(ch1, ch1, (cmp1 < 0) ? no.getEsquerda() : no.getDireita());
        }

        // Ambas menores que o nó atual -> desce para a esquerda
        if (cmp1 < 0 && cmp2 < 0) {
            return obterDistanciaRec(ch1, ch2, no.getEsquerda());
        }
        // Ambas maiores que o nó atual -> desce para a direita
        if (cmp1 > 0 && cmp2 > 0) {
            return obterDistanciaRec(ch1, ch2, no.getDireita());
        }

        // Aqui `no` é o Ancestral Comum Mais Baixo (LCA)!
        int dist1 = obterDistanciaRec(ch1, ch1, no);
        int dist2 = obterDistanciaRec(ch2, ch2, no);

        // Quantidade de nós estritamente ENTRE ch1 e ch2 = (dist1 + dist2 - 1).
        // (Se o professor considerar distância em arestas, use apenas `dist1 + dist2`).
        return (dist1 + dist2) - 1;
    }

    /**
     * LISTA 1 - EXERCÍCIO 12 (Uso de Supplier<V>):
     * Retorna o item do nó cuja chave é a MENOR entre todas as chaves MAIORES que `chave` (sucessor).
     * A `chave` não precisa existir na árvore. Se não houver chave maior, retorna `padrao.get()`.
     *
     * Em Python: `padrao()` -> Em Java: `padrao.get()`
     */
    public V obterSucessorOuPadrao(K chave, Supplier<V> padrao) {
        if (vazia()) {
            throw new IllegalStateException("Árvore vazia!");
        }
        No<K, V> sucessor = obterSucessorRec(this.raiz, chave);
        return (sucessor != null) ? sucessor.getItem() : padrao.get();
    }

    private No<K, V> obterSucessorRec(No<K, V> no, K chave) {
        if (no == null) {
            return null;
        }

        int cmp = comparador.compare(no.getChave(), chave);

        if (cmp > 0) {
            // A chave deste nó É MAIOR que a buscada! Ele é um ótimo candidato,
            // mas pode haver alguém menor ainda lá na esquerda dele:
            No<K, V> melhorNaEsquerda = obterSucessorRec(no.getEsquerda(), chave);
            return (melhorNaEsquerda != null) ? melhorNaEsquerda : no;
        } else {
            // A chave deste nó é <= à buscada, então o sucessor SÓ PODE estar na direita!
            return obterSucessorRec(no.getDireita(), chave);
        }
    }

    // =========================================================================
    // BLOCO 3: INTERFACES FUNCIONAIS (Predicate, Consumer, Function, BiPredicate)
    // =========================================================================

    /**
     * LISTA 1 - EXERCÍCIO 6 (Predicate<V>):
     * Conta quantas FOLHAS satisfazem `condicional.test(item)`.
     */
    public int contarFolhasSe(Predicate<V> condicional) {
        return contarFolhasSeRec(this.raiz, condicional);
    }

    private int contarFolhasSeRec(No<K, V> no, Predicate<V> condicional) {
        if (no == null) {
            return 0;
        }
        // É folha?
        if (no.getEsquerda() == null && no.getDireita() == null) {
            return condicional.test(no.getItem()) ? 1 : 0;
        }
        return contarFolhasSeRec(no.getEsquerda(), condicional)
                + contarFolhasSeRec(no.getDireita(), condicional);
    }

    /**
     * LISTA 1 - EXERCÍCIO 7 (Predicate<V> com curto-circuito):
     * Retorna true se TODOS os elementos satisfazem `condicional.test(item)`.
     * Interrompe imediatamente assim que achar um que não satisfaça!
     */
    public boolean todosSatisfazem(Predicate<V> condicional) {
        return todosSatisfazemRec(this.raiz, condicional);
    }

    private boolean todosSatisfazemRec(No<K, V> no, Predicate<V> condicional) {
        if (no == null) {
            return true;
        }
        if (!condicional.test(no.getItem())) {
            return false; // Para na hora!
        }
        // O `&&` do Java tem curto-circuito: se a esquerda der false, ele nem chama a direita!
        return todosSatisfazemRec(no.getEsquerda(), condicional)
                && todosSatisfazemRec(no.getDireita(), condicional);
    }

    /**
     * LISTA 2 - EXERCÍCIO 6 (Predicate<V> em caminho até folha):
     * Retorna a quantidade de nós no MAIOR caminho da raiz até uma folha em que TODOS os nós
     * atendem `condicao.test(item)`. Se vazia, retorna -1.
     */
    public int qtdeNosMaiorCaminhoAtendeCondicao(Predicate<V> condicao) {
        if (vazia()) {
            return -1;
        }
        return qtdeNosMaiorCaminhoRec(this.raiz, condicao);
    }

    private int qtdeNosMaiorCaminhoRec(No<K, V> no, Predicate<V> cond) {
        if (no == null || !cond.test(no.getItem())) {
            return -1; // Caminho inválido
        }

        // Se chegou numa folha e atendeu à condição, este caminho válido tem 1 nó (ela mesma)
        if (no.getEsquerda() == null && no.getDireita() == null) {
            return 1;
        }

        int esq = (no.getEsquerda() != null) ? qtdeNosMaiorCaminhoRec(no.getEsquerda(), cond) : -1;
        int dir = (no.getDireita() != null) ? qtdeNosMaiorCaminhoRec(no.getDireita(), cond) : -1;

        int maiorFilho = Math.max(esq, dir);
        return (maiorFilho == -1) ? -1 : 1 + maiorFilho;
    }

    /**
     * LISTA 1 - EXERCÍCIO 8 (Consumer<V>):
     * Percorre em ordem crescente de chaves aplicando `acao.accept(item)`.
     */
    public void aplicarEmOrdem(Consumer<V> acao) {
        if (vazia()) {
            throw new IllegalStateException("Árvore vazia!");
        }
        aplicarEmOrdemRec(this.raiz, acao);
    }

    private void aplicarEmOrdemRec(No<K, V> no, Consumer<V> acao) {
        if (no != null) {
            aplicarEmOrdemRec(no.getEsquerda(), acao);
            acao.accept(no.getItem());
            aplicarEmOrdemRec(no.getDireita(), acao);
        }
    }

    /**
     * LISTA 1 - EXERCÍCIO 9 (Predicate<V> criando nova ABB):
     * Cria e retorna uma nova ABB apenas com os elementos que satisfazem `condicional`.
     * Dica de ouro: percorrer em PRÉ-ORDEM (raiz -> esq -> dir) preserva ao máximo a estrutura da ABB original!
     */
    public ABB<K, V> filtrar(Predicate<V> condicional) {
        ABB<K, V> nova = new ABB<>(this.comparador);
        filtrarRec(this.raiz, condicional, nova);

        if (nova.vazia()) {
            throw new NoSuchElementException("Nenhum elemento satisfez a condição de filtro!");
        }
        return nova;
    }

    private void filtrarRec(No<K, V> no, Predicate<V> condicional, ABB<K, V> destino) {
        if (no != null) {
            if (condicional.test(no.getItem())) {
                destino.inserir(no.getChave(), no.getItem());
            }
            filtrarRec(no.getEsquerda(), condicional, destino);
            filtrarRec(no.getDireita(), condicional, destino);
        }
    }

    /**
     * LISTA 1 - EXERCÍCIO 11 (Function<V, Double>):
     * Verifica se em todo nó `extrator.apply(pai) >= extrator.apply(filho)`.
     */
    public boolean verificarHierarquia(Function<V, Double> extrator) {
        return verificarHierarquiaRec(this.raiz, extrator);
    }

    private boolean verificarHierarquiaRec(No<K, V> no, Function<V, Double> extrator) {
        if (no == null) {
            return true;
        }

        double valorPai = extrator.apply(no.getItem());

        if (no.getEsquerda() != null && valorPai < extrator.apply(no.getEsquerda().getItem())) {
            return false;
        }
        if (no.getDireita() != null && valorPai < extrator.apply(no.getDireita().getItem())) {
            return false;
        }

        return verificarHierarquiaRec(no.getEsquerda(), extrator)
                && verificarHierarquiaRec(no.getDireita(), extrator);
    }

    /**
     * LISTA 2 - EXERCÍCIO 2 (Duas Functions + Retorno de Array Genérico V[]):
     * Retorna `V[]` onde pos 0 = item de MENOR produto `ext.apply(v) * fat.apply(v)`
     * e pos 1 = item de MAIOR produto `ext.apply(v) * fat.apply(v)`.
     *
     * OLHA A PEGADINHA DO JAVA AQUI:
     * Você NÃO pode escrever `new V[2]`! Precisa fazer `(V[]) new Object[2]`!
     */
    public V[] minMaxProduto(Function<V, Double> extrator, Function<V, Integer> fator) {
        if (vazia()) {
            throw new IllegalStateException("Árvore vazia!");
        }
        return minMaxProdRec(this.raiz, extrator, fator);
    }

    @SuppressWarnings("unchecked")
    private V[] minMaxProdRec(No<K, V> no, Function<V, Double> ext, Function<V, Integer> fat) {
        V[] minMax = (V[]) new Object[2];
        minMax[0] = no.getItem(); // candidato a menor
        minMax[1] = no.getItem(); // candidato a maior

        double menorProd = ext.apply(minMax[0]) * fat.apply(minMax[0]);
        double maiorProd = menorProd;

        if (no.getEsquerda() != null) {
            V[] esq = minMaxProdRec(no.getEsquerda(), ext, fat);
            double prodEsqMin = ext.apply(esq[0]) * fat.apply(esq[0]);
            double prodEsqMax = ext.apply(esq[1]) * fat.apply(esq[1]);

            if (prodEsqMin < menorProd) {
                menorProd = prodEsqMin;
                minMax[0] = esq[0];
            }
            if (prodEsqMax > maiorProd) {
                maiorProd = prodEsqMax;
                minMax[1] = esq[1];
            }
        }

        if (no.getDireita() != null) {
            V[] dir = minMaxProdRec(no.getDireita(), ext, fat);
            double prodDirMin = ext.apply(dir[0]) * fat.apply(dir[0]);
            double prodDirMax = ext.apply(dir[1]) * fat.apply(dir[1]);

            if (prodDirMin < menorProd) {
                minMax[0] = dir[0];
            }
            if (prodDirMax > maiorProd) {
                minMax[1] = dir[1];
            }
        }

        return minMax;
    }

    // =========================================================================
    // BLOCO 4: COMPARATOR DE ITENS (Comparator<V>)
    // =========================================================================

    /**
     * LISTA 1 - EXERCÍCIO 2:
     * Retorna `int[2]` onde `[0]` = qtd itens menores que `item` e `[1]` = qtd itens maiores que `item`.
     * Como o comparador aqui compara ITENS (V) e não chaves (K), temos que visitar TODOS os nós!
     */
    public int[] contarMenoresMaiores(Comparator<V> compItens, V item) {
        return contarMenoresMaioresRec(this.raiz, compItens, item);
    }

    private int[] contarMenoresMaioresRec(No<K, V> no, Comparator<V> compItens, V item) {
        if (no == null) {
            return new int[]{0, 0};
        }

        int[] esq = contarMenoresMaioresRec(no.getEsquerda(), compItens, item);
        int[] dir = contarMenoresMaioresRec(no.getDireita(), compItens, item);

        int menores = esq[0] + dir[0];
        int maiores = esq[1] + dir[1];

        int cmp = compItens.compare(no.getItem(), item);
        if (cmp < 0) {
            menores++;
        } else if (cmp > 0) {
            maiores++;
        }

        return new int[]{menores, maiores};
    }

    /**
     * LISTA 1 - EXERCÍCIO 13:
     * Conta quantos nós estão "fora de ordem" em relação ao PAI segundo `compItens`:
     * - Filho esquerdo com item MAIOR que o pai (`comp.compare(filhoEsq, pai) > 0`)
     * - Filho direito com item MENOR que o pai (`comp.compare(filhoDir, pai) < 0`)
     */
    public int contarForaDeOrdem(Comparator<V> compItens) {
        return contarForaDeOrdemRec(this.raiz, compItens);
    }

    private int contarForaDeOrdemRec(No<K, V> no, Comparator<V> compItens) {
        if (no == null) {
            return 0;
        }

        int fora = 0;
        if (no.getEsquerda() != null && compItens.compare(no.getEsquerda().getItem(), no.getItem()) > 0) {
            fora++;
        }
        if (no.getDireita() != null && compItens.compare(no.getDireita().getItem(), no.getItem()) < 0) {
            fora++;
        }

        return fora
                + contarForaDeOrdemRec(no.getEsquerda(), compItens)
                + contarForaDeOrdemRec(no.getDireita(), compItens);
    }

    // =========================================================================
    // BLOCO 5: COMPARAÇÃO ENTRE DUAS ÁRVORES (Subárvore, Espelho, Equivalência)
    // =========================================================================

    /**
     * LISTA 1 - EXERCÍCIO 4:
     * Verifica se `subarvore` é uma subárvore exata desta árvore (mesma estrutura, chaves e itens).
     */
    public boolean verificarSubarvore(ABB<K, V> subarvore) {
        if (subarvore == null || subarvore.vazia()) {
            return true;
        }
        return localizarSubarvoreRec(this.raiz, subarvore.raiz);
    }

    private boolean localizarSubarvoreRec(No<K, V> atual, No<K, V> raizSub) {
        if (atual == null) {
            return false;
        }

        int cmp = comparador.compare(raizSub.getChave(), atual.getChave());
        if (cmp == 0) {
            return saoIdenticasRec(atual, raizSub);
        } else if (cmp < 0) {
            return localizarSubarvoreRec(atual.getEsquerda(), raizSub);
        } else {
            return localizarSubarvoreRec(atual.getDireita(), raizSub);
        }
    }

    private boolean saoIdenticasRec(No<K, V> no1, No<K, V> no2) {
        if (no1 == null && no2 == null) return true;
        if (no1 == null || no2 == null) return false;

        return comparador.compare(no1.getChave(), no2.getChave()) == 0
                && Objects.equals(no1.getItem(), no2.getItem())
                && saoIdenticasRec(no1.getEsquerda(), no2.getEsquerda())
                && saoIdenticasRec(no1.getDireita(), no2.getDireita());
    }

    /**
     * LISTA 1 - EXERCÍCIO 10 (BiPredicate<V, V>):
     * Duas árvores são equivalentes se têm o mesmo formato e `criterio.test(item1, item2)` é true em cada posição.
     */
    public boolean verificarEquivalencia(ABB<K, V> outra, BiPredicate<V, V> criterio) {
        if (outra == null) return false;
        return verificarEquivalenciaRec(this.raiz, outra.raiz, criterio);
    }

    private boolean verificarEquivalenciaRec(No<K, V> no1, No<K, V> no2, BiPredicate<V, V> criterio) {
        if (no1 == null && no2 == null) return true;
        if (no1 == null || no2 == null) return false;

        return criterio.test(no1.getItem(), no2.getItem())
                && verificarEquivalenciaRec(no1.getEsquerda(), no2.getEsquerda(), criterio)
                && verificarEquivalenciaRec(no1.getDireita(), no2.getDireita(), criterio);
    }

    /**
     * LISTA 2 - EXERCÍCIO 5:
     * Verifica se duas árvores são V-equivalentes (mesma hierarquia de itens usando `equals`).
     */
    public boolean ehVequivalente(ABB<K, V> outra) {
        if (outra == null) return false;
        return ehVequivalente(this.raiz, outra.raiz);
    }

    private boolean ehVequivalente(No<K, V> raiz1, No<K, V> raiz2) {
        if (raiz1 == null && raiz2 == null) return true;
        if (raiz1 == null || raiz2 == null) return false;

        return raiz1.getItem().equals(raiz2.getItem())
                && ehVequivalente(raiz1.getEsquerda(), raiz2.getEsquerda())
                && ehVequivalente(raiz1.getDireita(), raiz2.getDireita());
    }

    /**
     * LISTA 1 - EXERCÍCIO 15:
     * Verifica se `outra` é o ESPELHO desta ABB (esquerda de uma = direita da outra, mesmas chaves e itens).
     */
    public boolean verificarEspelho(ABB<K, V> outra) {
        if (outra == null) return false;
        return verificarEspelhoRec(this.raiz, outra.raiz);
    }

    private boolean verificarEspelhoRec(No<K, V> no1, No<K, V> no2) {
        if (no1 == null && no2 == null) return true;
        if (no1 == null || no2 == null) return false;

        // Repare no cruzamento: Esquerda de no1 com Direita de no2, e Direita de no1 com Esquerda de no2!
        return comparador.compare(no1.getChave(), no2.getChave()) == 0
                && no1.getItem().equals(no2.getItem())
                && verificarEspelhoRec(no1.getEsquerda(), no2.getDireita())
                && verificarEspelhoRec(no1.getDireita(), no2.getEsquerda());
    }

    // =========================================================================
    // BLOCO 6: MÉTODOS AUXILIARES PARA INTEGRAÇÃO COM LISTA E TABELA HASH
    // =========================================================================

    /**
     * LISTA 2 - EXERCÍCIO 9:
     * Quando cada nó de uma ABB guarda uma `Lista<E>`, retorna uma nova `ABB<K, E>`
     * mapeando cada chave `K` para o MAIOR elemento `E` da sua lista!
     */
    public static <K, E extends Comparable<E>> ABB<K, E> extrairMaiores(ABB<K, Lista<E>> arvoreDeListas) {
        ABB<K, E> resultado = new ABB<>(arvoreDeListas.getComparador());
        extrairMaioresRec(arvoreDeListas.raiz, resultado);
        return resultado;
    }

    private static <K, E extends Comparable<E>> void extrairMaioresRec(No<K, Lista<E>> atual, ABB<K, E> destino) {
        if (atual != null) {
            if (!atual.getItem().vazia()) {
                E maiorDaLista = atual.getItem().obterMaior();
                destino.inserir(atual.getChave(), maiorDaLista);
            }
            extrairMaioresRec(atual.getEsquerda(), destino);
            extrairMaioresRec(atual.getDireita(), destino);
        }
    }

    /**
     * Usado no Exercício 8 da Lista de Hash (caso a ABB não tenha getTamanho()).
     */
    public int contarNos() {
        return contarNosRec(this.raiz);
    }

    private int contarNosRec(No<K, V> no) {
        if (no == null) return 0;
        return 1 + contarNosRec(no.getEsquerda()) + contarNosRec(no.getDireita());
    }

    /**
     * Usado no Exercício 12 da Lista de Hash: exporta todos os pares (K, V) em pré-ordem para outro IMapeamento
     * sem destruir nem alterar esta ABB!
     */
    public void exportarParaMapa(IMapeamento<K, V> destino) {
        exportarRec(this.raiz, destino);
    }

    private void exportarRec(No<K, V> no, IMapeamento<K, V> destino) {
        if (no != null) {
            destino.inserir(no.getChave(), no.getItem());
            exportarRec(no.getEsquerda(), destino);
            exportarRec(no.getDireita(), destino);
        }
    }

    /**
     * Usado no Exercício 13 da Lista de Hash: adiciona em `listaChaves` todas as chaves cujo item seja igual a `alvo`.
     */
    public void coletarChavesPorItem(V alvo, Lista<K> listaChaves) {
        coletarChavesPorItemRec(this.raiz, alvo, listaChaves);
    }

    private void coletarChavesPorItemRec(No<K, V> no, V alvo, Lista<K> listaChaves) {
        if (no != null) {
            coletarChavesPorItemRec(no.getEsquerda(), alvo, listaChaves);
            if (no.getItem() != null && no.getItem().equals(alvo)) {
                listaChaves.inserir(no.getChave(), listaChaves.getTamanho());
            }
            coletarChavesPorItemRec(no.getDireita(), alvo, listaChaves);
        }
    }
}
