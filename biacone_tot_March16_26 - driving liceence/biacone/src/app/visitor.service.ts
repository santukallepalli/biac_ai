import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { VisitorRequest } from './vms/visitor-form/entities/visitorRequest';
import { environment } from '../environments/environment';
import { Subject } from 'rxjs';
import { AuthService } from './auth.service';
import { FormGroup } from '@angular/forms';
@Injectable({
  providedIn: 'root'
})
export class VisitorService {

  private apiurl = environment.vmsApiUrl + 'api/vms/visitor/';
  private apiaddurl = environment.vmsApiUrl + 'api/vms/additionalVisitor/';
  private apidetailsurl = environment.vmsApiUrl + 'api/vms/visitor/details/';
  private visitorCreatedSubject = new Subject<any>();
  visitorCreatedObservable = this.visitorCreatedSubject.asObservable();

  private visitorActionSubject = new Subject<any>();
  visitorActionObservable = this.visitorActionSubject.asObservable();

  constructor(private httpClient: HttpClient, private authService: AuthService) { }

  registerVisitor(visitor: VisitorRequest) {
    return this.httpClient.post(this.apiurl, visitor);
  }

  reAssignVisitor(visitor: VisitorRequest) {
    return this.httpClient.post(this.apiurl + 'reassign', visitor);
  }

  editVisitor(visitorId: number, action: string) {
    const obj = { 'visitorId': visitorId, 'action': action };
    this.visitorActionSubject.next(obj);
  }

  getVisitorList() {
    return this.httpClient.get(this.apiurl + 'all');
  }
  getAllVisitorListByStatus(status: string) {
    return this.httpClient.post(this.apiurl + 'visitorsByStatus', { status: status });
  }

  AllvisitorSearch(status: any, fromDate: string, toDate: string) {
    return this.httpClient.post(this.apiurl + 'search', { status: status, fromDate: fromDate, toDate: toDate });
  }

  getVisitorListByStatus(status: string, unitID: number) {
    var companyid = this.authService.getUser().unitId;
    return this.httpClient.post(this.apiurl + 'unitvisitorsByStatus', { status: status, visitingcompanyid: unitID });
  }

  visitorSearch(status: any, fromDate: string, toDate: string, unitID: number) {
    var companyid = this.authService.getUser().unitId;
    return this.httpClient.post(this.apiurl + 'searchbyUnitID', { status: status, fromDate: fromDate, toDate: toDate, unitID: unitID });
  }
  getVisitorGreyList() {
    return this.httpClient.get(this.apiurl + 'greylist');
  }

  getVisitorDetails(visitorId: number) {
    return this.httpClient.get(this.apiurl + visitorId);
  }
  updateVisitorStatus(visitorDetailsId: number, reason: string) {
    return this.httpClient.put(this.apiurl + 'details/unBlockVisitor', { visitorDetailsId: visitorDetailsId, reason: reason });
  }

  updateVisitorApprovalStatus(visitorScheduleId: number, reason: string) {
    return this.httpClient.put(this.apiurl + 'approve', { visitingScheduleId: visitorScheduleId, reason: reason });
  }

  notifyVisitorCreated() {
    this.visitorCreatedSubject.next(true);
  }
  uploadInterViewDocument(fromdata: FormData) {
    return this.httpClient.post(this.apiurl + '/uploadInterviewDoc', fromdata, { observe: 'response' });
  }

  blockVisitor(visitorId: number) {
    return this.httpClient.get(this.apiurl + 'visitorStatusUpdation?visitorId=' + visitorId + '&status=Blocked');
  }
  updateVisitorbyAction(visitorId: number, status: string) {
    return this.httpClient.get(this.apiurl + 'visitorStatusUpdation?visitorId=' + visitorId + '&status=' + status);
  }
  VisitorCancel(visitorId: number, Mobile: string,Otp:string) {
    return this.httpClient.get(this.apiurl + 'visitorCancel?visitorId=' + visitorId + '&Mobile=' + Mobile+ '&Otp=' + Otp);
  }
  updateVisitorStatusByAction(visitorId: number, status: string, visitingScheduleId: number) {
    return this.httpClient.put(this.apiurl + 'updateStatus?visitorId=' + visitorId + '&status=' + status + '&VisitingScheduleID=' + visitingScheduleId, {});
  }

  AddupdateVisitorStatusByAction(visitorId: number, status: string) {
    return this.httpClient.get(this.apiaddurl + 'additionalVisitorStatusUpdation?additionalVisitorId=' + visitorId + '&status=' + status, {});
  }
  foreignvisitoruploaddocument(fromdata: FormData) {
    return this.httpClient.post(this.apiurl + '/uploadDocument', fromdata, { observe: 'response' });

  }
  additionalVisitorUnitCheckInUpdation(additionalVisitorId: number, unitCheckIn: string,remarks:string) {
    return this.httpClient.get(this.apiaddurl + 'additionalVisitorUnitCheckInUpdation?additionalVisitorId=' + additionalVisitorId + '&unitCheckIn=' + unitCheckIn+ '&remarks=' + remarks, {});
  }
  additionalVisitorUnitCheckOutUpdation(additionalVisitorId: number, unitCheckOut: string) {
    return this.httpClient.get(this.apiaddurl + 'additionalVisitorUnitCheckOutUpdation?additionalVisitorId=' + additionalVisitorId + '&unitCheckOut=' + unitCheckOut, {});
  }
  additionalVisitorUnitStatusUpdation(additionalVisitorId: number, unitStatus: string) {
    return this.httpClient.get(this.apiaddurl + 'additionalVisitorUnitStatusUpdation?additionalVisitorId=' + additionalVisitorId + '&unitStatus=' + unitStatus, {});
  }
  additionalVisitorMainGateStatusUpdation(additionalVisitorId: number, mainGateStatus: string) {
    return this.httpClient.get(this.apiaddurl + 'additionalVisitorMainGateStatusUpdation?additionalVisitorId=' + additionalVisitorId + '&mainGateStatus=' + mainGateStatus, {});
  }

  visitorUnitCheckOutStatusUpdation(visitingScheduleId: number, unitCheckOut: string) {
    return this.httpClient.get(this.apiurl + 'visitorUnitCheckOutStatusUpdation?unitCheckOut=' + unitCheckOut + '&visitingScheduleId=' + visitingScheduleId, {});
  }

  visitorUnitCheckInStatusUpdation(visitingScheduleId: number, unitCheckIn: string,remarks) {
    return this.httpClient.get(this.apiurl + 'visitorUnitCheckInStatusUpdation?unitCheckIn=' + unitCheckIn + '&visitingScheduleId=' + visitingScheduleId+ '&remarks=' + remarks, {});
  }
  visitorunitStatusUpdation(visitingScheduleId: number, unitStatus: string) {
    return this.httpClient.get(this.apiurl + 'visitorUnitStatusUpdation?unitStatus=' + unitStatus + '&visitingScheduleId=' + visitingScheduleId);
  }
  visitorMainGateStatusUpdation(visitingScheduleId: number, mainGateStatus: string) {
    return this.httpClient.get(this.apiurl + 'visitorMainGateStatusUpdation?mainGateStatus=' + mainGateStatus + '&visitingScheduleId=' + visitingScheduleId, {});
  }

  visitorMainGateCheckInUpdation(fromTime: string, visitingScheduleId) {
    return this.httpClient.get(this.apiurl + 'visitorMainGateCheckInUpdation?fromTime=' + fromTime + '&visitingScheduleId=' + visitingScheduleId, {});
  }
  visitorMainGateCheckOutUpdation(toTime: string, visitingScheduleId) {
    return this.httpClient.get(this.apiurl + 'visitorMainGateCheckOutUpdation?toTime=' + toTime + '&visitingScheduleId=' + visitingScheduleId, {});
  }
  unitvisitorsByStatusByApproval(unitID: number) {
    return this.httpClient.get(this.apiurl + 'unitvisitorsByStatus?visitingcompanyid=' + unitID);
  }
  UpdatevisitorApprovalorReject(visitorId: number, approveStatus: string, rejectedRemarks: string, VisitingScheduleID: number) {
    return this.httpClient.get(this.apiurl + 'visitorApproval?visitorId=' + visitorId + '&approveStatus=' + approveStatus + '&rejectedRemarks=' + rejectedRemarks + '&VisitingScheduleID=' + VisitingScheduleID, {});
  }
  getVisitorListByNotApplied(unitID: number) {
    return this.httpClient.get(this.apiurl + 'GetVisitorDetailsByUnitId?unitId=' + unitID);
  }
  updateVisitorDetails(visitingdetails: any) {
    return this.httpClient.post(this.apidetailsurl, visitingdetails);
  }
  GetVisitorTransactions(VisitorId: Number, TrType: number) {
    return this.httpClient.get(this.apiurl + 'GetVisitorTransactions?VisitorId=' + VisitorId + '&TrType=' + TrType);
  }
  VisitorSearchbyMobileNo(MobileNumber: string) {
    return this.httpClient.get(this.apiurl + 'searchbyMobileNo?MobileNumber='+MobileNumber);
  }

  saveOtherUnitVisitor(visitor: VisitorRequest) {
    return this.httpClient.post(this.apiurl + 'saveotherUnit', visitor);
  }

}

