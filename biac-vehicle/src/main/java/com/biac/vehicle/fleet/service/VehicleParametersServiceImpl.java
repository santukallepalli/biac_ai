package com.biac.vehicle.fleet.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleParameters;
import com.biac.vehicle.fleet.repository.VehicleParametersRepository;

@Service
public class VehicleParametersServiceImpl implements VehicleParametersService {

	@Autowired
	private VehicleParametersRepository vPRepos;
	
	@Override
	public VehicleParameters saveVehicleParameters(VehicleParameters vehicleParameters) {
		vehicleParameters.setCreateDate(new Date());
		//vehicleParameters.setIsActive(true);
		
		return vPRepos.save(vehicleParameters);
	}

	@Override
	public List<VehicleParameters> getAllVehicleParameters() {
		
		return vPRepos.findAll();
	}

	@Override
	public VehicleParameters getVehicleParameters(int paramaterParentId) {
		
		return vPRepos.findById(paramaterParentId).orElse(null);
	}

	@Override
	public VehicleParameters editVehicleParameters(VehicleParameters vehicleParameters) {
		
		return vPRepos.save(vehicleParameters);
	}

}
