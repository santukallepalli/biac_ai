package com.biac.vehicle.fleet.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehiclePollution;
import com.biac.vehicle.fleet.entity.VehicleReg;
import com.biac.vehicle.fleet.entity.VendorBuses;
import com.biac.vehicle.fleet.model.PollutionRequest;
import com.biac.vehicle.fleet.repository.VehiclePollutionRepository;
import com.biac.vehicle.fleet.repository.VehicleRegRepository;
import com.biac.vehicle.fleet.repository.VendorBusesRepository;

@Service
public class VehiclePollutionServiceImpl implements VehiclePollutionService {

	@Autowired
	private VehiclePollutionRepository vPoRepos;
	
	@Autowired
	private VendorBusesRepository vBRepos;
	
	@Autowired
	private VehicleRegRepository vRepos;
	
	
	@Override
	@Transactional
	public VehiclePollution saveVehiclePollution(VehiclePollution vehiclePollution) {
		vehiclePollution.setCreateDate(new Date());
		vehiclePollution.setIsActive(true);
		
		
		return vPoRepos.save(vehiclePollution);
	}

	@Override
	public List<VehiclePollution> getAllVehiclePollution() {
		
		return vPoRepos.findAll();
	}

	@Override
	public VehiclePollution getVehiclePollution(int vehiclepollutionId) {
		
		return vPoRepos.findById(vehiclepollutionId).orElse(null);
	}

	@Override
	public VehiclePollution editVehiclePollution(VehiclePollution vehiclePollution) {
		
		return vPoRepos.save(vehiclePollution);
	}

	@Override
	public List<PollutionRequest> getAllPollutionNameAndVehicleNo() {
		
		List<VendorBuses> vendorBusesList  = vBRepos.findAll();
		List<VehicleReg> vechList  =vRepos.findAll();
		List<VehiclePollution> pollution =vPoRepos.findAll();
		List<PollutionRequest> reqp = new ArrayList<PollutionRequest>();
		
		for (VehiclePollution vehiclePollution : pollution) {
			
			PollutionRequest preq = new PollutionRequest();
			preq.setCreateDate(vehiclePollution.getCreateDate());
			preq.setDescription(vehiclePollution.getDescription());
			preq.setIsActive(vehiclePollution.getIsActive());
			preq.setIsPollutionSubmitted(vehiclePollution.getIsPollutionSubmitted());
			preq.setIsPollutionValid(vehiclePollution.getIsPollutionValid());
			preq.setPollutionValidity(vehiclePollution.getPollutionValidity());
			preq.setVehiclepollutionId(vehiclePollution.getVehiclepollutionId());
			preq.setVehicleRegId(vehiclePollution.getVehicleRegId());	
			preq.setVendorId(vehiclePollution.getVendorId());
		
			
			List<VendorBuses> Vendorbuses = vendorBusesList.stream().filter(vendorName -> vendorName.getVendorId() == vehiclePollution.getVendorId()).collect(Collectors.toList());
			List<VehicleReg> VehicleReg = vechList.stream().filter(vehicleRegNo -> vehicleRegNo.getVehicleRegId() == vehiclePollution.getVehicleRegId()).collect(Collectors.toList());
			if(Vendorbuses.size() >0 && VehicleReg.size() >0) {
				preq.setVendorName(Vendorbuses.get(0).getVendorName());
				preq.setVehicleRegNo(VehicleReg.get(0).getVehicleRegNo());		
		}
		
		 reqp.add(preq);
	}
		return reqp;
	}

	@Override
	public void isActiveUpdate(int vehiclepollutionId, Boolean isActive) {
		vPoRepos.isActiveUpdationById(vehiclepollutionId, isActive);
		
	}

	@Override
	public List<VehiclePollution> getListByUnitID(int unitID) {
		
		return vPoRepos.getByUnitID(unitID);
	}

	@Override
	public VehiclePollution getDetails(int vehicleRegId) {
		
		return vPoRepos.getByVehicleRegId(vehicleRegId);
	}

	@Override
	public void uploadDoc(int vehiclepollutionId, String documentUploadUrl) {
		vPoRepos.uploadDocument(vehiclepollutionId, documentUploadUrl);
		
	}

	
	@Override
	public List<VehiclePollution> getListByVendorId(int vendorId) {
		
		return vPoRepos.getByVendorId(vendorId);
	}
	
	
}
