package com.biac.vehicle.fleet.service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.PassGeneration;
import com.biac.vehicle.fleet.entity.PassGenerationSchedule;
import com.biac.vehicle.fleet.model.MPassEntryDt;
import com.biac.vehicle.fleet.model.PassRequest;
import com.biac.vehicle.fleet.model.PassRequestBarCode;
import com.biac.vehicle.fleet.model.PassTabRequest;
import com.biac.vehicle.fleet.repository.PassGenerationRepository;
import com.biac.vehicle.fleet.repository.PassGenerationScheduleRepository;

@Service
public class PassGenerationServiceImpl implements PassGenerationService {

	
	@PersistenceContext
    private EntityManager em;
	
	@Autowired
	private PassGenerationRepository passGenerationRepository; 
	
	@Autowired
	private PassGenerationScheduleRepository passSRepos;
	
	
	@Override
	public PassGeneration savePass(PassGeneration passGeneration) {
		passGeneration.setGatePassStatus("REGISTERED");
		
		return passGenerationRepository.save(passGeneration);
	}

	@Override
	public List<PassGeneration> getAllPassGeneration() {
		
		return passGenerationRepository.findAll();
	}

	@Override
	public PassGeneration getById(int passGenerationId) {
		
		return passGenerationRepository.findById(passGenerationId).orElse(null);
	}

	@Override
	public List<PassGeneration> getByBarCodeIdAndValidFromDate(String barCodeId, Date passValidFromDate) {
		
		return passGenerationRepository.getAllDetailsByBarCodeAndDate(barCodeId, passValidFromDate);
	}

	@Override
	public List<PassRequest> getByPassFor(String passFor) {
		
		if(passFor == "1") {
			return passGenerationRepository.getAllByContractorWorker(passFor);
		}
		
		else if (passFor == "2") {
			return passGenerationRepository.getAllByContractorSupervisory(passFor);
		}
		
	return	passGenerationRepository.getAllByContractorWorker(passFor);
	}

	@Override
	public List<PassGeneration> getBySubmissionAndPassFor(String passFor, String submission,int unitID,int vendorId) {
		
		return passGenerationRepository.getBySubmissionAndPassFor(passFor, submission, unitID, vendorId);
	}

	@Override
	public List<PassGeneration> getByApprovedStatusAndPassFor(String passFor, String approvedStatus,int unitID,int vendorId) {
		
		return passGenerationRepository.getByApprovedStatusAndPassFor(passFor, approvedStatus, unitID, vendorId);
	}

	@Override
	public List<PassGeneration> getPassFor(String passFor,int unitID,int vendorId) {
		
		return passGenerationRepository.getForPassFor(passFor, unitID, vendorId);
	}

	@Override
	public List<PassTabRequest> getByTabPassFor(String passFor) {
		
		//System.out.println(passFor);
		if(passFor.equals("1")) {
			//System.out.println("1");
			 List<PassTabRequest>  results = this.em.createNativeQuery("select d.name_of_worker as Name, p.pass_id as passId,p.gatepass_status as gatePassStatus,p.pass_generation_id as passGenerationId, p.passvalid_todate as passValidity,a.firmname as VendorName,p.unit_id as unitID,d.status,o.org_code as UnitName from pass_generation_tbl p INNER JOIN contractor_worker_tbl d on p.pass_id = d.contractor_worker_id INNER JOIN contract_agency_tbl a on p.vendor_id = a.contractor_id inner join organization_tbl o  on o.organization_id=p.unit_id where p.passFor = 1 ", "PassTabRequestmapping").getResultList();
					return results;
		}
			
	
		else if (passFor.equals("3")) {
			//System.out.println("3");
			 List<PassTabRequest>  result = this.em.createNativeQuery("select d.driver_name as Name, p.pass_id as passId,p.gatepass_status as gatePassStatus\r\n" + 
			 		",p.pass_generation_id as passGenerationId, p.passvalid_todate as passValidity,\r\n" + 
			 		"a.firmname as VendorName,p.unit_id as unitID,d.status,o.org_code as UnitName from pass_generation_tbl p \r\n" + 
			 		"INNER JOIN contractor_driver_tbl d on p.pass_id = d.contractor_driver_id INNER JOIN contract_agency_tbl\r\n" + 
			 		" a on p.vendor_id = a.contractor_id inner join organization_tbl o  on o.organization_id=p.unit_id \r\n" + 
			 		" where p.passFor = 3\r\n" + 
			 		""
						 		, "PassTabRequestmapping").getResultList();
						return result;
		}
		else if (passFor.equals("2")) {
		
			//System.out.println("2");
		 List<PassTabRequest>  resultss = this.em.createNativeQuery("select s.name_of_supervisor as Name, p.pass_id as passId,p.gatepass_status as gatePassStatus\r\n" + 
		 		",p.pass_generation_id as passGenerationId, p.passvalid_todate as passValidity,\r\n" + 
		 		"a.firmname as VendorName,p.unit_id as unitID,s.status,o.org_code as UnitName from pass_generation_tbl p \r\n" + 
		 		"INNER JOIN contractor_supervisory_tbl s on p.pass_id = s.contractor_supervisory_id INNER JOIN contract_agency_tbl\r\n" + 
		 		" a on p.vendor_id = a.contractor_id inner join organization_tbl o  on o.organization_id=p.unit_id \r\n" + 
		 		" where p.passFor = 2\r\n" + 
		 		""
						 		, "PassTabRequestmapping").getResultList();
						return resultss;
		}
		
		else {
			
			//System.out.println("4");
			 List<PassTabRequest>  resultss = this.em.createNativeQuery("select d.vehicle_reg_no as Name, p.pass_id as passId,p.gatepass_status as gatePassStatus,\r\n" + 
			 		"p.pass_generation_id as passGenerationId, p.passvalid_todate as passValidity,a.firmname as VendorName,\r\n" + 
			 		"p.unit_id as unitID,d.is_active as status,o.org_code as UnitName from pass_generation_tbl p INNER JOIN \r\n" + 
			 		"vehiclereg_tbl d on p.pass_id = d.vehiclereg_id INNER JOIN contract_agency_tbl a on \r\n" + 
			 		"p.vendor_id = a.contractor_id inner join organization_tbl o  on o.organization_id=p.unit_id where \r\n" + 
			 		"p.passFor = 4\r\n" + 
			 		
				 		""
								 		, "PassTabRequestmapping").getResultList();
								return resultss;
			
		}
}

	@Override
	public List<PassGeneration> getPassGenerationPassFor(String passFor, int vendorId) {
		
		return passGenerationRepository.getPassGenerationByPassFor(passFor, vendorId);
	}

	@Override
	public List<PassRequestBarCode> getByBarcodeId(String passFor, String barCodeId) {
		
	  List<PassGeneration> PassgenData=passGenerationRepository.getAllDetailsByBarCode(barCodeId);
	   
	   PassGeneration PassgenDatadt = PassgenData.get(0);
		String  PassForId= PassgenDatadt.getPassFor();
		if(PassForId.equals("1")) {
			 List<PassRequestBarCode>  result = this.em.createNativeQuery("select d.name_of_worker as Name,d.photo, p.pass_id as passId,p.gatepass_status as gatePassStatus\r\n" + 
			 		",p.pass_generation_id as passGenerationId, p.passvalid_todate as passValidity,p.passvalid_fromdate\r\n" + 
			 		"as passValidFromDate,p.passvalid_todate as passValidToDate,a.firmname as VendorName,p.unit_id as\r\n" + 
			 		" unitID,d.status,d.contact_no as contactNo,d.id_proofno as iDProofNo,d.vehicle_no as vehicleNo,\r\n" + 
			 		" d.village as village,  o.org_code as UnitName, ps.checkin_time as checkInTime,ps.checkout_time \r\n" + 
			 		" as checkOutTime, p.passFor as PassFor from pass_generation_tbl p \r\n" + 
			 		"INNER JOIN contractor_worker_tbl d on p.pass_id = d.contractor_worker_id INNER JOIN contract_agency_tbl\r\n" + 
			 		" a on p.vendor_id = a.contractor_id inner join organization_tbl o  on o.organization_id=p.unit_id \r\n" + 
			 		" left join pass_generation_schedule_tbl ps on ps.pass_generation_id=p.pass_generation_id\r\n" + 
			 		" where p.passFor = 1 and p.barcode_id = '"+barCodeId+"' and d.status='Active' and CURDATE() between passvalid_fromdate and passvalid_todate "
						 		, "PassRequestBarCodemapping").getResultList();
						return result;
		}
		
		else if (PassForId.equals("3")) {
			 List<PassRequestBarCode>  results = this.em.createNativeQuery("select d.driver_name as Name,d.photo, p.pass_id as passId,p.gatepass_status as gatePassStatus\r\n" + 
			 		",p.pass_generation_id as passGenerationId, p.passvalid_todate as passValidity,p.passvalid_fromdate\r\n" + 
			 		"as passValidFromDate,p.passvalid_todate as passValidToDate,a.firmname as VendorName,p.unit_id as\r\n" + 
			 		" unitID,d.status,d.contact_no as contactNo,d.id_proofno as iDProofNo,d.vehicle_no as vehicleNo,\r\n" + 
			 		" d.village as village,  o.org_code as UnitName, ps.checkin_time as checkInTime,ps.checkout_time \r\n" + 
			 		" as checkOutTime ,p.passFor as PassFor from pass_generation_tbl p \r\n" + 
			 		"INNER JOIN contractor_driver_tbl d on p.pass_id = d.contractor_driver_id INNER JOIN contract_agency_tbl\r\n" + 
			 		" a on p.vendor_id = a.contractor_id inner join organization_tbl o  on o.organization_id=p.unit_id \r\n" + 
			 		" left join pass_generation_schedule_tbl ps on ps.pass_generation_id=p.pass_generation_id\r\n" + 
			 		" where p.passFor = 3 and p.barcode_id = '"+barCodeId+"' and d.status='Active' and CURDATE() between passvalid_fromdate and passvalid_todate"
							 		, "PassRequestBarCodemapping").getResultList();
							return results;
		}
		else if(PassForId.equals("2"))
		{
		 List<PassRequestBarCode>  resultss = this.em.createNativeQuery("select d.name_of_supervisor as Name,d.photo, p.pass_id as passId,p.gatepass_status as gatePassStatus\r\n" + 
		 		",p.pass_generation_id as passGenerationId, p.passvalid_todate as passValidity,p.passvalid_fromdate\r\n" + 
		 		"as passValidFromDate,p.passvalid_todate as passValidToDate,a.firmname as VendorName,p.unit_id as\r\n" + 
		 		" unitID,d.status,d.contact_no as contactNo,d.id_proofno as iDProofNo,d.personal_vehiclereg_no as vehicleNo,\r\n" + 
		 		" d.village as village,  o.org_code as UnitName, ps.checkin_time as checkInTime,ps.checkout_time \r\n" + 
		 		" as checkOutTime, p.passFor as PassFor from pass_generation_tbl p \r\n" + 
		 		"INNER JOIN contractor_supervisory_tbl d on p.pass_id = d.contractor_supervisory_id INNER JOIN contract_agency_tbl\r\n" + 
		 		" a on p.vendor_id = a.contractor_id inner join organization_tbl o  on o.organization_id=p.unit_id \r\n" + 
		 		" left join pass_generation_schedule_tbl ps on ps.pass_generation_id=p.pass_generation_id\r\n" + 
		 		" where p.passFor = 2 and p.barcode_id = '"+barCodeId+"' and d.status='Active' and CURDATE() between passvalid_fromdate and passvalid_todate "
							 		, "PassRequestBarCodemapping").getResultList();
							return resultss;
		}
		
		else {
			 List<PassRequestBarCode>  resultss = this.em.createNativeQuery("select d.driver_name as Name,e.document_upload as photo, p.pass_id as passId,p.gatepass_status as gatePassStatus\r\n" + 
			 		",p.pass_generation_id as passGenerationId, p.passvalid_todate as passValidity,p.passvalid_fromdate \r\n" + 
			 		"as passValidFromDate,p.passvalid_todate as passValidToDate,a.firmname as VendorName,p.unit_id as\r\n" + 
			 		"unitID,e.is_active as status,d.driver_phone_no as contactNo,d.driver_identity_no as iDProofNo,e.vehicle_reg_no as vehicleNo,\r\n" + 
			 		"e.description as village,  o.org_code as UnitName, ps.checkin_time as checkInTime,ps.checkout_time \r\n" + 
			 		"as checkOutTime ,p.passFor as PassFor from pass_generation_tbl p\r\n" + 
			 		"INNER JOIN vehicle_others_tbl d on p.pass_id = d.vehicle_others_id INNER JOIN vehiclereg_tbl e on d.registration_id =\r\n" + 
			 		"e.vehiclereg_id INNER JOIN contract_agency_tbl \r\n" + 
			 		"a on p.vendor_id = a.contractor_id inner join organization_tbl o  on o.organization_id=p.unit_id \r\n" + 
			 		"left join pass_generation_schedule_tbl ps on ps.pass_generation_id=p.pass_generation_id\r\n" + 
			 		"where p.passFor = 4 and p.barcode_id = '"+barCodeId+"' and e.is_active=1 and CURDATE() between passvalid_fromdate and passvalid_todate "
									 		, "PassRequestBarCodemapping").getResultList();
									return resultss;
		}
	}
	
	

	@Override
	public List<PassRequestBarCode> getByBarcodeIdUnit(String passFor, String barCodeId, int UnitID) {
		
	  List<PassGeneration> PassgenData=passGenerationRepository.getAllDetailsByBarCode(barCodeId);
	   
	   PassGeneration PassgenDatadt = PassgenData.get(0);
		String  PassForId= PassgenDatadt.getPassFor();
		if(PassForId.equals("1")) {
			 List<PassRequestBarCode>  result = this.em.createNativeQuery("select d.name_of_worker as Name,d.photo, p.pass_id as passId,p.gatepass_status as gatePassStatus\r\n" + 
			 		",p.pass_generation_id as passGenerationId, p.passvalid_todate as passValidity,p.passvalid_fromdate\r\n" + 
			 		"as passValidFromDate,p.passvalid_todate as passValidToDate,a.firmname as VendorName,p.unit_id as\r\n" + 
			 		" unitID,d.status,d.contact_no as contactNo,d.id_proofno as iDProofNo,d.vehicle_no as vehicleNo,\r\n" + 
			 		" d.village as village,  o.org_code as UnitName, ps.checkin_time as checkInTime,ps.checkout_time \r\n" + 
			 		" as checkOutTime, p.passFor as PassFor from pass_generation_tbl p \r\n" + 
			 		"INNER JOIN contractor_worker_tbl d on p.pass_id = d.contractor_worker_id INNER JOIN contract_agency_tbl\r\n" + 
			 		" a on p.vendor_id = a.contractor_id inner join organization_tbl o  on o.organization_id=p.unit_id \r\n" + 
			 		" left join pass_generation_schedule_tbl ps on ps.pass_generation_id=p.pass_generation_id\r\n" + 
			 		" where p.passFor = 1 and p.barcode_id = '"+barCodeId+"' and d.status='Active' and CURDATE() between passvalid_fromdate and passvalid_todate and p.unit_id="+UnitID+ ""
						 		, "PassRequestBarCodemapping").getResultList();
						return result;
		}
		
		else if (PassForId.equals("3")) {
			 List<PassRequestBarCode>  results = this.em.createNativeQuery("select d.driver_name as Name,d.photo, p.pass_id as passId,p.gatepass_status as gatePassStatus\r\n" + 
			 		",p.pass_generation_id as passGenerationId, p.passvalid_todate as passValidity,p.passvalid_fromdate\r\n" + 
			 		"as passValidFromDate,p.passvalid_todate as passValidToDate,a.firmname as VendorName,p.unit_id as\r\n" + 
			 		" unitID,d.status,d.contact_no as contactNo,d.id_proofno as iDProofNo,d.vehicle_no as vehicleNo,\r\n" + 
			 		" d.village as village,  o.org_code as UnitName, ps.checkin_time as checkInTime,ps.checkout_time \r\n" + 
			 		" as checkOutTime ,p.passFor as PassFor from pass_generation_tbl p \r\n" + 
			 		"INNER JOIN contractor_driver_tbl d on p.pass_id = d.contractor_driver_id INNER JOIN contract_agency_tbl\r\n" + 
			 		" a on p.vendor_id = a.contractor_id inner join organization_tbl o  on o.organization_id=p.unit_id \r\n" + 
			 		" left join pass_generation_schedule_tbl ps on ps.pass_generation_id=p.pass_generation_id\r\n" + 
			 		" where p.passFor = 3 and p.barcode_id = '"+barCodeId+"' and d.status='Active' and CURDATE() between passvalid_fromdate and passvalid_todate and p.unit_id="+UnitID+ ""
							 		, "PassRequestBarCodemapping").getResultList();
							return results;
		}
		else if(PassForId.equals("2"))
		{
		 List<PassRequestBarCode>  resultss = this.em.createNativeQuery("select d.name_of_supervisor as Name,d.photo, p.pass_id as passId,p.gatepass_status as gatePassStatus\r\n" + 
		 		",p.pass_generation_id as passGenerationId, p.passvalid_todate as passValidity,p.passvalid_fromdate\r\n" + 
		 		"as passValidFromDate,p.passvalid_todate as passValidToDate,a.firmname as VendorName,p.unit_id as\r\n" + 
		 		" unitID,d.status,d.contact_no as contactNo,d.id_proofno as iDProofNo,d.personal_vehiclereg_no as vehicleNo,\r\n" + 
		 		" d.village as village,  o.org_code as UnitName, ps.checkin_time as checkInTime,ps.checkout_time \r\n" + 
		 		" as checkOutTime, p.passFor as PassFor from pass_generation_tbl p \r\n" + 
		 		"INNER JOIN contractor_supervisory_tbl d on p.pass_id = d.contractor_supervisory_id INNER JOIN contract_agency_tbl\r\n" + 
		 		" a on p.vendor_id = a.contractor_id inner join organization_tbl o  on o.organization_id=p.unit_id \r\n" + 
		 		" left join pass_generation_schedule_tbl ps on ps.pass_generation_id=p.pass_generation_id\r\n" + 
		 		" where p.passFor = 2 and p.barcode_id = '"+barCodeId+"' and d.status='Active' and CURDATE() between passvalid_fromdate and passvalid_todate and p.unit_id="+UnitID+ ""
							 		, "PassRequestBarCodemapping").getResultList();
							return resultss;
		}
		
		else {
			 List<PassRequestBarCode>  resultss = this.em.createNativeQuery("select e.vehicle_reg_no as Name,e.document_upload as photo, p.pass_id as passId,p.gatepass_status as gatePassStatus\r\n" + 
			 		",p.pass_generation_id as passGenerationId, p.passvalid_todate as passValidity,p.passvalid_fromdate \r\n" + 
			 		"as passValidFromDate,p.passvalid_todate as passValidToDate,a.firmname as VendorName,p.unit_id as\r\n" + 
			 		"unitID,e.is_active as status,d.driver_phone_no as contactNo,d.driver_identity_no as iDProofNo,e.vehicle_reg_no as vehicleNo,\r\n" + 
			 		"e.description as village,  o.org_code as UnitName, ps.checkin_time as checkInTime,ps.checkout_time \r\n" + 
			 		"as checkOutTime ,p.passFor as PassFor from pass_generation_tbl p\r\n" + 
			 		"INNER JOIN vehicle_others_tbl d on p.pass_id = d.vehicle_others_id INNER JOIN vehiclereg_tbl e on d.registration_id =\r\n" + 
			 		"e.vehiclereg_id INNER JOIN contract_agency_tbl \r\n" + 
			 		"a on p.vendor_id = a.contractor_id inner join organization_tbl o  on o.organization_id=p.unit_id \r\n" + 
			 		"left join pass_generation_schedule_tbl ps on ps.pass_generation_id=p.pass_generation_id\r\n" + 
			 		"where p.passFor = 4 and p.barcode_id = '"+barCodeId+"' and e.is_active=1 and CURDATE() between passvalid_fromdate and passvalid_todate and p.unit_id="+UnitID+ ""
									 		, "PassRequestBarCodemapping").getResultList();
									return resultss;
		}
	}
	
	
	@Override
	public void insertAndUpdate(int passGenerationId, String gatePassStatus) {
		
		 passGenerationRepository.updateGatePassStatus(gatePassStatus, passGenerationId);
		 PassGenerationSchedule pass = new PassGenerationSchedule();
		 
		 LocalTime time = LocalTime.now();
		 pass.setCheckInTime(time.toString());
		 pass.setGatePassCheckIn("IN");
		 pass.setPassGenerationId(passGenerationId);
		 passSRepos.save(pass);
	}
	
	@Override
	public void checkOutUpdate(int passGenerationId, String gatePassStatus) {
			 
		 LocalTime time = LocalTime.now();
		 passGenerationRepository.updateGatePassStatus(gatePassStatus, passGenerationId);
		passGenerationRepository.updateCheckOut(gatePassStatus, passGenerationId, time.toString());
	}
	

//	@Override
//	public void checkOutUpdate(int passGenerationId, String gatePassStatus) {
//			 
//		 LocalTime time = LocalTime.now();
//	
//		passGenerationRepository.updateCheckOut(gatePassStatus, passGenerationId, time.toString());
//	}

	@Override
	public List<PassGeneration> getByApprovedStatusAndVendorId(String passFor, String approvedStatus, int vendorId) {
		
		return passGenerationRepository.getByApprovedStatusAndVendorId(passFor, approvedStatus, vendorId);
	}

	@Override
	public List<PassGeneration> getByPassIdAndVendorId(String passFor, int passId, int vendorId) {
		
		return passGenerationRepository.getByPassIdAndVendorId(passFor, passId, vendorId);
	}

	@Override
	public List<PassGeneration> getPassFor(String passFor) {
		
		return passGenerationRepository.getByPassFor(passFor);
	}

	@Override
	public List<PassGeneration> getPassForAndApprovedStatus(String passFor, String approvedStatus) {
		
		return passGenerationRepository.getByPassForApprovedStatus(passFor, approvedStatus);
	}

	@Override
	public List<PassGeneration> getPassForSubmission(String passFor, String submission) {
		
		return passGenerationRepository.getBySubmissionPassFor(passFor, submission);
	}

	@Override
	public List<PassGeneration> getBySubmissionAndPassForVendorId(String passFor, String submission, int vendorId) {
		
		return passGenerationRepository.getBySubmissionAndVendorId(passFor, submission, vendorId);
	}

	@Override
	public List<PassGeneration> getByDetails(String passFor, int vendorId, String gatePassStatus, int unitID) {
		
		return passGenerationRepository.getByIdsAndStatus(passFor, vendorId, gatePassStatus, unitID);
	}

	@Override
	public List<PassGeneration> getByDetailsByDates(String passFor, int vendorId, String gatePassStatus,
			Date passValidFromDate, Date passValidToDate, int unitID) {
		
		List<PassGeneration> pg = passGenerationRepository.getByDetails(passFor, vendorId, gatePassStatus, passValidFromDate, passValidToDate, unitID);
		List<PassGeneration> pgList = new ArrayList<PassGeneration>();
		for (PassGeneration p : pg) {
			pgList.add(p);
		}
		return pgList;
		
	}

	@Override
	public List<PassGeneration> getByDetailsList(String passFor, int vendorId, Date passValidFromDate,
			Date passValidToDate, int unitID) {
		
		List<PassGeneration> pg = passGenerationRepository.getByList(passFor, vendorId, passValidFromDate, passValidToDate, unitID);
		List<PassGeneration> pgList = new ArrayList<PassGeneration>();
		for (PassGeneration p : pg) {
			pgList.add(p);
		}
		return pgList;
		
	}

	@Override
	public List<PassGeneration> getByListPassForUntiApproval(String passFor, int vendorId, int unitID,
			String unitApproval) {
		
		return passGenerationRepository.getByUnitApprovalPassForVendorId(passFor, vendorId, unitID, unitApproval);
	}

	@Override
	public List<PassGeneration> GetRenewValidateDates(String passFor, int vendorId, int PassID,
			int UnitID) {
		
		return passGenerationRepository.GetRenewValidateDates(passFor, vendorId, PassID, UnitID);
	}
	
	
	@Override
	public List<MPassEntryDt> GetPassEntryDt(String passFor, String status ,String fromDate, String toDate, int unitId) {
		if(passFor.equals("1"))
		{
			//System.out.println("1");
			if(unitId==7)
			{
			
			 //List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT  pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId , cd.name_of_worker as Name, date_format(pt.date, '%d-%m-%Y')as date from pass_transaction_tbl pt left join pass_generation_tbl pg on pg.pass_id=pt.pass_id left join contractor_worker_tbl cd on cd.contractor_worker_id=pg.pass_id  where pt.gate_status='"+status+"' and pt.pass_for=1 and pg.passfor=1 and pt.date between '"+fromDate+"' and '"+toDate+"' and '"+fromDate+"' between pg.passvalid_fromdate  and pg.passvalid_todate  group by pt.pass_transaction_id,pg.pass_id , pg.department,pg.passfor,pg.work_location,pt.gate_checkin_and_checkout,pt.gate_status,pg.type_of_pass,pt.unit_id,pg.vendor_id,pg.pass_generation_id ,cd.name_of_worker,pt.date order by pt.gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
			 List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select name_of_worker from contractor_worker_tbl  where contractor_worker_id=pg.pass_id) as Name , pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date from pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl where  pass_id=pt.pass_id LIMIT 1)  where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.gate_status='"+status+"' and pt.pass_for=1  order by pt.gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
							return result;
			}
			else
			{
				//List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT  pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId , cd.name_of_worker as Name,date_format(pt.date, '%d-%m-%Y')as date from pass_transaction_tbl pt left join pass_generation_tbl pg on pg.pass_id=pt.pass_id left join contractor_worker_tbl cd on cd.contractor_worker_id=pg.pass_id  where pt.gate_status='"+status+"' and pt.pass_for=1 and pg.passfor=1 and pt.date between '"+fromDate+"' and '"+toDate+"' and '"+fromDate+"' between pg.passvalid_fromdate  and pg.passvalid_todate and pt.unit_id='"+unitId+"'   group by pt.pass_transaction_id,pg.pass_id , pg.department,pg.passfor,pg.work_location,pt.gate_checkin_and_checkout,pt.gate_status,pg.type_of_pass,pt.unit_id,pg.vendor_id,pg.pass_generation_id ,cd.name_of_worker,pt.date order by pt.gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
				List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select name_of_worker from contractor_worker_tbl  where contractor_worker_id=pg.pass_id) as Name , pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date from pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl where  pass_id=pt.pass_id LIMIT 1)  where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.gate_status='"+status+"' and pt.pass_for=1 and pt.unit_id='"+unitId+"' order by pt.gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
				return result;
			}
		//return passGenerationRepository.GetPassEntryDtWorker(passFor, status, fromDate, toDate);
		}
		else if (passFor.equals("2"))
		{
			//System.out.println("2");
			
			if(unitId==7)
			{
				 List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select name_of_supervisor from contractor_supervisory_tbl  where contractor_supervisory_id=pg.pass_id) as Name , pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date from pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl where  pass_id=pt.pass_id LIMIT 1)  where pt.date between '"+fromDate+"'and '"+toDate+"' and pt.gate_status='"+status+"' and pt.pass_for=2  order by pt.gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
					return result;
			}
			else
			{
				// List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId , cd.name_of_supervisor as Name ,date_format(pt.date, '%d-%m-%Y')as date from pass_transaction_tbl pt left join pass_generation_tbl pg on pg.pass_id=pt.pass_id left join contractor_supervisory_tbl cd on cd.contractor_supervisory_id=pg.pass_id  where pt.gate_status='"+status+"' and pt.pass_for=2 and pg.passfor=2 and pt.date between '"+fromDate+"' and '"+toDate+"' and '"+fromDate+"' between pg.passvalid_fromdate  and pg.passvalid_todate and pt.unit_id='"+unitId+"'  group by pt.pass_transaction_id,pg.pass_id , pg.department,pg.passfor,pg.work_location,pt.gate_checkin_and_checkout,pt.gate_status,pg.type_of_pass,pt.unit_id,pg.vendor_id,pg.pass_generation_id ,cd.name_of_supervisor,pt.date order by pt.gate_checkin_and_checkout desc ", "PassEntryDetails").getResultList();
				
				List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select name_of_supervisor from contractor_supervisory_tbl  where contractor_supervisory_id=pg.pass_id) as Name , pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date from pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl where  pass_id=pt.pass_id LIMIT 1) where pt.date between '"+fromDate+"'and '"+toDate+"' and  pt.gate_status='"+status+"' and pt.pass_for=2 pt.unit_id='"+unitId+"' order by pt.gate_checkin_and_checkout desc ", "PassEntryDetails").getResultList();
					return result;
			}
			
		
			
			
			//return passGenerationRepository.GetPassEntryDtSup(passFor, status, fromDate, toDate);
		}
		else if (passFor.equals("3"))
		{
			//System.out.println("2");
			
			if(unitId==7)
			{
			 List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select driver_name from contractor_driver_tbl  where contractor_driver_id=pg.pass_id) as Name , pt.pass_transaction_id as PassTransactionID,pg.pass_id  \r\n"
			 		+ "				as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass\r\n"
			 		+ "					as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date \r\n"
			 		+ "					 from pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl \r\n"
			 		+ "					 where  pass_id=pt.pass_id and passfor=3 order by pass_generation_id desc LIMIT 1)  where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.gate_status='"+status+"' and pt.pass_for=3 \r\n"
			 		+ "					 order by pt.gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
				return result;
			}
			else
			{
				 //List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select driver_name from contractor_driver_tbl  where contractor_driver_id=pg.pass_id) as Name , pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date from pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl where  pass_id=pt.pass_id LIMIT 1)  where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.gate_status='"+status+"' and pt.pass_for=3 and pt.unit_id='"+unitId+"' order by pt.gate_checkin_and_checkout desc  ", "PassEntryDetails").getResultList();
				 List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select driver_name from contractor_driver_tbl  where contractor_driver_id=pg.pass_id) as Name , pt.pass_transaction_id as PassTransactionID,pg.pass_id  \r\n"
				 		+ "				as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass\r\n"
				 		+ "					as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date \r\n"
				 		+ "					 from pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl \r\n"
				 		+ "					 where  pass_id=pt.pass_id and passfor=3 order by pass_generation_id desc LIMIT 1)  where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.gate_status='"+status+"' and pt.pass_for=3 \r\n"
				 		+ "                     and pt.unit_id='"+unitId+"' order by pt.gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
					return result;
			}
			}
		
		else 
		{
			//System.out.println("2");
			
			if(unitId==7)
			{
			 //List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select vehicle_reg_no from vehiclereg_tbl  where vehiclereg_id=vo.registration_id) as Name , pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date from pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl where  pass_id=pt.pass_id order by pass_generation_id desc LIMIT 1) left join vehicle_others_tbl vo on vo.vehicle_others_id=pg.pass_id  where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.gate_status='"+status+"' and pt.pass_for=4   order by pt.gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
			//	return result;
				
				List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select vehicle_reg_no from vehiclereg_tbl  where vehiclereg_id=vo.registration_id)  as Name , pt.pass_transaction_id as PassTransactionID,pg.pass_id\r\n"
						+ "	as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass\r\n"
						+ "	as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date \r\n"
						+ "	from pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl where \r\n"
						+ "	pass_id=pt.pass_id order by pass_generation_id desc LIMIT 1) left join vehicle_others_tbl vo on vo.vehicle_others_id=pg.pass_id  where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.gate_status='"+status+"' and pt.pass_for=4\r\n"
						+ "	order by pt.gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
				return result;
			}
			else
			{
				// List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select vehicle_reg_no from vehiclereg_tbl  where vehiclereg_id=vo.registration_id) as Name , pt.pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date from pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl where  pass_id=pt.pass_id order by pass_generation_id desc LIMIT 1) left join vehicle_others_tbl vo on vo.vehicle_others_id=pg.pass_id where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.gate_status='"+status+"' and pt.pass_for=4  and pt.unit_id='"+unitId+"' order by pt.gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
					//return result;
				
				List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select vehicle_reg_no from vehiclereg_tbl  where vehiclereg_id=vo.registration_id)  as Name , pt.pass_transaction_id as PassTransactionID,pg.pass_id\r\n"
						+ "	as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.gate_checkin_and_checkout as Time,pt.gate_status as PStatus,pg.type_of_pass\r\n"
						+ "	as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date \r\n"
						+ "	from pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl where \r\n"
						+ "	pass_id=pt.pass_id order by pass_generation_id desc LIMIT 1) left join vehicle_others_tbl vo on vo.vehicle_others_id=pg.pass_id  where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.gate_status='"+status+"' and pt.pass_for=4\r\n"
						+ "	and pt.unit_id='"+unitId+"' order by pt.gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
				return result;
			}
			}
		
		
	}
	
	@Override
	public List<MPassEntryDt> GetUnitPassEntryDt(String passFor, String status ,String fromDate, String toDate, int unitId) {
		if(passFor.equals("1"))
		{
			//System.out.println("1");
			
				//List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT  pt.unit_pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.unit_gate_checkin_and_checkout as Time,pt.unit_gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId , cd.name_of_worker as Name,date_format(pt.date, '%d-%m-%Y')as date from unit_pass_transaction_tbl pt left join pass_generation_tbl pg on pg.pass_id=pt.pass_id left join contractor_worker_tbl cd on cd.contractor_worker_id=pg.pass_id  where pt.unit_gate_status='"+status+"' and pt.pass_for=1 and pg.passfor=1 and pt.date between '"+fromDate+"' and '"+toDate+"' and '"+fromDate+"' between pg.passvalid_fromdate  and pg.passvalid_todate and pg.unit_id='"+unitId+"'   group by pt.unit_pass_transaction_id,pg.pass_id , pg.department,pg.passfor,pg.work_location,pt.unit_gate_checkin_and_checkout,pt.unit_gate_status,pg.type_of_pass,pt.unit_id,pg.vendor_id,pg.pass_generation_id ,cd.name_of_worker,pt.date order by pt.unit_gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
			List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select name_of_worker from contractor_worker_tbl  where contractor_worker_id=pg.pass_id) as Name , pt.unit_pass_transaction_id as PassTransactionID,pg.pass_id  \r\n"
					+ "as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.unit_gate_checkin_and_checkout as Time,pt.unit_gate_status as PStatus,pg.type_of_pass\r\n"
					+ " as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date \r\n"
					+ " from unit_pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl \r\n"
					+ " where  pass_id=pt.pass_id LIMIT 1)  where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.unit_gate_status='"+status+"' and pt.pass_for=1 \r\n"
					+ " and pt.unit_id='"+unitId+"' order by pt.unit_gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
				return result;
			
		//return passGenerationRepository.GetPassEntryDtWorker(passFor, status, fromDate, toDate);
		}
		else if (passFor.equals("2"))
		{
			//System.out.println("2");
			
			
				// List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT pt.unit_pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.unit_gate_checkin_and_checkout as Time,pt.unit_gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId , cd.name_of_supervisor as Name ,date_format(pt.date, '%d-%m-%Y')as date from unit_pass_transaction_tbl pt left join pass_generation_tbl pg on pg.pass_id=pt.pass_id left join contractor_supervisory_tbl cd on cd.contractor_supervisory_id=pg.pass_id  where pt.unit_gate_status='"+status+"' and pt.pass_for=2 and pg.passfor=2 and pt.date between '"+fromDate+"' and '"+toDate+"' and '"+fromDate+"' between pg.passvalid_fromdate  and pg.passvalid_todate and pg.unit_id='"+unitId+"'  group by pt.unit_pass_transaction_id,pg.pass_id , pg.department,pg.passfor,pg.work_location,pt.unit_gate_checkin_and_checkout,pt.unit_gate_status,pg.type_of_pass,pt.unit_id,pg.vendor_id,pg.pass_generation_id ,cd.name_of_supervisor,pt.date order by pt.unit_gate_checkin_and_checkout desc ", "PassEntryDetails").getResultList();
					//return result;
			
			List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select name_of_supervisor from contractor_supervisory_tbl  where contractor_supervisory_id=pg.pass_id) as Name , pt.unit_pass_transaction_id as PassTransactionID,pg.pass_id  \r\n"
					+ "as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.unit_gate_checkin_and_checkout as Time,pt.unit_gate_status as PStatus,pg.type_of_pass\r\n"
					+ " as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date \r\n"
					+ " from unit_pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl \r\n"
					+ " where  pass_id=pt.pass_id LIMIT 1)  where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.unit_gate_status='"+status+"' and pt.pass_for=2 \r\n"
					+ " and pt.unit_id='"+unitId+"' order by pt.unit_gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
				return result;
		
			
			
			//return passGenerationRepository.GetPassEntryDtSup(passFor, status, fromDate, toDate);
		}
		else if (passFor.equals("3"))
		{
			//System.out.println("2");
			
			
				 //List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT pt.unit_pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.unit_gate_checkin_and_checkout as Time,pt.unit_gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId , cd.driver_name as Name ,date_format(pt.date, '%d-%m-%Y')as date from unit_pass_transaction_tbl pt left join pass_generation_tbl pg on pg.pass_id=pt.pass_id left join contractor_driver_tbl cd on cd.contractor_driver_id=pg.pass_id  where pt.unit_gate_status='"+status+"' and pt.pass_for=3 and pg.passfor=3 and pt.date between '"+fromDate+"' and '"+toDate+"' and '"+fromDate+"' between pg.passvalid_fromdate  and pg.passvalid_todate and pg.unit_id='"+unitId+"'  group by pt.unit_pass_transaction_id,pg.pass_id , pg.department,pg.passfor,pg.work_location,pt.unit_gate_checkin_and_checkout,pt.unit_gate_status,pg.type_of_pass,pt.unit_id,pg.vendor_id,pg.pass_generation_id ,cd.driver_name,pt.date order by pt.unit_gate_checkin_and_checkout desc  ", "PassEntryDetails").getResultList();
					//return result;
			
			List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select driver_name from contractor_driver_tbl  where contractor_driver_id=pg.pass_id) as Name , pt.unit_pass_transaction_id as PassTransactionID,pg.pass_id  \r\n"
					+ "as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.unit_gate_checkin_and_checkout as Time,pt.unit_gate_status as PStatus,pg.type_of_pass\r\n"
					+ " as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date \r\n"
					+ " from unit_pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl \r\n"
					+ " where  pass_id=pt.pass_id LIMIT 1)  where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.unit_gate_status='"+status+"' and pt.pass_for=3 \r\n"
					+ " and pt.unit_id='"+unitId+"' order by pt.unit_gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
				return result;
			
			}
		
		else 
		{
			//System.out.println("2");
			
			
				// List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT pt.unit_pass_transaction_id as PassTransactionID,pg.pass_id  as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.unit_gate_checkin_and_checkout as Time,pt.unit_gate_status as PStatus,pg.type_of_pass as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId , cd.vehicle_reg_no as Name ,date_format(pt.date, '%d-%m-%Y')as date from unit_pass_transaction_tbl pt left join pass_generation_tbl pg on pg.pass_id=pt.pass_id left join vehiclereg_tbl cd on cd.vehiclereg_id=pg.pass_id  where pt.unit_gate_status='"+status+"' and pt.pass_for=4 and pg.passfor=4 and pt.date between '"+fromDate+"' and '"+toDate+"' and '"+fromDate+"' between pg.passvalid_fromdate  and pg.passvalid_todate and pg.unit_id='"+unitId+"'  group by pt.unit_pass_transaction_id,pg.pass_id , pg.department,pg.passfor,pg.work_location,pt.unit_gate_checkin_and_checkout,pt.unit_gate_status,pg.type_of_pass,pt.unit_id,pg.vendor_id,pg.pass_generation_id ,cd.vehicle_reg_no,pt.date order by pt.unit_gate_checkin_and_checkout desc  ", "PassEntryDetails").getResultList();
				//	return result;
			List<MPassEntryDt>  result = this.em.createNativeQuery("SELECT (select vehicle_reg_no from vehiclereg_tbl  where vehiclereg_id=vo.registration_id)  as Name , pt.unit_pass_transaction_id as PassTransactionID,pg.pass_id  \r\n"
					+ "as PassID, pg.department as DeptID,pg.passfor as PassFor,pg.work_location as WorkLocation, pt.unit_gate_checkin_and_checkout as Time,pt.unit_gate_status as PStatus,pg.type_of_pass\r\n"
					+ " as PassType,pt.unit_id as UnitID , pg.vendor_id as VendorID,pg.pass_generation_id as passGenerationId ,date_format(pt.date, '%d-%m-%Y')as date \r\n"
					+ " from unit_pass_transaction_tbl pt left join pass_generation_tbl pg ON pg.pass_generation_id=(select pass_generation_id from pass_generation_tbl where \r\n"
					+ " pass_id=pt.pass_id order by pass_generation_id desc LIMIT 1) left join vehicle_others_tbl vo on vo.vehicle_others_id=pg.pass_id  where pt.date  between '"+fromDate+"' and '"+toDate+"' and pt.unit_gate_status='"+status+"' and pt.pass_for=4 \r\n"
					+ " and pt.unit_id='"+unitId+"' order by pt.unit_gate_checkin_and_checkout desc", "PassEntryDetails").getResultList();
				return result;
			
			}
		
		
	}

	@Override
	public String getBarCodebyPassID(String PassID,String passFor) {
		
		Object barcode= this.em.createNativeQuery("SELECT barcode_id  FROM biac.pass_generation_tbl where pass_id='"+PassID+"' and  approved_status='Approve' and passfor='"+passFor+"' order by pass_generation_id desc limit 1").getSingleResult();
		return barcode.toString();
		
	}
}
