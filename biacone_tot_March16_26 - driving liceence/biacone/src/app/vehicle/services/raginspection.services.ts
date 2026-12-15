import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { RagVehicleInspection } from '../models/ragvehicleinspection.model';
@Injectable({
  providedIn: 'root'
})
export class RagInspectionServices {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicleInspection';
    constructor(private httpClient: HttpClient) { }
    
    private vehicleInspectionCreatedSubject = new Subject<any>();
    vehicleInspectionCreatedObservable = this.vehicleInspectionCreatedSubject.asObservable();

    private vehicleInspectionEditSubject = new Subject<any>();
    vehicleInspectionActionObservable = this.vehicleInspectionEditSubject.asObservable();

    addvehicleInspectionRequest(vehicleInspection: RagVehicleInspection) {
        return this.httpClient.post(this.baseUrl, vehicleInspection);
    }
    getallvehicleInspectionRequests() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getvehicleInspectionRequest(InspectionId: number) {
        return this.httpClient.get(this.baseUrl + '/' + InspectionId);
    }
    GetInspectionlstByVehicleRegId(ParameterId: number,VehicleRegId:number,Year:number,Period:string) {
        return this.httpClient.get(this.baseUrl + '/values?paramaterParentId='+ParameterId+"&vehicleRegId="+VehicleRegId+"&Year="+Year+"&Period="+Period);
    }

    notifyvehicleInspectionCreated() {
        this.vehicleInspectionCreatedSubject.next(true);
    }
    editvehicleInspectionRequest(InspectionId: number) {
        this.vehicleInspectionEditSubject.next(InspectionId);
    }
   
}
