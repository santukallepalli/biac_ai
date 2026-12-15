import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VehicleFitness } from '../models/vehiclefitness.model';
@Injectable({
    providedIn: 'root'
})
export class VehicleFitnessService {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicleFitness';
    constructor(private httpClient: HttpClient) { }

    private VehiclefitnessCreatedSubject = new Subject<any>();
    VehiclefitnessCreatedObservable = this.VehiclefitnessCreatedSubject.asObservable();

    private VehiclefitnessEditSubject = new Subject<any>();
    VehiclefitnessActionObservable = this.VehiclefitnessEditSubject.asObservable();

    addVehiclefitness(vehiclefitness: VehicleFitness) {
        return this.httpClient.post(this.baseUrl, vehiclefitness);
    }
    getallVehiclefitness() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallNamesVehiclefitness() {
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getallNamesVehiclefitnessbyUnitId(unitID:number) {
        return this.httpClient.get(this.baseUrl + "/unitId?unitID="+unitID);
    }
    getVehiclefitness(orgId: number) {
        return this.httpClient.get(this.baseUrl + '/' + orgId);
    }
    getVehiclefitnessByRegId(RegId: number) {
        return this.httpClient.get(this.baseUrl + '/id?vehicleRegId=' + RegId);
    }


    notifyVehiclefitnessCreated() {
        this.VehiclefitnessCreatedSubject.next(true);
    }
    editVehiclefitness(fitnessID: number) {
        this.VehiclefitnessEditSubject.next(fitnessID);
    }
    updatFitnessStatus(fitnessID:number,status:boolean){
        return this.httpClient.get(this.baseUrl + '/isActiveUpdate?vehiclefitnessId=' + fitnessID+'&isActive='+status);

    }
    uploadDocument(fromdata: FormData){
        return this.httpClient.post(this.baseUrl + '/uploadDoc', fromdata, { observe: 'response' });
    }
    getVehicleFitnessbyVendorID(vendorId: number) {
        return this.httpClient.get(this.baseUrl + '/vendorId?vendorId=' + vendorId);
    }
}
