import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Halaman Riwayat Belanja: daftar kartu pesanan, ringkasan belanja, dan ekspor struk PDF.
 */
class OrderHistoryPanel extends JScrollPane {
    private final JFrame parentFrame;
    private final JPanel listPanel;
    private final JLabel labelTotalPesanan;
    private final JLabel labelMenungguDiproses;
    private final JLabel labelTotalPengeluaran;

    OrderHistoryPanel(JFrame frame) {
        this.parentFrame = frame;

        JPanel container = new JPanel(new BorderLayout(25, 0));
        container.setBackground(BukaBukuApp.BG_MAIN);
        container.setBorder(new EmptyBorder(25, 40, 25, 40));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Riwayat Belanja");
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
        leftPanel.add(Box.createVerticalGlue());

        RoundedPanel summaryPanel = new RoundedPanel(18, BukaBukuApp.CARD_BG);
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        summaryPanel.setPreferredSize(new Dimension(320, 325));

        JLabel sumTitle = new JLabel("Ringkasan Belanja");
        sumTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sumTitle.setForeground(BukaBukuApp.TEXT_DARK);
        sumTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        labelTotalPesanan = new JLabel("0");
        labelTotalPesanan.setFont(new Font("Segoe UI", Font.BOLD, 20));
        labelTotalPesanan.setForeground(BukaBukuApp.COLOR_DARK_GREEN);

        labelMenungguDiproses = new JLabel("0");
        labelMenungguDiproses.setFont(new Font("Segoe UI", Font.BOLD, 20));
        labelMenungguDiproses.setForeground(new Color(180, 83, 9));

        labelTotalPengeluaran = new JLabel("Rp 0");
        labelTotalPengeluaran.setFont(new Font("Segoe UI", Font.BOLD, 20));
        labelTotalPengeluaran.setForeground(BukaBukuApp.COLOR_PINK_SOLID);

        RoundedPanel infoCard = new RoundedPanel(12, BukaBukuApp.COLOR_PINK_SOFT);
        infoCard.setLayout(new BorderLayout());
        infoCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        JLabel infoText = new JLabel(
                "<html><div style='text-align: center;'>Terima kasih telah berbelanja di BukaBuku!</div></html>",
                SwingConstants.CENTER);
        infoText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoText.setForeground(BukaBukuApp.TEXT_DARK);
        infoCard.add(infoText, BorderLayout.CENTER);

        summaryPanel.add(sumTitle);
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        summaryPanel.add(createDivider());
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 16)));
        summaryPanel.add(createSummaryRow("Total Pesanan", labelTotalPesanan));
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        summaryPanel.add(createSummaryRow("Menunggu Diproses", labelMenungguDiproses));
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        summaryPanel.add(createSummaryRow("Total Pengeluaran", labelTotalPengeluaran));
        summaryPanel.add(Box.createVerticalGlue());
        summaryPanel.add(Box.createRigidArea(new Dimension(0, 16)));
        summaryPanel.add(infoCard);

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
        if (BukaBukuApp.orderHistory.isEmpty()) {
            JLabel empty = new JLabel("Belum ada riwayat belanja.");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 15));
            empty.setForeground(BukaBukuApp.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(10, 0, 0, 0));
            listPanel.add(empty);
        } else {
            for (Order order : BukaBukuApp.orderHistory) {
                listPanel.add(createOrderCard(order));
                listPanel.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        }
        listPanel.add(Box.createVerticalGlue());
        listPanel.revalidate();
        listPanel.repaint();
        updateSummary();
    }

    void updateSummary() {
        int totalPesanan = BukaBukuApp.orderHistory.size();
        int menungguCount = 0;
        long totalSpent = 0;
        for (Order o : BukaBukuApp.orderHistory) {
            if (isPendingOrderStatus(o.status)) menungguCount++;
            if (isValidSpentOrderStatus(o.status)) totalSpent += o.total;
        }
        labelTotalPesanan.setText(String.valueOf(totalPesanan));
        labelMenungguDiproses.setText(String.valueOf(menungguCount));
        labelTotalPengeluaran.setText(BukaBukuApp.formatRupiah(totalSpent));
    }

    private static boolean isPendingOrderStatus(String status) {
        if (status == null) return false;
        String s = status.trim();
        return "Pending".equalsIgnoreCase(s) || "Diproses".equalsIgnoreCase(s);
    }

    private static boolean isValidSpentOrderStatus(String status) {
        if (status == null) return false;
        String s = status.trim();
        return "Selesai".equalsIgnoreCase(s) || "Dikirim".equalsIgnoreCase(s) || "Diproses".equalsIgnoreCase(s);
    }

    private static JPanel createSummaryRow(String labelText, JLabel valueLabel) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(BukaBukuApp.TEXT_MUTED);
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(lbl, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        return row;
    }

    private static JPanel createDivider() {
        JPanel divider = new JPanel();
        divider.setBackground(new Color(228, 222, 215));
        divider.setPreferredSize(new Dimension(0, 1));
        divider.setMinimumSize(new Dimension(0, 1));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        return divider;
    }

    private static JPanel createStatusBadge(String rawStatus) {
        String status = (rawStatus == null || rawStatus.trim().isEmpty()) ? "Pending" : rawStatus.trim();
        Color bg;
        Color fg;
        if ("Selesai".equalsIgnoreCase(status)) {
            bg = new Color(220, 252, 231);
            fg = new Color(22, 101, 52);
        } else if ("Dikirim".equalsIgnoreCase(status)) {
            bg = new Color(209, 250, 229);
            fg = new Color(6, 95, 70);
        } else if ("Pending".equalsIgnoreCase(status) || "Diproses".equalsIgnoreCase(status)) {
            bg = new Color(254, 243, 199);
            fg = new Color(146, 64, 14);
        } else if ("Dibatalkan".equalsIgnoreCase(status)) {
            bg = new Color(254, 226, 226);
            fg = new Color(153, 27, 27);
        } else {
            bg = new Color(243, 244, 246);
            fg = BukaBukuApp.TEXT_DARK;
        }

        RoundedPanel badge = new RoundedPanel(14, bg);
        badge.setLayout(new GridBagLayout());
        badge.setBorder(new EmptyBorder(5, 14, 5, 14));
        JLabel lblStatus = new JLabel(status);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStatus.setForeground(fg);
        badge.add(lblStatus);

        JPanel badgeWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(badge);
        return badgeWrapper;
    }

    private JPanel createOrderCard(Order order) {
        RoundedPanel card = new RoundedPanel(18, BukaBukuApp.CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 24, 20, 24));
        card.setMaximumSize(new Dimension(1000, Integer.MAX_VALUE));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftHeader.setOpaque(false);

        RoundedPanel iconReceipt = new RoundedPanel(10, BukaBukuApp.COLOR_PINK_SOFT, BukaBukuApp.COLOR_PINK_SOLID);
        iconReceipt.setLayout(new GridBagLayout());
        iconReceipt.setBorder(new EmptyBorder(6, 10, 6, 10));
        JLabel lblIcon = new JLabel("INV");
        lblIcon.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblIcon.setForeground(BukaBukuApp.COLOR_PINK_SOLID);
        iconReceipt.add(lblIcon);

        JPanel textHeader = new JPanel();
        textHeader.setLayout(new BoxLayout(textHeader, BoxLayout.Y_AXIS));
        textHeader.setOpaque(false);

        JLabel lblOrder = new JLabel("Pesanan " + order.id);
        lblOrder.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblOrder.setForeground(BukaBukuApp.TEXT_DARK);

        JLabel lblDate = new JLabel(order.date);
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDate.setForeground(BukaBukuApp.TEXT_MUTED);

        textHeader.add(lblOrder);
        textHeader.add(Box.createRigidArea(new Dimension(0, 2)));
        textHeader.add(lblDate);
        leftHeader.add(iconReceipt);
        leftHeader.add(textHeader);

        header.add(leftHeader, BorderLayout.WEST);
        header.add(createStatusBadge(order.status), BorderLayout.EAST);

        card.add(header);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(createDivider());
        card.add(Box.createRigidArea(new Dimension(0, 14)));

        for (int i = 0; i < order.items.size(); i++) {
            CartItem item = order.items.get(i);
            JPanel itemPanel = new JPanel(new BorderLayout(16, 0));
            itemPanel.setOpaque(false);
            itemPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

            JLabel imgLabel = BukaBukuApp.loadIcon(item.book.imagePath, 48, 68);
            imgLabel.setPreferredSize(new Dimension(48, 68));
            imgLabel.setMinimumSize(new Dimension(48, 68));
            imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
            imgLabel.setVerticalAlignment(SwingConstants.CENTER);
            imgLabel.setBorder(BorderFactory.createLineBorder(new Color(230, 224, 218), 1));
            if (imgLabel.getIcon() == null) {
                imgLabel.setText("Buku");
                imgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                imgLabel.setForeground(BukaBukuApp.TEXT_MUTED);
                imgLabel.setOpaque(true);
                imgLabel.setBackground(Color.WHITE);
            }

            JPanel textItem = new JPanel();
            textItem.setLayout(new BoxLayout(textItem, BoxLayout.Y_AXIS));
            textItem.setOpaque(false);

            JLabel title = new JLabel(item.book.title);
            title.setFont(new Font("Segoe UI", Font.BOLD, 14));
            title.setForeground(BukaBukuApp.TEXT_DARK);
            title.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel qtyPrice = new JLabel("x " + item.qty + "  •  " + BukaBukuApp.formatRupiah(item.book.price));
            qtyPrice.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            qtyPrice.setForeground(BukaBukuApp.TEXT_MUTED);
            qtyPrice.setAlignmentX(Component.LEFT_ALIGNMENT);

            textItem.add(title);
            textItem.add(Box.createRigidArea(new Dimension(0, 4)));
            textItem.add(qtyPrice);

            JPanel centerHolder = new JPanel(new GridBagLayout());
            centerHolder.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.WEST;
            centerHolder.add(textItem, gbc);

            JLabel itemSubtotal = new JLabel(
                    BukaBukuApp.formatRupiah((long) item.book.price * item.qty), SwingConstants.RIGHT);
            itemSubtotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
            itemSubtotal.setForeground(BukaBukuApp.TEXT_DARK);
            itemSubtotal.setVerticalAlignment(SwingConstants.CENTER);

            itemPanel.add(imgLabel, BorderLayout.WEST);
            itemPanel.add(centerHolder, BorderLayout.CENTER);
            itemPanel.add(itemSubtotal, BorderLayout.EAST);

            card.add(itemPanel);
            if (i < order.items.size() - 1) {
                card.add(Box.createRigidArea(new Dimension(0, 12)));
            }
        }

        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(createDivider());
        card.add(Box.createRigidArea(new Dimension(0, 14)));

        JPanel footerRow = new JPanel(new BorderLayout(16, 0));
        footerRow.setOpaque(false);
        footerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        footerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JPanel footerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        footerLeft.setOpaque(false);

        JLabel itemCountInfo = new JLabel(order.items.size() + " produk");
        itemCountInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        itemCountInfo.setForeground(BukaBukuApp.TEXT_MUTED);

        RoundedButton btnDownloadPdf = new RoundedButton(
                "Unduh Struk (PDF)", BukaBukuApp.COLOR_DARK_GREEN, Color.WHITE);
        btnDownloadPdf.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDownloadPdf.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnDownloadPdf.setPreferredSize(null);
        btnDownloadPdf.addActionListener(e -> ReceiptPdfExporter.exportWithChooser(order, parentFrame));

        footerLeft.add(itemCountInfo);
        footerLeft.add(btnDownloadPdf);

        JPanel innerRight = new JPanel();
        innerRight.setLayout(new BoxLayout(innerRight, BoxLayout.Y_AXIS));
        innerRight.setOpaque(false);

        JLabel lblTotalText = new JLabel("TOTAL PEMBAYARAN");
        lblTotalText.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTotalText.setForeground(BukaBukuApp.TEXT_MUTED);
        lblTotalText.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel lblTotalSum = new JLabel(BukaBukuApp.formatRupiah(order.total));
        lblTotalSum.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotalSum.setForeground(BukaBukuApp.COLOR_PINK_SOLID);
        lblTotalSum.setAlignmentX(Component.RIGHT_ALIGNMENT);

        innerRight.add(lblTotalText);
        innerRight.add(Box.createRigidArea(new Dimension(0, 2)));
        innerRight.add(lblTotalSum);

        footerRow.add(footerLeft, BorderLayout.WEST);
        footerRow.add(innerRight, BorderLayout.EAST);

        card.add(footerRow);
        return card;
    }
}
