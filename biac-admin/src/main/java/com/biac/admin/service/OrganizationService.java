package com.biac.admin.service;

import java.util.Date;
import java.util.List;

import com.biac.admin.entity.Organization;

public interface OrganizationService {

	Organization addOrganization(Organization organization);

	List<Organization> getOrganizations();

	Organization getOrganization(Long orgId);

	List<Organization> searchOrganizations(Date fromDate, Date toDate);

	List<Organization> getParentOrganizations();

	List<Organization> getOrganizationUnits(Long orgId);

	void statusOrganizationUpdation(Long orgId,Boolean orgStatus);
	
	List<Organization> getUnits();
}
