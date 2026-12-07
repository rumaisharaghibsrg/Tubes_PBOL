import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel admin untuk manajemen pesanan masuk, pembaruan status, dan penguncian pesanan final.
 */
class OrderPanel extends JPanel {
    DefaultTableModel model;
    JLabel total = new JLabel("0"), pending = new JLabel("0"), completed = new JLabel("0");

    OrderPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(AdminDashboardApp.SOFT_PINK);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel stats = AdminDashboardApp.statsPanel(
                AdminDashboardApp.statCard("Total Pesanan", total, AdminDashboardApp.HEADER_ROSE),
                AdminDashboardApp.statCard("Menunggu (Pending)", pending, AdminDashboardApp.RED),
                AdminDashboardApp.statCard("Pesanan Selesai", completed, AdminDashboardApp.SAGE_GREEN));
        add(AdminDashboardApp.pageHeader("Manajemen Pesanan", stats), BorderLayout.NORTH);

        AdminRoundedPanel card = AdminDashboardApp.whiteCard();
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JLabel heading = new JLabel("Daftar Pesanan");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(AdminDashboardApp.DARK);
        JButton add = AdminDashboardApp.button("+ Tambah Pesanan", AdminDashboardApp.SAGE_GREEN);
        add.addActionListener(e -> openOrderDialog(-1));
        toolbar.add(heading, BorderLayout.WEST);
        toolbar.add(add, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"No. Order", "Pelanggan", "Detail Item", "Total Harga", "Status", "Aksi"}, 0) {
            public boolean isCellEditable(int r, int c) { return c == 5; }
        };
        JTable table = new JTable(model);
        AdminDashboardApp.styleTable(table, 52);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setPreferredWidth(95);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(215);
        table.getColumnModel().getColumn(3).setPreferredWidth(125);
        table.getColumnModel().getColumn(4).setPreferredWidth(115);
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(5).setPreferredWidth(215);
        table.getColumnModel().getColumn(5).setMinWidth(210);
        table.getColumnModel().getColumn(5).setCellRenderer(new ActionRenderer("Perbarui Status", true));
        table.getColumnModel().getColumn(5).setCellEditor(new OrderActionEditor(this));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(AdminDashboardApp.WHITE);
        card.add(scrollPane, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        loadData();
        updateStats();
    }

    void loadData() {
        new SwingWorker<List<Order>, Void>() {
            protected List<Order> doInBackground() throws Exception {
                return Database.getOrders(null);
            }

            protected void done() {
                try {
                    model.setRowCount(0);
                    for (Order order : get()) {
                        StringBuilder detail = new StringBuilder();
                        for (CartItem item : order.items) {
                            if (detail.length() > 0) detail.append(", ");
                            detail.append(item.book.title).append(" (x").append(item.qty).append(")");
                        }
                        model.addRow(new Object[]{order.id, order.customerName, detail.toString(),
                                AdminDashboardApp.rupiah(order.total), order.status, "Aksi"});
                    }
                    updateStats();
                } catch (Exception ex) {
                    AdminDashboardApp.showMessage("Gagal memuat pesanan: " + ex.getMessage());
                }
            }
        }.execute();
    }

    void openOrderDialog(int row) {
        boolean editing = row >= 0;
        String currentStatus = editing ? String.valueOf(model.getValueAt(row, 4)) : "";
        if (editing && AdminDashboardApp.isOrderLocked(currentStatus)) {
            AdminDashboardApp.showMessage(
                    "Pesanan yang sudah berstatus " + currentStatus + " tidak dapat diubah lagi.");
            return;
        }

        JTextField customer = AdminDashboardApp.field(), item = AdminDashboardApp.field(), price = AdminDashboardApp.field();
        JComboBox<String> status = AdminDashboardApp.combo("Pending", "Diproses", "Dikirim", "Selesai", "Dibatalkan");

        if (editing) {
            Color readOnlyBg = new Color(245, 245, 245);
            customer.setText(model.getValueAt(row, 1).toString());
            customer.setEditable(false);
            customer.setBackground(readOnlyBg);
            customer.setToolTipText("Data pelanggan tidak dapat diubah oleh admin.");

            item.setText(model.getValueAt(row, 2).toString());
            item.setEditable(false);
            item.setBackground(readOnlyBg);
            item.setToolTipText("Detail item pesanan pelanggan tidak dapat diubah.");

            price.setText(model.getValueAt(row, 3).toString().replaceAll("[^0-9]", ""));
            price.setEditable(false);
            price.setBackground(readOnlyBg);
            price.setToolTipText("Total harga pesanan tidak dapat diubah oleh admin.");

            status.setSelectedItem(model.getValueAt(row, 4).toString());
        }

        JPanel form = AdminDashboardApp.formPanel();
        form.add(AdminDashboardApp.formField("Nama Pelanggan", customer)); AdminDashboardApp.addGap(form);
        form.add(AdminDashboardApp.formField("Detail Item", item)); AdminDashboardApp.addGap(form);
        form.add(AdminDashboardApp.formField("Total Harga (Rp)", price)); AdminDashboardApp.addGap(form);
        form.add(AdminDashboardApp.formField("Status Pesanan", status));

        AdminDashboardApp.showDialog(editing ? "Perbarui Status Pesanan" : "Tambah Pesanan Baru", form, () -> {
            try {
                String statusText = status.getSelectedItem().toString();
                if (editing) {
                    String id = model.getValueAt(row, 0).toString();
                    new SwingWorker<Void, Void>() {
                        protected Void doInBackground() throws Exception {
                            Database.updateOrderStatus(id, statusText);
                            return null;
                        }

                        protected void done() {
                            try {
                                get();
                                loadData();
                                if ("Dibatalkan".equalsIgnoreCase(statusText)) {
                                    AdminDashboardApp.refreshBookPanelIfPresent();
                                }
                            } catch (Exception ex) {
                                Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                                AdminDashboardApp.showMessage("Gagal memperbarui status pesanan: " + cause.getMessage());
                            }
                        }
                    }.execute();
                    return true;
                }

                if (customer.getText().trim().isEmpty() || item.getText().trim().isEmpty())
                    throw new IllegalArgumentException("Nama pelanggan dan item wajib diisi.");
                long amount = Long.parseLong(price.getText().trim());
                if (amount < 0) throw new IllegalArgumentException("Harga tidak boleh negatif.");

                String customerName = customer.getText().trim();
                String itemText = item.getText().trim();

                new SwingWorker<Void, Void>() {
                    protected Void doInBackground() throws Exception {
                        Database.saveAdminOrder(null, customerName, itemText, amount, statusText);
                        return null;
                    }

                    protected void done() {
                        try {
                            get();
                            loadData();
                        } catch (Exception ex) {
                            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                            AdminDashboardApp.showMessage("Gagal menyimpan pesanan: " + cause.getMessage());
                        }
                    }
                }.execute();
                return true;
            } catch (NumberFormatException ex) {
                AdminDashboardApp.showMessage("Total harga harus berupa angka.");
            } catch (IllegalArgumentException ex) {
                AdminDashboardApp.showMessage(ex.getMessage());
            }
            return false;
        });
    }

    void deleteOrder(int row) {
        String currentStatus = String.valueOf(model.getValueAt(row, 4));
        if (AdminDashboardApp.isOrderLocked(currentStatus)) {
            AdminDashboardApp.showMessage(
                    "Pesanan yang sudah berstatus " + currentStatus + " tidak dapat dihapus.");
            return;
        }
        String orderId = model.getValueAt(row, 0).toString();
        if (AdminDashboardApp.showConfirm(
                "Apakah kamu yakin ingin menghapus data pesanan <b>\"" + orderId + "\"</b>?")) {
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() throws Exception {
                    Database.deleteOrder(orderId);
                    return null;
                }

                protected void done() {
                    try {
                        get();
                        loadData();
                        AdminDashboardApp.refreshBookPanelIfPresent();
                    } catch (Exception ex) {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        AdminDashboardApp.showMessage("Gagal menghapus pesanan: " + cause.getMessage());
                    }
                }
            }.execute();
        }
    }

    void updateStats() {
        int p = 0, done = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            String status = model.getValueAt(i, 4).toString();
            if ("Pending".equals(status)) p++;
            if ("Selesai".equals(status)) done++;
        }
        total.setText(String.valueOf(model.getRowCount()));
        pending.setText(String.valueOf(p));
        completed.setText(String.valueOf(done));
    }
}
