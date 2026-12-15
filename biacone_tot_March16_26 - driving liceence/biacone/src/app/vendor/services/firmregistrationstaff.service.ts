import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { FirmRegistrationModel,MContractRequest,ContractAgencyStaff } from '../models/firmregistration.model';
@Injectable({
    providedIn: 'root'
})
export class FirmRegistrationStffService {
    private baseUrl = environment.vehicleApiUrl + 'api/contractAgencyStaff';
    private firmbaseUrl = environment.vehicleApiUrl + 'api/contractAgency';
   // private baseUrlSecurity=environment.vehicleApiUrl + 'api/contractAgencyStaff';
    constructor(private httpClient: HttpClient) { }


    getfirmRegStaffValues(unitId:number,firmId:number) {
        return this.httpClient.get(this.baseUrl + "/unitIdAndContractorId?unitID="+unitId+"&contractorId="+firmId);
    }
    addfirmRegStaff(firmregistration: ContractAgencyStaff) {
        return this.httpClient.post(this.baseUrl, firmregistration);
    }
    ValidateIDProff(idnumber:string) {
        return this.httpClient.get(this.firmbaseUrl + "/ValidateIDProff?idnumber='"+idnumber+"'");
    }
}
