package com.example.inventory.repository;

import com.example.inventory.entity.FinishedGood;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FinishedGoodRepository extends JpaRepository<FinishedGood, Long> {
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update FinishedGood good
               set good.availableStock = good.availableStock - :quantity
             where good.id = :id
               and good.availableStock >= :quantity
            """)
    int deductIfAvailable(@Param("id") Long id, @Param("quantity") int quantity);

    List<FinishedGood> findByIdIn(Collection<Long> ids);
}
