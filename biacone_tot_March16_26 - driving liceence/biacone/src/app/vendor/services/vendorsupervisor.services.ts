import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VendorSupervisorModel } from '../models/vendorsupervisor.model';
@Injectable({
    providedIn: 'root'
})
export class VendorSupervisorService {

    private baseUrl = environment.vehicleApiUrl + 'api/contractorSupervisor';
    constructor(private httpClient: HttpClient) { }

    private VendorSupervisorreatedSubject = new Subject<any>();
    VendorSupervisorreatedObservable = this.VendorSupervisorreatedSubject.asObservable();

    private VendorSupervisorEditSubject = new Subject<any>();
    VendorSupervisorActionObservable = this.VendorSupervisorEditSubject.asObservable();

    addVendorSupervisor(VendorSupervisor: VendorSupervisorModel) {
        return this.httpClient.post(this.baseUrl, VendorSupervisor);
    }
    getallVendorSupervisor() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallVendorSupervisorbyunitId(unitID:number) {
        return this.httpClient.get(this.baseUrl + "/unitId?unitID="+unitID);
    }
    getallNamesVendorSupervisor() {
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getVendorSupervisor(superID: number) {
        return this.httpClient.get(this.baseUrl + '/' + superID);
    }
    getVendorSupervisorByRegId(RegId: number) {
        return this.httpClient.get(this.baseUrl + '/id?vehicleRegId=' + RegId);
    }
    getVendorSupervisorlistall(){
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getVendorSupervisorbyUnitVendorID(unitID:number,firmID:number){
        return this.httpClient.get(this.baseUrl + "/getByUnitContractorId?unitID="+unitID+"&contractorId="+firmID);
    }
    getByVendorId(firmId:number){
        return this.httpClient.get(this.baseUrl + "/getByContractorId?contractorId="+firmId);
    }

    notifyVendorSupervisorreated() {
        this.VendorSupervisorreatedSubject.next(true);
    }
    editVendorSupervisorRequest(superID: number) {
        this.VendorSupervisorEditSubject.next(superID);
    }
    updateStatus(superID:number,status:string){
        return this.httpClient.get(this.baseUrl + '/updateStatus?contractorSupervisoryId=' + superID+'&status='+status);

    }
    uploadDocument(fromdata: FormData){
        return this.httpClient.post(this.baseUrl + '/uploadPhoto', fromdata, { observe: 'response' });
    }
}
