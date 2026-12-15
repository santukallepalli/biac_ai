import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import{Select2Module} from'ng-select2-component';
import { DataTablesModule } from 'angular-datatables';
import { DialogModule } from 'primeng/dialog';
import { TabViewModule } from 'primeng/tabview';
import { InputSwitchModule } from 'primeng/inputswitch';
import { CheckboxModule } from 'primeng/checkbox';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import {CalendarModule} from 'primeng/calendar';
import {ConfirmDialogModule} from 'primeng/confirmdialog';
import {ConfirmationService, MessageService} from 'primeng/api';
import {MessageModule} from 'primeng/message';
import {ToastModule} from 'primeng/toast';
import { Ng4LoadingSpinnerModule } from 'ng4-loading-spinner';
import { HttpClientModule } from '@angular/common/http';
import { OrderModule } from 'ngx-order-pipe';
import { LabourPassrequestComponent } from './labour/labour-passrequest/labour-passrequest.component';
import { LabourPassapprovalComponent } from './labour/labour-passapproval/labour-passapproval.component';
import { LabourPassgenerationComponent } from './labour/labour-passgeneration/labour-passgeneration.component';
import { LabourPassrequestFormComponent } from './labour/labour-passrequest/labour-passrequest-form/labour-passrequest-form.component';
import { LabourPassrequestListComponent } from './labour/labour-passrequest/labour-passrequest-list/labour-passrequest-list.component';
import { VehiclePassrequestComponent } from './vehicle/vehicle-passrequest/vehicle-passrequest.component';
import { VehiclePassrequestFormComponent } from './vehicle/vehicle-passrequest/vehicle-passrequest-form/vehicle-passrequest-form.component';
import { VehiclePassrequestListComponent } from './vehicle/vehicle-passrequest/vehicle-passrequest-list/vehicle-passrequest-list.component';
import { VehiclePassapprovalComponent } from './vehicle/vehicle-passapproval/vehicle-passapproval.component';
import { VehiclePassgenerationComponent } from './vehicle/vehicle-passgeneration/vehicle-passgeneration.component';
import { PassgenerationComponent } from './passgeneration/passgeneration.component';
import { PassgenerationFormComponent } from './passgeneration/passgeneration-form/passgeneration-form.component';
import { PassgenerationListComponent } from './passgeneration/passgeneration-list/passgeneration-list.component';
import { PassapprovalComponent } from './passapproval/passapproval.component';
import { PassapprovallistComponent } from './passapprovallist/passapprovallist.component';
import { PassprintComponent } from './passprint/passprint.component';
import { NgxBarcodeModule } from 'ngx-barcode';
import { PassmultiunitapprovalComponent } from './passmultiunitapproval/passmultiunitapproval.component';
import { PassunitsecurityComponent } from './passunitsecurity/passunitsecurity.component';
import { PassregistersComponent } from './passregisters/passregisters.component';
import { VehiclepassprintComponent } from './vehiclepassprint/vehiclepassprint.component';
import { PassstatusComponent } from './passstatus/passstatus.component';
import { PassunitsecurityapprovalComponent } from './passunitsecurityapproval/passunitsecurityapproval.component';
import { PassentryComponent } from './passentry/passentry.component';
import { PassunitsecurityBarcodeComponent } from './passunitsecurity-barcode/passunitsecurity-barcode.component';
import { PassunitsecurityEntryComponent } from './passunitsecurity-entry/passunitsecurity-entry.component';



@NgModule({
  declarations: [LabourPassrequestComponent, LabourPassapprovalComponent, LabourPassgenerationComponent, LabourPassrequestFormComponent, LabourPassrequestListComponent, VehiclePassrequestComponent, VehiclePassrequestFormComponent, VehiclePassrequestListComponent, VehiclePassapprovalComponent, VehiclePassgenerationComponent, PassgenerationComponent, PassgenerationFormComponent, PassgenerationListComponent, PassapprovalComponent, PassapprovallistComponent, PassprintComponent, PassmultiunitapprovalComponent, PassunitsecurityComponent, PassregistersComponent, VehiclepassprintComponent, PassstatusComponent, PassunitsecurityapprovalComponent, PassentryComponent, PassunitsecurityBarcodeComponent, PassunitsecurityEntryComponent],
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
      MessageModule, HttpClientModule,
      Ng4LoadingSpinnerModule.forRoot(),
      OrderModule,
      Select2Module,NgxBarcodeModule
  ],
  providers: [ConfirmationService,MessageService]
})
export class PassModule { }
