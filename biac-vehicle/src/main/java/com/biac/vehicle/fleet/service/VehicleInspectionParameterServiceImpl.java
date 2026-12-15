package com.biac.vehicle.fleet.service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleInspectionParameter;
import com.biac.vehicle.fleet.entity.VehicleParameters;
import com.biac.vehicle.fleet.model.ParameterRequest;
import com.biac.vehicle.fleet.model.ParameterValues;
import com.biac.vehicle.fleet.repository.VehicleInspectionParameterRepository;
import com.biac.vehicle.fleet.repository.VehicleParametersRepository;

@Service
public class VehicleInspectionParameterServiceImpl implements VehicleInspectionParameterService {

	
	@Autowired
	private VehicleInspectionParameterRepository vIPRepos;
	
	@Autowired
	private VehicleParametersRepository vpRepos;
	
	
	@Override
	public VehicleInspectionParameter saveVehicleInspectionParameter(VehicleInspectionParameter vehicleInspectionParameter) {
	
		return vIPRepos.save(vehicleInspectionParameter);
	}

	@Override
	public List<VehicleInspectionParameter> getAllInspectedParameterVehicles() {
		
		return vIPRepos.findAll();
	}

	@Override
	public VehicleInspectionParameter getInspectedParameterVehicle(int inspectionParameterId) {
		
		return vIPRepos.findById(inspectionParameterId).orElse(null);
	}

	@Override
	public VehicleInspectionParameter editInspectedParameterVehicle(VehicleInspectionParameter vehicleInspectionParameter) {
		
		return vIPRepos.save(vehicleInspectionParameter);
	}

	@Override
	public List<ParameterRequest> getByEffectiveDateAndParameterParentId(int paramaterParentId, Date effectiveDate) {
		
		List<Object[]> request = vIPRepos.findByParameterParentIdAndEffectiveDate(paramaterParentId, effectiveDate);
		
		List<ParameterRequest> parameter = new ArrayList<ParameterRequest>();
		
		for (Object[] object : request) {
			
			Object[] obj =object;
			
			ParameterRequest prequest = new ParameterRequest();
			
			prequest.setInspectionMasterId((int)obj[0]);
			prequest.setInspectionParameterId((int)obj[1]);
			prequest.setEffectiveDate((Date)obj[2]);
			prequest.setIsActive((Boolean)obj[3]);
			prequest.setParamaterParentId((int)obj[4]);
			prequest.setRemarks((String)obj[5]);
			prequest.setInspectionParameterName((String)obj[6]);
			prequest.setmaxMarks((BigDecimal)obj[7]);
			parameter.add(prequest);
			
		}
		
		return parameter;
	}

	@Override
	public List<VehicleInspectionParameter> getAllInspectionParameterDetails(int paramaterParentId) {
		
		return vIPRepos.findByParamaterParentId(paramaterParentId);
	}

	@Override
	public List<ParameterValues> getAllDetails() {
		
		List<ParameterValues> val = new ArrayList<>();
		List<VehicleParameters>  par = vpRepos.findAll();
		List<VehicleInspectionParameter> vipar = vIPRepos.findAll();
		
		for (VehicleInspectionParameter vehicleInspectionParameter : vipar) {
			
			ParameterValues value = new ParameterValues();
			value.setDescription(vehicleInspectionParameter.getDescription());
			value.setInspectionParameterId(vehicleInspectionParameter.getInspectionParameterId());
			value.setIsActive(vehicleInspectionParameter.getIsActive());
			value.setInspectionParameterName(vehicleInspectionParameter.getInspectionParameterName());
			value.setParamaterParentId(vehicleInspectionParameter.getParamaterParentId());
			
			List<VehicleParameters> VehicleParameters = par.stream().filter(parameterParentName -> parameterParentName.getParamaterParentId() ==
					vehicleInspectionParameter.getParamaterParentId()).collect(Collectors.toList());
					
	
			if(VehicleParameters.size() >0) {
			
				value.setParameterParentName(VehicleParameters.get(0).getParameterParentName());
			}
			
			val.add(value);
			
		}
		
		return val;
	}

}
