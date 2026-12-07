import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Dialog modal pembayaran dan checkout pesanan.
 */
class CheckoutDialog extends JDialog {
    public CheckoutDialog(JFrame parent, List<CartItem> selectedItems, long subtotal) {
        super(parent, true);
        setUndecorated(true);
        setSize(500, 560);
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0));

        long ongkir = 10000L;
        long grandTotal = subtotal + ongkir;

        RoundedPanel mainCard = new RoundedPanel(25, Color.WHITE, new Color(200, 200, 200));
        mainCard.setLayout(new BorderLayout(15, 15));
        mainCard.setBorder(new EmptyBorder(22, 25, 22, 25));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel title = new JLabel("Pembayaran & Checkout");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(BukaBukuApp.TEXT_DARK);

        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(230, 230, 230));

        RoundedPanel closeBtnPanel = new RoundedPanel(15, new Color(254, 226, 228));
        closeBtnPanel.setPreferredSize(new Dimension(40, 40));
        closeBtnPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        closeBtnPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel closeIcon = new JLabel("×");
        closeIcon.setFont(new Font("Arial", Font.BOLD, 24));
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

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.WEST);
        titlePanel.add(closeBtnPanel, BorderLayout.EAST);

        header.add(titlePanel, BorderLayout.CENTER);
        header.add(separator, BorderLayout.SOUTH);

        JPanel bodyPanel = new JPanel();
        bodyPanel.setLayout(new BoxLayout(bodyPanel, BoxLayout.Y_AXIS));
        bodyPanel.setOpaque(false);
        bodyPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtNama = new JTextField(
                BukaBukuApp.currentUser == null ? "" : BukaBukuApp.currentUser.fullName);
        JTextField txtHp = new JTextField();
        JTextArea txtAlamat = new JTextArea(2, 20);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        txtAlamat.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtAlamat.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BukaBukuApp.COLOR_SAGE, 1, true),
                new EmptyBorder(4, 6, 4, 6)));

        bodyPanel.add(BukaBukuApp.createInputWrapper("Nama Penerima", txtNama));
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        bodyPanel.add(BukaBukuApp.createInputWrapper("No. Telepon / WhatsApp", txtHp));
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JLabel lblAlamat = new JLabel("Alamat Lengkap Pengiriman");
        lblAlamat.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAlamat.setForeground(BukaBukuApp.TEXT_DARK);
        lblAlamat.setHorizontalAlignment(SwingConstants.LEFT);

        bodyPanel.add(lblAlamat);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        bodyPanel.add(txtAlamat);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        JLabel lblMethod = new JLabel("Pilih Metode Pembayaran");
        lblMethod.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMethod.setForeground(BukaBukuApp.TEXT_DARK);
        lblMethod.setHorizontalAlignment(SwingConstants.LEFT);
        bodyPanel.add(lblMethod);

        String[] methods = {
                "Transfer Bank BCA (Virtual Account)",
                "Transfer Bank Mandiri (Virtual Account)",
                "QRIS / E-Wallet (GoPay, OVO, DANA)",
                "COD (Bayar Saat Barang Sampai)"
        };
        JComboBox<String> cbMethod = new JComboBox<>(methods);
        cbMethod.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cbMethod.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbMethod.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblInfoPay = new JLabel("Pembayaran belum otomatis; pesanan akan menunggu konfirmasi admin.");
        lblInfoPay.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblInfoPay.setForeground(BukaBukuApp.COLOR_DARK_GREEN);
        lblInfoPay.setAlignmentX(Component.LEFT_ALIGNMENT);

        cbMethod.addActionListener(e -> {
            String selected = (String) cbMethod.getSelectedItem();
            if (selected.contains("BCA")) {
                lblInfoPay.setText("Transfer BCA belum terhubung; pesanan menunggu konfirmasi admin.");
            } else if (selected.contains("Mandiri")) {
                lblInfoPay.setText("Transfer Mandiri belum terhubung; pesanan menunggu konfirmasi admin.");
            } else if (selected.contains("QRIS")) {
                lblInfoPay.setText("QRIS belum terhubung; pesanan menunggu konfirmasi admin.");
            } else {
                lblInfoPay.setText("Pesanan COD menunggu konfirmasi admin.");
            }
        });

        bodyPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        bodyPanel.add(cbMethod);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        bodyPanel.add(lblInfoPay);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JSeparator sep = new JSeparator();
        bodyPanel.add(sep);
        bodyPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel summaryBox = new JPanel(new GridLayout(3, 2, 0, 4));
        summaryBox.setOpaque(false);
        summaryBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        summaryBox.add(new JLabel("Subtotal Buku:"));
        JLabel lblSub = new JLabel(BukaBukuApp.formatRupiah(subtotal), SwingConstants.RIGHT);
        summaryBox.add(lblSub);

        summaryBox.add(new JLabel("Ongkos Kirim:"));
        JLabel lblOngkir = new JLabel(BukaBukuApp.formatRupiah(ongkir), SwingConstants.RIGHT);
        summaryBox.add(lblOngkir);

        JLabel lblTotalTeks = new JLabel("Total Bayar:");
        lblTotalTeks.setFont(new Font("Segoe UI", Font.BOLD, 13));
        summaryBox.add(lblTotalTeks);

        JLabel lblGrand = new JLabel(BukaBukuApp.formatRupiah(grandTotal), SwingConstants.RIGHT);
        lblGrand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblGrand.setForeground(BukaBukuApp.COLOR_PINK_SOLID);
        summaryBox.add(lblGrand);

        bodyPanel.add(summaryBox);

        RoundedButton btnPay = new RoundedButton("Konfirmasi & Bayar Sekarang", BukaBukuApp.COLOR_DARK_GREEN, Color.WHITE);
        btnPay.setPreferredSize(new Dimension(0, 55));
        btnPay.setFont(new Font("Segoe UI", Font.BOLD, 15));

        btnPay.addActionListener(e -> {
            String nama = txtNama.getText().trim();
            String hp = txtHp.getText().trim();
            String alamat = txtAlamat.getText().trim();
            String method = String.valueOf(cbMethod.getSelectedItem());

            if (nama.isEmpty() || hp.isEmpty() || alamat.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Mohon lengkapi Nama, Telepon, dan Alamat pengiriman!",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String hpDigits = hp.replaceAll("[^0-9]", "");
            if (!hp.matches("^[0-9+\\-\\s]+$") || hpDigits.length() < 9 || hpDigits.length() > 15) {
                JOptionPane.showMessageDialog(this,
                        "Nomor Telepon / WhatsApp harus berupa angka yang valid (9-15 digit).",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            btnPay.setEnabled(false);
            btnPay.setText("Memproses Pesanan...");
            new SwingWorker<Order, Void>() {
                protected Order doInBackground() throws Exception {
                    return Database.createOrder(nama, hp, alamat, method, selectedItems,
                            BukaBukuApp.currentUser == null ? null : BukaBukuApp.currentUser.id);
                }

                protected void done() {
                    btnPay.setEnabled(true);
                    btnPay.setText("Konfirmasi & Bayar Sekarang");
                    try {
                        Order newOrder = get();
                        BukaBukuApp.orderHistory.add(0, newOrder);
                        BukaBukuApp.cartData.removeAll(selectedItems);
                        for (CartItem item : selectedItems) {
                            BukaBukuApp.syncBookStockLocally(item.book.id, item.qty);
                            BukaBukuApp.wishlistData.remove(item.book);
                        }
                        BukaBukuApp.updateNavbar();
                        dispose();
                        BukaBukuApp.showNotificationToast(parent, "Pesanan tersimpan dan menunggu diproses.");
                        BukaBukuApp.navigateTo("Riwayat", parent);
                    } catch (Exception ex) {
                        BukaBukuApp.showDatabaseError(parent, ex);
                    }
                }
            }.execute();
        });

        mainCard.add(header, BorderLayout.NORTH);
        mainCard.add(bodyPanel, BorderLayout.CENTER);
        mainCard.add(btnPay, BorderLayout.SOUTH);

        setContentPane(mainCard);
    }
}
