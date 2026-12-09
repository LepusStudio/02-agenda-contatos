package br.edu.principal;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Arrays;

import static br.edu.principal.Componentes.*;

/** TELA DA AGENDA: lista com busca (esquerda) e formulario do contato (direita). */
public class TelaAgenda extends Cenario {

    private static final long serialVersionUID = 1L;

    private static final Rectangle VIDRO_LISTA = new Rectangle(24, 84, 380, 410);
    private static final Rectangle VIDRO_FORM = new Rectangle(424, 84, 372, 410);

    private final Agenda agenda;
    private final DefaultListModel<Contato> modelo = new DefaultListModel<>();
    JList<Contato> lista;
    JTextField txtBusca, txtNome, txtTelefone, txtEmail;
    private EscolhaAvatar[] opcoesAvatar;
    private JLabel lblStatus, lblTotal;
    private javax.swing.Timer timerStatus;

    private Contato editando;            // null = contato novo
    private int avatarSelecionado = 0;
    private boolean atualizando = false;

    public TelaAgenda(Agenda agenda, Runnable aoVoltar) {
        super(Arrays.asList(VIDRO_LISTA, VIDRO_FORM), null);
        this.agenda = agenda;

        add(new RotuloPixel("AGENDA DE CONTATOS", 4, OURO, CONTORNO, 0, 14, LARGURA, true));

        BotaoPixel btnVoltar = new BotaoPixel("VOLTAR", AZUL, 24, 22, 112, 42);
        btnVoltar.addActionListener(e -> aoVoltar.run());
        add(btnVoltar);

        montarLista();
        montarFormulario();
        refiltrar();
    }

    public void focarBusca() {
        txtBusca.requestFocusInWindow();
    }

    // ------------------------------------------------------------------ MONTAGEM

    private void montarLista() {
        int x = VIDRO_LISTA.x + 16;
        int w = VIDRO_LISTA.width - 32;

        add(new RotuloPixel("BUSCAR CONTATO:", 2, CREME, CONTORNO, x, 96, 300, false));

        txtBusca = criarCampo(x, 122, w);
        add(txtBusca);
        txtBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refiltrar(); }
            @Override public void removeUpdate(DocumentEvent e) { refiltrar(); }
            @Override public void changedUpdate(DocumentEvent e) { refiltrar(); }
        });

        lista = new JList<Contato>(modelo) {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (modelo.isEmpty()) {
                    g.setColor(new Color(255, 255, 255, 180));
                    g.setFont(new Font("Arial", Font.BOLD, 14));
                    g.drawString("Nenhum contato encontrado.", 16, 32);
                }
            }
        };
        lista.setOpaque(false);
        lista.setFixedCellHeight(58);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setCellRenderer(new LinhaContato());
        lista.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || atualizando) return;
            Contato c = lista.getSelectedValue();
            if (c != null) carregar(c);
        });

        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 60), 1));
        rolagem.getVerticalScrollBar().setUnitIncrement(18);
        rolagem.setBounds(x, 168, w, 296);
        add(rolagem);

        lblTotal = new JLabel("Total: 0");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 12));
        lblTotal.setForeground(CREME);
        lblTotal.setBounds(x, 468, w, 20);
        add(lblTotal);
    }

    private void montarFormulario() {
        int x = VIDRO_FORM.x + 16;
        int w = VIDRO_FORM.width - 32;

        add(new RotuloPixel("NOME:", 2, CREME, CONTORNO, x, 96, 200, false));
        txtNome = criarCampo(x, 122, w);
        add(txtNome);

        add(new RotuloPixel("TELEFONE:", 2, CREME, CONTORNO, x, 164, 200, false));
        txtTelefone = criarCampo(x, 190, w);
        add(txtTelefone);

        add(new RotuloPixel("E-MAIL:", 2, CREME, CONTORNO, x, 232, 200, false));
        txtEmail = criarCampo(x, 258, w);
        add(txtEmail);

        add(new RotuloPixel("PERSONAGEM:", 2, CREME, CONTORNO, x, 300, 240, false));
        opcoesAvatar = new EscolhaAvatar[Imagens.QTD_PERSONAGENS];
        for (int i = 0; i < opcoesAvatar.length; i++) {
            final int idx = i;
            opcoesAvatar[i] = new EscolhaAvatar(Imagens.PERSONAGENS[i], x + i * 84, 326);
            opcoesAvatar[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) { escolherAvatar(idx); }
            });
            add(opcoesAvatar[i]);
        }
        escolherAvatar(0);

        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Arial", Font.BOLD, 13));
        lblStatus.setForeground(CREME);
        lblStatus.setBounds(x, 398, w, 22);
        add(lblStatus);

        BotaoPixel btnNovo = new BotaoPixel("NOVO", AZUL, x, 424, 100, 46);
        BotaoPixel btnSalvar = new BotaoPixel("SALVAR", TURQUESA, x + 108, 424, 112, 46);
        BotaoPixel btnExcluir = new BotaoPixel("EXCLUIR", VERMELHO, x + 228, 424, w - 228, 46);
        add(btnNovo);
        add(btnSalvar);
        add(btnExcluir);

        btnNovo.addActionListener(e -> novo());
        btnSalvar.addActionListener(e -> salvar());
        btnExcluir.addActionListener(e -> excluir());
    }

    // ------------------------------------------------------------------ ACOES

    private void escolherAvatar(int idx) {
        avatarSelecionado = idx;
        for (int i = 0; i < opcoesAvatar.length; i++) opcoesAvatar[i].setSelecionado(i == idx);
    }

    private void carregar(Contato c) {
        editando = c;
        txtNome.setText(c.getNome());
        txtTelefone.setText(c.getTelefone());
        txtEmail.setText(c.getEmail());
        escolherAvatar(c.getAvatar());
    }

    private void novo() {
        editando = null;
        atualizando = true;
        lista.clearSelection();
        atualizando = false;
        txtNome.setText("");
        txtTelefone.setText("");
        txtEmail.setText("");
        escolherAvatar(0);
        txtNome.requestFocusInWindow();
    }

    private void salvar() {
        String nome = txtNome.getText().trim();
        String tel = txtTelefone.getText().trim();
        String email = txtEmail.getText().trim();
        boolean criando = (editando == null);

        try {
            if (criando) {
                Contato c = new Contato(nome, tel, email, avatarSelecionado);
                agenda.adicionar(c);
                editando = c;
            } else {
                agenda.editar(editando, nome, tel, email, avatarSelecionado);
            }
        } catch (IllegalArgumentException ex) {              // regra da agenda (nome vazio, repetido, e-mail ruim)
            aviso(ex.getMessage());
            (ex.getMessage().contains("mail") ? txtEmail : txtNome).requestFocusInWindow();
            return;
        } catch (RuntimeException ex) {                      // erro ao gravar o arquivo
            aviso(ex.getMessage());
            return;
        }

        if (!agenda.buscar(txtBusca.getText()).contains(editando)) txtBusca.setText(""); // evita esconder o salvo
        refiltrar();
        mostrarStatus(criando ? "Contato adicionado!" : "Contato atualizado!");
    }

    private void excluir() {
        if (editando == null) {
            aviso("Selecione um contato na lista para excluir.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this,
                "Deseja excluir o contato \"" + editando.getNome() + "\"?",
                "Excluir contato", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;

        try {
            agenda.remover(editando);
        } catch (RuntimeException ex) {
            aviso(ex.getMessage());
            return;
        }
        novo();
        refiltrar();
        mostrarStatus("Contato excluído.");
    }

    /** Refaz a lista aplicando o que esta escrito na busca. */
    private void refiltrar() {
        atualizando = true;
        modelo.clear();
        for (Contato c : agenda.buscar(txtBusca == null ? "" : txtBusca.getText())) modelo.addElement(c);
        if (editando != null) {
            int i = modelo.indexOf(editando);
            if (i >= 0) {
                lista.setSelectedIndex(i);
                lista.ensureIndexIsVisible(i);
            }
        }
        atualizando = false;
        if (lblTotal != null) {
            lblTotal.setText("Total: " + agenda.total()
                    + (modelo.size() != agenda.total() ? "   |   Encontrados: " + modelo.size() : ""));
        }
    }

    private void aviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarStatus(String msg) {
        lblStatus.setText(msg);
        if (timerStatus != null) timerStatus.stop();
        timerStatus = new javax.swing.Timer(2500, e -> lblStatus.setText(" "));
        timerStatus.setRepeats(false);
        timerStatus.start();
    }

    // ------------------------------------------------------------------ LINHA DA LISTA

    /** Desenha cada contato: foto (personagem), nome, telefone e e-mail. */
    private static class LinhaContato extends JComponent implements ListCellRenderer<Contato> {
        private static final long serialVersionUID = 1L;
        private static final BufferedImage[] MINIATURAS = new BufferedImage[Imagens.QTD_PERSONAGENS];
        private Contato contato;
        private boolean selecionado;
        private int indice;

        @Override
        public Component getListCellRendererComponent(JList<? extends Contato> l, Contato c, int index,
                                                      boolean isSelected, boolean hasFocus) {
            this.contato = c;
            this.selecionado = isSelected;
            this.indice = index;
            return this;
        }

        @Override
        public Dimension getPreferredSize() { return new Dimension(100, 58); }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            if (selecionado) {
                g.setColor(new Color(255, 205, 60, 70));
                g.fillRect(0, 0, w, h);
                g.setColor(OURO);
                g.fillRect(0, 0, 4, h);
            } else if (indice % 2 == 0) {
                g.setColor(new Color(255, 255, 255, 14));
                g.fillRect(0, 0, w, h);
            }
            g.setColor(new Color(255, 255, 255, 30));
            g.fillRect(0, h - 1, w, 1);
            if (contato == null) { g.dispose(); return; }

            int av = Math.max(0, Math.min(Imagens.QTD_PERSONAGENS - 1, contato.getAvatar()));
            if (MINIATURAS[av] == null && Imagens.PERSONAGENS[av] != null) {
                MINIATURAS[av] = Imagens.ajustar(Imagens.PERSONAGENS[av], 44, 48);
            }
            BufferedImage m = MINIATURAS[av];
            if (m != null) g.drawImage(m, 12 + (44 - m.getWidth()) / 2, (h - m.getHeight()) / 2, null);

            int tx = 68, maxW = w - tx - 8;
            g.setFont(new Font("Arial", Font.BOLD, 15));
            g.setColor(Color.WHITE);
            g.drawString(cortar(contato.getNome(), g.getFontMetrics(), maxW), tx, 24);

            g.setFont(new Font("Arial", Font.PLAIN, 12));
            g.setColor(new Color(255, 232, 150));
            g.drawString(cortar(contato.getTelefone(), g.getFontMetrics(), maxW), tx, 39);
            if (!contato.getEmail().isEmpty()) {
                g.setColor(new Color(215, 222, 240));
                g.drawString(cortar(contato.getEmail(), g.getFontMetrics(), maxW), tx, 52);
            }
            g.dispose();
        }

        private static String cortar(String s, FontMetrics fm, int max) {
            if (fm.stringWidth(s) <= max) return s;
            while (s.length() > 1 && fm.stringWidth(s + "...") > max) s = s.substring(0, s.length() - 1);
            return s + "...";
        }
    }
}
