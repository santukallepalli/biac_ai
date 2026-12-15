import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VehicleMasterModel } from '../models/vehiclemasters.model';
@Injectable({
    providedIn: 'root'
})
export class VehicleMastersService {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicleTypeMaster';
    constructor(private httpClient: HttpClient) { }

    private VehicleMastersCreatedSubject = new Subject<any>();
    VehicleMastersCreatedObservable = this.VehicleMastersCreatedSubject.asObservable();

    private VehicleMastersEditSubject = new Subject<any>();
    VehicleMastersActionObservable = this.VehicleMastersEditSubject.asObservable();

    addVehicleMasters(VehicleMasters: VehicleMasterModel) {
        return this.httpClient.post(this.baseUrl, VehicleMasters);
    }
    getallVehicleMasterss() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallVehicleMasterssbyUnitId(unitID:number) {
        return this.httpClient.get(this.baseUrl + "/unitId?unitID="+unitID);
    }
    getVehicleMasters(masterId: number) {
        return this.httpClient.get(this.baseUrl + '/vehicleTypeId?vehicleTypeID=' + masterId);
    }
    getVehicleMastersbyRegId(RegId: number) {
        return this.httpClient.get(this.baseUrl + '/id?vehicleRegId=' + RegId);
    }
    getVehicleMasterslistall(){
        return this.httpClient.get(this.baseUrl + "/allNames");
    }

    notifyVehicleMastersCreated() {
        this.VehicleMastersCreatedSubject.next(true);
    }
    editVehicleMastersRequest(masterId: number) {
        this.VehicleMastersEditSubject.next(masterId);
    }
    updatInsuranceStatus(masterId:number,status:boolean){
        return this.httpClient.get(this.baseUrl + '/isActiveUpdate?VehicleMastersId=' + masterId+'&isActive='+status);
    }
    
}
