import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Vendorbuses } from '../models/Vendorbuses.model';

@Injectable({
    providedIn: 'root'
})
export class VendorbusesService {

    private baseUrl = environment.vehicleApiUrl + 'api/vendorBuses';
    constructor(private httpClient: HttpClient) { }

    private VendorBusesCreatedSubject = new Subject<any>();
    vendorBusCreatedObservable = this.VendorBusesCreatedSubject.asObservable();

    private VendorbusEditSubject = new Subject<any>();
    vendorbusActionObservable = this.VendorbusEditSubject.asObservable();

    addVendorbuss(vendorbuss: Vendorbuses) {
        return this.httpClient.post(this.baseUrl, vendorbuss);
    }
    getallVendorBusses() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getVendeorbuss(busID: number) {
        return this.httpClient.get(this.baseUrl + '/' + busID);
    }

    notifyVendorbusCreated() {
        this.VendorBusesCreatedSubject.next(true);
    }
    editVendorbusRequest(busID: number) {
        this.VendorbusEditSubject.next(busID);
    }
    updatVehicleStatus(busID:number,status:boolean){
        return this.httpClient.get(this.baseUrl + '/isActiveUpdation?vendorId=' + busID+'&isActive='+status);

    }
    
}
