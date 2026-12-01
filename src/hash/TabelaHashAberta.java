package hash;

import arvore.ABB;
import arvore.IMapeamento;
import lista.Lista;

import java.util.NoSuchElementException;

/**
 * MODELO 1 DE TABELA HASH: Endereçamento Aberto (Rehash Linear ou Quadrático).
 * Aparece nos Exercícios 7, 11 e 12 da Lista de ABB, AVL e Tabelas Hash!
 *
 * Estrutura interna: `private Entrada<K, V>[] tabela;`
 *
 * COMO CRIAR ARRAY GENÉRICO DE ENTRADA EM JAVA:
 *     this.tabela = (Entrada<K, V>[]) new Entrada[capacidade];
 */
public class TabelaHashAberta<K, V> implements IMapeamento<K, V> {

    private Entrada<K, V>[] tabela;
    private int capacidade;
    private int tamanho;
    private boolean usarQuadratico;

    @SuppressWarnings("unchecked")
    public TabelaHashAberta(int tam) {
        if (tam <= 0) {
            throw new IllegalArgumentException("Capacidade deve ser maior que zero.");
        }
        this.capacidade = tam;
        this.tabela = (Entrada<K, V>[]) new Entrada<?, ?>[tam];
        this.tamanho = 0;
        // Rehash linear por padrão garante visitar 100% das posições até lotar a tabela;
        // Para rehash quadrático (que exige tabela <= 50% cheia e tam primo), use TabelaHashAberta(tam, true).
        this.usarQuadratico = false;
    }

    public TabelaHashAberta(int tam, boolean usarQuadratico) {
        this(tam);
        this.usarQuadratico = usarQuadratico;
    }

    /**
     * EXERCÍCIO 12 DA LISTA DE HASH:
     * Construtor que recebe uma ABB<K, V> e constrói uma TabelaHash de mesmo tamanho da árvore,
     * mantendo a árvore intacta e SEM usar arrays auxiliares (usando Lista ou caminhamento na ABB).
     */
    public TabelaHashAberta(ABB<K, V> arvore) {
        if (arvore == null || arvore.vazia()) {
            throw new IllegalArgumentException("A árvore recebida está vazia ou nula!");
        }
        // Inicializa com o mesmo tamanho da árvore (ou próximo primo, conforme enunciado pedir: aqui pede "mesmo tamanho")
        this(arvore.getTamanho());

        // Extrai chaves em uma Lista da disciplina (sem usar arrays e sem alterar a ABB!)
        Lista<K> chaves = new Lista<>();
        // Caso você esteja dentro da própria classe ABB, pode percorrer os nós;
        // ou usar um método auxiliar em ABB que preenche a tabela/lista!
        preencherAPartirDeABB(arvore, chaves);
    }

    private void preencherAPartirDeABB(ABB<K, V> arvore, Lista<K> chavesAux) {
        // Veja em ABBReceitasProva.copiarParaHash(this) a versão direta percorrendo os nós da ABB!
        if (arvore instanceof arvore.ABBReceitasProva<K, V> abbComReceita) {
            abbComReceita.exportarParaMapa(this);
        }
    }

    public int getTamanho() {
        return this.tamanho;
    }

    @Override
    public int tamanho() {
        return this.tamanho;
    }

    @Override
    public boolean vazia() {
        return this.tamanho == 0;
    }

    /**
     * Função Hash com tentativa (0, 1, 2, ...):
     * - Tentativa 0 = posição original (sem colisão!)
     * - Tentativa >= 1 = houve colisão!
     */
    private int funcaoHash(K chave, int tentativa) {
        int hashBase = Math.abs(chave.hashCode());
        if (usarQuadratico) {
            return (hashBase + tentativa * tentativa) % capacidade;
        } else {
            return (hashBase + tentativa) % capacidade;
        }
    }

    @Override
    public int inserir(K chave, V item) {
        if (chave == null) {
            throw new IllegalArgumentException("Chave nula!");
        }

        int primeiraPosRemovida = -1;

        for (int tentativa = 0; tentativa < capacidade; tentativa++) {
            int pos = funcaoHash(chave, tentativa);
            Entrada<K, V> entrada = tabela[pos];

            if (entrada == null) {
                // Posição virgem: se passamos por uma removida antes, reaproveita ela; senão usa esta!
                int destino = (primeiraPosRemovida != -1) ? primeiraPosRemovida : pos;
                tabela[destino] = new Entrada<>(chave, item);
                tamanho++;
                return tamanho;
            } else if (!entrada.isValid()) {
                // Posição removida (lápide): guarda a primeira que vimos, mas continua procurando pra ver se a chave já existe mais à frente!
                if (primeiraPosRemovida == -1) {
                    primeiraPosRemovida = pos;
                }
            } else if (entrada.getChave().equals(chave)) {
                // Chave já existe ativa -> atualiza valor (ou lança exceção conforme enunciado)
                entrada.setItem(item);
                return tamanho;
            }
        }

        if (primeiraPosRemovida != -1) {
            tabela[primeiraPosRemovida] = new Entrada<>(chave, item);
            tamanho++;
            return tamanho;
        }

        throw new IllegalStateException("Tabela Hash cheia! Não foi possível inserir a chave: " + chave);
    }

    @Override
    public V pesquisar(K chave) {
        for (int tentativa = 0; tentativa < capacidade; tentativa++) {
            int pos = funcaoHash(chave, tentativa);
            Entrada<K, V> entrada = tabela[pos];

            if (entrada == null) {
                // Se bateu em null, nunca passou daqui -> chave não existe!
                break;
            }
            if (entrada.isValid() && entrada.getChave().equals(chave)) {
                return entrada.getItem();
            }
        }
        throw new NoSuchElementException("Chave não encontrada na Tabela Hash: " + chave);
    }

    @Override
    public V remover(K chave) {
        for (int tentativa = 0; tentativa < capacidade; tentativa++) {
            int pos = funcaoHash(chave, tentativa);
            Entrada<K, V> entrada = tabela[pos];

            if (entrada == null) {
                break;
            }
            if (entrada.isValid() && entrada.getChave().equals(chave)) {
                entrada.setValid(false); // Remoção lógica (NÃO coloque null, senão quebra buscas futuras!)
                tamanho--;
                return entrada.getItem();
            }
        }
        throw new NoSuchElementException("Chave não encontrada para remoção: " + chave);
    }

    // =========================================================================
    // EXERCÍCIOS DE PROVA / LISTA EM TABELA HASH DE ENDEREÇAMENTO ABERTO
    // =========================================================================

    /**
     * EXERCÍCIO 11 DA LISTA DE HASH:
     * Retorna quantas entradas ATUALMENTE ARMAZENADAS (isValid() == true) sofreram colisão ao serem inseridas.
     *
     * LÓGICA MATADORA (3 linhas!):
     * Uma entrada guardada no índice `i` NÃO sofreu colisão se e somente se `funcaoHash(chave, 0) == i`!
     * Se `funcaoHash(chave, 0) != i`, ela bateu em alguém na tentativa 0 e teve que ir parar em outro índice `i`!
     */
    public int qtdeColisoes() {
        int colisoes = 0;
        for (int i = 0; i < tabela.length; i++) {
            if (tabela[i] != null && tabela[i].isValid()) {
                int posOriginal = funcaoHash(tabela[i].getChave(), 0);
                if (posOriginal != i) {
                    colisoes++;
                }
            }
        }
        return colisoes;
    }

    /**
     * EXERCÍCIO 7 DA LISTA DE HASH (Método auxiliar na TabelaHash):
     * Preenche uma ABB<K, V> com todos os mapeamentos ativos desta TabelaHash,
     * SEM remover entradas da hash e SEM criar getters/setters da tabela privada!
     */
    public void copiarEntradasParaABB(ABB<K, V> destino) {
        for (int i = 0; i < tabela.length; i++) {
            if (tabela[i] != null && tabela[i].isValid()) {
                destino.inserir(tabela[i].getChave(), tabela[i].getItem());
            }
        }
    }

    @Override
    public String percorrer() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < capacidade; i++) {
            if (tabela[i] != null && tabela[i].isValid()) {
                sb.append("[").append(i).append("] ").append(tabela[i]).append(" ");
            }
        }
        return sb.toString().trim();
    }
}
