class CartItem {
    Book book;
    int qty;
    boolean selected = false;

    public CartItem(Book book, int qty) {
        this.book = book;
        this.qty = qty;
    }
}
