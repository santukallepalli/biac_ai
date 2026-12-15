package com.biac.vehicle.fleet.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehiclePermit;
import com.biac.vehicle.fleet.entity.VehicleReg;
import com.biac.vehicle.fleet.entity.VendorBuses;
import com.biac.vehicle.fleet.model.PermitRequest;
import com.biac.vehicle.fleet.repository.VehiclePermitRepository;
import com.biac.vehicle.fleet.repository.VehicleRegRepository;
import com.biac.vehicle.fleet.repository.VendorBusesRepository;

@Service
public class VehiclePermitServiceImpl implements VehiclePermitService {

	@Autowired
	private VehiclePermitRepository vPRepos;
	
	@Autowired
	private VendorBusesRepository vBRepos;
	
	@Autowired
	private VehicleRegRepository vRepos;
	
	
	
	@Override
	public	VehiclePermit saveVehiclePermit(VehiclePermit vehiclePermit) {
		vehiclePermit.setCreateDate(new Date());
		vehiclePermit.setIsActive(true);
		
	return vPRepos.save(vehiclePermit);
	}
//	@Override
//	public VehiclePermit saveVehiclePermit(PermitRequest request) {
//		
//		return vPRepos.save(request.getVehiclePermit());
//	}

	@Override
	public List<VehiclePermit> getAllPermitedVehicles() {
		
		return vPRepos.findAll();
	}

	@Override
	public VehiclePermit getPermitedVehicle(int vehiclepermitId) {
		
		return vPRepos.findById(vehiclepermitId).orElse(null);
	}

	@Override
	public VehiclePermit editPermitedVehicle(VehiclePermit vehiclePermit) {
		
		return vPRepos.save(vehiclePermit);
	}

	@Override
	public List<PermitRequest> getAllPermitedVehiclesNosAndNames() {
		
		List<VendorBuses> vendorBusesList  = vBRepos.findAll();
		List<VehicleReg> vechList  =vRepos.findAll();
		List<VehiclePermit> vechPermit = vPRepos.findAll();
		
		List<PermitRequest> preq = new ArrayList<PermitRequest>();
		
		for (VehiclePermit vehiclePermit : vechPermit) {
			
			PermitRequest prequest = new PermitRequest();
			prequest.setCreateDate(vehiclePermit.getCreateDate());
			prequest.setDescription(vehiclePermit.getDescription());
			prequest.setIsActive(vehiclePermit.getIsActive());
			prequest.setIsPermitSubmitted(vehiclePermit.getIsPermitSubmitted());
			prequest.setIsPermitValid(vehiclePermit.getIsPermitValid());
			prequest.setPermitValidity(vehiclePermit.getPermitValidity());
			prequest.setVehiclepermitId(vehiclePermit.getVehiclepermitId());
			prequest.setVehicleRegId(vehiclePermit.getVehicleRegId());
			prequest.setVendorId(vehiclePermit.getVendorId());
			
			
			List<VendorBuses> Vendorbuses = vendorBusesList.stream().filter(vendorName -> vendorName.getVendorId() == vehiclePermit.getVendorId()).collect(Collectors.toList());
			List<VehicleReg> VehicleReg = vechList.stream().filter(vehicleRegNo -> vehicleRegNo.getVehicleRegId() == vehiclePermit.getVehicleRegId()).collect(Collectors.toList());
			if(Vendorbuses.size() >0 && VehicleReg.size() >0) {
				prequest.setVendorName(Vendorbuses.get(0).getVendorName());
				prequest.setVehicleRegNo(VehicleReg.get(0).getVehicleRegNo());		
		}
			preq.add(prequest);
		}
		
		return preq;
	}

	@Override
	public void isActiveUpdate(int vehiclepermitId, Boolean isActive) {
		vPRepos.isActiveUpdationById(vehiclepermitId, isActive);
		
	}

	@Override
	public List<VehiclePermit> getListByUnitID(int unitID) {
		
		return vPRepos.getByUnitID(unitID);
	}

	@Override
	public VehiclePermit getPermited(int vehicleRegId) {
		
		return vPRepos.getByVehicleRegId(vehicleRegId);
	}

	@Override
	public void uploadDoc(int vehiclepermitId, String documentUploadUrl) {
		vPRepos.uploadDocument(vehiclepermitId, documentUploadUrl);
		
	}
	
	@Override
	public List<VehiclePermit> getListByVendorID(int vendorId) {

		return vPRepos.getByVendorId(vendorId);
	}	


}
