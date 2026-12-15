import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Select2Module } from 'ng-select2-component';
import { DataTablesModule } from 'angular-datatables';
import { DialogModule } from 'primeng/dialog';
import { TabViewModule } from 'primeng/tabview';
import { InputSwitchModule } from 'primeng/inputswitch';
import { CheckboxModule } from 'primeng/checkbox';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CalendarModule } from 'primeng/calendar';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService, MessageService } from 'primeng/api';
import { MessageModule } from 'primeng/message';
import { ToastModule } from 'primeng/toast';
import { Ng4LoadingSpinnerModule } from 'ng4-loading-spinner';
import { HttpClientModule } from '@angular/common/http';
import { OrderModule } from 'ngx-order-pipe';
import { VisitorDashboardComponent } from './visitor-dashboard/visitor-dashboard.component';
import * as CanvasJSAngularChart from '../../assets/canvasJs/canvasjs.angular.component';
import { UnitDashboardComponent } from './unit-dashboard/unit-dashboard.component';
import { ScannerComponent } from './screener/scanner.component';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { TreeTableModule } from 'primeng/treetable';
import { MainScannerComponent } from './main-scanner/main-scanner.component';
var CanvasJSChart = CanvasJSAngularChart.CanvasJSChart;


@NgModule({
  declarations: [VisitorDashboardComponent, CanvasJSChart, UnitDashboardComponent, ScannerComponent, MainScannerComponent],
  imports: [
    CommonModule,
    FormsModule,
    CommonModule,
    TabViewModule,
    InputSwitchModule,
    CheckboxModule,
    DialogModule,
    ReactiveFormsModule,
    DataTablesModule,
    CalendarModule,
    ConfirmDialogModule,
    ToastModule,
    AutoCompleteModule,
    MessageModule, HttpClientModule,
    Ng4LoadingSpinnerModule.forRoot(),
    OrderModule,
    TreeTableModule,
    RouterModule

  ]
})
export class DashboardModule { }
