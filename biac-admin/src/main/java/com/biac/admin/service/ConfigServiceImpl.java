package com.biac.admin.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.admin.entity.Config;
import com.biac.admin.entity.ConfigType;
import com.biac.admin.model.ConfigVO;
import com.biac.admin.repository.ConfigRepository;
import com.biac.admin.repository.ConfigTypeRepository;
@Service
public class ConfigServiceImpl implements ConfigService {

	@Autowired
	private ConfigRepository configRepository;
	
	@Autowired
	private ConfigTypeRepository configTypeRepository;
	
	
	@Override
	@Transactional
	public Config saveConfig(Config config) {
		config.setStatus(true);
		config.setIsParentModuleID(config.getIsParentModuleID());
		if(config.getIsParent() != null && config.getIsParent().equals("Y")) {
			ConfigType configType = new ConfigType();
			configType.setConfigTypeName(config.getConfigVal());
			configType.setStatus(true);
			configType.setisparentTypeId(config.getIsParentModuleID());
			config.setStatus(true);
			
			configTypeRepository.save(configType);
		}
		
		return configRepository.save(config);
	}

	@Override
	public List<ConfigType> getAllConfigTypes() {
		return configTypeRepository.findAll();
	}

	@Override
	public ConfigType getConfigType(Long configTypeId) {
		return null;
	}

	@Override
	public ConfigType updateVisitor(ConfigType configType, Long configTypeId) {
		return null;
	}

	@Override
	public List<Config> getAllConfigParams() {
		
		List<Config> configList =  configRepository.findAll();
		
		/*System.out.println("Config List:::"+ configList.size());
		return configList.stream().map(config -> {
			ConfigVO configVo = new ConfigVO(config.getConfigId(), config.getConfigVal(), config.getStatus());
			 // ConfigType configType = config.getConfigType();
			 // System.out.println("configType :::: "+configType);
			// ConfigTypeVO configTypeVo = new ConfigTypeVO(configType.getConfigTypeId(), configType.getConfigTypeName(), configType.getStatus());
			// configVo.setConfigType(configTypeVo);
            return configVo;
        }).collect(Collectors.toList());*/
		
		return configList;
	}

	@Override
	public void deleteConfig(Long configId) {
		configRepository.deleteById(configId);
		
	}

	@Override
	public List<ConfigVO> getConfigParams(String configTypeName) {

		List<Config> configList =  configRepository.fetchConfigs(configTypeName);
		
		return configList.stream().map(config -> {
			ConfigVO configVo = new ConfigVO(config.getConfigId(), config.getConfigVal(), config.getStatus());
			// ConfigType configType = config.getConfigType();
			// ConfigTypeVO configTypeVo = new ConfigTypeVO(configType.getConfigTypeId(), configType.getConfigTypeName(), config.getStatus());
			// configVo.setConfigType(configTypeVo);
            return configVo;
        }).collect(Collectors.toList());
	}
	
	@Override
	public List<ConfigVO> getModules(String configTypeName) {

		List<ConfigType> configList =  configTypeRepository.fetchSubConfigTypes(configTypeName);
		
		//System.out.println("testing.....");
		
		return configList.stream().map(config -> {
			ConfigVO configVo = new ConfigVO(config.getConfigTypeId(), config.getConfigTypeName(), config.getStatus());
			// ConfigType configType = config.getConfigType();
			// ConfigTypeVO configTypeVo = new ConfigTypeVO(configType.getConfigTypeId(), configType.getConfigTypeName(), config.getStatus());
			// configVo.setConfigType(configTypeVo);
            return configVo;
        }).collect(Collectors.toList());
	}
	
	@Override
	public List<ConfigVO> getMobileModules(String configTypeName) {

		List<ConfigType> configList =  configTypeRepository.fetchMobileSubConfigTypes(configTypeName);
		
		//System.out.println("testing.....");
		
		return configList.stream().map(config -> {
			ConfigVO configVo = new ConfigVO(config.getConfigTypeId(), config.getConfigTypeName(), config.getStatus());
			// ConfigType configType = config.getConfigType();
			// ConfigTypeVO configTypeVo = new ConfigTypeVO(configType.getConfigTypeId(), configType.getConfigTypeName(), config.getStatus());
			// configVo.setConfigType(configTypeVo);
            return configVo;
        }).collect(Collectors.toList());
	}

	@Override
	public List<ConfigVO> getConfigParam(Long configId) {

		List<Config> configList =  configRepository.fetchConfigs(configId);

		return configList.stream().map(config -> {
			ConfigVO configVo = new ConfigVO(config.getConfigId(), config.getConfigVal(),config.getConfigValDesc(), config.getStatus());
			// ConfigType configType = config.getConfigType();
			// ConfigTypeVO configTypeVo = new ConfigTypeVO(configType.getConfigTypeId(), configType.getConfigTypeName(), config.getStatus());
			// configVo.setConfigType(configTypeVo);
            return configVo;
        }).collect(Collectors.toList());
	}

	@Override
	public List<ConfigVO> getSubModules(Long moduleId) {
		List<ConfigType> configList =  configTypeRepository.fetchSubConfigTypes(moduleId);
		
		return configList.stream().map(config -> {
			ConfigVO configVo = new ConfigVO(config.getConfigTypeId(), config.getConfigTypeName(), config.getStatus());
			// ConfigType configType = config.getConfigType();
			// ConfigTypeVO configTypeVo = new ConfigTypeVO(configType.getConfigTypeId(), configType.getConfigTypeName(), config.getStatus());
			// configVo.setConfigType(configTypeVo);
            return configVo;
        }).collect(Collectors.toList());
	}
	
	@Override
    public List<ConfigVO> getSubModulesList(Long moduleId) {
        return configTypeRepository.fetchSubModules(moduleId);
    }
	@Override
    public List<ConfigVO> getSubSubModulesList(Long moduleId) {
        return configTypeRepository.fetchSubSubModules(moduleId);
    }
	
	@Override
    public List<ConfigVO> getMobileSubModulesList(Long moduleId) {
        return configTypeRepository.fetchSubModules(moduleId);
    }
	@Override
    public List<ConfigVO> getMobileSubSubModulesList(Long moduleId) {
        return configTypeRepository.fetchSubSubModules(moduleId);
    }

	@Override
	public void configStatusUpdation(Long configId,Boolean status) {
		
		configRepository.statusUpdationById(configId, status);
	}
	
}


	
	
	


