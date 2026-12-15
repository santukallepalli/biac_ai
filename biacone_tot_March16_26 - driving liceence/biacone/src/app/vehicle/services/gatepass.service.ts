import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Vehicle_GatePass } from '../models/vehicle_gatepass.model';
@Injectable({
  providedIn: 'root'
})
export class GatepassService {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicle';
    constructor(private httpClient: HttpClient) { }
    
    private GatepassCreatedSubject = new Subject<any>();
    gatepassCreatedObservable = this.GatepassCreatedSubject.asObservable();

    private GatePassEditSubject = new Subject<any>();
    gatepassActionObservable = this.GatePassEditSubject.asObservable();

    addGatepassRequest(vehiclegatepass: Vehicle_GatePass) {
        return this.httpClient.post(this.baseUrl, vehiclegatepass);
    }
    getallGatepassRequests() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getGatepassRequest(gatePassId: number) {
        return this.httpClient.get(this.baseUrl + '/' + gatePassId);
    }
   

    notifyGatepassCreated() {
        this.GatepassCreatedSubject.next(true);
    }
    editGatepassRequest(orgId: number) {
        this.GatePassEditSubject.next(orgId);
    }
    SearchGatepassRequest(drivername: string, fromdate: string) {
        return this.httpClient.get(this.baseUrl + '/search?driverName=' + drivername + '&fromDate=' + fromdate);

    }
}
