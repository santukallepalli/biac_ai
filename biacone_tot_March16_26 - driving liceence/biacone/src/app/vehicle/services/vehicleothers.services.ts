import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VehicleOthersModel } from '../models/vehicleothers.model';
@Injectable({
    providedIn: 'root'
})
export class VehicleOthersService {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicleOthers';
    constructor(private httpClient: HttpClient) { }

    private VehicleOthersCreatedSubject = new Subject<any>();
    VehicleOthersCreatedObservable = this.VehicleOthersCreatedSubject.asObservable();

    private VehicleOthersEditSubject = new Subject<any>();
    VehicleOthersActionObservable = this.VehicleOthersEditSubject.asObservable();

    addVehicleOthers(VehicleOthers: VehicleOthersModel) {
        return this.httpClient.post(this.baseUrl, VehicleOthers);
    }
    getallVehicleOthers() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallNamesVehicleOthers() {
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getByUnitId(unitID:number) {
        return this.httpClient.get(this.baseUrl + "/unitId?unitID="+unitID);
    }
    getVehicleOthers(orgId: number) {
        return this.httpClient.get(this.baseUrl + '/' + orgId);
    }
    getVehicleOthersByRegId(RegId: number) {
        return this.httpClient.get(this.baseUrl + '/regId?registrationId=' + RegId);
    }
    getByUnitIdAndRegId(RegId: number,unitID:number) {
        return this.httpClient.get(this.baseUrl + '/unitIdAndRegId?registrationId=' + RegId+'&unitID='+unitID);
    }
    notifyVehicleOthersCreated() {
        this.VehicleOthersCreatedSubject.next(true);
    }
    editVehicleOthers(fitnessID: number) {
        this.VehicleOthersEditSubject.next(fitnessID);
    }
    updatFitnessStatus(fitnessID:number,status:boolean){
        return this.httpClient.get(this.baseUrl + '/isActiveUpdate?VehicleOthersId=' + fitnessID+'&isActive='+status);
    }
    uploadDocument(fromdata: FormData){
        return this.httpClient.post(this.baseUrl + '/uploadDoc', fromdata, { observe: 'response' });
    }
    getByUnitIdAndVendorId(unitID:number,vendorId:number){
        return this.httpClient.get(this.baseUrl + '/unitIdAndVendorId?unitID=' + unitID+'&vendorId='+vendorId);
    }
    getDetailsByVendorId(vendorId:number){
        return this.httpClient.get(this.baseUrl + '/vendorId?vendorId=' + vendorId);
    }
    getByVehicleOthersId(vehicleOthersId:number){
        return this.httpClient.get(this.baseUrl + '/'+vehicleOthersId);
    }
}
