package com.biac.vehicle.fleet.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.SqlResultSetMappings;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.biac.vehicle.fleet.model.MDocNotifications;
import com.biac.vehicle.fleet.model.MDropDown;
import com.biac.vehicle.fleet.model.MOtherVehicleReport;
import com.biac.vehicle.fleet.model.MParameterDetails;
import com.biac.vehicle.fleet.model.MRAGPrecen;
import com.biac.vehicle.fleet.model.MRAGStatusDt;
import com.biac.vehicle.fleet.model.MRAGVehicleDt;
import com.biac.vehicle.fleet.model.MShiftAVehicleStatusReport;
import com.biac.vehicle.fleet.model.MShiftReport;
import com.biac.vehicle.fleet.model.MTotalVehicleReport;
import com.biac.vehicle.fleet.model.MStatutoryDocReport;
import com.biac.vehicle.fleet.model.MStatutorydt;
import com.biac.vehicle.fleet.model.MUnitRouteRequest;
import com.biac.vehicle.fleet.model.MVehicleDetailsReport;
import com.biac.vehicle.fleet.model.MVehicleDocumentStatus;
import com.biac.vehicle.fleet.model.MVehicleEntryExitStatusReport;
import com.biac.vehicle.fleet.model.MVehicleParameter;
import com.biac.vehicle.fleet.model.MVehicleStatusNotAvailableReport;
import com.biac.vehicle.fleet.model.MVehicleStatusReportDaily;
import com.biac.vehicle.fleet.model.MVehicleWiseStatusReport;
import com.biac.vehicle.fleet.model.MVendorDetails;
import com.biac.vehicle.fleet.model.MshiftWiseVehicleStatusReport;
import com.biac.vehicle.fleet.model.MshiftWiseVehicleStatusReportMan;
import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@SqlResultSetMappings({
	   
	 @SqlResultSetMapping(
	            name = "Statutorymapping",
	            classes = @ConstructorResult(
	                    targetClass = MStatutorydt.class,
	                    columns = {
	                        @ColumnResult(name = "VendorID",type = Integer.class),
	                        @ColumnResult(name = "VendorName",type = String.class),
	                        @ColumnResult(name = "NoofBusses",type = String.class),
	                        @ColumnResult(name = "ValidInsureance",type = String.class),
	                        @ColumnResult(name = "InsureanceExpired",type = String.class),
	                        @ColumnResult(name = "ValidRaodTax",type = String.class),
	                        @ColumnResult(name = "RoadTaxExpired",type = String.class),
	                        @ColumnResult(name = "ValidPollution",type = String.class),
	                        @ColumnResult(name = "PollutionExpired",type = String.class),
	                        @ColumnResult(name = "ValidFitness",type = String.class),
	                        @ColumnResult(name = "FitnessExpired",type = String.class),
	                        @ColumnResult(name = "ValidPermit",type = String.class),
	                        @ColumnResult(name = "PermitExpired",type = String.class),
	                        @ColumnResult(name = "OverAllScore",type = String.class),
	                        @ColumnResult(name = "Deviations",type = String.class)
	                        })),
	 
	 
	 
	 @SqlResultSetMapping(
	            name = "StatutoryDocReportmapping",
	            classes = @ConstructorResult(
	                    targetClass = MStatutoryDocReport.class,
	                    columns = {
	                        @ColumnResult(name = "VendorID",type = Integer.class),
	                        @ColumnResult(name = "VendorName",type = String.class),
	                        @ColumnResult(name = "NoofBusses",type = String.class),
	                        @ColumnResult(name = "InsureanceSub",type = String.class),
	                        @ColumnResult(name = "InsureanceNotSub",type = String.class),
	                        @ColumnResult(name = "ValidInsureance",type = String.class),
	                        @ColumnResult(name = "InsureanceExpired",type = String.class),
	                        @ColumnResult(name = "FitnessSub",type = String.class),
	                        @ColumnResult(name = "FitnessNotSub",type = String.class),
	                        @ColumnResult(name = "ValidFitness",type = String.class),
	                        @ColumnResult(name = "FitnessExpired",type = String.class),
	                        @ColumnResult(name = "PermitSub",type = String.class),
	                        @ColumnResult(name = "PermitNotSub",type = String.class),
	                        @ColumnResult(name = "ValidPermit",type = String.class),
	                        @ColumnResult(name = "PermitExpired",type = String.class),
	                        @ColumnResult(name = "PollutionSub",type = String.class),
	                        @ColumnResult(name = "PollutionNotSub",type = String.class),
	                        @ColumnResult(name = "ValidPollution",type = String.class),
	                        @ColumnResult(name = "PollutionExpired",type = String.class),
	                        @ColumnResult(name = "RaodTaxSub",type = String.class),
	                        @ColumnResult(name = "RoadTaxNotSub",type = String.class),
	                        @ColumnResult(name = "ValidRaodTax",type = String.class),
	                        @ColumnResult(name = "RoadTaxExpired",type = String.class)
	                        })),
	 
	 @SqlResultSetMapping(
	            name = "VehicleDetailsReportmapping",
	            classes = @ConstructorResult(
	                    targetClass = MVehicleDetailsReport.class,
	                    columns = {
	                    		 @ColumnResult(name = "VendorID",type = Integer.class),
	 	                        @ColumnResult(name = "VendorName ",type = String.class),
	 	                        @ColumnResult(name = "SeatingCapacity",type = Integer.class),
	 	                        @ColumnResult(name = "VehicleRegNo",type = String.class),
	 	                        @ColumnResult(name = "Manfacture",type = String.class),
	 	                        @ColumnResult(name = "ManufactureDate",type = String.class),
	 	                        @ColumnResult(name = "EffectiveDate",type = String.class),
	 	                        @ColumnResult(name = "IsRoadTaxSubmitted",type = String.class),
	 	                        @ColumnResult(name = "RoadTaxIsvalid",type = String.class),
	 	                        @ColumnResult(name = "RaodTaxValidity",type = String.class),
	 	                        @ColumnResult(name = "UnitName",type = String.class),
	 	                        @ColumnResult(name = "RouteID",type = Integer.class),
	 	                        @ColumnResult(name = "RouteName",type = String.class),
	 	                        @ColumnResult(name = "RegistrationNumber",type = String.class),
	 	                        @ColumnResult(name = "VehicleModel",type = String.class),
	 	                        @ColumnResult(name = "DateOfMfg",type = String.class),
	 	                        @ColumnResult(name = "DateOfReg",type = String.class),
	 	                        @ColumnResult(name = "InsureanceCompany",type = String.class),
	 	                        @ColumnResult(name = "BasicPremium",type = String.class),
	 	                        @ColumnResult(name = "Taxes",type = String.class),
	 	                        @ColumnResult(name = "TotalAmount",type = String.class),
	 	                        @ColumnResult(name = "InsureanceValidity",type = String.class),
	 	                        @ColumnResult(name = "InsureanceSunmitted",type = String.class),
	 	                        @ColumnResult(name = "InsureanceIsvalid",type = String.class),
	 	                        @ColumnResult(name = "RoadTaxSubmitted",type = String.class),
	 	                        @ColumnResult(name = "PollutionValidity",type = String .class),
	 	                        @ColumnResult(name = "PollutionSumbitted",type = String.class),
	 	                        @ColumnResult(name = "PollutionIsvalid",type = String.class),
	 	                        @ColumnResult(name = "FitnessValidity",type = String.class),
	 	                        @ColumnResult(name = "FitnessSubmitted",type = String.class),
	 	                        @ColumnResult(name = "FitnessIsValid",type = String.class),
	 	                        @ColumnResult(name = "PermitValidity",type = String.class),
	 	                        @ColumnResult(name = "PermitSubmitted",type = String.class),
	 	                        @ColumnResult(name = "PermitIsValid",type = String.class)
	                        
	                        })),
	 
	 @SqlResultSetMapping(
	            name = "VendorDetailsmapping",
	            classes = @ConstructorResult(
	                    targetClass = MVendorDetails.class,
	                    columns = {
	                        @ColumnResult(name = "VendorID",type = Integer.class),
	                        @ColumnResult(name = "VendorName",type = String.class)
	                        
	                        })),
	 
	
	 @SqlResultSetMapping(
	            name = "VehicleDocumentStatusmapping",
	            classes = @ConstructorResult(
	                    targetClass = MVehicleDocumentStatus.class,
	                    columns = {
	                        @ColumnResult(name = "VendorID",type = Integer.class),
	                        @ColumnResult(name = "vehicleRegId",type = Integer.class),
	                        @ColumnResult(name = "vehicleRegNo",type = String.class),
	                        @ColumnResult(name = "Remarks",type = String.class),
	                        @ColumnResult(name = "ExpiresOn",type = String.class)
		                              
	                        })),
	 
	 @SqlResultSetMapping(
	            name = "MRAGStatusDtmapping",
	            classes = @ConstructorResult(
	                    targetClass = MRAGStatusDt.class,
	                    columns = {
	                        @ColumnResult(name = "VendorID",type = Integer.class),
	                        @ColumnResult(name = "VendorName",type = String.class),
	                        @ColumnResult(name = "NoofBusses",type = String.class),
	                        @ColumnResult(name = "RagStatusPresent",type = String.class)
	                                  
	                        })),
	 
   
	 @SqlResultSetMapping(
	            name = "MRAGVehicleDtmapping",
	            classes = @ConstructorResult(
	                    targetClass = MRAGVehicleDt.class,
	                    columns = {
	                        @ColumnResult(name = "RouteID",type = Integer.class),
	                        @ColumnResult(name = "RouteNo",type = String.class),
	                        @ColumnResult(name = "UnitName",type = String.class),
	                        @ColumnResult(name = "UnitID",type = Integer.class),
	                        @ColumnResult(name = "RegistrationNumber",type = String.class), 
	                        @ColumnResult(name = "Model",type = String.class) 
	                        })),
	 
	 
	 @SqlResultSetMapping(
	            name = "MParameterDetailsmapping",
	            classes = @ConstructorResult(
	                    targetClass = MParameterDetails.class,
	                    columns = {
	                        @ColumnResult(name = "ParameterId",type = Integer.class),
	                        @ColumnResult(name = "ParameterName",type = String.class),
	                        @ColumnResult(name = "TotalPoints",type = String.class),
	                        @ColumnResult(name = "ObtainedPoints",type = String.class),
	                        @ColumnResult(name = "RagPresentage",type = String.class)
	                        })),
	
	
	 @SqlResultSetMapping(
	            name = "MVehicleParametermapping",
	            classes = @ConstructorResult(
	                    targetClass = MVehicleParameter.class,
	                    columns = {
	                        @ColumnResult(name = "ParameterName",type = String.class),
	                        @ColumnResult(name = "MaxScore",type = Integer.class),
	                        @ColumnResult(name = "Obtained",type = Integer.class),
	                        @ColumnResult(name = "Remarks",type = String.class),
	                        @ColumnResult(name = "notapplicable",type = Boolean.class)
	                       // @ColumnResult(name = "TotalPoints",type = Integer.class),
	                       // @ColumnResult(name = "ObtainedPoints",type = Integer.class),
	                        //@ColumnResult(name = "RagPercentage",type = Integer.class)
	                        })),
	 
	 
	 @SqlResultSetMapping(
	            name = "MShiftAVehicleStatusReportmapping",
	            classes = @ConstructorResult(
	                    targetClass = MShiftAVehicleStatusReport.class,
	                    columns = {
	                       
	                        @ColumnResult(name = "TotalVehicles",type = String.class),
	                        @ColumnResult(name = "InAndOut",type = String.class),  
	                        @ColumnResult(name = "InAndOutPercentage",type = String.class)
	                        
	                        })),
	
	
	 
	 @SqlResultSetMapping(
	            name = "MshiftWiseVehicleStatusReportmapping",
	            classes = @ConstructorResult(
	                    targetClass = MshiftWiseVehicleStatusReport.class,
	                    columns = {
	                       
	                        @ColumnResult(name = "Unitname",type = String.class),
	                        @ColumnResult(name = "TotalVehicles",type = Integer.class),
	                        @ColumnResult(name = "InAndOut",type = Integer.class),  
	                        @ColumnResult(name = "InAndOutPercentage",type = Integer.class)
	                       
	                        })),
	 
	 @SqlResultSetMapping(
	            name = "MshiftWiseVehicleStatusReportmappingMan",
	            classes = @ConstructorResult(
	                    targetClass = MshiftWiseVehicleStatusReportMan.class,
	                    columns = {
	                    	@ColumnResult(name = "UnitID",type = Integer.class),
	                        @ColumnResult(name = "Unitname",type = String.class),
	                        @ColumnResult(name = "TotalVehicles",type = Integer.class),
	                       
	                       
	                        })),
	

	 
	 @SqlResultSetMapping(
	            name = "MVehicleEntryExitStatusReportmapping",
	            classes = @ConstructorResult(
	                    targetClass = MVehicleEntryExitStatusReport.class,
	                    columns = {
	                       
	                        @ColumnResult(name = "UnitName",type = String.class),
	                        @ColumnResult(name = "VehicleNumber",type = String.class),
	                        @ColumnResult(name = "RouteNo",type = String.class),
	                        @ColumnResult(name = "InAndOutTime",type = String.class),  
	                        @ColumnResult(name = "EmpID",type = String.class),
	                        @ColumnResult(name = "Id",type = String.class),
	                        @ColumnResult(name = "remarks",type = String.class),
	                        @ColumnResult(name = "status",type = String.class)
	                        })),


	 @SqlResultSetMapping(
	            name = "MVehicleStatusNotAvailableReportmapping",
	            classes = @ConstructorResult(
	                    targetClass = MVehicleStatusNotAvailableReport.class,
	                    columns = {              
	                        @ColumnResult(name = "VehicleNo",type = String.class),
	                        @ColumnResult(name = "RouteNo",type = String.class),
	                        @ColumnResult(name = "VehicleID",type = String.class),
	                        @ColumnResult(name = "DeptID",type = String.class)
	                        })),


	 
	 @SqlResultSetMapping(
	            name = "MShiftReportmapping",
	            classes = @ConstructorResult(
	                    targetClass = MShiftReport.class,
	                    columns = {              
	                        @ColumnResult(name = "UnitName",type = String.class),
	                        @ColumnResult(name = "TotalVehicles",type = String.class), 
	                        @ColumnResult(name = "INTransit",type = String.class),
	                        @ColumnResult(name = "INCount",type = String.class),
	                        @ColumnResult(name = "InPercentage",type = String.class)
	                        })),
	 
	 
	 
	 @SqlResultSetMapping(
	            name = "MVehicleWiseStatusReportmapping",
	            classes = @ConstructorResult(
	                    targetClass = MVehicleWiseStatusReport.class,
	                    columns = {              
	                        @ColumnResult(name = "RouteNo",type = String.class),
	                        @ColumnResult(name = "Date",type = String.class), 
	                        @ColumnResult(name = "RegistrationNo",type = String.class),
	                        @ColumnResult(name = "MorningShiftIn",type = String.class),
	                        @ColumnResult(name = "MorningShiftInTime",type = String.class),
	                        @ColumnResult(name = "MorningShiftOut",type = String.class),
	                        @ColumnResult(name = "MorningShiftOutTime",type = String.class),
	                        @ColumnResult(name = "AfternoonShiftIn",type = String.class),
	                        @ColumnResult(name = "AfternoonShiftInTime",type = String.class),
	                        @ColumnResult(name = "AfternoonShiftOut",type = String.class),
	                        @ColumnResult(name = "AfternoonShiftOutTime",type = String.class),
	                        @ColumnResult(name = "EveningShiftIn",type = String.class),
	                        @ColumnResult(name = "EveningShiftInTime",type = String.class),
	                        @ColumnResult(name = "EveningShiftOut",type = String.class),
	                        @ColumnResult(name = "EveningShiftOutTime",type = String.class),
	                        @ColumnResult(name = "VehicleRegId",type = Integer.class),
	                        @ColumnResult(name = "UnitID",type = Integer.class),
	                        @ColumnResult(name = "fromDate",type = String.class),
	                        @ColumnResult(name = "toDate",type = String.class)
	                        })),
	 
	 
	 
	 @SqlResultSetMapping(
	            name = "MVehicleStatusReportDailymapping",
	            classes = @ConstructorResult(
	                    targetClass = MVehicleStatusReportDaily.class,
	                    columns = {              
	                        @ColumnResult(name = "RouteNo",type = String.class),
	                        @ColumnResult(name = "VehicleNo",type = String.class), 
	                        @ColumnResult(name = "Remarks",type = String.class),
	                        @ColumnResult(name = "MorningShiftIn",type = String.class),
	                        @ColumnResult(name = "MorningShiftInTime",type = String.class),
	                        @ColumnResult(name = "MorningShiftOut",type = String.class),
	                        @ColumnResult(name = "MorningShiftOutTime",type = String.class),
	                        @ColumnResult(name = "AfternoonShiftIn",type = String.class),
	                        @ColumnResult(name = "AfternoonShiftInTime",type = String.class),
	                        @ColumnResult(name = "AfternoonShiftOut",type = String.class),
	                        @ColumnResult(name = "AfternoonShiftOutTime",type = String.class),
	                        @ColumnResult(name = "EveningShiftIn",type = String.class),
	                        @ColumnResult(name = "EveningShiftInTime",type = String.class),
	                        @ColumnResult(name = "EveningShiftOut",type = String.class),
	                        @ColumnResult(name = "EveningShiftOutTime",type = String.class),
	                        @ColumnResult(name = "VehicleRegId",type = Integer.class),
	                        @ColumnResult(name = "UnitID",type = Integer.class),
	                        @ColumnResult(name = "shiftDate",type = String.class)
	                        })),
	 
	 
	 @SqlResultSetMapping(
	            name = "MUnitRouteRequestmapping",
	            classes = @ConstructorResult(
	                    targetClass = MUnitRouteRequest.class,
	                    columns = {
	                        @ColumnResult(name = "UnitName",type = String.class),
	                        @ColumnResult(name = "RouteNumbers",type = String.class),
	                        @ColumnResult(name = "INCount",type = String.class),
	                        @ColumnResult(name = "InPrecentage",type = String.class)
	                        })),
	 
	 @SqlResultSetMapping(
	            name = "MRAGPrecentagemapping",
	            classes = @ConstructorResult(
	                    targetClass = MRAGPrecen.class,
	                    columns = {
	                        @ColumnResult(name = "VegregID",type = String.class),
	                        @ColumnResult(name = "Precentage",type = Integer.class),
	                        @ColumnResult(name = "VehicleRegNo",type = String.class),
	                        @ColumnResult(name = "Manfacture",type = String.class),
	                        @ColumnResult(name = "UnitName",type = String.class),
	                        @ColumnResult(name = "UnitID",type = Integer.class)
	                        })),
	 
	 @SqlResultSetMapping(
	            name = "MTotalVehicleReportmapping",
	            classes = @ConstructorResult(
	                    targetClass = MTotalVehicleReport.class,
	                    columns = {
	                        @ColumnResult(name = "vehicleID",type = String.class),
	                        @ColumnResult(name = "Vehicle",type = String.class),
	                        @ColumnResult(name = "INOutCount",type = String.class)
	                        })),
	 
	 
	 @SqlResultSetMapping(
	            name = "MDropDownmapping",
	            classes = @ConstructorResult(
	                    targetClass = MDropDown.class,
	                    columns = {
	                        @ColumnResult(name = "vehicleID",type = String.class),
	                        @ColumnResult(name = "VehicleType",type = String.class)
	                        })),
	 
	 
	 @SqlResultSetMapping(
	            name = "MOtherVehicleReportmapping",
	            classes = @ConstructorResult(
	                    targetClass = MOtherVehicleReport.class,
	                    columns = {
	                        @ColumnResult(name = "Vendor",type = String.class),
	                        @ColumnResult(name = "VehicleType",type = String.class),
	                        @ColumnResult(name = "VehicleNumber",type = String.class),
	                        @ColumnResult(name = "InOutTime",type = String.class),
	                        @ColumnResult(name = "UnitName",type = String.class)
	                        })),
	 
	 @SqlResultSetMapping(
	            name = "MDocNotificationMapping",
	            classes = @ConstructorResult(
	                    targetClass = MDocNotifications.class,
	                    columns = {
	                        @ColumnResult(name = "DocType",type = String.class),
	                        @ColumnResult(name = "VendorName",type = String.class),
	                        @ColumnResult(name = "VehicleRegId",type = String.class),
	                        @ColumnResult(name = "VehicleRegNo",type = String.class),
	                        @ColumnResult(name = "Remarks",type = String.class),
	                        @ColumnResult(name = "ExpiresOn",type = String.class)
	                        }))

	 
})
@Table(name="VEHICLE_TBL")
public class Vehicle implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VEHICLE_GATEPASS_ID")
	private int vehicleGatePassId;
	
	@Column(name = "DRIVER_NAME")
	private String driverName;
	
	@Column(name = "CLEANER_NAME")
	private String cleanerName;
	
	@Column(name = "DRIVER_MOBILE")
	private String driverMobile;
	
	@Column(name = "VEHICLE_NUMBER")
	private String vehicleNumber;
	
	@Column(name = "UNIT")
	private String unit;
	
	@Column(name = "TYPE_OF_VEHICLE")
	private String typeOfVehicle;
	
	@Column(name = "CONTAINER_NO")
	private String containerNo;
	
	@Column(name = "AADHAR_NO")
	private String aadharNo;
	
	@Column(name = "PURPOSE_OF_VISIT")
	private String purposeOfVisit;
	
	@Column(name = "GENDER")
	private String gender;
	
	@Column(name="CHECKIN_FROM_DATE")
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	private Date fromDate;
	
	@Column(name="CHECKIN_TO_DATE")
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	private Date toDate;
	
	@Temporal(TemporalType.TIME)
	@Column(name="CHECKIN_TIME")
	private Date checkInTime;
	
	@Temporal(TemporalType.TIME)
	@Column(name="CHECKOUT_TIME")
	private Date checkOutTime;
	
	@Column(name="MULTIPLE_DAYS")
	private Boolean multipleDays;
	
	@Column(name="MULTIPLE_TIMES")
	private Boolean multipleTimes;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Column(name="CREATE_DATE")
	private Date createDate;

	@Column(name="CREATE_USER")
	private Integer createUser;
	
	@Column(name="STATUS")
	private Integer Status;
	
	@Column(name="OTP")
	private Integer otp;
	
	@Column(name="GATEPASS_TYPE")
	private Integer gatePassType;

	public int getVehicleGatePassId() {
		return vehicleGatePassId;
	}

	public void setVehicleGatePassId(int vehicleGatePassId) {
		this.vehicleGatePassId = vehicleGatePassId;
	}

	public String getDriverName() {
		return driverName;
	}

	public void setDriverName(String driverName) {
		this.driverName = driverName;
	}

	public String getCleanerName() {
		return cleanerName;
	}

	public void setCleanerName(String cleanerName) {
		this.cleanerName = cleanerName;
	}

	public String getDriverMobile() {
		return driverMobile;
	}

	public void setDriverMobile(String driverMobile) {
		this.driverMobile = driverMobile;
	}

	public String getVehicleNumber() {
		return vehicleNumber;
	}

	public void setVehicleNumber(String vehicleNumber) {
		this.vehicleNumber = vehicleNumber;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getTypeOfVehicle() {
		return typeOfVehicle;
	}

	public void setTypeOfVehicle(String typeOfVehicle) {
		this.typeOfVehicle = typeOfVehicle;
	}

	public String getContainerNo() {
		return containerNo;
	}

	public void setContainerNo(String containerNo) {
		this.containerNo = containerNo;
	}

	public String getAadharNo() {
		return aadharNo;
	}

	public void setAadharNo(String aadharNo) {
		this.aadharNo = aadharNo;
	}

	public String getPurposeOfVisit() {
		return purposeOfVisit;
	}

	public void setPurposeOfVisit(String purposeOfVisit) {
		this.purposeOfVisit = purposeOfVisit;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public Date getFromDate() {
		return fromDate;
	}

	public void setFromDate(Date fromDate) {
		this.fromDate = fromDate;
	}

	public Date getToDate() {
		return toDate;
	}

	public void setToDate(Date toDate) {
		this.toDate = toDate;
	}

	public Date getCheckInTime() {
		return checkInTime;
	}

	public void setCheckInTime(Date checkInTime) {
		this.checkInTime = checkInTime;
	}

	public Date getCheckOutTime() {
		return checkOutTime;
	}

	public void setCheckOutTime(Date checkOutTime) {
		this.checkOutTime = checkOutTime;
	}

	public Boolean getMultipleDays() {
		return multipleDays;
	}

	public void setMultipleDays(Boolean multipleDays) {
		this.multipleDays = multipleDays;
	}

	public Boolean getMultipleTimes() {
		return multipleTimes;
	}

	public void setMultipleTimes(Boolean multipleTimes) {
		this.multipleTimes = multipleTimes;
	}

	public Date getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Date createDate) {
		this.createDate = createDate;
	}

	public Integer getCreateUser() {
		return createUser;
	}

	public void setCreateUser(Integer createUser) {
		this.createUser = createUser;
	}

	public Integer getStatus() {
		return Status;
	}

	public void setStatus(Integer status) {
		Status = status;
	}

	public Integer getOtp() {
		return otp;
	}

	public void setOtp(Integer otp) {
		this.otp = otp;
	}

	public Integer getGatePassType() {
		return gatePassType;
	}

	public void setGatePassType(Integer gatePassType) {
		this.gatePassType = gatePassType;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((Status == null) ? 0 : Status.hashCode());
		result = prime * result + ((aadharNo == null) ? 0 : aadharNo.hashCode());
		result = prime * result + ((checkInTime == null) ? 0 : checkInTime.hashCode());
		result = prime * result + ((checkOutTime == null) ? 0 : checkOutTime.hashCode());
		result = prime * result + ((cleanerName == null) ? 0 : cleanerName.hashCode());
		result = prime * result + ((containerNo == null) ? 0 : containerNo.hashCode());
		result = prime * result + ((createDate == null) ? 0 : createDate.hashCode());
		result = prime * result + ((createUser == null) ? 0 : createUser.hashCode());
		result = prime * result + ((driverMobile == null) ? 0 : driverMobile.hashCode());
		result = prime * result + ((driverName == null) ? 0 : driverName.hashCode());
		result = prime * result + ((fromDate == null) ? 0 : fromDate.hashCode());
		result = prime * result + ((gatePassType == null) ? 0 : gatePassType.hashCode());
		result = prime * result + ((gender == null) ? 0 : gender.hashCode());
		result = prime * result + ((multipleDays == null) ? 0 : multipleDays.hashCode());
		result = prime * result + ((multipleTimes == null) ? 0 : multipleTimes.hashCode());
		result = prime * result + ((otp == null) ? 0 : otp.hashCode());
		result = prime * result + ((purposeOfVisit == null) ? 0 : purposeOfVisit.hashCode());
		result = prime * result + ((toDate == null) ? 0 : toDate.hashCode());
		result = prime * result + ((typeOfVehicle == null) ? 0 : typeOfVehicle.hashCode());
		result = prime * result + ((unit == null) ? 0 : unit.hashCode());
		result = prime * result + vehicleGatePassId;
		result = prime * result + ((vehicleNumber == null) ? 0 : vehicleNumber.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Vehicle other = (Vehicle) obj;
		if (Status == null) {
			if (other.Status != null)
				return false;
		} else if (!Status.equals(other.Status))
			return false;
		if (aadharNo == null) {
			if (other.aadharNo != null)
				return false;
		} else if (!aadharNo.equals(other.aadharNo))
			return false;
		if (checkInTime == null) {
			if (other.checkInTime != null)
				return false;
		} else if (!checkInTime.equals(other.checkInTime))
			return false;
		if (checkOutTime == null) {
			if (other.checkOutTime != null)
				return false;
		} else if (!checkOutTime.equals(other.checkOutTime))
			return false;
		if (cleanerName == null) {
			if (other.cleanerName != null)
				return false;
		} else if (!cleanerName.equals(other.cleanerName))
			return false;
		if (containerNo == null) {
			if (other.containerNo != null)
				return false;
		} else if (!containerNo.equals(other.containerNo))
			return false;
		if (createDate == null) {
			if (other.createDate != null)
				return false;
		} else if (!createDate.equals(other.createDate))
			return false;
		if (createUser == null) {
			if (other.createUser != null)
				return false;
		} else if (!createUser.equals(other.createUser))
			return false;
		if (driverMobile == null) {
			if (other.driverMobile != null)
				return false;
		} else if (!driverMobile.equals(other.driverMobile))
			return false;
		if (driverName == null) {
			if (other.driverName != null)
				return false;
		} else if (!driverName.equals(other.driverName))
			return false;
		if (fromDate == null) {
			if (other.fromDate != null)
				return false;
		} else if (!fromDate.equals(other.fromDate))
			return false;
		if (gatePassType == null) {
			if (other.gatePassType != null)
				return false;
		} else if (!gatePassType.equals(other.gatePassType))
			return false;
		if (gender == null) {
			if (other.gender != null)
				return false;
		} else if (!gender.equals(other.gender))
			return false;
		if (multipleDays == null) {
			if (other.multipleDays != null)
				return false;
		} else if (!multipleDays.equals(other.multipleDays))
			return false;
		if (multipleTimes == null) {
			if (other.multipleTimes != null)
				return false;
		} else if (!multipleTimes.equals(other.multipleTimes))
			return false;
		if (otp == null) {
			if (other.otp != null)
				return false;
		} else if (!otp.equals(other.otp))
			return false;
		if (purposeOfVisit == null) {
			if (other.purposeOfVisit != null)
				return false;
		} else if (!purposeOfVisit.equals(other.purposeOfVisit))
			return false;
		if (toDate == null) {
			if (other.toDate != null)
				return false;
		} else if (!toDate.equals(other.toDate))
			return false;
		if (typeOfVehicle == null) {
			if (other.typeOfVehicle != null)
				return false;
		} else if (!typeOfVehicle.equals(other.typeOfVehicle))
			return false;
		if (unit == null) {
			if (other.unit != null)
				return false;
		} else if (!unit.equals(other.unit))
			return false;
		if (vehicleGatePassId != other.vehicleGatePassId)
			return false;
		if (vehicleNumber == null) {
			if (other.vehicleNumber != null)
				return false;
		} else if (!vehicleNumber.equals(other.vehicleNumber))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "Vehicle [vehicleGatePassId=" + vehicleGatePassId + ", driverName=" + driverName + ", cleanerName="
				+ cleanerName + ", driverMobile=" + driverMobile + ", vehicleNumber=" + vehicleNumber + ", unit=" + unit
				+ ", typeOfVehicle=" + typeOfVehicle + ", containerNo=" + containerNo + ", aadharNo=" + aadharNo
				+ ", purposeOfVisit=" + purposeOfVisit + ", gender=" + gender + ", fromDate=" + fromDate + ", toDate="
				+ toDate + ", checkInTime=" + checkInTime + ", checkOutTime=" + checkOutTime + ", multipleDays="
				+ multipleDays + ", multipleTimes=" + multipleTimes + ", createDate=" + createDate + ", createUser="
				+ createUser + ", Status=" + Status + ", otp=" + otp + ", gatePassType=" + gatePassType + "]";
	}
	
	
	
	
			
	
	
	
}
