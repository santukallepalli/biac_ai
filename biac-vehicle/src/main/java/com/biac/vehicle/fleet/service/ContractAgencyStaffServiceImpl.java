package com.biac.vehicle.fleet.service;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.ContractAgencyStaff;
import com.biac.vehicle.fleet.model.MContractStaff;
import com.biac.vehicle.fleet.repository.ContractAgencyStaffRepository;

@Service
public class ContractAgencyStaffServiceImpl implements ContractAgencyStaffService {

	@Autowired
	private ContractAgencyStaffRepository  contractRepos;
	
	@PersistenceContext
    private EntityManager em;
	
	
	@Override
	public ContractAgencyStaff saveContractAgencyStaff(ContractAgencyStaff contractAgencyStaff) {
		
		return contractRepos.save(contractAgencyStaff);
	}
	
	
	@Override
	public List<ContractAgencyStaff> getallContractAgencyStaff() {

		return contractRepos.findAll();
	}

	
	
	
	
	@Override
	public List<MContractStaff> getContractById(int contractorId, int unitID) {
		
		List<MContractStaff>  results = this.em.createNativeQuery("SELECT no_of_contractdrivers as noOfContractDrivers,no_of_contractvehicles as noOfContractVehicles,\r\n" + 
				"no_of_supervisingstaff as noOfSupervisingStaff,\r\n" + 
				"no_of_temporarypasses_obtainedfrom_unit as noOfTemporaryPassesObtainedFromUnit,\r\n" + 
				"no_of_workers as noOfWorkers,remarks as remarks,contractor_id as contractorId,\r\n" + 
				"unit_id as unitID,contract_agencystaff_id as contractAgencyStaffId,shift_timings as shiftTimings\r\n" + 
				" FROM biac.contract_agency_staff_tbl where contractor_id = '" + contractorId + "' and unit_id ='" + unitID + "'" , "MContractStaffmapping").getResultList();
		 
 		
		return results;
		
		
	}






	

}
