package com.biac.vehicle.fleet.service;

import java.util.Date;
import java.util.List;

import org.springframework.web.bind.annotation.RequestParam;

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

public interface VehicleService {

    Vehicle saveVehicle(Vehicle vehicle);
	
	List<Vehicle> getAllVehicles();
	
	Vehicle getVehicle(int vehicleId);
	
	Vehicle editVehicle(Vehicle vehicle);
	
	public void deleteVehicle(int vehicleId);
	
	List<Vehicle> findByDateAndName(Date fromDate, String driverName);
	
	public List<MStatutorydt> StatutoryDocStatus(Integer UnitID);
	
	public Object StatutoryDocReport(Integer VendorId,Integer UnitID);
	
	public List<MVehicleDetailsReport> VehicleDetailsReport(Integer VendorId);
	
	 public List<MVehcileDocSt> VehicleDocumentStatus(Integer VendorId , Integer DocType, Integer ExpDate);
	 
	 public List<MRAGStatusDt> RagStatus( Integer Year, String Period,Integer UnitID);
	 
	 public List<MRAGStatusDt> RagStatusByUnit( Integer Year, String Period);
	 
	 public MRAGSplitList RagStatusByUnitRGB( Integer Year, String Period,Integer UnitID);
	 
	 public MRAGSplitList RagStatusByVendorRGB( Integer Year, String Period,Integer VendorId);
	 
	 public List<MRAGVehicleDt> RagStatusVendorWise(Integer VendorId,Integer UnitID);
	 
     public List<MParameterDetails> RagStatusVehicleWise(Integer Year , String  Period,Integer VehregID);
	 
	 public List<MVehicleParameter> RagStatusParamaterWise(Integer Year , String  Period,Integer VehregID,Integer PaParentID);
	 
	public List<MVehicleStatusReportDaily>  getAllDailyReport(Date shiftDate,int UnitID);
	
	public List<MVehicleWiseStatusReport>  getAllVehicleWiseReport(Date fromDate,Date toDate,String RouteNo);

	public Object  getAllShiftA(String fromDate,String FromTime,String ToTime,int entry);
	
	public Object  getAllShiftAManually(String fromDate,String FromTime,String ToTime,int entry,int Shift);
	
	public List<MshiftWiseVehicleStatusReport>  getAllShiftWiseReport(String fromDate,String FromTime,String ToTime,int entry);
	
	public List<MShiftAVehicleStatusReportModel>  getAllShiftWiseReportManually(String fromDate,String FromTime,String ToTime,int entry,int Shift);
	
	public List<MVehicleEntryExitStatusReport>  getEntryExit(String fromDate,String FromTime,String ToTime,int entry,int limit);
	
	public List<MVehicleEntryExitStatusReport>  getEntryExitManually(String fromDate,String FromTime,String ToTime,int entry,int limit);

	public List<MVehicleStatusNotAvailableReport>  getVehicleStatus(String fromDate,String FromTime,String ToTime,int entry,int limit);
	
	public List<MVehicleStatusNotAvailableReport>  getVehicleStatusManually(String fromDate,String FromTime,String ToTime,int entry,int limit);
	
	public List<MVehicleStatusNotAvailableReport>  getVehicleStatusSpare(String fromDate,String FromTime,String ToTime,int entry,int limit);

	public List<MShiftReport>  getVehicleReport(String fromDate,String FromTime,String ToTime,String InTime,int entry);
	
	public List<MShiftReportModel>  getVehicleReportManually(String fromDate,String FromTime,String ToTime,String InTime,String InTotime,int entry,int Shift);

	public List<MUnitRouteRequest>  getUnitNameAndRouteNoReport(String fromDate,String FromTime,String ToTime,int entry);
	
	public List<MUnitRouteRequestModel>  getUnitNameAndRouteNoReportManually(String fromDate,String FromTime,String ToTime,int entry,int Shift);
	
    public List<MTotalVehicleReport>  getTotalInAndOutReport(String fromDate,int entry,int UnitID);
	
	public List<MDropDown>  getDropDownList();
		
	public List<MOtherVehicleReport> getMOtherVehicleReport(String fromDate,String VehicleType,int entry,int UnitID);

	public List<MOtherVehicleReport> getMOtherVehicleReportByDept(String fromDate,String VehicleType,int entry,int IdDepartment);
	
	public List<MDocNotifications> GetDocNotifications(int UnitID);

}
