import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Panel autentikasi (Login dan Pendaftaran akun baru).
 */
final class AuthPanels {
    private AuthPanels() {}

    static JPanel createLoginPanel(JFrame frame) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BukaBukuApp.BG_MAIN);
        RoundedPanel loginCard = new RoundedPanel(22, BukaBukuApp.CARD_BG);
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBorder(new EmptyBorder(35, 45, 35, 45));
        loginCard.setPreferredSize(new Dimension(420, 430));

        JLabel title = new JLabel("Masuk ke Akunmu");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Selamat datang kembali di BukaBuku!");
        subtitle.setForeground(BukaBukuApp.TEXT_MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField emailField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JPanel emailWrapper = BukaBukuApp.createInputWrapper("Email atau Username", emailField);
        JPanel passWrapper = BukaBukuApp.createInputWrapper("Password", passField);

        RoundedButton btnLogin = new RoundedButton("Login", BukaBukuApp.COLOR_DARK_GREEN, Color.WHITE);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> {
            String loginInput = emailField.getText().trim();
            String passInput = new String(passField.getPassword());
            if (loginInput.isEmpty() || passInput.isEmpty()) {
                BukaBukuApp.showNotificationToast(frame, "Email/username dan password wajib diisi.");
                return;
            }
            btnLogin.setEnabled(false);
            btnLogin.setText("Memproses...");
            new SwingWorker<Database.UserAccount, Void>() {
                protected Database.UserAccount doInBackground() throws Exception {
                    return Database.authenticate(loginInput, passInput);
                }

                protected void done() {
                    btnLogin.setEnabled(true);
                    btnLogin.setText("Login");
                    try {
                        Database.UserAccount user = get();
                        if (user == null) {
                            BukaBukuApp.showNotificationToast(frame, "Email/username atau password tidak valid.");
                            return;
                        }
                        BukaBukuApp.currentUser = user;
                        passField.setText("");

                        if ("Admin".equalsIgnoreCase(user.role)) {
                            BukaBukuApp.mainFrame = null;
                            AdminDashboardApp.openFromFrame(frame);
                            return;
                        }

                        new SwingWorker<Void, Void>() {
                            protected Void doInBackground() throws Exception {
                                List<Book> dbWishlist = Database.getWishlist(user.id);
                                List<CartItem> dbCart = Database.getCart(user.id);
                                for (Book wb : BukaBukuApp.wishlistData) {
                                    if (!dbWishlist.contains(wb)) {
                                        Database.addToWishlist(user.id, wb.id);
                                        dbWishlist.add(wb);
                                    }
                                }
                                for (CartItem ci : BukaBukuApp.cartData) {
                                    boolean exists = false;
                                    for (CartItem dci : dbCart) {
                                        if (dci.book.id == ci.book.id) {
                                            exists = true;
                                            break;
                                        }
                                    }
                                    if (!exists) {
                                        Database.saveOrUpdateCartItem(user.id, ci.book.id, ci.qty);
                                        dbCart.add(ci);
                                    }
                                }
                                BukaBukuApp.wishlistData = dbWishlist;
                                BukaBukuApp.cartData = dbCart;
                                BukaBukuApp.orderHistory = Database.getOrders(user.id, user.fullName);
                                return null;
                            }

                            protected void done() {
                                BukaBukuApp.navigateTo("Katalog", frame);
                                BukaBukuApp.updateNavbar();
                                BukaBukuApp.showNotificationToast(frame, "Selamat datang, " + user.fullName + "!");
                            }
                        }.execute();
                    } catch (Exception ex) {
                        BukaBukuApp.showDatabaseError(frame, ex);
                    }
                }
            }.execute();
        });

        JLabel linkRegister = new JLabel("Belum punya akun? Daftar sekarang.");
        linkRegister.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        linkRegister.setForeground(BukaBukuApp.COLOR_DARK_GREEN);
        linkRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        linkRegister.setAlignmentX(Component.CENTER_ALIGNMENT);
        linkRegister.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { BukaBukuApp.navigateTo("Daftar", frame); }
        });

        loginCard.add(title);
        loginCard.add(Box.createRigidArea(new Dimension(0, 4)));
        loginCard.add(subtitle);
        loginCard.add(Box.createRigidArea(new Dimension(0, 25)));
        loginCard.add(emailWrapper);
        loginCard.add(Box.createRigidArea(new Dimension(0, 12)));
        loginCard.add(passWrapper);
        loginCard.add(Box.createRigidArea(new Dimension(0, 25)));
        loginCard.add(btnLogin);
        loginCard.add(Box.createRigidArea(new Dimension(0, 12)));
        loginCard.add(linkRegister);
        wrapper.add(loginCard);

        JPanel wrapperContent = new JPanel(new BorderLayout());
        wrapperContent.setBackground(BukaBukuApp.BG_MAIN);
        wrapperContent.add(wrapper, BorderLayout.CENTER);
        wrapperContent.add(BukaBukuApp.createFooter(), BorderLayout.SOUTH);
        return wrapperContent;
    }

    static JPanel createRegisterPanel(JFrame frame) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BukaBukuApp.BG_MAIN);
        RoundedPanel registerCard = new RoundedPanel(22, BukaBukuApp.CARD_BG);
        registerCard.setLayout(new BoxLayout(registerCard, BoxLayout.Y_AXIS));
        registerCard.setBorder(new EmptyBorder(30, 45, 30, 45));
        registerCard.setPreferredSize(new Dimension(420, 510));

        JLabel title = new JLabel("Daftar Akun Baru");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField nameField = new JTextField();
        JTextField usernameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPanel nameWrapper = BukaBukuApp.createInputWrapper("Nama Lengkap", nameField);
        JPanel userWrapper = BukaBukuApp.createInputWrapper("Username", usernameField);
        JPanel emailWrapper = BukaBukuApp.createInputWrapper("Email", emailField);
        JPanel passWrapper = BukaBukuApp.createInputWrapper("Password (minimal 8 karakter)", passwordField);

        RoundedButton btnDaftar = new RoundedButton("Buat Akun", BukaBukuApp.COLOR_DARK_GREEN, Color.WHITE);
        btnDaftar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnDaftar.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnDaftar.addActionListener(e -> {
            String nameText = nameField.getText().trim();
            String userText = usernameField.getText().trim();
            String emailText = emailField.getText().trim();
            String passText = new String(passwordField.getPassword());

            if (nameText.isEmpty() || userText.isEmpty() || emailText.isEmpty()) {
                BukaBukuApp.showNotificationToast(frame, "Nama, username, dan email wajib diisi.");
                return;
            }
            if (passText.length() < 8) {
                BukaBukuApp.showNotificationToast(frame, "Password harus memiliki minimal 8 karakter.");
                return;
            }

            btnDaftar.setEnabled(false);
            btnDaftar.setText("Mendaftar...");
            new SwingWorker<Database.UserAccount, Void>() {
                protected Database.UserAccount doInBackground() throws Exception {
                    return Database.registerUser(nameText, userText, emailText, passText);
                }

                protected void done() {
                    btnDaftar.setEnabled(true);
                    btnDaftar.setText("Buat Akun");
                    try {
                        get();
                        nameField.setText("");
                        usernameField.setText("");
                        emailField.setText("");
                        passwordField.setText("");
                        BukaBukuApp.showNotificationToast(frame, "Pendaftaran berhasil! Silakan login.");
                        BukaBukuApp.navigateTo("Login", frame);
                    } catch (Exception ex) {
                        BukaBukuApp.showDatabaseError(frame, ex);
                    }
                }
            }.execute();
        });

        JLabel linkLogin = new JLabel("Sudah punya akun? Masuk di sini.");
        linkLogin.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        linkLogin.setForeground(BukaBukuApp.COLOR_DARK_GREEN);
        linkLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        linkLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        linkLogin.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { BukaBukuApp.navigateTo("Login", frame); }
        });

        registerCard.add(title);
        registerCard.add(Box.createRigidArea(new Dimension(0, 20)));
        registerCard.add(nameWrapper);
        registerCard.add(Box.createRigidArea(new Dimension(0, 8)));
        registerCard.add(userWrapper);
        registerCard.add(Box.createRigidArea(new Dimension(0, 8)));
        registerCard.add(emailWrapper);
        registerCard.add(Box.createRigidArea(new Dimension(0, 8)));
        registerCard.add(passWrapper);
        registerCard.add(Box.createRigidArea(new Dimension(0, 25)));
        registerCard.add(btnDaftar);
        registerCard.add(Box.createRigidArea(new Dimension(0, 12)));
        registerCard.add(linkLogin);
        wrapper.add(registerCard);

        JPanel wrapperContent = new JPanel(new BorderLayout());
        wrapperContent.setBackground(BukaBukuApp.BG_MAIN);
        wrapperContent.add(wrapper, BorderLayout.CENTER);
        wrapperContent.add(BukaBukuApp.createFooter(), BorderLayout.SOUTH);
        return wrapperContent;
    }
}
