package com.biac.vehicle.fleet.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleReg;
import com.biac.vehicle.fleet.entity.VendorBuses;
import com.biac.vehicle.fleet.model.VendorDetails;
import com.biac.vehicle.fleet.model.VendorRequest;
import com.biac.vehicle.fleet.repository.VehicleRegRepository;
import com.biac.vehicle.fleet.repository.VendorBusesRepository;

@Service
public class VendorBusesServiceImpl implements VendorBusesService {

	@Autowired
	private VendorBusesRepository VBRepos;
	
	@Autowired
	private VehicleRegRepository vRRepos;
	
	@Override
	@Transactional
	public VendorBuses saveVendorBuses(VendorBuses vendorBuses) {
		vendorBuses.setCreateDate(new Date());
		vendorBuses.setIsActive(true);
		return VBRepos.save(vendorBuses);
	}

	
//	@Override
//	public VendorRequest saveVendorBuses(VendorRequest vendor) {
//		vendor.setCreateDate(new Date());
//		vendor.setIsActive(true);
//		return VBRepos.save(vendor);
//	}
	
	
	@Override
	public List<VendorRequest> getAllVendorBuses() {
		List<VendorBuses> buses = VBRepos.findAll();
		List<VehicleReg> reg = vRRepos.findAll();
		
		List<VendorRequest> req = new ArrayList<VendorRequest>();
		
		for (VendorBuses vendorBuses : buses) {
			VendorRequest reqv = new VendorRequest();
			reqv.setVendorId(vendorBuses.getVendorId());
			reqv.setVendorName(vendorBuses.getVendorName());
			reqv.setDescription(vendorBuses.getDescription());
			reqv.setNoOfBuses(reg.stream().filter(regs -> regs.getVendorId()==(vendorBuses.getVendorId())).collect(Collectors.toList()).size());
			reqv.setCreateDate(vendorBuses.getCreateDate());
			reqv.setIsActive(vendorBuses.getIsActive());
			
			req.add(reqv);
		}
	return req;
	}
	
//	@Override
//	public List<VendorBuses> getAllVendorBuses() {
//		List<VendorBuses> buses=  VBRepos.findAll();
//		List<VehicleReg>  reg =    vRRepos.findAll();
//		for (VendorBuses vendorBuses : buses) {
//			reg.stream().filter(regs -> regs.getVendorId()==(vendorBuses.getVendorId())).collect(Collectors.toList()).size();
//		}
//		
//		return VBRepos.findAll();
//	}

	@Override
	public VendorBuses getVendorBuses(int vendorId) {
		
		return VBRepos.findById(vendorId).orElse(null);
	}

	@Override
	public VendorBuses editVendorBuses(VendorBuses vendorBuses) {
		
		return VBRepos.save(vendorBuses);
	}


	@Override
	public List<VendorDetails> getIsActiveVendorName() {
		
		List<VendorBuses> buses = VBRepos.findByIsActive(true);
		List<VendorDetails> details = new ArrayList<>();
		
		for (VendorBuses vendorBuses : buses) {
			VendorDetails vendorDetails = new VendorDetails();
			vendorDetails.setVendorId(vendorBuses.getVendorId());
			vendorDetails.setVendorName(vendorBuses.getVendorName());
			
			details.add(vendorDetails);
		}
		
		
		return details;
	}


	@Override
	public void isActiveUpdation(int vendorId, Boolean isActive) {
		VBRepos.isActiveUpdationById(vendorId, isActive);
		
	}


	


//	@Override
//	public List<VendorBuses> getVendorNames() {
//		List<VendorBuses> 
//		List<VendorBuses> buses = VBRepos.findByIsActive("Y");
//		
//		return buses;
//		
//	}

	










	

//	@Override
//	public VehicleReg getAllVendorBusesById(int vendorId) {
//		
//		return vRRepos.findById(vendorId).orElse(null);
//	}

}
