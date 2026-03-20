package com.girija.repository;

import java.util.Set;
import com.girija.model.Category;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long>{

    Set<Category> findBySalonId(Long salonId);
}
 