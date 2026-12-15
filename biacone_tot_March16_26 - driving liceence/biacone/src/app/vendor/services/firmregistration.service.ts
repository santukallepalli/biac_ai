import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { FirmRegistrationModel, MContractRequest, ContractAgency } from '../models/firmregistration.model';
@Injectable({
    providedIn: 'root'
})
export class FirmRegistrationService {

    private baseUrl = environment.vehicleApiUrl + 'api/contractAgency';
    private baseUrlSecurity = environment.vehicleApiUrl + 'api/securityClearance';
    constructor(private httpClient: HttpClient) { }

    private firmregistrationCreatedSubject = new Subject<any>();
    firmregistrationCreatedObservable = this.firmregistrationCreatedSubject.asObservable();

    private firmregistrationEditSubject = new Subject<any>();
    firmregistrationActionObservable = this.firmregistrationEditSubject.asObservable();

    addfirmregistration(firmregistration: ContractAgency) {
        return this.httpClient.post(this.baseUrl, firmregistration);
    }
    getallfirmregistration() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getallNamesfirmregistration() {
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    getallNamesfirmregistrationByStatus(status: string) {
        return this.httpClient.get(this.baseUrl + "/status?status=" + status);
    }
    getallNamesfirmregistrationBySubmission(status: string) {
        return this.httpClient.get(this.baseUrl + "/submission?submission=" + status);
    }
    getfirmregistration(FirmRegId: number) {
        return this.httpClient.get(this.baseUrl + '/' + FirmRegId);
    }
    updateStatus(firRegId: number, status: string) {
        return this.httpClient.get(this.baseUrl + '/statusUpdate?contractorId=' + firRegId + '&status=' + status);
    }
    updateStatusandRemarks(firRegId: number, status: string, remarks: string) {
        return this.httpClient.get(this.baseUrl + '/statusUpdateAndRejectedRemarks?contractorId=' + firRegId + '&status=' + status + "&rejectedRemarks=" + remarks);
    }
    securitySubmissionUpdate(firRegId: number, submission: string) {
        return this.httpClient.get(this.baseUrl + '/securitySubmissionUpdate?contractorId=' + firRegId + '&securitySubmission=' + submission);
    }
    safteyclearanceSubmissionUpdate(firRegId: number, submission: string) {
        return this.httpClient.get(this.baseUrl + '/clearanceSubmissionUpdate?contractorId=' + firRegId + '&clearanceSubmission=' + submission);
    }
    hodAdminApprovalSubmissionUpdate(firRegId: number, submission: string) {
        return this.httpClient.get(this.baseUrl + '/hodAdminApprovalSubmissionUpdate?contractorId=' + firRegId + '&hodAdminApprovalSubmission=' + submission);
    }
    securitySubmission(status: string) {
        return this.httpClient.get(this.baseUrl + '/securitySubmission?securitySubmission=' + status);
    }
    SafteyclearanceSubmission(status: string) {
        return this.httpClient.get(this.baseUrl + '/clearanceSubmission?clearanceSubmission=' + status);
    }
    securitySubmihodAdminApprovalSubmissionssion(status: string) {
        return this.httpClient.get(this.baseUrl + '/hodAdminApprovalSubmission?hodAdminApprovalSubmission=' + status);
    }

    updateSubmission(firRegId: number, status: string) {
        return this.httpClient.get(this.baseUrl + '/updateSubmission?contractorId=' + firRegId + '&submission=' + status);
    }



    notifyfirmregistrationCreated() {
        this.firmregistrationCreatedSubject.next(true);
    }
    editfirmregistrationRequest(pollId: number) {
        this.firmregistrationEditSubject.next(pollId);
    }
    updatpollutionStatus(pollId: number, status: boolean) {
        return this.httpClient.get(this.baseUrl + '/isActiveUpdate?vehiclepollutionId=' + pollId + '&isActive=' + status);

    }
    getallvehicleDetails(unitId: number, roleID: number) {
        return this.httpClient.get(this.baseUrl + "/contractDrivers?unitID=" + unitId + "&RoleID=" + roleID);
    }
    ValidateIDProff(idnumber: number) {
        return this.httpClient.get(this.baseUrl + "/ValidateIDProff?idnumber=" + idnumber);
    }

}
