package com.biac.vehicle.fleet.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleFitness;
import com.biac.vehicle.fleet.entity.VehicleInsurance;
import com.biac.vehicle.fleet.entity.VehicleReg;
import com.biac.vehicle.fleet.entity.VendorBuses;
import com.biac.vehicle.fleet.model.FitnessRequest;
import com.biac.vehicle.fleet.repository.VehicleFitnessRepository;
import com.biac.vehicle.fleet.repository.VehicleRegRepository;
import com.biac.vehicle.fleet.repository.VendorBusesRepository;

@Service
public class VehicleFitnessServiceImpl implements VehicleFitnessService {

	@Autowired
	private VehicleFitnessRepository vfRepos;
	
	@Autowired
	private VendorBusesRepository vBRepos;
	
	@Autowired
	private VehicleRegRepository vRepos;
	

	@Override
	public VehicleFitness saveVehicle(VehicleFitness vehicleFitness) {
		vehicleFitness.setCreateDate(new Date());
		vehicleFitness.setIsActive(true);
		
		return vfRepos.save(vehicleFitness);
	}

	@Override
	public List<VehicleFitness> getAllVehicleFitness() {
		
		return vfRepos.findAll();
	}

	@Override
	public VehicleFitness getVehicleFitness(int vehiclefitnessId) {
		
		return vfRepos.findById(vehiclefitnessId).orElse(null);
	}

	@Override
	public VehicleFitness editVehicleFitness(VehicleFitness vehicleFitness) {
		
		return vfRepos.save(vehicleFitness);
	}

	@Override
	public List<FitnessRequest> getAllNamesAndVehicleNumbers() {
		
		List<VendorBuses> vendorBusesList  = vBRepos.findAll();
		List<VehicleReg> vechList  =vRepos.findAll();
		List<VehicleFitness> vechFitness = vfRepos.findAll();
		
		List<FitnessRequest> reqf = new ArrayList<FitnessRequest>();
		
		for (VehicleFitness vehicleFitness : vechFitness) {
			FitnessRequest fReq = new FitnessRequest();
			
			fReq.setCreateDate(vehicleFitness.getCreateDate());
			fReq.setDescription(vehicleFitness.getDescription());
			fReq.setIsActive(vehicleFitness.getIsActive());
			fReq.setFitnessValidity(vehicleFitness.getFitnessValidity());
			fReq.setIsFitnessSubmitted(vehicleFitness.getIsFitnessSubmitted());
			fReq.setIsFitnessValid(vehicleFitness.getIsFitnessValid());
			fReq.setVehicleRegId(vehicleFitness.getVehicleRegId());
			fReq.setVendorId(vehicleFitness.getVendorId());
			
			List<VendorBuses> Vendorbuses = vendorBusesList.stream().filter(vendorName -> vendorName.getVendorId() == vehicleFitness.getVendorId()).collect(Collectors.toList());
			List<VehicleReg> VehicleReg = vechList.stream().filter(vehicleRegNo -> vehicleRegNo.getVehicleRegId() == vehicleFitness.getVehicleRegId()).collect(Collectors.toList());
			if(Vendorbuses.size() >0 && VehicleReg.size() >0) {
				fReq.setVendorName(Vendorbuses.get(0).getVendorName());
				fReq.setVehicleRegNo(VehicleReg.get(0).getVehicleRegNo());		
		}
			reqf.add(fReq);
		}
		
		
		
		return reqf;
	}

	@Override
	public void isActiveUpdate(int vehiclefitnessId, Boolean isActive) {
		vfRepos.isActiveUpdationById(vehiclefitnessId, isActive);
		
	}

	@Override
	public List<VehicleFitness> getListByUnitID(int unitID) {
		
		return vfRepos.getByUnitID(unitID);
	}

	@Override
	public VehicleFitness getVehicle(int vehicleRegId) {
		
		return vfRepos.getByVehicleRegId(vehicleRegId);
	}

	@Override
	public void uploadDoc(int vehiclefitnessId, String documentUploadUrl) {
		vfRepos.uploadDocument(vehiclefitnessId, documentUploadUrl);
		
	}

	@Override
	public List<VehicleFitness> getListByVendorID(int vendorId) {

		return vfRepos.getByVendorId(vendorId);
	}	
	
}
