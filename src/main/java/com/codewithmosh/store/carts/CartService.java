package com.codewithmosh.store.services;

import com.codewithmosh.store.carts.CartDto;
import com.codewithmosh.store.dtos.CartItemDto;
import com.codewithmosh.store.entities.Cart;
import com.codewithmosh.store.exceptions.CartNotFoundException;
import com.codewithmosh.store.products.ProductNotFoundException;
import com.codewithmosh.store.mappers.CartMapper;
import com.codewithmosh.store.repositories.CartRepository;
import com.codewithmosh.store.products.ProductRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class CartService {
    private CartRepository cartRepository;
    private CartMapper cartMapper;
    private ProductRepository productRepository;

    public CartDto createCart() {
        var cart = new Cart();
        cartRepository.save(cart); // save cart to DB

        return cartMapper.toDto(cart);
    }

    public CartItemDto addItemToCart(UUID cartId, Long productId) {
        // check if cart id exist
        var cart = cartRepository.getCartWithItems(cartId).orElse(null);
        if(cart == null){
            throw new CartNotFoundException();
        }

        // check if product exists by its id
        var product = productRepository.findById(productId).orElse(null);
        if(product == null){
            // return a bad request because client sent bad data
            throw new ProductNotFoundException();
        }

        /* if product exists in the cart we update its quantity otherwise we add product in cart*/
        var cartItem = cart.addItem(product);

        cartRepository.save(cart); // save to db
        return cartMapper.toDto(cartItem); // map it to a DTO before returning to a client
    }

    public CartDto getCart(UUID cartId) {
        // check if cart id exist
        var cart = cartRepository.getCartWithItems(cartId).orElse(null);
        if(cart == null){
            throw new CartNotFoundException();
        }

        return cartMapper.toDto(cart);
    }

    public CartItemDto updateItem(UUID cartId, Long productId, Integer quantity) {
        var cart =  cartRepository.getCartWithItems(cartId).orElse(null);
        if(cart == null){
            throw new CartNotFoundException();
        }

        var cartItem = cart.getCartItemById(productId); // find item associated with this productId

        // if doesn't exist
        if(cartItem == null){
            throw new ProductNotFoundException();

        }
        cartItem.setQuantity(quantity);
        cartRepository.save(cart);

        return cartMapper.toDto(cartItem);
    }

    public void removeItem(UUID cartId, Long productId) {
        var cart =  cartRepository.getCartWithItems(cartId).orElse(null);
        if(cart == null){
            throw  new CartNotFoundException();
        }

        cart.removeItem(productId);
        cartRepository.save(cart); // save changes to db
    }

    public void clearCart(UUID cartId) {
        var cart =  cartRepository.getCartWithItems(cartId).orElse(null);
        if(cart == null){
            throw  new CartNotFoundException();
        }

        cart.clearCart();
        cartRepository.save(cart); // save changes to db
    }
}
