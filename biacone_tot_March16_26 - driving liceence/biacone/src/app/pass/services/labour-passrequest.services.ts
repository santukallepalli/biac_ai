import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject ,BehaviorSubject} from 'rxjs';
import { environment } from '../../../environments/environment';
import { LabourPassRequestModel } from '../models/labour-passrequest.model';
@Injectable({
  providedIn: 'root'
})
export class LabourPassRequestServices {

    private baseUrl = environment.vehicleApiUrl + 'api/labourPass';
    constructor(private httpClient: HttpClient) { }

    private labourPassRequestCreatedSubject = new Subject<any>();
    labourPassRequestCreatedObservable = this.labourPassRequestCreatedSubject.asObservable();

    private labourPassRequestEditSubject = new Subject<any>();
    labourPassRequestActionObservable = this.labourPassRequestEditSubject.asObservable();

    addlabourPassRequest(labourPassRequest: LabourPassRequestModel) {
        return this.httpClient.post(this.baseUrl, labourPassRequest);
    }
    getalllabourPassRequest() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getalllabourPassRequestbyunitId(unitID:number) {
        return this.httpClient.get(this.baseUrl + "/unitId?unitID="+unitID);
    }
    getallNameslabourPassRequest() {
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getlabourPassRequest(labourId: number) {
        return this.httpClient.get(this.baseUrl + '/' + labourId);
    }
    getlabourPassRequestByRegId(RegId: number) {
        return this.httpClient.get(this.baseUrl + '/id?vehicleRegId=' + RegId);
    }
    getlabourPassRequestlistall(){
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    uploadlabourPhoto(fromdata: FormData){
        return this.httpClient.post(this.baseUrl + '/uploadPhoto', fromdata, { observe: 'response' });
    }
    updateStatusandRemarks(passId:number,status:string,remarks:string){
        return this.httpClient.get(this.baseUrl + '/updateStatusAndRejectedRemarks?labourPassId=' + passId+'&status='+status+'&rejectedRemarks='+remarks);
    }
  
    updateSubmission(passId:number,status:string){
        return this.httpClient.get(this.baseUrl + '/updateSubmission?labourPassId=' + passId+'&submission='+status);
    }
    getAllDetailsByStatus(status:String){
        return this.httpClient.get(this.baseUrl + '/status?status=' + status);
    }
    getBySubmission(submission:String){
        return this.httpClient.get(this.baseUrl + '/submission?submission=' + submission);
    }
    getByrequestUnitId(requestUnitId:number){
        return this.httpClient.get(this.baseUrl + '/UnitId?requestUnitId=' + requestUnitId);
    }
    getByrequestUnitIdAndStatus(requestUnitId:number,status:String){
        return this.httpClient.get(this.baseUrl + '/UnitIdAndStatus?requestUnitId=' + requestUnitId+'&status='+status);
    }
    getByrequestUnitIdAndSubmission(requestUnitId:number,submission:String){
        return this.httpClient.get(this.baseUrl + '/UnitIdAndSubmission?requestUnitId=' + requestUnitId+'&submission='+submission);
    }

    getByContractorId(contractorId:number){
        return this.httpClient.get(this.baseUrl + '/contractorId?contractorId=' + contractorId);
    }



    notifylabourPassRequestCreated() {
        this.labourPassRequestCreatedSubject.next(true);
    }
    editlabourPassRequestRequest(labourId: number) {
        this.labourPassRequestEditSubject.next(labourId);
    }
    updatelabourStatus(taxId:number,status:boolean){
        return this.httpClient.get(this.baseUrl + '/isActiveUpdate?vehiclelabourPassRequestId=' + taxId+'&isActive='+status);

    }
}
