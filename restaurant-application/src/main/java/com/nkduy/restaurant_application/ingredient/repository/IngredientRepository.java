package com.nkduy.restaurant_application.ingredient.repository;

import com.nkduy.restaurant_application.ingredient.entity.Ingredient;
import com.nkduy.restaurant_application.order2.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface IngredientRepository extends JpaRepository<Ingredient, String> {
    Page<Ingredient> findByNameContainingIgnoreCase(String name, Pageable pageable);
    boolean existsByNameIgnoreCase(String name);

//    Optional<Ingredient> findAllById(List<String> ids);


    @Query("""
    SELECT pi.ingredient
    FROM ProductIngredient pi, OrderItem oi
    JOIN oi.order o
    WHERE pi.productSize.id = oi.sizeId
      AND o.status = :status
      AND o.createdAt >= :from
      AND o.createdAt < :to
    GROUP BY pi.ingredient
    ORDER BY SUM(pi.quantity * oi.quantity) DESC
""")
    List<Ingredient> findMostConsumedIngredient(
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("status") OrderStatus status,
            Pageable pageable
    );
}
