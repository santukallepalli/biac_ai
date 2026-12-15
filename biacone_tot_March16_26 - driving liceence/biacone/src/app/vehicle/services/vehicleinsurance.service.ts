import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VehicleInsurance } from '../models/vehicleinsurance.model';
@Injectable({
    providedIn: 'root'
})
export class VehicleInsuranceService {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicleInsurance';
    constructor(private httpClient: HttpClient) { }

    private VehicleinsuranceCreatedSubject = new Subject<any>();
    VehicleinsuranceCreatedObservable = this.VehicleinsuranceCreatedSubject.asObservable();

    private VehicleinsuranceEditSubject = new Subject<any>();
    VehicleinsuranceActionObservable = this.VehicleinsuranceEditSubject.asObservable();

    addVehicleinsurance(Vehicleinsurance: VehicleInsurance) {
        return this.httpClient.post(this.baseUrl, Vehicleinsurance);
    }
    getallVehicleinsurances() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallVehicleinsurancesbyUnitId(unitID:number) {
        return this.httpClient.get(this.baseUrl + "/unitId?unitID="+unitID);
    }
    getVehicleinsurance(insuranceId: number) {
        return this.httpClient.get(this.baseUrl + '/' + insuranceId);
    }
    getVehicleinsurancebyRegId(RegId: number) {
        return this.httpClient.get(this.baseUrl + '/id?vehicleRegId=' + RegId);
    }
    getVehicleinsurancelistall(){
        return this.httpClient.get(this.baseUrl + "/allNames");
    }


    notifyVehicleinsuranceCreated() {
        this.VehicleinsuranceCreatedSubject.next(true);
    }
    editVehicleinsuranceRequest(insuranceId: number) {
        this.VehicleinsuranceEditSubject.next(insuranceId);
    }
    updatInsuranceStatus(insuranceId:number,status:boolean){
        return this.httpClient.get(this.baseUrl + '/isActiveUpdate?vehicleInsuranceId=' + insuranceId+'&isActive='+status);
    }
    uploadDocument(fromdata: FormData){
        return this.httpClient.post(this.baseUrl + '/uploadDoc', fromdata, { observe: 'response' });
    }
    getVehicleinsurancebyVendorID(vendorId: number) {
        return this.httpClient.get(this.baseUrl + '/vendorId?vendorId=' + vendorId);
    }
}
