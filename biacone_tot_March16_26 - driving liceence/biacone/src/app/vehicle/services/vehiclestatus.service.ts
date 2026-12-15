import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VehicleStatusNotAvailableModel, VehicleEventsModel, RouteNoModel,VehicleEmployeeModel } from '../models/mshiftwisevehiclestatusreport.model';
@Injectable({
    providedIn: 'root'
})
export class VehicleStatusService {
    private baseUrl = environment.vehicleApiUrl + 'api/vehicle';
    private eventbaseUrl = environment.vehicleApiUrl + 'api/vehicleEvents';
    private employeebaseUrl = environment.vehicleApiUrl + 'api/vehicleEmployee';
    constructor(private httpClient: HttpClient) { }
    getAllShiftWiseReport(fromDate:string,FromTime:string,ToTime:string,entry:number) {
        return this.httpClient.get(this.baseUrl + "/getAllShiftWiseInReport?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry);
    }
    geAllVehiclestotal(fromDate:string,FromTime:string,ToTime:string,entry:number) {
        return this.httpClient.get(this.baseUrl + "/getAllShiftA?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry);
    }
    getEntryExit(fromDate:string,FromTime:string,ToTime:string,entry:number,limit:number) {
        return this.httpClient.get(this.baseUrl + "/getEntryExit?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry+"&limit="+limit);
    }
    getVehicleStatusNotAvailable(fromDate:string,FromTime:string,ToTime:string,entry:number,limit:number) {
        return this.httpClient.get(this.baseUrl + "/getVehicleStatusNotAvailable?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry+"&limit="+limit);
    }
    getVehicleReport(fromDate:string,FromTime:string,ToTime:string,InTime:String,entry:number) {
        return this.httpClient.get(this.baseUrl + "/getVehicleReport?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&InTime="+InTime+"&entry="+entry);
    }
    getAllRouteNo(){
        return this.httpClient.get(this.employeebaseUrl + "/getIdAndRouteNo");
    }
    saveVehicelEvent(eventData:VehicleEventsModel){
        return this.httpClient.post(this.eventbaseUrl, eventData);
    }
    updateVehiclerouteChange(tLastName:string,iEmployeeNum:number){
        return this.httpClient.get(this.employeebaseUrl + "/updateLastName?tLastName="+tLastName+"&iEmployeeNum="+iEmployeeNum);
    }
    saveVehicelEmployee(empData:VehicleEmployeeModel){
        return this.httpClient.post(this.employeebaseUrl, empData);
    }
    VehicleEmployeeInActive(iEmployeeNum:number){
        return this.httpClient.get(this.employeebaseUrl + "/employeeInActive?iEmployeeNum="+iEmployeeNum);
    }
    getUnitnameAndRouteNoReport(fromDate:string,FromTime:string,ToTime:string,entry:number) {
       // alert(this.baseUrl + "/getUnitnameAndRouteNoReport?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry);
        return this.httpClient.get(this.baseUrl + "/getUnitnameAndRouteNoReport?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry);
    }
    
    //Vehicel Others Services

    getOthersTotalInAndOut(fromdate:string,entry:number,unitId:number){
        return this.httpClient.get(this.baseUrl + "/getTotalInAndOut?fromDate="+fromdate+"&entry="+entry+"&UnitID="+unitId);
    }
    
    getvehicleTypes(){
        return this.httpClient.get(this.baseUrl + "/getDropDown");
    }
    getOtherVehiclesStatus(fromdate:string,VehicleType:string,entry:number,unitId:number){
        return this.httpClient.get(this.baseUrl + "/getOtherVehicles?fromDate="+fromdate+"&VehicleType="+VehicleType+"&entry="+entry+"&UnitID="+unitId);
    }
    getOtherVehicleByDailyStatus(fromdate:string,VehicleType:string,entry:number,IdDepartment:number){
        return this.httpClient.get(this.baseUrl + "/getOtherVehicleByDaily?fromDate="+fromdate+"&VehicleType="+VehicleType+"&entry="+entry+"&IdDepartment="+IdDepartment);
    }
    getVehicleStatusSapre(fromDate:string,FromTime:string,ToTime:string,entry:number,limit:number) {
        return this.httpClient.get(this.baseUrl + "/getVehicleStatusSpare?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry+"&limit="+limit);
    }

    //Vehicle Report Manually
    getAllShiftWiseReportManually(fromDate:string,FromTime:string,ToTime:string,entry:number,Shift:number) {
        return this.httpClient.get(this.baseUrl + "/getAllShiftWiseInReportManually?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry+"&Shift="+Shift);
    }
    geAllVehiclestotalManually(fromDate:string,FromTime:string,ToTime:string,entry:number,Shift:number) {
        return this.httpClient.get(this.baseUrl + "/getAllShiftAManually?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry+"&Shift="+Shift);
    }
    getEntryExitManually(fromDate:string,FromTime:string,ToTime:string,entry:number,limit:number) {
        return this.httpClient.get(this.baseUrl + "/getEntryExitManually?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry+"&limit="+limit);
    }
    getVehicleStatusNotAvailableManually(fromDate:string,FromTime:string,ToTime:string,entry:number,limit:number) {
        return this.httpClient.get(this.baseUrl + "/getVehicleStatusNotAvailablemanually?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry+"&limit="+limit);
    }
    getVehicleStatusSapreManually(fromDate:string,FromTime:string,ToTime:string,entry:number,limit:number) {
        return this.httpClient.get(this.baseUrl + "/getVehicleStatusSpareManually?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry+"&limit="+limit);
    }
    getVehicleReportManually(fromDate:string,FromTime:string,ToTime:string,InTime:String,InTotime:string, entry:number,Shift:number) {
        console.log(this.baseUrl + "/getVehicleReportManually?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&InTime="+InTime+"&InTotime="+InTotime+"&entry="+entry+"&Shift="+Shift);
        return this.httpClient.get(this.baseUrl + "/getVehicleReportManually?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&InTime="+InTime+"&InTotime="+InTotime+"&entry="+entry+"&Shift="+Shift);
    }
    getUnitnameAndRouteNoReportManually(fromDate:string,FromTime:string,ToTime:string,entry:number,Shift:number) {
         console.log(this.baseUrl + "/getUnitnameAndRouteNoReportManually?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry+"&Shift="+Shift);
         return this.httpClient.get(this.baseUrl + "/getUnitnameAndRouteNoReportManually?fromDate="+fromDate+"&FromTime="+FromTime+"&ToTime="+ToTime+"&entry="+entry+"&Shift="+Shift);
     }
     
}