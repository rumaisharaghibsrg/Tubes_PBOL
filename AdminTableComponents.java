import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

/**
 * Kumpulan renderer dan editor sel JTable untuk panel-panel dashboard admin.
 */
class ActionRenderer extends JPanel implements TableCellRenderer {
    final JButton edit;
    final JButton delete = AdminDashboardApp.smallActionButton("Hapus", AdminDashboardApp.RED);
    final boolean lockCompletedOrders;

    ActionRenderer() {
        this("Edit", false);
    }

    ActionRenderer(String editLabel, boolean lockCompletedOrders) {
        this.edit = AdminDashboardApp.smallActionButton(editLabel, AdminDashboardApp.SAGE_GREEN);
        this.lockCompletedOrders = lockCompletedOrders;
        setLayout(new GridBagLayout());
        setBackground(AdminDashboardApp.WHITE);
        JPanel box = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        box.setOpaque(false);
        box.add(edit);
        box.add(delete);
        add(box);
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focus, int row, int column) {
        setBackground(selected ? AdminDashboardApp.SOFT_PINK : AdminDashboardApp.WHITE);
        boolean locked = lockCompletedOrders
                && AdminDashboardApp.isOrderLocked(String.valueOf(table.getValueAt(row, 4)));
        edit.setEnabled(!locked);
        delete.setEnabled(!locked);
        return this;
    }
}

class BookActionEditor extends AbstractCellEditor implements TableCellEditor {
    JPanel panel = new JPanel(new GridBagLayout());
    JButton edit = AdminDashboardApp.smallActionButton("Edit", AdminDashboardApp.SAGE_GREEN);
    JButton delete = AdminDashboardApp.smallActionButton("Hapus", AdminDashboardApp.RED);
    BookPanel owner;
    int row;

    BookActionEditor(BookPanel owner) {
        this.owner = owner;
        panel.setBackground(AdminDashboardApp.WHITE);
        JPanel box = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        box.setOpaque(false);
        box.add(edit);
        box.add(delete);
        panel.add(box);
        edit.addActionListener(e -> { fireEditingStopped(); owner.editBook(row); });
        delete.addActionListener(e -> { fireEditingStopped(); owner.deleteBook(row); });
    }

    public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
        row = t.convertRowIndexToModel(r);
        panel.setBackground(AdminDashboardApp.SOFT_PINK);
        return panel;
    }

    public Object getCellEditorValue() { return "Aksi"; }
}

class UserActionEditor extends AbstractCellEditor implements TableCellEditor {
    JPanel panel = new JPanel(new GridBagLayout());
    JButton edit = AdminDashboardApp.smallActionButton("Edit", AdminDashboardApp.SAGE_GREEN);
    JButton delete = AdminDashboardApp.smallActionButton("Hapus", AdminDashboardApp.RED);
    UserPanel owner;
    int row;

    UserActionEditor(UserPanel owner) {
        this.owner = owner;
        panel.setBackground(AdminDashboardApp.WHITE);
        JPanel box = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        box.setOpaque(false);
        box.add(edit);
        box.add(delete);
        panel.add(box);
        edit.addActionListener(e -> { fireEditingStopped(); owner.openUserDialog(row); });
        delete.addActionListener(e -> { fireEditingStopped(); owner.deleteUser(row); });
    }

    public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
        row = t.convertRowIndexToModel(r);
        panel.setBackground(AdminDashboardApp.SOFT_PINK);
        return panel;
    }

    public Object getCellEditorValue() { return "Aksi"; }
}

class OrderActionEditor extends AbstractCellEditor implements TableCellEditor {
    JPanel panel = new JPanel(new GridBagLayout());
    JButton edit = AdminDashboardApp.smallActionButton("Perbarui Status", AdminDashboardApp.SAGE_GREEN);
    JButton delete = AdminDashboardApp.smallActionButton("Hapus", AdminDashboardApp.RED);
    OrderPanel owner;
    int row;

    OrderActionEditor(OrderPanel owner) {
        this.owner = owner;
        panel.setBackground(AdminDashboardApp.WHITE);
        JPanel box = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        box.setOpaque(false);
        box.add(edit);
        box.add(delete);
        panel.add(box);
        edit.addActionListener(e -> { fireEditingStopped(); owner.openOrderDialog(row); });
        delete.addActionListener(e -> { fireEditingStopped(); owner.deleteOrder(row); });
    }

    public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
        row = t.convertRowIndexToModel(r);
        String currentStatus = String.valueOf(t.getValueAt(r, 4));
        boolean locked = AdminDashboardApp.isOrderLocked(currentStatus);
        edit.setEnabled(!locked);
        delete.setEnabled(!locked);
        edit.setToolTipText(locked ? "Pesanan berstatus " + currentStatus + " tidak dapat diubah." : null);
        delete.setToolTipText(locked ? "Pesanan berstatus " + currentStatus + " tidak dapat dihapus." : null);
        panel.setBackground(AdminDashboardApp.SOFT_PINK);
        return panel;
    }

    public Object getCellEditorValue() { return "Aksi"; }
}

class BookImageRenderer extends DefaultTableCellRenderer {
    private final JLabel label = new JLabel("", SwingConstants.CENTER);

    BookImageRenderer() {
        label.setOpaque(true);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 10));
    }

    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focus, int row, int column) {
        label.setBackground(selected ? AdminDashboardApp.SOFT_PINK : AdminDashboardApp.WHITE);
        ImageIcon icon = value == null ? null : AdminDashboardApp.getScaledIcon(value.toString(), 40, 56);
        if (icon != null) {
            label.setIcon(icon);
            label.setText("");
        } else {
            label.setIcon(null);
            label.setText("No IMG");
            label.setForeground(AdminDashboardApp.MUTED);
        }
        return label;
    }
}

class StockRenderer extends DefaultTableCellRenderer {
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, column);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        int stock = Integer.parseInt(value.toString());
        label.setForeground(stock < 5 ? AdminDashboardApp.RED : AdminDashboardApp.DARK);
        label.setFont(new Font("Segoe UI", stock < 5 ? Font.BOLD : Font.PLAIN, 13));
        return label;
    }
}

class StatusRenderer extends DefaultTableCellRenderer {
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, column);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        String status = value == null ? "" : value.toString();
        if (status.equals("Aktif") || status.equals("Selesai") || status.equals("Diproses") || status.equals("Dikirim")) {
            label.setForeground(new Color(22, 101, 52));
            label.setBackground(new Color(220, 252, 231));
        } else {
            label.setForeground(new Color(153, 27, 27));
            label.setBackground(new Color(254, 226, 226));
        }
        label.setOpaque(true);
        return label;
    }
}
