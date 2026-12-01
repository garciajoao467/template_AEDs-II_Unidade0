package arvore;

/**
 * Nó genérico para ABB e AVL: guarda um par (chave K, item V) e referências para esquerda e direita.
 *
 * ATENÇÃO AOS NOMES NA PROVA:
 * - Algumas provas usam getEsquerda() / getDireita()
 * - Outras provas usam getEsq() / getDir()
 * Implementamos ambos aqui para você ver que são a mesmíssima coisa!
 */
public class No<K, V> {

    private K chave;
    private V item;
    private No<K, V> esquerda;
    private No<K, V> direita;
    private int altura; // Usado na AVL (folha tem altura 0, null tem altura -1)

    public No(K chave, V item) {
        this.chave = chave;
        this.item = item;
        this.esquerda = null;
        this.direita = null;
        this.altura = 0;
    }

    public No(K chave, V item, No<K, V> esquerda, No<K, V> direita) {
        this.chave = chave;
        this.item = item;
        this.esquerda = esquerda;
        this.direita = direita;
        atualizarAltura();
    }

    public K getChave() {
        return chave;
    }

    public void setChave(K chave) {
        this.chave = chave;
    }

    public V getItem() {
        return item;
    }

    public void setItem(V item) {
        this.item = item;
    }

    public No<K, V> getEsquerda() {
        return esquerda;
    }

    public void setEsquerda(No<K, V> esquerda) {
        this.esquerda = esquerda;
    }

    public No<K, V> getDireita() {
        return direita;
    }

    public void setDireita(No<K, V> direita) {
        this.direita = direita;
    }

    // Aliases curtos (aparecem em várias listas da professora Isabela!)
    public No<K, V> getEsq() {
        return esquerda;
    }

    public void setEsq(No<K, V> esquerda) {
        this.esquerda = esquerda;
    }

    public No<K, V> getDir() {
        return direita;
    }

    public void setDir(No<K, V> direita) {
        this.direita = direita;
    }

    // ================== MÉTODOS DE ALTURA E BALANCEAMENTO (PARA AVL) ==================

    public int getAltura() {
        return this.altura;
    }

    public static <K, V> int obterAltura(No<K, V> no) {
        return (no == null) ? -1 : no.getAltura();
    }

    public void atualizarAltura() {
        int altEsq = obterAltura(this.esquerda);
        int altDir = obterAltura(this.direita);
        this.altura = 1 + Math.max(altEsq, altDir);
    }

    /**
     * Fator de Balanceamento (FB) = altura(esquerda) - altura(direita).
     * - Em uma AVL válida, todo nó tem FB em {-1, 0, +1}.
     * - Se FB == +2: pesada à ESQUERDA.
     * - Se FB == -2: pesada à DIREITA.
     * (Obs: se na sua aula definiram FB = dir - esq, o sinal apenas inverte, mas a lógica de qual lado está mais alto é idêntica!)
     */
    public int getFatorBalanceamento() {
        return obterAltura(this.esquerda) - obterAltura(this.direita);
    }
}
