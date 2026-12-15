import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VehicleRegistration } from '../models/vehicleregistration.model';
@Injectable({
    providedIn: 'root'
})
export class VehicleRegistrationService {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicleReg';
    constructor(private httpClient: HttpClient) { }

    private VehicleregistrationCreatedSubject = new Subject<any>();
    VehicleregistrationCreatedObservable = this.VehicleregistrationCreatedSubject.asObservable();

    private VehicleregistrationEditSubject = new Subject<any>();
    vehicleregistrationActionObservable = this.VehicleregistrationEditSubject.asObservable();

    addVehicleregistration(vehicleregistration: VehicleRegistration) {
        return this.httpClient.post(this.baseUrl, vehicleregistration);
    }
    getallVehicleregistrations() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getVehicleregistration(regId: number) {
        return this.httpClient.get(this.baseUrl + '/' + regId);
    }

    getallNamesVehicleregistrations() {
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getDetailsByUnitID(unitId:number) {
        return this.httpClient.get(this.baseUrl + "/unitId?unitID="+unitId);
    }
    notifyVehicleregistrationCreated() {
        this.VehicleregistrationCreatedSubject.next(true);
    }
    editVehicleregistrationRequest(regId: number) {
        this.VehicleregistrationEditSubject.next(regId);
    }
    getVechilRegbyVendorId(regId:number){
        return this.httpClient.get(this.baseUrl + "/id/"+regId);

    }
    updatVehicleStatus(regId:number,status:boolean){
        return this.httpClient.get(this.baseUrl + '/isActiveUpdate?vehicleRegId=' + regId+'&isActive='+status);

    }
    uploadDocument(fromdata: FormData){
        return this.httpClient.post(this.baseUrl + '/uploadDoc', fromdata, { observe: 'response' });
    }
    getDetailsByUnitIDAndVendorId(unitID:number,vendorId:number){
        return this.httpClient.get(this.baseUrl + '/unitIdAndVendorId?unitID=' + unitID+'&vendorId='+vendorId);
    }
    getDetailsByVendorId(vendorId:number){
        return this.httpClient.get(this.baseUrl + '/vendorId?vendorId=' + vendorId);
    }
    
}
