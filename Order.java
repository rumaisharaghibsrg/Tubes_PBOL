import java.util.ArrayList;
import java.util.List;

/**
 * Model transaksi pesanan pelanggan.
 */
class Order {
    String id, date, status;
    String customerName = "";
    String phone = "";
    String address = "";
    String paymentMethod = "";
    List<CartItem> items;
    long total;

    public Order(String id, String date, List<CartItem> items, long total, String status) {
        this.id = id;
        this.date = date;
        this.items = new ArrayList<>(items);
        this.total = total;
        this.status = status;
    }
}
