package com.biac.vehicle.fleet.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleReg;
import com.biac.vehicle.fleet.entity.VendorBuses;
import com.biac.vehicle.fleet.model.MContractDrivers;
import com.biac.vehicle.fleet.model.MParameterValidityDates;
import com.biac.vehicle.fleet.model.MParameterValidityPercent;
import com.biac.vehicle.fleet.model.MVehicleAllDetails;
import com.biac.vehicle.fleet.model.NameRequest;
import com.biac.vehicle.fleet.model.VehicleDropDown;
import com.biac.vehicle.fleet.model.VehicleRegDetails;
import com.biac.vehicle.fleet.repository.VehicleRegRepository;
import com.biac.vehicle.fleet.repository.VendorBusesRepository;

@Service
public class VehicleRegServiceImpl implements VehicleRegService {

	
	@PersistenceContext
    private EntityManager em;
	
	
	@Autowired
	private VendorBusesRepository vBRepos;
	
	
	@Autowired
	private VehicleRegRepository vRepos;
	
	@Override
	@Transactional
	public VehicleReg saveVehicle(VehicleReg vehicleReg) {
       
		vehicleReg.setEffectiveDate(new Date());
		vehicleReg.setIsActive(true);
		
		return vRepos.save(vehicleReg);
	}

	@Override
	public List<VehicleReg> getAllVehicles() {
		
		return vRepos.findAll();
	}

	@Override
	public VehicleReg getVehicle(int vehicleRegId) {
		
		return vRepos.findById(vehicleRegId).orElse(null);
	}

	@Override
	public VehicleReg editVehicle(VehicleReg vehicleReg) {
		
		return vRepos.save(vehicleReg);
	}

	@Override
	public List<NameRequest> getAllNamesAndDetails() {
		
//		Optional<VendorBuses> buses = vRepos.findById(vendorId);
//		List<VehicleReg> vechList  =vRepos.findAll();
		
		List<NameRequest> req = new ArrayList<>();
		List<VendorBuses> vendorBusesList  = vBRepos.findAll();
		List<VehicleReg> vechList  =vRepos.findAll();
		
		for (VehicleReg vehicleReg : vechList) {
			NameRequest reqv = new NameRequest();
			reqv.setDescription(vehicleReg.getDescription());
			reqv.setEffectiveDate(vehicleReg.getEffectiveDate());
			reqv.setIsActive(vehicleReg.getIsActive());
			reqv.setManufacture(vehicleReg.getManufacture());
			reqv.setManufactureDate(vehicleReg.getManufactureDate());
			reqv.setSeatingCapaciy(vehicleReg.getSeatingCapaciy());
			reqv.setVehicleRegId(vehicleReg.getVehicleRegId());
			reqv.setVehicleRegNo(vehicleReg.getVehicleRegNo());
			reqv.setVendorId(vehicleReg.getVendorId());
			
			
			List<VendorBuses> Vendorbuses = vendorBusesList.stream().filter(vendorName -> vendorName.getVendorId() == vehicleReg.getVendorId()).collect(Collectors.toList());
			if(Vendorbuses.size() >0) {
			reqv.setVendorName(Vendorbuses.get(0).getVendorName());
				
			}
			req.add(reqv);
		}
		
		return req;

	}

	@Override
	public List<VehicleRegDetails> getVehicleNoAndId(int vendorId) {
		
		List<VehicleReg> reg = vRepos.findByIsActiveAndVendorId(true, vendorId);
		List<VehicleRegDetails> details = new ArrayList<>();
		
		for (VehicleReg vehicleReg : reg) {
			VehicleRegDetails det = new VehicleRegDetails();
			det.setVehicleRegId(vehicleReg.getVehicleRegId());
			det.setVehicleRegNo(vehicleReg.getVehicleRegNo());
			
			details.add(det);
			
			
		}
		return details;
	}

	@Override
	public void isActiveUpdate(int vehicleRegId, Boolean isActive) {
		vRepos.isActiveUpdationById(vehicleRegId, isActive);
		
	}

	@Override
	public List<VehicleReg> getListByUnitID(int unitID) {
		
		return vRepos.getByUnitID(unitID);
	}

	@Override
	public void uploadDoc(int vehicleRegId, String documentUploadUrl) {
		vRepos.uploadDocument(vehicleRegId, documentUploadUrl);
		
	}

	@Override
	public List<VehicleReg> getListByUnitIDAndVendorId(int unitID, int vendorId) {
		
		return vRepos.getByUnitIDAndVendorId(unitID, vendorId);
	}

	@Override
	public List<VehicleReg> getListByVendorId(int vendorId) {
		
		return vRepos.getByVendorId(vendorId);
	}

	@Override
	public List<MVehicleAllDetails> getAllVehicleDetailsByVehicleRegId(int vehicleRegId) {
		
		
		List<MVehicleAllDetails>  results = this.em.createNativeQuery("select vg.vehiclereg_id as vehicleRegId,vg.unit_id as unitID,vg.vendor_id as vendorId,vg.is_active as isActive,\r\n" + 
				"vg.document_upload as documentUpload,vg.description,vg.effective_date as effectiveDate\r\n" + 
				",vg.vehicle_reg_no as vehicleRegNo,p.vehicle_pollution_id as vehiclepollutionId,p.pollution_validity as pollutionValidity,\r\n" + 
				"p.is_pollution_valid as isPollutionValid,p.is_pollution_submitted as isPollutionSubmitted,\r\n" + 
				"f.vehicle_fitness_id as vehiclefitnessId,f.is_fitness_valid as isFitnessValid,f.is_fitness_submitted as isFitnessSubmitted,\r\n" + 
				"f.fitness_validity as fitnessValidity,pr.vehicle_permit_id as vehiclepermitId,\r\n" + 
				"pr.permit_validity as permitValidity,pr.is_permit_valid as isPermitValid,pr.is_permit_submitted as isPermitSubmitted,\r\n" + 
				"rt.vehicle_roadtax_id as vehicleroadtaxId,rt.roadtax_validity as roadTaxValidity,\r\n" + 
				"rt.is_roadtax_valid as isRoadTaxValid,rt.is_roadtax_submitted as isRoadTaxSubmitted,\r\n" + 
				"i.vehicle_insurance_id as vehicleInsuranceId,i.vehicle_number as vehicleNumber,i.vendor_name as vendorName,\r\n" + 
				"i.basic_premium as basicPremium,i.insurance_company_name as insuranceCompanyName,i.insurance_valid_upto \r\n" + 
				"as insuranceValidUpto,i.is_insurance_submitted as isInsuranceSubmitted,i.is_insurance_valid as isInsuranceValid,\r\n" + 
				"i.remarks,i.taxes,i.total_amount as totalAmount from vehiclereg_tbl vg left join \r\n" + 
				"vehicle_pollution_tbl p on vg.vehiclereg_id = p.vehiclereg_id \r\n" + 
				"left join vehicle_fitness_tbl f on vg.vehiclereg_id = f.vehiclereg_id\r\n" + 
				"left join vehicle_permit_tbl pr on vg.vehiclereg_id = pr.vehiclereg_id\r\n" + 
				"left join vehicle_roadtax_tbl rt on vg.vehiclereg_id = rt.vehiclereg_id\r\n" + 
				"left join vehicle_insurance_tbl i on vg.vehiclereg_id = i.vehiclereg_id where vg.vehiclereg_id = '"+vehicleRegId+"'\r\n" + 
				"", "MVehicleAllDetailsmapping").getResultList();
						
		return results;
		
		
	}


	
	@Override
	public List<VehicleDropDown> getVehicleDropDown(int vendorId, int unitID) {
	
		List<VehicleDropDown>  results = this.em.createNativeQuery("Select  vehiclereg_id as VehicleId, vehicle_reg_no as VehicleNumber from vehiclereg_tbl where vendor_id= '"+vendorId+"' and unit_id= '"+unitID+"'\r\n" + 
				"", "VehicleDropDownmapping").getResultList();
						
		return results;
	
	}

	@Override
	public List<MParameterValidityDates> getMParameterValidityDates(int vehicleRegId) {
		
		List<MParameterValidityDates>  results = this.em.createNativeQuery("select (select pollution_validity  from vehicle_pollution_tbl where vehiclereg_id='"+vehicleRegId+"') as PollutionValidityDate,\r\n" + 
				"(select insurance_valid_upto from vehicle_insurance_tbl  where vehiclereg_id='"+vehicleRegId+"') as InsureanceValidityDate,\r\n" + 
				"(select fitness_validity from vehicle_fitness_tbl  where vehiclereg_id='"+vehicleRegId+"') as FitnessValidityDate,\r\n" + 
				"(select permit_validity  from vehicle_permit_tbl  where vehiclereg_id='"+vehicleRegId+"') as PermitValidityDate,\r\n" + 
				"(select roadtax_validity  from vehicle_roadtax_tbl  where vehiclereg_id='"+vehicleRegId+"') as RoadValidityDate\r\n" + 
				"", "MParameterValidityDatesmapping").getResultList();
						
		return results;
	
	}

	@Override
	public List<MParameterValidityPercent> getMParameterValidityPercent(int vendorId) {
		
		List<MParameterValidityPercent>  results = this.em.createNativeQuery("select (select count(*)\r\n" + 
				"  from  vehiclereg_tbl where  vendor_id='"+vendorId+"') as TotalVehicles,\r\n" + 
				"round(((select count(*)\r\n" + 
				" from vehicle_roadtax_tbl where vendor_id = '"+vendorId+"' and roadtax_validity >= CURDATE()) / (select count(*)\r\n" + 
				" from vehicle_roadtax_tbl where vendor_id = '"+vendorId+"' ) *100 ),2) as RoadTaxValidity,\r\n" + 
				"round(((select count(*) from vehicle_fitness_tbl where vendor_id = 1 and fitness_validity >= CURDATE()) / (select count(*)\r\n" + 
				" from vehicle_fitness_tbl where vendor_id = '"+vendorId+"' ) *100 ),2) as fitnessValidity,\r\n" + 
				"round(((select count(*)\r\n" + 
				" from vehicle_insurance_tbl where vendor_id = '"+vendorId+"' and insurance_valid_upto >= CURDATE()) / (select count(*)\r\n" + 
				" from vehicle_insurance_tbl where vendor_id = '"+vendorId+"' ) *100 ),2) as InsuranceValidity,\r\n" + 
				"round(((select count(*)\r\n" + 
				" from vehicle_permit_tbl where vendor_id = '"+vendorId+"' and permit_validity >= CURDATE()) / (select count(*)\r\n" + 
				" from vehicle_permit_tbl where vendor_id = '"+vendorId+"' ) *100 ),2) as PermitValidity,\r\n" + 
				"round(((select count(*) from vehicle_pollution_tbl where vendor_id = '"+vendorId+"' and pollution_validity >= CURDATE()) / (select count(*) from vehicle_pollution_tbl where vendor_id = '"+vendorId+"' ) *100 ),2) as PollutionValidity\r\n" + 
				";", "MParameterValidityPercentmapping").getResultList();
						
		return results;
	
	}


	
	

//	@Override
//	public List<NameRequest> getAllNamesAndDetails() {
//		
//		List<NameRequest> req = new ArrayList<>();
//		List<VendorBuses> vendorBusesList  = VBRepos.findAll();
//		List<VehicleReg> vechList  =vRepos.findAll();
//		
//		for (VendorBuses vendorBuses : vendorBusesList) {
//			
//			vechList.stream().filter(noOfBus -> noOfBus.getVehicleRegId() == vendorBuses.getVendorId()).collect(Collectors.toList()).size();
//		
//	
//				}
//
//	
//	return ;
//	}
	
	
//	@Override
//	public List<VendorNameRequest> getAllVendorNames() {
//		List<VendorBuses> buses = VBRepos.findAll();
//		
//		List<VendorNameRequest> req = new ArrayList<VendorNameRequest>();
//		
//		for (VendorBuses vendorBuses : buses) {
//			VendorNameRequest reqv = new VendorNameRequest();
//			reqv.setVendorName(vendorBuses.getVendorName());
//			req.add(reqv);
//		}
//	return req;
//	}
	
	
}
