/**
 * Example 5: Shopping Facade
 * 
 * Simplifies complex shopping operations.
 */

class ProductCatalog { void listProducts() { } }
class Cart { void addItem(String item) { } void checkout() { } }
class PaymentGateway { void pay(double amount) { } }
class ShippingService { void calculate() { } void deliver() { } }

class ShoppingFacade {
    private ProductCatalog catalog;
    private Cart cart;
    private PaymentGateway payment;
    private ShippingService shipping;
    
    public ShoppingFacade() {
        this.catalog = new ProductCatalog();
        this.cart = new Cart();
        this.payment = new PaymentGateway();
        this.shipping = new ShippingService();
    }
    
    public void shop() {
        System.out.println("=== Shopping ===");
        catalog.listProducts();
        cart.addItem("Book");
        cart.checkout();
        payment.pay(25.99);
        shipping.calculate();
        shipping.deliver();
    }
}

public class Example5_ShoppingFacade {
    public static void main(String[] args) {
        ShoppingFacade shop = new ShoppingFacade();
        shop.shop();
    }
}
