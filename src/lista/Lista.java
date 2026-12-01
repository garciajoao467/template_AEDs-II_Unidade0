package lista;

import java.util.NoSuchElementException;
import java.util.function.Consumer;

/**
 * Lista Encadeada Flexível com Célula Sentinela (Cabeça), padrão PUC Minas / AEDs II.
 *
 * ATENÇÃO NA PROVA:
 * - "primeiro" é a célula sentinela (vazia, guarda null). O elemento de índice 0 está em primeiro.getProximo()!
 * - Às vezes o enunciado chama o método de getTamanho(), às vezes de tamanho(). Deixamos os dois aqui!
 * - Às vezes chama remover(int pos), às vezes desenfileirar(int pos). Deixamos os dois aqui!
 */
public class Lista<E> {

    private Celula<E> primeiro;
    private Celula<E> ultimo;
    private int tamanho;

    public Lista() {
        Celula<E> sentinela = new Celula<>();
        this.primeiro = sentinela;
        this.ultimo = sentinela;
        this.tamanho = 0;
    }

    public boolean vazia() {
        return this.primeiro == this.ultimo; // ou tamanho == 0
    }

    public int getTamanho() {
        return this.tamanho;
    }

    public int tamanho() {
        return this.tamanho;
    }

    /**
     * Insere um elemento em qualquer posição válida (0 até tamanho).
     * Dica: para inserir no final da lista usando este método, chame lista.inserir(item, lista.getTamanho())!
     */
    public void inserir(E novo, int posicao) {
        if (posicao < 0 || posicao > tamanho) {
            throw new IndexOutOfBoundsException("Posição inválida: " + posicao);
        }

        Celula<E> anterior = this.primeiro;
        for (int i = 0; i < posicao; i++) {
            anterior = anterior.getProximo();
        }

        Celula<E> novaCelula = new Celula<>(novo);
        novaCelula.setProximo(anterior.getProximo());
        anterior.setProximo(novaCelula);

        if (posicao == tamanho) {
            this.ultimo = novaCelula;
        }
        this.tamanho++;
    }

    public void inserirFinal(E novo) {
        inserir(novo, this.tamanho);
    }

    /**
     * Remove e retorna o elemento da posição informada (0 até tamanho - 1).
     */
    public E remover(int posicao) {
        if (vazia()) {
            throw new IllegalStateException("Não é possível remover: a lista está vazia!");
        }
        if (posicao < 0 || posicao >= tamanho) {
            throw new IndexOutOfBoundsException("Posição inválida: " + posicao);
        }

        Celula<E> anterior = this.primeiro;
        for (int i = 0; i < posicao; i++) {
            anterior = anterior.getProximo();
        }

        Celula<E> removida = anterior.getProximo();
        anterior.setProximo(removida.getProximo());

        if (removida == this.ultimo) {
            this.ultimo = anterior;
        }
        removida.setProximo(null);
        this.tamanho--;

        return removida.getItem();
    }

    // Alias caso a prova chame de desenfileirar(int pos), como na Lista de ABB/AVL/Hash
    public E desenfileirar(int pos) {
        return remover(pos);
    }

    /**
     * DICA DE PROVA: Se a classe Lista da prova NÃO tiver método obter(pos),
     * para percorrer sem destruir a lista você remove do início (pos 0) e reinsere no final!
     * Veja o método obterMaiorSemDestruir() abaixo (usado no Exercício 9 da lista).
     */
    @SuppressWarnings("unchecked")
    public E obterMaior() {
        if (vazia()) {
            throw new NoSuchElementException("Lista vazia!");
        }

        E maior = null;
        int n = this.tamanho;

        // Truque quando só existem remover(pos) e inserir(item, pos) públicos:
        // desenfileira na pos 0, compara usando compareTo e devolve no final!
        for (int i = 0; i < n; i++) {
            E atual = remover(0);
            if (maior == null || ((Comparable<E>) atual).compareTo(maior) > 0) {
                maior = atual;
            }
            inserir(atual, this.tamanho); // devolve pro fim mantendo a ordem original!
        }
        return maior;
    }

    public void paraCada(Consumer<E> acao) {
        Celula<E> aux = this.primeiro.getProximo();
        while (aux != null) {
            acao.accept(aux.getItem());
            aux = aux.getProximo();
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Celula<E> aux = this.primeiro.getProximo();
        while (aux != null) {
            sb.append(aux.getItem());
            if (aux.getProximo() != null) {
                sb.append(", ");
            }
            aux = aux.getProximo();
        }
        sb.append("]");
        return sb.toString();
    }
}
