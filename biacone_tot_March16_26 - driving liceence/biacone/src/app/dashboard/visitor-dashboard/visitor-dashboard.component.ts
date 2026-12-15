import { Component, ElementRef, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { AuthService } from 'src/app/auth.service';
import { CanvasJS } from 'src/assets/canvasJs/canvasjs.angular.component';
import { TotalVisitorsModel, UnitVisitorsModel, VisitDetailsListModel, VisitorTypeVisitors } from '../models/dashboard.model';
import { DashboardService } from '../services/dashboard.services';
declare var $: any;
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
@Component({
  selector: 'app-visitor-dashboard',
  templateUrl: './visitor-dashboard.component.html',
  styleUrls: ['./visitor-dashboard.component.css']
})
export class VisitorDashboardComponent implements OnInit, OnDestroy {
  polling: any;
  public visitorColumchart: any = {};
  public visitorPiechart: any = {};
  public unitwiseColumchart: any = {};
  public unitwisePiechart: any = {};
  fromDate: Date;
  toDate: Date;
  totalVisitors = new TotalVisitorsModel();
  unitVisitors: Array<UnitVisitorsModel> = [];
  visitorTypeVisitors: Array<VisitorTypeVisitors> = [];
  visitorList: Array<VisitDetailsListModel> = [];
  isButtonVisible = false;
  typeName: string;
  @ViewChild('visitormodel', { static: false }) visitormodel: ElementRef;
  closeResult: string;
  visitorsChartDrilldownHandler = (e: any) => {
    const fromDate = this.formatDate(this.fromDate);
    const toDate = this.formatDate(this.toDate);
    this.dashboardService.GetUnitVisitorDBDetails(fromDate, toDate, Number(e.dataPoint.unitId)).subscribe((response: any) => {
      if (response) {
        this.UnitWiseColumnChart(response.VisitorTypeVisitors, e.dataPoint.label);
        this.isButtonVisible = true;
      }
    });
    //this.chart.options.title = { text: e.dataPoint.name }

  }


  constructor(private dashboardService: DashboardService, private authService: AuthService, private modalService: NgbModal,) {
    this.fromDate = new Date(); this.toDate = new Date();

  }

  ngOnInit() {
    this.GetVisitorDBDetails();
    // this.polling = setInterval(() => {
    //   $("#iframe1").attr("src", "https://app.powerbi.com/view?r=eyJrIjoiMjA5NTNiNzMtMGFlMC00NWUxLTg2MjQtNGJiYzg1NTVhMmNhIiwidCI6IjY4ZjEzYjIxLWEyMTMtNDM3Yi04YzI3LThkMzMzNTBhZTdjMyJ9");
    // }, 15 * 60 * 1000);


  }
  ngOnDestroy(): void {
    // Do not forget to unsubscribe the event
    // clearInterval(this.polling);
  }
  GetVisitorDBDetails() {
    const fromDate = this.formatDate(this.fromDate);
    const toDate = this.formatDate(this.toDate);
    this.dashboardService.GetVisitorDBDetails(fromDate, toDate).subscribe((response: any) => {
      if (response) {
        this.totalVisitors = response.TotalVisitors;
        this.unitVisitors = response.UnitTotalVisitors;
        console.log(response.UnitTotalVisitors);
        this.visitorTypeVisitors = response.VisitorTypeVisitors;
        this.VisitorTypeChart();
        this.UnitWiseChart();
      }
    });
  }
  RefereshVisitorDBDetails() {
    this.fromDate = new Date(); this.toDate = new Date();
    this.GetVisitorDBDetails();
  }
  VisitorTypeChart() {
    var dataPoint = [];
    this.visitorColumchart = {};
    this.visitorPiechart = {};
    if (this.visitorTypeVisitors.length > 0) {
      this.visitorTypeVisitors.forEach(item => {
        dataPoint.push({ label: item.TypeName, y: item.Total, TypeId: item.TypeID, TypeNmae: item.TypeName, type: 'Visitor' })
      });
      this.visitorColumchart = new CanvasJS.Chart("visitorColumchart", {
        title: {
          text: ""
        },
        data: [{        
          type: "column",
          dataPoints: [
          { x: 10, y: 171 },
          { x: 20, y: 155},
          { x: 30, y: 150 },
          { x: 40, y: 165 },
          { x: 50, y: 195 },
          { x: 60, y: 168 },
          { x: 70, y: 128 },
          { x: 80, y: 134 },
          { x: 90, y: 114}
          ]
        },
        {        
          type: "line",
          dataPoints: [
          { x: 10, y: 71 },
          { x: 20, y: 55},
          { x: 30, y: 50 },
          { x: 40, y: 65 },
          { x: 50, y: 95 },
          { x: 60, y: 68 },
          { x: 70, y: 28 },
          { x: 80, y: 34 },
          { x: 90, y: 14}
          ]
        }]
      });
      this.visitorColumchart.render();
      this.visitorPiechart = new CanvasJS.Chart("visitorPiechart", {
        title: {
          text: ""
        },
        data: [{
          type: "pie",
          dataPoints: dataPoint,
          startAngle: -90,
          indexLabel: "{label}: {y}",
          yValueFormatString: "#,###.##'%'",
          click: this.VisitorShowModelList,
        }]
      });
      this.visitorPiechart.render();
    }
  }
  UnitWiseChart() {
    var dataPoint = [];
    this.unitwiseColumchart = {};
    this.unitwisePiechart = {};
    if (this.unitVisitors.length > 0) {
      this.unitVisitors.forEach(item => {
        dataPoint.push({ label: item.UnitName, y: item.Total, unitId: item.UnitID, type: 'Unit' })
      });
      this.unitwiseColumchart = new CanvasJS.Chart("unitwiseColumchart", {
        title: {
          text: ""
        },
        data: [{
          type: "column",
          dataPoints: dataPoint,
          click: this.VisitorShowModelList,
        }]
      });
      this.unitwiseColumchart.render();
      this.unitwisePiechart = new CanvasJS.Chart("unitwisePiechart", {
        title: {
          text: ""
        },
        data: [{
          type: "pie",
          dataPoints: dataPoint,
          startAngle: -90,
          click: this.visitorsChartDrilldownHandler,
          indexLabel: "{label}: {y}",
          yValueFormatString: "#,###.##'%'",

        }]
      });
      this.unitwisePiechart.render();
    }
  }

  UnitWiseColumnChart(unitwiseVisitor: any, unitName: string) {
    var dataPoint = [];
    this.unitwisePiechart = {};
    if (unitwiseVisitor.length > 0) {
      unitwiseVisitor.forEach(item => {
        dataPoint.push({ label: item.TypeName, y: item.Total })
      });
      this.unitwisePiechart = new CanvasJS.Chart("unitwisePiechart", {
        title: {
          text: unitName
        },
        data: [{
          type: "column",
          dataPoints: dataPoint
        }]
      });
      this.unitwisePiechart.render();
    }
  }

  handleClick(event: Event) {
    this.UnitWiseChart();
    this.isButtonVisible = false;
  }

  VisitorShowModelList = (e: any) => {
    const fromDate = this.formatDate(this.fromDate);
    const toDate = this.formatDate(this.toDate);
    
    this.visitorList = [];
    if (e.dataPoint.type == 'Visitor') {
      this.typeName = e.dataPoint.TypeNmae;
      this.dashboardService.GetVisitorDetailsbyVisitorType(fromDate, toDate, Number(e.dataPoint.TypeId)).subscribe((response: any) => {
        if (response) {
          this.visitorList = response.VisitorDt;
          this.VisitorModelShow();
        }
      });
    } else {
      this.typeName = e.dataPoint.label;
      this.dashboardService.GetVisitorDetailsbyUnit(fromDate, toDate, Number(e.dataPoint.unitId)).subscribe((response: any) => {
        if (response) {
          this.visitorList = response.VisitorDt;
          this.VisitorModelShow();
        }
      });
    }


  }
  VisitorModelShow() {
    this.modalService.open(this.visitormodel, { windowClass: "my-class" }).result.then((result) => {
      this.closeResult = `Closed with: ${result}`;

    }, (reason) => {
      this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    });
  }

  private getDismissReason(reason: any): string {
    if (reason === ModalDismissReasons.ESC) {
      return 'by pressing ESC';
    } else if (reason === ModalDismissReasons.BACKDROP_CLICK) {
      return 'by clicking on a backdrop';
    } else {
      return `with: ${reason}`;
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

    return [year, month, day].join('-');
  }
  wait(ms) {
    var start = new Date().getTime();
    var end = start;
    while (end < start + ms) {
      end = new Date().getTime();
    }
  }

}
