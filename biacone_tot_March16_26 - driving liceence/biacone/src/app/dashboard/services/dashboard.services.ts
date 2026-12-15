import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Subject } from 'rxjs';
import { AuthService } from '../../auth.service';
@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private apiurl = environment.dashboardApiUrl + 'api/DashBoard/';
  constructor(private httpClient: HttpClient, private authService: AuthService) { }

  GetVisitorDBDetails(FromDate: string, ToDate: string) {
    return this.httpClient.get(this.apiurl + 'GetVisitorDBDetails?FromDate=' + FromDate + '&ToDate=' + ToDate);
  }
  GetUnitVisitorDBDetails(FromDate: string, ToDate: string, UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetUnitVisitorDBDetails?FromDate=' + FromDate + '&ToDate=' + ToDate + "&UnitID=" + UnitID);
  }
  GetVisitorDetailsbyVisitorType(FromDate: string, ToDate: string, VisitorType: number) {
    return this.httpClient.get(this.apiurl + 'GetVisitorDetailsbyVisitorType?FromDate=' + FromDate + '&ToDate=' + ToDate + "&VisitorType=" + VisitorType);
  }

  GetVisitorDetailsbyUnit(FromDate: string, ToDate: string, UnitID: number) {
    return this.httpClient.get(this.apiurl + 'GetVisitorDetailsbyUnit?FromDate=' + FromDate + '&ToDate=' + ToDate + "&UnitID=" + UnitID);
  }
}
