import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject, BehaviorSubject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PassModel, PassTransactionModel, UnitPassTransaction } from '../models/passgeneration.model';
@Injectable({
    providedIn: 'root'
})
export class PassServices {

    private baseUrl = environment.vehicleApiUrl + 'api/passGeneration';
    private baseUrlpassShedule = environment.vehicleApiUrl + 'api/passGenerationSchedule';
    private baseUrlpassTransaction = environment.vehicleApiUrl + 'api/passTransaction';
    private baseUrlUnitpassTransaction = environment.vehicleApiUrl + 'api/unitpassTransaction';
    constructor(private httpClient: HttpClient) { }

    private PassCreatedSubject = new Subject<any>();
    PassCreatedObservable = this.PassCreatedSubject.asObservable();

    private PassEditSubject = new Subject<any>();
    PassActionObservable = this.PassEditSubject.asObservable();

    addPass(Pass: PassModel) {
        return this.httpClient.post(this.baseUrl, Pass);
    }
    getallPass() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    getpassesByFirmId(passFor: string, vendorId: number) {
        return this.httpClient.get(this.baseUrl + "/passByVendorId?passFor=" + passFor + '&vendorId=' + vendorId);
    }
    getPassgenId(passGenerationId: number) {
        return this.httpClient.get(this.baseUrl + "/" + passGenerationId);
    }
    getallNamesPass(passFor: string, unitID: number, vendorId: number) {
        return this.httpClient.get(this.baseUrl + "/pass?passFor=" + passFor + '&unitID=' + unitID + '&vendorId=' + vendorId);
    }
    getPass(labourId: number) {
        return this.httpClient.get(this.baseUrl + '/' + labourId);
    }
    getPassByRegId(RegId: number) {
        return this.httpClient.get(this.baseUrl + '/id?vehicleRegId=' + RegId);
    }
    getPasslistall() {
        return this.httpClient.get(this.baseUrl + "/allNames");
    }
    uploadlabourPhoto(fromdata: FormData) {
        return this.httpClient.post(this.baseUrl + '/uploadPhoto', fromdata, { observe: 'response' });
    }
    updateStatusandRemarks(passId: number, status: string, remarks: string) {
        return this.httpClient.get(this.baseUrl + '/updateStatusAndRejectedRemarks?labourPassId=' + passId + '&status=' + status + '&rejectedRemarks=' + remarks);
    }

    updateSubmission(passId: number, status: string) {
        return this.httpClient.get(this.baseUrl + '/updateSubmission?labourPassId=' + passId + '&submission=' + status);
    }
    getAllDetailsByStatus(status: String) {
        return this.httpClient.get(this.baseUrl + '/status?status=' + status);
    }
    getBySubmission(submission: String) {
        return this.httpClient.get(this.baseUrl + '/submission?submission=' + submission);
    }
    getByrequestUnitId(requestUnitId: number) {
        return this.httpClient.get(this.baseUrl + '/UnitId?requestUnitId=' + requestUnitId);
    }
    getByrequestUnitIdAndStatus(requestUnitId: number, status: String) {
        return this.httpClient.get(this.baseUrl + '/UnitIdAndStatus?requestUnitId=' + requestUnitId + '&status=' + status);
    }
    getByrequestUnitIdAndSubmission(requestUnitId: number, submission: String) {
        return this.httpClient.get(this.baseUrl + '/UnitIdAndSubmission?requestUnitId=' + requestUnitId + '&submission=' + submission);
    }

    getByContractorId(contractorId: number) {
        return this.httpClient.get(this.baseUrl + '/contractorId?contractorId=' + contractorId);
    }



    notifyPassCreated() {
        this.PassCreatedSubject.next(true);
    }
    editPassRequest(labourId: number) {
        this.PassEditSubject.next(labourId);
    }
    getDetailsBySubmissionAndPassFor(passFor: string, submission: string, unitID: number, vendorId: number) {
        return this.httpClient.get(this.baseUrl + '/searchByPassForAndSubmission?passFor=' + passFor + '&submission=' + submission + '&unitID=' + unitID + '&vendorId=' + vendorId);

    }
    getDetailsByApprovedStatusAndPassFor(passFor: string, approvedStatus: string, unitID: number, vendorId: number) {
        return this.httpClient.get(this.baseUrl + '/searchByPassForAndApprovedStatus?passFor=' + passFor + '&approvedStatus=' + approvedStatus + '&unitID=' + unitID + '&vendorId=' + vendorId);
    }
    getDetailsByPassIdAndVendorId(passFor: string, passId: number, vendorId: number) {
        return this.httpClient.get(this.baseUrl + '/searchByVendorIdAndPassId?passFor=' + passFor + '&passId=' + passId + '&vendorId=' + vendorId);
    }

    getDetailsByPassFor(passFor: String) {
        return this.httpClient.get(this.baseUrl + '/searchByPassFor?passFor=' + passFor);
    }
    getDetailsByPassForStatus(passFor: String, approvedStatus: string) {
        return this.httpClient.get(this.baseUrl + '/searchByPassForApprovedStatus?passFor=' + passFor + '&approvedStatus=' + approvedStatus);
    }
    getDetailsByPassForSubmission(passFor: String, submission: string) {
        return this.httpClient.get(this.baseUrl + '/searchByPassForSubmission?passFor=' + passFor + '&submission=' + submission);
    }
    getDetailsList(passFor: string, vendorId: number, unitApproval: string, unitID: number) {
        return this.httpClient.get(this.baseUrl + '/getByDetailsList?passFor=' + passFor + '&vendorId=' + vendorId + '&unitApproval=' + unitApproval + '&unitID=' + unitID);
    }

    getByPassFor(passFor: string, vendorId: number) {
        return this.httpClient.get(this.baseUrl + '/passByVendorId?passFor=' + passFor + '&vendorId=' + vendorId);
    }
    getDetailsByApprovedStatusAndVendorId(passFor: string, approvedStatus: string, vendorId: number) {
        return this.httpClient.get(this.baseUrl + '/searchByVendorIdAndApprovedStatus?passFor=' + passFor + '&approvedStatus=' + approvedStatus + '&vendorId=' + vendorId);
    }
    getDetailsByVendorIdSubmission(passFor: String, submission: string, vendorId: number) {
        return this.httpClient.get(this.baseUrl + '/searchByPassForSubmissionAndVendorId?passFor=' + passFor + '&submission=' + submission + '&vendorId=' + vendorId);
    }
    getDetails(passFor: string, vendorId: number, gatePassStatus: string, unitID: number) {
        return this.httpClient.get(this.baseUrl + '/getByDetails?passFor=' + passFor + '&vendorId=' + vendorId + '&gatePassStatus=' + gatePassStatus + '&unitID=' + unitID);
    }
    getDetailsByDates(passFor: string, vendorId: number, gatePassStatus: string, unitID: number, passValidFromDate: string, passValidToDate: string) {
        return this.httpClient.get(this.baseUrl + '/getByDetails?passFor=' + passFor + '&vendorId=' + vendorId + '&gatePassStatus=' + gatePassStatus + '&unitID=' + unitID + '&passValidFromDate=' + passValidFromDate + '&passValidToDate=' + passValidToDate);
    }
    getByDetailsByList(passFor: string, vendorId: number, unitID: number, passValidFromDate: string, passValidToDate: string) {
        return this.httpClient.get(this.baseUrl + '/getByDetails?passFor=' + passFor + '&vendorId=' + vendorId + '&unitID=' + unitID + '&passValidFromDate=' + passValidFromDate + '&passValidToDate=' + passValidToDate);
    }



    //passGenerationSchedule
    getPassGenerationSchedule(passGenerationId: number) {
        return this.httpClient.get(this.baseUrlpassShedule + '/passGenerationId?passGenerationId=' + passGenerationId);
    }
    unitStatusUpdate(passGenerationScheduleId: number, unitStatus: string) {
        return this.httpClient.get(this.baseUrlpassShedule + '/unitStatus?passGenerationScheduleId=' + passGenerationScheduleId + '&unitStatus=' + unitStatus);
    }
    unitCheckInUpdate(passGenerationScheduleId: number, unitCheckIn: string) {
        return this.httpClient.get(this.baseUrlpassShedule + '/unitCheckIn?passGenerationScheduleId=' + passGenerationScheduleId + '&unitCheckIn=' + unitCheckIn);
    }
    unitCheckOut(passGenerationScheduleId: number, unitCheckOut: string) {
        return this.httpClient.get(this.baseUrlpassShedule + '/unitCheckOut?passGenerationScheduleId=' + passGenerationScheduleId + '&unitCheckOut=' + unitCheckOut);
    }
    //passTransaction
    SavePassTransaction(passTran: PassTransactionModel) {
        return this.httpClient.post(this.baseUrlpassTransaction, passTran);
    }
    GetRenewValidateDates(passFor: string, vendorId: number, PassID: number, unitID: number) {
        return this.httpClient.get(this.baseUrl + '/GetRenewValidateDates?passFor=' + passFor + '&vendorId=' + vendorId + '&PassID=' + PassID + '&unitID=' + unitID);
    }
    GetPassEntryDt(passFor: string, status: string, fromDate: string, toDate: string, unitId: number) {
        return this.httpClient.get(this.baseUrl + '/GetPassEntryDt?passFor=' + passFor + '&status=' + status + '&fromDate=' + fromDate + '&toDate=' + toDate + '&unitId=' + unitId);
    }

    //passForbarCode
    GetPassforBarCode(passFor: string, barCodeId: string) {
        return this.httpClient.get(this.baseUrl + '/passForAndbarCode?passFor=' + passFor + '&barCodeId=' + barCodeId);
    }

    GetUnitPassEntryDt(passFor: string, status: string, fromDate: string, toDate: string, unitId: number) {
        return this.httpClient.get(this.baseUrl + '/GetUnitPassEntryDt?passFor=' + passFor + '&status=' + status + '&fromDate=' + fromDate + '&toDate=' + toDate + '&unitId=' + unitId);
    }

    saveUnitPassTransaction(passTran: UnitPassTransaction) {
        return this.httpClient.post(this.baseUrlUnitpassTransaction + '/saveUnitPassTransaction', passTran);
    }

    passForAndbarCodeUnit(passFor: string, barCodeId: string, UnitID: number) {
        return this.httpClient.get(this.baseUrl + '/passForAndbarCodeUnit?passFor=' + passFor + '&barCodeId=' + barCodeId + '&UnitID=' + UnitID);
    }
    GetBarCodebyPassID(PassID: Number,passFor:number) {
        return this.httpClient.get(this.baseUrl + '/GetBarCodebyPassID?PassID=' + PassID + '&passFor=' + passFor, { headers: (new HttpHeaders({ 'accept': '*/*' })), responseType: 'text' });
    }

}
