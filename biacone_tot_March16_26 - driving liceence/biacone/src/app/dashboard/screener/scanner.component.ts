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
  selector: 'app-scanner',
  templateUrl: './scanner.component.html',
  styleUrls: ['./scanner.component.css']
})
export class ScannerComponent implements OnInit {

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
    $(window).scroll(function () {
      var scrollPos = $(window).scrollTop(),
        navH = $('.sub-nav').height() + 150;
      $('.sections').each(function (i) {
        var offT = $(this).offset().top;
        if ((offT - scrollPos - navH) <= 0) {
          $('.tabclass').removeClass('active')
          $('.sub-nav a').eq(i).addClass('active')
        }
      })
    });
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
    if (localStorage.getItem("unitId")) {
      this.selectedUnit.UnitID = Number(localStorage.getItem("unitId"));

    } else {
      this.router.navigate(["main-scanner"]);
    }
    this.GetUnitChange();
    window.scrollTo(0, 0);
    // this.screenerService.GetUnitList().subscribe((response: any) => {
    //   if (response) {
    //     //console.log(response);
    //     this.supplierList = response.MainScreenerList;
    //     this.selectedUnit = this.supplierList.find(s => s.UnitID == this.selectedUnit.UnitID);
      

    //   }
    // });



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
    this.screenerService.GetShiftRouteMainDetails(this.selectedUnit.UnitID, idReader, this.formatDate(new Date(), true), fromTime, toTime).subscribe((response: any) => {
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
  GetUnitList() {
    let GetUnitList = this.screenerService.GetUnitList();
    let GetMainScreenerList = this.screenerService.GetMainScreenerList();
    let GetGraph = this.screenerService.GetGraph(Number(this.Period), Number(this.Status));
    forkJoin([GetUnitList, GetMainScreenerList, GetGraph]).subscribe((response: any) => {

      if (response) {
        this.supplierList = response[0].MainScreenerList;

        this.mainScreener = response[1];
        if (response[2]) {
          this.axisList = response[2].maindata;
          this.axisList.forEach(element => {
            element.Type = element.Type.toLowerCase();
          });
          this.VisitorTypeChart();
        }
      }
    });
  }
  tabChange(val: number) {
    this.index = val;
  }

  filterSupplier(event: any) {
    let filtered: UnitModel[] = [];
    let query = event.query;
    for (let i = 0; i < this.supplierList.length; i++) {
      let supp = this.supplierList[i];
      if (supp.UnitName.toLowerCase().indexOf(query.toLowerCase()) == 0) {
        filtered.push(supp);
      }
    }
    this.filterSupplierList = filtered;
    this.cambiar();
  }
  cambiar() {
    let mostrar: any[] = [];
    for (let i = 0; i < this.filterSupplierList.length; i++) {
      mostrar[i] = this.filterSupplierList[i]
    }
    return mostrar;
  }
  supplierChange(event: any) {
    this.selectedUnit.UnitID = event.UnitID;
    this.selectedUnit.UnitName = event.UnitName;
    this.GetUnitChange();

  }
  graphTypeChange() {
    let GetGraphUnit;
    this.Status = 1;
    if (this.graphType == "1") {
      GetGraphUnit = this.screenerService.GetGraphUnit(this.selectedUnit.UnitID, Number(this.Period), Number(this.Status));
    } else if (this.graphType == "2") {
      let INFromTime = this.Status == 1 ? this.AFromInTime : this.Status == 2 ? this.BFromInTime : this.CFromInTime;
      let INToTime = this.Status == 1 ? this.AToInTime : this.Status == 2 ? this.BToInTime : this.CToInTime;
      let OutFromTime = this.Status == 1 ? this.AFromOutTime : this.Status == 2 ? this.BFromOutTime : this.CFromOutTime;
      let OutTotime = this.Status == 1 ? this.AToOutTime : this.Status == 2 ? this.BToOutTime : this.CToOutTime;
      GetGraphUnit = this.screenerService.GetVehicleGraphUnit(this.selectedUnit.UnitID, this.Period, INFromTime, INToTime, OutFromTime, OutTotime);
    }
    else if (this.graphType == "3") {
      GetGraphUnit = this.screenerService.GetPassGraphUnit(this.selectedUnit.UnitID, Number(this.Period), Number(this.Status));
    }
    GetGraphUnit.subscribe((response: any) => {
      if (response) {
        this.axisList = response.maindata;
        this.VisitorTypeChart();
      }

    });
  }



  GetUnitChange() {
    let GetUnitMainScreenerList = this.screenerService.GetUnitMainScreenerList(this.selectedUnit.UnitID);
    let GetGraphUnit = this.screenerService.GetGraphUnit(this.selectedUnit.UnitID, Number(this.Period), Number(this.Status));
    if (this.graphType == "2") {
      let INFromTime = this.Status == 1 ? this.AFromInTime : this.Status == 2 ? this.BFromInTime : this.CFromInTime;
      let INToTime = this.Status == 1 ? this.AToInTime : this.Status == 2 ? this.BToInTime : this.CToInTime;
      let OutFromTime = this.Status == 1 ? this.AFromOutTime : this.Status == 2 ? this.BFromOutTime : this.CFromOutTime;
      let OutTotime = this.Status == 1 ? this.AToOutTime : this.Status == 2 ? this.BToOutTime : this.CToOutTime;
      GetGraphUnit = this.screenerService.GetVehicleGraphUnit(this.selectedUnit.UnitID, this.Period, INFromTime, INToTime, OutFromTime, OutTotime);
    } else if (this.graphType == "3") {
      GetGraphUnit = this.screenerService.GetPassGraphUnit(this.selectedUnit.UnitID, Number(this.Period), Number(this.Status));
    }

    let GetPeersList = this.screenerService.GetPeersList(this.selectedUnit.UnitID);
    let GetUnitPassMainDetails = this.screenerService.GetUnitPassMainDetails(this.selectedUnit.UnitID);
    let GetShiftWiseMainDetails = this.screenerService.GetShiftWiseMainDetails(this.SetVehicleMainParameter());
    let GetQuaterellyResult = this.SetVehicleQuterSub();
    this.Quterval = [];
    forkJoin([GetUnitMainScreenerList, GetGraphUnit, GetPeersList, GetQuaterellyResult, GetUnitPassMainDetails, GetShiftWiseMainDetails]).subscribe((response: any) => {
      if (response) {
        console.log(response);
        this.mainScreener = response[0];
        if (response[1]) {
          this.axisList = response[1].maindata;
          this.axisList.forEach(element => {
            element.Type = element.Type.toLowerCase();
          });
          this.VisitorTypeChart();
        }
        if (response[2]) {
          this.peersList = response[2].PeersList;
        }
        if (response[3]) {
          this.Quterval = this.quterType == "1" ? response[3] : response[3].rotlist;
          this.GetQuterResult();
        }
        if (response[4]) {
          this.passDetailsMenu = response[4];
        }
        if (response[5]) {
          let shiftData = response[5].MainShiftWisedt;
          this.AShiftData = shiftData.find(s => s.Shift.toLowerCase() === "a");
          this.BShiftData = shiftData.find(s => s.Shift.toLowerCase() === "b");
          this.CShiftData = shiftData.find(s => s.Shift.toLowerCase() === "c");
        }
      }
    });
  }
  GetQuterResult() {
    this.tableData = []; this.cols = [];
    if (this.quterType == "1") {

      let colval = this.Quterval.data;
      if (colval.name != null) {
        this.cols.push({ field: 'name', header: 'Name' });
      }
      if (colval.Q1 != null) {
        this.cols.push({ field: 'Q1', header: colval.Q1Display });
      } if (colval.Q2 != null) {
        this.cols.push({ field: 'Q2', header: colval.Q2Display });
      } if (colval.Q3 != null) {
        this.cols.push({ field: 'Q3', header: colval.Q3Display });
      } if (colval.Q4 != null) {
        this.cols.push({ field: 'Q4', header: colval.Q4Display });
      }
      if (this.yearSelval == "0") {
        if (colval.Q5 != null) {
          this.cols.push({ field: 'Q5', header: colval.Q5Display });
        } if (colval.Q6 != null) {
          this.cols.push({ field: 'Q6', header: colval.Q6Display });
        } if (colval.Q7 != null) {
          this.cols.push({ field: 'Q7', header: colval.Q7Display });
        } if (colval.Q8 != null) {
          this.cols.push({ field: 'Q8', header: colval.Q8Display });
        } if (colval.Q9 != null) {
          this.cols.push({ field: 'Q9', header: colval.Q9Display });
        } if (colval.Q10 != null) {
          this.cols.push({ field: 'Q10', header: colval.Q10Display });
        } if (colval.Q11 != null) {
          this.cols.push({ field: 'Q11', header: colval.Q11Display });
        } if (colval.Q12 != null) {
          this.cols.push({ field: 'Q12', header: colval.Q12Display });
        }
      }
      let childVal = [];
      this.Quterval.data.children.forEach(element => {
        childVal.push({ data: element });

      });
      this.tableData = [{
        data: this.Quterval.data,
        children: childVal
      }];
    } else {
      let colFlag = true;
      this.Quterval.forEach(element => {
        if (element.data.name) {
          if (colFlag) {
            let colval = element.data;
            if (colval.name != null) {
              this.cols.push({ field: 'name', header: 'Name' });
            }
            if (colval.Q1 != null) {
              this.cols.push({ field: 'Q1', header: colval.Q1Display });
            } if (colval.Q2 != null) {
              this.cols.push({ field: 'Q2', header: colval.Q2Display });
            } if (colval.Q3 != null) {
              this.cols.push({ field: 'Q3', header: colval.Q3Display });
            } if (colval.Q4 != null) {
              this.cols.push({ field: 'Q4', header: colval.Q4Display });
            }
            if (this.yearSelval == "0") {
              if (colval.Q5 != null) {
                this.cols.push({ field: 'Q5', header: colval.Q5Display });
              } if (colval.Q6 != null) {
                this.cols.push({ field: 'Q6', header: colval.Q6Display });
              } if (colval.Q7 != null) {
                this.cols.push({ field: 'Q7', header: colval.Q7Display });
              } if (colval.Q8 != null) {
                this.cols.push({ field: 'Q8', header: colval.Q8Display });
              } if (colval.Q9 != null) {
                this.cols.push({ field: 'Q9', header: colval.Q9Display });
              } if (colval.Q10 != null) {
                this.cols.push({ field: 'Q10', header: colval.Q10Display });
              } if (colval.Q11 != null) {
                this.cols.push({ field: 'Q11', header: colval.Q11Display });
              } if (colval.Q12 != null) {
                this.cols.push({ field: 'Q12', header: colval.Q12Display });
              }
            }

          } colFlag = false;
          let childVal = [];
          element.data.children.forEach(element => {
            childVal.push({ data: element });

          });
          this.tableData.push({ data: element.data, children: childVal });
        }
      });

    }
  }
  SetVehicleQuterSub() {
    let selFromDate = "", selToDate = "";
    let model = new MVehicleRequestParamaters();
    if (this.yearSelval == "0") {
      selFromDate = (new Date().getFullYear() - 3) + '-04' + '-01';
      selToDate = new Date().getFullYear() + '-03' + '-31';
      model.TFromDate = "01-" + "04-" + (new Date().getFullYear() - 3);
      model.TToDate = "31-" + "03-" + new Date().getFullYear();
    } else {
      let yearSelvalsplit = this.yearSelval.split('-');
      selFromDate = yearSelvalsplit[0] + '-04' + '-01';
      selToDate = '20' + yearSelvalsplit[1] + '-03' + '-31';
      model.TFromDate = "01-" + "04-" + yearSelvalsplit[0];
      model.TToDate = "31-" + "03-" + '20' + yearSelvalsplit[1];
    }
    let quterChangeSub;
    if (this.quterType == "1") {
      quterChangeSub = this.screenerService.GetQuaterellyResultPeriod(selFromDate, selToDate, this.selectedUnit.UnitID);
    } else if (this.quterType == "2") {

      model.UnitID = this.selectedUnit.UnitID;
      model.FromDate = selFromDate;
      model.Todate = selToDate;
      model.AINFromTime = this.AFromInTime;
      model.AINToTime = this.AToInTime;
      model.AOutFromTime = this.AFromOutTime;
      model.AOutTotime = this.AToOutTime;

      model.BINFromTime = this.BFromInTime;
      model.BINToTime = this.BToInTime;
      model.BOutFromTime = this.BFromOutTime;
      model.BOutTotime = this.BToOutTime;

      model.CINFromTime = this.CFromInTime;
      model.CINToTime = this.CToInTime;
      model.COutFromTime = this.CFromOutTime;
      model.COutTotime = this.CToOutTime;
      quterChangeSub = this.screenerService.GetVehicleQuterellyResultPeriodList(model);
      console.log(model);
    }
    else if (this.quterType == "3") {
      quterChangeSub = this.screenerService.GetPassQuterellyResultPeriodList(selFromDate, selToDate, this.selectedUnit.UnitID, 1);
    }
    return quterChangeSub;
  }
  GetQuterChange() {
    let quterChangeSub = this.SetVehicleQuterSub();
    quterChangeSub.subscribe((response: any) => {
      if (response) {
        this.Quterval = this.quterType == "1" ? response : response.rotlist;
        this.GetQuterResult();
      }
    });
  }


  VisitorTypeChart() {
    var statusText = this.Status == 1 ? 'REGISTERED' : this.Status == 2 ? "IN" : this.Status == 3 ? "NO SHOW" : "IN BUT NOT EXIT";
    var lineText = this.Status == 1 ? 'IN' : this.Status == 2 ? "OUT" : "PENDING";
    if (this.graphType == "3" || this.graphType == "2") {
      statusText = "IN"; lineText = "OUT";
    }
    var dataPoint = [];
    var dataPointline = [];
    this.visitorColumchart = {};
    if (this.axisList.length > 0) {

      this.axisList[0].data.forEach(item => {
        dataPoint.push({ label: item.x, y: item.y })
      });
      if (this.Status == 1 || this.Status == 2) {
        if (this.axisList.length > 1) {
          this.axisList[1].data.forEach(item => {
            dataPointline.push({ label: item.x, y: item.y })
          });
        }
      }
      this.visitorColumchart = new CanvasJS.Chart("visitorColumchart", {
        title: {
          text: ""
        },
        width: window.innerWidth - 140,
        data: [{
          type: "column",
          dataPoints: dataPoint,
          color: "#BDD4FB",
          toolTipContent: "{label}" + "<br>" + statusText + ": {y}",
        },
        {
          type: "line",
          lineColor: "#746EC4",
          dataPoints: dataPointline,
          toolTipContent: "{label}" + "<br>" + lineText + ": {y}",
        },
        ]
      });
      $('#visitorColumchart').attr('style', "height: " + 250 + "px; width: 100%;");
      this.visitorColumchart.render();
    }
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



  GetGraphByDates() {
    const fromDate = this.formatDate(this.fromDate);
    const toDate = this.formatDate(this.toDate);
    var frvDate = fromDate != "NaN-NaN-NaN" ? fromDate : null;
    var tovDate = toDate != "NaN-NaN-NaN" ? toDate : null;
    if (frvDate != null && tovDate != null) {
      let GetGraphByDatesSub;
      // if(this.selectedUnit.UnitID==0){

      // }
      // var GetGraphByDatesSub = this.selectedUnit.UnitID == 0 ? this.screenerService.GetGraphByDates(frvDate, tovDate, Number(this.Status)) : this.screenerService.GetGraphUnitByDates(frvDate, tovDate, this.selectedUnit.UnitID, Number(this.Status));
      if (this.graphType == "1") {
        GetGraphByDatesSub = this.screenerService.GetGraphUnitByDates(frvDate, tovDate, this.selectedUnit.UnitID, Number(this.Status))
      } else if (this.graphType == "2") {
        let INFromTime = this.Status == 1 ? this.AFromInTime : this.Status == 2 ? this.BFromInTime : this.CFromInTime;
        let INToTime = this.Status == 1 ? this.AToInTime : this.Status == 2 ? this.BToInTime : this.CToInTime;
        let OutFromTime = this.Status == 1 ? this.AFromOutTime : this.Status == 2 ? this.BFromOutTime : this.CFromOutTime;
        let OutTotime = this.Status == 1 ? this.AToOutTime : this.Status == 2 ? this.BToOutTime : this.CToOutTime;
        GetGraphByDatesSub = this.screenerService.GetVehicleGraphUnitByDates(this.selectedUnit.UnitID, frvDate, tovDate, INFromTime, INToTime, OutFromTime, OutTotime);
      } else if (this.graphType == "3") {
        GetGraphByDatesSub = this.screenerService.GetPassGraphUnitByDates(this.selectedUnit.UnitID, this.Status, frvDate, tovDate)
      }

      GetGraphByDatesSub.subscribe((response: any) => {
        if (response) {
          this.axisList = response.maindata;
          this.VisitorTypeChart();
        }

      });
    }
  }

  StatusChange(val: number) {
    this.Status = val;
    this.StatusandPeriodChange();
  }
  PeriodChange(val: number) {
    this.Period = val;
    this.StatusandPeriodChange();
  }

  StatusandPeriodChange() {
    //let GetGraphByDatesSub = this.selectedUnit.UnitID == 0 ? this.screenerService.GetGraph(Number(this.Period), Number(this.Status)) : this.screenerService.GetGraphUnit(this.selectedUnit.UnitID, Number(this.Period), Number(this.Status));
    let GetGraphByDatesSub;
    if (this.graphType == "1") {
      GetGraphByDatesSub = this.screenerService.GetGraphUnit(this.selectedUnit.UnitID, Number(this.Period), Number(this.Status));
    } else if (this.graphType == "2") {
      let INFromTime = this.Status == 1 ? this.AFromInTime : this.Status == 2 ? this.BFromInTime : this.CFromInTime;
      let INToTime = this.Status == 1 ? this.AToInTime : this.Status == 2 ? this.BToInTime : this.CToInTime;
      let OutFromTime = this.Status == 1 ? this.AFromOutTime : this.Status == 2 ? this.BFromOutTime : this.CFromOutTime;
      let OutTotime = this.Status == 1 ? this.AToOutTime : this.Status == 2 ? this.BToOutTime : this.CToOutTime;
      GetGraphByDatesSub = this.screenerService.GetVehicleGraphUnit(this.selectedUnit.UnitID, this.Period, INFromTime, INToTime, OutFromTime, OutTotime);
    } else if (this.graphType == "3") {
      GetGraphByDatesSub = this.screenerService.GetPassGraphUnit(this.selectedUnit.UnitID, this.Period, this.Status)
    }
    GetGraphByDatesSub.subscribe((response: any) => {
      if (response) {
        this.axisList = response.maindata;
        this.VisitorTypeChart();
      }
    });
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
    this.index = 0;
    this.selectedUnit = this.supplierList.find(s => s.UnitID == model.UnitID);
    this.autoSelectedUnit.UnitID = model.UnitID;
    this.autoSelectedUnit.UnitName = model.UnitName;
    this.GetUnitChange();
  }
  GoBack() {
    this.router.navigate(["main-scanner"]);
  }
}


