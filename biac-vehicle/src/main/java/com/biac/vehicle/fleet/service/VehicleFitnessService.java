package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.data.repository.query.Param;

import com.biac.vehicle.fleet.entity.VehicleFitness;
import com.biac.vehicle.fleet.entity.VehicleInsurance;
import com.biac.vehicle.fleet.model.FitnessRequest;

public interface VehicleFitnessService {

    VehicleFitness saveVehicle(VehicleFitness vehicleFitness);

	List<VehicleFitness> getAllVehicleFitness();
	
	VehicleFitness getVehicleFitness(int vehiclefitnessId);
	
	VehicleFitness editVehicleFitness(VehicleFitness vehicleFitness);
	
	List<FitnessRequest> getAllNamesAndVehicleNumbers();
	
	void isActiveUpdate(int vehiclefitnessId, Boolean  isActive);
	
	
	List<VehicleFitness> getListByUnitID(int unitID);
	
	
	VehicleFitness getVehicle(int vehicleRegId);
	
	void uploadDoc(int vehiclefitnessId,String documentUploadUrl);
	
	List<VehicleFitness> getListByVendorID(int vendorId);
}
