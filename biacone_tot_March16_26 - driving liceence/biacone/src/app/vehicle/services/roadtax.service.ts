import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { RoadTax } from '../models/roadtax.model';
@Injectable({
    providedIn: 'root'
})
export class RoadTaxService {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicleRoadTax';
    constructor(private httpClient: HttpClient) { }

    private RoadtaxCreatedSubject = new Subject<any>();
    RoadtaxCreatedObservable = this.RoadtaxCreatedSubject.asObservable();

    private RoadtaxEditSubject = new Subject<any>();
    RoadtaxActionObservable = this.RoadtaxEditSubject.asObservable();

    addRoadtax(roadtax: RoadTax) {
        return this.httpClient.post(this.baseUrl, roadtax);
    }
    getallRoadtax() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallRoadtaxbyunitId(unitID:number) {
        return this.httpClient.get(this.baseUrl + "/unitId?unitID="+unitID);
    }
    getallNamesRoadtax() {
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getRoadtax(taxId: number) {
        return this.httpClient.get(this.baseUrl + '/' + taxId);
    }
    getRoadtaxByRegId(RegId: number) {
        return this.httpClient.get(this.baseUrl + '/id?vehicleRegId=' + RegId);
    }
    getRoadtaxlistall(){
        return this.httpClient.get(this.baseUrl + "/allNames");
    }


    notifyRoadtaxCreated() {
        this.RoadtaxCreatedSubject.next(true);
    }
    editRoadtaxRequest(taxId: number) {
        this.RoadtaxEditSubject.next(taxId);
    }
    updattaxStatus(taxId:number,status:boolean){
        return this.httpClient.get(this.baseUrl + '/isActiveUpdate?vehicleroadtaxId=' + taxId+'&isActive='+status);

    }
    uploadDocument(fromdata: FormData){
        return this.httpClient.post(this.baseUrl + '/uploadDoc', fromdata, { observe: 'response' });
    }
    getVehicleRoadTaxbyVendorID(vendorId: number) {
        return this.httpClient.get(this.baseUrl + '/vendorId?vendorId=' + vendorId);
    }
}
