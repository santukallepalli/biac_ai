package com.biac.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biac.admin.entity.User;

public interface UserRepository extends JpaRepository<User, Integer>{

}
