package com.codewithmosh.store.entities;

import com.codewithmosh.store.products.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "carts")
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;


    @Column(name = "date_created", insertable = false, updatable = false)
    private LocalDate dateCreated;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.MERGE, orphanRemoval = true,fetch = FetchType.EAGER)
    private Set<CartItem> items = new LinkedHashSet<>();

    /* asking the cart class to calculate the total price because it has all information to do so*/
    public BigDecimal getTotalPrice() {
        /* on the field cartItems we use the stream api to map each CartItem to its total price*/
        return items.stream() // stream field cartItems
                .map(CartItem::getTotalPrice) //map each CartItem to its total price, [10, 20, 30]
                .reduce(BigDecimal.ZERO, BigDecimal::add);// then reduce list to single value by adding up with 0 as initial value
    }

    public CartItem getCartItemById(long productId) {
        return items.stream()
                .filter(item -> item.getProduct().getId().equals(productId))//find item associated with this productId
                .findFirst()
                .orElse(null); // return null if not find
    }

    /* if product exists in the cart we update its quantity otherwise we add product in cart*/
    public CartItem addItem(Product product) {
        var cartItem = getCartItemById(product.getId());

        if(cartItem != null){
            cartItem.setQuantity(cartItem.getQuantity() + 1);
        } else {
            cartItem = new CartItem();
            cartItem.setProduct(product);
            cartItem.setQuantity(1);
            cartItem.setCart(this);
            items.add(cartItem); // add item to cart
        }
        return cartItem;
    }

    public  void removeItem(Long productId) {
        var cartItem = getCartItemById(productId);
        if(cartItem != null){
            items.remove(cartItem);
            cartItem.setCart(null); // set the cart associated to this item to null
        }
    }

    public  void clearCart() {
        items.clear();
    }

    public boolean cartIsEmpty() {
        return items.isEmpty();
    }

}