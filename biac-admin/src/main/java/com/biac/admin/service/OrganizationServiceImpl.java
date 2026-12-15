package com.biac.admin.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.biac.admin.entity.Organization;
import com.biac.admin.repository.OrganizationRepository;

@Service
public class OrganizationServiceImpl implements OrganizationService {
	
	@PersistenceContext
    private EntityManager em;
	
	
	@Autowired
	private OrganizationRepository orgRepository;
	
	@Override
	@Transactional
	public Organization addOrganization(Organization organization) {
		organization.setOrgStatus(true);
		return orgRepository.save(organization);
		
	}

	@Override
	public List<Organization> getOrganizations() {

		return orgRepository.findAll();
		
	}
	
	
	@Override
	public Organization getOrganization(Long orgId) {

		return orgRepository.getOne(orgId);
	}

	@Override
	public List<Organization> searchOrganizations(Date fromDate, Date toDate) {
		
		return orgRepository.findAll(new Specification<Organization>() {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            public Predicate toPredicate(Root<Organization> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();
                
                if(toDate == null && fromDate != null) {
                	predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.<Date>get("createdDate"), fromDate));
                } else if(fromDate!= null && toDate!= null){
                    predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdDate"),toDate));
                } else if(fromDate!= null && toDate!= null){
                    predicates.add(criteriaBuilder.between(root.get("createdDate"),fromDate,toDate));
                }
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            }
        });
	}

	@Override
	public List<Organization> getParentOrganizations() {
		return orgRepository.findAllParentOrganizations();
	}

	@Override
	public List<Organization> getOrganizationUnits(Long orgId) {
		return orgRepository.findAllByParent(orgId);
	}

	@Override
	public void statusOrganizationUpdation(Long orgId, Boolean orgStatus) {
		orgRepository.statusOrganizationUpdationById(orgId, orgStatus);
		
	}

	@Override
	public List<Organization> getUnits() {
		 List<Organization>  results = this.em.createNativeQuery("SELECT  organization_id as UnitId, organization_name as UnitName from organization_tbl" ,"Unitsmapping").getResultList();
		return results;
	}
	
	

}
