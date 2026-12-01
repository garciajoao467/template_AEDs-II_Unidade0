package arvore;

import java.util.Comparator;
import java.util.NoSuchElementException;

/**
 * Árvore Binária de Busca Genérica ABB<K, V>.
 *
 * COMO FUNCIONA A COMPARAÇÃO DE CHAVES (MUITO IMPORTANTE!):
 * NUNCA use '<', '>' ou '==' para comparar chaves genéricas K!
 * Use SEMPRE:
 *     int cmp = comparador.compare(chaveBuscada, noAtual.getChave());
 *     if (cmp == 0) -> ACHOU! (chaves iguais)
 *     if (cmp < 0)  -> chaveBuscada é MENOR -> vai para a ESQUERDA (noAtual.getEsquerda())
 *     if (cmp > 0)  -> chaveBuscada é MAIOR -> vai para a DIREITA (noAtual.getDireita())
 */
public class ABB<K, V> implements IMapeamento<K, V> {

    protected No<K, V> raiz;
    protected Comparator<K> comparador;
    protected int tamanho;

    /**
     * Construtor padrão: assume que K implementa Comparable<K> (ex: Integer, String, Ingresso).
     */
    @SuppressWarnings("unchecked")
    public ABB() {
        this.raiz = null;
        this.tamanho = 0;
        this.comparador = (ch1, ch2) -> ((Comparable<K>) ch1).compareTo(ch2);
    }

    /**
     * Construtor recebendo um Comparator<K> customizado.
     */
    public ABB(Comparator<K> comparador) {
        this();
        if (comparador != null) {
            this.comparador = comparador;
        }
    }

    @Override
    public boolean vazia() {
        return this.raiz == null;
    }

    @Override
    public int tamanho() {
        return this.tamanho;
    }

    public int getTamanho() {
        return this.tamanho;
    }

    public Comparator<K> getComparador() {
        return this.comparador;
    }

    // ============================= PESQUISAR =============================

    @Override
    public V pesquisar(K chave) {
        return pesquisarRec(this.raiz, chave);
    }

    private V pesquisarRec(No<K, V> raizAtual, K chave) {
        if (raizAtual == null) {
            throw new NoSuchElementException("Chave não encontrada na árvore: " + chave);
        }

        int cmp = comparador.compare(chave, raizAtual.getChave());

        if (cmp == 0) {
            return raizAtual.getItem();
        } else if (cmp < 0) {
            return pesquisarRec(raizAtual.getEsquerda(), chave);
        } else {
            return pesquisarRec(raizAtual.getDireita(), chave);
        }
    }

    public boolean contemChave(K chave) {
        try {
            pesquisar(chave);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    // ============================= INSERIR =============================

    @Override
    public int inserir(K chave, V item) {
        if (chave == null) {
            throw new IllegalArgumentException("A chave não pode ser nula!");
        }
        this.raiz = inserirRec(this.raiz, chave, item);
        return this.tamanho;
    }

    protected No<K, V> inserirRec(No<K, V> raizAtual, K chave, V item) {
        if (raizAtual == null) {
            this.tamanho++;
            return new No<>(chave, item);
        }

        int cmp = comparador.compare(chave, raizAtual.getChave());

        if (cmp < 0) {
            raizAtual.setEsquerda(inserirRec(raizAtual.getEsquerda(), chave, item));
        } else if (cmp > 0) {
            raizAtual.setDireita(inserirRec(raizAtual.getDireita(), chave, item));
        } else {
            // Se já existe a chave: ou lança exceção, ou atualiza o item (verifique o enunciado!).
            // Padrão comum em mapeamentos: atualizar o valor ou lançar RuntimeException("Chave duplicada").
            throw new IllegalArgumentException("Chave já existente na ABB: " + chave);
        }

        return raizAtual;
    }

    // ============================= REMOVER =============================

    @Override
    public V remover(K chave) {
        if (vazia()) {
            throw new IllegalStateException("Não é possível remover: a árvore está vazia!");
        }
        V itemRemovido = pesquisar(chave); // Garante que existe (senão já lança NoSuchElementException)
        this.raiz = removerRec(this.raiz, chave);
        this.tamanho--;
        return itemRemovido;
    }

    protected No<K, V> removerRec(No<K, V> raizAtual, K chave) {
        if (raizAtual == null) {
            return null;
        }

        int cmp = comparador.compare(chave, raizAtual.getChave());

        if (cmp < 0) {
            raizAtual.setEsquerda(removerRec(raizAtual.getEsquerda(), chave));
        } else if (cmp > 0) {
            raizAtual.setDireita(removerRec(raizAtual.getDireita(), chave));
        } else {
            // ACHOU O NÓ A REMOVER! Existem 3 casos:
            // Caso 1 e 2: Nó folha (0 filhos) ou com apenas 1 filho
            if (raizAtual.getEsquerda() == null) {
                return raizAtual.getDireita();
            }
            if (raizAtual.getDireita() == null) {
                return raizAtual.getEsquerda();
            }

            // Caso 3: Nó com 2 filhos -> substitui pelo ANTECESSOR (maior da subárvore esquerda)
            No<K, V> antecessor = obterMaiorNo(raizAtual.getEsquerda());
            raizAtual.setChave(antecessor.getChave());
            raizAtual.setItem(antecessor.getItem());
            raizAtual.setEsquerda(removerRec(raizAtual.getEsquerda(), antecessor.getChave()));
        }

        return raizAtual;
    }

    protected No<K, V> obterMaiorNo(No<K, V> no) {
        while (no.getDireita() != null) {
            no = no.getDireita();
        }
        return no;
    }

    // ============================= CAMINHAMENTOS =============================

    @Override
    public String percorrer() {
        return caminhamentoEmOrdem();
    }

    /**
     * Em-Ordem (Esquerda -> Raiz -> Direita): visita as chaves em ORDEM CRESCENTE!
     */
    public String caminhamentoEmOrdem() {
        StringBuilder sb = new StringBuilder();
        emOrdemRec(this.raiz, sb);
        return sb.toString().trim();
    }

    private void emOrdemRec(No<K, V> no, StringBuilder sb) {
        if (no != null) {
            emOrdemRec(no.getEsquerda(), sb);
            sb.append("(").append(no.getChave()).append(": ").append(no.getItem()).append(") ");
            emOrdemRec(no.getDireita(), sb);
        }
    }

    /**
     * Pré-Ordem (Raiz -> Esquerda -> Direita): ótimo para COPIAR/CLONAR uma árvore mantendo o formato!
     */
    public String caminhamentoPreOrdem() {
        StringBuilder sb = new StringBuilder();
        preOrdemRec(this.raiz, sb);
        return sb.toString().trim();
    }

    private void preOrdemRec(No<K, V> no, StringBuilder sb) {
        if (no != null) {
            sb.append("(").append(no.getChave()).append(": ").append(no.getItem()).append(") ");
            preOrdemRec(no.getEsquerda(), sb);
            preOrdemRec(no.getDireita(), sb);
        }
    }

    /**
     * Pós-Ordem (Esquerda -> Direita -> Raiz): visita os filhos antes do pai (ex: calcular altura).
     */
    public String caminhamentoPosOrdem() {
        StringBuilder sb = new StringBuilder();
        posOrdemRec(this.raiz, sb);
        return sb.toString().trim();
    }

    private void posOrdemRec(No<K, V> no, StringBuilder sb) {
        if (no != null) {
            posOrdemRec(no.getEsquerda(), sb);
            posOrdemRec(no.getDireita(), sb);
            sb.append("(").append(no.getChave()).append(": ").append(no.getItem()).append(") ");
        }
    }
}
