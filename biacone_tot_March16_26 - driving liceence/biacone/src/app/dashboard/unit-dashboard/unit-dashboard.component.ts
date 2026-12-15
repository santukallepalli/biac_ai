import { Component, OnDestroy, OnInit } from '@angular/core';
import { AuthService } from 'src/app/auth.service';
import { CanvasJS } from 'src/assets/canvasJs/canvasjs.angular.component';
import { TotalVisitorsModel, UnitVisitorsModel, VisitorsDateModel, VisitorTypeVisitors } from '../models/dashboard.model';
import { DashboardService } from '../services/dashboard.services';
declare var $: any;

@Component({
  selector: 'app-unit-dashboard',
  templateUrl: './unit-dashboard.component.html',
  styleUrls: ['./unit-dashboard.component.css']
})
export class UnitDashboardComponent implements OnInit, OnDestroy {
  polling: any;
  public visitorColumchart: any = {};
  public visitorPiechart: any = {};
  public unitwiseColumchart: any = {};
  public unitwisePiechart: any = {};
  fromDate: Date;
  toDate: Date;
  totalVisitors = new TotalVisitorsModel();
  unitVisitors: Array<UnitVisitorsModel> = [];
  visitorTypeVisitors: Array<VisitorTypeVisitors> = []; unitId = '';
  visitorsDate: Array<VisitorsDateModel> = [];
  
  constructor(private dashboardService: DashboardService, private authService: AuthService) {
    var date = new Date();
    var firstDay = new Date(date.getFullYear(), date.getMonth(), 1);
    this.fromDate = firstDay; this.toDate = new Date();
    this.unitId = this.authService.getUser().unitId;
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
    this.dashboardService.GetUnitVisitorDBDetails(fromDate, toDate, Number(this.unitId)).subscribe((response: any) => {
      if (response) {
        this.totalVisitors = response.TotalVisitors;
        this.visitorsDate = response.DateWiseVisitors;
        this.visitorTypeVisitors = response.VisitorTypeVisitors;
        this.VisitorTypeChart();
        this.UnitWiseChart();
      }
    });
  }
  RefereshVisitorDBDetails() {
    var date = new Date();
    var firstDay = new Date(date.getFullYear(), date.getMonth(), 1);
    this.fromDate = firstDay; this.toDate = new Date();
    this.GetVisitorDBDetails();
  }

  VisitorTypeChart() {
    var dataPoint = [];
    this.visitorColumchart = {};
    this.visitorPiechart = {};
    if (this.visitorTypeVisitors.length > 0) {
      this.visitorTypeVisitors.forEach(item => {
        dataPoint.push({ label: item.TypeName, y: item.Total })
      });
      this.visitorColumchart = new CanvasJS.Chart("visitorColumchart", {
        title: {
          text: ""
        },
        data: [{
          type: "column",
          dataPoints: dataPoint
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
        }]
      });
      this.visitorPiechart.render();
    }
  }
  UnitWiseChart() {
    var dataPoint = [];
    this.unitwiseColumchart = {};
    this.unitwisePiechart = {};
    if (this.visitorsDate.length > 0) {
      this.visitorsDate.forEach(item => {
        dataPoint.push({ label: this.formatDateChart(item.Date), y: item.InCount })
      });
      this.unitwiseColumchart = new CanvasJS.Chart("unitwiseColumchart", {
        title: {
          text: ""
        },
        data: [{
          type: "column",
          dataPoints: dataPoint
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
          indexLabel: "{label}: {y}",
          yValueFormatString: "#,###.##'%'",

        }]
      });
      this.unitwisePiechart.render();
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

  formatDateChart(date) {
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
  wait(ms) {
    var start = new Date().getTime();
    var end = start;
    while (end < start + ms) {
      end = new Date().getTime();
    }
  }

}
