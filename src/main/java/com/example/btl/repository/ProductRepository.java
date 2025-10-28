package com.example.btl.repository;

import com.example.btl.domain.Product;
import com.example.btl.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByOwner(User owner);
}


