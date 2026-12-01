package hash;

import java.util.Objects;

/**
 * Entrada <K, V> usada nas Tabelas Hash da disciplina.
 *
 * ATENÇÃO AOS DETALHES DAS PROVAS DA PROFESSORA ISABELA:
 * - Em Endereçamento Aberto (rehash), Entrada tem o atributo `boolean valid` (lápide / remoção lógica):
 *   * `tabela[pos] == null`          -> posição NUNCA foi ocupada (para a busca!).
 *   * `!tabela[pos].isValid()`       -> posição teve item REMOVIDO (continua procurando no pesquisar, mas pode reutilizar no inserir!).
 *   * `tabela[pos].isValid()`        -> posição tem item ATIVO!
 * - Algumas provas chamam de `getItem()`/`setItem()`, outras de `getValor()`/`setValor()`. Deixamos ambos aqui!
 */
public class Entrada<K, V> {

    private final K chave;
    private V item;
    private boolean valid;

    public Entrada(K chave, V item) {
        this.chave = chave;
        this.item = item;
        this.valid = true;
    }

    public K getChave() {
        return chave;
    }

    public V getItem() {
        return item;
    }

    public void setItem(V valor) {
        this.item = valor;
    }

    // Aliases usados no Exercício 10 da lista de Hash
    public V getValor() {
        return item;
    }

    public void setValor(V valor) {
        this.item = valor;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valor) {
        this.valid = valor;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Entrada<?, ?> outra = (Entrada<?, ?>) obj;
        return Objects.equals(this.chave, outra.chave);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(chave);
    }

    @Override
    public String toString() {
        return "(" + chave + " -> " + item + (valid ? "" : " [removido]") + ")";
    }
}
