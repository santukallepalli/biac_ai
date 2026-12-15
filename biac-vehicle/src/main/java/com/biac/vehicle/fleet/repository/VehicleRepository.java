package com.biac.vehicle.fleet.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.biac.vehicle.fleet.entity.StatutoryDt;
import com.biac.vehicle.fleet.entity.Vehicle;
import com.biac.vehicle.fleet.model.MShiftAVehicleStatusReport;


public interface VehicleRepository extends JpaRepository<Vehicle,Integer>{

	List<Vehicle> findByFromDateAndDriverName(Date fromDate, String driverName);
	
	@Query(value = "select vendor_id,vendor_name ,(select count(*) from vehiclereg_tbl where vendor_id = vendor_buses_tbl.vendor_id ) as NoofBusses,round(((select count(*) from vehicle_insurance_tbl where vendor_id = vendor_buses_tbl.vendor_id and insurance_valid_upto >= CURDATE())/ (select count(*) from vehicle_insurance_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as validinsureance ,round(((select count(*) from vehicle_insurance_tbl where vendor_id = vendor_buses_tbl.vendor_id and insurance_valid_upto <= CURDATE()) / (select count(*) from vehicle_insurance_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as InsuranceExpired,round(((select count(*) from vehicle_roadtax_tbl where vendor_id = vendor_buses_tbl.vendor_id and roadtax_validity >= CURDATE()) / (select count(*) from vehicle_roadtax_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as ValidRoadTax,round(((select count(*) from vehicle_roadtax_tbl where vendor_id = vendor_buses_tbl.vendor_id and roadtax_validity <= CURDATE()) / (select count(*) from vehicle_roadtax_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as RoadTaxExpired,round(((select count(*) from vehicle_pollution_tbl where vendor_id = vendor_buses_tbl.vendor_id and pollution_validity >= CURDATE()) / (select count(*) from vehicle_pollution_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2)  as ValidPollution,round(((select count(*) from vehicle_pollution_tbl where vendor_id = vendor_buses_tbl.vendor_id and pollution_validity <= CURDATE()) / (select count(*) from vehicle_pollution_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as PollutionExpired,round(((select count(*) from vehicle_fitness_tbl where vendor_id = vendor_buses_tbl.vendor_id and fitness_validity >= CURDATE()) / (select count(*) from vehicle_fitness_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) AS ValidFitness,round(((select count(*) from vehicle_fitness_tbl where vendor_id = vendor_buses_tbl.vendor_id and fitness_validity <= CURDATE())/ (select count(*) from vehicle_fitness_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) FitnessExpired,round(((select count(*) from vehicle_permit_tbl where vendor_id = vendor_buses_tbl.vendor_id and permit_validity >= CURDATE()) / (select count(*) from vehicle_permit_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as ValidPermit,round(((select count(*) from vehicle_permit_tbl where vendor_id = vendor_buses_tbl.vendor_id and permit_validity <= CURDATE()) / (select count(*) from vehicle_permit_tbl where vendor_id = vendor_buses_tbl.vendor_id ) *100 ),2) as PermitExpired,23 as OverallScore,56 as Deviations from vendor_buses_tbl", nativeQuery = true)
	List<StatutoryDt> StatutoryDocStatus();
	
	
//	List<MShiftAVehicleStatusReport> findVehicleStatusReport(Date );
}
