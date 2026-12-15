package com.biac.admin.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biac.admin.entity.AccessPrivilege;

public interface AccessPrivilegesRepository extends JpaRepository<AccessPrivilege, Integer>{

	List<AccessPrivilege> findAllByRoleId(Integer roleId);

}
