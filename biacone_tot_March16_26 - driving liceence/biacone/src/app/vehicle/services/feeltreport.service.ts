import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject ,BehaviorSubject} from 'rxjs';
import { environment } from '../../../environments/environment';
import { RagVehicleInspection } from '../models/ragvehicleinspection.model';
@Injectable({
  providedIn: 'root'
})
export class ReportServices {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicle';
    private vendorbaseUrl = environment.vehicleApiUrl + 'api/contractAgency';
    constructor(private httpClient: HttpClient) { }

    private DocumentpopupopenSubject = new Subject<any>();
    documentdetailpopupActionObservable = this.DocumentpopupopenSubject.asObservable();

    getStatutoryDetails(untId:number){
        return this.httpClient.get(this.baseUrl+"/StatutoryDocStatus?UnitID="+untId)
    }
    getStatutoryDocReport(vendorId:number,unitId:number){
        return this.httpClient.get(this.baseUrl+"/StatutoryDocReport?VendorId="+vendorId+'&UnitID='+unitId)
    }
    getVehicleDetailsReport(vendorId:number){
        return this.httpClient.get(this.baseUrl+"/VehicleDetailsReport?VendorId="+vendorId)
    }
    getDocumentStatus(Statusurl:string){
        return this.httpClient.get(this.baseUrl+"/VehicleDocumentStatus"+Statusurl);
    }
    getallVendors(){
        return this.httpClient.get(this.vendorbaseUrl+"/all");
    }
    openDocunemtDetilastatus(Id: number) {
        this.DocumentpopupopenSubject.next(Id);
    }
    behaviour =new BehaviorSubject(0);

    

}
