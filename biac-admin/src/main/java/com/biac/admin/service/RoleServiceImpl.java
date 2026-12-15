package com.biac.admin.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.admin.repository.RoleRepository;
import com.biac.admin.entity.Role;
import com.biac.admin.model.ServiceResponse;

@Service
public class RoleServiceImpl implements RoleService {
	
	@Autowired
	private RoleRepository roleRepository;

	@Override
	public Role createRole(Role role) {
		role.setStatus("1");
		return roleRepository.save(role);
	}

	@Override
	public List<Role> getAllRoles() {
		return roleRepository.findAll();
	}

	@Override
	public Role getRole(Integer roleId) {
		return roleRepository.getOne(roleId);
	}

	@Override
	public Role updateRole(Role role) {
		return roleRepository.save(role);
	}

	@Override
	public ServiceResponse deleteRole(Integer roleId) {
		
		ServiceResponse response = new ServiceResponse();
		try{
			roleRepository.deleteById(roleId);
			response.setStatus("success");
			response.setMessage("Role deleted succefully");
		}catch(Exception e) {
			System.out.println(e);
			response.setStatus("failure");
			response.setMessage("Role not deleted");
		}
		
		return response;
	}

}
