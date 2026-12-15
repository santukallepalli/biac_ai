package com.biac.vehicle.fleet.service;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.ContractAgency;
import com.biac.vehicle.fleet.entity.ContractAgencyStaff;
import com.biac.vehicle.fleet.model.ContractRequest;
import com.biac.vehicle.fleet.model.MContractDrivers;
import com.biac.vehicle.fleet.model.MContractRequest;
import com.biac.vehicle.fleet.model.MValidatieIdProof;
import com.biac.vehicle.fleet.model.VendorDropDown;
import com.biac.vehicle.fleet.repository.ContractAgencyRepository;
import com.biac.vehicle.fleet.repository.ContractAgencyStaffRepository;

@Service
public class ContractAgencyServiceImpl implements ContractAgencyService {

	
	@PersistenceContext
    private EntityManager em;
	
	
	@Autowired
	private ContractAgencyRepository contractAgencyRepository;
	
	@Autowired
	private ContractAgencyStaffRepository contractAgencyStaffRepository; 
	
//	@Override
//	public ContractAgency saveContractAgency(MContractRequest request) {
//		
//		ContractAgency agency = request.getContractAgency();
//		
//		ContractAgencyStaff staff = request.getContractAgencyStaff();
//		staff.setContractAgency(agency);
//		
//		ContractAgencyStaff agencyStaff = contractAgencyStaffRepository.save(staff);
//		
//		
//		return agencyStaff.getContractAgency();
//	}

	
	
	
	@Override
	public ContractAgency saveContractAgency(ContractAgency contractAgency) {
	//	contractAgency.setStatus("REGISTERED");
		return contractAgencyRepository.save(contractAgency);
	}

	@Override
	public List<ContractAgency> getallContractAgency() {
		
		return contractAgencyRepository.findAll();
	}

	@Override
	public ContractAgency getContract(int contractorId) {

		return contractAgencyRepository.findById(contractorId).orElse(null);
	}

	@Override
	public ContractAgency editContract(ContractAgency contractAgency) {
		
		return contractAgencyRepository.save(contractAgency);
	}

	@Override
	public List<ContractRequest> getAllDetails() {
		
		List<ContractAgency> agency = contractAgencyRepository.findAll();
		List<ContractRequest> request = new ArrayList<ContractRequest>();
		
		for (ContractAgency contractAgency : agency) {
			ContractRequest req = new ContractRequest();
			req.setContactNo(contractAgency.getContactNo());
			req.setContractLicenseExpiryDate(contractAgency.getContractLicenseExpiryDate());
			req.setContractLicenseNo(contractAgency.getContractLicenseNo());
			req.setContractorId(contractAgency.getContractorId());
			req.setFirmName(contractAgency.getFirmName());
		
			req.setNameOfOwner(contractAgency.getNameOfOwner());
		//	req.setNoOfWorkers(contractAgency.getNoOfWorkers());
			req.setShiftTimings(contractAgency.getShiftTimings());
			req.setWhetherFirmIs(contractAgency.getWhetherFirmIs());
			req.setShortName(contractAgency.getShortName());
			req.setVendorTypeMasterId(contractAgency.getVendorTypeMasterId());
			
			
			request.add(req);
			
		}

		return request;
	}

	
	@Override
	public void updateStatus(int contractorId, String status) {
		contractAgencyRepository.statusUpdationById(contractorId, status);
		
	}

	@Override
	public void updateStatusAndRemakrs(int contractorId, String status, String rejectedRemarks) {
		contractAgencyRepository.statusAndRemarksById(contractorId, status, rejectedRemarks);
		
	}

	@Override
	public void updateSubmission(int contractorId, String submission) {
		contractAgencyRepository.updateSubmission(contractorId, submission);
		
	}

	@Override
	public void updateRemarks(int contractorId, String status, String remarks) {
		
		contractAgencyRepository.statusRemarksById(contractorId, status, remarks);
	}

	@Override
	public List<ContractAgency> getListByStatus(String status) {

				return contractAgencyRepository.getAllDetailsByStatus(status);
	}

	@Override
	public List<ContractAgency> getListBySubmission(String submission) {
		
		return contractAgencyRepository.getAllDetailsBySubmission(submission);
	}

	@Override
	public List<ContractAgency> getListByUnitID(Integer unitID) {
	
		return contractAgencyRepository.getByUnitId(unitID);
	}
	
	
	
	@Override
	public List<MContractDrivers> getContractDrivers(int unitID,int RoleID) {
		
		 if(RoleID==174)
			{
			 List<MContractDrivers>  results = this.em.createNativeQuery("select distinct vt.vehiclereg_id as VehicleRegId, (select vehicle_type from vehicle_type_master_tbl where vehicle_type_id=vt.vehicle_type ) as TypeOfVehicle,''\r\n" + 
						"				as RegValidityUpto,vt.vehicle_reg_no as VehicleRegNo,(select org_code from organization_tbl where organization_id=vt.unit_id ) as UnitName, vf.fitness_validity as\r\n" + 
						"				 VehicleFitnessValidity ,vt.manufacture_date,vi.insurance_valid_upto as\r\n" + 
						"				 InsuranceValidity,vp.pollution_validity as PollutionValidity,vr.roadtax_validity as\r\n" + 
						"				 RoadTaxValidity,vpe.permit_validity as VehiclePermitValidity , vt.is_active as Status, \r\n" + 
						"				 vt.description as Remarks,(select short_name from contract_agency_tbl where contractor_id=vt. vendor_id) as VendorName  from vehiclereg_tbl vt left join vehicle_fitness_tbl vf \r\n" + 
						"				 on vf.vehiclereg_id= vt.vehiclereg_id left join vehicle_insurance_tbl vi on\r\n" + 
						"				 vi.vehiclereg_id = vf.vehiclereg_id left join vehicle_pollution_tbl vp on\r\n" + 
						"				 vp.vehiclereg_id= vi.vehiclereg_id left join vehicle_roadtax_tbl vr on\r\n" + 
						"				 vr.vehiclereg_id=vp.vehiclereg_id left join vehicle_permit_tbl vpe on\r\n" + 
						"				 vpe.vehiclereg_id=vr.vehiclereg_id" , "MContractDriversmapping").getResultList();
								
				
				
				return results;
			}
		
		 else
		 {
		
		List<MContractDrivers>  results = this.em.createNativeQuery("select distinct vt.vehiclereg_id as VehicleRegId, (select vehicle_type from vehicle_type_master_tbl where vehicle_type_id=vt.vehicle_type ) as TypeOfVehicle,''\r\n" + 
				"				as RegValidityUpto,vt.vehicle_reg_no as VehicleRegNo,(select org_code from organization_tbl where organization_id=vt.unit_id ) as UnitName,vf.fitness_validity as\r\n" + 
				"				 VehicleFitnessValidity ,vt.manufacture_date,vi.insurance_valid_upto as\r\n" + 
				"				 InsuranceValidity,vp.pollution_validity as PollutionValidity,vr.roadtax_validity as\r\n" + 
				"				 RoadTaxValidity,vpe.permit_validity as VehiclePermitValidity , vt.is_active as Status, \r\n" + 
				"				 vt.description as Remarks,(select short_name from contract_agency_tbl where contractor_id=vt. vendor_id) as VendorName  from vehiclereg_tbl vt left join vehicle_fitness_tbl vf \r\n" + 
				"				 on vf.vehiclereg_id= vt.vehiclereg_id left join vehicle_insurance_tbl vi on\r\n" + 
				"				 vi.vehiclereg_id = vf.vehiclereg_id left join vehicle_pollution_tbl vp on\r\n" + 
				"				 vp.vehiclereg_id= vi.vehiclereg_id left join vehicle_roadtax_tbl vr on\r\n" + 
				"				 vr.vehiclereg_id=vp.vehiclereg_id left join vehicle_permit_tbl vpe on\r\n" + 
				"				 vpe.vehiclereg_id=vr.vehiclereg_id  where vt.unit_id= '"+unitID+"'", "MContractDriversmapping").getResultList();
						
		
		
		return results;
		 }
	}

	@Override
	public void updatesecuritySubmission(int contractorId, String securitySubmission) {
		contractAgencyRepository.securitySubmissionUpdateById(contractorId, securitySubmission);
		
	}

	@Override
	public void updateclearanceSubmission(int contractorId, String clearanceSubmission) {
		contractAgencyRepository.clearanceSubmissionUpdateById(contractorId, clearanceSubmission);
		
	}

	@Override
	public void updatehodAdminApprovalSubmission(int contractorId, String hodAdminApprovalSubmission) {
		contractAgencyRepository.hodAdminApprovalSubmissionUpdateById(contractorId, hodAdminApprovalSubmission);
		
		
	}

	@Override
	public List<ContractAgency> getListBysecuritySubmission(String securitySubmission) {
		
		return contractAgencyRepository.getAllDetailsBysecuritySubmission(securitySubmission);
	}

	@Override
	public List<ContractAgency> getListByclearanceSubmission(String clearanceSubmission) {
		
		return contractAgencyRepository.getAllDetailsByclearanceSubmission(clearanceSubmission);
	}

	@Override
	public List<ContractAgency> getListByhodAdminApprovalSubmission(String hodAdminApprovalSubmission) {
		
		return contractAgencyRepository.getAllDetailsByhodAdminApprovalSubmission(hodAdminApprovalSubmission);
	}

	
	@Override
	public List<VendorDropDown> vendorDropDownDetails() {
		
		List<VendorDropDown>  results = this.em.createNativeQuery("Select contractor_id as VendorID,firmname as VendorName from contract_agency_tbl where nature_of_contractwork= 'BUS TRANSPORT'", "VendorDropDownmapping").getResultList();
						
		return results;
	}
	
	
	@Override
	public Object GetValidateIDProof(String idnumber) {
		
		Object  results = this.em.createNativeQuery("select (select count(*) as Worker from contractor_worker_tbl where id_proofno="+idnumber+") as Worker,(select count(*) as Supervisior from contractor_supervisory_tbl where id_proofno="+idnumber+") as Supervisior ,(select count(*) as Driver from contractor_driver_tbl where id_proofno="+idnumber+") as Driver", "ValidateIdProof").getSingleResult();
		return results;
		//return contractAgencyRepository.GetValidateIDProof(idnumber);
	}
	
	


}
