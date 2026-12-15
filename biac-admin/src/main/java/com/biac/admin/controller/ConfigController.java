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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biac.admin.entity.Config;
import com.biac.admin.entity.ConfigType;
import com.biac.admin.model.ConfigVO;
import com.biac.admin.model.ServiceResponse;
import com.biac.admin.service.ConfigService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/admin")
public class ConfigController {

	@Autowired
	private ConfigService service;

	@PostMapping("/config")
	public Config save(@RequestBody Config config) {
		return service.saveConfig(config);
	}

	@GetMapping("/config")
	public List<Config> getAllConfigParams() {
		return service.getAllConfigParams();

	}
	
	@DeleteMapping("/config/{configId}")
	public ServiceResponse deleteConfigParam(@PathVariable(name = "configId")Long configId) {
		service.deleteConfig(configId);
		return new ServiceResponse("success", "Config param deleted successfully");
	}
	
	@GetMapping("/config/{configTypeName}")
	public List<ConfigVO> getAllConfigParams(@PathVariable(name = "configTypeName")String configTypeName) {
		return service.getConfigParams(configTypeName);
	}
	
	
	@GetMapping("/config/configId/{configId}")
	public List<ConfigVO> getConfigParameter(@PathVariable(name = "configId")Long configId) {
		return service.getConfigParam(configId);
	}
	
	@GetMapping("/configType/modules")
	public List<ConfigVO> getModules() {
		System.out.println("Modules....Fetching....");
		return service.getModules("Module");
		
		
	}
	
	@GetMapping("/configType/submodules/{moduleId}")
	public List<ConfigVO> getSubModules(@PathVariable("moduleId") Long moduleId) {
		System.out.println("SubModules....Fetching....");
		return service.getSubModules(moduleId);
	}
	
	@GetMapping("/configType")
	public List<ConfigType> getAllConfigTypes() {
		return service.getAllConfigTypes();

	}
	
	@GetMapping("/configType/{configTypeId}")
	public ConfigType getConfigType(@PathVariable(name = "configTypeId")Long configTypeId) {
		return  service.getConfigType(configTypeId);
	}
	
	
	@GetMapping("/configStatusUpdation")
	public ServiceResponse configStatusUpdation(@RequestParam Long configId,@RequestParam Boolean status) {
		service.configStatusUpdation(configId, status);
		return new ServiceResponse("success", "Asset type status updation successfully");
	}
	
}
