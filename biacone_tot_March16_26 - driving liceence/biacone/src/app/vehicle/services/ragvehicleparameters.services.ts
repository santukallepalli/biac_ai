import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { RagVehicleParameters } from '../models/ragvehicleparameters.model';
@Injectable({
  providedIn: 'root'
})
export class  RagVehicleparametersServices {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicleParameters';
    constructor(private httpClient: HttpClient) { }
    
    private VehicleparametersCreatedSubject = new Subject<any>();
    VehicleparametersCreatedObservable = this.VehicleparametersCreatedSubject.asObservable();

    private VehicleparametersEditSubject = new Subject<any>();
    VehicleparametersActionObservable = this.VehicleparametersEditSubject.asObservable();

    addVehicleparameters(Vehicleparameters: RagVehicleParameters) {
        return this.httpClient.post(this.baseUrl, Vehicleparameters);
    }
    getallVehicleparameters() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getVehicleparameter(InspectionId: number) {
        return this.httpClient.get(this.baseUrl + '/' + InspectionId);
    }
   

    notifyVehicleparametersCreated() {
        this.VehicleparametersCreatedSubject.next(true);
    }
    editVehicleparametersRequest(InspectionId: number) {
        this.VehicleparametersEditSubject.next(InspectionId);
    }
   
}
