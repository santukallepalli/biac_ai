import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VendorDriverModel } from '../models/vendordriver.model';
@Injectable({
    providedIn: 'root'
})
export class VendorDriverService {

    private baseUrl = environment.vehicleApiUrl + 'api/contractorDriver';
    constructor(private httpClient: HttpClient) { }

    private VendorDriverreatedSubject = new Subject<any>();
    VendorDriverreatedObservable = this.VendorDriverreatedSubject.asObservable();

    private VendorDriverEditSubject = new Subject<any>();
    VendorDriverActionObservable = this.VendorDriverEditSubject.asObservable();

    addVendorDriver(VendorDriver: VendorDriverModel) {
        return this.httpClient.post(this.baseUrl, VendorDriver);
    }
    getallVendorDriver() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallVendorDriverbyunitId(unitID:number) {
        return this.httpClient.get(this.baseUrl + "/unitId?unitID="+unitID);
    }
    getallNamesVendorDriver() {
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getVendorDriver(driverId: number) {
        return this.httpClient.get(this.baseUrl + '/' + driverId);
    }
    getVendorDriverByRegId(RegId: number) {
        return this.httpClient.get(this.baseUrl + '/id?vehicleRegId=' + RegId);
    }
    getVendorDriverlistall(){
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getVendorDriverbyUnitVendorID(unitID:number,firmID:number){
        return this.httpClient.get(this.baseUrl + "/getByUnitContractorId?unitID="+unitID+"&contractorId="+firmID);
    }

    getByVendorId(firmId:number){
        return this.httpClient.get(this.baseUrl + "/getByContractorId?contractorId="+firmId);
    }
    notifyVendorDriverreated() {
        this.VendorDriverreatedSubject.next(true);
    }
    editVendorDriverRequest(driverId: number) {
        this.VendorDriverEditSubject.next(driverId);
    }
    updateStatus(driverId:number,status:string){
        return this.httpClient.get(this.baseUrl + '/updateStatus?contractorDriverId=' + driverId+'&status='+status);

    }
    uploadDocument(fromdata: FormData){
        return this.httpClient.post(this.baseUrl + '/uploadPhoto', fromdata, { observe: 'response' });
    }
}
