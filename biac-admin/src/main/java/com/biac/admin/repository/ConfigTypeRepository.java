package com.biac.admin.repository;

import java.math.BigInteger;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.admin.entity.ConfigType;
import com.biac.admin.model.ConfigVO;

public interface ConfigTypeRepository extends JpaRepository<ConfigType, BigInteger>{
	
	@Query("from ConfigType configType where configType.configTypeId=?1")
	ConfigType findById(Long id);
	
	@Query(name= "getModules", nativeQuery=true )
	List<ConfigType> fetchSubConfigTypes(@Param("configType") String configType);

	
	@Query(name= "getSubModules", nativeQuery=true)
	List<ConfigType> fetchSubConfigTypes(@Param("configTypeId") Long configTypeId);
	
	

	@Query(name= "getSubModulesList", nativeQuery=true)
	List<ConfigVO> fetchSubModules(@Param("configTypeId") Long configTypeId);
	
	@Query(name= "getSubSubModulesList", nativeQuery=true)
	List<ConfigVO> fetchSubSubModules(@Param("configTypeId") Long configTypeId);
	
	
	@Query(name= "getMobileModules", nativeQuery=true )
	List<ConfigType> fetchMobileSubConfigTypes(@Param("configType") String configType);

	
	@Query(name= "getMobileSubModules", nativeQuery=true)
	List<ConfigType> fetchMobileSubConfigTypes(@Param("configTypeId") Long configTypeId);
	
	@Query(name= "getMobileSubModulesList", nativeQuery=true)
	List<ConfigVO> fetchMobileSubModules(@Param("configTypeId") Long configTypeId);
	
	@Query(name= "getMobileSubSubModulesList", nativeQuery=true)
	List<ConfigVO> fetchMobileSubSubModules(@Param("configTypeId") Long configTypeId);
	
}
