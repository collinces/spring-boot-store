package com.codewithmosh.store.repositories;

import com.codewithmosh.store.entities.Cart;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;


public interface CartRepository extends JpaRepository<Cart, UUID> {
    //items.product is a nested relationship between entity items and entity product
    @EntityGraph(attributePaths = "items.product") // adding product to each item
    @Query("select c from Cart c where c.id  = :cartId") // JPQL
    // return type Optional means we may not find the cart
    Optional<Cart> getCartWithItems(@Param("cartId") UUID cartId);
}