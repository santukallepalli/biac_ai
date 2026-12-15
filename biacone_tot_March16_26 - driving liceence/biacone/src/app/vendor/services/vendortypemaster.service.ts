import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VendorTypeMasterModel } from '../models/vendortypemaster.model';
@Injectable({
    providedIn: 'root'
})
export class vendortypemasterService {

    private baseUrl = environment.vehicleApiUrl + 'api/vendorTypeMaster';
    constructor(private httpClient: HttpClient) { }

    private vendortypemasterCreatedSubject = new Subject<any>();
    vendortypemasterCreatedObservable = this.vendortypemasterCreatedSubject.asObservable();

    private vendortypemasterEditSubject = new Subject<any>();
    vendortypemasterActionObservable = this.vendortypemasterEditSubject.asObservable();

    addvendortypemaster(vendortypemaster: VendorTypeMasterModel) {
        console.log(vendortypemaster);  
        return this.httpClient.post(this.baseUrl, vendortypemaster);
    }
    getallvendortypemaster() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
  
    getallNamesvendortypemasterByStatus(status:string) {
        return this.httpClient.get(this.baseUrl + "/status?status="+status);
    }
    getVendorTypeMaster(vendorTpyeMasterId:number){
        return this.httpClient.get(this.baseUrl + '/' + vendorTpyeMasterId);
    }


    notifyvendortypemasterCreated() {
        this.vendortypemasterCreatedSubject.next(true);
    }
    editvendortypemasterRequest(typeId: number) {
        this.vendortypemasterEditSubject.next(typeId);
    }
  
    
}
