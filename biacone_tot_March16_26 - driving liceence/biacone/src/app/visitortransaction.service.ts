import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { VisitorRequest } from './vms/visitor-form/entities/visitorRequest';
import { environment } from '../environments/environment';
import { Subject } from 'rxjs';
import { AuthService } from './auth.service';
import { FormGroup } from '@angular/forms';
import { VisitorGateTransactionModel, VisitorUnitTransactionModel, AdditionalVisitorGateTransactionModel, AdditionalVisitorUnitTransactionModel } from './vms/models/visitingTransaction.model';
@Injectable({
    providedIn: 'root'
})
export class VisitorTransactionService {

    private apiMainGateurl = environment.vmsApiUrl + 'api/vms/visitorGateTransaction/';
    private apiUnitMainGateurl = environment.vmsApiUrl + 'api/vms/visitorUnitTransaction/';
    private apiaddMainGateurl = environment.vmsApiUrl + 'api/vms/additionalVisitorGateTransaction/';
    private apiaddUnitMainGateurl = environment.vmsApiUrl + 'api/vms/additionalVisitorUnitTransaction/';
    constructor(private httpClient: HttpClient, private authService: AuthService) { }

    Maingatetransaction(mainGateTrans: VisitorGateTransactionModel) {
        return this.httpClient.post(this.apiMainGateurl, mainGateTrans);
    }
    UnitMaingatetransaction(UnitmainGateTrans: VisitorUnitTransactionModel) {
        return this.httpClient.post(this.apiUnitMainGateurl, UnitmainGateTrans);
    }
    addMaingatetransaction(addmainGateTrans: AdditionalVisitorGateTransactionModel) {
        return this.httpClient.post(this.apiaddMainGateurl, addmainGateTrans);
    }
    addUnitMaingatetransaction(addUnitmainGateTrans: AdditionalVisitorUnitTransactionModel) {
        return this.httpClient.post(this.apiaddUnitMainGateurl, addUnitmainGateTrans);
    }

}

