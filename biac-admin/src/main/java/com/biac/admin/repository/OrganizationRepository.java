package com.biac.admin.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.biac.admin.entity.Organization;

public interface OrganizationRepository extends JpaRepository<Organization, Long>{

	List<Organization> findAll(Specification<Organization> specification);

	@Query("from Organization org where org.isParentOrg=1")
	List<Organization> findAllParentOrganizations();

	@Query("from Organization org where org.parentOrgId=?1")
	List<Organization> findAllByParent(Long parentOrgId);
	
	
	@Modifying
	 @Transactional
	@Query("update Organization org set org.orgStatus=:orgStatus where org.orgId=:orgId")
	void statusOrganizationUpdationById(@Param("orgId") Long orgId,@Param("orgStatus") Boolean  orgStatus);

}
