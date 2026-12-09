package br.edu.principal;

import java.util.ArrayList;
import java.util.List;

/** Um contato da agenda. Usado pela agenda com interface e pela agenda de console. */
public class Contato {

    private String nome;
    private String telefone;
    private String email;
    private int avatar; // 0 a 3 = personagem1.png ... personagem4.png

    public Contato(String nome, String telefone, String email) {
        this(nome, telefone, email, 0);
    }

    public Contato(String nome, String telefone, String email, int avatar) {
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        this.avatar = avatar;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getAvatar() { return avatar; }
    public void setAvatar(int avatar) { this.avatar = avatar; }

    /** Linha do arquivo contatos.csv: nome;telefone;email;avatar */
    public String toCsv() {
        return escapar(nome) + ";" + escapar(telefone) + ";" + escapar(email) + ";" + avatar;
    }

    /** Le uma linha do CSV (aceita tambem linhas antigas com so 3 campos). */
    public static Contato fromCsv(String linha) {
        if (linha == null || linha.trim().isEmpty()) return null;
        List<String> p = dividir(linha);
        if (p.size() < 3) return null;
        int av = 0;
        if (p.size() >= 4) {
            try {
                av = Integer.parseInt(p.get(3).trim());
            } catch (NumberFormatException e) {
                av = 0;
            }
        }
        if (av < 0 || av > 3) av = 0;
        return new Contato(p.get(0), p.get(1), p.get(2), av);
    }

    @Override
    public String toString() {
        return String.format("%-25s | %-16s | %s", nome, telefone, email);
    }

    // ---- ajuda para o CSV: ';' e quebras de linha dentro dos textos ----
    private static String escapar(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace(";", "\\;").replace("\r", "").replace("\n", "\\n");
    }

    private static List<String> dividir(String linha) {
        List<String> partes = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);
            if (c == '\\' && i + 1 < linha.length()) {
                char n = linha.charAt(++i);
                atual.append(n == 'n' ? '\n' : n);
            } else if (c == ';') {
                partes.add(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        partes.add(atual.toString());
        return partes;
    }
}
