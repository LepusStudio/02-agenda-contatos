package br.edu.principal;

import javax.swing.*;
import java.awt.CardLayout;

/** JANELA PRINCIPAL: troca entre a tela inicial e a tela da agenda. Rode esta classe! */
public class JanelaAgenda extends JFrame {

    private static final long serialVersionUID = 1L;

    final CardLayout cartas = new CardLayout();
    final JPanel raiz = new JPanel(cartas);
    final TelaAgenda telaAgenda;

    public JanelaAgenda() {
        setTitle("Agenda de Contatos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        Agenda agenda = new Agenda();   // a logica (contatos + arquivo contatos.csv)

        telaAgenda = new TelaAgenda(agenda, () -> cartas.show(raiz, "INICIO"));
        TelaInicial telaInicial = new TelaInicial(
                () -> {
                    cartas.show(raiz, "AGENDA");
                    telaAgenda.focarBusca();
                },
                () -> {
                    dispose();
                    System.exit(0);
                });

        raiz.add(telaInicial, "INICIO");
        raiz.add(telaAgenda, "AGENDA");
        setContentPane(raiz);
        cartas.show(raiz, "INICIO");

        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JanelaAgenda().setVisible(true));
    }
}
