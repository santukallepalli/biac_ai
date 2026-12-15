import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PollutionCertificate } from '../models/pollutioncertificate.model';
@Injectable({
    providedIn: 'root'
})
export class PollutioncertificateService {

    private baseUrl = environment.vehicleApiUrl + 'api/vehiclePollution';
    constructor(private httpClient: HttpClient) { }

    private PollutioncertificateCreatedSubject = new Subject<any>();
    PollutioncertificateCreatedObservable = this.PollutioncertificateCreatedSubject.asObservable();

    private PollutioncertificateEditSubject = new Subject<any>();
    PollutioncertificateActionObservable = this.PollutioncertificateEditSubject.asObservable();

    addPollutioncertificate(pollutioncertificate: PollutionCertificate) {
        return this.httpClient.post(this.baseUrl, pollutioncertificate);
    }
    getallPollutioncertificate() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallPollutioncertificatebyunitId(unitID:number) {
        return this.httpClient.get(this.baseUrl + "/unitId?unitID="+unitID);
    }
    getallNamesPollutioncertificate() {
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getPollutioncertificate(orgId: number) {
        return this.httpClient.get(this.baseUrl + '/' + orgId);
    }
    getPollutioncertificatebyRegId(VehcRegID: number) {
        return this.httpClient.get(this.baseUrl + '/id?vehicleRegId=' + VehcRegID);
    }


    notifyPollutioncertificateCreated() {
        this.PollutioncertificateCreatedSubject.next(true);
    }
    editPollutionRequest(pollId: number) {
        this.PollutioncertificateEditSubject.next(pollId);
    }
    updatpollutionStatus(pollId:number,status:boolean){
        return this.httpClient.get(this.baseUrl + '/isActiveUpdate?vehiclepollutionId=' + pollId+'&isActive='+status);

    }
    uploadDocument(fromdata: FormData){
        return this.httpClient.post(this.baseUrl + '/uploadDoc', fromdata, { observe: 'response' });
    }
    getPollutionbyVendorID(vendorId: number) {
        return this.httpClient.get(this.baseUrl + '/vendorId?vendorId=' + vendorId);
    }
}
