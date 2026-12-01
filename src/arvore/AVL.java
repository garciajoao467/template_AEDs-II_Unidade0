package arvore;

import java.util.Comparator;

/**
 * Árvore AVL Genérica AVL<K, V> (Árvore Binária de Busca Auto-Balanceada).
 *
 * REGRA DE OURO DAS 4 ROTAÇÕES (FB = alturaEsq - alturaDir):
 *
 * 1) Nó ficou pesado na ESQUERDA (FB == +2):
 *    - Se filho da esquerda tem FB >= 0 (pesado na esquerda ou empatado):
 *         -> ROTAÇÃO SIMPLES À DIREITA (rotacionarDireita)
 *    - Se filho da esquerda tem FB < 0 (pesado na direita - faz um "joelho" < ):
 *         -> ROTAÇÃO DUPLA ESQUERDA-DIREITA (rotaciona filho p/ esquerda, depois pai p/ direita)
 *
 * 2) Nó ficou pesado na DIREITA (FB == -2):
 *    - Se filho da direita tem FB <= 0 (pesado na direita ou empatado):
 *         -> ROTAÇÃO SIMPLES À ESQUERDA (rotacionarEsquerda)
 *    - Se filho da direita tem FB > 0 (pesado na esquerda - faz um "joelho" > ):
 *         -> ROTAÇÃO DUPLA DIREITA-ESQUERDA (rotaciona filho p/ direita, depois pai p/ esquerda)
 */
public class AVL<K, V> extends ABB<K, V> {

    public AVL() {
        super();
    }

    public AVL(Comparator<K> comparador) {
        super(comparador);
    }

    @Override
    protected No<K, V> inserirRec(No<K, V> raizAtual, K chave, V item) {
        // 1. Insere normalmente igual na ABB
        raizAtual = super.inserirRec(raizAtual, chave, item);
        // 2. Na volta da recursão, atualiza a altura e balanceia o nó!
        return balancear(raizAtual);
    }

    @Override
    protected No<K, V> removerRec(No<K, V> raizAtual, K chave) {
        // 1. Remove normalmente igual na ABB
        raizAtual = super.removerRec(raizAtual, chave);
        // 2. Na volta da recursão, atualiza a altura e balanceia o nó!
        return balancear(raizAtual);
    }

    private No<K, V> balancear(No<K, V> no) {
        if (no == null) {
            return null;
        }

        no.atualizarAltura();
        int fb = no.getFatorBalanceamento(); // altEsq - altDir

        // Caso Esquerda pesada (FB == +2)
        if (fb > 1) {
            if (no.getEsquerda().getFatorBalanceamento() < 0) {
                // Joelho Esquerda-Direita -> Rotação Dupla Esquerda-Direita
                return rotacionarEsquerdaDireita(no);
            } else {
                // Linha Esquerda-Esquerda -> Rotação Simples à Direita
                return rotacionarDireita(no);
            }
        }

        // Caso Direita pesada (FB == -2)
        if (fb < -1) {
            if (no.getDireita().getFatorBalanceamento() > 0) {
                // Joelho Direita-Esquerda -> Rotação Dupla Direita-Esquerda
                return rotacionarDireitaEsquerda(no);
            } else {
                // Linha Direita-Direita -> Rotação Simples à Esquerda
                return rotacionarEsquerda(no);
            }
        }

        return no; // Já está balanceado (FB em -1, 0 ou +1)
    }

    /**
     * Rotação Simples à Direita (corrige excesso na esquerda-esquerda):
     *        z (noDesbalanceado)             y (novaRaiz)
     *       / \                             /   \
     *      y   T3         ====>            x     z
     *     / \                                   / \
     *    x   T2                                T2  T3
     */
    private No<K, V> rotacionarDireita(No<K, V> noDesbalanceado) {
        No<K, V> novaRaiz = noDesbalanceado.getEsquerda();
        No<K, V> subarvoreMeio = novaRaiz.getDireita();

        novaRaiz.setDireita(noDesbalanceado);
        noDesbalanceado.setEsquerda(subarvoreMeio);

        // ATENÇÃO: Atualize PRIMEIRO o nó que desceu, DEPOIS a nova raiz que subiu!
        noDesbalanceado.atualizarAltura();
        novaRaiz.atualizarAltura();

        return novaRaiz;
    }

    /**
     * Rotação Simples à Esquerda (corrige excesso na direita-direita):
     *      z (noDesbalanceado)               y (novaRaiz)
     *     / \                               /   \
     *    T1  y            ====>            z     x
     *       / \                           / \
     *      T2  x                         T1  T2
     */
    private No<K, V> rotacionarEsquerda(No<K, V> noDesbalanceado) {
        No<K, V> novaRaiz = noDesbalanceado.getDireita();
        No<K, V> subarvoreMeio = novaRaiz.getEsquerda();

        novaRaiz.setEsquerda(noDesbalanceado);
        noDesbalanceado.setDireita(subarvoreMeio);

        noDesbalanceado.atualizarAltura();
        novaRaiz.atualizarAltura();

        return novaRaiz;
    }

    /**
     * Rotação Dupla Esquerda-Direita:
     * 1º Rotaciona o filho esquerdo para a ESQUERDA
     * 2º Rotaciona o nó atual para a DIREITA
     */
    private No<K, V> rotacionarEsquerdaDireita(No<K, V> noDesbalanceado) {
        noDesbalanceado.setEsquerda(rotacionarEsquerda(noDesbalanceado.getEsquerda()));
        return rotacionarDireita(noDesbalanceado);
    }

    /**
     * Rotação Dupla Direita-Esquerda:
     * 1º Rotaciona o filho direito para a DIREITA
     * 2º Rotaciona o nó atual para a ESQUERDA
     */
    private No<K, V> rotacionarDireitaEsquerda(No<K, V> noDesbalanceado) {
        noDesbalanceado.setDireita(rotacionarDireita(noDesbalanceado.getDireita()));
        return rotacionarEsquerda(noDesbalanceado);
    }

    /**
     * Verifica se todos os nós desta árvore respeitam a propriedade AVL (|altEsq - altDir| <= 1).
     */
    public boolean ehAVL() {
        return verificarAVLRec(this.raiz) != -2;
    }

    private int verificarAVLRec(No<K, V> no) {
        if (no == null) return -1;
        int esq = verificarAVLRec(no.getEsquerda());
        if (esq == -2) return -2;
        int dir = verificarAVLRec(no.getDireita());
        if (dir == -2) return -2;
        if (Math.abs(esq - dir) > 1) return -2;
        return 1 + Math.max(esq, dir);
    }
}
