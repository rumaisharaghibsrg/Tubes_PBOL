import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Dialog profil pengguna untuk memperbarui Nama Lengkap, Username, dan Password (opsional).
 */
class ProfileDialog extends JDialog {
    public ProfileDialog(JFrame parent) {
        super(parent, true);
        setUndecorated(true);
        setSize(500, 650);
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0));

        Database.UserAccount user = BukaBukuApp.currentUser;

        RoundedPanel mainCard = new RoundedPanel(25, Color.WHITE, new Color(200, 200, 200));
        mainCard.setLayout(new BorderLayout(0, 14));
        mainCard.setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel title = new JLabel("Profil Pengguna");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(BukaBukuApp.TEXT_DARK);

        JLabel subtitle = new JLabel("Kelola informasi akun dan keamananmu");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(BukaBukuApp.TEXT_MUTED);

        titleBox.add(title);
        titleBox.add(Box.createRigidArea(new Dimension(0, 2)));
        titleBox.add(subtitle);

        RoundedPanel closeBtnPanel = new RoundedPanel(15, new Color(254, 226, 228));
        closeBtnPanel.setPreferredSize(new Dimension(38, 38));
        closeBtnPanel.setLayout(new GridBagLayout());
        closeBtnPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel closeIcon = new JLabel("×");
        closeIcon.setFont(new Font("Arial", Font.BOLD, 22));
        closeIcon.setForeground(new Color(220, 53, 69));
        closeBtnPanel.add(closeIcon);

        closeBtnPanel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { dispose(); }
            public void mouseEntered(MouseEvent e) {
                closeBtnPanel.setBackground(new Color(220, 53, 69));
                closeIcon.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                closeBtnPanel.setBackground(new Color(254, 226, 228));
                closeIcon.setForeground(new Color(220, 53, 69));
            }
        });

        JPanel closeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        closeWrap.setOpaque(false);
        closeWrap.add(closeBtnPanel);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.setBorder(new EmptyBorder(0, 0, 12, 0));
        titleRow.add(titleBox, BorderLayout.WEST);
        titleRow.add(closeWrap, BorderLayout.EAST);

        JSeparator headerSep = new JSeparator();
        headerSep.setForeground(new Color(230, 230, 230));

        header.add(titleRow, BorderLayout.CENTER);
        header.add(headerSep, BorderLayout.SOUTH);

        JPanel bodyPanel = new JPanel();
        bodyPanel.setLayout(new BoxLayout(bodyPanel, BoxLayout.Y_AXIS));
        bodyPanel.setOpaque(false);

        JTextField txtFullName = new JTextField(user == null ? "" : user.fullName);
        JTextField txtUsername = new JTextField(user == null ? "" : user.username);

        JTextField txtEmail = new JTextField(user == null ? "" : user.email);
        txtEmail.setEditable(false);
        txtEmail.setBackground(new Color(245, 245, 245));
        txtEmail.setForeground(BukaBukuApp.TEXT_MUTED);

        JTextField txtRole = new JTextField(user == null ? "" : user.role);
        txtRole.setEditable(false);
        txtRole.setBackground(new Color(245, 245, 245));
        txtRole.setForeground(BukaBukuApp.TEXT_MUTED);

        JPanel nameWrapper = BukaBukuApp.createInputWrapper("Nama Lengkap", txtFullName);
        nameWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel usernameWrapper = BukaBukuApp.createInputWrapper("Username", txtUsername);
        usernameWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel readOnlyRow = new JPanel(new GridLayout(1, 2, 12, 0));
        readOnlyRow.setOpaque(false);
        readOnlyRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        readOnlyRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        readOnlyRow.add(BukaBukuApp.createInputWrapper("Email", txtEmail));
        readOnlyRow.add(BukaBukuApp.createInputWrapper("Role", txtRole));

        JSeparator passSep = new JSeparator();
        passSep.setForeground(new Color(230, 230, 230));
        passSep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        passSep.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPassSection = new JLabel("Ubah Password (Opsional)");
        lblPassSection.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPassSection.setForeground(BukaBukuApp.TEXT_DARK);
        lblPassSection.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPassHint = new JLabel("Kosongkan semua kolom password jika tidak ingin mengganti password.");
        lblPassHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblPassHint.setForeground(BukaBukuApp.TEXT_MUTED);
        lblPassHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField txtOldPass = new JPasswordField();
        JPasswordField txtNewPass = new JPasswordField();
        JPasswordField txtConfirmPass = new JPasswordField();
        char defaultEcho = txtOldPass.getEchoChar();

        JPanel oldPassWrapper = BukaBukuApp.createInputWrapper("Password Lama", txtOldPass);
        oldPassWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel newPassWrapper = BukaBukuApp.createInputWrapper("Password Baru (minimal 8 karakter)", txtNewPass);
        newPassWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel confirmPassWrapper = BukaBukuApp.createInputWrapper("Konfirmasi Password Baru", txtConfirmPass);
        confirmPassWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox chkShowPass = new JCheckBox("Tampilkan password");
        chkShowPass.setOpaque(false);
        chkShowPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkShowPass.setForeground(BukaBukuApp.TEXT_MUTED);
        chkShowPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkShowPass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkShowPass.addActionListener(e -> {
            char echo = chkShowPass.isSelected() ? (char) 0 : defaultEcho;
            txtOldPass.setEchoChar(echo);
            txtNewPass.setEchoChar(echo);
            txtConfirmPass.setEchoChar(echo);
        });

        JLabel lblError = new JLabel(" ");
        lblError.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblError.setForeground(new Color(220, 53, 69));
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblError.setPreferredSize(new Dimension(448, 32));
        lblError.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        bodyPanel.add(nameWrapper);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bodyPanel.add(usernameWrapper);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bodyPanel.add(readOnlyRow);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        bodyPanel.add(passSep);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        bodyPanel.add(lblPassSection);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 2)));
        bodyPanel.add(lblPassHint);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bodyPanel.add(oldPassWrapper);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bodyPanel.add(newPassWrapper);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bodyPanel.add(confirmPassWrapper);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        bodyPanel.add(chkShowPass);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        bodyPanel.add(lblError);

        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setOpaque(false);

        RoundedButton btnCancel = new RoundedButton("Batal", new Color(156, 163, 175), Color.WHITE);
        btnCancel.setPreferredSize(new Dimension(0, 44));
        btnCancel.addActionListener(e -> dispose());

        RoundedButton btnSave = new RoundedButton("Simpan Perubahan", BukaBukuApp.COLOR_DARK_GREEN, Color.WHITE);
        btnSave.setPreferredSize(new Dimension(0, 44));
        btnSave.addActionListener(e -> {
            if (user == null) {
                dispose();
                return;
            }
            lblError.setText(" ");
            String fullName = txtFullName.getText().trim();
            String username = txtUsername.getText().trim();
            String oldPass = new String(txtOldPass.getPassword());
            String newPass = new String(txtNewPass.getPassword());
            String confirmPass = new String(txtConfirmPass.getPassword());

            if (fullName.isEmpty()) {
                lblError.setText("<html>Nama lengkap wajib diisi.</html>");
                return;
            }
            if (username.isEmpty()) {
                lblError.setText("<html>Username wajib diisi.</html>");
                return;
            }
            if (username.matches(".*\\s+.*")) {
                lblError.setText("<html>Username tidak boleh mengandung spasi.</html>");
                return;
            }

            boolean wantsPasswordChange = !oldPass.isEmpty() || !newPass.isEmpty() || !confirmPass.isEmpty();
            if (wantsPasswordChange) {
                if (oldPass.isEmpty()) {
                    lblError.setText("<html>Password lama wajib diisi untuk mengubah password.</html>");
                    return;
                }
                if (newPass.isEmpty()) {
                    lblError.setText("<html>Password baru wajib diisi.</html>");
                    return;
                }
                if (newPass.length() < 8) {
                    lblError.setText("<html>Password baru harus memiliki minimal 8 karakter.</html>");
                    return;
                }
                if (!newPass.equals(confirmPass)) {
                    lblError.setText("<html>Konfirmasi password baru tidak cocok.</html>");
                    return;
                }
            }

            btnSave.setEnabled(false);
            btnSave.setText("Menyimpan...");
            new SwingWorker<Database.UserAccount, Void>() {
                protected Database.UserAccount doInBackground() throws Exception {
                    return Database.updateProfile(
                            user.id,
                            fullName,
                            username,
                            wantsPasswordChange ? oldPass : null,
                            wantsPasswordChange ? newPass : null);
                }

                protected void done() {
                    btnSave.setEnabled(true);
                    btnSave.setText("Simpan Perubahan");
                    try {
                        Database.UserAccount updated = get();
                        BukaBukuApp.currentUser = updated;
                        BukaBukuApp.updateNavbar();
                        dispose();
                        BukaBukuApp.showNotificationToast(parent, "Profil berhasil diperbarui!");
                    } catch (Exception ex) {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        lblError.setText("<html>" + cause.getMessage() + "</html>");
                    }
                }
            }.execute();
        });

        actions.add(btnCancel);
        actions.add(btnSave);

        mainCard.add(header, BorderLayout.NORTH);
        mainCard.add(bodyPanel, BorderLayout.CENTER);
        mainCard.add(actions, BorderLayout.SOUTH);

        setContentPane(mainCard);
        pack();
        setSize(new Dimension(500, Math.max(getPreferredSize().height, 640)));
        setLocationRelativeTo(parent);
    }
}
