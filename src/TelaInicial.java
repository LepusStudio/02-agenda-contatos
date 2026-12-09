package br.edu.principal;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Collections;

import static br.edu.principal.Componentes.*;

/** TELA INICIAL: titulo, personagens e os botoes "Entrar na agenda" e "Sair". */
public class TelaInicial extends Cenario {

    private static final long serialVersionUID = 1L;

    public TelaInicial(Runnable aoEntrar, Runnable aoSair) {
        super(Collections.singletonList(new Rectangle(270, 198, 280, 168)), TelaInicial::desenharPersonagens);

        add(new RotuloPixel("AGENDA", 7, OURO, CONTORNO, 0, 34, LARGURA, true));
        add(new RotuloPixel("DE CONTATOS", 4, CREME, CONTORNO, 0, 116, LARGURA, true));

        BotaoPixel btnEntrar = new BotaoPixel("ENTRAR NA AGENDA", TURQUESA, 290, 220, 240, 54);
        BotaoPixel btnSair = new BotaoPixel("SAIR", VERMELHO, 290, 290, 240, 54);
        add(btnEntrar);
        add(btnSair);

        btnEntrar.addActionListener(e -> aoEntrar.run());
        btnSair.addActionListener(e -> aoSair.run());
    }

    /** Os quatro personagens em pe: dois de cada lado. */
    private static void desenharPersonagens(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int chao = 480;
        for (int i = 0; i < Imagens.QTD_PERSONAGENS; i++) {
            if (Imagens.PERSONAGENS[i] == null) continue;
            BufferedImage img = Imagens.ajustar(Imagens.PERSONAGENS[i], 110, 160);
            int x;
            switch (i) {
                case 0:  x = 14; break;                                   // esquerda, fora
                case 1:  x = 134; break;                                  // esquerda, dentro
                case 2:  x = LARGURA - 134 - img.getWidth(); break;       // direita, dentro
                default: x = LARGURA - 14 - img.getWidth(); break;        // direita, fora
            }
            g.setColor(new Color(0, 0, 0, 70));
            g.fillOval(x + img.getWidth() / 2 - 40, chao - 8, 80, 14);
            g.drawImage(img, x, chao - img.getHeight(), null);
        }
    }
}
