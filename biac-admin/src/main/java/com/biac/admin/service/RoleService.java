package com.biac.admin.service;

import java.util.List;

import com.biac.admin.entity.Role;
import com.biac.admin.model.ServiceResponse;

public interface RoleService {

	Role createRole(Role role);

	List<Role> getAllRoles();

	Role getRole(Integer roleId);

	Role updateRole(Role role);

	ServiceResponse deleteRole(Integer roleId);

}
