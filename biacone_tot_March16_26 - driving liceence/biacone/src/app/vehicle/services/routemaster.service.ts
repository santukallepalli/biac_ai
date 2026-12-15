import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject } from 'rxjs';
import { environment } from '../../../environments/environment';
import { VehicleStatusNotAvailableModel, VehicleEventsModel, RouteNoModel, VehicleEmployeeModel } from '../models/mshiftwisevehiclestatusreport.model';
import { RevisedroutesModel, RouteMasterModel } from '../models/routemaster.model';
@Injectable({
    providedIn: 'root'
})
export class RouteMasterService {
    private baseUrl = environment.vehicleApiUrl + 'api/routemster';
    private baseUrlTrans = environment.vehicleApiUrl + 'api/routetrans';
    private baseUrlRevisedroutes = environment.vehicleApiUrl + 'api/Revisedroutes';
    constructor(private httpClient: HttpClient) { }
    SaveRouteMaster(routeMaster: RouteMasterModel) {
        return this.httpClient.post(this.baseUrl, routeMaster);
    }
    GetAllRouteMaster() {
        return this.httpClient.get(this.baseUrl + "/all");
    }
    GetRouteMaster(masterId: number) {
        return this.httpClient.get(this.baseUrl + "/" + masterId);
    }

    GetRouteMasterbyUnit(fromDate: string, UnitID: number, Shift: number) {
        return this.httpClient.get(this.baseUrlTrans + '/GetRouteMasterbyUnit?fromDate=' + fromDate + '&UnitID=' + UnitID + '&Shift=' + Shift);
    }
    Revisedroutes(model: RevisedroutesModel) {
        return this.httpClient.post(this.baseUrlRevisedroutes, model);
    }
    DeleteRevisedDate(revisedID: number) {
        return this.httpClient.get(this.baseUrlRevisedroutes + '/Delete?revisedID=' + revisedID);
    }
}