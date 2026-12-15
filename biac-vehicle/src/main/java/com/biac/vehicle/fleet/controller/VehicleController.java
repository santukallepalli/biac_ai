package com.biac.vehicle.fleet.controller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.biac.vehicle.fleet.entity.Vehicle;
import com.biac.vehicle.fleet.model.MDocNotifications;
import com.biac.vehicle.fleet.model.MDropDown;
import com.biac.vehicle.fleet.model.MOtherVehicleReport;
import com.biac.vehicle.fleet.model.MParameterDetails;
import com.biac.vehicle.fleet.model.MRAGPrecen;
import com.biac.vehicle.fleet.model.MRAGSplitList;
import com.biac.vehicle.fleet.model.MRAGStatusDt;
import com.biac.vehicle.fleet.model.MRAGVehicleDt;
import com.biac.vehicle.fleet.model.MShiftAVehicleStatusReport;
import com.biac.vehicle.fleet.model.MShiftAVehicleStatusReportModel;
import com.biac.vehicle.fleet.model.MShiftReport;
import com.biac.vehicle.fleet.model.MShiftReportModel;
import com.biac.vehicle.fleet.model.MStatutorydt;
import com.biac.vehicle.fleet.model.MTotalVehicleReport;
import com.biac.vehicle.fleet.model.MUnitRouteRequest;
import com.biac.vehicle.fleet.model.MUnitRouteRequestModel;
import com.biac.vehicle.fleet.model.MVehcileDocSt;
import com.biac.vehicle.fleet.model.MVehicleDetailsReport;
import com.biac.vehicle.fleet.model.MVehicleEntryExitStatusReport;
import com.biac.vehicle.fleet.model.MVehicleParameter;
import com.biac.vehicle.fleet.model.MVehicleStatusNotAvailableReport;
import com.biac.vehicle.fleet.model.MVehicleStatusReportDaily;
import com.biac.vehicle.fleet.model.MVehicleWiseStatusReport;
import com.biac.vehicle.fleet.model.MshiftWiseVehicleStatusReport;
import com.biac.vehicle.fleet.service.VehicleService;

@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vehicle")
public class VehicleController {

	
	@Autowired
	private VehicleService vService;
	
	@PostMapping("")
	public Vehicle saveVehicle(@RequestBody Vehicle vehicle) {
		return vService.saveVehicle(vehicle);
	}
	
	@GetMapping("/all")
	public List<Vehicle> getAllVehicles(){
		return vService.getAllVehicles();
	}
	
	@GetMapping("/{vehicleId}")
	public Vehicle getVehicle(@PathVariable(name="vehicleId")Integer vehicleId) {
		return vService.getVehicle(vehicleId);
	}
	
	@PutMapping(value ="/{vehicleId}")
	public Vehicle editVehicle(@RequestBody Vehicle vehicle,@PathVariable(name="vehicleId")Integer vehicleId ) {
		return vService.editVehicle(vehicle);
	}

	
	@RequestMapping(value = "/{vehicleId}", method = RequestMethod.DELETE)
	 public void deleteVehicle(@PathVariable Integer vehicleId) {
	     vService.deleteVehicle(vehicleId);
	 }
	
	
	 @GetMapping("/search")
		public List<Vehicle> findVehicleByDateAndName(@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("fromDate") Date fromDate,
				@RequestParam("driverName") String driverName) {
		 
		 	System.out.println(fromDate +" , "+driverName);
			return vService.findByDateAndName(fromDate, driverName);
		} 
	 
	 @GetMapping("/StatutoryDocStatus")
		public List<MStatutorydt> StatutoryDocStatus(@RequestParam(name="UnitID")Integer UnitID){
			return vService.StatutoryDocStatus(UnitID);
		}
	 
	 
	 @GetMapping("/StatutoryDocReport")
		public Object StatutoryDocReport(@RequestParam(name="VendorId")Integer VendorId,@RequestParam(name="UnitID")Integer UnitID ){
			return vService.StatutoryDocReport(VendorId,UnitID);
		}
	 @GetMapping("/VehicleDetailsReport")
		public List<MVehicleDetailsReport> VehicleDetailsReport(@RequestParam(name="VendorId")Integer VendorId ){
			return vService.VehicleDetailsReport(VendorId);
		}
	 
	 @GetMapping("/VehicleDocumentStatus")
		public List<MVehcileDocSt> VehicleDocumentStatus(@RequestParam(name="VendorId")Integer VendorId , @RequestParam(name="DocType")Integer DocType, @RequestParam(name="ExpDate")Integer ExpDate){
			return vService.VehicleDocumentStatus(VendorId,DocType,ExpDate);
		}
	 
	 @GetMapping("/RagStatus")
		public List<MRAGStatusDt> RagStatus(@RequestParam(name="Year")Integer Year , @RequestParam(name="Period")String  Period,@RequestParam(name="UnitID")Integer  UnitID){
			return vService.RagStatus(Year,Period,UnitID);
		}
	 @GetMapping("/RagStatusByUnit")
		public List<MRAGStatusDt> RagStatusByUnit(@RequestParam(name="Year")Integer Year , @RequestParam(name="Period")String  Period){
			return vService.RagStatusByUnit(Year,Period);
		}
	 
	 @GetMapping("/RagStatusByUintRGB")
		public MRAGSplitList RagStatusByUnitRGB(@RequestParam(name="Year")Integer Year , @RequestParam(name="Period")String  Period,@RequestParam(name="UnitID")Integer UnitID){
			return vService.RagStatusByUnitRGB(Year,Period,UnitID);
		}
	 @GetMapping("/RagStatusByVendorRGB")
		public MRAGSplitList RagStatusByVendorRGB(@RequestParam(name="Year")Integer Year , @RequestParam(name="Period")String  Period,@RequestParam(name="VendorId")Integer VendorId){
			return vService.RagStatusByVendorRGB(Year,Period,VendorId);
		}
	    @GetMapping("/RagStatusVendorWise")
		public List<MRAGVehicleDt> RagStatusVendorWise(@RequestParam(name="VendorId")Integer VendorId,@RequestParam(name="UnitID")Integer  UnitID){
			return vService.RagStatusVendorWise(VendorId,UnitID);
		}
	    @GetMapping("/RagStatusVehicleWise")
	  		public List<MParameterDetails> RagStatusVehicleWise(@RequestParam(name="Year")Integer Year , @RequestParam(name="Period")String  Period,@RequestParam(name="VehregID")Integer VehregID){
	  			return vService.RagStatusVehicleWise(Year, Period, VehregID);
	  		}
	  	    @GetMapping("/RagStatusParamaterWise")
	  		public List<MVehicleParameter> RagStatusParamaterWise(@RequestParam(name="Year")Integer Year , @RequestParam(name="Period")String  Period,@RequestParam(name="VehregID")Integer VehregID,@RequestParam(name="PaParentID")Integer PaParentID){
	  			return vService.RagStatusParamaterWise(Year, Period, VehregID, PaParentID);
	  		}

	    @GetMapping("/getAllDailyReport")
		public List<MVehicleStatusReportDaily> getAllDailyReport(Date shiftDate, int UnitID) {
			return vService.getAllDailyReport(shiftDate, UnitID);
		}
	    
		@GetMapping("/getAllVehicleWiseReport")	
	    public List<MVehicleWiseStatusReport> getAllVehicleWiseReport(Date fromDate, Date toDate, String RouteNo) {
	    	return 	vService.getAllVehicleWiseReport(fromDate, toDate, RouteNo);
	    }
			
		@GetMapping("/getAllShiftA")
		public Object getAllShiftA(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam int entry) {
			return vService.getAllShiftA(fromDate, FromTime, ToTime, entry);
		}
		
		@GetMapping("/getAllShiftAManually")
		public Object getAllShiftAManually(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam int entry,@RequestParam int Shift) {
			return vService.getAllShiftAManually(fromDate, FromTime, ToTime, entry,Shift);
		}
		
		@GetMapping("/getAllShiftWiseInReport")
		public List<MshiftWiseVehicleStatusReport> getAllShiftWiseReport(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam int entry) {
			return vService.getAllShiftWiseReport(fromDate, FromTime, ToTime, entry);
		}
		
		@GetMapping("/getAllShiftWiseInReportManually")
		public List<MShiftAVehicleStatusReportModel> getAllShiftWiseReportManually(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam int entry,@RequestParam int Shift) {
			return vService.getAllShiftWiseReportManually(fromDate, FromTime, ToTime, entry,Shift);
		}
		
		@GetMapping("/getEntryExit")
		public List<MVehicleEntryExitStatusReport> getEntryExit(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam int entry,@RequestParam int limit) {
			return vService.getEntryExit(fromDate, FromTime, ToTime, entry, limit);
		}
		
		@GetMapping("/getEntryExitManually")
		public List<MVehicleEntryExitStatusReport> getEntryExitManually(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam int entry,@RequestParam int limit) {
			return vService.getEntryExitManually(fromDate, FromTime, ToTime, entry, limit);
		}
		
		@GetMapping("/getVehicleStatusNotAvailable")
		public List<MVehicleStatusNotAvailableReport> getVehicleStatus(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam int entry,@RequestParam int limit) {
			return vService.getVehicleStatus(fromDate, FromTime, ToTime, entry, limit);
		}
		
		@GetMapping("/getVehicleStatusNotAvailablemanually")
		public List<MVehicleStatusNotAvailableReport> getVehicleStatusManually(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam int entry,@RequestParam int limit) {
			return vService.getVehicleStatusManually(fromDate, FromTime, ToTime, entry, limit);
		}
		
		@GetMapping("/getVehicleStatusSpare")
		public List<MVehicleStatusNotAvailableReport> getVehicleStatusSpare(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam int entry,@RequestParam int limit) {
			return vService.getVehicleStatusSpare(fromDate, FromTime, ToTime, entry, limit);
		}
		
		@GetMapping("/getVehicleReport")
		public List<MShiftReport> getVehicleReport(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam String InTime,@RequestParam int entry) {
			return vService.getVehicleReport(fromDate, FromTime, ToTime, InTime, entry);
		}
		
		@GetMapping("/getVehicleReportManually")
		public List<MShiftReportModel> getVehicleReportManually(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam String InTime,@RequestParam String InTotime,@RequestParam int entry,@RequestParam int Shift) {
			return vService.getVehicleReportManually(fromDate, FromTime, ToTime, InTime, InTotime,entry,Shift);
		}
		
		
		@GetMapping("/getUnitnameAndRouteNoReport")
		public List<MUnitRouteRequest> getUnitNameAndRouteNo(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam int entry) {
			return vService.getUnitNameAndRouteNoReport(fromDate, FromTime, ToTime, entry);
		}
		
		@GetMapping("/getUnitnameAndRouteNoReportManually")
		public List<MUnitRouteRequestModel> getUnitNameAndRouteNoManually(@RequestParam("fromDate") String fromDate,@RequestParam String FromTime,@RequestParam String ToTime,@RequestParam int entry,@RequestParam int Shift) {
			return vService.getUnitNameAndRouteNoReportManually(fromDate, FromTime, ToTime, entry,Shift);
		}
		
		@GetMapping("/getTotalInAndOut")
		public List<MTotalVehicleReport> getTotalInAndOutReport(@RequestParam String fromDate,@RequestParam int entry,@RequestParam int UnitID) {
			return vService.getTotalInAndOutReport(fromDate, entry, UnitID);
		}
		
		
		@GetMapping("/getDropDown")
		public List<MDropDown> getDropDownList() {
			return vService.getDropDownList();
		}
		
		
		@GetMapping("/getOtherVehicles")
		public List<MOtherVehicleReport> getMOtherVehicleReport(@RequestParam String fromDate,@RequestParam String VehicleType,@RequestParam int entry,@RequestParam int UnitID) {
			return vService.getMOtherVehicleReport(fromDate, VehicleType, entry, UnitID);
		}
		
		
		@GetMapping("/getOtherVehicleByDaily")
		public List<MOtherVehicleReport> getMOtherVehicleReportByDept(@RequestParam String fromDate,@RequestParam String VehicleType,@RequestParam int entry,@RequestParam
				int IdDepartment) {
			return vService.getMOtherVehicleReportByDept(fromDate, VehicleType, entry, IdDepartment);
		}
		
		@GetMapping("/GetDocNotifications")
		public List<MDocNotifications> GetDocNotifications(@RequestParam int UnitID) {
			return vService.GetDocNotifications(UnitID);
		}
		
		
}
