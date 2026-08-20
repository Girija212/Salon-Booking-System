package com.girija.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.girija.model.User;

public interface  UserRepository extends JpaRepository<User, Long>{
  
}
