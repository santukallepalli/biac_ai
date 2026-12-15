import { Component, OnInit } from '@angular/core';
import { RagStatusServices } from '../../services/ragstatus.service';
import { RagStatusModel, RagStatusTableModel } from '../../models/ragstatus.model'
import { Router } from '@angular/router';
import { AuthService } from './../../../auth.service';

@Component({
  selector: 'app-ragstatus',
  templateUrl: './ragstatus.component.html',
  styleUrls: ['./ragstatus.component.css']
})
export class RagstatusComponent implements OnInit {

  ragstatuslst: RagStatusModel[] = [];
  ragstatustablelst: RagStatusTableModel[] = [];
  selyear = 0; selperiod = "";
  effectiveDate: Date; submiteffectiveDate = false; minimumDate = new Date();
  yearcounter = [];
  ragFor = "Unit";
  constructor(private ragstatusService: RagStatusServices, private router: Router, private authService: AuthService) {
    var oldyear = this.minimumDate.getFullYear() - 10;
    for (let i = 0; i < 20; i++) {
      this.yearcounter.push(oldyear + i);
    }
    var halfyear1 = "4,5,6,7,8,9"; var halfyear2 = "10,11,12,1,2,3";
    var currentmonth = new Date().getMonth(); var currentyear = new Date().getFullYear();
    if (halfyear1.includes(String(currentmonth))) {
      this.selperiod = "H2";
      this.selyear = currentyear - 1;
    }
    else if (halfyear2.includes(String(currentmonth))) {
      this.selperiod = "H1";
      if (currentmonth == 1 || currentmonth == 2 || currentmonth == 3)
        this.selyear = currentyear - 1;
      else
        this.selyear = currentyear;
    }
    this.selperiod = "H2";
    this.GetRagStatus();

    // this.GetRagStatus();
  }

  ngOnInit() {
  }

  GetRagStatus() {
    this.ragstatuslst = []; this.ragstatustablelst = [];
    var UnitId = this.authService.getUser().unitId;
    if (this.ragFor === 'Unit') {
      this.ragstatusService.RagStatusByUnit(this.selyear, this.selperiod).subscribe((responce: any) => {
        if (responce) {
          responce.forEach(data => {
            this.ragstatusService.RagStatusByUintRGB(this.selyear, this.selperiod, data.vendorID).subscribe((perResponce: any) => {
              this.setRagStatus(data, perResponce);
            });
          });
        }
      });
    } else {
      this.ragstatusService.getRagStatus(this.selyear, this.selperiod, Number(UnitId)).subscribe((responce: any) => {
        if (responce) {
          responce.forEach(data => {
            this.ragstatusService.RagStatusByVendorRGB(this.selyear, this.selperiod, data.vendorID).subscribe((perResponce: any) => {
              this.setRagStatus(data, perResponce);
            });
          });
        }
      });
    }
  }

  setRagStatus(data: any, perResponce: any) {
    let ragstatusModel = new RagStatusModel();
    ragstatusModel.vendorID = data.vendorID;
    ragstatusModel.vendorName = data.vendorName;
    ragstatusModel.noofBusses = data.noofBusses;
    ragstatusModel.ambergranList = perResponce.ambergran;
    ragstatusModel.greenList = perResponce.green;
    ragstatusModel.redList = perResponce.red;
    ragstatusModel.noofExceptionBusses = perResponce.ambergran.length + perResponce.green.length + perResponce.red.length;
    let totallength = 0;
    if (perResponce.ambergran) {
      let ambergransSum = 0; perResponce.ambergran.forEach(a => ambergransSum += a.precentage);
      ragstatusModel.ambergranPrecentage = ambergransSum != 0 ? Math.round(ambergransSum / perResponce.ambergran.length) : 0;
      totallength += ragstatusModel.ambergranPrecentage == 0 ? 0 : 1
    }
    if (perResponce.green) {
      let greenSum = 0; perResponce.green.forEach(a => greenSum += a.precentage);
      ragstatusModel.greenPrecentage = greenSum != 0 ? Math.round(greenSum / perResponce.green.length) : 0;
      totallength += ragstatusModel.greenPrecentage == 0 ? 0 : 1
    }
    if (perResponce.red) {
      let redSum = 0; perResponce.red.forEach(a => redSum += a.precentage);
      ragstatusModel.redPrecentage = redSum != 0 ? Math.round(redSum / perResponce.red.length) : 0;
      totallength += ragstatusModel.redPrecentage == 0 ? 0 : 1
    }
    const totalsum = ragstatusModel.ambergranPrecentage + ragstatusModel.greenPrecentage + ragstatusModel.redPrecentage;
    ragstatusModel.ragStatusPresent = ragstatusModel.noofExceptionBusses != 0 && data.noofBusses != 0 ? Math.round((ragstatusModel.noofExceptionBusses / ragstatusModel.noofBusses) *100 ) : 0;
    this.ragstatuslst.push(ragstatusModel);
  }

  GotoVehicleStatus(ragStatus: RagStatusModel) {
    this.router.navigate(['ragvehiclestatus'], { queryParams: { VendorId: ragStatus.vendorID, VendorName: ragStatus.vendorName, Ragpersent: ragStatus.ragStatusPresent, Year: this.selyear, Period: this.selperiod } });
  }
  CheckRagPresentage(data: any) {
    data.ragStatusPresent = data.ragStatusPresent == null ? 0 : data.ragStatusPresent;

  }

  GotoVehicleStatusList(ragStatus: RagStatusModel, percentageColor: string, percentage: number) {
    if (percentageColor === 'green' && ragStatus.greenList.length > 0) {
      sessionStorage.setItem('vehiclestatusList', JSON.stringify(ragStatus.greenList));
      this.router.navigate(['ragvehiclestatuslist'], { queryParams: { VendorId: ragStatus.vendorID, ragFor: this.ragFor, VendorName: ragStatus.vendorName, Ragpersent: percentage, percentageColor: percentageColor, Year: this.selyear, Period: this.selperiod } });
    }
    if (percentageColor === 'ambergran' && ragStatus.ambergranList.length > 0) {
      sessionStorage.setItem('vehiclestatusList', JSON.stringify(ragStatus.ambergranList));
      this.router.navigate(['ragvehiclestatuslist'], { queryParams: { VendorId: ragStatus.vendorID, ragFor: this.ragFor, VendorName: ragStatus.vendorName, Ragpersent: percentage, percentageColor: percentageColor, Year: this.selyear, Period: this.selperiod } });
    }
    if (percentageColor === 'red' && ragStatus.redList.length > 0) {
      sessionStorage.setItem('vehiclestatusList', JSON.stringify(ragStatus.redList));
      this.router.navigate(['ragvehiclestatuslist'], { queryParams: { VendorId: ragStatus.vendorID, ragFor: this.ragFor, VendorName: ragStatus.vendorName, Ragpersent: percentage, percentageColor: percentageColor, Year: this.selyear, Period: this.selperiod } });
    }

  }

}
