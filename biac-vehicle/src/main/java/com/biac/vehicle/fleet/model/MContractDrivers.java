package com.biac.vehicle.fleet.model;

public class MContractDrivers {

	
	private String TypeOfVehicle;
	
	private String VehicleRegNo;
	
	private String RegValidityUpto;
	
	private String InsuranceValidity;
	
	private String PollutionValidity;
	
	private String VehicleFitnessValidity;
	
	private String RoadTaxValidity;
	
	private String VehiclePermitValidity;
	
	private String Status;
	
	private String Remarks;
	
	private String VehicleRegId;
	
	private String VendorName;
	
	private String UnitName;

	public MContractDrivers(String typeOfVehicle, String vehicleRegNo, String regValidityUpto, String insuranceValidity,
			String pollutionValidity, String vehicleFitnessValidity, String roadTaxValidity,
			String vehiclePermitValidity, String status, String remarks, String vehicleRegId,String vendorName,String unitName) {
		super();
		TypeOfVehicle = typeOfVehicle;
		VehicleRegNo = vehicleRegNo;
		RegValidityUpto = regValidityUpto;
		InsuranceValidity = insuranceValidity;
		PollutionValidity = pollutionValidity;
		VehicleFitnessValidity = vehicleFitnessValidity;
		RoadTaxValidity = roadTaxValidity;
		VehiclePermitValidity = vehiclePermitValidity;
		Status = status;
		Remarks = remarks;
		VehicleRegId = vehicleRegId;
		VendorName= vendorName;
		UnitName=unitName;
	}

	public String getTypeOfVehicle() {
		return TypeOfVehicle;
	}

	public void setTypeOfVehicle(String typeOfVehicle) {
		TypeOfVehicle = typeOfVehicle;
	}

	public String getVehicleRegNo() {
		return VehicleRegNo;
	}

	public void setVehicleRegNo(String vehicleRegNo) {
		VehicleRegNo = vehicleRegNo;
	}

	public String getRegValidityUpto() {
		return RegValidityUpto;
	}

	public void setRegValidityUpto(String regValidityUpto) {
		RegValidityUpto = regValidityUpto;
	}

	public String getInsuranceValidity() {
		return InsuranceValidity;
	}

	public void setInsuranceValidity(String insuranceValidity) {
		InsuranceValidity = insuranceValidity;
	}

	public String getPollutionValidity() {
		return PollutionValidity;
	}

	public void setPollutionValidity(String pollutionValidity) {
		PollutionValidity = pollutionValidity;
	}

	public String getVehicleFitnessValidity() {
		return VehicleFitnessValidity;
	}

	public void setVehicleFitnessValidity(String vehicleFitnessValidity) {
		VehicleFitnessValidity = vehicleFitnessValidity;
	}

	public String getRoadTaxValidity() {
		return RoadTaxValidity;
	}

	public void setRoadTaxValidity(String roadTaxValidity) {
		RoadTaxValidity = roadTaxValidity;
	}

	public String getVehiclePermitValidity() {
		return VehiclePermitValidity;
	}

	public void setVehiclePermitValidity(String vehiclePermitValidity) {
		VehiclePermitValidity = vehiclePermitValidity;
	}

	public String getStatus() {
		return Status;
	}

	public void setStatus(String status) {
		Status = status;
	}

	public String getRemarks() {
		return Remarks;
	}

	public void setRemarks(String remarks) {
		Remarks = remarks;
	}

	public String getVehicleRegId() {
		return VehicleRegId;
	}

	public void setVehicleRegId(String vehicleRegId) {
		VehicleRegId = vehicleRegId;
	}
	
	public String getVendorName() {
		return VendorName;
	}

	public void setVendorName(String vendorName) {
		 VendorName = vendorName;
	}
	
	public String getUnitName() {
		return UnitName;
	}

	public void setUnitName(String unitName) {
		 VendorName = unitName;
	}
	
	
	
	
	
}
