import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel admin untuk manajemen katalog dan stok buku (termasuk soft delete dengan proteksi pesanan aktif).
 */
class BookPanel extends JPanel {
    DefaultTableModel model;
    JTable table;
    JLabel totalLabel = new JLabel("0"), lowLabel = new JLabel("0"), assetLabel = new JLabel("Rp 0");
    private final List<Book> currentBooks = new ArrayList<>();

    BookPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(AdminDashboardApp.SOFT_PINK);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel stats = AdminDashboardApp.statsPanel(
                AdminDashboardApp.statCard("Total Judul Buku", totalLabel, AdminDashboardApp.HEADER_ROSE),
                AdminDashboardApp.statCard("Stok Menipis (< 5)", lowLabel, AdminDashboardApp.RED),
                AdminDashboardApp.statCard("Estimasi Nilai Aset", assetLabel, AdminDashboardApp.SAGE_GREEN)
        );
        add(AdminDashboardApp.pageHeader("Katalog & Stok Buku", stats), BorderLayout.NORTH);

        AdminRoundedPanel card = AdminDashboardApp.whiteCard();
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JLabel section = new JLabel("Daftar Buku");
        section.setFont(new Font("Segoe UI", Font.BOLD, 18));
        section.setForeground(AdminDashboardApp.DARK);
        JButton add = AdminDashboardApp.button("+ Tambah Buku", AdminDashboardApp.SAGE_GREEN);
        add.addActionListener(e -> openBookDialog(-1));
        toolbar.add(section, BorderLayout.WEST);
        toolbar.add(add, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Gambar", "ID Buku", "Judul Buku", "Penulis", "Kategori", "Stok", "Harga", "Aksi"}, 0) {
            public boolean isCellEditable(int row, int col) { return col == 7; }
        };
        table = new JTable(model);
        AdminDashboardApp.styleTable(table, 72);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        table.getColumnModel().getColumn(0).setPreferredWidth(85);
        table.getColumnModel().getColumn(1).setPreferredWidth(85);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setPreferredWidth(160);
        table.getColumnModel().getColumn(5).setPreferredWidth(65);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);
        table.getColumnModel().getColumn(7).setPreferredWidth(165);
        table.getColumnModel().getColumn(7).setMinWidth(160);

        table.getColumnModel().getColumn(0).setCellRenderer(new BookImageRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new StockRenderer());
        table.getColumnModel().getColumn(7).setCellRenderer(new ActionRenderer());
        table.getColumnModel().getColumn(7).setCellEditor(new BookActionEditor(this));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(AdminDashboardApp.WHITE);
        card.add(scrollPane, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        loadData();
        updateStats();
    }

    void loadData() {
        new SwingWorker<List<Book>, Void>() {
            protected List<Book> doInBackground() throws Exception {
                return Database.getBooks();
            }

            protected void done() {
                try {
                    currentBooks.clear();
                    currentBooks.addAll(get());
                    model.setRowCount(0);
                    for (Book book : currentBooks) {
                        model.addRow(new Object[]{book.imagePath, Database.bookNumber(book.id), book.title,
                                book.author, book.category, book.stock, AdminDashboardApp.rupiah(book.price), "Aksi"});
                    }
                    updateStats();
                } catch (Exception ex) {
                    AdminDashboardApp.showMessage("Gagal memuat buku: " + ex.getMessage());
                }
            }
        }.execute();
    }

    void openBookDialog(int row) {
        boolean editing = row >= 0;
        JTextField title = AdminDashboardApp.field(), author = AdminDashboardApp.field(),
                stock = AdminDashboardApp.field(), price = AdminDashboardApp.field(),
                image = AdminDashboardApp.field();

        JTextArea description = new JTextArea(3, 20);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setBorder(new EmptyBorder(6, 10, 6, 10));

        JScrollPane descScroll = new JScrollPane(description);
        descScroll.setPreferredSize(new Dimension(0, 72));
        descScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        descScroll.setBorder(BorderFactory.createLineBorder(AdminDashboardApp.HEADER_ROSE, 1, true));

        JComboBox<String> category = AdminDashboardApp.combo(
                "Fiksi Petualangan", "Fiksi Ilmiah & Romansa", "Fiksi Inspiratif",
                "Fiksi Pendidikan", "Self Improvement", "Drama Keluarga", "Fiksi Psikologis");

        if (editing) {
            title.setText(model.getValueAt(row, 2).toString());
            author.setText(model.getValueAt(row, 3).toString());
            category.setSelectedItem(model.getValueAt(row, 4).toString());
            stock.setText(model.getValueAt(row, 5).toString());
            price.setText(model.getValueAt(row, 6).toString().replaceAll("[^0-9]", ""));
            image.setText(model.getValueAt(row, 0).toString());
            if (row < currentBooks.size()) {
                description.setText(currentBooks.get(row).description);
            }
        } else {
            image.setText("");
        }

        JButton browse = AdminDashboardApp.button("Pilih Foto", AdminDashboardApp.SAGE_GREEN);
        browse.setPreferredSize(new Dimension(110, 38));
        browse.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(AdminDashboardApp.frame) == JFileChooser.APPROVE_OPTION)
                image.setText(chooser.getSelectedFile().getPath());
        });

        JPanel imageRow = new JPanel(new BorderLayout(8, 0));
        imageRow.setOpaque(false);
        imageRow.setPreferredSize(new Dimension(0, 38));
        imageRow.add(image, BorderLayout.CENTER);
        imageRow.add(browse, BorderLayout.EAST);

        JPanel stockPriceRow = new JPanel(new GridLayout(1, 2, 12, 0));
        stockPriceRow.setOpaque(false);
        stockPriceRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        stockPriceRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        stockPriceRow.add(AdminDashboardApp.formField("Stok Buku", stock));
        stockPriceRow.add(AdminDashboardApp.formField("Harga (Rp)", price));

        JPanel form = AdminDashboardApp.formPanel();
        form.add(AdminDashboardApp.formField("Judul Buku", title)); AdminDashboardApp.addGap(form);
        form.add(AdminDashboardApp.formField("Penulis", author)); AdminDashboardApp.addGap(form);
        form.add(AdminDashboardApp.formField("Kategori", category)); AdminDashboardApp.addGap(form);
        form.add(stockPriceRow); AdminDashboardApp.addGap(form);
        form.add(AdminDashboardApp.formField("Deskripsi Singkat", descScroll)); AdminDashboardApp.addGap(form);
        form.add(AdminDashboardApp.formField("Path Foto Buku", imageRow));

        AdminDashboardApp.showDialog(editing ? "Edit Detail Buku" : "Tambah Buku Baru", form, () -> {
            try {
                if (title.getText().trim().isEmpty() || author.getText().trim().isEmpty())
                    throw new IllegalArgumentException("Judul dan penulis wajib diisi.");
                int s = Integer.parseInt(stock.getText().trim());
                long p = Long.parseLong(price.getText().trim());
                if (s < 0 || p < 0) throw new IllegalArgumentException("Stok dan harga tidak boleh negatif.");
                if (p > Integer.MAX_VALUE) throw new IllegalArgumentException("Harga terlalu besar.");

                int id = editing ? AdminDashboardApp.idFromLabel(model.getValueAt(row, 1).toString(), "BK-") : 0;
                String imagePath = image.getText().trim();
                if ("assets/".equalsIgnoreCase(imagePath) || "assets\\".equalsIgnoreCase(imagePath)) {
                    imagePath = "";
                }
                Book book = new Book(id, title.getText().trim(), author.getText().trim(),
                        category.getSelectedItem().toString(), (int) p, imagePath,
                        description.getText().trim(), s);

                new SwingWorker<Void, Void>() {
                    protected Void doInBackground() throws Exception {
                        if (editing) {
                            Database.updateBook(book);
                        } else {
                            Database.insertBook(book);
                        }
                        return null;
                    }

                    protected void done() {
                        try {
                            get();
                            loadData();
                        } catch (Exception ex) {
                            AdminDashboardApp.showMessage("Gagal menyimpan buku: " + ex.getMessage());
                        }
                    }
                }.execute();
                return true;
            } catch (NumberFormatException ex) {
                AdminDashboardApp.showMessage("Stok dan harga harus berupa angka.");
            } catch (IllegalArgumentException ex) {
                AdminDashboardApp.showMessage(ex.getMessage());
            }
            return false;
        });
    }

    void editBook(int row) { openBookDialog(row); }

    void deleteBook(int row) {
        String bookTitle = model.getValueAt(row, 2).toString();
        int id = AdminDashboardApp.idFromLabel(model.getValueAt(row, 1).toString(), "BK-");
        new SwingWorker<Boolean, Void>() {
            protected Boolean doInBackground() throws Exception {
                return Database.hasActiveOrdersForBook(id);
            }

            protected void done() {
                try {
                    if (get()) {
                        AdminDashboardApp.showMessage("Buku <b>\"" + bookTitle + "\"</b> tidak dapat dihapus selama masih ada "
                                + "pesanan yang belum Selesai atau Dibatalkan.");
                        return;
                    }
                    if (AdminDashboardApp.showConfirm(
                            "Apakah kamu yakin ingin menghapus buku <b>\"" + bookTitle + "\"</b> dari katalog?")) {
                        new SwingWorker<Void, Void>() {
                            protected Void doInBackground() throws Exception {
                                Database.deleteBook(id);
                                return null;
                            }

                            protected void done() {
                                try {
                                    get();
                                    loadData();
                                } catch (Exception ex) {
                                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                                    AdminDashboardApp.showMessage("Gagal menghapus buku: " + cause.getMessage());
                                }
                            }
                        }.execute();
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    AdminDashboardApp.showMessage("Gagal memeriksa pesanan aktif buku: " + cause.getMessage());
                }
            }
        }.execute();
    }

    void updateStats() {
        int low = 0;
        long assets = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            int s = Integer.parseInt(model.getValueAt(i, 5).toString());
            long p = Long.parseLong(model.getValueAt(i, 6).toString().replaceAll("[^0-9]", ""));
            if (s < 5) low++;
            assets += (long) s * p;
        }
        totalLabel.setText(String.valueOf(model.getRowCount()));
        lowLabel.setText(String.valueOf(low));
        assetLabel.setText(AdminDashboardApp.rupiah(assets));
    }
}
