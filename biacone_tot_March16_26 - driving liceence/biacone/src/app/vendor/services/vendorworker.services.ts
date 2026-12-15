import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VendorworkerModel } from '../models/vendorworker.model';
@Injectable({
    providedIn: 'root'
})
export class VendorWorkerService {

    private baseUrl = environment.vehicleApiUrl + 'api/contractorWorker';
    constructor(private httpClient: HttpClient) { }

    private VendorWorkerreatedSubject = new Subject<any>();
    VendorWorkerreatedObservable = this.VendorWorkerreatedSubject.asObservable();

    private VendorWorkerEditSubject = new Subject<any>();
    VendorWorkerActionObservable = this.VendorWorkerEditSubject.asObservable();

    addVendorWorker(VendorWorker: VendorworkerModel) {
        return this.httpClient.post(this.baseUrl, VendorWorker);
    }
    getallVendorWorker() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallVendorWorkerbyunitId(unitID:number) {
        return this.httpClient.get(this.baseUrl + "/unitId?unitID="+unitID);
    }
    getallNamesVendorWorker() {
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getVendorWorker(workerID: number) {
        return this.httpClient.get(this.baseUrl + '/' + workerID);
    }
    getVendorWorkerByRegId(RegId: number) {
        return this.httpClient.get(this.baseUrl + '/id?vehicleRegId=' + RegId);
    }
    getVendorWorkerlistall(){
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getVendorWorkerbyUnitVendorID(unitID:number,firmID:number){
        return this.httpClient.get(this.baseUrl + "/getByUnitContractorId?unitID="+unitID+"&contractorId="+firmID);
    }
    getByVendorId(firmId:number){
        return this.httpClient.get(this.baseUrl + "/getByContractorId?contractorId="+firmId);
    }


    notifyVendorWorkerreated() {
        this.VendorWorkerreatedSubject.next(true);
    }
    editVendorWorkerRequest(workerID: number) {
        this.VendorWorkerEditSubject.next(workerID);
    }
    updateStatus(workerID:number,status:string){
        return this.httpClient.get(this.baseUrl + '/updateStatus?contractorWorkerId=' + workerID+'&status='+status);
    }
    uploadDocument(fromdata: FormData){
        return this.httpClient.post(this.baseUrl + '/uploadPhoto', fromdata, { observe: 'response' });
    }
}
