import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Subject, Observable,BehaviorSubject, from } from 'rxjs';
import { environment } from '../../../environments/environment';
import { RagVehicleInspection } from '../models/ragvehicleinspection.model';
import {RagStatusModel} from '../models/ragstatus.model'
@Injectable({
  providedIn: 'root'
})
export class RagStatusServices {

    private baseUrl = environment.vehicleApiUrl + 'api/vehicle/';
    constructor(private httpClient: HttpClient) { }
        
    
    // getRagStatus() {
    //     return this.httpClient.get(this.baseUrl+"RagStatus");
    // }
    getRagStatus(Year:number,Period:string,unitId:number){
      return this.httpClient.get(this.baseUrl+"RagStatus?Year="+Year+"&Period="+Period+"&UnitID="+unitId);
    }
    RagStatusByUnit(Year:number,Period:string){
      return this.httpClient.get(this.baseUrl+"RagStatusByUnit?Year="+Year+"&Period="+Period);
    }
    RagStatusByUintRGB(Year:number,Period:string,unitId:number){
      return this.httpClient.get(this.baseUrl+"RagStatusByUintRGB?Year="+Year+"&Period="+Period+"&UnitID="+unitId);
    }
    RagStatusByVendorRGB(Year:number,Period:string,VendorId:number){
      return this.httpClient.get(this.baseUrl+"RagStatusByVendorRGB?Year="+Year+"&Period="+Period+"&VendorId="+VendorId);
    }
    getRagVehicleStatus(VendorId:number,unitId:number){
      return this.httpClient.get(this.baseUrl+"RagStatusVendorWise?VendorId="+VendorId+"&UnitID="+unitId);

    }
    getRagStatusVehicleWise(Year:number,Period:string,VehregID:number){
      return this.httpClient.get(this.baseUrl+"RagStatusVehicleWise?Year="+Year+"&Period="+Period+"&VehregID="+VehregID);

    }
    getRagStatusParamaterWise(Year:number,Period:string,VehregID:number,PaParentID:number){
      //alert(this.baseUrl+"RagStatusParamaterWise?Year="+Year+"&Period="+Period+"&VehregID="+VehregID+"&PaParentID="+PaParentID);
      return this.httpClient.get(this.baseUrl+"RagStatusParamaterWise?Year="+Year+"&Period="+Period+"&VehregID="+VehregID+"&PaParentID="+PaParentID);

    }
    private vehicaleStatusListSubject = new Subject<any>();
    vehicaleStatusListObservable = this.vehicaleStatusListSubject.asObservable();

    VehicaleStatusList(vehicleList: any) {
    this.vehicaleStatusListSubject.next(vehicleList);
  }
}
