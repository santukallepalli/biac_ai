import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { RagVehicleInspectionParameter } from '../models/ragvehicleinspectionparameter.model';
@Injectable({
  providedIn: 'root'
})
export class RagVehicleInspectionParameterServices {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicleInspectionParameter';
    constructor(private httpClient: HttpClient) { }
    
    private vehicleinspectionparameterCreatedSubject = new Subject<any>();
    vehicleinspectionparameterCreatedObservable = this.vehicleinspectionparameterCreatedSubject.asObservable();

    private vehicleinspectionparameterEditSubject = new Subject<any>();
    vehicleinspectionparameterActionObservable = this.vehicleinspectionparameterEditSubject.asObservable();

    addvehicleinspectionparameter(vehicleinspectionparameter: RagVehicleInspectionParameter) {
        return this.httpClient.post(this.baseUrl, vehicleinspectionparameter);
    }
    getallvehicleinspectionparameter() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallDetailsbyPramaterId(parentId:number) {
        return this.httpClient.get(this.baseUrl + "/id/"+parentId);
    }
    getvehicleinspectionparameter(parentId: number) {
        return this.httpClient.get(this.baseUrl + '/' + parentId);
    }
    getParameterByeffectiveDate(parentId:number,effectiveDate:string,effectiveToDate:string){
        return this.httpClient.get(this.baseUrl + '/date?paramaterParentId=' + parentId+"&effectiveDate="+effectiveDate+'&effectiveToDate='+effectiveToDate);
    }
    getallParameterslst(){
        return this.httpClient.get(this.baseUrl + '/allDetails');
    }
   
   

    notifyvehicleinspectionparameterCreated() {
        this.vehicleinspectionparameterCreatedSubject.next(true);
    }
    editvehicleinspectionparameterRequest(parentId: number) {
        this.vehicleinspectionparameterEditSubject.next(parentId);
    }
   
}
