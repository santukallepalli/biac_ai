package com.biac.admin.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.admin.entity.AccessPrivilege;
import com.biac.admin.model.ConfigVO;
import com.biac.admin.model.MenuVO;
import com.biac.admin.model.ModuleMenuVO;
import com.biac.admin.model.ModuleSubMenuVO;
import com.biac.admin.model.SubMenuVO;
import com.biac.admin.repository.AccessPrivilegesRepository;

@Service
public class PrivilegesServiceImpl implements PrivilegesService{
	
	@Autowired
	private AccessPrivilegesRepository accessPrivilegesRepo;
	
	@Autowired
	private ConfigService configService;


	@Override
	public AccessPrivilege savePrivileges(AccessPrivilege privilege) {

		return accessPrivilegesRepo.save(privilege);
	}

	@Override
	public List<AccessPrivilege> getPrivileges(Integer roleId) {
		return accessPrivilegesRepo.findAllByRoleId(roleId);
	}
	
	@Override
	public List<ModuleMenuVO> getDynamicMenu(Integer roleId) {
List<AccessPrivilege> privileges =  accessPrivilegesRepo.findAllByRoleId(roleId);
		
		List<ConfigVO> modules = configService.getModules("Module");
		
				
		List<ModuleMenuVO> menuList = new ArrayList<ModuleMenuVO>(); 

		for(ConfigVO config: modules) {
			List<ConfigVO> subModules = configService.getSubModulesList(config.getConfigId());

			ModuleMenuVO menuObj = new ModuleMenuVO();
			menuObj.setMenuId(config.getConfigId());
			menuObj.setName(config.getConfigVal());
			List<ModuleSubMenuVO> modsubMenu = new ArrayList<>();
			for(ConfigVO subModule : subModules) {
				for(AccessPrivilege privilege :  privileges) {
					if(subModule.getConfigId().intValue() == privilege.getSubModuleId() && privilege.getAccess()) {
						ModuleSubMenuVO subMenuObj = new ModuleSubMenuVO();
						subMenuObj.setMenuId(subModule.getConfigId());
						subMenuObj.setName(subModule.getConfigVal());
						subMenuObj.setConfig1(subModule.getConfigVal2());
						
						List<ConfigVO> subSubModule = configService.getSubSubModulesList(subModule.getConfigId());
						System.out.println(config.getConfigId());
						List<MenuVO> modsubSubMenu = new ArrayList<>();
						for(ConfigVO subSubModules : subSubModule) {
							for(AccessPrivilege Subprivilege :  privileges) {
								
								if(subSubModules.getConfigId().intValue() == Subprivilege.getSubModuleId() && Subprivilege.getAccess()) {
									
									MenuVO subSubMenuObj = new MenuVO();
									subSubMenuObj.setMenuId(subSubModules.getConfigId());
									subSubMenuObj.setName(subSubModules.getConfigVal());
									subSubMenuObj.setConfig1(subSubModules.getConfigVal2());
									
									
									List<ConfigVO> subSubSubModule = configService.getSubSubModulesList(subSubModules.getConfigId());
								
									List<SubMenuVO> modsubSubSubMenu = new ArrayList<>();
									for(ConfigVO subsubSubModules : subSubSubModule) {
										for(AccessPrivilege SubSubprivilege :  privileges) {
											
											if(subsubSubModules.getConfigId().intValue() == SubSubprivilege.getSubModuleId() && SubSubprivilege.getAccess()) {
												
												SubMenuVO subsubSubMenuObj = new SubMenuVO();
												subsubSubMenuObj.setMenuId(subsubSubModules.getConfigId());
												subsubSubMenuObj.setName(subsubSubModules.getConfigVal());
												subsubSubMenuObj.setConfig1(subsubSubModules.getConfigVal2());
												modsubSubSubMenu.add(subsubSubMenuObj);
												break;
											}
										}
									}
									
									subSubMenuObj.setSubMenu(modsubSubSubMenu);
									
									
									modsubSubMenu.add(subSubMenuObj);
									break;
								}
							}
						}
					
						subMenuObj.setModuleSubSubMenu(modsubSubMenu);						
						
						 modsubMenu.add(subMenuObj);
										
						break;
					}
				}
			}
			
			
			
			menuObj.setModuleMenu(modsubMenu);
			menuList.add(menuObj);
		}
		
		return menuList.stream().filter(menu -> { 
				for(AccessPrivilege privilege :  privileges) {
					if(menu.getMenuId().intValue() == privilege.getModuleId() && privilege.getAccess()) {
						return true;
					}
				}
				return false;
			}).collect(Collectors.toList());
	}
	
	@Override
	public List<ModuleMenuVO> getMobileDynamicMenu(Integer roleId) {
List<AccessPrivilege> privileges =  accessPrivilegesRepo.findAllByRoleId(roleId);
		
		List<ConfigVO> modules = configService.getMobileModules("Module");
		
				
		List<ModuleMenuVO> menuList = new ArrayList<ModuleMenuVO>(); 

		for(ConfigVO config: modules) {
			List<ConfigVO> subModules = configService.getMobileSubModulesList(config.getConfigId());

			ModuleMenuVO menuObj = new ModuleMenuVO();
			menuObj.setMenuId(config.getConfigId());
			menuObj.setName(config.getConfigVal());
		
			List<ModuleSubMenuVO> modsubMenu = new ArrayList<>();
			for(ConfigVO subModule : subModules) {
				for(AccessPrivilege privilege :  privileges) {
					if(subModule.getConfigId().intValue() == privilege.getSubModuleId() && privilege.getAccess()) {
						ModuleSubMenuVO subMenuObj = new ModuleSubMenuVO();
						subMenuObj.setMenuId(subModule.getConfigId());
						subMenuObj.setName(subModule.getConfigVal());
						subMenuObj.setConfig1(subModule.getConfigVal2());
						
						List<ConfigVO> subSubModule = configService.getMobileSubSubModulesList(subModule.getConfigId());
						System.out.println(config.getConfigId());
						List<MenuVO> modsubSubMenu = new ArrayList<>();
						for(ConfigVO subSubModules : subSubModule) {
							for(AccessPrivilege Subprivilege :  privileges) {
								
								if(subSubModules.getConfigId().intValue() == Subprivilege.getSubModuleId() && Subprivilege.getAccess()) {
									
									MenuVO subSubMenuObj = new MenuVO();
									subSubMenuObj.setMenuId(subSubModules.getConfigId());
									subSubMenuObj.setName(subSubModules.getConfigVal());
									subSubMenuObj.setConfig1(subSubModules.getConfigVal2());
									
									
									List<ConfigVO> subSubSubModule = configService.getSubSubModulesList(subSubModules.getConfigId());
								
									List<SubMenuVO> modsubSubSubMenu = new ArrayList<>();
									for(ConfigVO subsubSubModules : subSubSubModule) {
										for(AccessPrivilege SubSubprivilege :  privileges) {
											
											if(subsubSubModules.getConfigId().intValue() == SubSubprivilege.getSubModuleId() && SubSubprivilege.getAccess()) {
												
												SubMenuVO subsubSubMenuObj = new SubMenuVO();
												subsubSubMenuObj.setMenuId(subsubSubModules.getConfigId());
												subsubSubMenuObj.setName(subsubSubModules.getConfigVal());
												subsubSubMenuObj.setConfig1(subsubSubModules.getConfigVal2());
												modsubSubSubMenu.add(subsubSubMenuObj);
												break;
											}
										}
									}
									
									subSubMenuObj.setSubMenu(modsubSubSubMenu);
									
									
									modsubSubMenu.add(subSubMenuObj);
									break;
								}
							}
						}
					
						subMenuObj.setModuleSubSubMenu(modsubSubMenu);						
						
						 modsubMenu.add(subMenuObj);
										
						break;
					}
				}
			}
			
			
			
			menuObj.setModuleMenu(modsubMenu);
			menuList.add(menuObj);
		}
		
		return menuList.stream().filter(menu -> { 
				for(AccessPrivilege privilege :  privileges) {
					if(menu.getMenuId().intValue() == privilege.getModuleId() && privilege.getAccess()) {
						return true;
					}
				}
				return false;
			}).collect(Collectors.toList());
	}

}
