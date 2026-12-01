import arvore.ABB;
import arvore.ABBReceitasProva;
import arvore.AVL;
import hash.TabelaHashAberta;
import hash.TabelaHashEncadeada;
import hash.TabelaHashMatriz;
import lista.Lista;
import modelo_prova.GuiaPraticoProva;
import modelo_prova.ProdutoEvento;
import modelo_prova.QuickSortGenerico;

import java.time.LocalDate;
import java.util.Scanner;

/**
 * Ponto de entrada do repositório de revisão da Prova 3 (ABB, AVL, Hash e Lista).
 * Rode este arquivo para ver exemplos funcionando ou validar todos os testes automáticos!
 */
public class App {

    public static void main(String[] args) {
        // Se passar "--test" na linha de comando, roda a bateria completa sem pedir teclado
        if (args.length > 0 && args[0].equalsIgnoreCase("--test")) {
            executarBateriaDeTestes();
            return;
        }

        Scanner sc = new Scanner(System.in);
        int opcao;

        do {
            System.out.println("\n========================================================");
            System.out.println("   KIT DE SOBREVIVÊNCIA - PROVA 3 AEDs II (PUC MINAS)   ");
            System.out.println("========================================================");
            System.out.println("1. Rodar bateria automática de testes (ABB, AVL, Hash, Lista)");
            System.out.println("2. Ver demonstração de leitura de TXT + Lambdas + Genéricos");
            System.out.println("0. Sair");
            System.out.print("Escolha: ");

            String entrada = sc.nextLine().trim();
            opcao = entrada.isEmpty() ? -1 : Integer.parseInt(entrada);

            switch (opcao) {
                case 1 -> executarBateriaDeTestes();
                case 2 -> {
                    ABBReceitasProva<Integer, ProdutoEvento> abb =
                            GuiaPraticoProva.carregarABBPeloArquivo("dados_exemplo.txt");
                    GuiaPraticoProva.demonstrarInterfacesFuncionais(abb);
                }
                case 0 -> System.out.println("Boa prova! Consulte o arquivo COLA_RAPIDA_PROVA3.md!");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);

        sc.close();
    }

    public static void executarBateriaDeTestes() {
        System.out.println("\n[1/5] Testando ABB<K, V> e receitas das listas...");
        ABBReceitasProva<Integer, Integer> abb = new ABBReceitasProva<>();
        // Árvore perfeita com 7 nós: raiz 50, filhos (25, 75), netos (10, 35, 60, 90)
        int[] chaves = {50, 25, 75, 10, 35, 60, 90};
        for (int c : chaves) {
            abb.inserir(c, c * 10);
        }

        validar(abb.verificarEstrita(), "ABB deveria ser estrita");
        validar(abb.ehPerfeita(), "ABB deveria ser perfeita");
        validar(abb.ehAVL(), "ABB perfeita deveria ser AVL");
        validar(abb.nivel(50) == 0 && abb.nivel(35) == 2, "Nível incorreto");
        validar(abb.obterIrmao(25) == 750 && abb.obterIrmao(10) == 350, "obterIrmao incorreto");
        validar(abb.obterDistancia(10, 90) == 3, "Distância de nós intermediários entre 10 e 90 (25, 50, 75) = 3");
        validar(abb.contarFolhasSe(v -> v > 300) == 3, "contarFolhasSe incorreto (350, 600, 900)");
        validar(abb.todosSatisfazem(v -> v >= 100), "todosSatisfazem incorreto");
        validar(abb.obterSucessorOuPadrao(35, () -> -1) == 500, "Sucessor de 35 deve ser chave 50 (item 500)");
        validar(abb.obterSucessorOuPadrao(90, () -> -1) == -1, "Sucessor de 90 não existe, deve usar Supplier (-1)");
        validar(abb.qtdeNosMaiorCaminhoAtendeCondicao(v -> v <= 600) == 3, "Maior caminho <= 600 deve ter 3 nós");

        int[] menMai = abb.contarMenoresMaiores(Integer::compare, 500);
        validar(menMai[0] == 3 && menMai[1] == 3, "contarMenoresMaiores incorreto");

        // Teste espelho
        ABBReceitasProva<Integer, Integer> espelho = new ABBReceitasProva<>((a, b) -> Integer.compare(b, a));
        for (int c : chaves) {
            espelho.inserir(c, c * 10);
        }
        validar(abb.verificarEspelho(espelho), "verificarEspelho falhou");

        System.out.println("  -> OK! Todos os métodos de ABB e Receitas passaram!");

        System.out.println("[2/5] Testando AVL<K, V> (rotações automáticas em inserção sequencial)...");
        AVL<Integer, String> avl = new AVL<>();
        // Inserindo 1, 2, 3, 4, 5, 6, 7 em ordem crescente: numa ABB viraria uma tripa de altura 6; na AVL fica balanceada!
        for (int i = 1; i <= 7; i++) {
            avl.inserir(i, "Item" + i);
        }
        validar(avl.tamanho() == 7 && avl.ehAVL(), "AVL não ficou balanceada após inserções sequenciais!");
        avl.remover(4);
        validar(avl.tamanho() == 6 && !avl.contemChave(4) && avl.ehAVL(), "Remoção na AVL falhou ou desbalanceou!");
        System.out.println("  -> OK! Inserção e remoção com rotações AVL passaram! Em-ordem: " + avl.percorrer());

        System.out.println("[3/5] Testando Lista<E> e agrupamento ABB<K, Lista<E>> (Ex. 9)...");
        ABB<Integer, Lista<Integer>> abbAgrupada = new ABB<>();
        Lista<Integer> l1 = new Lista<>();
        l1.inserirFinal(10);
        l1.inserirFinal(99);
        l1.inserirFinal(42);
        abbAgrupada.inserir(1, l1);

        ABB<Integer, Integer> maiores = ABBReceitasProva.extrairMaiores(abbAgrupada);
        validar(maiores.pesquisar(1) == 99 && l1.getTamanho() == 3, "extrairMaiores alterou a lista ou errou o maior");
        System.out.println("  -> OK! Lista<E> e extrairMaiores passaram!");

        System.out.println("[4/5] Testando Tabelas Hash (Aberta, Encadeada em ABB e Matriz)...");
        TabelaHashAberta<Integer, String> hashAberta = new TabelaHashAberta<>(5, true);
        hashAberta.inserir(1, "A");
        hashAberta.inserir(6, "B"); // Colide com 1 (6 % 5 == 1) -> vai para (1 + 1^2) % 5 = 2!
        hashAberta.inserir(11, "C"); // Colide com 1 -> vai para (1 + 2^2) % 5 = 0!
        validar(hashAberta.qtdeColisoes() == 2, "qtdeColisoes na HashAberta deveria ser 2");

        ABBReceitasProva<Integer, String> abbDaHash = new ABBReceitasProva<>(hashAberta);
        validar(abbDaHash.getTamanho() == 3 && abbDaHash.pesquisar(11).equals("C"), "Conversão Hash -> ABB falhou");

        TabelaHashEncadeada<Integer, String> hashEnc = new TabelaHashEncadeada<>(5);
        hashEnc.inserir(1, "Repetido");
        hashEnc.inserir(6, "Repetido");
        hashEnc.inserir(2, "Unico");
        validar(hashEnc.qtdeColisoes() == 1, "qtdeColisoes na HashEncadeada deveria ser 1");
        Lista<Integer> dup = hashEnc.contemDuplicatas("Repetido");
        validar(dup.getTamanho() == 2, "contemDuplicatas deveria encontrar 2 chaves");

        TabelaHashMatriz<Integer, Integer> hashMat = new TabelaHashMatriz<>(4, 3);
        hashMat.inserir(1, 10);
        hashMat.inserir(5, 200);
        hashMat.inserir(2, 30);
        TabelaHashMatriz<Integer, Integer> removidos = hashMat.removerQuemNaoAtende(v -> v >= 100);
        validar(hashMat.tamanho() == 1 && removidos.tamanho() == 2, "removerQuemNaoAtende falhou");
        System.out.println("  -> OK! Todas as 3 variações de Tabela Hash passaram!");

        System.out.println("[5/5] Testando QuickSortGenerico<T> com Comparator (correção da Prova 1)...");
        ProdutoEvento[] itens = {
                new ProdutoEvento(3, "Zebra", 90.0, 1, LocalDate.of(2026, 5, 1)),
                new ProdutoEvento(1, "Abelha", 150.0, 2, LocalDate.of(2026, 3, 1)),
                new ProdutoEvento(2, "Macaco", 40.0, 5, LocalDate.of(2026, 4, 1))
        };
        QuickSortGenerico<ProdutoEvento> qsNome = new QuickSortGenerico<>(new GuiaPraticoProva.ComparadorPorNome());
        qsNome.ordenar(itens);
        validar(itens[0].getNome().equals("Abelha") && itens[2].getNome().equals("Zebra"), "QuickSort por nome falhou");
        System.out.println("  -> OK! QuickSortGenerico<T> passou!");

        System.out.println("\n========================================================");
        System.out.println("   SUCESSO TOTAL: TODOS OS TESTES PASSARAM SEM ERROS!   ");
        System.out.println("========================================================");
    }

    private static void validar(boolean condicao, String msgErro) {
        if (!condicao) {
            throw new AssertionError("FALHA NO TESTE: " + msgErro);
        }
    }
}
