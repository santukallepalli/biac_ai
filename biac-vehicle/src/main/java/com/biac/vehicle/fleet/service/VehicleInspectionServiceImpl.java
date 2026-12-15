package com.biac.vehicle.fleet.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.VehicleInspection;
import com.biac.vehicle.fleet.entity.VehicleInspectionMaster;
import com.biac.vehicle.fleet.model.InspectionDetails;
import com.biac.vehicle.fleet.model.InspectionRequest;
import com.biac.vehicle.fleet.repository.VehicleInspectionMasterRepository;
import com.biac.vehicle.fleet.repository.VehicleInspectionRepository;

@Service
public class VehicleInspectionServiceImpl implements VehicleInspectionService {

	@Autowired
	private VehicleInspectionRepository vIRepos;
	
	@Autowired
	private VehicleInspectionMasterRepository vIMRepos; 
	
	
	@Override
	public VehicleInspection saveVehicleInspection(VehicleInspection vehicleInspection) {
		vehicleInspection.setEffectiveDate(new Date());
		vehicleInspection.setIsActive(true);
		
		return vIRepos.save(vehicleInspection);
	}

	@Override
	public List<VehicleInspection> getAllInspectedVehicles() {
		
		return vIRepos.findAll();
	}

	@Override
	public VehicleInspection getInspectedVehicle(int inspectionId) {
		
		return vIRepos.findById(inspectionId).orElse(null);
	}

	@Override
	public VehicleInspection editInspectedVehicle(VehicleInspection vehicleInspection) {
		
		return vIRepos.save(vehicleInspection);
	}

	@Override
	public List<InspectionRequest> getAllInspectionMasterDetails() {
		
		List<VehicleInspection> ins = vIRepos.findAll();
		List<VehicleInspectionMaster> insm = vIMRepos.findAll();
		List<InspectionRequest> req = new ArrayList<>();
		
		for (VehicleInspection vehicleInspection : ins) {
			InspectionRequest ireq = new InspectionRequest();
			
			
			List<VehicleInspectionMaster> VehicleInspectionMaster = insm.stream().filter(parameterParentName -> parameterParentName.getInspectionMasterId() == vehicleInspection.getInspectionMasterId()).collect(Collectors.toList());
			
			List<VehicleInspectionMaster> VehicleInspectionMasters = insm.stream().filter(maxMarks -> maxMarks.getInspectionMasterId() == vehicleInspection.getInspectionMasterId()).collect(Collectors.toList());
			
			List<VehicleInspectionMaster> VehicleInspectionMasterss = insm.stream().filter(sno -> sno.getInspectionMasterId() == vehicleInspection.getInspectionMasterId()).collect(Collectors.toList());
			
			List<VehicleInspectionMaster> VehicleInspectionMastersss = insm.stream().filter(inspectionMasterId -> inspectionMasterId.getInspectionMasterId() == vehicleInspection.getInspectionMasterId()).collect(Collectors.toList());
			
			if(VehicleInspectionMaster.size() >0 && VehicleInspectionMasters.size() >0 && VehicleInspectionMasterss.size() >0 && VehicleInspectionMastersss.size() >0) {
			
						
				ireq.setInspectionMasterId(VehicleInspectionMaster.get(0).getInspectionMasterId());
				ireq.setMaxMarks(VehicleInspectionMaster.get(0).getMaxMarks());
				ireq.setParameterParentName(VehicleInspectionMaster.get(0).getParameterParentName());
				ireq.setSno(VehicleInspectionMaster.get(0).getSno());
					
			}	
			req.add(ireq);
				
		}
			
		return req;
	}

	@Override
	public List<InspectionDetails> getDetailsByParameterParentIdAndVehicleRegId(int paramaterParentId,int vehicleRegId,String Year,String Period) {
		
		List<Object[]> inspection = vIRepos.findByParameterParentIdAndVehicleRegId(paramaterParentId, vehicleRegId,Year,Period);
	//	List<VehicleInspectionMaster> inspectionMaster = vIMRepos.findAll();
		List<InspectionDetails> details = new ArrayList<>();
		
		for (Object[] object : inspection) {
			
			Object[] obj =object;

			InspectionDetails iDetails = new InspectionDetails();
			
			iDetails.setInspectionId((int)obj[0]);
			iDetails.setInspectionMasterId((int)obj[1]);
			iDetails.setObtained((BigDecimal)obj[2]);
			iDetails.setRemarks((String)obj[3]);
			iDetails.setParameterParentName((String)obj[4]);			
			iDetails.setMaxMarks((BigDecimal)obj[5]);
			iDetails.setSno((int)obj[6]);			
			iDetails.setNotapplicable((Boolean)obj[7]);
			details.add(iDetails);
		}
	
		return details;
	}

	@Override
	public List<VehicleInspection> findDateAndVehicleRegId(Date effectiveDate, int vehicleRegId) {
		
		List<VehicleInspection> inspection = vIRepos.findByEffectiveDateAndVehicleRegId(effectiveDate, vehicleRegId);
		
		List<VehicleInspection> insp = new ArrayList<>();
		
		for (VehicleInspection vehicleInspection : inspection) {
			
			insp.add(vehicleInspection);
		}
		
		return insp;
	}

}
