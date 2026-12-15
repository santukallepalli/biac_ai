package com.biac.vehicle.fleet.service;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import com.biac.vehicle.fleet.entity.Vehicle;
import com.biac.vehicle.fleet.model.MDocNotifications;
import com.biac.vehicle.fleet.model.MDropDown;
import com.biac.vehicle.fleet.model.MOtherVehicleReport;
import com.biac.vehicle.fleet.model.MParameterDetails;
import com.biac.vehicle.fleet.model.MRAGPrecen;
import com.biac.vehicle.fleet.model.MRAGSplitList;
import com.biac.vehicle.fleet.model.MRAGStatusDt;
import com.biac.vehicle.fleet.model.MRAGVehicleDt;
import com.biac.vehicle.fleet.model.MRouteListDetails;
import com.biac.vehicle.fleet.model.MShiftAVehicleStatusReport;
import com.biac.vehicle.fleet.model.MShiftAVehicleStatusReportModel;
import com.biac.vehicle.fleet.model.MShiftReport;
import com.biac.vehicle.fleet.model.MShiftReportModel;
import com.biac.vehicle.fleet.model.MStatutorydt;
import com.biac.vehicle.fleet.model.MTotalVehicleReport;
import com.biac.vehicle.fleet.model.MUnitMaster;
import com.biac.vehicle.fleet.model.MUnitRouteRequest;
import com.biac.vehicle.fleet.model.MUnitRouteRequestModel;
import com.biac.vehicle.fleet.model.MVehcileDocSt;
import com.biac.vehicle.fleet.model.MVehicleDetailsReport;
import com.biac.vehicle.fleet.model.MVehicleDocumentStatus;
import com.biac.vehicle.fleet.model.MVehicleEntryExitStatusReport;
import com.biac.vehicle.fleet.model.MVehicleParameter;
import com.biac.vehicle.fleet.model.MVehicleStatusNotAvailableReport;
import com.biac.vehicle.fleet.model.MVehicleStatusReportDaily;
import com.biac.vehicle.fleet.model.MVehicleWiseStatusReport;
import com.biac.vehicle.fleet.model.MVendorDetails;
import com.biac.vehicle.fleet.model.MshiftWiseVehicleStatusReport;
import com.biac.vehicle.fleet.model.MshiftWiseVehicleStatusReportMan;
import com.biac.vehicle.fleet.repository.VehicleRepository;
import com.biac.vehicle.util.SMSUtil;


@Service
public class VehicleServiceImpl implements VehicleService {

	@PersistenceContext
    private EntityManager em;
	
	@Autowired
	private VehicleRepository vRepos;
	
	
	@Autowired
	private SMSUtil smsUtil;
	
	@Override
	public Vehicle saveVehicle(Vehicle vehicle) {
		//vehicle.setStatus(1);
		
	//	Vehicle vehicles = vRepos.save(vehicle);
		
		
	//	if(vehicle.getVehicleGatePassId() != null ) {
			if(vehicle.getDriverMobile() != null && vehicle.getDriverMobile().length() == 10) {
				int RandNumber=smsUtil.getRandomNumber();
				vehicle.setOtp(RandNumber);
				smsUtil.sendMessage(vehicle.getDriverMobile(),RandNumber);
			}
			
//		}

	//	return vehicles;
		
		return vRepos.save(vehicle);
	}

	@Override
	public List<Vehicle> getAllVehicles() {
		
		return vRepos.findAll();
	}

	@Override
	public Vehicle getVehicle(int vehicleId) {
		
		return vRepos.findById(vehicleId).orElse(null);
	}

	@Override
	public Vehicle editVehicle(Vehicle vehicle) {
		
		return vRepos.save(vehicle);
	}

	@Override
	public void deleteVehicle(int vehicleId) {
		vRepos.deleteById(vehicleId);
		
	}

	@Override
	public List<Vehicle> findByDateAndName(Date fromDate, String driverName) {
	
     List<Vehicle> vehicles= vRepos.findByFromDateAndDriverName(fromDate, driverName);
		
		List<Vehicle> vehicleList = new ArrayList<>();
		
		for(Vehicle v : vehicles) {
			vehicleList.add(v);
		}

		return vehicleList;
	}
	@Override
    public List<MStatutorydt> StatutoryDocStatus(Integer UnitID ) {
		
		// List<MStatutorydt>  results = this.em.createNativeQuery("select vendor_id as VendorID,vendor_name as VendorName  ,(select count(*) from vehiclereg_tbl where vendor_id = vendor_buses_tbl.vendor_id ) as NoofBusses ,round(((select count(*) from vehicle_insurance_tbl where vendor_id = vendor_buses_tbl.vendor_id and insurance_valid_upto >= CURDATE())/ (select count(*) from vehicle_insurance_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as ValidInsureance  ,round(((select count(*) from vehicle_insurance_tbl where vendor_id = vendor_buses_tbl.vendor_id and insurance_valid_upto <= CURDATE()) / (select count(*) from vehicle_insurance_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as InsureanceExpired,round(((select count(*) from vehicle_roadtax_tbl where vendor_id = vendor_buses_tbl.vendor_id and roadtax_validity >= CURDATE()) / (select count(*) from vehicle_roadtax_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as ValidRaodTax,round(((select count(*) from vehicle_roadtax_tbl where vendor_id = vendor_buses_tbl.vendor_id and roadtax_validity <= CURDATE()) / (select count(*) from vehicle_roadtax_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as RoadTaxExpired,round(((select count(*) from vehicle_pollution_tbl where vendor_id = vendor_buses_tbl.vendor_id and pollution_validity >= CURDATE()) / (select count(*) from vehicle_pollution_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2)  as ValidPollution,round(((select count(*) from vehicle_pollution_tbl where vendor_id = vendor_buses_tbl.vendor_id and pollution_validity <= CURDATE()) / (select count(*) from vehicle_pollution_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as PollutionExpired,round(((select count(*) from vehicle_fitness_tbl where vendor_id = vendor_buses_tbl.vendor_id and fitness_validity >= CURDATE()) / (select count(*) from vehicle_fitness_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) AS ValidFitness,round(((select count(*) from vehicle_fitness_tbl where vendor_id = vendor_buses_tbl.vendor_id and fitness_validity <= CURDATE())/ (select count(*) from vehicle_fitness_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) FitnessExpired,round(((select count(*) from vehicle_permit_tbl where vendor_id = vendor_buses_tbl.vendor_id and permit_validity >= CURDATE()) / (select count(*) from vehicle_permit_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as ValidPermit,round(((select count(*) from vehicle_permit_tbl where vendor_id = vendor_buses_tbl.vendor_id and permit_validity <= CURDATE()) / (select count(*) from vehicle_permit_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as PermitExpired,23 as OverallScore,56 as Deviations from vendor_buses_tbl", "Statutorymapping").getResultList();
		 	
		
		if(UnitID==7) {
			
			List<MStatutorydt> results = this.em.createNativeQuery("select contractor_id as VendorID,firmname as VendorName  ,(select count(*) from vehiclereg_tbl where\r\n" + 
					" vendor_id = contract_agency_tbl.contractor_id and is_active=1 ) as NoofBusses ,round(((select \r\n" + 
					" count(*) from vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id \r\n" + 
					"  and insurance_valid_upto >= CURDATE())/ (select count(*) from vehicle_insurance_tbl where \r\n" + 
					"  vendor_id = contract_agency_tbl.contractor_id ) *100 ),2) as ValidInsureance \r\n" + 
					" ,round(((select count(*) from vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id \r\n" + 
					"  and insurance_valid_upto <= CURDATE()) / (select count(*) from \r\n" + 
					" vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id )\r\n" + 
					" *100 ),2) as InsureanceExpired,round(((select count(*) from vehicle_roadtax_tbl where vendor_id =\r\n" + 
					" contract_agency_tbl.contractor_id and roadtax_validity >= CURDATE()) /\r\n" + 
					" \r\n" + 
					" (select count(*) from vehicle_roadtax_tbl where vendor_id = contract_agency_tbl.contractor_id) *100 ),2) as ValidRaodTax,round(((select count(*) from vehicle_roadtax_tbl\r\n" + 
					" where vendor_id = contract_agency_tbl.contractor_id and roadtax_validity \r\n" + 
					" <= CURDATE()) / (select count(*) from vehicle_roadtax_tbl where vendor_id =\r\n" + 
					" contract_agency_tbl.contractor_id ) *100 ),2) as RoadTaxExpired,\r\n" + 
					" round(((select count(*) from vehicle_pollution_tbl where vendor_id =\r\n" + 
					" contract_agency_tbl.contractor_id and pollution_validity >=\r\n" + 
					" CURDATE()) / (select count(*) from vehicle_pollution_tbl where vendor_id =\r\n" + 
					" contract_agency_tbl.contractor_id ) *100 ),2)  as\r\n" + 
					" ValidPollution,round(((select count(*) from vehicle_pollution_tbl where vendor_id = \r\n" + 
					" contract_agency_tbl.contractor_id and pollution_validity <= CURDATE()) /\r\n" + 
					" (select count(*) from vehicle_pollution_tbl where vendor_id = contract_agency_tbl.contractor_id  \r\n" + 
					"  ) *100 ),2) as PollutionExpired,round(((select count(*) from vehicle_fitness_tbl where\r\n" + 
					" vendor_id = contract_agency_tbl.contractor_id and fitness_validity >=\r\n" + 
					" CURDATE()) / (select count(*) from vehicle_fitness_tbl where vendor_id =\r\n" + 
					" contract_agency_tbl.contractor_id ) *100 ),2) AS \r\n" + 
					" ValidFitness,round(((select count(*) from vehicle_fitness_tbl where vendor_id =\r\n" + 
					" contract_agency_tbl.contractor_id and fitness_validity <= CURDATE())/\r\n" + 
					" (select count(*) from vehicle_fitness_tbl where vendor_id = contract_agency_tbl.contractor_id \r\n" + 
					"  ) *100 ),2) FitnessExpired,round(((select count(*) from vehicle_permit_tbl where\r\n" + 
					" vendor_id = contract_agency_tbl.contractor_id and permit_validity >= \r\n" + 
					" CURDATE()) / (select count(*) from vehicle_permit_tbl where vendor_id = \r\n" + 
					" contract_agency_tbl.contractor_id ) *100 ),2) as\r\n" + 
					" ValidPermit,round(((select count(*) from vehicle_permit_tbl where vendor_id = \r\n" + 
					" contract_agency_tbl.contractor_id  and permit_validity <= CURDATE()) / \r\n" + 
					" (select count(*) from vehicle_permit_tbl where vendor_id = contract_agency_tbl.contractor_id \r\n" + 
					"  ) *100 ),2) as PermitExpired,23 as OverallScore,56 as Deviations from\r\n" + 
					" contract_agency_tbl where vendor_typemaster_id<=3;\r\n" + 
					"			", "Statutorymapping").getResultList();
			
			
			return results;	
		
		
	}
		else if(UnitID==41)
		{
			List<MStatutorydt> results = this.em.createNativeQuery("select contractor_id as VendorID,firmname as VendorName  ,(select count(*) from vehiclereg_tbl where\r\n" + 
					" vendor_id = contract_agency_tbl.contractor_id and is_active=1 ) as NoofBusses ,round(((select \r\n" + 
					" count(*) from vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id \r\n" + 
					"  and insurance_valid_upto >= CURDATE())/ (select count(*) from vehicle_insurance_tbl where \r\n" + 
					"  vendor_id = contract_agency_tbl.contractor_id ) *100 ),2) as ValidInsureance \r\n" + 
					" ,round(((select count(*) from vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id \r\n" + 
					"  and insurance_valid_upto <= CURDATE()) / (select count(*) from \r\n" + 
					" vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id )\r\n" + 
					" *100 ),2) as InsureanceExpired,round(((select count(*) from vehicle_roadtax_tbl where vendor_id =\r\n" + 
					" contract_agency_tbl.contractor_id and roadtax_validity >= CURDATE()) /\r\n" + 
					" \r\n" + 
					" (select count(*) from vehicle_roadtax_tbl where vendor_id = contract_agency_tbl.contractor_id) *100 ),2) as ValidRaodTax,round(((select count(*) from vehicle_roadtax_tbl\r\n" + 
					" where vendor_id = contract_agency_tbl.contractor_id and roadtax_validity \r\n" + 
					" <= CURDATE()) / (select count(*) from vehicle_roadtax_tbl where vendor_id =\r\n" + 
					" contract_agency_tbl.contractor_id ) *100 ),2) as RoadTaxExpired,\r\n" + 
					" round(((select count(*) from vehicle_pollution_tbl where vendor_id =\r\n" + 
					" contract_agency_tbl.contractor_id and pollution_validity >=\r\n" + 
					" CURDATE()) / (select count(*) from vehicle_pollution_tbl where vendor_id =\r\n" + 
					" contract_agency_tbl.contractor_id ) *100 ),2)  as\r\n" + 
					" ValidPollution,round(((select count(*) from vehicle_pollution_tbl where vendor_id = \r\n" + 
					" contract_agency_tbl.contractor_id and pollution_validity <= CURDATE()) /\r\n" + 
					" (select count(*) from vehicle_pollution_tbl where vendor_id = contract_agency_tbl.contractor_id  \r\n" + 
					"  ) *100 ),2) as PollutionExpired,round(((select count(*) from vehicle_fitness_tbl where\r\n" + 
					" vendor_id = contract_agency_tbl.contractor_id and fitness_validity >=\r\n" + 
					" CURDATE()) / (select count(*) from vehicle_fitness_tbl where vendor_id =\r\n" + 
					" contract_agency_tbl.contractor_id ) *100 ),2) AS \r\n" + 
					" ValidFitness,round(((select count(*) from vehicle_fitness_tbl where vendor_id =\r\n" + 
					" contract_agency_tbl.contractor_id and fitness_validity <= CURDATE())/\r\n" + 
					" (select count(*) from vehicle_fitness_tbl where vendor_id = contract_agency_tbl.contractor_id \r\n" + 
					"  ) *100 ),2) FitnessExpired,round(((select count(*) from vehicle_permit_tbl where\r\n" + 
					" vendor_id = contract_agency_tbl.contractor_id and permit_validity >= \r\n" + 
					" CURDATE()) / (select count(*) from vehicle_permit_tbl where vendor_id = \r\n" + 
					" contract_agency_tbl.contractor_id ) *100 ),2) as\r\n" + 
					" ValidPermit,round(((select count(*) from vehicle_permit_tbl where vendor_id = \r\n" + 
					" contract_agency_tbl.contractor_id  and permit_validity <= CURDATE()) / \r\n" + 
					" (select count(*) from vehicle_permit_tbl where vendor_id = contract_agency_tbl.contractor_id \r\n" + 
					"  ) *100 ),2) as PermitExpired,23 as OverallScore,56 as Deviations from\r\n" + 
					" contract_agency_tbl;\r\n" + 
					"			", "Statutorymapping").getResultList();
			
			return results;	
		}
		
		else
	{
		List<MStatutorydt>  results = this.em.createNativeQuery("select contractor_id as VendorID,firmname as VendorName  ,(select count(*) from vehiclereg_tbl where vendor_id = contract_agency_tbl.contractor_id and is_active=1 and unit_id='\"+UnitID+\"') as NoofBusses ,round(((select count(*) from vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id= '\"+UnitID+\"' and insurance_valid_upto >= CURDATE())/ (select count(*) from vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' ) *100 ),2) as ValidInsureance  ,round(((select count(*) from vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id  and unit_id='\"+UnitID+\"' and insurance_valid_upto <= CURDATE()) / (select count(*) from vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' ) *100 ),2) as InsureanceExpired,round(((select count(*) from vehicle_roadtax_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' and roadtax_validity >= CURDATE()) / (select count(*) from vehicle_roadtax_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' ) *100 ),2) as ValidRaodTax,round(((select count(*) from vehicle_roadtax_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' and roadtax_validity <= CURDATE()) / (select count(*) from vehicle_roadtax_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"') *100 ),2) as RoadTaxExpired,round(((select count(*) from vehicle_pollution_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' and pollution_validity >= CURDATE()) / (select count(*) from vehicle_pollution_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' ) *100 ),2)  as ValidPollution,round(((select count(*) from vehicle_pollution_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' and pollution_validity <= CURDATE()) / (select count(*) from vehicle_pollution_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id=1 ) *100 ),2) as PollutionExpired,round(((select count(*) from vehicle_fitness_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' and fitness_validity >= CURDATE()) / (select count(*) from vehicle_fitness_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' ) *100 ),2) AS ValidFitness,round(((select count(*) from vehicle_fitness_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' and fitness_validity <= CURDATE())/ (select count(*) from vehicle_fitness_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' ) *100 ),2) FitnessExpired,round(((select count(*) from vehicle_permit_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' and permit_validity >= CURDATE()) / (select count(*) from vehicle_permit_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"') *100 ),2) as ValidPermit,round(((select count(*) from vehicle_permit_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' and permit_validity <= CURDATE()) / (select count(*) from vehicle_permit_tbl where vendor_id = contract_agency_tbl.contractor_id and unit_id='\"+UnitID+\"' ) *100 ),2) as PermitExpired,23 as OverallScore,56 as Deviations from contract_agency_tbl  where vendor_typemaster_id <=3  and unit_id='"+UnitID+"' ", "Statutorymapping").getResultList();	
		
			return results;
	}
	}
	
	@Override
    public Object StatutoryDocReport(Integer VendorId,Integer UnitID) {
		
		Object   results = this.em.createNativeQuery("select contractor_id as VendorID, firmname as VendorName,(select count(*) from vehiclereg_tbl where vendor_id = contract_agency_tbl.contractor_id and is_active=1 )as NoofBusses,(select count(*) from vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id and is_insurance_submitted = 1) as InsureanceSub ,(select count(*) from vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id and is_insurance_submitted = 0) as InsureanceNotSub,(select count(*) from vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id and is_insurance_submitted = 1) as ValidInsureance ,(select count(*) from vehicle_insurance_tbl where vendor_id = contract_agency_tbl.contractor_id and is_insurance_submitted = 0) as InsureanceExpired,(select count(*) from vehicle_fitness_tbl where vendor_id = contract_agency_tbl.contractor_id and is_fitness_submitted = 1) as FitnessSub ,(select count(*) from vehicle_fitness_tbl where vendor_id = contract_agency_tbl.contractor_id and is_fitness_submitted = 0) as FitnessNotSub,(select count(*) from vehicle_fitness_tbl where vendor_id = contract_agency_tbl.contractor_id and is_fitness_valid = 1) as ValidFitness ,(select count(*) from vehicle_fitness_tbl where vendor_id = contract_agency_tbl.contractor_id and is_fitness_valid = 0) as FitnessExpired,(select count(*) from vehicle_permit_tbl where vendor_id = contract_agency_tbl.contractor_id and is_permit_submitted = 1) as PermitSub ,(select count(*) from vehicle_permit_tbl where vendor_id = contract_agency_tbl.contractor_id and is_permit_submitted = 0) as PermitNotSub,(select count(*) from vehicle_permit_tbl where vendor_id = contract_agency_tbl.contractor_id and is_permit_valid = 1) as ValidPermit ,(select count(*) from vehicle_permit_tbl where vendor_id = contract_agency_tbl.contractor_id and is_permit_valid = 0) as PermitExpired,(select count(*) from vehicle_pollution_tbl where vendor_id = contract_agency_tbl.contractor_id and is_pollution_submitted = 1) as PollutionSub ,(select count(*) from vehicle_pollution_tbl where vendor_id = contract_agency_tbl.contractor_id and is_pollution_submitted = 0) as PollutionNotSub,(select count(*) from vehicle_pollution_tbl where vendor_id = contract_agency_tbl.contractor_id and is_pollution_valid = 1) as ValidPollution ,(select count(*) from vehicle_pollution_tbl where vendor_id = contract_agency_tbl.contractor_id and is_pollution_valid = 0) as PollutionExpired,(select count(*) from vehicle_roadtax_tbl where vendor_id = contract_agency_tbl.contractor_id and is_roadtax_submitted = 1) as RaodTaxSub ,(select count(*) from vehicle_roadtax_tbl where contract_agency_tbl.contractor_id and is_roadtax_submitted = 0) as RoadTaxNotSub,(select count(*) from vehicle_roadtax_tbl where vendor_id = contract_agency_tbl.contractor_id and is_roadtax_valid = 1) as ValidRaodTax ,(select count(*) from vehicle_roadtax_tbl where vendor_id = contract_agency_tbl.contractor_id and is_roadtax_valid = 0) as RoadTaxExpired from contract_agency_tbl where contractor_id = '"+VendorId+"'" , "StatutoryDocReportmapping").getSingleResult();
		 
		 		
			return results;
	}
	
	@Override
    public List<MVehicleDetailsReport> VehicleDetailsReport(Integer VendorId) {
		
		
		 
		//List<MVehicleDetailsReport>  results = this.em.createNativeQuery("SELECT distinct vrg.vendor_id as VendorID, vrg.seating_capacity as SeatingCapacity, vb.vendor_name as VendorName ,vrg.vehicle_reg_no as VehicleRegNo , vrg.manufacture as Manfacture,vrg.manufacture_date as ManufactureDate,vrg.effective_date as EffectiveDate , vr.is_roadtax_submitted as IsRoadTaxSubmitted,vr.is_roadtax_valid as RoadTaxIsvalid,vr.roadtax_validity as RaodTaxValidity,'BIA 1' as UnitName,'1' as RouteID,'B1' as RouteName, vrg.vehicle_reg_no as RegistrationNumber,vrg.manufacture as VehicleModel, vrg.manufacture_date as DateOfMfg, vrg.effective_date as DateOfReg,'Bajaj Allianz' as InsureanceCompany,'6000' as BasicPremium,'400' as Taxes,'6400' as TotalAmount,'2020-12-02' as InsureanceValidity,'True' as InsureanceSunmitted, 'True' as InsureanceIsvalid,'True' as RoadTaxSubmitted,'True' as PollutionValidity,'True' as PollutionSumbitted,'True' as PollutionIsvalid,'False' as FitnessValidity,'False' as FitnessSubmitted,'True' as FitnessIsValid,'True' as PermitValidity,'True' as PermitSubmitted,'True' as PermitIsValid FROM biac.vehicle_roadtax_tbl vr left join vendor_buses_tbl vb on vr.vendor_id=vb.vendor_id join vehicle_fitness_tbl vf on vf.vendor_id=vr.vendor_id  join vehiclereg_tbl vrg on vrg.vendor_id= vr.vendor_id  join vehicle_permit_tbl vp on vp.vendor_id=vr.vendor_id  where vb.vendor_id = '" + VendorId + "'" , "VehicleDetailsReportmapping").getResultList();
		 
		List<MVehicleDetailsReport>  results = this.em.createNativeQuery("SELECT vendor_id as VendorID, (select firmname from contract_agency_tbl where contractor_id=vendor_id) as  VendorName, vehicle_reg_no as VehicleRegNo, vehicle_reg_no as RegistrationNumber,manufacture as Manfacture, manufacture as VehicleModel, manufacture_date as ManufactureDate,manufacture_date as DateOfMfg,seating_capacity as SeatingCapacity,effective_date as EffectiveDate,effective_date as DateOfReg,(select is_insurance_submitted from vehicle_insurance_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as InsureanceSunmitted ,(select insurance_valid_upto from vehicle_insurance_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as InsureanceValidity,(select is_insurance_valid from vehicle_insurance_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as InsureanceIsvalid , (select insurance_company_name from vehicle_insurance_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as InsureanceCompany, (select basic_premium from vehicle_insurance_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as BasicPremium , (select taxes from vehicle_insurance_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as Taxes,(select total_amount from vehicle_insurance_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as TotalAmount ,(select is_roadtax_submitted from vehicle_roadtax_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as IsRoadTaxSubmitted,(select is_roadtax_submitted from vehicle_roadtax_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as RoadTaxSubmitted,(select is_roadtax_valid from vehicle_roadtax_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as RoadTaxIsvalid,(select roadtax_validity from vehicle_roadtax_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as RaodTaxValidity,'1' as RouteID,(select pollution_validity from vehicle_pollution_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as PollutionValidity,(select is_pollution_valid from vehicle_pollution_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as PollutionIsvalid,(select is_pollution_submitted from vehicle_pollution_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as PollutionSumbitted,(select fitness_validity from vehicle_fitness_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as FitnessValidity,(select is_fitness_valid from vehicle_fitness_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as FitnessIsValid,(select is_fitness_submitted from vehicle_fitness_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as FitnessSubmitted,(select permit_validity from vehicle_permit_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as PermitValidity,(select is_permit_valid from vehicle_permit_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as PermitIsValid,(select is_permit_submitted from vehicle_permit_tbl where vehiclereg_id = vehiclereg_tbl.vehiclereg_id ) as PermitSubmitted,(select  t_last_name from tbl_employees where t_first_name = vehicle_reg_no) as RouteName,(select  org_code  from organization_tbl where organization_id = unit_id ) as UnitName from vehiclereg_tbl where vendor_id = '" + VendorId + "'" , "VehicleDetailsReportmapping").getResultList();		
			return results;
	}
	
	@Override
    public List<MVehcileDocSt> VehicleDocumentStatus(Integer VendorId, Integer DocType, Integer ExpDate) {
		
		List<MVehcileDocSt> vehicleDocObj= new ArrayList<MVehcileDocSt>();
		List<MVendorDetails>  results =new ArrayList<MVendorDetails>();
		if(VendorId==0)
		{
		  results = this.em.createNativeQuery("SELECT  contractor_id as VendorID,firmname as VendorName from contract_agency_tbl where vendor_typemaster_id=2" , "VendorDetailsmapping").getResultList();
		}
		else
		{
			results = this.em.createNativeQuery("SELECT  contractor_id as VendorID,firmname as VendorName from contract_agency_tbl where contractor_id= '" + VendorId + "'" , "VendorDetailsmapping").getResultList();
		}
		 List<MVehicleDocumentStatus> docResult = new ArrayList<MVehicleDocumentStatus>();
		 for(MVendorDetails VendorDt: results) {
		 
			 if(VendorId==0)
			 {
				 if(DocType == 5)
				 {
					 if(ExpDate==0)
					 {
				     docResult=this.em.createNativeQuery("select vendor_id as VendorID ,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_fitness_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(fitness_validity,CURDATE())) as ExpiresOn  FROM biac.vehicle_fitness_tbl  WHERE fitness_validity <=  now() and vendor_id= '" + VendorDt.getVendorID() + "' " , "VehicleDocumentStatusmapping").getResultList();
				     }
					 else
					 {
						 docResult=this.em.createNativeQuery("select vendor_id as VendorID ,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_fitness_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(fitness_validity,CURDATE())) as ExpiresOn  FROM biac.vehicle_fitness_tbl  WHERE fitness_validity BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL '" + ExpDate + "' DAY) and vendor_id= '" + VendorDt.getVendorID() + "' " , "VehicleDocumentStatusmapping").getResultList();
					 }
					 }
				 else if(DocType == 4)
				 {
					 if(ExpDate==0)
					 {
					 docResult=this.em.createNativeQuery("select vendor_id as VendorID ,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_fitness_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(fitness_validity,CURDATE())) as ExpiresOn  FROM biac.vehicle_fitness_tbl  WHERE fitness_validity <= NOW() and vendor_id= '" + VendorDt.getVendorID() + "' " , "VehicleDocumentStatusmapping").getResultList();
					 }
					 else
					 {
						 docResult=this.em.createNativeQuery("select vendor_id as VendorID ,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_fitness_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(fitness_validity,CURDATE())) as ExpiresOn  FROM biac.vehicle_fitness_tbl  WHERE fitness_validity BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL '" + ExpDate + "' DAY) and vendor_id= '" + VendorDt.getVendorID() + "' " , "VehicleDocumentStatusmapping").getResultList(); 
					 }
					 
					 }
				 
				 else if(DocType == 3)
				 {
					 if(ExpDate==0)
					 {
					 docResult=this.em.createNativeQuery("select vendor_id as VendorID ,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_pollution_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(pollution_validity,CURDATE())) as ExpiresOn  FROM biac.vehicle_pollution_tbl  WHERE pollution_validity <= NOW() and vendor_id= '" + VendorDt.getVendorID() + "' " , "VehicleDocumentStatusmapping").getResultList();
					 }
					 else
					 {
						 docResult=this.em.createNativeQuery("select vendor_id as VendorID ,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_pollution_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(pollution_validity,CURDATE())) as ExpiresOn  FROM biac.vehicle_pollution_tbl  WHERE pollution_validity BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL '" + ExpDate + "' DAY) and vendor_id= '" + VendorDt.getVendorID() + "' " , "VehicleDocumentStatusmapping").getResultList();
					 }
				 }	
				 else if(DocType == 2)
				 {
					 if(ExpDate==0)
					 {
					 docResult=this.em.createNativeQuery("select vendor_id as VendorID ,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_roadtax_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(roadtax_validity,CURDATE())) as ExpiresOn  FROM biac.vehicle_roadtax_tbl  WHERE roadtax_validity <= NOW() and vendor_id='" + VendorDt.getVendorID() + "' " , "VehicleDocumentStatusmapping").getResultList();
					 }
					 else
					 {
						 docResult=this.em.createNativeQuery("select vendor_id as VendorID ,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_roadtax_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(roadtax_validity,CURDATE())) as ExpiresOn  FROM biac.vehicle_roadtax_tbl  WHERE roadtax_validity BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL '" + ExpDate + "' DAY) and vendor_id='" + VendorDt.getVendorID() + "' " , "VehicleDocumentStatusmapping").getResultList(); 
					 }
				 }	
				 else 
				 {
					 if(ExpDate==0)
					 {
					 docResult=this.em.createNativeQuery("select vendor_id as VendorID,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_insurance_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(insurance_valid_upto,CURDATE())) as ExpiresOn  FROM biac.vehicle_insurance_tbl  WHERE insurance_valid_upto <= NOW() and vendor_id= '" + VendorDt.getVendorID() + "' " , "VehicleDocumentStatusmapping").getResultList();
					 }
					 else
					 {
						 docResult=this.em.createNativeQuery("select vendor_id as VendorID,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_insurance_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(insurance_valid_upto,CURDATE())) as ExpiresOn  FROM biac.vehicle_insurance_tbl  WHERE insurance_valid_upto BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL '" + ExpDate + "' DAY) and vendor_id= '" + VendorDt.getVendorID() + "' " , "VehicleDocumentStatusmapping").getResultList();
					 }
					 
				 }	
			 }
			 else
			 {
			 
			 if(DocType == 5)
			 {
			 docResult=this.em.createNativeQuery("select vendor_id as VendorID ,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_fitness_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(fitness_validity,CURDATE())) as ExpiresOn  FROM biac.vehicle_fitness_tbl  WHERE fitness_validity BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL '" + ExpDate + "' DAY)  and  vendor_id='" + VendorDt.getVendorID() + "'" , "VehicleDocumentStatusmapping").getResultList();
			 }
			 else if(DocType == 4)
			 {
				 docResult=this.em.createNativeQuery("select vendor_id as VendorID ,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_fitness_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(fitness_validity,CURDATE())) as ExpiresOn  FROM biac.vehicle_fitness_tbl  WHERE fitness_validity BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL '" + ExpDate + "' DAY)  and  vendor_id='" + VendorDt.getVendorID() + "'" , "VehicleDocumentStatusmapping").getResultList();
			 }	
			 else if(DocType == 3)
			 {
				 docResult=this.em.createNativeQuery("select vendor_id as VendorID ,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_pollution_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(pollution_validity,CURDATE())) as ExpiresOn  FROM biac.vehicle_pollution_tbl  WHERE pollution_validity BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL '" + ExpDate + "' DAY)  and  vendor_id='" + VendorDt.getVendorID() + "'" , "VehicleDocumentStatusmapping").getResultList();
			 }	
			 else if(DocType == 2)
			 {
				 docResult=this.em.createNativeQuery("select vendor_id as VendorID ,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_roadtax_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(roadtax_validity,CURDATE())) as ExpiresOn  FROM biac.vehicle_roadtax_tbl  WHERE roadtax_validity BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL '" + ExpDate + "' DAY)  and  vendor_id='" + VendorDt.getVendorID() + "'" , "VehicleDocumentStatusmapping").getResultList();
			 }	
			 else 
			 {
				 docResult=this.em.createNativeQuery("select vendor_id as VendorID,vehiclereg_id as vehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= biac.vehicle_insurance_tbl.vehiclereg_id) as vehicleRegNo , '' as Remarks, (select datediff(insurance_valid_upto,CURDATE())) as ExpiresOn  FROM biac.vehicle_insurance_tbl  WHERE insurance_valid_upto BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL '" + ExpDate + "' DAY)  and  vendor_id='" + VendorDt.getVendorID() + "'" , "VehicleDocumentStatusmapping").getResultList();
			 }	
			 }
			 MVehcileDocSt Docst= new MVehcileDocSt();
			
			 Docst.setVendorID(VendorDt.getVendorID());
			 Docst.setVendorName(VendorDt.getVendorName());
			 Docst.setVehicleDocumentDetails(docResult);
			 vehicleDocObj.add(Docst);
			
			 
		 }
			return vehicleDocObj;
	}
	
	//@Override
	// public List<MRAGStatusDt> RagStatus(){
		
        
		
		// List<MRAGStatusDt>  results = this.em.createNativeQuery("SELECT vb.contractor_id as VendorID, vb.firmname as VendorName, (select count(*) from vehiclereg_tbl where vendor_id= vb.contractor_id) as NoofBusses, 70 as RagStatusPresent  FROM biac.contract_agency_tbl vb where nature_of_contractwork='BUS TRANSPORT'", "MRAGStatusDtmapping").getResultList();
		
		 
	
		 
		 		
			//return results;
	//}
	
	@Override
	 public List<MRAGStatusDt> RagStatus( Integer Year, String Period,Integer UnitID){
		
       
		
		 //List<MRAGStatusDt>  results = this.em.createNativeQuery("SELECT  distinct vb.contractor_id as VendorID,vb.firmname as VendorName, count(vt.vehicle_reg_no) as NoofBusses,  round((sum(vi.obtained))/(count(vt.vehicle_reg_no))*100) as  RagStatusPresent FROM contract_agency_tbl vb  inner join vehiclereg_tbl vt on vt.vendor_id=vb.contractor_id left join vehicle_inspection_tbl vi on vi.vehiclereg_id=vt.vehiclereg_id  and vi.not_applicable=0 and  vi.year='\"+Year+\"' and vi.period='\"+Period+\"' and vb.nature_of_contractwork='BUS TRANSPORT' group by vb.contractor_id order by vb.contractor_id", "MRAGStatusDtmapping").getResultList();
		//List<MRAGStatusDt>  results = this.em.createNativeQuery("SELECT  distinct vb.contractor_id as VendorID,vb.firmname as VendorName, (SELECT count(*) FROM biac.vehiclereg_tbl where vendor_id=vb.contractor_id and unit_id='"+UnitID+"') as NoofBusses,  ifnull(round((sum(vi.obtained))/(SELECT sum( max_marks ) FROM biac.vehicle_inspection_master_tbl)*100),0)  as  RagStatusPresent FROM contract_agency_tbl vb  join vehiclereg_tbl vt on vt.vendor_id=vb.contractor_id and vb.vendor_typemaster_id=2 and vb.unit_id='"+UnitID+"' left join vehicle_inspection_tbl vi on vi.vehiclereg_id=vt.vehiclereg_id  and vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"'  group by vb.contractor_id order by vb.contractor_id", "MRAGStatusDtmapping").getResultList();
		//List<MRAGStatusDt>  results = this.em.createNativeQuery("SELECT   vb.contractor_id as VendorID,vb.firmname as VendorName, (SELECT count(*) FROM biac.vehiclereg_tbl where vendor_id=vb.contractor_id and unit_id='"+UnitID+"') as NoofBusses,  ((SELECT sum(obtained) FROM vehicle_inspection_tbl vi left join  vehiclereg_tbl vr on vi.vehiclereg_id = vr.vehiclereg_id  where vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"' and vr.vendor_id=1  and vr.unit_id='"+UnitID+"')/(SELECT sum( max_marks ) FROM biac.vehicle_inspection_master_tbl)*100)  as  RagStatusPresent FROM contract_agency_tbl vb   join vehiclereg_tbl vt on vt.vendor_id=vb.contractor_id  and vb.vendor_typemaster_id=2 left join vehicle_inspection_tbl vi on vi.vehiclereg_id=vt.vehiclereg_id and vb.vendor_typemaster_id=2  and vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"'   group by vb.contractor_id order by vb.contractor_id" ,"MRAGStatusDtmapping").getResultList();
		
		 
        if(UnitID==7)
		{
			List<MRAGStatusDt>  results = this.em.createNativeQuery("SELECT   vb.contractor_id as VendorID,vb.firmname as VendorName, (SELECT count(*) FROM biac.vehiclereg_tbl where vendor_id=vb.contractor_id and vehicle_type=1) as NoofBusses,  ((SELECT sum(obtained) FROM vehicle_inspection_tbl vi left join  vehiclereg_tbl vr on vi.vehiclereg_id = vr.vehiclereg_id  where vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"' and vr.vendor_id=1 )/(SELECT sum( max_marks ) FROM biac.vehicle_inspection_master_tbl)*100)  as  RagStatusPresent FROM contract_agency_tbl vb   join vehiclereg_tbl vt on vt.vendor_id=vb.contractor_id  and vb.vendor_typemaster_id=2 left join vehicle_inspection_tbl vi on vi.vehiclereg_id=vt.vehiclereg_id and vb.vendor_typemaster_id=2  and vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"'   group by vb.contractor_id order by vb.contractor_id" ,"MRAGStatusDtmapping").getResultList();
			return results;
		}
		else if(UnitID==41)
		{
		List<MRAGStatusDt>  results = this.em.createNativeQuery("SELECT   vb.contractor_id as VendorID,vb.firmname as VendorName, (SELECT count(*) FROM biac.vehiclereg_tbl where vendor_id=vb.contractor_id and vehicle_type=1 ) as NoofBusses,  ((SELECT sum(obtained) FROM vehicle_inspection_tbl vi left join  vehiclereg_tbl vr on vi.vehiclereg_id = vr.vehiclereg_id  where vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"' and vr.vendor_id=1 )/(SELECT sum( max_marks ) FROM biac.vehicle_inspection_master_tbl)*100)  as  RagStatusPresent FROM contract_agency_tbl vb   join vehiclereg_tbl vt on vt.vendor_id=vb.contractor_id  and vb.vendor_typemaster_id=2 left join vehicle_inspection_tbl vi on vi.vehiclereg_id=vt.vehiclereg_id and vb.vendor_typemaster_id=2  and vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"'   group by vb.contractor_id order by vb.contractor_id" ,"MRAGStatusDtmapping").getResultList();
		return results;
		}
		else
		{
			List<MRAGStatusDt>  results = this.em.createNativeQuery("SELECT   vb.contractor_id as VendorID,vb.firmname as VendorName, (SELECT count(*) FROM biac.vehiclereg_tbl where vendor_id=vb.contractor_id and unit_id='"+UnitID+"' and vehicle_type=1) as NoofBusses,  ((SELECT sum(obtained) FROM vehicle_inspection_tbl vi left join  vehiclereg_tbl vr on vi.vehiclereg_id = vr.vehiclereg_id  where vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"' and vr.vendor_id=1  and vr.unit_id='"+UnitID+"')/(SELECT sum( max_marks ) FROM biac.vehicle_inspection_master_tbl)*100)  as  RagStatusPresent FROM contract_agency_tbl vb   join vehiclereg_tbl vt on vt.vendor_id=vb.contractor_id  and vb.vendor_typemaster_id=2 left join vehicle_inspection_tbl vi on vi.vehiclereg_id=vt.vehiclereg_id and vb.vendor_typemaster_id=2  and vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"'   group by vb.contractor_id order by vb.contractor_id" ,"MRAGStatusDtmapping").getResultList();
			
			return results;
		}

		 
		 		
			
	}
	
	@Override
	 public List<MRAGStatusDt> RagStatusByUnit( Integer Year, String Period){
		
      
		
		 //List<MRAGStatusDt>  results = this.em.createNativeQuery("SELECT  distinct vb.contractor_id as VendorID,vb.firmname as VendorName, count(vt.vehicle_reg_no) as NoofBusses,  round((sum(vi.obtained))/(count(vt.vehicle_reg_no))*100) as  RagStatusPresent FROM contract_agency_tbl vb  inner join vehiclereg_tbl vt on vt.vendor_id=vb.contractor_id left join vehicle_inspection_tbl vi on vi.vehiclereg_id=vt.vehiclereg_id  and vi.not_applicable=0 and  vi.year='\"+Year+\"' and vi.period='\"+Period+\"' and vb.nature_of_contractwork='BUS TRANSPORT' group by vb.contractor_id order by vb.contractor_id", "MRAGStatusDtmapping").getResultList();
		//List<MRAGStatusDt>  results = this.em.createNativeQuery("SELECT  distinct vb.contractor_id as VendorID,vb.firmname as VendorName, (SELECT count(*) FROM biac.vehiclereg_tbl where vendor_id=vb.contractor_id and unit_id='"+UnitID+"') as NoofBusses,  ifnull(round((sum(vi.obtained))/(SELECT sum( max_marks ) FROM biac.vehicle_inspection_master_tbl)*100),0)  as  RagStatusPresent FROM contract_agency_tbl vb  join vehiclereg_tbl vt on vt.vendor_id=vb.contractor_id and vb.vendor_typemaster_id=2 and vb.unit_id='"+UnitID+"' left join vehicle_inspection_tbl vi on vi.vehiclereg_id=vt.vehiclereg_id  and vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"'  group by vb.contractor_id order by vb.contractor_id", "MRAGStatusDtmapping").getResultList();
		//List<MRAGStatusDt>  results = this.em.createNativeQuery("SELECT   vb.contractor_id as VendorID,vb.firmname as VendorName, (SELECT count(*) FROM biac.vehiclereg_tbl where vendor_id=vb.contractor_id and unit_id='"+UnitID+"') as NoofBusses,  ((SELECT sum(obtained) FROM vehicle_inspection_tbl vi left join  vehiclereg_tbl vr on vi.vehiclereg_id = vr.vehiclereg_id  where vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"' and vr.vendor_id=1  and vr.unit_id='"+UnitID+"')/(SELECT sum( max_marks ) FROM biac.vehicle_inspection_master_tbl)*100)  as  RagStatusPresent FROM contract_agency_tbl vb   join vehiclereg_tbl vt on vt.vendor_id=vb.contractor_id  and vb.vendor_typemaster_id=2 left join vehicle_inspection_tbl vi on vi.vehiclereg_id=vt.vehiclereg_id and vb.vendor_typemaster_id=2  and vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"'   group by vb.contractor_id order by vb.contractor_id" ,"MRAGStatusDtmapping").getResultList();
		
		 
      
			List<MRAGStatusDt>  results = this.em.createNativeQuery("SELECT vb.organization_id as VendorID,vb.org_code as VendorName, (SELECT count(*) FROM biac.vehiclereg_tbl where unit_id=vb.organization_id and vehicle_type=1) as NoofBusses,  ((SELECT sum(obtained) FROM vehicle_inspection_tbl vi left join  vehiclereg_tbl vr on vi.vehiclereg_id = vr.vehiclereg_id  where vi.not_applicable=1 and  vi.year='"+Year+"' and vi.period='"+Period+"' and vr.unit_id=1 )/(SELECT sum( max_marks ) FROM biac.vehicle_inspection_master_tbl)*100)  as  RagStatusPresent FROM organization_tbl vb   join vehiclereg_tbl vt on vt.unit_id=vb.organization_id   left join vehicle_inspection_tbl vi on vi.vehiclereg_id=vt.vehiclereg_id  and vi.not_applicable=1 and  vi.year='"+Year+"' and vi.period='"+Period+"' group by vb.organization_id order by vb.organization_id" ,"MRAGStatusDtmapping").getResultList();
			
			return results;
		

		 
		 		
			
	}
	
	@Override
	 public MRAGSplitList RagStatusByUnitRGB( Integer Year, String Period,Integer UnitID){
		
     
		
		//clereg_id and vb.vendor_typemaster_id=2  and vi.not_applicable=0 and  vi.year='"+Year+"' and vi.period='"+Period+"'   group by vb.contractor_id order by vb.contractor_id" ,"MRAGStatusDtmapping").getResultList();
		
		MRAGSplitList resultlist = new MRAGSplitList(); 
     
			List<MRAGPrecen>  results = this.em.createNativeQuery("SELECT vr.vehiclereg_id as VegregID, vr.vehicle_reg_no as VehicleRegNo, vr.manufacture as Manfacture, (select org_code from organization_tbl where organization_id=vr.unit_id ) as UnitName,vr.unit_id as UnitID, ((sum(vi.obtained))/sum((select max_marks from vehicle_inspection_master_tbl where inspection_master_id=vi.inspection_master_id ))*100) as Precentage FROM biac.vehicle_inspection_tbl vi left join vehiclereg_tbl vr on vi.vehiclereg_id=vr.vehiclereg_id where vi.period='"+Period+"' and vi.year='"+Year+"' and vi.not_applicable=0 and vr.unit_id='"+UnitID+"' group by vr.vehiclereg_id" ,"MRAGPrecentagemapping").getResultList();
			
			List<MRAGPrecen> res40= results.stream().filter(rgb->rgb.getPrecentage()>=0&& rgb.getPrecentage()<=40).collect(Collectors.toList());
			
			List<MRAGPrecen> res60= results.stream().filter(rgb->rgb.getPrecentage()>40&&rgb.getPrecentage()<=80).collect(Collectors.toList());
			
			List<MRAGPrecen> res80= results.stream().filter(rgb->rgb.getPrecentage()>80).collect(Collectors.toList());
			
			resultlist.setGreen(res80);
			resultlist.setAmbergran(res60);
			resultlist.setRed(res40);
			
			return resultlist;
		

		 
		 		
			
	}
	
	@Override
	 public MRAGSplitList RagStatusByVendorRGB( Integer Year, String Period,Integer VendorId){
		
    
		MRAGSplitList resultlist = new MRAGSplitList(); 
    
			List<MRAGPrecen>  results = this.em.createNativeQuery("SELECT vr.vehiclereg_id as VegregID, vr.vehicle_reg_no as VehicleRegNo, vr.manufacture as Manfacture, (select org_code from organization_tbl where organization_id=vr.unit_id ) as UnitName,vr.unit_id as UnitID, ((sum(vi.obtained))/sum((select max_marks from vehicle_inspection_master_tbl where inspection_master_id=vi.inspection_master_id ))*100) as Precentage FROM biac.vehicle_inspection_tbl vi left join vehiclereg_tbl vr on vi.vehiclereg_id=vr.vehiclereg_id where vi.period='"+Period+"' and vi.year='"+Year+"' and vi.not_applicable=0 and vr.vendor_id='"+VendorId+"' group by vr.vehiclereg_id" ,"MRAGPrecentagemapping").getResultList();
			
            List<MRAGPrecen> res40= results.stream().filter(rgb->rgb.getPrecentage()>=0&& rgb.getPrecentage()<=40).collect(Collectors.toList());
			
			List<MRAGPrecen> res60= results.stream().filter(rgb->rgb.getPrecentage()>40&&rgb.getPrecentage()<=80).collect(Collectors.toList());
			
			List<MRAGPrecen> res80= results.stream().filter(rgb->rgb.getPrecentage()>80).collect(Collectors.toList());
			
			resultlist.setGreen(res80);
			resultlist.setAmbergran(res60);
			resultlist.setRed(res40);
			
			return resultlist;
		

		 
		 		
			
	}
	
	
	@Override
	 public List<MRAGVehicleDt> RagStatusVendorWise(Integer VendorId,Integer UnitID){
		
		 if(UnitID==7)
			{
				List<MRAGVehicleDt>  results = this.em.createNativeQuery("select vehiclereg_id as RouteID, vehicle_reg_no as RegistrationNumber, manufacture as Model , vr.unit_id as UnitID ,'' as RouteNo ,(select org_code from organization_tbl where organization_id= vr.unit_id) as UnitName from vehiclereg_tbl vr  where vendor_id='"+VendorId+"' ", "MRAGVehicleDtmapping").getResultList();

				return results;
			}
			else if(UnitID==41)
			{
			List<MRAGVehicleDt>  results = this.em.createNativeQuery("select vehiclereg_id as RouteID, vehicle_reg_no as RegistrationNumber, manufacture as Model , vr.unit_id as UnitID ,'' as RouteNo ,(select org_code from organization_tbl where organization_id= vr.unit_id) as UnitName from vehiclereg_tbl vr  where vendor_id='"+VendorId+"'", "MRAGVehicleDtmapping").getResultList();

			return results;
			}
			else
			{
				List<MRAGVehicleDt>  results = this.em.createNativeQuery("select vehiclereg_id as RouteID, vehicle_reg_no as RegistrationNumber, manufacture as Model , vr.unit_id as UnitID ,'' as RouteNo ,(select org_code from organization_tbl where organization_id= vr.unit_id) as UnitName from vehiclereg_tbl vr  where vendor_id='"+VendorId+"'  and  vr.unit_id='"+UnitID+"'", "MRAGVehicleDtmapping").getResultList();

				
				return results;
			}

	}
	
	@Override
	 public List<MParameterDetails> RagStatusVehicleWise(Integer Year , String  Period,Integer VehregID){
		
		//List<MRAGVehicleDt> list = new ArrayList<MRAGVehicleDt>();
		 	
		List<MParameterDetails>  results = this.em.createNativeQuery("select  distinct vp.parameter_parent_id as ParameterId, vp.parameter_parent_name as ParameterName, sum(vim.max_marks) as TotalPoints, (sum(vi.obtained)) as ObtainedPoints, round( (sum(vi.obtained))/(sum(vim.max_marks))*100) as RagPresentage from vehicle_parameters_tbl vp left join vehicle_inspection_master_tbl vim on vim.parameter_parent_id=vp.parameter_parent_id left join vehicle_inspection_tbl vi on vi.inspection_master_id=vim.inspection_master_id and vi.year='"+Year+"' and vi.period='"+Period+"' and vi.vehiclereg_id='"+VehregID+"' group by vp.parameter_parent_id","MParameterDetailsmapping").getResultList();
		
		 		
			return results;
	}

	
	@Override
	 public List<MVehicleParameter> RagStatusParamaterWise(Integer Year , String  Period,Integer VehregID,Integer PaParentID){
		
		//List<MRAGVehicleDt> list = new ArrayList<MRAGVehicleDt>();
		 	
		List<MVehicleParameter>  results = this.em.createNativeQuery("select  vim.parameter_parent_name as ParameterName,vim.max_marks as MaxScore ,vi.obtained as Obtained,vi.remarks as Remarks,vi.not_applicable as notapplicable from vehicle_inspection_tbl vi inner join vehicle_inspection_master_tbl vim on vim.inspection_master_id= vi.inspection_master_id and vim.parameter_parent_id='"+PaParentID+"' and vi.year='"+Year+"' and vi.period='"+Period+"' and vi.vehiclereg_id='"+VehregID+"'","MVehicleParametermapping").getResultList();
		
		 		
			return results;
	}

	@Override
	public List<MVehicleStatusReportDaily> getAllDailyReport(Date shiftDate, int UnitID) {
		
		 List<MVehicleStatusReportDaily>  results = this.em.createNativeQuery("", "MVehicleStatusReportDailymapping").getResultList();
		 
	 		
			return results;
	}

	@Override
	public List<MVehicleWiseStatusReport> getAllVehicleWiseReport(Date fromDate, Date toDate, String RouteNo) {
	
		List<MVehicleWiseStatusReport>  results = this.em.createNativeQuery("", "MVehicleWiseStatusReportmapping").getResultList();
		 
	 		
			return results;
	}

	@Override
	public Object getAllShiftA(String fromDate,String FromTime,String ToTime,int entry) {
	
		if(entry == 1) {
		
		Object  results = this.em.createNativeQuery("select (select count(*)\r\n" + 
				" from tbl_employees where e_visitor_disable=0 and t_position=\"BUS\" and t_fax=1 ) as TotalVehicles , (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader= 3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') as `InAndOut`, ( (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and  id_reader= 3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' )/(select count(*)\r\n" + 
				" from tbl_employees where e_visitor_disable=0 and t_position=\"BUS\" and t_fax=1 )*100) as InAndOutPercentage", "MShiftAVehicleStatusReportmapping").getSingleResult();
		 
		return results;
	}
		else {
			
			Object  results = this.em.createNativeQuery("select (select count(*)\r\n" + 
					" from tbl_employees where e_visitor_disable=0 and t_position=\"BUS\" and t_fax=1) as TotalVehicles , (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader != 3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') as `InAndOut`, ( (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and  id_reader != 3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' )/(select count(*)\r\n" + 
					" from tbl_employees where e_visitor_disable=0 and t_position=\"BUS\" and t_fax=1)*100) as InAndOutPercentage", "MShiftAVehicleStatusReportmapping").getSingleResult();
			 
			return results;
			
		}
	}
	
	@Override
	public Object getAllShiftAManually(String fromDate,String FromTime,String ToTime,int entry,int Shift) {
	
		if(entry == 1) {
		
		//Object  results = this.em.createNativeQuery("select (select count(*)\r\n" + 
			//	" from tbl_employees where e_visitor_disable=0 and t_position=\"BUS\" and t_fax=1 ) as TotalVehicles , (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader= 3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') as `InAndOut`, ( (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and  id_reader= 3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' )/(select count(*)\r\n" + 
			//	" from tbl_employees where e_visitor_disable=0 and t_position=\"BUS\" and t_fax=1 )*100) as InAndOutPercentage", "MShiftAVehicleStatusReportmapping").getSingleResult();
		 
		//return results;
		
		Object  results = this.em.createNativeQuery("select( select count(*) from route_master_tbl rm where rm.is_active=1 and NOT EXISTS \r\n"
				+ "( select 1 from revised_routes_tbl rv where rv.route_id=rm.route_id and rv.revised_date='"+fromDate+"' and rv.shift_id="+Shift+") ) as TotalVehicles,\r\n"
				+ "(select count(*) from route_trans_tbl rt left join route_master_tbl rm on rt.route_id=rm.route_id \r\n"
				+ "where  rt.trans_datetime like '"+fromDate+"%' and rt.id_reader='1' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' \r\n"
				+ "and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') as InAndOut,\r\n"
				+ "(select((InAndOut)/(TotalVehicles))*100 ) as InAndOutPercentage", "MShiftAVehicleStatusReportmapping").getSingleResult();
		 
		return results;
	}
		else {
			
			Object  results = this.em.createNativeQuery("select( select count(*) from route_master_tbl rm where rm.is_active=1 and NOT EXISTS \\r\\n\"\r\n"
					+ "				+ \"( select 1 from revised_routes_tbl rv where rv.route_id=rm.route_id and rv.revised_date='"+fromDate+"' and rv.shift_id="+Shift+") ) as TotalVehicles,\\r\\n\"\r\n"
					+ "				+ \"(select count(*) from route_trans_tbl rt left join route_master_tbl rm on rt.route_id=rm.route_id \\r\\n\"\r\n"
					+ "				+ \"where  rt.trans_datetime like '"+fromDate+"%' and rt.id_reader='2' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' \\r\\n\"\r\n"
					+ "				+ \"and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') as InAndOut,\\r\\n\"\r\n"
					+ "				+ \"(select((InAndOut)/(TotalVehicles))*100 ) as InAndOutPercentage", "MShiftAVehicleStatusReportmapping").getSingleResult();
			 
			return results;
			
		}
	}
	
	@Override
	public List<MshiftWiseVehicleStatusReport> getAllShiftWiseReport(String fromDate,String FromTime,String ToTime,int entry) {

		if(entry == 1) {
			
		
		List<MshiftWiseVehicleStatusReport>  results = this.em.createNativeQuery("select td.t_desc_department as UnitName,(select count(*) from tbl_employees where id_department= td. id_department and e_visitor_disable=0 and t_position=\"BUS\" and t_fax=1) as TotalVehicles , (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader=3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and  tee.id_department=td.id_department) as `InAndOut`, ( (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader=3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and  tee.id_department=td.id_department)/(select count(*) from tbl_employees where id_department= td. id_department and t_position=\"BUS\" and t_fax=1)*100) as InAndOutPercentage   from  tbl_department td where td.isType=1  ", "MshiftWiseVehicleStatusReportmapping").getResultList();
		           
 		
		return results;
		}
		
		else {
			List<MshiftWiseVehicleStatusReport>  results = this.em.createNativeQuery("select td.t_desc_department as UnitName,(select count(*) from tbl_employees where id_department= td. id_department and e_visitor_disable=0 and t_position=\"BUS\" and t_fax=1) as TotalVehicles , (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader=3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and  tee.id_department=td.id_department) as `InAndOut`, ( (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader!=3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and  tee.id_department=td.id_department)/(select count(*) from tbl_employees where id_department= td. id_department and t_position=\"BUS\" and t_fax=1)*100) as InAndOutPercentage   from  tbl_department td where td.isType=1  ", "MshiftWiseVehicleStatusReportmapping").getResultList();
			           
	 		
			return results;
		}
	}
	
	@Override
	public List<MShiftAVehicleStatusReportModel> getAllShiftWiseReportManually(String fromDate,String FromTime,String ToTime,int entry,int Shift) {

		List<MShiftAVehicleStatusReportModel> results =  new ArrayList<MShiftAVehicleStatusReportModel>(); 
		//List<MshiftWiseVehicleStatusReport>  results = this.em.createNativeQuery("select distinct og.org_code as UnitName, (select count(*) from route_master_tbl rm where unid_id= og.organization_id and is_active=1 ) as TotalVehicles,(select count(*) from route_trans_tbl where route_id=rm.route_id and  trans_datetime like '"+fromDate+"%' and id_reader='1' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') as InAndOut ,IFNULL(( ((select count(*) from route_trans_tbl where route_id=rm.route_id and  trans_datetime like '"+fromDate+"%' and id_reader='1' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"')/(select count(*) from route_master_tbl rm where unid_id= og.organization_id and is_active=1 ))*100),0) as InAndOutPercentage  from organization_tbl og left join route_master_tbl rm on og.organization_id=rm.unid_id where og.org_status=1  ", "MshiftWiseVehicleStatusReportmapping").getResultList();
		           
			List<MshiftWiseVehicleStatusReportMan>  dt = this.em.createNativeQuery("select organization_id as UnitID, ot.org_code as UnitName ,\r\n"
					+ "       (select count(*)\r\n"
					+ " from route_master_tbl rm where rm.is_active=1 and rm.unid_id=ot.organization_id and  NOT EXISTS \r\n"
					+ "					( select 1 from revised_routes_tbl rv where rv.route_id=rm.route_id and rv.revised_date='"+fromDate+"' and rv.shift_id="+Shift+" ) ) as TotalVehicles\r\n"
					+ "       from organization_tbl ot inner join  biac.route_master_tbl rm  on ot.organization_id=rm.unid_id  \r\n"
					+ "       group by ot.organization_id order by ot.organization_id ", "MshiftWiseVehicleStatusReportmappingMan").getResultList();
		
		
			 for(MshiftWiseVehicleStatusReportMan unitmst : dt ) 
			 {
				 MShiftAVehicleStatusReportModel mm= new MShiftAVehicleStatusReportModel();
				 mm.setUnitName(unitmst.getUnitname());
				 mm.setTotalVehicles(unitmst.getTotalVehicles());
				// System.out.println(unitmst.getUnitID());
				 BigInteger rowCnt2= (BigInteger) this.em.createNativeQuery("select count(*) from route_trans_tbl rt left join route_master_tbl rm on rt.route_id=rm.route_id \r\n"
				 		+ "where  rt.trans_datetime like '"+fromDate+"%' and rt.id_reader='"+entry+"' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' \r\n"
				 		+ "and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and rm.unid_id="+unitmst.getUnitID()+"").getSingleResult();
				 mm.setInAndOut(rowCnt2.intValue());
				 //System.out.println(rowCnt2.intValue());
				 //System.out.println(unitmst.getTotalVehicles());
				 if(unitmst.getTotalVehicles()!=0)
				 {
					 //System.out.println("test123");
					 //double result = rowCnt2.intValue()/unitmst.getTotalVehicles();
					 //result = result * 100;
					 float percentage = (rowCnt2.intValue() * 100/ unitmst.getTotalVehicles());
					//float percent_normal = rowCnt2.intValue() / unitmst.getTotalVehicles();
					 //float percent_normal*=100;
				  mm.setInAndOutPercentage(percentage);
				 //System.out.println(percentage);
				 }
				 else
				 {
					 mm.setInAndOutPercentage(0);
					 //System.out.println("test");
				 }
				 
			 			
				 results.add(mm);
		
	 		
			
		}
			 return results;
	}

	@Override
	public List<MVehicleEntryExitStatusReport> getEntryExit(String fromDate,String FromTime,String ToTime,int entry,int limit) {

		if(entry == 1) {
		
		List<MVehicleEntryExitStatusReport>  results = this.em.createNativeQuery("select  DISTINCT id_emp_num as EmpID ,remarks, te.id_auto_events as Id, 'IN' as status , (select t_desc_department from tbl_department where id_department=tee.id_department ) as UnitName ,tee.t_first_name as VehicleNumber,tee.t_last_name as RouteNo, date_format(str_to_date(te.dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') as InAndOutTime from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num  where te.dt_event_real like '"+fromDate+"%'  and id_reader=3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' order by te.id_auto_events desc limit "+limit+"", "MVehicleEntryExitStatusReportmapping").getResultList();
		 
 		
		return results;
		}
		
		else {
			List<MVehicleEntryExitStatusReport>  results = this.em.createNativeQuery("select  DISTINCT id_emp_num as EmpID ,remarks,te.id_auto_events as Id,'OUT' as status , (select t_desc_department from tbl_department where id_department=tee.id_department ) as UnitName ,tee.t_first_name as VehicleNumber,tee.t_last_name as RouteNo, date_format(str_to_date(te.dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') as InAndOutTime from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num  where te.dt_event_real like '"+fromDate+"%'  and  id_reader !=3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' order by te.id_auto_events desc limit "+limit+"", "MVehicleEntryExitStatusReportmapping").getResultList();
			 
	 		
			return results;
			
		}
	}
	
	@Override
	public List<MVehicleEntryExitStatusReport> getEntryExitManually(String fromDate,String FromTime,String ToTime,int entry,int limit) {

		if(entry == 1) {
		
		List<MVehicleEntryExitStatusReport>  results = this.em.createNativeQuery("select rt.route_trans_id as Id,'' as EmpID,'' as remarks, 'IN' as status ,'' as VehicleNumber, (select org_code from organization_tbl where organization_id=rm.unid_id ) as UnitName ,rm.route_code as RouteNo, date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') as InAndOutTime from route_trans_tbl rt inner join route_master_tbl rm on rm.route_id=rt.route_id  where rt.trans_datetime like '"+fromDate+"%'  and id_reader=1 and date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' order by rt.route_trans_id desc limit "+limit+" ", "MVehicleEntryExitStatusReportmapping").getResultList();
		 
 		
		return results;
		}
		
		else {
			List<MVehicleEntryExitStatusReport>  results = this.em.createNativeQuery("select rt.route_trans_id as Id,'' as EmpID,'' as remarks, 'IN' as status ,'' as VehicleNumber , (select org_code from organization_tbl where organization_id=rm.unid_id ) as UnitName ,rm.route_code as RouteNo, date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') as InAndOutTime from route_trans_tbl rt inner join route_master_tbl rm on rm.route_id=rt.route_id  where rt.trans_datetime like '\"+fromDate+\"%'  and id_reader=2 and date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' order by rt.route_trans_id desc limit "+limit+" ", "MVehicleEntryExitStatusReportmapping").getResultList();
			 
	 		
			return results;
			
		}
	}
	
	@Override
	public List<MVehicleStatusNotAvailableReport> getVehicleStatus(String fromDate,String FromTime,String ToTime,int entry,int limit) {
	
		if(entry == 1) {
		
		List<MVehicleStatusNotAvailableReport>  results = this.em.createNativeQuery("select tee.id_department as DeptID,tee.t_first_name as VehicleNo,tee.t_last_name as RouteNo,tee.i_employee_num as VehicleID\r\n" + 
				" from tbl_employees tee   where  NOT EXISTS (  select 1 from  tbl_events te  where te.id_emp_num=tee.i_employee_num and  te.dt_event_real like '"+fromDate+"%' and id_reader=3 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') and  e_visitor_disable=0 and tee.t_position=\"BUS\" and tee.t_fax=1 limit "+limit+" ", "MVehicleStatusNotAvailableReportmapping").getResultList();
		 
 		
		return results;
		
		}
		else {
		
			List<MVehicleStatusNotAvailableReport>  results = this.em.createNativeQuery("select tee.id_department as DeptID,tee.t_first_name as VehicleNo,tee.t_last_name as RouteNo,tee.i_employee_num as VehicleID from tbl_employees tee  where  NOT EXISTS (  select 1 from  tbl_events te  where te.id_emp_num=tee.i_employee_num and  te.dt_event_real like '"+fromDate+"%' and id_reader !=3 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') and  e_visitor_disable=0 and tee.t_position=\"BUS\" and tee.t_fax=1 limit "+limit+"", "MVehicleStatusNotAvailableReportmapping").getResultList();
			 
	 		
			return results;
		}
	}
	
	@Override
	public List<MVehicleStatusNotAvailableReport> getVehicleStatusManually(String fromDate,String FromTime,String ToTime,int entry,int limit) {
	
		if(entry == 1) {
		
		List<MVehicleStatusNotAvailableReport>  results = this.em.createNativeQuery("select rm.route_id as DeptID,'' as VehicleNo,rm.route_code as RouteNo,rm.route_id as VehicleID  from route_master_tbl rm   where  NOT EXISTS (  select 1 from  route_trans_tbl rt  where rt.route_id=rm.route_id and  rt.trans_datetime like '"+fromDate+"%' and rt.id_reader=1 and date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') limit "+limit+" ", "MVehicleStatusNotAvailableReportmapping").getResultList();
		 
 		
		return results;
		
		}
		else {
		
			List<MVehicleStatusNotAvailableReport>  results = this.em.createNativeQuery("select rm.route_id as DeptID,'' as VehicleNo,rm.route_code as RouteNo,rm.route_id as VehicleID  from route_master_tbl rm   where  NOT EXISTS (  select 1 from  route_trans_tbl rt  where rt.route_id=rm.route_id and  rt.trans_datetime like '"+fromDate+"%' and rt.id_reader=2 and date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') limit "+limit+" ", "MVehicleStatusNotAvailableReportmapping").getResultList();
			 
	 		
			return results;
		}
	}
	
	@Override
	public List<MVehicleStatusNotAvailableReport> getVehicleStatusSpare(String fromDate,String FromTime,String ToTime,int entry,int limit) {
	
		if(entry == 1) {
		
		List<MVehicleStatusNotAvailableReport>  results = this.em.createNativeQuery("select tee.id_department as DeptID,tee.t_first_name as VehicleNo,tee.t_last_name as RouteNo,tee.i_employee_num as VehicleID\r\n" + 
				" from tbl_employees tee   where  NOT EXISTS (select 1 from  tbl_events te  where te.id_emp_num=tee.i_employee_num and  te.dt_event_real like '"+fromDate+"%' and id_reader=3 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') and  e_visitor_disable=0 and tee.t_position=\"BUS\" and tee.t_fax=2 limit "+limit+" ", "MVehicleStatusNotAvailableReportmapping").getResultList();
		 
 		
		return results;
		
		}
		else {
		
			List<MVehicleStatusNotAvailableReport>  results = this.em.createNativeQuery("select tee.id_department as DeptID,tee.t_first_name as VehicleNo,tee.t_last_name as RouteNo,tee.i_employee_num as VehicleID from tbl_employees tee  where  NOT EXISTS (  select 1 from  tbl_events te  where te.id_emp_num=tee.i_employee_num and  te.dt_event_real like '"+fromDate+"%' and id_reader !=3 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') and  e_visitor_disable=0 and tee.t_position=\"BUS\" and tee.t_fax=2 limit "+limit+"", "MVehicleStatusNotAvailableReportmapping").getResultList();
			 
	 		
			return results;
		}
	}
	
	
	@Override
	public List<MShiftReport> getVehicleReport(String fromDate,String FromTime,String ToTime,String InTime,int entry) {
		
		if(entry == 1) {

		List<MShiftReport>  results = this.em.createNativeQuery("select td.t_desc_department as UnitName,(select count(*) from tbl_employees where id_department= td. id_department and e_visitor_disable=0 and t_position=\"BUS\" and t_fax=1) as TotalVehicles ,(select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader=3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and  tee.id_department=td.id_department) as INTransit, (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader=3 and tee.t_position=\"BUS\" and tee.t_fax=1 and  date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+InTime+"' and  tee.id_department=td.id_department) as INCount, ( (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader=3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+InTime+"' and  tee.id_department=td.id_department)/(select count(*)\r\n" + 
				" from tbl_employees where id_department= td. id_department and e_visitor_disable=0 and t_position=\"BUS\" and t_fax=1)*100) as InPercentage   from  tbl_department td where td.isType=1 ", "MShiftReportmapping").getResultList();
		 
 		
		return results;
		
		}
		else {
			List<MShiftReport>  results = this.em.createNativeQuery("select td.t_desc_department as UnitName,(select count(*) from tbl_employees where id_department= td. id_department and e_visitor_disable=0 and t_position=\"BUS\" and t_fax=1) as TotalVehicles ,(select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader !=3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and  tee.id_department=td.id_department) as INTransit, (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader !=3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+InTime+"' and  tee.id_department=td.id_department) as INCount, ( (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader !=3 and tee.t_position=\"BUS\" and tee.t_fax=1 and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+InTime+"' and  tee.id_department=td.id_department)/(select count(*)\r\n" + 
					" from tbl_employees where id_department= td. id_department and e_visitor_disable=0 and t_position=\"BUS\" and t_fax=1)*100) as InPercentage   from  tbl_department td where td.isType=1 ", "MShiftReportmapping").getResultList();
			 
	 		
			return results;
		}
	}
	
	@Override
	public List<MShiftReportModel> getVehicleReportManually(String fromDate,String FromTime,String ToTime,String InTime,String InTotime,int entry, int Shift) {
		
		List<MShiftReportModel> results =  new ArrayList<MShiftReportModel>(); 
		//List<MshiftWiseVehicleStatusReport>  results = this.em.createNativeQuery("select distinct og.org_code as UnitName, (select count(*) from route_master_tbl rm where unid_id= og.organization_id and is_active=1 ) as TotalVehicles,(select count(*) from route_trans_tbl where route_id=rm.route_id and  trans_datetime like '"+fromDate+"%' and id_reader='1' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') as InAndOut ,IFNULL(( ((select count(*) from route_trans_tbl where route_id=rm.route_id and  trans_datetime like '"+fromDate+"%' and id_reader='1' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"')/(select count(*) from route_master_tbl rm where unid_id= og.organization_id and is_active=1 ))*100),0) as InAndOutPercentage  from organization_tbl og left join route_master_tbl rm on og.organization_id=rm.unid_id where og.org_status=1  ", "MshiftWiseVehicleStatusReportmapping").getResultList();
		           
			List<MshiftWiseVehicleStatusReportMan>  dt = this.em.createNativeQuery("select organization_id as UnitID, ot.org_code as UnitName ,\r\n"
					+ "       (select count(*)\r\n"
					+ " from route_master_tbl rm where rm.is_active=1 and rm.unid_id=ot.organization_id and  NOT EXISTS \r\n"
					+ "					( select 1 from revised_routes_tbl rv where rv.route_id=rm.route_id and rv.revised_date='"+fromDate+"' and rv.shift_id="+Shift+" ) ) as TotalVehicles\r\n"
					+ "       from organization_tbl ot inner join  biac.route_master_tbl rm  on ot.organization_id=rm.unid_id  \r\n"
					+ "       group by ot.organization_id order by ot.organization_id ", "MshiftWiseVehicleStatusReportmappingMan").getResultList();
		
			
			 for(MshiftWiseVehicleStatusReportMan unitmst : dt ) 
			 {
				 MShiftReportModel mm= new MShiftReportModel();
				 mm.setUnitName(unitmst.getUnitname());
				 mm.setTotalVehicles(unitmst.getTotalVehicles());
				// System.out.println(unitmst.getUnitID());
				 BigInteger rowCnt2= (BigInteger) this.em.createNativeQuery("select count(*) from route_trans_tbl rt left join route_master_tbl rm on rt.route_id=rm.route_id \r\n"
				 		+ "where  rt.trans_datetime like '"+fromDate+"%' and rt.id_reader='"+entry+"' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' \r\n"
				 		+ "and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+InTotime+"' and rm.unid_id="+unitmst.getUnitID()+"").getSingleResult();
				 
				 BigInteger rowCnt3= (BigInteger) this.em.createNativeQuery("select count(*) from route_trans_tbl rt left join route_master_tbl rm on rt.route_id=rm.route_id \r\n"
					 		+ "where  rt.trans_datetime like '"+fromDate+"%' and rt.id_reader='"+entry+"' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' \r\n"
					 		+ "and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+InTime+"' and rm.unid_id="+unitmst.getUnitID()+"").getSingleResult();
				 mm.setINTransit(rowCnt2.intValue());
				 mm.setINCount(rowCnt3.intValue());
				 //System.out.println(rowCnt2.intValue());
				 //System.out.println(unitmst.getTotalVehicles());
				 if(unitmst.getTotalVehicles()!=0)
				 {
					 //System.out.println(unitmst.getTotalVehicles());
					 //double result = rowCnt2.intValue()/unitmst.getTotalVehicles();
					 //result = result * 100;
					 float percentage = (mm.getINCount() * 100/ mm.getTotalVehicles());
					//float percent_normal = rowCnt2.intValue() / unitmst.getTotalVehicles();
					 //float percent_normal*=100;
				  mm.setInPercentage(percentage);
				 //System.out.println(percentage);
				 }
				 else
				 {
					 System.out.println(unitmst.getTotalVehicles());
					 mm.setInPercentage(0);
					 //System.out.println("test");
				 }
				 
			 			
				 results.add(mm);
		
	 		
			
		}
			
			
		
		return results;
	}

	@Override
	public List<MUnitRouteRequest> getUnitNameAndRouteNoReport(String fromDate, String FromTime, String ToTime,int entry) {
		
		if(entry == 1) {

		List<MUnitRouteRequest>  results = this.em.createNativeQuery("select td.t_desc_department as UnitName,(select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and  e_visitor_disable=0 and id_reader=3 and tee.t_position=\"BUS\"  and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>'"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and  tee.id_department=td.id_department) as INCount,(select GROUP_CONCAT(DISTINCT  tee.t_last_name) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and  e_visitor_disable=0 and id_reader=3 and tee.t_position=\"BUS\" and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>'"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and  tee.id_department=td.id_department) as RouteNumbers,( (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader=3 and tee.t_position=\"BUS\" and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>'"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and tee.id_department=td.id_department)/(select count(*)\r\n" + 
				"\r\n" + 
				"from tbl_employees where id_department= td. id_department and e_visitor_disable=0 and t_position=\"BUS\")*100) as InPrecentage from  tbl_department td where td.isType=1  ", "MUnitRouteRequestmapping").getResultList();
		 
 		
		return results;
		
		}
		else {
			List<MUnitRouteRequest>  results = this.em.createNativeQuery("select td.t_desc_department as UnitName,(select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and  e_visitor_disable=0 and id_reader !=3 and tee.t_position=\"BUS\" and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>'"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and  tee.id_department=td.id_department) as INCount,(select GROUP_CONCAT(DISTINCT  tee.t_last_name) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and  e_visitor_disable=0 and id_reader !=3 and tee.t_position=\"BUS\" and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>'"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and  tee.id_department=td.id_department) as RouteNumbers,( (select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and e_visitor_disable=0 and id_reader !=3 and tee.t_position=\"BUS\" and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s')>'"+FromTime+"' and date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and tee.id_department=td.id_department)/(select count(*)\r\n" + 
					"\r\n" + 
					"from tbl_employees where id_department= td. id_department and e_visitor_disable=0 and t_position=\"BUS\")*100) as InPrecentage from  tbl_department td where td.isType=1 ", "MUnitRouteRequestmapping").getResultList();
				 
	 		
			return results;
		}
	}
	
	@Override
	public List<MUnitRouteRequestModel> getUnitNameAndRouteNoReportManually(String fromDate, String FromTime, String ToTime,int entry, int Shift) {
		
		List<MUnitRouteRequestModel> results =  new ArrayList<MUnitRouteRequestModel>(); 
		//List<MshiftWiseVehicleStatusReport>  results = this.em.createNativeQuery("select distinct og.org_code as UnitName, (select count(*) from route_master_tbl rm where unid_id= og.organization_id and is_active=1 ) as TotalVehicles,(select count(*) from route_trans_tbl where route_id=rm.route_id and  trans_datetime like '"+fromDate+"%' and id_reader='1' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"') as InAndOut ,IFNULL(( ((select count(*) from route_trans_tbl where route_id=rm.route_id and  trans_datetime like '"+fromDate+"%' and id_reader='1' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"')/(select count(*) from route_master_tbl rm where unid_id= og.organization_id and is_active=1 ))*100),0) as InAndOutPercentage  from organization_tbl og left join route_master_tbl rm on og.organization_id=rm.unid_id where og.org_status=1  ", "MshiftWiseVehicleStatusReportmapping").getResultList();
		           
			List<MshiftWiseVehicleStatusReportMan>  dt = this.em.createNativeQuery("select organization_id as UnitID, ot.org_code as UnitName ,\r\n"
					+ "       (select count(*)\r\n"
					+ " from route_master_tbl rm where rm.is_active=1 and rm.unid_id=ot.organization_id and  NOT EXISTS \r\n"
					+ "					( select 1 from revised_routes_tbl rv where rv.route_id=rm.route_id and rv.revised_date='"+fromDate+"' and rv.shift_id="+Shift+" ) ) as TotalVehicles\r\n"
					+ "       from organization_tbl ot inner join  biac.route_master_tbl rm  on ot.organization_id=rm.unid_id  \r\n"
					+ "       group by ot.organization_id order by ot.organization_id ", "MshiftWiseVehicleStatusReportmappingMan").getResultList();
		
			
			 for(MshiftWiseVehicleStatusReportMan unitmst : dt ) 
			 {
				 MUnitRouteRequestModel mm= new MUnitRouteRequestModel();
				 mm.setUnitName(unitmst.getUnitname());
				 //mm.setTotalVehicles(unitmst.getTotalVehicles());
				// System.out.println(unitmst.getUnitID());
				 BigInteger rowCnt2= (BigInteger) this.em.createNativeQuery("select count(*) from route_trans_tbl rt left join route_master_tbl rm on rt.route_id=rm.route_id \r\n"
				 		+ "where  rt.trans_datetime like '"+fromDate+"%' and rt.id_reader='"+entry+"' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' \r\n"
				 		+ "and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' and rm.unid_id="+unitmst.getUnitID()+"").getSingleResult();
				 
				String Routenumbers= (String)this.em.createNativeQuery("select group_concat(rm.route_code) as RouteNumbers from route_trans_tbl rt join route_master_tbl rm on rm.route_id=rt.route_id and rm.unid_id="+unitmst.getUnitID()+" and  \r\n"
						+ "rt.trans_datetime like '"+fromDate+"%' and rt.id_reader='"+entry+"' \r\n"
						+ "and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' \r\n"
						+ "and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' ").getSingleResult();
				 
				 mm.setINCount(rowCnt2.intValue());
				 mm.setRouteNumbers(Routenumbers);
				 //System.out.println(rowCnt2.intValue());
				 //System.out.println(unitmst.getTotalVehicles());
				 if(unitmst.getTotalVehicles()!=0)
				 {
					 //System.out.println("test123");
					 //double result = rowCnt2.intValue()/unitmst.getTotalVehicles();
					 //result = result * 100;
					 float percentage = (mm.getINCount() * 100/ unitmst.getTotalVehicles());
					//float percent_normal = rowCnt2.intValue() / unitmst.getTotalVehicles();
					 //float percent_normal*=100;
				  mm.setInPrecentage(percentage);
				 //System.out.println(percentage);
				 }
				 else
				 {
					 mm.setInPrecentage(0);
					 //System.out.println("test");
				 }
				 
			 			
				 results.add(mm);
		
	 		
			
		}
			 
			 return results;
	}
	
	@Override
	public List<MTotalVehicleReport> getTotalInAndOutReport(String fromDate, int entry,int UnitID) {
	
		if(entry == 1) {

			List<MTotalVehicleReport>  results = this.em.createNativeQuery("SELECT vt.vehicle_type_id as vehicleID, vt.Vehicle_type as Vehicle,(select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and id_reader=3  and  tee.t_position=vt.vehicle_type) as INOutCount FROM vehicle_type_master_tbl vt ;", "MTotalVehicleReportmapping").getResultList();
			 
	 		
			return results;
			
			}
			else {
				List<MTotalVehicleReport>  results = this.em.createNativeQuery("SELECT vt.vehicle_type_id as vehicleID, vt.Vehicle_type as Vehicle,(select Count(DISTINCT id_emp_num) from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num where te.dt_event_real like '"+fromDate+"%' and id_reader !=3  and  tee.t_position=vt.vehicle_type) as INOutCount FROM vehicle_type_master_tbl vt ; ", "MTotalVehicleReportmapping").getResultList();
					 
		 		
				return results;
			}
	}
	
	
	@Override
	public List<MDropDown> getDropDownList() {
		
		List<MDropDown>  results = this.em.createNativeQuery("SELECT vt.vehicle_type_id as vehicleID, vt.Vehicle_type as VehicleType FROM vehicle_type_master_tbl vt ;", "MDropDownmapping").getResultList();
		 
 		
		return results;
	}

	
	
	@Override
	public List<MOtherVehicleReport> getMOtherVehicleReport(String fromDate,String VehicleType,int entry,int UnitID) {
		
		
		if(entry == 1 ) {
			
			if(UnitID== 0)
			{

			List<MOtherVehicleReport>  results = this.em.createNativeQuery("select tee.t_middle_name as Vendor, vt.vehicle_type as VehicleType,tee.t_first_name as VehicleNumber, date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') as InOutTime, (select t_desc_department from tbl_department where id_department=tee.id_department) as UnitName from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num inner join vehicle_type_master_tbl vt on vt.vehicle_type=tee.t_position  where te.dt_event_real like '"+fromDate+"%' and id_reader=3 and vt.vehicle_type_id='"+VehicleType+"' ;", "MOtherVehicleReportmapping").getResultList();
			return results;
			}
			else
			{
				List<MOtherVehicleReport>  results = this.em.createNativeQuery("select tee.t_middle_name as Vendor, vt.vehicle_type as VehicleType,tee.t_first_name as VehicleNumber, date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') as InOutTime ,(select t_desc_department from tbl_department where id_department=tee.id_department) as UnitName from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num inner join vehicle_type_master_tbl vt on vt.vehicle_type=tee.t_position  where te.dt_event_real like '"+fromDate+"%' and id_reader=3 and vt.vehicle_type_id='"+VehicleType+"' and  tee.id_department='"+UnitID+"' ;", "MOtherVehicleReportmapping").getResultList();
				return results;
			}
			 
	 		
			
			
			}
			else {
				if(UnitID== 0)
				{
				List<MOtherVehicleReport>  results = this.em.createNativeQuery("select tee.t_middle_name as Vendor, vt.vehicle_type as VehicleType,tee.t_first_name as VehicleNumber, date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') as InOutTime ,(select t_desc_department from tbl_department where id_department=tee.id_department) as UnitName from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num inner join vehicle_type_master_tbl vt on vt.vehicle_type=tee.t_position  where te.dt_event_real like '"+fromDate+"%' and id_reader !=3 and vt.vehicle_type_id='"+VehicleType+"' ; ", "MOtherVehicleReportmapping").getResultList();
					 
		 		
				return results;
				}
				else
				{
					List<MOtherVehicleReport>  results = this.em.createNativeQuery("select tee.t_middle_name as Vendor, vt.vehicle_type as VehicleType,tee.t_first_name as VehicleNumber, date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') as InOutTime ,(select t_desc_department from tbl_department where id_department=tee.id_department) as UnitName from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num inner join vehicle_type_master_tbl vt on vt.vehicle_type=tee.t_position  where te.dt_event_real like '"+fromDate+"%' and id_reader !=3 and vt.vehicle_type_id='"+VehicleType+"' and tee.id_department='"+UnitID+"';", "MOtherVehicleReportmapping").getResultList();
					 
			 		
					return results;
				}
			}
	}

	@Override
	public List<MOtherVehicleReport> getMOtherVehicleReportByDept(String fromDate, String VehicleType, int entry,
			int IdDepartment) {
		
		if(entry == 1) {

			List<MOtherVehicleReport>  results = this.em.createNativeQuery("select tee.t_middle_name as Vendor, vt.vehicle_type as VehicleType,tee.t_first_name as VehicleNumber, date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') as InOutTime  from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num inner join vehicle_type_master_tbl vt on vt.vehicle_type=tee.t_position  where te.dt_event_real like '"+fromDate+"%' and id_reader=3 and vt.vehicle_type='"+VehicleType+"' and tee.id_department='"+IdDepartment+"' ;", "MOtherVehicleReportmapping").getResultList();
			 
	 		
			return results;
			
			}
			else {
				List<MOtherVehicleReport>  results = this.em.createNativeQuery("select tee.t_middle_name as Vendor, vt.vehicle_type as VehicleType,tee.t_first_name as VehicleNumber, date_format(str_to_date(dt_event_real, '%d-%m-%Y %H:%s'), '%H:%s') as InOutTime  from tbl_events te inner join tbl_employees tee on tee.i_employee_num=te.id_emp_num inner join vehicle_type_master_tbl vt on vt.vehicle_type=tee.t_position  where te.dt_event_real like '"+fromDate+"%' and id_reader !=3 and vt.vehicle_type='"+VehicleType+"' and tee.id_department='"+IdDepartment+"' ;","MOtherVehicleReportmapping").getResultList();
					 
		 		
				return results;
			}
	}

	@Override
	public List<MDocNotifications> GetDocNotifications(int UnitID) {
		if(UnitID==7)
		{
			List<MDocNotifications>  results = this.em.createNativeQuery("select 'Fitness' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_fitness_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_fitness_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(fitness_validity,CURDATE())) as ExpiresOn  FROM vehicle_fitness_tbl WHERE fitness_validity <= NOW()   UNION \r\n" + 
					"select 'Road Tax' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_roadtax_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_roadtax_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(roadtax_validity,CURDATE())) as ExpiresOn  FROM vehicle_roadtax_tbl WHERE roadtax_validity <= NOW()  UNION\r\n" + 
					"select 'Insurance' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_insurance_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_insurance_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(insurance_valid_upto,CURDATE())) as ExpiresOn  FROM vehicle_insurance_tbl WHERE insurance_valid_upto <= NOW()  UNION\r\n" + 
					"select 'Permit' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_permit_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_permit_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(permit_validity,CURDATE())) as ExpiresOn  FROM vehicle_permit_tbl WHERE permit_validity <= NOW()  UNION\r\n" + 
					"select 'Pollution' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_pollution_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_pollution_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(pollution_validity,CURDATE())) as ExpiresOn  FROM vehicle_pollution_tbl WHERE pollution_validity <= NOW() ", "MDocNotificationMapping").getResultList();
			return results;
		}
		else if(UnitID==41)
		{
			List<MDocNotifications>  results = this.em.createNativeQuery("select 'Fitness' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_fitness_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_fitness_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(fitness_validity,CURDATE())) as ExpiresOn  FROM vehicle_fitness_tbl WHERE fitness_validity <= NOW()   UNION \r\n" + 
					"select 'Road Tax' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_roadtax_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_roadtax_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(roadtax_validity,CURDATE())) as ExpiresOn  FROM vehicle_roadtax_tbl WHERE roadtax_validity <= NOW()  UNION\r\n" + 
					"select 'Insurance' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_insurance_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_insurance_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(insurance_valid_upto,CURDATE())) as ExpiresOn  FROM vehicle_insurance_tbl WHERE insurance_valid_upto <= NOW()  UNION\r\n" + 
					"select 'Permit' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_permit_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_permit_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(permit_validity,CURDATE())) as ExpiresOn  FROM vehicle_permit_tbl WHERE permit_validity <= NOW()  UNION\r\n" + 
					"select 'Pollution' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_pollution_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_pollution_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(pollution_validity,CURDATE())) as ExpiresOn  FROM vehicle_pollution_tbl WHERE pollution_validity <= NOW() ", "MDocNotificationMapping").getResultList();
			return results;
		}
		else
		{
			List<MDocNotifications>  results = this.em.createNativeQuery("select 'Fitness' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_fitness_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_fitness_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(fitness_validity,CURDATE())) as ExpiresOn  FROM vehicle_fitness_tbl WHERE fitness_validity <= NOW()  and unit_id="+UnitID+"  UNION \r\n" + 
					"select 'Road Tax' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_roadtax_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_roadtax_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(roadtax_validity,CURDATE())) as ExpiresOn  FROM vehicle_roadtax_tbl WHERE roadtax_validity <= NOW()  and unit_id="+UnitID+"   UNION\r\n" + 
					"select 'Insurance' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_insurance_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_insurance_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(insurance_valid_upto,CURDATE())) as ExpiresOn  FROM vehicle_insurance_tbl WHERE insurance_valid_upto <= NOW()  and unit_id="+UnitID+" UNION\r\n" + 
					"select 'Permit' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_permit_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_permit_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(permit_validity,CURDATE())) as ExpiresOn  FROM vehicle_permit_tbl WHERE permit_validity <= NOW()  and unit_id="+UnitID+" UNION\r\n" + 
					"select 'Pollution' as DocType ,(select firmname from  contract_agency_tbl where contractor_id= vehicle_pollution_tbl.vendor_id) as VendorName ,vehiclereg_id as VehicleRegId, (select vehicle_reg_no from  vehiclereg_tbl  where vehiclereg_id= vehicle_pollution_tbl.vehiclereg_id) as VehicleRegNo , '' as Remarks, (select datediff(pollution_validity,CURDATE())) as ExpiresOn  FROM vehicle_pollution_tbl WHERE pollution_validity <= NOW()  and unit_id="+UnitID+" ", "MDocNotificationMapping").getResultList();
			return results;
		}
		 
 		
		
	}
	
}
