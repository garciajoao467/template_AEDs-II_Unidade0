package hash;

import arvore.ABBReceitasProva;
import arvore.IMapeamento;
import lista.Lista;

import java.util.Comparator;

/**
 * MODELO 2 DE TABELA HASH: Encadeamento Separado usando um vetor de ABBs!
 * Aparece nos Exercícios 8 e 13 da Lista de ABB, AVL e Tabelas Hash!
 *
 * Em cada posição `i` da tabela existe uma árvore binária de busca `ABB<K, V>` (ou `ABB<Entrada<K, V>>`).
 * Quando duas chaves caem no mesmo índice `funcaoHash(chave)`, ambas são inseridas na ABB daquela posição!
 */
public class TabelaHashEncadeada<K, V> implements IMapeamento<K, V> {

    private ABBReceitasProva<K, V>[] tabela;
    private int capacidade;
    private int tamanho;

    @SuppressWarnings("unchecked")
    public TabelaHashEncadeada(int tam) {
        this(tam, null);
    }

    @SuppressWarnings("unchecked")
    public TabelaHashEncadeada(int tam, Comparator<K> comp) {
        if (tam <= 0) {
            throw new IllegalArgumentException("Capacidade inválida!");
        }
        this.capacidade = tam;
        this.tamanho = 0;
        // ATENÇÃO COMO SE CRIA ARRAY DE CLASSE GENÉRICA EM JAVA:
        this.tabela = (ABBReceitasProva<K, V>[]) new ABBReceitasProva<?, ?>[tam];
        for (int i = 0; i < capacidade; i++) {
            this.tabela[i] = (comp != null) ? new ABBReceitasProva<>(comp) : new ABBReceitasProva<>();
        }
    }

    private int funcaoHash(K chave) {
        return Math.abs(chave.hashCode()) % capacidade;
    }

    @Override
    public boolean vazia() {
        return this.tamanho == 0;
    }

    @Override
    public int tamanho() {
        return this.tamanho;
    }

    @Override
    public int inserir(K chave, V item) {
        int pos = funcaoHash(chave);
        int antes = tabela[pos].getTamanho();
        tabela[pos].inserir(chave, item);
        this.tamanho += (tabela[pos].getTamanho() - antes);
        return this.tamanho;
    }

    @Override
    public V pesquisar(K chave) {
        int pos = funcaoHash(chave);
        return tabela[pos].pesquisar(chave);
    }

    @Override
    public V remover(K chave) {
        int pos = funcaoHash(chave);
        V removido = tabela[pos].remover(chave);
        this.tamanho--;
        return removido;
    }

    // =========================================================================
    // EXERCÍCIOS DE PROVA / LISTA EM TABELA HASH COM VETOR DE ABB
    // =========================================================================

    /**
     * EXERCÍCIO 8 DA LISTA DE HASH:
     * Retorna a quantidade de entradas atualmente armazenadas que sofreram colisão no momento da inserção.
     *
     * LÓGICA SUPER SIMPLES:
     * Na tabela com encadeamento em ABB:
     * - Se `tabela[i]` está vazia (0 nós) ou tem apenas 1 nó (a raiz), NINGUÉM colidiu ali (0 colisões).
     * - Se `tabela[i]` tem `k` nós (com `k > 1`), o 1º entrou na raiz sem colidir, e os outros `k - 1` sofreram colisão!
     * Logo, basta somar `(tabela[i].getTamanho() - 1)` para toda posição não vazia!
     * (Se a ABB do enunciado não tiver `getTamanho()`, basta criar um `contarNos()` recursivo na ABB!)
     */
    public int qtdeColisoes() {
        int colisoes = 0;
        for (int i = 0; i < capacidade; i++) {
            if (!tabela[i].vazia()) {
                colisoes += (tabela[i].contarNos() - 1);
            }
        }
        return colisoes;
    }

    /**
     * EXERCÍCIO 13 DA LISTA DE HASH:
     * Retorna uma `Lista<K>` com todas as chaves armazenadas na tabela hash que foram mapeadas
     * para o mesmo `item` passado como parâmetro (usando `obj1.equals(obj2)`).
     * Se nenhuma for encontrada (ou não houver duplicata, atenção ao texto exato da prova!), retorna lista vazia.
     */
    public Lista<K> contemDuplicatas(V item) {
        Lista<K> chavesEncontradas = new Lista<>();
        if (item == null) {
            return chavesEncontradas;
        }

        for (int i = 0; i < capacidade; i++) {
            if (!tabela[i].vazia()) {
                // Método auxiliar criado na ABB que percorre os nós e adiciona na Lista<K> quem tem item.equals(...)
                tabela[i].coletarChavesPorItem(item, chavesEncontradas);
            }
        }

        return chavesEncontradas;
    }

    @Override
    public String percorrer() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < capacidade; i++) {
            if (!tabela[i].vazia()) {
                sb.append("Bucket ").append(i).append(": ").append(tabela[i].percorrer()).append("\n");
            }
        }
        return sb.toString().trim();
    }
}
