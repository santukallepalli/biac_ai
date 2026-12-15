import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VehiclePermit } from '../models/vehiclepermit.model';
@Injectable({
    providedIn: 'root'
})
export class VehiclePermitService {

    private baseUrl = environment.vehicleApiUrl + 'api/vehiclePermit';
    constructor(private httpClient: HttpClient) { }

    private VehiclepermitCreatedSubject = new Subject<any>();
    VehiclepermitCreatedObservable = this.VehiclepermitCreatedSubject.asObservable();

    private VehiclepermitEditSubject = new Subject<any>();
    VehiclepermitActionObservable = this.VehiclepermitEditSubject.asObservable();

    addVehiclepermit(vehiclepermit: VehiclePermit) {
        return this.httpClient.post(this.baseUrl, vehiclepermit);
    }
    getallVehiclepermit() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallVehiclepermitbyunitId(unitID:number) {
        return this.httpClient.get(this.baseUrl + "/unitId?unitID="+unitID);
    }
    getallNamesVehiclepermit() {
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getVehiclepermit(permitId: number) {
        return this.httpClient.get(this.baseUrl + '/' + permitId);
    }
    getVehiclepermitByRegID(regId: number) {
        return this.httpClient.get(this.baseUrl + '/id?vehicleRegId=' + regId);
    }


    notifyVehiclepermitCreated() {
        this.VehiclepermitCreatedSubject.next(true);
    }
    editvehiclepermitRequest(permitId: number) {
        this.VehiclepermitEditSubject.next(permitId);
    }
    updatPermitStatus(permitId:number,status:boolean){
        return this.httpClient.get(this.baseUrl + '/isActiveUpdate?vehiclepermitId=' + permitId+'&isActive='+status);

    }
    uploadDocument(fromdata: FormData){
        return this.httpClient.post(this.baseUrl + '/uploadDoc', fromdata, { observe: 'response' });
    }
    getVehiclePermitbyVendorID(vendorId: number) {
        return this.httpClient.get(this.baseUrl + '/vendorId?vendorId=' + vendorId);
    }
}
