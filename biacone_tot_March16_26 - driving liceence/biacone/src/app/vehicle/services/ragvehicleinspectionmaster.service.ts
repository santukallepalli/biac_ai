import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { RagVehicleInspectionmaster } from '../models/ragvehicleinspectionmaster.model';
@Injectable({
  providedIn: 'root'
})
export class RagVehicleinspectionmasterServices {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicleInspectionMaster';
    constructor(private httpClient: HttpClient) { }
    
    private VehicleInspectionmasterCreatedSubject = new Subject<any>();
    VehicleInspectionmasterCreatedObservable = this.VehicleInspectionmasterCreatedSubject.asObservable();

    private VehicleInspectionmasterEditSubject = new Subject<any>();
    VehicleInspectionmasterActionObservable = this.VehicleInspectionmasterEditSubject.asObservable();

    addVehicleInspectionmaster(vehicleInspectionmaster: RagVehicleInspectionmaster) {
        return this.httpClient.post(this.baseUrl, vehicleInspectionmaster);
    }
    getallVehicleInspectionmaster() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallDetailsbyPramaterId(ParameteID:number) {
        return this.httpClient.get(this.baseUrl + "/id/"+ParameteID);
    }
    getVehicleInspectionmaster(InspectionId: number) {
        return this.httpClient.get(this.baseUrl + '/' + InspectionId);
    }   
    getParameterbyeffecfromto(effectiveDate:string,effectiveToDate:string,paramaterParentId:number){
        return this.httpClient.get(this.baseUrl + '/date?effectiveDate='+effectiveDate+'&effectiveToDate='+effectiveToDate+'&paramaterParentId='+paramaterParentId);
    }
    getParameterbyParentId(effectiveDate:string,paramaterParentId:number){
        return this.httpClient.get(this.baseUrl + '/dateById?effectiveDate='+effectiveDate+'&paramaterParentId='+paramaterParentId);
    }

   getlatestMasterRecord(paramaterParentId:number){
    return this.httpClient.get(this.baseUrl + '/parentid/'+paramaterParentId);
   }

    notifyVehicleInspectionmasterCreated() {
        this.VehicleInspectionmasterCreatedSubject.next(true);
    }
    editVehicleInspectionmasterRequest(InspectionId: number) {
        this.VehicleInspectionmasterEditSubject.next(InspectionId);
    }
   
}
