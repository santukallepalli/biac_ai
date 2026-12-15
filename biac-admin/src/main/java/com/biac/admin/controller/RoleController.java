package com.biac.admin.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.biac.admin.entity.Role;
import com.biac.admin.model.ServiceResponse;
import com.biac.admin.service.RoleService;


@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
@RequestMapping("api/admin/role")
public class RoleController {

	@Autowired
	private RoleService roleService; 
	
	@GetMapping("")
    public List<Role> createRole() {
		  return roleService.getAllRoles();
	}
	
	@GetMapping("/{roleId}")
	public Role getRoleById(@PathVariable(name = "roleId") Integer roleId) {
		return roleService.getRole(roleId);
	}

	
	@PostMapping("")
     public Role createRole(@RequestBody Role role) {
		  return roleService.createRole(role);
	}
	
	@PutMapping("")
	public Role updateRole(@RequestBody Role role){
			
		return roleService.updateRole(role);
	}
	
	
	@DeleteMapping("/{roleId}")
	public ServiceResponse deleteRole(@PathVariable(name = "roleId") Integer roleId) {
		return roleService.deleteRole(roleId);
	}
	
}
