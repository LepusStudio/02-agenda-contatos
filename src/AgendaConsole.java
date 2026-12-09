package br.edu.principal;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/** Versao em console da agenda (mesmo arquivo contatos.csv da agenda com interface). */
public class AgendaConsole {
    private static final Path ARQUIVO = Paths.get("contatos.csv");
    private final List<Contato> contatos = new ArrayList<>();
    private final Scanner sc = new Scanner(System.in);

    public void iniciar() {
        carregar();
        menu();
    }

    private void menu() {
        int opcao;
        do {
            System.out.println("\n===== AGENDA DE CONTATOS =====");
            System.out.println("1 - Adicionar contato");
            System.out.println("2 - Listar contatos");
            System.out.println("3 - Buscar contato");
            System.out.println("4 - Editar contato");
            System.out.println("5 - Remover contato");
            System.out.println("0 - Sair");
            System.out.print("Escolha: ");
            opcao = lerInteiro();

            switch (opcao) {
                case 1 -> adicionar();
                case 2 -> listar();
                case 3 -> buscar();
                case 4 -> editar();
                case 5 -> remover();
                case 0 -> System.out.println("Até logo!");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    // ---------- Operações ----------
    private void adicionar() {
        System.out.print("Nome: ");
        String nome = sc.nextLine().trim();
        if (nome.isEmpty()) {
            System.out.println("O nome não pode ser vazio.");
            return;
        }
        if (buscarPorNomeExato(nome) != null) {
            System.out.println("Já existe um contato com esse nome.");
            return;
        }
        System.out.print("Telefone: ");
        String telefone = sc.nextLine().trim();
        System.out.print("E-mail: ");
        String email = sc.nextLine().trim();

        contatos.add(new Contato(nome, telefone, email));
        salvar();
        System.out.println("Contato adicionado!");
    }

    private void listar() {
        if (contatos.isEmpty()) {
            System.out.println("Nenhum contato cadastrado.");
            return;
        }
        List<Contato> ordenados = contatos.stream()
                .sorted(Comparator.comparing(c -> c.getNome().toLowerCase()))
                .collect(Collectors.toList());

        System.out.printf("%-25s | %-16s | %s%n", "NOME", "TELEFONE", "E-MAIL");
        System.out.println("-".repeat(65));
        ordenados.forEach(System.out::println);
        System.out.println("Total: " + ordenados.size());
    }

    private void buscar() {
        System.out.print("Digite parte do nome, telefone ou e-mail: ");
        String termo = sc.nextLine().trim().toLowerCase();

        List<Contato> encontrados = contatos.stream()
                .filter(c -> c.getNome().toLowerCase().contains(termo)
                        || c.getTelefone().toLowerCase().contains(termo)
                        || c.getEmail().toLowerCase().contains(termo))
                .collect(Collectors.toList());

        if (encontrados.isEmpty()) {
            System.out.println("Nenhum contato encontrado.");
        } else {
            encontrados.forEach(System.out::println);
        }
    }

    private void editar() {
        System.out.print("Nome do contato a editar: ");
        Contato c = buscarPorNomeExato(sc.nextLine().trim());
        if (c == null) {
            System.out.println("Contato não encontrado.");
            return;
        }
        System.out.println("Deixe em branco para manter o valor atual.");

        System.out.print("Novo nome [" + c.getNome() + "]: ");
        String nome = sc.nextLine().trim();
        if (!nome.isEmpty()) c.setNome(nome);

        System.out.print("Novo telefone [" + c.getTelefone() + "]: ");
        String tel = sc.nextLine().trim();
        if (!tel.isEmpty()) c.setTelefone(tel);

        System.out.print("Novo e-mail [" + c.getEmail() + "]: ");
        String email = sc.nextLine().trim();
        if (!email.isEmpty()) c.setEmail(email);

        salvar();
        System.out.println("Contato atualizado!");
    }

    private void remover() {
        System.out.print("Nome do contato a remover: ");
        Contato c = buscarPorNomeExato(sc.nextLine().trim());
        if (c == null) {
            System.out.println("Contato não encontrado.");
            return;
        }
        System.out.print("Remover " + c.getNome() + "? (s/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("s")) {
            contatos.remove(c);
            salvar();
            System.out.println("Contato removido.");
        } else {
            System.out.println("Operação cancelada.");
        }
    }

    // ---------- Auxiliares ----------
    private Contato buscarPorNomeExato(String nome) {
        for (Contato c : contatos) {
            if (c.getNome().equalsIgnoreCase(nome)) return c;
        }
        return null;
    }

    private int lerInteiro() {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ---------- Persistência ----------
    private void salvar() {
        List<String> linhas = contatos.stream().map(Contato::toCsv).collect(Collectors.toList());
        try {
            Files.write(ARQUIVO, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Erro ao salvar: " + e.getMessage());
        }
    }

    private void carregar() {
        if (!Files.exists(ARQUIVO)) return;
        try {
            for (String linha : Files.readAllLines(ARQUIVO, StandardCharsets.UTF_8)) {
                Contato c = Contato.fromCsv(linha);
                if (c != null) contatos.add(c);
            }
        } catch (IOException e) {
            System.out.println("Erro ao carregar: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new AgendaConsole().iniciar();
    }
}
