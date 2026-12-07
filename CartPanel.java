import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman Keranjang Belanja: daftar item, ubah qty, pilih item, ringkasan total, dan pemicu checkout.
 */
class CartPanel extends JScrollPane {
    private final JFrame parentFrame;
    private final JPanel listPanel;
    private final JLabel labelTotalHarga;

    CartPanel(JFrame frame) {
        this.parentFrame = frame;

        JPanel container = new JPanel(new BorderLayout(20, 0));
        container.setBackground(BukaBukuApp.BG_MAIN);
        container.setBorder(new EmptyBorder(25, 40, 0, 40));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Keranjang Belanja");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(BukaBukuApp.TEXT_DARK);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(titleLabel);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);
        listPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        leftPanel.add(listPanel);

        RoundedPanel summaryPanel = new RoundedPanel(18, BukaBukuApp.CARD_BG);
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        summaryPanel.setPreferredSize(new Dimension(340, 190));

        JLabel sumTitle = new JLabel("Ringkasan Belanja");
        sumTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        sumTitle.setForeground(BukaBukuApp.TEXT_DARK);
        sumTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel rowTotal = new JPanel(new BorderLayout());
        rowTotal.setOpaque(false);
        rowTotal.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTeksTotal = new JLabel("Total Dipilih");
        lblTeksTotal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTeksTotal.setForeground(BukaBukuApp.TEXT_MUTED);

        labelTotalHarga = new JLabel("Rp 0");
        labelTotalHarga.setFont(new Font("Segoe UI", Font.BOLD, 17));
        labelTotalHarga.setForeground(BukaBukuApp.COLOR_PINK_SOLID);

        rowTotal.add(lblTeksTotal, BorderLayout.WEST);
        rowTotal.add(labelTotalHarga, BorderLayout.EAST);

        RoundedButton btnCheckout = new RoundedButton("Checkout Sekarang", BukaBukuApp.COLOR_SAGE, BukaBukuApp.TEXT_DARK);
        btnCheckout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnCheckout.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnCheckout.addActionListener(e -> {
            List<CartItem> selectedItems = new ArrayList<>();
            long subtotal = 0;
            for (CartItem item : BukaBukuApp.cartData) {
                if (item.selected) {
                    selectedItems.add(item);
                    subtotal += ((long) item.book.price * item.qty);
                }
            }
            if (selectedItems.isEmpty()) {
                BukaBukuApp.showNotificationToast(parentFrame, "Pilih minimal 1 buku untuk di-checkout!");
                return;
            }
            new CheckoutDialog(parentFrame, selectedItems, subtotal).setVisible(true);
        });

        summaryPanel.add(sumTitle);
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        summaryPanel.add(rowTotal);
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        summaryPanel.add(btnCheckout);

        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setOpaque(false);
        rightWrapper.add(summaryPanel, BorderLayout.NORTH);

        container.add(leftPanel, BorderLayout.CENTER);
        container.add(rightWrapper, BorderLayout.EAST);

        JPanel wrapperContent = new JPanel(new BorderLayout());
        wrapperContent.setBackground(BukaBukuApp.BG_MAIN);
        wrapperContent.add(container, BorderLayout.CENTER);
        wrapperContent.add(BukaBukuApp.createFooter(), BorderLayout.SOUTH);

        setViewportView(wrapperContent);
        setBorder(null);
        getVerticalScrollBar().setUnitIncrement(20);

        refresh();
    }

    void refresh() {
        listPanel.removeAll();
        if (BukaBukuApp.cartData.isEmpty()) {
            JLabel empty = new JLabel("Keranjang belanja masih kosong.");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 15));
            empty.setForeground(BukaBukuApp.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(10, 0, 0, 0));
            listPanel.add(empty);
        } else {
            for (CartItem item : BukaBukuApp.cartData) {
                listPanel.add(createCartItemCard(item));
            }
        }
        listPanel.add(Box.createVerticalGlue());
        listPanel.revalidate();
        listPanel.repaint();
        updateSummary();
    }

    void updateSummary() {
        long total = 0;
        for (CartItem item : BukaBukuApp.cartData) {
            if (item.selected) total += ((long) item.book.price * item.qty);
        }
        labelTotalHarga.setText(BukaBukuApp.formatRupiah(total));
    }

    private JPanel createCartItemCard(CartItem item) {
        RoundedPanel card = new RoundedPanel(15, BukaBukuApp.CARD_BG);
        card.setLayout(new BorderLayout(15, 0));
        card.setBorder(new EmptyBorder(12, 15, 12, 15));
        card.setMaximumSize(new Dimension(800, 130));
        card.setPreferredSize(new Dimension(800, 130));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftArea.setOpaque(false);

        JCheckBox chkBox = new JCheckBox();
        chkBox.setOpaque(false);
        chkBox.setSelected(item.selected);

        JLabel imgLabel = BukaBukuApp.loadIcon(item.book.imagePath, 60, 90);
        if (imgLabel.getIcon() == null) {
            imgLabel.setText("Foto");
            imgLabel.setPreferredSize(new Dimension(60, 90));
            imgLabel.setOpaque(true);
            imgLabel.setBackground(Color.WHITE);
        }

        leftArea.add(chkBox);
        leftArea.add(imgLabel);

        JPanel centerArea = new JPanel();
        centerArea.setLayout(new BoxLayout(centerArea, BoxLayout.Y_AXIS));
        centerArea.setOpaque(false);

        JLabel title = new JLabel(item.book.title);
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(BukaBukuApp.TEXT_DARK);

        JLabel price = new JLabel(BukaBukuApp.formatRupiah(item.book.price));
        price.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        price.setForeground(BukaBukuApp.TEXT_MUTED);

        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        qtyPanel.setOpaque(false);

        RoundedButton btnMin = new RoundedButton("−", BukaBukuApp.COLOR_PINK_SOFT, BukaBukuApp.TEXT_DARK);
        btnMin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnMin.setPreferredSize(new Dimension(40, 40));

        JLabel lblQty = new JLabel(String.valueOf(item.qty));
        lblQty.setFont(new Font("Segoe UI", Font.BOLD, 13));

        RoundedButton btnPlus = new RoundedButton("+", BukaBukuApp.COLOR_PINK_SOFT, BukaBukuApp.TEXT_DARK);
        btnPlus.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnPlus.setPreferredSize(new Dimension(40, 40));

        qtyPanel.add(btnMin);
        qtyPanel.add(lblQty);
        qtyPanel.add(btnPlus);

        centerArea.add(Box.createRigidArea(new Dimension(0, 4)));
        centerArea.add(title);
        centerArea.add(price);
        centerArea.add(Box.createRigidArea(new Dimension(0, 8)));
        centerArea.add(qtyPanel);

        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setOpaque(false);

        JLabel subtotal = new JLabel("<html><div style='text-align: right;'><span style='font-size:10px;color:gray;'>Subtotal</span><br/><b>"
                + BukaBukuApp.formatRupiah((long) item.book.price * item.qty) + "</b></div></html>");
        subtotal.setForeground(BukaBukuApp.COLOR_PINK_SOLID);

        RoundedButton btnDel = new RoundedButton("Hapus", new Color(220, 53, 69), Color.WHITE);
        btnDel.setPreferredSize(new Dimension(90, 35));
        btnDel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        rightArea.add(subtotal, BorderLayout.NORTH);
        rightArea.add(btnDel, BorderLayout.SOUTH);

        chkBox.addActionListener(e -> {
            item.selected = chkBox.isSelected();
            updateSummary();
        });

        btnMin.addActionListener(e -> {
            if (item.qty > 1) {
                item.qty--;
                final int q = item.qty;
                if (BukaBukuApp.currentUser != null) {
                    new SwingWorker<Void, Void>() {
                        protected Void doInBackground() throws Exception {
                            Database.saveOrUpdateCartItem(BukaBukuApp.currentUser.id, item.book.id, q);
                            return null;
                        }
                    }.execute();
                }
                lblQty.setText(String.valueOf(item.qty));
                subtotal.setText("<html><div style='text-align: right;'><span style='font-size:10px;color:gray;'>Subtotal</span><br/><b>"
                        + BukaBukuApp.formatRupiah((long) item.book.price * item.qty) + "</b></div></html>");
                updateSummary();
            }
        });

        btnPlus.addActionListener(e -> {
            if (item.qty >= item.book.stock) {
                BukaBukuApp.showNotificationToast(parentFrame, "Stok buku tidak mencukupi.");
                return;
            }
            item.qty++;
            final int q = item.qty;
            if (BukaBukuApp.currentUser != null) {
                new SwingWorker<Void, Void>() {
                    protected Void doInBackground() throws Exception {
                        Database.saveOrUpdateCartItem(BukaBukuApp.currentUser.id, item.book.id, q);
                        return null;
                    }
                }.execute();
            }
            lblQty.setText(String.valueOf(item.qty));
            subtotal.setText("<html><div style='text-align: right;'><span style='font-size:10px;color:gray;'>Subtotal</span><br/><b>"
                    + BukaBukuApp.formatRupiah((long) item.book.price * item.qty) + "</b></div></html>");
            updateSummary();
        });

        btnDel.addActionListener(e -> {
            BukaBukuApp.cartData.remove(item);
            if (BukaBukuApp.currentUser != null) {
                new SwingWorker<Void, Void>() {
                    protected Void doInBackground() throws Exception {
                        Database.removeFromCart(BukaBukuApp.currentUser.id, item.book.id);
                        return null;
                    }
                }.execute();
            }
            BukaBukuApp.refreshGrids(parentFrame);
            BukaBukuApp.updateNavbar();
        });

        card.add(leftArea, BorderLayout.WEST);
        card.add(centerArea, BorderLayout.CENTER);
        card.add(rightArea, BorderLayout.EAST);

        JPanel cardWrapper = new JPanel();
        cardWrapper.setLayout(new BoxLayout(cardWrapper, BoxLayout.Y_AXIS));
        cardWrapper.setOpaque(false);
        cardWrapper.add(card);
        cardWrapper.setBorder(new EmptyBorder(0, 0, 12, 0));
        return cardWrapper;
    }
}
