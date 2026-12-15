package com.biac.admin.service;

import java.util.List;

import com.biac.admin.entity.Config;
import com.biac.admin.entity.ConfigType;
import com.biac.admin.model.ConfigVO;

public interface ConfigService {

	Config saveConfig(Config config);

	List<ConfigType> getAllConfigTypes();

	ConfigType getConfigType(Long configTypeId);

	ConfigType updateVisitor(ConfigType configType, Long configTypeId);

	List<Config> getAllConfigParams();

	void deleteConfig(Long configId);

	void configStatusUpdation(Long configId,Boolean status);
	
	List<ConfigVO> getConfigParams(String configTypeName);

	List<ConfigVO> getConfigParam(Long configId);

	List<ConfigVO> getModules(String configTypeName);
	
	List<ConfigVO> getMobileModules(String configTypeName);

	List<ConfigVO> getSubModules(Long moduleId);

	List<ConfigVO> getSubModulesList(Long moduleId);
	
	List<ConfigVO> getSubSubModulesList(Long moduleId);
	
     List<ConfigVO> getMobileSubModulesList(Long moduleId);
	
	List<ConfigVO> getMobileSubSubModulesList(Long moduleId);

}
