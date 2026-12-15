package com.biac.vehicle.fleet.model;

public class MVehicleAllDetails {
	
	private int vehicleRegId;
	
	private String unitID;
	
	private String vendorId;
	
	private String isActive;
	
	private String documentUpload;
	
	private String description;
	
	private String effectiveDate;
	
	private String vehicleRegNo;
	
	private int vehiclepollutionId;
	
	private String pollutionValidity;
	
	private String isPollutionValid;
	
	private String isPollutionSubmitted;
	
	private int vehiclefitnessId;
	
	private String isFitnessValid;
	
	private String isFitnessSubmitted;
	
	private String fitnessValidity;
	
	private int vehiclepermitId;
	
	private String permitValidity;
	
	private String isPermitValid;
	
	private String isPermitSubmitted;
	
	private int vehicleroadtaxId;
	
	private String roadTaxValidity;
	
	private String isRoadTaxValid;
	
	private String isRoadTaxSubmitted;
	
	private int vehicleInsuranceId;
	
	private String vehicleNumber;
	
	private String vendorName;
	
	private String basicPremium;
	
	private String insuranceCompanyName;
	
	private String insuranceValidUpto;
	
	private String isInsuranceSubmitted;
	
	private String isInsuranceValid;
	
	private String remarks;
	
	private String taxes;
	
	private String totalAmount;

	public MVehicleAllDetails(int vehicleRegId, String unitID, String vendorId, String isActive, String documentUpload,
			String description, String effectiveDate, String vehicleRegNo, int vehiclepollutionId,
			String pollutionValidity, String isPollutionValid, String isPollutionSubmitted, int vehiclefitnessId,
			String isFitnessValid, String isFitnessSubmitted, String fitnessValidity, int vehiclepermitId,
			String permitValidity, String isPermitValid, String isPermitSubmitted, int vehicleroadtaxId,
			String roadTaxValidity, String isRoadTaxValid, String isRoadTaxSubmitted, int vehicleInsuranceId,
			String vehicleNumber, String vendorName, String basicPremium, String insuranceCompanyName,
			String insuranceValidUpto, String isInsuranceSubmitted, String isInsuranceValid, String remarks,
			String taxes, String totalAmount) {
		super();
		this.vehicleRegId = vehicleRegId;
		this.unitID = unitID;
		this.vendorId = vendorId;
		this.isActive = isActive;
		this.documentUpload = documentUpload;
		this.description = description;
		this.effectiveDate = effectiveDate;
		this.vehicleRegNo = vehicleRegNo;
		this.vehiclepollutionId = vehiclepollutionId;
		this.pollutionValidity = pollutionValidity;
		this.isPollutionValid = isPollutionValid;
		this.isPollutionSubmitted = isPollutionSubmitted;
		this.vehiclefitnessId = vehiclefitnessId;
		this.isFitnessValid = isFitnessValid;
		this.isFitnessSubmitted = isFitnessSubmitted;
		this.fitnessValidity = fitnessValidity;
		this.vehiclepermitId = vehiclepermitId;
		this.permitValidity = permitValidity;
		this.isPermitValid = isPermitValid;
		this.isPermitSubmitted = isPermitSubmitted;
		this.vehicleroadtaxId = vehicleroadtaxId;
		this.roadTaxValidity = roadTaxValidity;
		this.isRoadTaxValid = isRoadTaxValid;
		this.isRoadTaxSubmitted = isRoadTaxSubmitted;
		this.vehicleInsuranceId = vehicleInsuranceId;
		this.vehicleNumber = vehicleNumber;
		this.vendorName = vendorName;
		this.basicPremium = basicPremium;
		this.insuranceCompanyName = insuranceCompanyName;
		this.insuranceValidUpto = insuranceValidUpto;
		this.isInsuranceSubmitted = isInsuranceSubmitted;
		this.isInsuranceValid = isInsuranceValid;
		this.remarks = remarks;
		this.taxes = taxes;
		this.totalAmount = totalAmount;
	}

	public int getVehicleRegId() {
		return vehicleRegId;
	}

	public void setVehicleRegId(int vehicleRegId) {
		this.vehicleRegId = vehicleRegId;
	}

	public String getUnitID() {
		return unitID;
	}

	public void setUnitID(String unitID) {
		this.unitID = unitID;
	}

	public String getVendorId() {
		return vendorId;
	}

	public void setVendorId(String vendorId) {
		this.vendorId = vendorId;
	}

	public String getIsActive() {
		return isActive;
	}

	public void setIsActive(String isActive) {
		this.isActive = isActive;
	}

	public String getDocumentUpload() {
		return documentUpload;
	}

	public void setDocumentUpload(String documentUpload) {
		this.documentUpload = documentUpload;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getEffectiveDate() {
		return effectiveDate;
	}

	public void setEffectiveDate(String effectiveDate) {
		this.effectiveDate = effectiveDate;
	}

	public String getVehicleRegNo() {
		return vehicleRegNo;
	}

	public void setVehicleRegNo(String vehicleRegNo) {
		this.vehicleRegNo = vehicleRegNo;
	}

	public int getVehiclepollutionId() {
		return vehiclepollutionId;
	}

	public void setVehiclepollutionId(int vehiclepollutionId) {
		this.vehiclepollutionId = vehiclepollutionId;
	}

	public String getPollutionValidity() {
		return pollutionValidity;
	}

	public void setPollutionValidity(String pollutionValidity) {
		this.pollutionValidity = pollutionValidity;
	}

	public String getIsPollutionValid() {
		return isPollutionValid;
	}

	public void setIsPollutionValid(String isPollutionValid) {
		this.isPollutionValid = isPollutionValid;
	}

	public String getIsPollutionSubmitted() {
		return isPollutionSubmitted;
	}

	public void setIsPollutionSubmitted(String isPollutionSubmitted) {
		this.isPollutionSubmitted = isPollutionSubmitted;
	}

	public int getVehiclefitnessId() {
		return vehiclefitnessId;
	}

	public void setVehiclefitnessId(int vehiclefitnessId) {
		this.vehiclefitnessId = vehiclefitnessId;
	}

	public String getIsFitnessValid() {
		return isFitnessValid;
	}

	public void setIsFitnessValid(String isFitnessValid) {
		this.isFitnessValid = isFitnessValid;
	}

	public String getIsFitnessSubmitted() {
		return isFitnessSubmitted;
	}

	public void setIsFitnessSubmitted(String isFitnessSubmitted) {
		this.isFitnessSubmitted = isFitnessSubmitted;
	}

	public String getFitnessValidity() {
		return fitnessValidity;
	}

	public void setFitnessValidity(String fitnessValidity) {
		this.fitnessValidity = fitnessValidity;
	}

	public int getVehiclepermitId() {
		return vehiclepermitId;
	}

	public void setVehiclepermitId(int vehiclepermitId) {
		this.vehiclepermitId = vehiclepermitId;
	}

	public String getPermitValidity() {
		return permitValidity;
	}

	public void setPermitValidity(String permitValidity) {
		this.permitValidity = permitValidity;
	}

	public String getIsPermitValid() {
		return isPermitValid;
	}

	public void setIsPermitValid(String isPermitValid) {
		this.isPermitValid = isPermitValid;
	}

	public String getIsPermitSubmitted() {
		return isPermitSubmitted;
	}

	public void setIsPermitSubmitted(String isPermitSubmitted) {
		this.isPermitSubmitted = isPermitSubmitted;
	}

	public int getVehicleroadtaxId() {
		return vehicleroadtaxId;
	}

	public void setVehicleroadtaxId(int vehicleroadtaxId) {
		this.vehicleroadtaxId = vehicleroadtaxId;
	}

	public String getRoadTaxValidity() {
		return roadTaxValidity;
	}

	public void setRoadTaxValidity(String roadTaxValidity) {
		this.roadTaxValidity = roadTaxValidity;
	}

	public String getIsRoadTaxValid() {
		return isRoadTaxValid;
	}

	public void setIsRoadTaxValid(String isRoadTaxValid) {
		this.isRoadTaxValid = isRoadTaxValid;
	}

	public String getIsRoadTaxSubmitted() {
		return isRoadTaxSubmitted;
	}

	public void setIsRoadTaxSubmitted(String isRoadTaxSubmitted) {
		this.isRoadTaxSubmitted = isRoadTaxSubmitted;
	}

	public int getVehicleInsuranceId() {
		return vehicleInsuranceId;
	}

	public void setVehicleInsuranceId(int vehicleInsuranceId) {
		this.vehicleInsuranceId = vehicleInsuranceId;
	}

	public String getVehicleNumber() {
		return vehicleNumber;
	}

	public void setVehicleNumber(String vehicleNumber) {
		this.vehicleNumber = vehicleNumber;
	}

	public String getVendorName() {
		return vendorName;
	}

	public void setVendorName(String vendorName) {
		this.vendorName = vendorName;
	}

	public String getBasicPremium() {
		return basicPremium;
	}

	public void setBasicPremium(String basicPremium) {
		this.basicPremium = basicPremium;
	}

	public String getInsuranceCompanyName() {
		return insuranceCompanyName;
	}

	public void setInsuranceCompanyName(String insuranceCompanyName) {
		this.insuranceCompanyName = insuranceCompanyName;
	}

	public String getInsuranceValidUpto() {
		return insuranceValidUpto;
	}

	public void setInsuranceValidUpto(String insuranceValidUpto) {
		this.insuranceValidUpto = insuranceValidUpto;
	}

	public String getIsInsuranceSubmitted() {
		return isInsuranceSubmitted;
	}

	public void setIsInsuranceSubmitted(String isInsuranceSubmitted) {
		this.isInsuranceSubmitted = isInsuranceSubmitted;
	}

	public String getIsInsuranceValid() {
		return isInsuranceValid;
	}

	public void setIsInsuranceValid(String isInsuranceValid) {
		this.isInsuranceValid = isInsuranceValid;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getTaxes() {
		return taxes;
	}

	public void setTaxes(String taxes) {
		this.taxes = taxes;
	}

	public String getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(String totalAmount) {
		this.totalAmount = totalAmount;
	}

		

}
