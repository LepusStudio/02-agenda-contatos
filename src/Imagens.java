package br.edu.principal;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

/** Imagens da interface (vem de RecursosAgenda) e funcoes para redimensionar. */
final class Imagens {

    private Imagens() { }

    static final int QTD_PERSONAGENS = 4;

    static final BufferedImage CORREDOR = carregar(RecursosAgenda.corredor());
    /** 0 = menina branca, 1 = menina negra, 2 = menino branco, 3 = menino negro */
    static final BufferedImage[] PERSONAGENS = {
            carregar(RecursosAgenda.personagem(0)),
            carregar(RecursosAgenda.personagem(1)),
            carregar(RecursosAgenda.personagem(2)),
            carregar(RecursosAgenda.personagem(3))
    };

    static BufferedImage carregar(byte[] dados) {
        try {
            return ImageIO.read(new ByteArrayInputStream(dados));
        } catch (Exception e) {
            return null;
        }
    }

    static BufferedImage redimensionar(BufferedImage src, int w, int h) {
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = dst.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return dst;
    }

    /** Reduz mantendo a proporcao, em etapas para ficar nitido. */
    static BufferedImage ajustar(BufferedImage src, int maxW, int maxH) {
        double s = Math.min((double) maxW / src.getWidth(), (double) maxH / src.getHeight());
        int w = Math.max(1, (int) Math.round(src.getWidth() * s));
        int h = Math.max(1, (int) Math.round(src.getHeight() * s));
        BufferedImage cur = src;
        while (cur.getWidth() / 2 >= w && cur.getHeight() / 2 >= h) {
            cur = redimensionar(cur, cur.getWidth() / 2, cur.getHeight() / 2);
        }
        return redimensionar(cur, w, h);
    }
}
