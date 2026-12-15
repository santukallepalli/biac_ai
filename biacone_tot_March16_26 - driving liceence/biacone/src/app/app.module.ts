import { BrowserModule } from '@angular/platform-browser';
import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';


import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { VisitorComponent } from './vms/visitor/visitor.component';
import { VisitorFormComponent } from './vms/visitor-form/visitor-form.component';
// import { OfficialComponent } from './vms/visitor-form/form/official/official.component';
// import { ForeignerComponent } from './vms/visitor-form/form/foreigner/foreigner.component';
// import { InterviewComponent } from './vms/visitor-form/form/interview/interview.component';
// import { OnedayworkComponent } from './vms/visitor-form/form/onedaywork/onedaywork.component';
import { VisitorListComponent } from './vms/visitor-list/visitor-list.component';
import { HTTP_INTERCEPTORS, HttpClientModule } from '@angular/common/http';
import { VisitorService } from './visitor.service';

import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { InputTextModule } from 'primeng/inputtext';
import { PaginatorModule } from 'primeng/paginator';
import { AdminModule } from './admin/admin.module';
import { DataTablesModule } from 'angular-datatables';
import { CalendarModule } from 'primeng/calendar';
import { VisitorGreylistComponent } from './vms/visitor-greylist/visitor-greylist.component';
import { DialogModule } from 'primeng/dialog';
import { AuthModule } from './auth/auth.module';
import { MessageModule } from 'primeng/message';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { RadioButtonModule } from 'primeng/radiobutton';
import { Ng4LoadingSpinnerModule } from 'ng4-loading-spinner';
import { DatePipe, LocationStrategy, HashLocationStrategy } from '@angular/common';
import { VehicleModule } from './vehicle/vehicle.module';
import { WelcomeComponent } from './welcome/welcome.component';
import { NgbModule } from '@ng-bootstrap/ng-bootstrap';
import { VisitorgatepasslistComponent } from './vms/visitorgatepasslist/visitorgatepasslist.component';
import { InputSwitchModule } from 'primeng/inputswitch';
import { AllvisitorListComponent } from './vms/allvisitor-list/allvisitor-list.component';
import { AllvisitorFormComponent } from './vms/allvisitor-form/allvisitor-form.component';
import { VendorModule } from './vendor/vendor.module';
import { DashboardModule } from './dashboard/dashboard.module';
import {PassModule} from './pass/pass.module';
import {NgMultiSelectDropDownModule} from 'ng-multiselect-dropdown';
import { VisitorapprovalComponent } from './vms/visitorapproval/visitorapproval.component';
import { VisitorapprovalbyunitComponent } from './vms/visitorapprovalbyunit/visitorapprovalbyunit.component';
import { VehiclegatepassComponent } from './vms/vehiclegatepass/vehiclegatepass.component';
import { BnNgIdleService } from 'bn-ng-idle';
import { OtherunitGatepassComponent } from './vms/otherunit-gatepass/otherunit-gatepass.component';
import { OtherunitGatepassListComponent } from './vms/otherunit-gatepass-list/otherunit-gatepass-list.component';
import { MultiunitgatepassComponent } from './vms/multiunitgatepass/multiunitgatepass.component';
import { MultiunitgatepassListComponent } from './vms/multiunitgatepass-list/multiunitgatepass-list.component';
import { SpinnerInterceptor } from './spinner/interceptors/spinner.interceptor';
import { SpinnerComponent } from './spinner/spinner.component';
import { AiAssistantComponent } from './ai-assistant/ai-assistant.component';



@NgModule({
  declarations: [
    AppComponent,
    VisitorComponent,
    VisitorFormComponent,
    // OfficialComponent,
    // ForeignerComponent,
    // OnedayworkComponent,
    // InterviewComponent,
    VisitorListComponent,
    VisitorGreylistComponent,
    WelcomeComponent,
    VisitorgatepasslistComponent,
    AllvisitorListComponent,
    AllvisitorFormComponent,
    VisitorapprovalComponent,
    VisitorapprovalbyunitComponent,
    VehiclegatepassComponent,
    OtherunitGatepassComponent,
    OtherunitGatepassListComponent,
    MultiunitgatepassComponent,
    MultiunitgatepassListComponent,
    SpinnerComponent,
    AiAssistantComponent,
  ],

  imports: [
    BrowserModule,
    AppRoutingModule,
    FormsModule,
    HttpClientModule,
    ReactiveFormsModule,
    ButtonModule,
    DropdownModule,
    BrowserAnimationsModule,
    InputTextModule,
    PaginatorModule,
    AdminModule,
    DataTablesModule,
    CalendarModule,
    DialogModule,
    AuthModule,
    MessageModule,
    ToastModule,
    RadioButtonModule,
    VehicleModule,
    Ng4LoadingSpinnerModule.forRoot(),
    NgbModule,InputSwitchModule,
    VendorModule,PassModule,NgMultiSelectDropDownModule,DashboardModule
  ],
  providers: [VisitorService, DatePipe, { provide: LocationStrategy, useClass: HashLocationStrategy },BnNgIdleService,
    { provide: HTTP_INTERCEPTORS, useClass: SpinnerInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
