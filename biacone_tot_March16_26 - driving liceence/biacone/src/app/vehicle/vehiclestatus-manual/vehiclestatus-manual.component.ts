import { Component, OnDestroy, OnInit } from '@angular/core';
import { AuthService } from '../../auth.service';
import { TotalShiftVehicleStatusReportModel, shiftWiseVehicleStatusReportModel, VehicleEntryExistStatusModel, VehicleStatusNotAvailableModel, VehicleStatusReportModel, VehicleReportRouteStatusModel } from '../models/mshiftwisevehiclestatusreport.model';
import { VehicleStatusService } from '../services/vehiclestatus.service';
import { Router, ActivatedRoute } from '@angular/router';
import { DatePipe } from '@angular/common';
@Component({
  selector: 'app-vehiclestatus-manual',
  templateUrl: './vehiclestatus-manual.component.html',
  styleUrls: ['./vehiclestatus-manual.component.css']
})
export class VehiclestatusManualComponent implements OnInit, OnDestroy {
  fromDate: Date; shift = "1"; entry = "1"; fromtime = "05:00"; totime = "11:00"; shiftval = "A"; entryval = "IN";
  reportFromTime = "05:00"; reportToTime = "05:40"; reportInTime = "05:40"; reportInToTime = "05:50";
  reportbusFromTime = "05:40"; reportbusToTime = "05:50";
  reportbusFromTime2 = "05:50"; reportbusToTime2 = "11:00"; reportbusIntime2 = "05:50"
  totalshiftmodel = new TotalShiftVehicleStatusReportModel(); showtotalvehicle = false; submitted = false;
  shiftwiselistmodel: shiftWiseVehicleStatusReportModel[] = [];
  vehicleentryexistmodel: VehicleEntryExistStatusModel[] = [];
  vehiclestatusreportlst: VehicleStatusReportModel[] = [];
  vehiclestatusnotavailabelst: VehicleStatusNotAvailableModel[] = [];
  vehiclestatussparelst: VehicleStatusNotAvailableModel[] = [];
  vehiclereportroutestatuslst: VehicleReportRouteStatusModel[] = [];
  vehiclereportroutestatuslst2: VehicleReportRouteStatusModel[] = [];
  reporttotalvehicles = 0; reporttotalintransit = 0; reporttotalincount = 0; reporttotalpercetage = "0"; yettopercentage = "0";
  reportroutetotalincount = 0; reporroutetotalpercentage = 0; routebusmaingate = 0; delaypercentage = "0";
  reportroutetotalincount2 = 0; polling: any;
  constructor(private router: Router, private authSerivces: AuthService, private statusServices: VehicleStatusService, private datePipe: DatePipe) {
    this.fromDate = new Date();
    this.getAllData();
    this.RightSideData();
  }

  ngOnInit() {
    this.polling = setInterval(() => {
      if (this.submitted) {
        this.getAllData();
      }
    }, 15000);

    this.polling = setInterval(() => {
      if (this.submitted) {
        this.RightSideData();
      }
    }, 30000);
  }
  ngOnDestroy(): void {
    // Do not forget to unsubscribe the event
    clearInterval(this.polling);
  }
  ShiftChange() {
    this.fromtime = ""; this.totime = "";
    if (this.shift == "1") {
      this.fromtime = "05:00"; this.totime = "11:00"; this.shiftval = "A";
      this.reportFromTime = "05:00"; this.reportToTime = "05:40"; this.reportInTime = "05:40"; this.reportInToTime = "05:50";
      this.reportbusFromTime = "05:40"; this.reportbusToTime = "05:49";
      this.reportbusFromTime2 = "05:50"; this.reportbusToTime2 = "11:00"; this.reportbusIntime2 = "5:50";
      this.entry = this.entry == "2" ? "1" : this.entry;
    } else if (this.shift == "2") {
      this.fromtime = "12:00"; this.totime = "17:00"; this.shiftval = "B";
      this.reportFromTime = "13:00"; this.reportToTime = "13:40"; this.reportInTime = "13:40"; this.reportInToTime = "13:50";
      this.reportbusFromTime = "13:40"; this.reportbusToTime = "13:49";
      this.reportbusFromTime2 = "13:50 "; this.reportbusToTime2 = "17:00"; this.reportbusIntime2 = "13:50"
      this.entry = this.entry == "3" ? "1" : this.entry;
    } else if (this.shift == "3") {
      this.fromtime = "18:00"; this.totime = "23:00"; this.shiftval = "C";
      this.reportFromTime = "18:00"; this.reportToTime = "18:40"; this.reportInTime = "18:40"; this.reportInToTime = "18:50";
      this.reportbusFromTime = "18:40"; this.reportbusToTime = "18:49";
      this.reportbusFromTime2 = "18:50 "; this.reportbusToTime2 = "23:59"; this.reportbusIntime2 = "18:50"
      this.entry = this.entry == "2" || this.entry == "3" ? "1" : this.entry;
    } else if (this.shift == "4") {
      this.shiftval = "General";
      this.entry = this.entry == "2" || this.entry == "3" ? "1" : this.entry;
    }


  }
  entryChange() {
    if (this.entry == "1") {
      this.entryval = "IN";
    } else if (this.entry == "0") {
      this.entryval = "OUT";
    }
    this.getAllData();
    this.RightSideData();
  }
  getAllData() {
    var fromdateval = this.formatDate(this.fromDate);
    if (fromdateval != "NaN-NaN-NaN" && this.shift != "" && this.entry != "") {
      this.submitted = true; this.fromTimeTotimeVal();
      var entrydata = this.entry == "2" ? "1" : this.entry == "3" ? "0" : this.entry;
      this.statusServices.getAllShiftWiseReportManually(fromdateval, this.fromtime, this.totime, Number(entrydata), Number(this.shift)).subscribe((result: shiftWiseVehicleStatusReportModel[]) => {
        this.shiftwiselistmodel = result;
        this.totalshiftmodel.totalVehicles = 0;
        this.totalshiftmodel.inAndOut = 0;
        this.totalshiftmodel.inAndOutPercentage = 0;
        this.shiftwiselistmodel.forEach(element => {
          this.totalshiftmodel.totalVehicles = this.totalshiftmodel.totalVehicles + element.totalVehicles;
        });
        this.shiftwiselistmodel.forEach(element => {
          this.totalshiftmodel.inAndOut = this.totalshiftmodel.inAndOut + element.inAndOut;
        });
        let percentageVal = 0;
        this.shiftwiselistmodel.forEach(element => {
          percentageVal = percentageVal + element.inAndOutPercentage;
        });
        this.totalshiftmodel.inAndOutPercentage = percentageVal != 0 ? (percentageVal / this.shiftwiselistmodel.length) : 0;
      });
      // this.statusServices.geAllVehiclestotalManually(fromdateval, this.fromtime, this.totime, Number(entrydata),Number(this.shift)).subscribe((response: TotalShiftVehicleStatusReportModel) => {
      //   this.totalshiftmodel.inAndOut = response.inAndOut;
      //   this.totalshiftmodel.totalVehicles = response.totalVehicles;
      //   this.totalshiftmodel.inAndOutPercentage = Math.round(Number(response.inAndOutPercentage)) + "";
      // });
      this.statusServices.getEntryExitManually(fromdateval, this.fromtime, this.totime, Number(entrydata), 15).subscribe((entryexistdata: VehicleEntryExistStatusModel[]) => {
        var vehicleentryunique = [];
        var vehicleentrydistinct = [];
        // for (let i = 0; i < entryexistdata.length; i++) {
        //   if (!vehicleentryunique[entryexistdata[i].vehicleNumber]) {
        //     vehicleentrydistinct.push(entryexistdata[i]);
        //     vehicleentryunique[entryexistdata[i].vehicleNumber] = 1;
        //   }
        // }
        console.log(entryexistdata);
        // console.log(vehicleentrydistinct);
        this.vehicleentryexistmodel = entryexistdata;
      });
      // this.statusServices.getVehicleStatusNotAvailableManually(fromdateval, this.fromtime, this.totime, Number(entrydata), 10).subscribe((notavailbledata: VehicleStatusNotAvailableModel[]) => {
      //   this.vehiclestatusnotavailabelst = notavailbledata;
      // });
    }
    else {
      this.shiftwiselistmodel = []; this.totalshiftmodel = new TotalShiftVehicleStatusReportModel; this.vehicleentryexistmodel = [];
      this.vehiclestatusnotavailabelst = []; this.vehiclestatusreportlst = [];
      this.vehiclestatussparelst = [];
    }

  }
  RightSideData() {
    var entrydata = this.entry == "2" ? "1" : this.entry == "3" ? "0" : this.entry;
    var fromdateval = this.formatDate(this.fromDate);
    if (fromdateval != "NaN-NaN-NaN" && this.shift != "" && this.entry != "") {
      this.statusServices.getVehicleReportManually(fromdateval, this.reportFromTime, this.reportToTime, this.reportInTime, this.reportInToTime, Number(entrydata), Number(this.shift)).subscribe((reportresult: VehicleStatusReportModel[]) => {
        this.vehiclestatusreportlst = reportresult;
        this.reporttotalvehicles = 0; this.reporttotalintransit = 0; this.reporttotalincount = 0; this.reporttotalpercetage = "0";
        var Inroutepercentage = 0;
        this.vehiclestatusreportlst.forEach(item => {
          this.reporttotalvehicles += Number(item.totalVehicles);
          this.reporttotalintransit += Number(item.intransit);
          this.reporttotalincount += Number(item.incount);
          Inroutepercentage = Inroutepercentage + item.inPercentage;
        });
        var percentageval = (this.reporttotalincount / this.reporttotalvehicles) * 100;
        this.reporttotalpercetage = Inroutepercentage != 0 ? this.Roundpercentage(Inroutepercentage / this.vehiclestatusreportlst.length) + "" : "0";
        var yetpercentage = 100 - ((this.reporttotalintransit / this.reporttotalvehicles) * 100);
        this.yettopercentage = this.Roundpercentage(yetpercentage);

        this.statusServices.getUnitnameAndRouteNoReportManually(fromdateval, this.reportbusFromTime, this.reportbusToTime, Number(entrydata), Number(this.shift)).subscribe((routeresult: VehicleReportRouteStatusModel[]) => {
          this.vehiclereportroutestatuslst = routeresult; this.reportroutetotalincount = 0; var routepercentage = 0;
          this.vehiclereportroutestatuslst.forEach(item => {
            this.reportroutetotalincount = this.reportroutetotalincount + Number(item.incount);
            routepercentage = routepercentage + item.inPrecentage;
          });
          this.reporroutetotalpercentage = routepercentage != 0 ? (routepercentage / this.vehiclereportroutestatuslst.length) : 0;
          this.routebusmaingate = this.reporttotalvehicles - this.reporttotalintransit;
        });
      });
      this.statusServices.getUnitnameAndRouteNoReportManually(fromdateval, this.reportbusFromTime2, this.reportbusToTime2, Number(entrydata), Number(this.shift)).subscribe((routeresult2: VehicleReportRouteStatusModel[]) => {
        this.vehiclereportroutestatuslst2 = routeresult2; this.reportroutetotalincount2 = 0;
        this.vehiclereportroutestatuslst2.forEach(item => {
          this.reportroutetotalincount2 += Number(item.incount);
        });
      });
    }
  }
  fromTimeTotimeVal() {
    if (this.shift == "1") {
      this.fromtime = this.entry == "1" ? "05:00" : this.entry == "0" ? "14:00" : this.entry == "2" ? "" : this.entry == "3" ? "05:00" : "";
      this.totime = this.entry == "1" ? "07:00" : this.entry == "0" ? "16:00" : this.entry == "2" ? "" : this.entry == "3" ? "08:00" : "";
    }
    if (this.shift == "2") {
      this.fromtime = this.entry == "1" ? "13:00" : this.entry == "0" ? "22:00" : this.entry == "2" ? "17:00" : this.entry == "3" ? "" : "";
      this.totime = this.entry == "1" ? "16:00" : this.entry == "0" ? "23:59" : this.entry == "2" ? "22:30" : this.entry == "3" ? "" : "";
    }
    if (this.shift == "3") {
      this.fromtime = this.entry == "1" ? "17:00" : this.entry == "0" ? "05:00" : this.entry == "2" ? "" : this.entry == "3" ? "" : "";
      this.totime = this.entry == "1" ? "22:30" : this.entry == "0" ? "08:00" : this.entry == "2" ? "" : this.entry == "3" ? "" : "";
    }
    if (this.shift == "4") {
      this.fromtime = this.entry == "1" ? "07:00" : this.entry == "0" ? "17:00" : this.entry == "2" ? "" : this.entry == "3" ? "" : "";
      this.totime = this.entry == "1" ? "10:30" : this.entry == "0" ? "18:30" : this.entry == "2" ? "" : this.entry == "3" ? "" : "";
    }
  }

  formatDate(date) {
    var d = new Date(date),
      month = '' + (d.getMonth() + 1),
      day = '' + d.getDate(),
      year = d.getFullYear();

    if (month.length < 2)
      month = '0' + month;
    if (day.length < 2)
      day = '0' + day;

    return [day, month, year].join('-');
  }
  Roundpercentage(percentage: number) {
    return parseFloat(String(percentage)).toFixed(2);
  }
  getDayName(dateString: Date) {
    var days = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
    var d = new Date(dateString);
    return days[d.getDay()];

  }
  GotoVehicleentryexiststatus() {
    var fromdateval = this.formatDate(this.fromDate);
    this.router.navigate(['vehicleentryexiststatus-manual'], { queryParams: { fromdate: fromdateval, fromtime: this.fromtime, totime: this.totime, entry: this.entry } });
  }
  GotoVehiclestatusnotavailable() {
    var fromdateval = this.formatDate(this.fromDate);
    this.router.navigate(['vehiclestatusnotavailable'], { queryParams: { fromdate: fromdateval, fromtime: this.fromtime, totime: this.totime, entry: this.entry } });
  }
  GotoSpareVehicleDetails() {
    var fromdateval = this.formatDate(this.fromDate);
    this.router.navigate(['sparevehicledetails'], { queryParams: { fromdate: fromdateval, fromtime: this.fromtime, totime: this.totime, entry: this.entry } });
  }

  GotoVehiclestatusspare() {
    var fromdateval = this.formatDate(this.fromDate);
    this.router.navigate(['vehiclestatusnotavailable'], { queryParams: { fromdate: fromdateval, fromtime: this.fromtime, totime: this.totime, entry: this.entry } });
  }

}
