import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { FirmregistrationComponent } from './firmregistration/firmregistration.component';
import { FirmListComponent } from './firmregistration/firm-list/firm-list.component';
import { FirmFormComponent } from './firmregistration/firm-form/firm-form.component';
import { SecurityclearenceComponent } from './firmregistration/securityclearence/securityclearence.component';
import { SecurityApprovalComponent } from './firmregistration/security-approval/security-approval.component';
import { DataTablesModule } from 'angular-datatables';
import {MessageModule} from 'primeng/message';
import {ToastModule} from 'primeng/toast';
import { InputSwitchModule } from 'primeng/inputswitch';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { ExpandfirmlstComponent } from './firmregistration/expandfirmlst/expandfirmlst.component';
import { SecurityclearencestatusComponent } from './securityclearencestatus/securityclearencestatus.component';
import { VehiclesdetailsComponent } from './vehiclesdetails/vehiclesdetails.component';
import { AdminhodapprovalComponent } from './adminhodapproval/adminhodapproval.component';
import { SafteyapprovalstatusComponent } from './safteyapprovalstatus/safteyapprovalstatus.component';
import { VendorDriverdetailsComponent } from './vendor-driverdetails/vendor-driverdetails.component';
import { VendorWorkerdetailsComponent } from './vendor-workerdetails/vendor-workerdetails.component';
import { VendorSupervisordetailsComponent } from './vendor-supervisordetails/vendor-supervisordetails.component';
import { DriverFormComponent } from './vendor-driverdetails/driver-form/driver-form.component';
import { DriverListComponent } from './vendor-driverdetails/driver-list/driver-list.component';
import { WorkerFormComponent } from './vendor-workerdetails/worker-form/worker-form.component';
import { WorkerListComponent } from './vendor-workerdetails/worker-list/worker-list.component';
import { SupervisorFormComponent } from './vendor-supervisordetails/supervisor-form/supervisor-form.component';
import { SupervisorListComponent } from './vendor-supervisordetails/supervisor-list/supervisor-list.component';
import {NgMultiSelectDropDownModule} from 'ng-multiselect-dropdown';
import { VendorTypemasterComponent } from './vendor-typemaster/vendor-typemaster.component';
import { TypemasterFormComponent } from './vendor-typemaster/typemaster-form/typemaster-form.component';
import { TypemasterListComponent } from './vendor-typemaster/typemaster-list/typemaster-list.component';
@NgModule({
  declarations: [FirmregistrationComponent, FirmListComponent, FirmFormComponent, SecurityclearenceComponent, SecurityApprovalComponent, ExpandfirmlstComponent, SecurityclearencestatusComponent, VehiclesdetailsComponent, AdminhodapprovalComponent, SafteyapprovalstatusComponent, VendorDriverdetailsComponent, VendorWorkerdetailsComponent, VendorSupervisordetailsComponent, DriverFormComponent, DriverListComponent, WorkerFormComponent, WorkerListComponent, SupervisorFormComponent, SupervisorListComponent, VendorTypemasterComponent, TypemasterFormComponent, TypemasterListComponent],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    DataTablesModule,
    ToastModule,InputSwitchModule,
      MessageModule,NgMultiSelectDropDownModule
  ],
  providers:[NgbActiveModal]
})
export class VendorModule { }
