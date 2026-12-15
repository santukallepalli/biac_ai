import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Subject } from 'rxjs';
import { AuthService } from '../../auth.service';
import { MVehicleMainParamaters, MVehicleRequestParamaters } from '../models/dashboard.model';
@Injectable({
  providedIn: 'root'
})
export class ScreenerService {
  private apiurl = 'https://deoscreenerapi.deoappscenter.com/api/Screener/';
  constructor(private httpClient: HttpClient, private authService: AuthService) { }

  GetUnitList() {
    return this.httpClient.get(this.apiurl + 'GetUnitList');
  }
  GetMainScreenerList() {
    return this.httpClient.get(this.apiurl + 'GetMainScreenerList');
  }
  GetUnitMainScreenerList(UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetUnitMainScreenerList?UnitID=' + UnitID);
  }

  GetGraph(Period: number, Status: number) {
    return this.httpClient.get(this.apiurl + 'GetGraph?Period=' + Period + '&Status=' + Status);
  }
  GetGraphUnit(UnitID: number, Period: number, Status: number) {
    return this.httpClient.get(this.apiurl + 'GetGraphUnit?UnitID=' + UnitID + '&Period=' + Period + '&Status=' + Status);
  }

  GetPeersList(UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetPeersList?UnitID=' + UnitID);
  }
  GetGraphByDates(FromDate: string, Todate: string, status: number) {
    return this.httpClient.get(this.apiurl + 'GetGraphByDates?FromDate=' + FromDate + '&Todate=' + Todate + '&status=' + status);
  }
  GetGraphUnitByDates(FromDate: string, Todate: string, UnitID: number, status: number) {
    return this.httpClient.get(this.apiurl + 'GetGraphUnitByDates?FromDate=' + FromDate + '&Todate=' + Todate + '&UnitID=' + UnitID + '&status=' + status);
  }

  GetInVisitorList(UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetInVisitorList?UnitID=' + UnitID);
  }
  GetOutVisitorList(UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetOutVisitorList?UnitID=' + UnitID);
  }
  GetNotShowVisitorList(UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetNotShowVisitorList?UnitID=' + UnitID);
  }
  GetInButNotOutVisitorsList(UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetInButNotOutVisitorsList?UnitID=' + UnitID);
  }
  GetQuaterellyResult(UnitID: number, Year: number) {
    return this.httpClient.get(this.apiurl + 'GetQuaterellyResult?UnitID=' + UnitID + '&Year=' + Year);
  }
  GetQuaterellyResultPeriod(FromDate: string, ToDate: string, UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetQuaterellyResultPeriod?FromDate=' + FromDate + '&ToDate=' + ToDate + '&UnitID=' + UnitID);
  }


  GetUnitPassMainDetails(UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetUnitPassMainDetails?UnitID=' + UnitID);
  }
  GetWorkerPassDetails(UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetWorkerPassDetails?UnitID=' + UnitID);
  }
  GetSupervisiorPassDetails(UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetSupervisiorPassDetails?UnitID=' + UnitID);
  }
  GetDriverPassDetails(UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetDriverPassDetails?UnitID=' + UnitID);
  }
  GetVehiclePassDetails(UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetVehiclePassDetails?UnitID=' + UnitID);
  }

  GetPassGraphUnit(UnitID: number, Period: number, Status: number) {
    return this.httpClient.get(this.apiurl + 'GetPassGraphUnit?UnitID=' + UnitID + '&Period=' + Period + '&Status=' + Status);
  }

  GetPassGraphUnitByDates(UnitID: number, Status: number, FromDate: string, Todate: string) {
    return this.httpClient.get(this.apiurl + 'GetPassGraphUnitByDates?UnitID=' + UnitID + '&Status=' + Status + '&FromDate=' + FromDate + '&Todate=' + Todate);
  }

  GetPassQuterellyResultPeriod(FromDate: string, ToDate: string, UnitID: number, PassFor: number) {
    return this.httpClient.get(this.apiurl + 'GetPassQuterellyResultPeriod?FromDate=' + FromDate + '&ToDate=' + ToDate + '&UnitID=' + UnitID + '&PassFor=' + PassFor);
  }

  GetPassQuterellyResultPeriodList(FromDate: string, ToDate: string, UnitID: number, PassFor: number) {
    return this.httpClient.get(this.apiurl + 'GetPassQuterellyResultPeriodList?FromDate=' + FromDate + '&ToDate=' + ToDate + '&UnitID=' + UnitID + '&PassFor=' + PassFor);
  }


  //VEHICLE 

  GetShiftWiseMainDetails(model: MVehicleMainParamaters) {
    return this.httpClient.post(this.apiurl + 'GetShiftWiseMainDetails', model);
  }

  GetShiftRouteMainDetails(UnitID: number, idReader: number, Date: string, FromTime: string, ToTime: string) {
    return this.httpClient.get(this.apiurl + 'GetShiftRouteMainDetails?UnitID=' + UnitID + '&idReader=' + idReader + '&Date=' + Date + '&FromTime=' + FromTime + '&ToTime=' + ToTime);
  }

  GetVehicleGraphUnit(UnitID: number, Period: number, INFromTime: string, INToTime: string, OutFromTime: string, OutTotime: string) {
    return this.httpClient.get(this.apiurl + 'GetVehicleGraphUnit?UnitID=' + UnitID + '&Period=' + Period + '&INFromTime=' + INFromTime + '&INToTime=' + INToTime + '&OutFromTime=' + OutFromTime + '&OutTotime=' + OutTotime);
  }

  GetVehicleGraphUnitByDates(UnitID: number, FromDate: string, Todate: string, INFromTime: string, INToTime: string, OutFromTime: string, OutTotime: string) {
    return this.httpClient.get(this.apiurl + 'GetVehicleGraphUnitByDates?UnitID=' + UnitID + '&FromDate=' + FromDate + '&Todate=' + Todate + '&INFromTime=' + INFromTime + '&INToTime=' + INToTime + '&OutFromTime=' + OutFromTime + '&OutTotime=' + OutTotime);
  }
  GetVehicleQuterellyResultPeriodList(model: MVehicleRequestParamaters) {
    return this.httpClient.post(this.apiurl + 'GetVehicleQuterellyResultPeriodList', model);
  }


  GetShiftWiseOverAllMainDetails(model: MVehicleMainParamaters) {
    return this.httpClient.post(this.apiurl + 'GetShiftWiseOverAllMainDetails', model);
  }
  GetShiftRouteOverAllMainDetails(idReader: number, Date: string, FromTime: string, ToTime: string) {
    return this.httpClient.get(this.apiurl + 'GetShiftRouteOverAllMainDetails?idReader=' + idReader + '&Date=' + Date + '&FromTime=' + FromTime + '&ToTime=' + ToTime);
  }
}
