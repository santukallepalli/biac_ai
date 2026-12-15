package com.biac.admin.repository;

import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.admin.entity.Config;

public interface ConfigRepository extends JpaRepository<Config, Long>{
	
	@Query("from Config config where config.configId=?1")
	Optional<Config> findById(Long id);

	@Query("SELECT new com.biac.admin.entity.Config (c.configId,c.configVal, c.status,c.configType,c.configValDesc) "
			+ "FROM Config c INNER JOIN c.configType ct where ct.configTypeName = ?1 and ct.status = '1'")
	List<Config> fetchConfigs(String configTypeName);
	
	
	@Query("SELECT new com.biac.admin.entity.Config (c.configId,c.configVal, c.status,c.configType,c.configValDesc) "
			+ "FROM Config c RIGHT JOIN c.configType ct  where c.isParentModuleID = ?1 and ct.status = '1'")
	List<Config> fetchConfigs(Long configTypeId);
	
	 @Modifying
	 @Transactional
	@Query("update Config config set config.status=:status where config.configId=:configId")
	void statusUpdationById(@Param("configId") Long configId,@Param("status") Boolean status);

}
