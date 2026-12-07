/**
 * Model data buku untuk katalog, keranjang, wishlist, dan dashboard admin.
 */
class Book {
    int id, stock;
    String title, author, category, imagePath, description;
    int price;

    public Book(int id, String title, String author, String category, int price,
                String imagePath, String description, int stock) {
        this.id = id;
        this.stock = stock;
        this.title = title;
        this.author = author;
        this.category = category;
        this.price = price;
        this.imagePath = imagePath;
        this.description = description;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Book)) return false;
        Book book = (Book) other;
        return id > 0 && id == book.id;
    }

    @Override
    public int hashCode() {
        return id > 0 ? Integer.hashCode(id) : System.identityHashCode(this);
    }
}
