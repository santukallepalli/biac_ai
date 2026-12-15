package com.biac.vehicle.fleet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.biac.vehicle.fleet.entity.ContractAgencyStaff;

public interface ContractAgencyStaffRepository extends JpaRepository<ContractAgencyStaff, Integer>{

	
	
//	@Query("select u from ContractAgencyStaff u where u.contractor_id=:contractorId and u.unitID=:unitID")
//	List<MContractStaff> getByContractorAndUnitId(@Param("contractorId") int contractorId,@Param("unitID")int unitID);

	
	
}
