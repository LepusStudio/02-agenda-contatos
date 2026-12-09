package br.edu.principal;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;

/** Pecas visuais reutilizadas pelas telas: cenario, titulos, botoes e campos no estilo pixel. */
public final class Componentes {

    private Componentes() { }

    public static final int LARGURA = 820;
    public static final int ALTURA = 520;

    public static final Color TURQUESA = new Color(0, 168, 150);
    public static final Color AZUL = new Color(58, 70, 124);
    public static final Color VERMELHO = new Color(196, 66, 58);
    public static final Color OURO = new Color(255, 205, 60);
    public static final Color CONTORNO = new Color(78, 30, 24);
    public static final Color CREME = new Color(255, 246, 214);
    public static final Color BORDA_ESCURA = new Color(40, 18, 18);

    /** Fundo parado (corredor) + caixas de vidro desfocado. E desenhado uma unica vez. */
    public static class Cenario extends JPanel {
        private static final long serialVersionUID = 1L;
        private BufferedImage cache;
        private final List<Rectangle> vidros;
        private final Consumer<Graphics2D> extras;

        /** vidros = caixas translucidas; extras = algo a desenhar por cima (ex.: personagens). */
        public Cenario(List<Rectangle> vidros, Consumer<Graphics2D> extras) {
            super(null);
            this.vidros = vidros;
            this.extras = extras;
            setOpaque(true);
            setPreferredSize(new Dimension(LARGURA, ALTURA));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (cache == null) cache = montarFundo();
            g.drawImage(cache, 0, 0, null);
        }

        private BufferedImage montarFundo() {
            BufferedImage buf = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = buf.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            BufferedImage fundo = Imagens.CORREDOR;
            if (fundo != null) {
                double s = Math.max((double) LARGURA / fundo.getWidth(), (double) ALTURA / fundo.getHeight());
                int w = (int) Math.ceil(fundo.getWidth() * s), h = (int) Math.ceil(fundo.getHeight() * s);
                g.drawImage(fundo, (LARGURA - w) / 2, (ALTURA - h) / 2, w, h, null);
            } else {
                g.setPaint(new GradientPaint(0, 0, new Color(70, 50, 80), 0, ALTURA, new Color(25, 18, 35)));
                g.fillRect(0, 0, LARGURA, ALTURA);
            }
            // escurece um pouco para destacar a interface
            g.setPaint(new GradientPaint(0, 0, new Color(10, 5, 20, 90), 0, ALTURA, new Color(10, 5, 20, 150)));
            g.fillRect(0, 0, LARGURA, ALTURA);

            for (Rectangle r : vidros) desenharVidro(g, buf, r);
            if (extras != null) extras.accept(g);
            g.dispose();
            return buf;
        }

        private void desenharVidro(Graphics2D g, BufferedImage buf, Rectangle r) {
            // desfoque: reduz varias vezes e amplia de volta
            BufferedImage pequeno = buf.getSubimage(r.x, r.y, r.width, r.height);
            for (int i = 0; i < 3; i++) {
                pequeno = Imagens.redimensionar(pequeno, Math.max(2, pequeno.getWidth() / 2), Math.max(2, pequeno.getHeight() / 2));
            }
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(pequeno, r.x, r.y, r.width, r.height, null);

            g.setColor(new Color(22, 12, 34, 135));          // vidro escuro translucido
            g.fillRect(r.x, r.y, r.width, r.height);
            g.setColor(new Color(255, 255, 255, 22));        // reflexo no topo
            g.fillRect(r.x, r.y, r.width, r.height / 3);
            g.setColor(new Color(255, 255, 255, 170));       // borda
            g.setStroke(new BasicStroke(2f));
            g.drawRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2);
            g.setColor(new Color(0, 0, 0, 90));
            g.drawRect(r.x - 1, r.y - 1, r.width + 1, r.height + 1);
        }
    }

    /** Texto na fonte pixel. */
    public static class RotuloPixel extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String texto;
        private final int esc;
        private final Color preench, borda;
        private final boolean centrado;

        public RotuloPixel(String texto, int esc, Color preench, Color borda, int x, int y, int largura, boolean centrado) {
            this.texto = texto;
            this.esc = esc;
            this.preench = preench;
            this.borda = borda;
            this.centrado = centrado;
            setBounds(x, y, largura, PixelFonte.LINHAS * esc + esc);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            if (centrado) {
                PixelFonte.desenharCentrado(g2, texto, getWidth() / 2, 0, esc, preench, borda);
            } else {
                PixelFonte.desenhar(g2, texto, 0, 0, esc, preench, borda);
            }
        }
    }

    /** Botao estilo pixel art (cantos cortados, brilho e efeito de clique). */
    public static class BotaoPixel extends JButton {
        private static final long serialVersionUID = 1L;
        private final String rotulo;
        private final Color base;

        public BotaoPixel(String rotulo, Color base, int x, int y, int largura, int altura) {
            this.rotulo = rotulo;
            this.base = base;
            setBounds(x, y, largura, altura);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            int w = getWidth(), h = getHeight();
            int dy = getModel().isPressed() ? 3 : 0;
            Color c = getModel().isRollover() ? PixelFonte.clarear(base, 0.18) : base;

            g.setColor(BORDA_ESCURA);
            g.fillRect(3, 0, w - 6, h);
            g.fillRect(0, 3, w, h - 6);
            g.setColor(PixelFonte.escurecer(c, 0.35));
            g.fillRect(3, 3, w - 6, h - 6);
            g.setColor(c);
            int alturaFace = h - 9 - dy;
            g.fillRect(3, 3 + dy, w - 6, alturaFace);
            g.setColor(PixelFonte.clarear(c, 0.45));
            g.fillRect(3, 3 + dy, w - 6, 3);

            int esc = 2;
            int yLetra = 3 + dy + (alturaFace - 7 * esc) / 2;
            PixelFonte.desenharCentrado(g, rotulo, w / 2, yLetra - PixelFonte.TOPO * esc, esc, CREME, CONTORNO);
            g.dispose();
        }
    }

    /** Campo de texto com fundo branco translucido e borda escura. */
    public static JTextField criarCampo(int x, int y, int largura) {
        JTextField t = new JTextField() {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(255, 255, 255, 228));
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        t.setOpaque(false);
        t.setFont(new Font("Arial", Font.BOLD, 15));
        t.setForeground(new Color(50, 30, 30));
        t.setCaretColor(CONTORNO);
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA_ESCURA, 3),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        t.setBounds(x, y, largura, 34);
        return t;
    }

    /** Opcao de personagem (foto do contato) no formulario. */
    public static class EscolhaAvatar extends JComponent {
        private static final long serialVersionUID = 1L;
        private final BufferedImage sprite;
        private boolean selecionado;

        public EscolhaAvatar(BufferedImage original, int x, int y) {
            this.sprite = original == null ? null : Imagens.ajustar(original, 54, 62);
            setBounds(x, y, 76, 78);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        public void setSelecionado(boolean s) {
            this.selecionado = s;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            int w = getWidth(), h = getHeight();
            g.setColor(selecionado ? new Color(255, 205, 60, 60) : new Color(255, 255, 255, 18));
            g.fillRect(0, 0, w, h);
            g.setStroke(new BasicStroke(selecionado ? 4f : 2f));
            g.setColor(selecionado ? OURO : new Color(255, 255, 255, 120));
            int d = selecionado ? 2 : 1;
            g.drawRect(d, d, w - 2 * d - 1, h - 2 * d - 1);
            if (sprite != null) {
                g.drawImage(sprite, (w - sprite.getWidth()) / 2, (h - sprite.getHeight()) / 2, null);
            }
            g.dispose();
        }
    }
}
