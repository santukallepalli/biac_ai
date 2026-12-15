package com.biac.admin.service;

import java.util.List;

import com.biac.admin.entity.AccessPrivilege;
import com.biac.admin.model.MenuVO;
import com.biac.admin.model.ModuleMenuVO;

public interface PrivilegesService {

	AccessPrivilege savePrivileges(AccessPrivilege privilege);

	List<AccessPrivilege> getPrivileges(Integer roleId);

	List<ModuleMenuVO> getDynamicMenu(Integer roleId);
	
	List<ModuleMenuVO> getMobileDynamicMenu(Integer roleId);

}
