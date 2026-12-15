package com.biac.admin.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.biac.admin.entity.AccessPrivilege;
import com.biac.admin.model.MenuVO;
import com.biac.admin.model.ModuleMenuVO;
import com.biac.admin.service.PrivilegesService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/admin/privileges")
public class PrivilegesController {
	
	@Autowired
	private PrivilegesService privilegesService;

	@PostMapping("")
	public AccessPrivilege save(@RequestBody AccessPrivilege privilege) {
		return privilegesService.savePrivileges(privilege);
	}

	@GetMapping("/{roleId}")
	public List<AccessPrivilege> getAllConfigParams(@PathVariable(name = "roleId") Integer roleId) {
		return privilegesService.getPrivileges(roleId);

	}
	
	@GetMapping("/menu/{roleId}")
	public List<ModuleMenuVO> getDynamicMenu(@PathVariable(name = "roleId") Integer roleId) {
		return privilegesService.getDynamicMenu(roleId);
	}
		
		@GetMapping("/MobileMenu/{roleId}")
		public List<ModuleMenuVO> getMobileDynamicMenu(@PathVariable(name = "roleId") Integer roleId) {
			return privilegesService.getMobileDynamicMenu(roleId);

	}
	
}
