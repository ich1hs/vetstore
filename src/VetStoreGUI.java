import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;

/**
 * Antarmuka Grafis (Java Swing) untuk SistemVetStore.
 * Seluruh logika dan data inti terhubung langsung ke SistemVetStore.java.
 */
public class VetStoreGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    // ---------- Design Tokens (VetCare Teal & Slate Operate Palette) ----------
    static final Color BG_MAIN        = new Color(241, 245, 249); // Slate-100
    static final Color SURFACE        = Color.WHITE;
    static final Color SURFACE_ALT    = new Color(248, 250, 252); // Slate-50
    static final Color BORDER_SUBTLE  = new Color(226, 232, 240); // Slate-200
    static final Color BORDER_STRONG  = new Color(203, 213, 225); // Slate-300

    static final Color PRIMARY        = new Color(15, 118, 110);  // VetCare Teal-700
    static final Color PRIMARY_HOVER  = new Color(13, 148, 136);  // Teal-600
    static final Color PRIMARY_DARK   = new Color(17, 94, 89);    // Teal-800
    static final Color PRIMARY_SOFT   = new Color(204, 251, 241); // Teal-100
    static final Color PATH_TEAL      = new Color(20, 184, 166);  // Teal-500

    static final Color ACCENT         = new Color(234, 88, 12);   // Orange-600
    static final Color ACCENT_SOFT    = new Color(255, 247, 237); // Orange-50

    static final Color TEXT_PRIMARY   = new Color(15, 23, 42);    // Slate-900
    static final Color TEXT_MUTED     = new Color(71, 85, 105);   // Slate-600
    static final Color TEXT_ERROR     = new Color(185, 28, 28);   // Red-700

    static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 17);
    static final Font FONT_SUB        = new Font("Segoe UI", Font.PLAIN, 12);
    static final Font FONT_UI         = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FONT_B          = new Font("Segoe UI", Font.BOLD, 13);
    static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 12);
    static final Font FONT_MONO       = new Font("Consolas", Font.PLAIN, 12);

    static final int[] PRODUK_WIDTHS  = {66, 230, 105, 86, 112, 112, 106, 62};
    static final int[] PRODUK_RIGHT   = {0, 4, 5, 6, 7};
    static final int[] PRODUK_MONO    = {0};

    JTabbedPane tabs = new JTabbedPane();

    // Komponen yang dapat dipicu otomatis (termasuk untuk mode --screenshots)
    JComboBox<String> cbSortAlg, cbSortKrit, cbSortArah;
    JButton btnSortRun;
    JComboBox<String> cbSearchMode;
    JTextField tfSearch;
    JButton btnSearchRun;
    JTextField tfBstKode;
    JButton btnBstSearch, btnBstPred, btnBstSucc, btnBstInorder;
    JTextField tfAnggaran, tfBatasUnit, tfRuteTujuan;
    JButton btnRestock, btnRuteGreedy;
    JComboBox<String> cbHuffSumber;
    JTextField tfHuffBebas;
    JButton btnHuffRun;
    JComboBox<String> cbAsal, cbTujuan;
    JButton btnDijkstra, btnSemuaJarak;

    // Panel visual
    BstCanvas bstCanvas;
    GraphCanvas graphCanvas;

    public VetStoreGUI() {
        super("VetCare Malang — Sistem Manajemen Klinik & Pet Shop Hewan");
        SistemVetStore.bangunGraf();
        SistemVetStore.bangunBST();
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1060, 700);
        setMinimumSize(new Dimension(880, 580));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_MAIN);
        setLayout(new BorderLayout());

        // Header atas
        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setBackground(PRIMARY);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, PRIMARY_DARK),
                new EmptyBorder(14, 20, 14, 20)
        ));
        JLabel title = new JLabel("VetCare Malang — Sistem Klinik & Pet Shop Hewan (Vet Store)");
        title.setForeground(Color.WHITE);
        title.setFont(FONT_TITLE);
        JLabel sub = new JLabel("24 Produk & Obat  |  10 Wilayah Home-Visit Malang Raya  |  Sorting, Searching, BST, Greedy, Huffman, Dijkstra");
        sub.setForeground(PRIMARY_SOFT);
        sub.setFont(FONT_SUB);
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Tabs utama
        tabs.setFont(FONT_B);
        tabs.setBackground(BG_MAIN);
        tabs.setForeground(TEXT_PRIMARY);
        tabs.setBorder(new EmptyBorder(8, 12, 12, 12));
        tabs.setFocusable(false);

        tabs.addTab("  1. Katalog  ", panelKatalog());
        tabs.addTab("  2. Sorting  ", panelSorting());
        tabs.addTab("  3. Searching  ", panelSearching());
        tabs.addTab("  4. BST  ", panelBST());
        tabs.addTab("  5. Greedy  ", panelGreedy());
        tabs.addTab("  6. Huffman  ", panelHuffman());
        tabs.addTab("  7. Graph  ", panelGraph());
        add(tabs, BorderLayout.CENTER);
    }

    // ---------- Helper UI & Komponen Bersama ----------
    static DefaultTableModel readOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    static DefaultTableModel modelProduk(SistemVetStore.Produk[] arr) {
        String[] cols = {"Kode", "Nama Produk", "Kategori", "Hewan", "Modal", "Harga Jual", "Profit", "Stok"};
        DefaultTableModel m = readOnlyModel(cols);
        for (SistemVetStore.Produk p : arr) {
            m.addRow(new Object[]{
                p.kode, p.nama, p.kategori, p.hewan,
                SistemVetStore.rp(p.hargaBeli), SistemVetStore.rp(p.hargaJual),
                SistemVetStore.rp(p.profit()), p.stok
            });
        }
        return m;
    }

    static JTable styleTable(DefaultTableModel m, int[] colWidths, int[] rightCols, int[] monoCols) {
        JTable t = new JTable(m);
        t.setFont(FONT_UI);
        t.setForeground(TEXT_PRIMARY);
        t.setBackground(SURFACE);
        t.setRowHeight(28);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(BORDER_SUBTLE);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(PRIMARY_SOFT);
        t.setSelectionForeground(TEXT_PRIMARY);
        t.setAutoCreateRowSorter(false);
        applyTableFormatting(t, colWidths, rightCols, monoCols);
        return t;
    }

    static void applyTableFormatting(JTable t, int[] colWidths, int[] rightCols, int[] monoCols) {
        Set<Integer> rightSet = new HashSet<>();
        if (rightCols != null) for (int c : rightCols) rightSet.add(c);
        Set<Integer> monoSet = new HashSet<>();
        if (monoCols != null) for (int c : monoCols) monoSet.add(c);

        JTableHeader header = t.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setFont(FONT_B);
                lbl.setForeground(TEXT_PRIMARY);
                lbl.setBackground(BG_MAIN);
                lbl.setOpaque(true);
                lbl.setHorizontalAlignment(rightSet.contains(column) ? SwingConstants.RIGHT : SwingConstants.LEFT);
                lbl.setBorder(new CompoundBorder(
                        new MatteBorder(0, 0, 1, 0, BORDER_STRONG),
                        new EmptyBorder(0, 10, 0, 10)
                ));
                return lbl;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setFont(monoSet.contains(column) ? FONT_MONO : FONT_UI);
                lbl.setForeground(TEXT_PRIMARY);
                lbl.setHorizontalAlignment(rightSet.contains(column) ? SwingConstants.RIGHT : SwingConstants.LEFT);
                lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    lbl.setBackground(PRIMARY_SOFT);
                } else {
                    lbl.setBackground(row % 2 == 0 ? SURFACE : SURFACE_ALT);
                }
                return lbl;
            }
        };

        for (int i = 0; i < t.getColumnModel().getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
            if (colWidths != null && i < colWidths.length) {
                t.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
            }
        }
    }

    static JScrollPane wrapScroll(JComponent comp) {
        JScrollPane sp = new JScrollPane(comp);
        sp.setBorder(new LineBorder(BORDER_SUBTLE, 1));
        sp.getViewport().setBackground(SURFACE);
        return sp;
    }

    static JPanel panelToolbar(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(SURFACE);
        p.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        return p;
    }

    static JTextField styleField(JTextField tf) {
        tf.setFont(FONT_UI);
        tf.setForeground(TEXT_PRIMARY);
        tf.setBackground(SURFACE);
        tf.setBorder(new CompoundBorder(
                new LineBorder(BORDER_STRONG, 1),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return tf;
    }

    static <T> JComboBox<T> styleCombo(JComboBox<T> cb, T prototype) {
        cb.setFont(FONT_UI);
        cb.setForeground(TEXT_PRIMARY);
        cb.setBackground(SURFACE);
        if (prototype != null) cb.setPrototypeDisplayValue(prototype);
        return cb;
    }

    static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_SMALL);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    static JTextArea buatLogArea(int rows, String initialText) {
        JTextArea ta = new JTextArea(rows, 50);
        ta.setEditable(false);
        ta.setFont(FONT_MONO);
        ta.setForeground(TEXT_PRIMARY);
        ta.setBackground(SURFACE_ALT);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(new EmptyBorder(10, 12, 10, 12));
        ta.setText(initialText);
        return ta;
    }

    static void setLog(JTextArea ta, String text, boolean isError) {
        ta.setForeground(isError ? TEXT_ERROR : TEXT_PRIMARY);
        ta.setText(text);
        ta.setCaretPosition(0);
    }

    static JSplitPane buatSplit(JComponent top, JComponent bottom, double weight) {
        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, bottom);
        sp.setResizeWeight(weight);
        sp.setDividerSize(6);
        sp.setContinuousLayout(true);
        sp.setBorder(null);
        sp.setBackground(BG_MAIN);
        return sp;
    }

    static JButton tombolPrimary(String teks) {
        return buatTombol(teks, PRIMARY, PRIMARY_HOVER, PRIMARY_DARK, Color.WHITE, null);
    }

    static JButton tombolSecondary(String teks) {
        return buatTombol(teks, SURFACE, BG_MAIN, BORDER_SUBTLE, TEXT_PRIMARY, BORDER_STRONG);
    }

    static JButton buatTombol(String teks, Color bg, Color hoverBg, Color pressBg, Color fg, Color borderColor) {
        JButton b = new JButton(teks);
        b.setUI(new BasicButtonUI()); // Pastikan warna tombol tidak ditimpa WindowsButtonUI
        b.setFont(FONT_B);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (borderColor != null) {
            b.setBorder(new CompoundBorder(new LineBorder(borderColor, 1), new EmptyBorder(6, 13, 6, 13)));
        } else {
            b.setBorder(new EmptyBorder(7, 14, 7, 14));
        }
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { if (b.isEnabled()) b.setBackground(hoverBg); }
            @Override public void mouseExited(MouseEvent e)  { if (b.isEnabled()) b.setBackground(bg); }
            @Override public void mousePressed(MouseEvent e) { if (b.isEnabled()) b.setBackground(pressBg); }
            @Override public void mouseReleased(MouseEvent e){ if (b.isEnabled()) b.setBackground(b.getBounds().contains(e.getPoint()) ? hoverBg : bg); }
        });
        return b;
    }

    static Integer parseIntStrict(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    static int minHargaBeliProduk() {
        int min = Integer.MAX_VALUE;
        for (SistemVetStore.Produk p : SistemVetStore.data) {
            if (p.hargaBeli < min) min = p.hargaBeli;
        }
        return min;
    }

    // ---------- 1. TAB KATALOG ----------
    JPanel panelKatalog() {
        JPanel p = new JPanel(new BorderLayout(8, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.setBackground(BG_MAIN);

        JPanel infoBar = panelToolbar(new BorderLayout(16, 0));
        JLabel info = new JLabel("Katalog 24 Produk & Obat Vet Store");
        info.setFont(FONT_B);
        info.setForeground(TEXT_PRIMARY);
        info.setBorder(new EmptyBorder(0, 0, 0, 12));
        JLabel meta = new JLabel("Urutan awal array acak (kode 2001–2024)  |  Data tiruan buatan sendiri");
        meta.setFont(FONT_SMALL);
        meta.setForeground(TEXT_MUTED);
        meta.setBorder(new EmptyBorder(0, 8, 0, 4));
        infoBar.add(info, BorderLayout.WEST);
        infoBar.add(meta, BorderLayout.EAST);

        JTable tbl = styleTable(modelProduk(SistemVetStore.data), PRODUK_WIDTHS, PRODUK_RIGHT, PRODUK_MONO);
        p.add(infoBar, BorderLayout.NORTH);
        p.add(wrapScroll(tbl), BorderLayout.CENTER);
        return p;
    }

    // ---------- 2. TAB SORTING ----------
    JPanel panelSorting() {
        JPanel p = new JPanel(new BorderLayout(8, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.setBackground(BG_MAIN);

        JPanel ctrl = panelToolbar(new FlowLayout(FlowLayout.LEFT, 10, 2));
        cbSortAlg = styleCombo(new JComboBox<>(new String[]{
                "Bandingkan Semua", "Bubble Sort", "Selection Sort", "Insertion Sort", "Merge Sort"
        }), "Bandingkan Semua  ");
        cbSortKrit = styleCombo(new JComboBox<>(new String[]{
                "1. Kode", "2. Nama", "3. Harga Jual", "4. Stok", "5. Profit", "6. Rasio Profit/Modal"
        }), "6. Rasio Profit/Modal ");
        cbSortKrit.setSelectedIndex(2);
        cbSortArah = styleCombo(new JComboBox<>(new String[]{"Naik (Asc)", "Turun (Desc)"}), "Turun (Desc)  ");
        btnSortRun = tombolPrimary("Urutkan");

        ctrl.add(fieldLabel("Algoritma:")); ctrl.add(cbSortAlg);
        ctrl.add(fieldLabel("Kriteria:"));  ctrl.add(cbSortKrit);
        ctrl.add(fieldLabel("Arah:"));      ctrl.add(cbSortArah);
        ctrl.add(btnSortRun);

        JTable tbl = styleTable(modelProduk(SistemVetStore.data), PRODUK_WIDTHS, PRODUK_RIGHT, PRODUK_MONO);
        JTextArea log = buatLogArea(6, "Pilih algoritma, kriteria, dan arah pengurutan, lalu klik \"Urutkan\" untuk membandingkan jumlah perbandingan dan waktu eksekusi.");

        btnSortRun.addActionListener(e -> {
            int algIdx = cbSortAlg.getSelectedIndex();
            int k = cbSortKrit.getSelectedIndex() + 1;
            boolean asc = cbSortArah.getSelectedIndex() == 0;
            StringBuilder sb = new StringBuilder();
            SistemVetStore.Produk[] hasil = null;

            if (algIdx == 0) {
                sb.append(String.format("%-18s %-20s %-14s%n", "Algoritma", "Jml Perbandingan", "Waktu (ns)"));
                sb.append("----------------------------------------------------\n");
                for (SistemVetStore.AlgoritmaSort s : SistemVetStore.daftarSort) {
                    SistemVetStore.Produk[] c = SistemVetStore.data.clone();
                    SistemVetStore.cmp = 0;
                    long t0 = System.nanoTime();
                    s.urutkan(c, k, asc);
                    long dt = System.nanoTime() - t0;
                    sb.append(String.format("%-18s %-20d %-14d%n", s.nama(), SistemVetStore.cmp, dt));
                    hasil = c;
                }
            } else {
                SistemVetStore.AlgoritmaSort s = SistemVetStore.daftarSort[algIdx - 1];
                hasil = SistemVetStore.data.clone();
                SistemVetStore.cmp = 0;
                long t0 = System.nanoTime();
                s.urutkan(hasil, k, asc);
                long dt = System.nanoTime() - t0;
                sb.append(s.nama()).append(" selesai.\n");
                sb.append("Jumlah perbandingan: ").append(SistemVetStore.cmp)
                  .append("  |  Waktu: ").append(dt).append(" ns\n");
            }
            tbl.setModel(modelProduk(hasil));
            applyTableFormatting(tbl, PRODUK_WIDTHS, PRODUK_RIGHT, PRODUK_MONO);
            setLog(log, sb.toString(), false);
        });

        p.add(ctrl, BorderLayout.NORTH);
        p.add(buatSplit(wrapScroll(tbl), wrapScroll(log), 0.72), BorderLayout.CENTER);
        return p;
    }

    // ---------- 3. TAB SEARCHING ----------
    JPanel panelSearching() {
        JPanel p = new JPanel(new BorderLayout(8, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.setBackground(BG_MAIN);

        JPanel ctrl = panelToolbar(new FlowLayout(FlowLayout.LEFT, 10, 2));
        cbSearchMode = styleCombo(new JComboBox<>(new String[]{
                "Sequential Search (Nama)", "Sequential Search (Kode)", "Binary Search (Kode)"
        }), "Sequential Search (Nama)  ");
        tfSearch = styleField(new JTextField("vaksin", 18));
        btnSearchRun = tombolPrimary("Cari");

        ctrl.add(fieldLabel("Metode:")); ctrl.add(cbSearchMode);
        ctrl.add(fieldLabel("Kata kunci / Kode:")); ctrl.add(tfSearch);
        ctrl.add(btnSearchRun);

        JTable tbl = styleTable(modelProduk(new SistemVetStore.Produk[0]), PRODUK_WIDTHS, PRODUK_RIGHT, PRODUK_MONO);
        JTextArea log = buatLogArea(8, "Masukkan kata kunci nama produk (misal: \"vaksin\") atau kode produk (misal: 2007), lalu tekan Enter atau klik \"Cari\".");

        Runnable runSearch = () -> {
            int mode = cbSearchMode.getSelectedIndex();
            String q = tfSearch.getText().trim();
            StringBuilder sb = new StringBuilder();
            ArrayList<SistemVetStore.Produk> found = new ArrayList<>();

            if (mode == 0) {
                if (q.isEmpty()) {
                    tbl.setModel(modelProduk(new SistemVetStore.Produk[0]));
                    applyTableFormatting(tbl, PRODUK_WIDTHS, PRODUK_RIGHT, PRODUK_MONO);
                    setLog(log, "Kata kunci nama tidak boleh kosong. Masukkan sebagian nama produk (contoh: \"vaksin\" atau \"kucing\").", true);
                    return;
                }
                int langkah = 0;
                for (SistemVetStore.Produk item : SistemVetStore.data) {
                    langkah++;
                    if (item.nama.toLowerCase().contains(q.toLowerCase())) found.add(item);
                }
                sb.append("Sequential Search nama \"").append(q).append("\"\n");
                sb.append("Elemen diperiksa: ").append(langkah).append("  |  Ditemukan: ").append(found.size()).append(" produk\n");
                if (found.isEmpty()) sb.append("Tidak ada produk yang cocok dengan kata kunci tersebut.");
            } else {
                Integer kode = parseIntStrict(q);
                if (kode == null || kode <= 0) {
                    tbl.setModel(modelProduk(new SistemVetStore.Produk[0]));
                    applyTableFormatting(tbl, PRODUK_WIDTHS, PRODUK_RIGHT, PRODUK_MONO);
                    setLog(log, "Kode produk tidak valid. Masukkan angka kode positif (rentang katalog: 2001–2024, contoh: 2007).", true);
                    return;
                }

                if (mode == 1) {
                    int langkah = 0;
                    for (SistemVetStore.Produk item : SistemVetStore.data) {
                        langkah++;
                        if (item.kode == kode) { found.add(item); break; }
                    }
                    sb.append("Sequential Search kode ").append(kode).append(" -> diperiksa ").append(langkah).append(" elemen.\n");
                    sb.append(found.isEmpty() ? "Produk tidak ditemukan." : "Produk ditemukan.");
                } else {
                    SistemVetStore.Produk[] s = SistemVetStore.data.clone();
                    SistemVetStore.mergeSort(s, 0, s.length - 1, 1, true);
                    sb.append("Binary Search kode ").append(kode).append(" (salinan data diurutkan dulu dengan Merge Sort):\n");
                    int lo = 0, hi = s.length - 1, langkah = 0;
                    while (lo <= hi) {
                        int mid = (lo + hi) / 2;
                        langkah++;
                        sb.append(String.format("Langkah %d: low=%d, high=%d, mid=%d -> Kode %d%n", langkah, lo, hi, mid, s[mid].kode));
                        if (s[mid].kode == kode) { found.add(s[mid]); break; }
                        else if (s[mid].kode < kode) lo = mid + 1;
                        else hi = mid - 1;
                    }
                    sb.append(found.isEmpty() ? "Tidak ditemukan (" + langkah + " langkah)." : "Ditemukan dalam " + langkah + " langkah.");
                }
            }
            tbl.setModel(modelProduk(found.toArray(new SistemVetStore.Produk[0])));
            applyTableFormatting(tbl, PRODUK_WIDTHS, PRODUK_RIGHT, PRODUK_MONO);
            setLog(log, sb.toString(), false);
        };

        btnSearchRun.addActionListener(e -> runSearch.run());
        tfSearch.addActionListener(e -> runSearch.run());

        p.add(ctrl, BorderLayout.NORTH);
        p.add(buatSplit(wrapScroll(tbl), wrapScroll(log), 0.58), BorderLayout.CENTER);
        return p;
    }

    // ---------- 4. TAB BST + VISUAL POHON ----------
    static class BstCanvas extends JPanel {
        private static final long serialVersionUID = 1L;
        transient Set<Integer> highlight = new HashSet<>();
        int target = -1;

        BstCanvas() {
            setBackground(SURFACE);
            setBorder(new LineBorder(BORDER_SUBTLE, 1));
        }

        void setHighlight(Set<Integer> path, int tgt) {
            this.highlight = path;
            this.target = tgt;
            repaint();
        }

        int maxDepth(SistemVetStore.Node n) {
            if (n == null) return 0;
            return 1 + Math.max(maxDepth(n.kiri), maxDepth(n.kanan));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (SistemVetStore.root == null) return;

            Map<SistemVetStore.Node, Point> pos = new HashMap<>();
            int[] idx = {0};
            int n = SistemVetStore.data.length;
            int depthCount = Math.max(1, maxDepth(SistemVetStore.root) - 1);
            int padX = 32;
            int padTop = 36;
            int padBot = 28;
            int availH = Math.max(120, getHeight() - padTop - padBot);
            int dy = Math.max(36, Math.min(56, availH / depthCount));
            double stepX = (double) Math.max(100, getWidth() - padX * 2) / Math.max(1, n - 1);

            assignPos(SistemVetStore.root, 0, idx, pos, padX, stepX, padTop, dy);
            drawEdges(g2, SistemVetStore.root, pos);
            drawNodes(g2, SistemVetStore.root, pos);
            drawLegend(g2);
        }

        void assignPos(SistemVetStore.Node n, int depth, int[] idx, Map<SistemVetStore.Node, Point> pos,
                       int padX, double stepX, int padTop, int dy) {
            if (n == null) return;
            assignPos(n.kiri, depth + 1, idx, pos, padX, stepX, padTop, dy);
            pos.put(n, new Point((int) (padX + idx[0]++ * stepX), padTop + depth * dy));
            assignPos(n.kanan, depth + 1, idx, pos, padX, stepX, padTop, dy);
        }

        void drawEdges(Graphics2D g2, SistemVetStore.Node n, Map<SistemVetStore.Node, Point> pos) {
            if (n == null) return;
            Point p = pos.get(n);
            if (n.kiri != null) {
                Point c = pos.get(n.kiri);
                boolean hi = highlight.contains(n.p.kode) && highlight.contains(n.kiri.p.kode);
                g2.setColor(hi ? PATH_TEAL : new Color(203, 213, 225));
                g2.setStroke(new BasicStroke(hi ? 2.6f : 1.4f));
                g2.drawLine(p.x, p.y, c.x, c.y);
                drawEdges(g2, n.kiri, pos);
            }
            if (n.kanan != null) {
                Point c = pos.get(n.kanan);
                boolean hi = highlight.contains(n.p.kode) && highlight.contains(n.kanan.p.kode);
                g2.setColor(hi ? PATH_TEAL : new Color(203, 213, 225));
                g2.setStroke(new BasicStroke(hi ? 2.6f : 1.4f));
                g2.drawLine(p.x, p.y, c.x, c.y);
                drawEdges(g2, n.kanan, pos);
            }
        }

        void drawNodes(Graphics2D g2, SistemVetStore.Node n, Map<SistemVetStore.Node, Point> pos) {
            if (n == null) return;
            Point p = pos.get(n);
            int r = 16;
            boolean isTarget = (n.p.kode == target);
            boolean isPath = highlight.contains(n.p.kode);

            if (isTarget) {
                g2.setColor(ACCENT_SOFT);
                g2.fillOval(p.x - r - 4, p.y - r - 4, (r + 4) * 2, (r + 4) * 2);
                g2.setColor(ACCENT);
            } else if (isPath) {
                g2.setColor(PATH_TEAL);
            } else {
                g2.setColor(PRIMARY);
            }
            g2.fillOval(p.x - r, p.y - r, r * 2, r * 2);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            String s = String.valueOf(n.p.kode);
            g2.drawString(s, p.x - g2.getFontMetrics().stringWidth(s) / 2, p.y + 4);
            drawNodes(g2, n.kiri, pos);
            drawNodes(g2, n.kanan, pos);
        }

        void drawLegend(Graphics2D g2) {
            int x = 14, y = 18;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            x = drawLegendItem(g2, x, y, PRIMARY, "Simpul BST");
            x = drawLegendItem(g2, x + 14, y, PATH_TEAL, "Jalur Pencarian");
            drawLegendItem(g2, x + 14, y, ACCENT, "Target / Hasil");
        }

        int drawLegendItem(Graphics2D g2, int x, int y, Color col, String label) {
            g2.setColor(col);
            g2.fillOval(x, y - 9, 10, 10);
            g2.setColor(TEXT_MUTED);
            g2.drawString(label, x + 14, y);
            return x + 14 + g2.getFontMetrics().stringWidth(label);
        }
    }

    JPanel panelBST() {
        JPanel p = new JPanel(new BorderLayout(8, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.setBackground(BG_MAIN);

        JPanel ctrl = panelToolbar(new FlowLayout(FlowLayout.LEFT, 10, 2));
        tfBstKode = styleField(new JTextField("2014", 8));
        btnBstSearch = tombolPrimary("Search");
        btnBstPred = tombolSecondary("Predecessor");
        btnBstSucc = tombolSecondary("Successor");
        btnBstInorder = tombolSecondary("Inorder");

        ctrl.add(fieldLabel("Kode Produk:")); ctrl.add(tfBstKode);
        ctrl.add(btnBstSearch); ctrl.add(btnBstPred); ctrl.add(btnBstSucc); ctrl.add(btnBstInorder);

        bstCanvas = new BstCanvas();
        JTextArea log = buatLogArea(5, "Masukkan kode produk (2001–2024) lalu pilih Search, Predecessor, Successor, atau Inorder Traversal.");

        Runnable runBstSearch = () -> {
            Integer kode = parseIntStrict(tfBstKode.getText());
            if (kode == null || kode <= 0) {
                bstCanvas.setHighlight(Collections.emptySet(), -1);
                setLog(log, "Kode produk tidak valid. Masukkan angka kode bulat positif (contoh: 2014).", true);
                return;
            }
            SistemVetStore.Node cur = SistemVetStore.root;
            Set<Integer> path = new HashSet<>();
            StringBuilder jalur = new StringBuilder();
            while (cur != null) {
                path.add(cur.p.kode);
                jalur.append(cur.p.kode);
                if (kode == cur.p.kode) break;
                jalur.append(" -> ");
                cur = kode < cur.p.kode ? cur.kiri : cur.kanan;
            }
            bstCanvas.setHighlight(path, cur != null ? cur.p.kode : -1);
            if (cur == null) {
                setLog(log, "Jalur pencarian: " + jalur + " -> null\nKode " + kode + " tidak ditemukan di BST.", false);
            } else {
                setLog(log, "Jalur pencarian: " + jalur + "\nDitemukan: [" + cur.p.kode + "] " + cur.p.nama
                        + " (" + cur.p.kategori + ", " + SistemVetStore.rp(cur.p.hargaJual) + ")", false);
            }
        };

        btnBstSearch.addActionListener(e -> runBstSearch.run());
        tfBstKode.addActionListener(e -> runBstSearch.run());

        btnBstPred.addActionListener(e -> {
            Integer kode = parseIntStrict(tfBstKode.getText());
            if (kode == null || kode <= 0) {
                bstCanvas.setHighlight(Collections.emptySet(), -1);
                setLog(log, "Kode produk tidak valid. Masukkan angka kode bulat positif (contoh: 2010).", true);
                return;
            }
            SistemVetStore.Node n = SistemVetStore.predecessor(kode);
            if (n == null) {
                bstCanvas.setHighlight(Collections.emptySet(), -1);
                setLog(log, "Tidak ada predecessor untuk kode " + kode + " (tidak ada kode yang lebih kecil di BST).", false);
            } else {
                bstCanvas.setHighlight(Collections.singleton(n.p.kode), n.p.kode);
                setLog(log, "Predecessor dari " + kode + ": [" + n.p.kode + "] " + n.p.nama
                        + " (" + SistemVetStore.rp(n.p.hargaJual) + ")", false);
            }
        });

        btnBstSucc.addActionListener(e -> {
            Integer kode = parseIntStrict(tfBstKode.getText());
            if (kode == null || kode <= 0) {
                bstCanvas.setHighlight(Collections.emptySet(), -1);
                setLog(log, "Kode produk tidak valid. Masukkan angka kode bulat positif (contoh: 2010).", true);
                return;
            }
            SistemVetStore.Node n = SistemVetStore.successor(kode);
            if (n == null) {
                bstCanvas.setHighlight(Collections.emptySet(), -1);
                setLog(log, "Tidak ada successor untuk kode " + kode + " (tidak ada kode yang lebih besar di BST).", false);
            } else {
                bstCanvas.setHighlight(Collections.singleton(n.p.kode), n.p.kode);
                setLog(log, "Successor dari " + kode + ": [" + n.p.kode + "] " + n.p.nama
                        + " (" + SistemVetStore.rp(n.p.hargaJual) + ")", false);
            }
        });

        btnBstInorder.addActionListener(e -> {
            ArrayList<SistemVetStore.Produk> out = new ArrayList<>();
            SistemVetStore.inorder(SistemVetStore.root, out);
            bstCanvas.setHighlight(Collections.emptySet(), -1);
            StringBuilder sb = new StringBuilder("Inorder Traversal (otomatis terurut Kode 2001..2024):\n");
            for (int i = 0; i < out.size(); i++) {
                sb.append(out.get(i).kode);
                if (i < out.size() - 1) sb.append(", ");
                if ((i + 1) % 12 == 0) sb.append("\n");
            }
            setLog(log, sb.toString(), false);
        });

        p.add(ctrl, BorderLayout.NORTH);
        p.add(buatSplit(bstCanvas, wrapScroll(log), 0.82), BorderLayout.CENTER);
        return p;
    }

    // ---------- 5. TAB GREEDY ----------
    JPanel panelGreedy() {
        JPanel p = new JPanel(new BorderLayout(8, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.setBackground(BG_MAIN);

        JPanel ctrl = panelToolbar(new GridLayout(2, 1, 0, 6));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row1.setOpaque(false);
        tfAnggaran = styleField(new JTextField("1000000", 11));
        tfBatasUnit = styleField(new JTextField("10", 5));
        btnRestock = tombolPrimary("Hitung Restock Greedy");
        row1.add(fieldLabel("Anggaran Restock (Rp):")); row1.add(tfAnggaran);
        row1.add(fieldLabel("Maks Unit/Produk:"));      row1.add(tfBatasUnit);
        row1.add(btnRestock);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row2.setOpaque(false);
        tfRuteTujuan = styleField(new JTextField("", 20));
        tfRuteTujuan.setToolTipText("1=Tlogomas, 2=Suhat, 3=Ijen, 4=Blimbing, 5=Sawojajar, 6=Sukun, 7=Batu, 8=Singosari, 9=Kepanjen");
        btnRuteGreedy = tombolSecondary("Hitung Rute Home-Visit");
        JLabel hintWilayah = new JLabel("(1–9 = indeks wilayah; kosong = semua)");
        hintWilayah.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hintWilayah.setForeground(TEXT_MUTED);
        hintWilayah.setBorder(new EmptyBorder(0, 0, 0, 16));
        row2.add(fieldLabel("Indeks Wilayah 1–9:")); row2.add(tfRuteTujuan);
        row2.add(btnRuteGreedy);
        row2.add(hintWilayah);

        ctrl.add(row1);
        ctrl.add(row2);

        String[] colsRestock = {"Kode", "Nama Produk", "Margin", "Unit", "Total Modal", "Est. Profit"};
        int[] widthsRestock = {70, 260, 100, 75, 135, 135};
        int[] rightRestock = {0, 2, 3, 4, 5};
        int[] monoRestock = {0};

        String[] colsRute = {"Langkah", "Dari Wilayah", "Ke Wilayah", "Jarak (km)", "Kumulatif (km)"};
        int[] widthsRute = {85, 220, 220, 120, 130};
        int[] rightRute = {0, 3, 4};

        JTable tbl = styleTable(readOnlyModel(colsRestock), widthsRestock, rightRestock, monoRestock);
        JTextArea log = buatLogArea(7, "Masukkan anggaran dan batas unit untuk optimasi restock, atau tentukan indeks wilayah 1–9 untuk rute home-visit Nearest Neighbor.");

        Runnable runRestock = () -> {
            Integer anggaran = parseIntStrict(tfAnggaran.getText());
            Integer batas = parseIntStrict(tfBatasUnit.getText());
            int minModal = minHargaBeliProduk();
            if (anggaran == null || anggaran < minModal) {
                tbl.setModel(readOnlyModel(colsRestock));
                applyTableFormatting(tbl, widthsRestock, rightRestock, monoRestock);
                setLog(log, "Anggaran tidak valid. Masukkan angka minimal " + SistemVetStore.rp(minModal) + " (harga modal produk termurah).", true);
                return;
            }
            if (batas == null || batas <= 0) {
                tbl.setModel(readOnlyModel(colsRestock));
                applyTableFormatting(tbl, widthsRestock, rightRestock, monoRestock);
                setLog(log, "Batas maksimum unit per produk harus berupa angka bulat lebih dari 0 (contoh: 10).", true);
                return;
            }

            SistemVetStore.Produk[] c = SistemVetStore.data.clone();
            SistemVetStore.mergeSort(c, 0, c.length - 1, 6, false);
            int sisa = anggaran, totalUnit = 0;
            long totalModal = 0, totalProfit = 0;

            DefaultTableModel m = readOnlyModel(colsRestock);
            for (SistemVetStore.Produk item : c) {
                int unit = Math.min(batas, sisa / item.hargaBeli);
                if (unit <= 0) continue;
                long modal = (long) unit * item.hargaBeli;
                long prof = (long) unit * item.profit();
                sisa -= (int) modal;
                totalModal += modal; totalProfit += prof; totalUnit += unit;
                m.addRow(new Object[]{
                    item.kode, item.nama, String.format("%.1f%%", item.rasioProfit() * 100.0),
                    unit, SistemVetStore.rp(modal), SistemVetStore.rp(prof)
                });
                if (sisa < minModal) break;
            }
            tbl.setModel(m);
            applyTableFormatting(tbl, widthsRestock, rightRestock, monoRestock);
            setLog(log, String.format(
                "Hasil Greedy Restock (urut rasio profit/modal tertinggi):%n" +
                "Total unit dibeli : %d unit (%d jenis produk)%n" +
                "Total modal       : %s dari %s (sisa %s)%n" +
                "Estimasi profit   : %s%n" +
                "Catatan: greedy cepat, tetapi tidak selalu optimal mutlak pada unit utuh (0/1 knapsack).",
                totalUnit, m.getRowCount(), SistemVetStore.rp(totalModal), SistemVetStore.rp(anggaran),
                SistemVetStore.rp(sisa), SistemVetStore.rp(totalProfit)
            ), false);
        };

        Runnable runRute = () -> {
            int n = SistemVetStore.lokasi.length;
            int[][] d = SistemVetStore.hitungSemuaJarak();
            String in = tfRuteTujuan.getText().trim();
            ArrayList<Integer> tujuan = new ArrayList<>();
            if (in.isEmpty()) {
                for (int i = 1; i < n; i++) tujuan.add(i);
            } else {
                for (String tok : in.split("[,\\s]+")) {
                    Integer v = parseIntStrict(tok);
                    if (v != null && v >= 1 && v < n && !tujuan.contains(v)) tujuan.add(v);
                }
            }
            if (tujuan.isEmpty()) {
                tbl.setModel(readOnlyModel(colsRute));
                applyTableFormatting(tbl, widthsRute, rightRute, null);
                setLog(log, "Tidak ada indeks wilayah valid (1–9). Contoh masukan: \"1 3 7\" atau biarkan kosong untuk semua wilayah.", true);
                return;
            }

            DefaultTableModel m = readOnlyModel(colsRute);
            int cur = 0, total = 0, langkah = 0;
            StringBuilder rute = new StringBuilder(SistemVetStore.lokasi[0]);
            while (!tujuan.isEmpty()) {
                int best = 0;
                for (int i = 1; i < tujuan.size(); i++) {
                    if (d[cur][tujuan.get(i)] < d[cur][tujuan.get(best)]) best = i;
                }
                int nxt = tujuan.get(best);
                langkah++;
                int jarak = d[cur][nxt];
                total += jarak;
                m.addRow(new Object[]{langkah, SistemVetStore.lokasi[cur], SistemVetStore.lokasi[nxt], jarak + " km", total + " km"});
                rute.append(" -> ").append(SistemVetStore.lokasi[nxt]);
                cur = nxt;
                tujuan.remove(best);
            }
            int balik = d[cur][0];
            total += balik;
            m.addRow(new Object[]{"Kembali", SistemVetStore.lokasi[cur], SistemVetStore.lokasi[0], balik + " km", total + " km"});
            rute.append(" -> ").append(SistemVetStore.lokasi[0]);

            tbl.setModel(m);
            applyTableFormatting(tbl, widthsRute, rightRute, null);
            setLog(log, String.format(
                "Hasil Greedy Nearest Neighbor (dari Klinik Pusat Dinoyo):%n" +
                "Rute lengkap : %s%n" +
                "Total jarak  : %d km (%d wilayah tujuan + kembali ke klinik)",
                rute, total, langkah
            ), false);
        };

        btnRestock.addActionListener(e -> runRestock.run());
        tfAnggaran.addActionListener(e -> runRestock.run());
        tfBatasUnit.addActionListener(e -> runRestock.run());
        btnRuteGreedy.addActionListener(e -> runRute.run());
        tfRuteTujuan.addActionListener(e -> runRute.run());

        p.add(ctrl, BorderLayout.NORTH);
        p.add(buatSplit(wrapScroll(tbl), wrapScroll(log), 0.60), BorderLayout.CENTER);
        return p;
    }

    // ---------- 6. TAB HUFFMAN ----------
    JPanel panelHuffman() {
        JPanel p = new JPanel(new BorderLayout(8, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.setBackground(BG_MAIN);

        JPanel ctrl = panelToolbar(new FlowLayout(FlowLayout.LEFT, 10, 2));
        cbHuffSumber = styleCombo(new JComboBox<>(new String[]{
                "Teks Kategori & Hewan", "Teks Nama Produk", "Teks Bebas"
        }), "Teks Kategori & Hewan      ");
        tfHuffBebas = styleField(new JTextField("aabbbc", 16));
        tfHuffBebas.setEnabled(false); // Aktif hanya saat "Teks Bebas" dipilih
        btnHuffRun = tombolPrimary("Jalankan Huffman");

        cbHuffSumber.addActionListener(e -> {
            boolean freeMode = cbHuffSumber.getSelectedIndex() == 2;
            tfHuffBebas.setEnabled(freeMode);
            tfHuffBebas.setBackground(freeMode ? SURFACE : BG_MAIN);
            if (freeMode) tfHuffBebas.requestFocusInWindow();
        });

        ctrl.add(fieldLabel("Sumber Teks:")); ctrl.add(cbHuffSumber);
        ctrl.add(fieldLabel("Teks bebas:"));  ctrl.add(tfHuffBebas);
        ctrl.add(btnHuffRun);

        String[] colsHuff = {"Karakter", "Frekuensi", "Kode Huffman"};
        int[] widthsHuff = {180, 140, 280};
        int[] rightHuff = {1};
        int[] monoHuff = {0, 2};

        JTable tbl = styleTable(readOnlyModel(colsHuff), widthsHuff, rightHuff, monoHuff);
        JTextArea log = buatLogArea(9, "Pilih sumber teks katalog atau pilih \"Teks Bebas\", lalu klik \"Jalankan Huffman\" untuk melihat tabel kode dan rasio kompresi.");

        Runnable runHuff = () -> {
            int mode = cbHuffSumber.getSelectedIndex();
            StringBuilder sbTeks = new StringBuilder();
            if (mode == 0) {
                for (int i = 0; i < SistemVetStore.data.length; i++) {
                    if (i > 0) sbTeks.append(' ');
                    sbTeks.append(SistemVetStore.data[i].kategori).append('-').append(SistemVetStore.data[i].hewan);
                }
            } else if (mode == 1) {
                for (int i = 0; i < SistemVetStore.data.length; i++) {
                    if (i > 0) sbTeks.append(' ');
                    sbTeks.append(SistemVetStore.data[i].nama);
                }
            } else {
                sbTeks.append(tfHuffBebas.getText());
            }
            String teks = sbTeks.toString();
            if (teks.isEmpty()) {
                tbl.setModel(readOnlyModel(colsHuff));
                applyTableFormatting(tbl, widthsHuff, rightHuff, monoHuff);
                setLog(log, "Teks masukan kosong. Masukkan minimal satu karakter pada kolom \"Teks bebas\".", true);
                return;
            }

            LinkedHashMap<Character, Integer> frek = new LinkedHashMap<>();
            for (char c : teks.toCharArray()) frek.merge(c, 1, Integer::sum);

            ArrayList<SistemVetStore.HNode> antrean = new ArrayList<>();
            for (Map.Entry<Character, Integer> en : frek.entrySet()) {
                SistemVetStore.HNode h = new SistemVetStore.HNode();
                h.ch = en.getKey(); h.freq = en.getValue();
                antrean.add(h);
            }
            StringBuilder steps = new StringBuilder();
            int langkah = 0;
            while (antrean.size() > 1) {
                int i1 = SistemVetStore.indeksMin(antrean, -1);
                int i2 = SistemVetStore.indeksMin(antrean, i1);
                SistemVetStore.HNode a = antrean.get(i1), b = antrean.get(i2);
                SistemVetStore.HNode induk = new SistemVetStore.HNode();
                induk.freq = a.freq + b.freq; induk.kiri = a; induk.kanan = b;
                langkah++;
                if (langkah <= 5) {
                    steps.append(String.format("  %d. gabung %s(%d) + %s(%d) = %d%n", langkah,
                        a.daun() ? "'" + SistemVetStore.namaChar(a.ch) + "'" : "*", a.freq,
                        b.daun() ? "'" + SistemVetStore.namaChar(b.ch) + "'" : "*", b.freq, induk.freq));
                }
                antrean.remove(Math.max(i1, i2));
                antrean.remove(Math.min(i1, i2));
                antrean.add(induk);
            }
            SistemVetStore.HNode akar = antrean.get(0);
            LinkedHashMap<Character, String> kode = new LinkedHashMap<>();
            SistemVetStore.buatKode(akar, "", kode);

            DefaultTableModel m = readOnlyModel(colsHuff);
            for (Map.Entry<Character, String> en : kode.entrySet()) {
                m.addRow(new Object[]{SistemVetStore.namaChar(en.getKey()), frek.get(en.getKey()), en.getValue()});
            }
            tbl.setModel(m);
            applyTableFormatting(tbl, widthsHuff, rightHuff, monoHuff);

            StringBuilder enc = new StringBuilder();
            for (char c : teks.toCharArray()) enc.append(kode.get(c));
            String bits = enc.toString();

            StringBuilder dec = new StringBuilder();
            if (akar.daun()) {
                for (int i = 0; i < bits.length(); i++) dec.append(akar.ch);
            } else {
                SistemVetStore.HNode cur = akar;
                for (int i = 0; i < bits.length(); i++) {
                    cur = bits.charAt(i) == '0' ? cur.kiri : cur.kanan;
                    if (cur.daun()) { dec.append(cur.ch); cur = akar; }
                }
            }
            int bitAsli = teks.length() * 8;
            double hemat = 100.0 * (bitAsli - bits.length()) / bitAsli;
            String tampil = bits.length() > 96 ? bits.substring(0, 96) + "..." : bits;

            // Ringkasan utama diletakkan di bagian atas agar langsung terlihat tanpa menggulir
            setLog(log, String.format(
                "Ukuran asli (8-bit): %d bit  ->  Ukuran Huffman: %d bit  (Hemat %.2f%%)%n" +
                "Verifikasi decoding: %s  |  Panjang teks: %d karakter (%d unik)%n" +
                "Cuplikan encoding  : %s%n" +
                "Langkah awal pohon (%d total penggabungan):%n%s",
                bitAsli, bits.length(), hemat,
                dec.toString().equals(teks) ? "YA (100% utuh)" : "TIDAK",
                teks.length(), frek.size(), tampil, langkah, steps
            ), false);
        };

        btnHuffRun.addActionListener(e -> runHuff.run());
        tfHuffBebas.addActionListener(e -> runHuff.run());

        p.add(ctrl, BorderLayout.NORTH);
        p.add(buatSplit(wrapScroll(tbl), wrapScroll(log), 0.56), BorderLayout.CENTER);
        return p;
    }

    // ---------- 7. TAB GRAPH + VISUAL PETA MALANG RAYA ----------
    static class GraphCanvas extends JPanel {
        private static final long serialVersionUID = 1L;
        // Posisi relatif (0..1) 10 wilayah Malang Raya — disusun agar label & ruas tidak bertumpuk
        static final double[][] POS = {
            {0.31, 0.38}, // 0 Dinoyo
            {0.21, 0.23}, // 1 Tlogomas
            {0.48, 0.28}, // 2 Suhat
            {0.41, 0.59}, // 3 Ijen
            {0.67, 0.31}, // 4 Blimbing
            {0.68, 0.62}, // 5 Sawojajar
            {0.41, 0.84}, // 6 Sukun
            {0.08, 0.13}, // 7 Batu
            {0.86, 0.14}, // 8 Singosari
            {0.84, 0.85}  // 9 Kepanjen
        };
        ArrayList<Integer> ruteAktif = new ArrayList<>();

        GraphCanvas() {
            setBackground(SURFACE);
            setBorder(new LineBorder(BORDER_SUBTLE, 1));
        }

        void setRute(ArrayList<Integer> rute) {
            this.ruteAktif = rute;
            repaint();
        }

        boolean inRuteEdge(int u, int v) {
            for (int i = 0; i < ruteAktif.size() - 1; i++) {
                int a = ruteAktif.get(i), b = ruteAktif.get(i + 1);
                if ((a == u && b == v) || (a == v && b == u)) return true;
            }
            return false;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int padX = 56, padTop = 30, padBot = 36;
            int w = Math.max(200, getWidth() - padX * 2);
            int h = Math.max(160, getHeight() - padTop - padBot);
            int n = SistemVetStore.lokasi.length;

            int[] xs = new int[n], ys = new int[n];
            for (int i = 0; i < n; i++) {
                xs[i] = padX + (int) (POS[i][0] * w);
                ys[i] = padTop + (int) (POS[i][1] * h);
            }

            // 1. Gambar ruas non-aktif dulu, lalu ruas aktif di atasnya
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i < n; i++) {
                    for (int j = i + 1; j < n; j++) {
                        if (SistemVetStore.graf[i][j] <= 0) continue;
                        boolean hi = inRuteEdge(i, j);
                        if ((pass == 0 && hi) || (pass == 1 && !hi)) continue;
                        g2.setStroke(new BasicStroke(hi ? 3.5f : 1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.setColor(hi ? ACCENT : new Color(180, 192, 208));
                        g2.drawLine(xs[i], ys[i], xs[j], ys[j]);
                    }
                }
            }

            // 2. Gambar label bobot jarak dalam pill putih agar tidak menabrak garis/teks
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    if (SistemVetStore.graf[i][j] <= 0) continue;
                    boolean hi = inRuteEdge(i, j);
                    int mx = (xs[i] + xs[j]) / 2;
                    int my = (ys[i] + ys[j]) / 2;
                    // Geser sedikit agar pill jarak tidak bertumpuk dengan label simpul/garis
                    if (i == 0 && j == 3) { mx += 10; my += 4; }
                    if (i == 2 && j == 3) { mx += 14; my += 4; }
                    if (i == 1 && j == 2) { my -= 9; }
                    if (i == 4 && j == 5) { mx += 16; }
                    String lbl = SistemVetStore.graf[i][j] + " km";
                    g2.setFont(new Font("Segoe UI", hi ? Font.BOLD : Font.PLAIN, 10));
                    FontMetrics fm = g2.getFontMetrics();
                    int tw = fm.stringWidth(lbl);
                    int th = fm.getAscent();
                    int px = mx - tw / 2 - 4;
                    int py = my - th / 2 - 3;
                    int pw = tw + 8;
                    int ph = th + 6;
                    g2.setColor(hi ? ACCENT_SOFT : SURFACE);
                    g2.fillRoundRect(px, py, pw, ph, 8, 8);
                    g2.setStroke(new BasicStroke(1f));
                    g2.setColor(hi ? ACCENT : BORDER_SUBTLE);
                    g2.drawRoundRect(px, py, pw, ph, 8, 8);
                    g2.setColor(hi ? ACCENT : TEXT_MUTED);
                    g2.drawString(lbl, mx - tw / 2, my + th / 2 - 1);
                }
            }

            // 3. Gambar 10 simpul wilayah + label dengan latar tipis
            for (int i = 0; i < n; i++) {
                int x = xs[i], y = ys[i];
                boolean hi = ruteAktif.contains(i);
                int r = 17;
                if (hi) {
                    g2.setColor(ACCENT_SOFT);
                    g2.fillOval(x - r - 4, y - r - 4, (r + 4) * 2, (r + 4) * 2);
                }
                g2.setColor(hi ? ACCENT : PRIMARY);
                g2.fillOval(x - r, y - r, r * 2, r * 2);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String idx = String.valueOf(i);
                g2.drawString(idx, x - g2.getFontMetrics().stringWidth(idx) / 2, y + 4);

                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                FontMetrics fm = g2.getFontMetrics();
                String lbl = SistemVetStore.lokasi[i] + (i == 0 ? " (Klinik)" : "");
                int lw = fm.stringWidth(lbl);
                int lx, ly;
                if (i == 4 || i == 8) {
                    // Blimbing & Singosari: label di atas simpul agar bebas dari ruas ke selatan
                    lx = x - lw / 2;
                    ly = y - r - 7;
                } else if (i == 3) {
                    // Ijen: label di sebelah kiri agar ruas vertikal Ijen–Sukun (4 km) terbuka penuh
                    lx = x - r - lw - 8;
                    ly = y + 4;
                } else if (i == 0) {
                    // Dinoyo: geser sedikit ke kiri bawah agar jauh dari ruas Dinoyo–Ijen (5 km)
                    lx = x - lw / 2 - 14;
                    ly = y + r + 14;
                } else {
                    lx = x - lw / 2;
                    ly = y + r + 14;
                }
                g2.setColor(new Color(255, 255, 255, 225));
                g2.fillRoundRect(lx - 3, ly - fm.getAscent(), lw + 6, fm.getHeight() - 1, 6, 6);
                g2.setColor(TEXT_PRIMARY);
                g2.drawString(lbl, lx, ly);
            }

            // 4. Legenda ringkas di kiri bawah
            int lx = 14, ly = getHeight() - 12;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(new Color(180, 192, 208));
            g2.drawLine(lx, ly - 4, lx + 18, ly - 4);
            g2.setColor(TEXT_MUTED);
            g2.drawString("Ruas jalan", lx + 23, ly);
            int lx2 = lx + 92;
            g2.setStroke(new BasicStroke(3f));
            g2.setColor(ACCENT);
            g2.drawLine(lx2, ly - 4, lx2 + 18, ly - 4);
            g2.setColor(TEXT_MUTED);
            g2.drawString("Rute terpendek (Dijkstra)", lx2 + 23, ly);
        }
    }

    JPanel panelGraph() {
        JPanel p = new JPanel(new BorderLayout(8, 10));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.setBackground(BG_MAIN);

        JPanel ctrl = panelToolbar(new FlowLayout(FlowLayout.LEFT, 10, 2));
        cbAsal = styleCombo(new JComboBox<>(SistemVetStore.lokasi), "Sawojajar  ");
        cbTujuan = styleCombo(new JComboBox<>(SistemVetStore.lokasi), "Sawojajar  ");
        cbAsal.setSelectedIndex(7);   // Batu
        cbTujuan.setSelectedIndex(9); // Kepanjen
        btnDijkstra = tombolPrimary("Cari Rute Terpendek");
        btnSemuaJarak = tombolSecondary("Jarak dari Klinik Pusat");

        ctrl.add(fieldLabel("Asal:")); ctrl.add(cbAsal);
        ctrl.add(fieldLabel("Tujuan:")); ctrl.add(cbTujuan);
        ctrl.add(btnDijkstra); ctrl.add(btnSemuaJarak);

        graphCanvas = new GraphCanvas();
        JTextArea log = buatLogArea(5, "Pilih wilayah asal dan tujuan, lalu klik \"Cari Rute Terpendek\" untuk menjalankan algoritma Dijkstra.");

        btnDijkstra.addActionListener(e -> {
            int a = cbAsal.getSelectedIndex(), b = cbTujuan.getSelectedIndex();
            int n = SistemVetStore.lokasi.length;
            int[] dist = new int[n], prev = new int[n];
            SistemVetStore.dijkstra(a, dist, prev);
            if (dist[b] >= SistemVetStore.INF) {
                graphCanvas.setRute(new ArrayList<>());
                setLog(log, "Tidak ditemukan lintasan dari " + SistemVetStore.lokasi[a] + " ke " + SistemVetStore.lokasi[b] + ".", true);
                return;
            }
            ArrayList<Integer> rute = new ArrayList<>();
            for (int cur = b; cur != -1; cur = prev[cur]) rute.add(0, cur);
            graphCanvas.setRute(rute);
            setLog(log, "Rute terpendek (Dijkstra): " + SistemVetStore.susunRute(prev, b)
                    + "\nJarak total: " + dist[b] + " km", false);
        });

        btnSemuaJarak.addActionListener(e -> {
            int n = SistemVetStore.lokasi.length;
            int[] dist = new int[n], prev = new int[n];
            SistemVetStore.dijkstra(0, dist, prev);
            graphCanvas.setRute(new ArrayList<>());
            StringBuilder sb = new StringBuilder("Jarak terpendek dari Klinik Pusat Dinoyo:\n");
            for (int i = 1; i < n; i++) {
                sb.append(String.format("%-11s : %-6s (%s)%n", SistemVetStore.lokasi[i], dist[i] + " km", SistemVetStore.susunRute(prev, i)));
            }
            setLog(log, sb.toString(), false);
        });

        p.add(ctrl, BorderLayout.NORTH);
        p.add(buatSplit(graphCanvas, wrapScroll(log), 0.82), BorderLayout.CENTER);
        return p;
    }

    // ---------- Mode Screenshot Otomatis (--screenshots, EDT-safe) ----------
    static void captureAllTabs(VetStoreGUI gui, File outDir) throws Exception {
        outDir.mkdirs();
        SwingUtilities.invokeAndWait(() -> gui.setVisible(true));

        // 1. Katalog
        SwingUtilities.invokeAndWait(() -> gui.tabs.setSelectedIndex(0));
        saveFrame(gui, new File(outDir, "01_katalog.png"));

        // 2. Sorting (Bandingkan semua, Harga Jual naik)
        SwingUtilities.invokeAndWait(() -> {
            gui.tabs.setSelectedIndex(1);
            gui.cbSortAlg.setSelectedIndex(0);
            gui.cbSortKrit.setSelectedIndex(2);
            gui.cbSortArah.setSelectedIndex(0);
            gui.btnSortRun.doClick();
        });
        saveFrame(gui, new File(outDir, "02_sorting.png"));

        // 3. Searching (Binary Search kode 2007)
        SwingUtilities.invokeAndWait(() -> {
            gui.tabs.setSelectedIndex(2);
            gui.cbSearchMode.setSelectedIndex(2);
            gui.tfSearch.setText("2007");
            gui.btnSearchRun.doClick();
        });
        saveFrame(gui, new File(outDir, "03_searching.png"));

        // 4. BST (Search 2014 + highlight jalur & tepi di pohon visual)
        SwingUtilities.invokeAndWait(() -> {
            gui.tabs.setSelectedIndex(3);
            gui.tfBstKode.setText("2014");
            gui.btnBstSearch.doClick();
        });
        saveFrame(gui, new File(outDir, "04_bst.png"));

        // 5. Greedy (Restock Rp1.000.000 maks 10 unit)
        SwingUtilities.invokeAndWait(() -> {
            gui.tabs.setSelectedIndex(4);
            gui.tfAnggaran.setText("1000000");
            gui.tfBatasUnit.setText("10");
            gui.btnRestock.doClick();
        });
        saveFrame(gui, new File(outDir, "05_greedy.png"));

        // 6. Huffman (Teks Kategori & Hewan)
        SwingUtilities.invokeAndWait(() -> {
            gui.tabs.setSelectedIndex(5);
            gui.cbHuffSumber.setSelectedIndex(0);
            gui.btnHuffRun.doClick();
        });
        saveFrame(gui, new File(outDir, "06_huffman.png"));

        // 7. Graph (Dijkstra Batu -> Kepanjen + highlight peta)
        SwingUtilities.invokeAndWait(() -> {
            gui.tabs.setSelectedIndex(6);
            gui.cbAsal.setSelectedIndex(7);
            gui.cbTujuan.setSelectedIndex(9);
            gui.btnDijkstra.doClick();
        });
        saveFrame(gui, new File(outDir, "07_graph.png"));

        SwingUtilities.invokeAndWait(gui::dispose);
    }

    static void saveFrame(JFrame frame, File file) throws Exception {
        Thread.sleep(220);
        BufferedImage[] holder = new BufferedImage[1];
        SwingUtilities.invokeAndWait(() -> {
            Component c = frame.getContentPane();
            BufferedImage img = new BufferedImage(c.getWidth(), c.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = img.createGraphics();
            c.printAll(g2);
            g2.dispose();
            holder[0] = img;
        });
        ImageIO.write(holder[0], "png", file);
        System.out.println("Saved GUI screenshot: " + file.getAbsolutePath());
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> {
            VetStoreGUI gui = new VetStoreGUI();
            if (args.length > 0 && args[0].equals("--screenshots")) {
                new Thread(() -> {
                    try {
                        captureAllTabs(gui, new File("screenshots_vet_gui"));
                        System.exit(0);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        System.exit(1);
                    }
                }, "ScreenshotCaptureThread").start();
            } else {
                gui.setVisible(true);
            }
        });
    }
}
