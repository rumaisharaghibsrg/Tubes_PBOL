import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Halaman Wishlist pengguna beserta logika tambah/hapus wishlist dan pindah ke keranjang.
 */
class WishlistPanel extends JScrollPane {
    private final JFrame parentFrame;
    private final JPanel gridPanel;

    WishlistPanel(JFrame frame) {
        this.parentFrame = frame;

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(25, 35, 10, 35));

        JLabel titleLabel = new JLabel("Wishlist Kamu");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(BukaBukuApp.TEXT_DARK);
        headerPanel.add(titleLabel);

        gridPanel = new JPanel(new GridLayout(0, 4, 20, 20));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(new EmptyBorder(10, 35, 30, 35));

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(BukaBukuApp.BG_MAIN);
        container.add(headerPanel);
        container.add(gridPanel);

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
        gridPanel.removeAll();
        for (Book b : BukaBukuApp.wishlistData) {
            gridPanel.add(CatalogPanel.createBookCard(b, parentFrame));
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    static void toggleWishlist(Book book, JFrame parentFrame) {
        if (BukaBukuApp.wishlistData.contains(book)) {
            BukaBukuApp.wishlistData.remove(book);
            if (BukaBukuApp.currentUser != null) {
                new SwingWorker<Void, Void>() {
                    protected Void doInBackground() throws Exception {
                        Database.removeFromWishlist(BukaBukuApp.currentUser.id, book.id);
                        return null;
                    }
                }.execute();
            }
            BukaBukuApp.showNotificationToast(parentFrame, "Dihapus dari Wishlist");
        } else {
            BukaBukuApp.wishlistData.add(book);
            if (BukaBukuApp.currentUser != null) {
                new SwingWorker<Void, Void>() {
                    protected Void doInBackground() throws Exception {
                        Database.addToWishlist(BukaBukuApp.currentUser.id, book.id);
                        return null;
                    }
                }.execute();
            }
            BukaBukuApp.showNotificationToast(parentFrame, "Ditambahkan ke Wishlist!");
        }
        BukaBukuApp.refreshGrids(parentFrame);
        BukaBukuApp.updateNavbar();
    }
}
