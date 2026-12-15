import { Component, OnInit } from '@angular/core';
import { ScreenerService } from '../services/screener.services';
import { AuthService } from 'src/app/auth.service';
declare var $: any;
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { GraphAxisModel, MainScreenerModel, MPassALLDetails, MRouteWiseData, MShiftWiseData, MTotPassDetailsMain, MVehicleMainParamaters, MVehicleRequestParamaters, PeersModel, UnitModel, VisitorInOutModel } from '../models/dashboard.model';
import { CanvasJS } from 'src/assets/canvasJs/canvasjs.angular.component';
import { forkJoin } from 'rxjs';
import { ActivatedRoute, Router } from '@angular/router';
import { TreeNode } from 'primeng/api';
@Component({
  selector: 'app-main-scanner',
  templateUrl: './main-scanner.component.html',
  styleUrls: ['./main-scanner.component.css']
})
export class MainScannerComponent implements OnInit {

  index = 0;
    showTabs;
    selectedUnit = new UnitModel(); public filterSupplierList = new Array<UnitModel>();
    autoSelectedUnit = new UnitModel();
    public supplierList = new Array<UnitModel>();
    axisList = new Array<GraphAxisModel>();
    peersList = new Array<PeersModel>();
    mainScreener = new MainScreenerModel();
    public visitorColumchart: any = {}; Period = 1; Status = 1;
    fromDate: Date; toDate: Date; todayDate = "";
    tableData: TreeNode[] = []; cols: any[] = []; year = 0; yearsrange: any[] = []; yearSelval = "0";
    visitorlist = new Array<VisitorInOutModel>(); visitorVal = ""; Quterval: any = {};
    yearcounter = []; passVal = ""; VehicleVal = "";
    passDetailsMenu = new MTotPassDetailsMain();
    AShiftData = new MShiftWiseData(); BShiftData = new MShiftWiseData(); CShiftData = new MShiftWiseData();
    passALLDetails = new MPassALLDetails(); graphType = "1"; quterType = "1";
  
    //Vehicle Time
    AFromInTime = "05:00"; AToInTime = "11:00"; AFromOutTime = "14:00"; AToOutTime = "16:00"; AOnTime = "05:41";
    BFromInTime = "13:00"; BToInTime = "15:00"; BFromOutTime = "16:00"; BToOutTime = "18:00"; BOnTime = "13:41";
    CFromInTime = "18:00"; CToInTime = "19:00"; CFromOutTime = "22:30"; CToOutTime = "23:59"; COnTime = "18:41";
    routeList = new Array<MRouteWiseData>();
    constructor(private router: Router, private route: ActivatedRoute, private screenerService: ScreenerService, private authService: AuthService, private modalService: NgbModal) {

      this.todayDate = this.formatDate(new Date(), true);
      this.year = new Date().getFullYear();
      var oldyear = this.year - 5;
      for (let i = 0; i <= 5; i++) {
        this.yearcounter.push(oldyear + i);
      }
      this.populateYearRange(this.year - 5, 5);
    }
  
  
    ngOnInit() {
      this.showTabs = {
        one: true,
        two: true,
        three: true,
        four: true,
        five: true
      };
      //this.GetUnitList();
      this.GetUnitChange();
      this.screenerService.GetUnitList().subscribe((response: any) => {
        if (response) {
          console.log(response);
          this.supplierList = response.MainScreenerList;
        }
      });
  
  
  
    }
  
    populateYearRange(startYear, range) {
      this.yearsrange = [];
      for (let i = 0; i < range; i++) {
        let year1 = startYear + i;
        let year2 = (year1 + 1) % 100;
        this.yearsrange.push(`${year1}-${year2}`)
      }
      this.yearsrange = [].concat(this.yearsrange).reverse();
      //this.yearSelval = this.yearsrange[0];
    }
  
    GetVisitorList(val: number) {
      this.visitorlist = [];
      this.visitorVal = val == 1 ? "In" : val == 2 ? "Out" : val == 3 ? "Not Show" : "In But Not Exit";
      let vistorSer = val == 1 ? this.screenerService.GetInVisitorList(this.selectedUnit.UnitID) : val == 2 ? this.screenerService.GetOutVisitorList(this.selectedUnit.UnitID) : val == 3 ? this.screenerService.GetNotShowVisitorList(this.selectedUnit.UnitID) : this.screenerService.GetInButNotOutVisitorsList(this.selectedUnit.UnitID);
      vistorSer.subscribe((response: any) => {
        if (response) {
          this.visitorlist = response.VisitorDetails;
        }
      });
    }
  
    GetShiftWiseList(val: number, time: string) {
      this.visitorlist = [];this.routeList = [];
    this.VehicleVal = val == 1 ? "A" : val == 2 ? "B" : "C";
    let fromTime = val == 1 ? this.AFromInTime : val == 2 ? this.BFromInTime : this.CFromInTime;
    let toTime = val == 1 ? this.AToInTime : val == 2 ? this.BToInTime : this.CToInTime;
    if (time == "Out") {
      fromTime = val == 1 ? this.AFromOutTime : val == 2 ? this.BFromOutTime : this.CFromOutTime;
      toTime = val == 1 ? this.AToOutTime : val == 2 ? this.BToOutTime : this.CToOutTime;
    } else if (time == "BeforeIn") {

      fromTime = val == 1 ? "05:00" : val == 2 ? "13:00" : "18:00";
      toTime = val == 1 ? "05:41" : val == 2 ? "13:41" : "18:41";
    }
    var idReader = (time == "In" || time == "BeforeIn") ? 1 : 2;
    this.screenerService.GetShiftRouteOverAllMainDetails(idReader, this.formatDate(new Date(), true), fromTime, toTime).subscribe((response: any) => {
      if (response) {

        this.routeList = response.routeDetails;
        console.log(this.routeList);
      }
    });
  }

  
    GetPassDetials(val: number) {
      this.passALLDetails = new MPassALLDetails();
      let getPassDetials;
      if (val == 1) {
        this.passVal = "Worker";
        getPassDetials = this.screenerService.GetWorkerPassDetails(this.selectedUnit.UnitID);
      } else if (val === 2) {
        this.passVal = "Supervisor";
        getPassDetials = this.screenerService.GetSupervisiorPassDetails(this.selectedUnit.UnitID);
      } else if (val === 3) {
        this.passVal = "Driver";
        getPassDetials = this.screenerService.GetDriverPassDetails(this.selectedUnit.UnitID);
      } else if (val === 4) {
        this.passVal = "Vehicle";
        getPassDetials = this.screenerService.GetVehiclePassDetails(this.selectedUnit.UnitID);
      }
      getPassDetials.subscribe((response: any) => {
        if (response) {
          console.log(response);
          this.passALLDetails = response;
        }
      });
    }
    
    tabChange(val: number) {
      this.index = val;
    }
  
    // filterSupplier(event: any) {
    //   let filtered: UnitModel[] = [];
    //   let query = event.query;
    //   for (let i = 0; i < this.supplierList.length; i++) {
    //     let supp = this.supplierList[i];
    //     if (supp.UnitName.toLowerCase().indexOf(query.toLowerCase()) == 0) {
    //       filtered.push(supp);
    //     }
    //   }
    //   this.filterSupplierList = filtered;
    //   this.cambiar();
    // }
    // cambiar() {
    //   let mostrar: any[] = [];
    //   for (let i = 0; i < this.filterSupplierList.length; i++) {
    //     mostrar[i] = this.filterSupplierList[i]
    //   }
    //   return mostrar;
    // }
    // supplierChange(event: any) {
    //   this.selectedUnit.UnitID = event.UnitID;
    //   this.selectedUnit.UnitName = event.UnitName;
    //   this.GetUnitChange();
  
    // }
    
  
  
    GetUnitChange() {
      let GetUnitMainScreenerList = this.screenerService.GetUnitMainScreenerList(this.selectedUnit.UnitID);
      let GetPeersList = this.screenerService.GetPeersList(this.selectedUnit.UnitID);
      let GetUnitPassMainDetails = this.screenerService.GetUnitPassMainDetails(this.selectedUnit.UnitID);
      let GetShiftWiseMainDetails = this.screenerService.GetShiftWiseOverAllMainDetails(this.SetVehicleMainParameter());
      this.Quterval = [];
      forkJoin([GetUnitMainScreenerList, GetPeersList, GetUnitPassMainDetails, GetShiftWiseMainDetails]).subscribe((response: any) => {
        if (response) {
          console.log(response);
          this.mainScreener = response[0];
          if (response[1]) {
            this.peersList = response[1].PeersList;
          }
          if (response[2]) {
            this.passDetailsMenu = response[2];
          }
          if (response[3]) {
            let shiftData = response[3].MainShiftWisedt;
            this.AShiftData = shiftData.find(s => s.Shift.toLowerCase() === "a");
            this.BShiftData = shiftData.find(s => s.Shift.toLowerCase() === "b");
            this.CShiftData = shiftData.find(s => s.Shift.toLowerCase() === "c");
          }
        }
      });
    }
  
  
  
    formatDate(date, newDate = false) {
      var d = new Date(date),
        month = '' + (d.getMonth() + 1),
        day = '' + d.getDate(),
        year = d.getFullYear();
  
      if (month.length < 2)
        month = '0' + month;
      if (day.length < 2)
        day = '0' + day;
  
      return newDate ? [day, month, year].join('-') : [year, month, day].join('-');
    }
  
  
  
    
    SetVehicleMainParameter() {
  
      let model = new MVehicleMainParamaters();
      model.UnitID = this.selectedUnit.UnitID;
      model.TFromDate = this.formatDate(new Date(), true);
      model.AINFromTime = this.AFromInTime;
      model.AINToTime = this.AToInTime;
      model.AOutFromTime = this.AFromOutTime;
      model.AOutTotime = this.AToOutTime;
      model.AOnTime = this.AOnTime;
  
      model.BINFromTime = this.BFromInTime;
      model.BINToTime = this.BToInTime;
      model.BOutFromTime = this.BFromOutTime;
      model.BOutTotime = this.BToOutTime;
      model.BOnTime = this.BOnTime;
  
      model.CINFromTime = this.CFromInTime;
      model.CINToTime = this.CToInTime;
      model.COutFromTime = this.CFromOutTime;
      model.COutTotime = this.CToOutTime;
      model.COnTime = this.COnTime;
      return model;
  
    }
  
  
    GotoAnotherTab(model: PeersModel) {
      localStorage.setItem("unitId",model.UnitID+"");
      this.router.navigate(["screener"]);
    }
    GoBack() {
      this.authService.GoBacktoIMS(true);
      this.router.navigate(["welcome"]);
    }
  }