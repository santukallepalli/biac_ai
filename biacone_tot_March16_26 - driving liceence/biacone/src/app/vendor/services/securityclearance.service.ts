import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { securityclearanceModel } from '../models/securityclearance.model';
@Injectable({
    providedIn: 'root'
})
export class SecurityclearanceService {
    private baseUrl = environment.vehicleApiUrl + 'api/securityClearance';
    constructor(private httpClient: HttpClient) { }

    addssecurityClearance(securitycl: securityclearanceModel) {
        return this.httpClient.post(this.baseUrl, securitycl);
    }
    getsecurityClearance(firmRegId: number) {
        return this.httpClient.get(this.baseUrl + '/    ' + firmRegId);
    }

    uploadMultipleFiles( fromdata: FormData) {
        return this.httpClient.post(this.baseUrl + '/uploadDocument', fromdata, { observe: 'response' });

        //return this.httpClient.get(this.baseUrl + '/statusUpdateAndRemarks?contractorId=' + firRegId+'&status='+status+"&remarks="+remarks);
    }
    

}