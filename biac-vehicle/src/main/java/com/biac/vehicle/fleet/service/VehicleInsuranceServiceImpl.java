package com.biac.vehicle.fleet.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleInsurance;
import com.biac.vehicle.fleet.entity.VehicleReg;
import com.biac.vehicle.fleet.entity.VendorBuses;
import com.biac.vehicle.fleet.model.InsuranceRequest;
import com.biac.vehicle.fleet.repository.VehicleInsuranceRepository;
import com.biac.vehicle.fleet.repository.VehicleRegRepository;
import com.biac.vehicle.fleet.repository.VendorBusesRepository;

@Service
public class VehicleInsuranceServiceImpl implements VehicleInsuranceService {

	@Autowired
	private VehicleInsuranceRepository vIRepos;
	
	@Autowired
	private VendorBusesRepository vBRepos;
	
	@Autowired
	private VehicleRegRepository vRepos;
	
	
	@Override
	public VehicleInsurance saveInsurance(VehicleInsurance vehicleInsurance) {
		vehicleInsurance.setCreateDate(new Date());
		vehicleInsurance.setIsActive(true);
		
		return vIRepos.save(vehicleInsurance);
	}
	

	@Override
	public List<VehicleInsurance> getAllVehicleInsurance() {
		
		return vIRepos.findAll();
	}

	@Override
	public VehicleInsurance getVehicleInsurance(int vehicleInsuranceId) {
		
		return vIRepos.findById(vehicleInsuranceId).orElse(null);
	}

	@Override
	public VehicleInsurance editVehicleInsurance(VehicleInsurance vehicleInsurance) {
		
		return vIRepos.save(vehicleInsurance);
	}


	@Override
	public List<InsuranceRequest> getAllVendorNamesAndVehicleNos() {
		
		List<VendorBuses> vendorBusesList  = vBRepos.findAll();
		List<VehicleReg> vechList  =vRepos.findAll();
		List<VehicleInsurance> vechInsurance = vIRepos.findAll();
		
		List<InsuranceRequest> ireq = new ArrayList<InsuranceRequest>();
		
		for (VehicleInsurance vehicleInsurance : vechInsurance) {
			
			InsuranceRequest irequest = new InsuranceRequest();
			irequest.setBasicPremium(vehicleInsurance.getBasicPremium());
			irequest.setCreateDate(vehicleInsurance.getCreateDate());
			irequest.setInsuranceCompanyName(vehicleInsurance.getInsuranceCompanyName());
			irequest.setInsuranceValidUpto(vehicleInsurance.getInsuranceValidUpto());
			irequest.setIsActive(vehicleInsurance.getIsActive());
			irequest.setIsInsuranceSubmitted(vehicleInsurance.getIsInsuranceSubmitted());
			irequest.setIsInsuranceValid(vehicleInsurance.getIsInsuranceValid());
			irequest.setRemarks(vehicleInsurance.getRemarks());
			irequest.setTaxes(vehicleInsurance.getTaxes());
			irequest.setTotalAmount(vehicleInsurance.getTotalAmount());
			irequest.setVehicleInsuranceId(vehicleInsurance.getVehicleInsuranceId());
			irequest.setVehicleRegId(vehicleInsurance.getVehicleRegId());
			irequest.setVendorId(vehicleInsurance.getVendorId());
			
			List<VendorBuses> Vendorbuses = vendorBusesList.stream().filter(vendorName -> vendorName.getVendorId() == vehicleInsurance.getVendorId()).collect(Collectors.toList());
			List<VehicleReg> VehicleReg = vechList.stream().filter(vehicleRegNo -> vehicleRegNo.getVehicleRegId() == vehicleInsurance.getVehicleRegId()).collect(Collectors.toList());
			if(Vendorbuses.size() >0 && VehicleReg.size() >0) {
				irequest.setVendorName(Vendorbuses.get(0).getVendorName());
				irequest.setVehicleRegNo(VehicleReg.get(0).getVehicleRegNo());
			
		}
		
			ireq.add(irequest);
		}
		return ireq;
	}


	@Override
	public void isActiveUpdate(int vehicleInsuranceId, Boolean isActive) {
		vIRepos.isActiveUpdationById(vehicleInsuranceId, isActive);
		
	}


	@Override
	public List<VehicleInsurance> getListByUnitID(int unitID) {
		
		return vIRepos.getByUnitID(unitID);
	}


	@Override
	public VehicleInsurance getVehicle(int vehicleRegId) {
		
		return vIRepos.getByVehicleRegId(vehicleRegId);
	}


	@Override
	public void uploadDoc(int vehicleInsuranceId, String documentUploadUrl) {
		vIRepos.uploadDocument(vehicleInsuranceId, documentUploadUrl);
		
	}

	
	@Override
	public List<VehicleInsurance> getListByVendorID(int vendorId) {

		return vIRepos.getByVendorId(vendorId);
	}

}
