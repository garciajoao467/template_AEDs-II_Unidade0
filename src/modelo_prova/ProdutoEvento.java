package modelo_prova;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Classe modelo de entidade (baseada no Ingresso da sua Prova 1!).
 * Mostra exatamente como implementar:
 * 1) Comparable<ProdutoEvento> -> ordenação padrão (compareTo)
 * 2) equals(Object obj)        -> comparação de igualdade de itens (MUITO cobrado em ABB e Hash!)
 * 3) hashCode()                -> código hash caso este objeto seja usado como CHAVE K na TabelaHash!
 */
public class ProdutoEvento implements Comparable<ProdutoEvento> {

    private int codigo;
    private String nome;
    private double preco;
    private int quantidade;
    private LocalDate data;

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ProdutoEvento(int codigo, String nome, double preco, int quantidade, LocalDate data) {
        this.codigo = codigo;
        this.nome = nome;
        this.preco = preco;
        this.quantidade = quantidade;
        this.data = data;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public double getPreco() {
        return preco;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public LocalDate getData() {
        return data;
    }

    /**
     * Ordenação natural (Comparable): usada quando alguém chama a.compareTo(b)
     * DICA DE OURO:
     * - Para int:    Integer.compare(this.codigo, outro.codigo)
     * - Para double: Double.compare(this.preco, outro.preco)
     * - Para String: this.nome.compareTo(outro.nome)  ou  compareToIgnoreCase
     * - Para Data:   this.data.compareTo(outro.data)
     */
    @Override
    public int compareTo(ProdutoEvento outro) {
        return Integer.compare(this.codigo, outro.codigo);
    }

    /**
     * Igualdade entre dois objetos (usado em obj1.equals(obj2) nas questões de ABB e Hash!).
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ProdutoEvento outro = (ProdutoEvento) obj;
        return this.codigo == outro.codigo;
    }

    /**
     * HashCode: essencial se este objeto for usado como chave K em uma TabelaHash!
     */
    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return String.format("[#%d] %s | R$ %.2f | Qtd: %d | Data: %s",
                codigo, nome, preco, quantidade, data.format(FORMATO_DATA));
    }
}
