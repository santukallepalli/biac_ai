package com.biac.vehicle.fleet.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleReg;
import com.biac.vehicle.fleet.entity.VehicleRoadTax;
import com.biac.vehicle.fleet.entity.VendorBuses;
import com.biac.vehicle.fleet.model.RoadTaxRequest;
import com.biac.vehicle.fleet.repository.VehicleRegRepository;
import com.biac.vehicle.fleet.repository.VehicleRoadTaxRepository;
import com.biac.vehicle.fleet.repository.VendorBusesRepository;

@Service
public class VehicleRoadTaxServiceImpl implements VehicleRoadTaxService {

	@Autowired
	private VehicleRoadTaxRepository vRTRepos;
	
	@Autowired
	private VendorBusesRepository vBRepos;
	
	@Autowired
	private VehicleRegRepository vRepos;
	
	
	@Override
	public VehicleRoadTax saveVehicleRoadTax(VehicleRoadTax vehicleRoadTax) {
		vehicleRoadTax.setCreateDate(new Date());
		vehicleRoadTax.setIsActive(true);
		
		
	return vRTRepos.save(vehicleRoadTax);
	}
	
//	@Override
//	public VehicleRoadTax saveVehicleRoadTax(RoadTaxRequest request) {
//		
//		return vRTRepos.save(request.getVehicleRoadTax());
//	}

	@Override
	public List<VehicleRoadTax> getAllVehiclesRoadTax() {
		
		return vRTRepos.findAll();
	}

	@Override
	public VehicleRoadTax getVehicleRoadTax(int vehicleroadtaxId) {
		
		return vRTRepos.findById(vehicleroadtaxId).orElse(null);
	}

	@Override
	public VehicleRoadTax editVehicleRoadTax(VehicleRoadTax vehicleRoadTax) {
		
		return vRTRepos.save(vehicleRoadTax);
	}

	@Override
	public List<RoadTaxRequest> getAllRoadTaxWithNamesAndVechicleNos() {
		
		List<VendorBuses> vendorBusesList  = vBRepos.findAll();
		List<VehicleReg> vechList  =vRepos.findAll();
		List<VehicleRoadTax> vechRoadTax = vRTRepos.findAll();
		
		List<RoadTaxRequest> rtRequest = new ArrayList<RoadTaxRequest>();
 		
		for (VehicleRoadTax vehicleRoadTax : vechRoadTax) {
			
			RoadTaxRequest rtreq = new RoadTaxRequest();
			rtreq.setCreateDate(vehicleRoadTax.getCreateDate());
			rtreq.setDescription(vehicleRoadTax.getDescription());
			rtreq.setIsActive(vehicleRoadTax.getIsActive());
			rtreq.setIsRoadTaxSubmitted(vehicleRoadTax.getIsRoadTaxSubmitted());
			rtreq.setIsRoadTaxValid(vehicleRoadTax.getIsRoadTaxValid());
			rtreq.setRoadTaxValidity(vehicleRoadTax.getRoadTaxValidity());
			rtreq.setVehicleRegId(vehicleRoadTax.getVehicleRegId());
			rtreq.setVendorId(vehicleRoadTax.getVendorId());
			rtreq.setVehicleroadtaxId(vehicleRoadTax.getVehicleroadtaxId());
			
			List<VendorBuses> Vendorbuses = vendorBusesList.stream().filter(vendorName -> vendorName.getVendorId() == vehicleRoadTax.getVendorId()).collect(Collectors.toList());
			List<VehicleReg> VehicleReg = vechList.stream().filter(vehicleRegNo -> vehicleRegNo.getVehicleRegId() == vehicleRoadTax.getVehicleRegId()).collect(Collectors.toList());
			if(Vendorbuses.size() >0 && VehicleReg.size() >0) {
				rtreq.setVendorName(Vendorbuses.get(0).getVendorName());
				rtreq.setVehicleRegNo(VehicleReg.get(0).getVehicleRegNo());		
		}
			rtRequest.add(rtreq);
		}
		
		return rtRequest;
	}

	@Override
	public void isActiveUpdate(int vehicleroadtaxId, Boolean isActive) {
		vRTRepos.isActiveUpdationById(vehicleroadtaxId, isActive);
		
	}

	@Override
	public List<VehicleRoadTax> getListByUnitID(int unitID) {
		
		return vRTRepos.getByUnitID(unitID);
	}

	@Override
	public VehicleRoadTax getDetails(int vehicleRegId) {
		
		return vRTRepos.getByVehicleRegId(vehicleRegId);
	}

	@Override
	public void uploadDoc(int vehicleroadtaxId, String documentUploadUrl) {
		vRTRepos.uploadDocument(vehicleroadtaxId, documentUploadUrl);
		
	}
	
	@Override
	public List<VehicleRoadTax> getListByVendorID(int vendorId) {

		return vRTRepos.getByVendorId(vendorId);
	}	

}
