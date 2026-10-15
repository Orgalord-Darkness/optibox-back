package com.example.tdspring.repositories;

import com.example.tdspring.models.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    List<Stock> findByAvailable(boolean available);

    // tous les stocks pour un produit donné
    List<Stock> findByProductId(Long id);

    @NativeQuery(value= "SELECT count(*), stock.date_creation, product.title FROM stock INNER JOIN product ON stock.id_product = product.id WHERE stock.status = 2")
    Page<Stock> getAllStocksHs(); 
}