package com.biac.admin.model;

import java.util.List;

public class ModuleMenuVO {
	
	private Long menuId;
	private String name;
	private String config1;
	private String config2;
	private List<ModuleSubMenuVO> ModuleSubMenu;
	
	public Long getMenuId() {
		return menuId;
	}
	public void setMenuId(Long menuId) {
		this.menuId = menuId;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getConfig1() {
		return config1;
	}
	public void setConfig1(String config1) {
		this.config1 = config1;
	}
	public String getConfig2() {
		return config2;
	}
	public void setConfig2(String config2) {
		this.config2 = config2;
	}
	public List<ModuleSubMenuVO> getModuleSubMenu() {
		return ModuleSubMenu;
	}
	
	public void setModuleMenu(List<ModuleSubMenuVO> moduleSubMenu) {
		this.ModuleSubMenu = moduleSubMenu;
	}

}
