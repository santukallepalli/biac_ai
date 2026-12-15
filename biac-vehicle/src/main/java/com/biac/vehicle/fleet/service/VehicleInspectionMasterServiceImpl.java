package com.biac.vehicle.fleet.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleInspectionMaster;
import com.biac.vehicle.fleet.model.ParameterRequest;
import com.biac.vehicle.fleet.repository.VehicleInspectionMasterRepository;
import com.biac.vehicle.fleet.repository.VehicleParametersRepository;

@Service
public class VehicleInspectionMasterServiceImpl implements VehicleInspectionMasterService {

	@Autowired
	private VehicleInspectionMasterRepository vIMRepos; 
	
	@Autowired
	private VehicleParametersRepository vPRepos;
	
	
	@Override
	public VehicleInspectionMaster saveVehicleInspectionMaster(VehicleInspectionMaster vehicleInspectionMaster) {
		vehicleInspectionMaster.setEffectiveDate(new Date());
		vehicleInspectionMaster.setIsActive(true);
		
		return vIMRepos.save(vehicleInspectionMaster);
	}

	@Override
	public List<VehicleInspectionMaster> getAllInspectedMasterVehicles() {
		
		return vIMRepos.findAll();
	}

	@Override
	public VehicleInspectionMaster getInspectedMasterVehicle(int inspectionMasterId) {
		
		return vIMRepos.findById(inspectionMasterId).orElse(null);
	}

	@Override
	public VehicleInspectionMaster editInspectedMasterVehicle(VehicleInspectionMaster vehicleInspectionMaster) {
		
		return vIMRepos.save(vehicleInspectionMaster);
	}

	@Override
	public List<VehicleInspectionMaster> getAllInspectionMasterDetails(int paramaterParentId) {
		
		return vIMRepos.findByParamaterParentId(paramaterParentId);
	}

	@Override
	public List<ParameterRequest> findByEffectiveDate(int paramaterParentId) {
		
		List<Object[]> viMaster = vIMRepos.findByEffectivedateAndEffectiveTodate(paramaterParentId);
		
		List<ParameterRequest> req = new ArrayList<>();
		
		for (Object[] object : viMaster) {
			
			Object[] obj =object;

		ParameterRequest parameter = new ParameterRequest();
		
		parameter.setInspectionMasterId((int)obj[0]);
		parameter.setInspectionParameterId((int)obj[1]);
		parameter.setIsActive((Boolean)obj[2]);
		parameter.setParamaterParentId((int)obj[3]);
		parameter.setRemarks((String)obj[4]);
		parameter.setInspectionParameterName((String)obj[5]);
		parameter.setmaxMarks((BigDecimal)obj[6]);
		parameter.setEffectiveDate((Date)obj[7]);
		parameter.setEffectiveToDate((Date)obj[8]);
		
		req.add(parameter);
		
		}	
		return req;
	
		
	}

	@Override
	public List<ParameterRequest> findByCurrentDateWithParameterParentId(int paramaterParentId) {
		
		List<Object[]> viM = vIMRepos.findByCurrentDateBetweenEffectivedateAndEffectiveTodate(paramaterParentId);
		
        List<ParameterRequest> preq = new ArrayList<>();
		
		for (Object[] object : viM) {
			
			Object[] obj =object;

		ParameterRequest parameters = new ParameterRequest();

		parameters.setInspectionMasterId((int)obj[0]);
		parameters.setInspectionParameterId((int)obj[1]);
		parameters.setIsActive((Boolean)obj[2]);
		parameters.setParamaterParentId((int)obj[3]);
		parameters.setRemarks((String)obj[4]);
		parameters.setInspectionParameterName((String)obj[5]);
		parameters.setmaxMarks((BigDecimal)obj[6]);
		
		preq.add(parameters);
		
		}
		
		return preq;
	}

	@Override
	public VehicleInspectionMaster findByEffectiveToDate(int paramaterParentId) {
		
		return vIMRepos.findByEffectiveToDateByParameterParentId(paramaterParentId);
	}

//	@Override
//	public List<VehicleInspectionMaster> findByIdAndDate(Date createDate, int paramaterParentId) {
//		
//		List<VehicleInspectionMaster> vIMaster = vIMRepos.findByParamaterParentIdAndCreateDate(createDate, paramaterParentId);
//		
//		List<VehicleInspectionMaster> insptMaster = new ArrayList<>();
//		
//		for (VehicleInspectionMaster vehicleInspectionMaster : vIMaster) {
//			insptMaster.add(vehicleInspectionMaster);
//		}
//		
//		
//		return insptMaster;
//	}

	
	
	
	
	
	
//	@Override
//	public List<ParameterDetails> getDetails(int paramaterParentId) {
//		List<VehicleInspectionMaster> inspection = vIMRepos.findAll();
//		List<VehicleParameters> parameter = vPRepos.findAll();
//		List<ParameterDetails> detls = new ArrayList<ParameterDetails>();
//		
//		for (VehicleParameters vehicleParameters : parameter) {
//			
//			
//		}
//		
//		
//		return null;
//	}

}
