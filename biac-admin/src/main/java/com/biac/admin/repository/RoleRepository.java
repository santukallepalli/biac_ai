package com.biac.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biac.admin.entity.Role;

public interface RoleRepository extends JpaRepository<Role,Integer> {

}
