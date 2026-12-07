import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel admin untuk manajemen pengguna, role, status akun, serta proteksi akun admin aktif.
 */
class UserPanel extends JPanel {
    DefaultTableModel model;
    JLabel total = new JLabel("0"), active = new JLabel("0"), sellers = new JLabel("0"), admins = new JLabel("0");

    UserPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(AdminDashboardApp.SOFT_PINK);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel stats = AdminDashboardApp.statsPanel(
                AdminDashboardApp.statCard("Total Pengguna", total, AdminDashboardApp.HEADER_ROSE),
                AdminDashboardApp.statCard("Pengguna Aktif", active, AdminDashboardApp.SAGE_GREEN),
                AdminDashboardApp.statCard("Total Penjual", sellers, AdminDashboardApp.HEADER_ROSE),
                AdminDashboardApp.statCard("Total Admin", admins, AdminDashboardApp.SAGE_GREEN));
        add(AdminDashboardApp.pageHeader("Manajemen Pengguna", stats), BorderLayout.NORTH);

        AdminRoundedPanel card = AdminDashboardApp.whiteCard();
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JLabel heading = new JLabel("Daftar Pengguna");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(AdminDashboardApp.DARK);
        JButton add = AdminDashboardApp.button("+ Tambah Pengguna", AdminDashboardApp.SAGE_GREEN);
        add.addActionListener(e -> openUserDialog(-1));
        toolbar.add(heading, BorderLayout.WEST);
        toolbar.add(add, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Nama Lengkap", "Email", "Role", "Status", "Aksi"}, 0) {
            public boolean isCellEditable(int r, int c) { return c == 5; }
        };
        JTable table = new JTable(model);
        AdminDashboardApp.styleTable(table, 52);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(5).setPreferredWidth(165);
        table.getColumnModel().getColumn(5).setMinWidth(160);
        table.getColumnModel().getColumn(5).setCellRenderer(new ActionRenderer());
        table.getColumnModel().getColumn(5).setCellEditor(new UserActionEditor(this));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(AdminDashboardApp.WHITE);
        card.add(scrollPane, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        loadData();
        updateStats();
    }

    void loadData() {
        new SwingWorker<List<Database.UserAccount>, Void>() {
            protected List<Database.UserAccount> doInBackground() throws Exception {
                return Database.getUsers();
            }

            protected void done() {
                try {
                    model.setRowCount(0);
                    for (Database.UserAccount user : get()) {
                        model.addRow(new Object[]{Database.userNumber(user.id), user.fullName, user.email,
                                user.role, user.status, "Aksi"});
                    }
                    updateStats();
                } catch (Exception ex) {
                    AdminDashboardApp.showMessage("Gagal memuat pengguna: " + ex.getMessage());
                }
            }
        }.execute();
    }

    void openUserDialog(int row) {
        boolean editing = row >= 0;
        JTextField name = AdminDashboardApp.field(), email = AdminDashboardApp.field();
        JTextField username = AdminDashboardApp.field();
        JPasswordField password = new JPasswordField();
        password.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        password.setPreferredSize(new Dimension(0, 38));
        password.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        password.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AdminDashboardApp.HEADER_ROSE, 1, true),
                new EmptyBorder(6, 12, 6, 12)));

        JComboBox<String> role = AdminDashboardApp.combo("Pelanggan", "Penjual", "Admin");
        JComboBox<String> status = AdminDashboardApp.combo("Aktif", "Nonaktif");

        Integer actorId = BukaBukuApp.currentUser == null ? null : BukaBukuApp.currentUser.id;
        int editingUserId = editing ? AdminDashboardApp.idFromLabel(model.getValueAt(row, 0).toString(), "USR-") : 0;
        boolean editingSelf = editing && actorId != null && editingUserId == actorId;
        String originalRole = editing ? model.getValueAt(row, 3).toString() : "";
        String originalStatus = editing ? model.getValueAt(row, 4).toString() : "";

        if (editing) {
            name.setText(model.getValueAt(row, 1).toString());
            name.setEditable(false);
            name.setBackground(new Color(245, 245, 245));
            name.setToolTipText("Nama lengkap hanya dapat diubah oleh pengguna.");

            email.setText(model.getValueAt(row, 2).toString());
            email.setEditable(false);
            email.setBackground(new Color(245, 245, 245));
            email.setToolTipText("Alamat email hanya dapat diubah oleh pengguna.");

            role.setSelectedItem(originalRole);
            status.setSelectedItem(originalStatus);
            if (editingSelf) {
                role.setEnabled(false);
                status.setEnabled(false);
                role.setToolTipText("Role akun yang sedang aktif login tidak dapat diubah.");
                status.setToolTipText("Status akun yang sedang aktif login tidak dapat dinonaktifkan.");
            }
        }

        JPanel roleStatusRow = new JPanel(new GridLayout(1, 2, 12, 0));
        roleStatusRow.setOpaque(false);
        roleStatusRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        roleStatusRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        roleStatusRow.add(AdminDashboardApp.formField("Role Akses", role));
        roleStatusRow.add(AdminDashboardApp.formField("Status Akun", status));

        JPanel form = AdminDashboardApp.formPanel();
        form.add(AdminDashboardApp.formField("Nama Lengkap", name)); AdminDashboardApp.addGap(form);
        if (!editing) {
            form.add(AdminDashboardApp.formField("Username", username)); AdminDashboardApp.addGap(form);
            form.add(AdminDashboardApp.formField("Password (minimal 8 karakter)", password)); AdminDashboardApp.addGap(form);
        }
        form.add(AdminDashboardApp.formField("Alamat Email", email)); AdminDashboardApp.addGap(form);
        form.add(roleStatusRow);

        AdminDashboardApp.showDialog(editing ? "Edit Data Pengguna" : "Tambah Pengguna Baru", form, () -> {
            if (name.getText().trim().isEmpty() || email.getText().trim().isEmpty()) {
                AdminDashboardApp.showMessage("Nama dan email wajib diisi.");
                return false;
            }
            if (!editing && username.getText().trim().isEmpty()) {
                AdminDashboardApp.showMessage("Username wajib diisi.");
                return false;
            }
            if (!editing && password.getPassword().length < 8) {
                AdminDashboardApp.showMessage("Password harus memiliki minimal 8 karakter.");
                return false;
            }

            String fullName = name.getText().trim();
            String emailText = email.getText().trim();
            String roleText = role.getSelectedItem().toString();
            String statusText = status.getSelectedItem().toString();
            String usernameText = username.getText().trim();
            String passwordText = new String(password.getPassword());
            int userId = editingUserId;

            if (editingSelf && (!"Admin".equalsIgnoreCase(roleText) || !"Aktif".equalsIgnoreCase(statusText))) {
                AdminDashboardApp.showMessage(
                        "Anda tidak dapat menonaktifkan atau menurunkan role akun yang sedang digunakan untuk login.");
                return false;
            }
            if (editing && "Admin".equalsIgnoreCase(originalRole) && "Aktif".equalsIgnoreCase(originalStatus)
                    && (!"Admin".equalsIgnoreCase(roleText) || !"Aktif".equalsIgnoreCase(statusText))) {
                if (countActiveAdminsInModel() <= 1) {
                    AdminDashboardApp.showMessage(
                            "Tidak dapat menonaktifkan atau mengubah role satu-satunya akun Admin yang aktif.");
                    return false;
                }
            }

            new SwingWorker<Void, Void>() {
                protected Void doInBackground() throws Exception {
                    if (editing) {
                        Database.updateUser(userId, roleText, statusText, actorId);
                    } else {
                        Database.createUser(fullName, usernameText, emailText, passwordText, roleText, statusText);
                    }
                    return null;
                }

                protected void done() {
                    try {
                        get();
                        loadData();
                    } catch (Exception ex) {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        AdminDashboardApp.showMessage("Gagal menyimpan pengguna: " + cause.getMessage());
                    }
                }
            }.execute();
            return true;
        });
    }

    void deleteUser(int row) {
        String userName = model.getValueAt(row, 1).toString();
        String userRole = model.getValueAt(row, 3).toString();
        String userStatus = model.getValueAt(row, 4).toString();
        int id = AdminDashboardApp.idFromLabel(model.getValueAt(row, 0).toString(), "USR-");
        Integer actorId = BukaBukuApp.currentUser == null ? null : BukaBukuApp.currentUser.id;
        if (actorId != null && id == actorId) {
            AdminDashboardApp.showMessage("Akun yang sedang digunakan untuk login tidak dapat dihapus.");
            return;
        }
        if ("Admin".equalsIgnoreCase(userRole) && "Aktif".equalsIgnoreCase(userStatus)
                && countActiveAdminsInModel() <= 1) {
            AdminDashboardApp.showMessage("Tidak dapat menghapus satu-satunya akun Admin yang aktif.");
            return;
        }
        if (AdminDashboardApp.showConfirm(
                "Apakah kamu yakin ingin menghapus akun pengguna <b>\"" + userName + "\"</b>?")) {
            new SwingWorker<Void, Void>() {
                protected Void doInBackground() throws Exception {
                    Database.deleteUser(id, actorId);
                    return null;
                }

                protected void done() {
                    try {
                        get();
                        loadData();
                    } catch (Exception ex) {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        AdminDashboardApp.showMessage("Gagal menghapus pengguna: " + cause.getMessage());
                    }
                }
            }.execute();
        }
    }

    private int countActiveAdminsInModel() {
        int activeAdminCount = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            if ("Admin".equalsIgnoreCase(String.valueOf(model.getValueAt(i, 3)))
                    && "Aktif".equalsIgnoreCase(String.valueOf(model.getValueAt(i, 4)))) {
                activeAdminCount++;
            }
        }
        return activeAdminCount;
    }

    void updateStats() {
        int a = 0, s = 0, ad = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            if ("Aktif".equals(model.getValueAt(i, 4))) a++;
            if ("Penjual".equals(model.getValueAt(i, 3))) s++;
            if ("Admin".equals(model.getValueAt(i, 3))) ad++;
        }
        total.setText(String.valueOf(model.getRowCount()));
        active.setText(String.valueOf(a));
        sellers.setText(String.valueOf(s));
        admins.setText(String.valueOf(ad));
    }
}
