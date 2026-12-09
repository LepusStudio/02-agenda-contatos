
package br.edu.principal;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * AGENDA DE CONTATOS (somente a logica, sem tela).
 * Guarda os contatos na memoria e em um arquivo CSV (um por jogador).
 * Erros de validacao saem como IllegalArgumentException (a mensagem ja e amigavel).
 */
public class Agenda {

    private final Path arquivo;
    private final List<Contato> contatos = new ArrayList<>();

    /** Agenda padrao (contatos.csv na pasta atual). */
    public Agenda() {
        this(Paths.get("contatos.csv"));
    }

    /** Agenda que grava no arquivo informado. */
    public Agenda(Path arquivo) {
        this.arquivo = arquivo;
        carregar();
    }

    // ---------- Operacoes ----------

    public void adicionar(Contato c) {
        validar(c.getNome(), c.getEmail(), null);
        contatos.add(c);
        salvar();
    }

    public void editar(Contato c, String nome, String telefone, String email, int avatar) {
        validar(nome, email, c);
        c.setNome(nome);
        c.setTelefone(telefone);
        c.setEmail(email);
        c.setAvatar(avatar);
        salvar();
    }

    public void remover(Contato c) {
        contatos.remove(c);
        salvar();
    }

    /** Todos os contatos, em ordem alfabetica. */
    public List<Contato> listar() {
        List<Contato> copia = new ArrayList<>(contatos);
        copia.sort(Comparator.comparing(c -> normalizar(c.getNome())));
        return copia;
    }

    /** Busca por parte do nome, telefone ou e-mail (ignora maiusculas e acentos). */
    public List<Contato> buscar(String termo) {
        String q = normalizar(termo);
        List<Contato> achados = new ArrayList<>();
        for (Contato c : listar()) {
            if (normalizar(c.getNome()).contains(q)
                    || normalizar(c.getTelefone()).contains(q)
                    || normalizar(c.getEmail()).contains(q)) {
                achados.add(c);
            }
        }
        return achados;
    }

    public Contato buscarPorNomeExato(String nome) {
        for (Contato c : contatos) {
            if (c.getNome().equalsIgnoreCase(nome)) return c;
        }
        return null;
    }

    public int total() {
        return contatos.size();
    }

    // ---------- Regras ----------

    /** "atual" e o contato que esta sendo editado (pode manter o proprio nome). */
    private void validar(String nome, String email, Contato atual) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        }
        Contato igual = buscarPorNomeExato(nome.trim());
        if (igual != null && igual != atual) {
            throw new IllegalArgumentException("Já existe um contato com esse nome.");
        }
        if (email != null && !email.trim().isEmpty()
                && !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("E-mail inválido! Exemplo: nome@email.com");
        }
    }

    private static String normalizar(String s) {
        return Normalizer.normalize(s.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    // ---------- Persistencia (arquivo CSV) ----------

    private void salvar() {
        List<String> linhas = new ArrayList<>();
        for (Contato c : contatos) linhas.add(c.toCsv());
        try {
            Path pasta = arquivo.toAbsolutePath().getParent();
            if (pasta != null) Files.createDirectories(pasta);
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao salvar: " + e.getMessage(), e);
        }
    }

    private void carregar() {
        if (!Files.exists(arquivo)) return;
        try {
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                Contato c = Contato.fromCsv(linha);
                if (c != null) contatos.add(c);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao carregar: " + e.getMessage(), e);
        }
    }
}
