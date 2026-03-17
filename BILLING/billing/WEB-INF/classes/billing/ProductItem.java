package billing;
//dont delete
public class ProductItem {
    public int productId;
    public int qty;
    public double price;
    public double discount;
    public double total;
    public int gst;

    public ProductItem(int productId, int qty, double price, double discount, double total,int gst) {
        this.productId = productId;
        this.qty = qty;
        this.price = price;
        this.discount = discount;
        this.total = total;
        this.gst = gst;
    }
}
