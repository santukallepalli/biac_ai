import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BrowserModule } from '@angular/platform-browser';


import { GatepassComponent } from './gatepass/gatepass.component';
import { VendorbusesComponent } from './fleetanalysisreport/vendorbuses/vendorbuses.component';
import { VehicleregistrationComponent } from './fleetanalysisreport/vehicleregistration/vehicleregistration.component';
import { PollutioncertificateComponent } from './fleetanalysisreport/pollutioncertificate/pollutioncertificate.component';
import { VehiclefitnessComponent } from './fleetanalysisreport/vehiclefitness/vehiclefitness.component';
import { VehiclepermitComponent } from './fleetanalysisreport/vehiclepermit/vehiclepermit.component';
import { RoadtaxComponent } from './fleetanalysisreport/roadtax/roadtax.component';
import { DataTablesModule } from 'angular-datatables';
import { DialogModule } from 'primeng/dialog';
import { TabViewModule } from 'primeng/tabview';
import { InputSwitchModule } from 'primeng/inputswitch';
import { CheckboxModule } from 'primeng/checkbox';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import {CalendarModule} from 'primeng/calendar';
import {ConfirmDialogModule} from 'primeng/confirmdialog';
import {ConfirmationService, MessageService} from 'primeng/api';
import { OfficialComponent } from '../vms/visitor-form/form/official/official.component';
import { ForeignerComponent } from '../vms/visitor-form/form/foreigner/foreigner.component';
import { InterviewComponent } from '../vms/visitor-form/form/interview/interview.component';
import { OnedayworkComponent } from '../vms/visitor-form/form/onedaywork/onedaywork.component';
import {MessageModule} from 'primeng/message';
import {ToastModule} from 'primeng/toast';
import { Ng4LoadingSpinnerModule } from 'ng4-loading-spinner';
import { ImportFormComponent } from './gatepass/import-form/import-form.component';
import { ExportFormComponent } from './gatepass/export-form/export-form.component';
import { GatepassListComponent } from './gatepass/gatepass-list/gatepass-list.component';
import { VendorbusesFormComponent } from './fleetanalysisreport/vendorbuses/vendorbuses-form/vendorbuses-form.component';
import { VendorbusesListComponent } from './fleetanalysisreport/vendorbuses/vendorbuses-list/vendorbuses-list.component';
import { VehicleregistrationFormComponent } from './fleetanalysisreport/vehicleregistration/vehicleregistration-form/vehicleregistration-form.component';
import { VehicleregistrationListComponent } from './fleetanalysisreport/vehicleregistration/vehicleregistration-list/vehicleregistration-list.component';
import { PollutioncertificateFormComponent } from './fleetanalysisreport/pollutioncertificate/pollutioncertificate-form/pollutioncertificate-form.component';
import { PollutioncertificateListComponent } from './fleetanalysisreport/pollutioncertificate/pollutioncertificate-list/pollutioncertificate-list.component';
import { VehiclefitnessFormComponent } from './fleetanalysisreport/vehiclefitness/vehiclefitness-form/vehiclefitness-form.component';
import { VehiclefitnessListComponent } from './fleetanalysisreport/vehiclefitness/vehiclefitness-list/vehiclefitness-list.component';
import { VehiclepermitFormComponent } from './fleetanalysisreport/vehiclepermit/vehiclepermit-form/vehiclepermit-form.component';
import { VehiclepermitListComponent } from './fleetanalysisreport/vehiclepermit/vehiclepermit-list/vehiclepermit-list.component';
import { RoadtaxFormComponent } from './fleetanalysisreport/roadtax/roadtax-form/roadtax-form.component';
import { RoadtaxListComponent } from './fleetanalysisreport/roadtax/roadtax-list/roadtax-list.component';

import { MastersComponent } from './rag/masters/masters.component';
import { VehicleinspectionComponent } from './rag/vehicleinspection/vehicleinspection.component';
import { RagstatusComponent } from './rag/ragstatus/ragstatus.component';
import { MastersInteriorComponent } from './rag/masters/masters-interior/masters-interior.component';
import { MastersMechanicalComponent } from './rag/masters/masters-mechanical/masters-mechanical.component';
import { MastersExteriorComponent } from './rag/masters/masters-exterior/masters-exterior.component';
import { MastersSparesComponent } from './rag/masters/masters-spares/masters-spares.component';
import { MastersLightsComponent } from './rag/masters/masters-lights/masters-lights.component';
import { MastersMandatoryComponent } from './rag/masters/masters-mandatory/masters-mandatory.component';
import { MastersDocumentComponent } from './rag/masters/masters-document/masters-document.component';
import { VehicleinspectionInteriorComponent } from './rag/vehicleinspection/vehicleinspection-interior/vehicleinspection-interior.component';
import { VehicleinspectionMechanicalComponent } from './rag/vehicleinspection/vehicleinspection-mechanical/vehicleinspection-mechanical.component';
import { VehicleinspectionExteriorComponent } from './rag/vehicleinspection/vehicleinspection-exterior/vehicleinspection-exterior.component';
import { VehicleinspectionSparesComponent } from './rag/vehicleinspection/vehicleinspection-spares/vehicleinspection-spares.component';
import { VehicleinspectionLightsComponent } from './rag/vehicleinspection/vehicleinspection-lights/vehicleinspection-lights.component';
import { VehicleinspectionMandatoryComponent } from './rag/vehicleinspection/vehicleinspection-mandatory/vehicleinspection-mandatory.component';
import { HttpClientModule } from '@angular/common/http';
import { GatepassService } from './services/gatepass.service';
import { VendorbusesService } from './services/vendorbuses.service';
import { VehicleRegistrationService } from './services/vehicleregistration.service';
import { VehiclePermitService } from './services/vehiclepermit.service';
import { VehicleFitnessService } from './services/vehiclefitness.service';
import { PollutioncertificateService } from './services/pollutioncertificate.service';
import { RoadTaxService } from './services/roadtax.service';
import { VehicleinsuranceComponent } from './fleetanalysisreport/vehicleinsurance/vehicleinsurance.component';
import { VehicleinsuranceFormComponent } from './fleetanalysisreport/vehicleinsurance/vehicleinsurance-form/vehicleinsurance-form.component';
import { VehicleinsuranceListComponent } from './fleetanalysisreport/vehicleinsurance/vehicleinsurance-list/vehicleinsurance-list.component';
import { VehicleInsuranceService } from './services/vehicleinsurance.service';
import { RagVehicleparametersServices } from './services/ragvehicleparameters.services';
import { RagVehicleinspectionmasterServices } from './services/ragvehicleinspectionmaster.service';
import { RagInspectionServices } from './services/raginspection.services';
import { OrderModule } from 'ngx-order-pipe';
import { InspectionheadersComponent } from './rag/inspectionheaders/inspectionheaders.component';
import { InspectionheadersFormComponent } from './rag/inspectionheaders/inspectionheaders-form/inspectionheaders-form.component';
import { InspectionheadersListComponent } from './rag/inspectionheaders/inspectionheaders-list/inspectionheaders-list.component';
import { InspectionparamatersComponent } from './rag/inspectionparamaters/inspectionparamaters.component';
import { InspectionparamatersFormComponent } from './rag/inspectionparamaters/inspectionparamaters-form/inspectionparamaters-form.component';
import { InspectionparamatersListComponent } from './rag/inspectionparamaters/inspectionparamaters-list/inspectionparamaters-list.component';
import { ReportComponent } from './fleetanalysisreport/report/report.component';
import { RagvehiclestatusComponent } from './rag/ragstatus/ragvehiclestatus/ragvehiclestatus.component';
import { DetaildocumentreportComponent } from './fleetanalysisreport/report/detaildocumentreport/detaildocumentreport.component'; // <- import OrderModule
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { VehiclestatusreportComponent } from './vehiclestatus/vehiclestatusreport/vehiclestatusreport.component';
import { RagstatusvehiclewiseComponent } from './rag/ragstatus/ragstatusvehiclewise/ragstatusvehiclewise.component';
import{Select2Module} from'ng-select2-component';
import { VendorvehiclesComponent } from './vendorvehicles/vendorvehicles.component';
import { PollutioncertificateFormEditComponent } from './fleetanalysisreport/pollutioncertificate/pollutioncertificate-form-edit/pollutioncertificate-form-edit.component';
import { RoadtaxFormEditComponent } from './fleetanalysisreport/roadtax/roadtax-form-edit/roadtax-form-edit.component';
import { VehiclefitnessFormEditComponent } from './fleetanalysisreport/vehiclefitness/vehiclefitness-form-edit/vehiclefitness-form-edit.component';
import { VehicleinsuranceFormEditComponent } from './fleetanalysisreport/vehicleinsurance/vehicleinsurance-form-edit/vehicleinsurance-form-edit.component';
import { VehiclepermitFormEditComponent } from './fleetanalysisreport/vehiclepermit/vehiclepermit-form-edit/vehiclepermit-form-edit.component';
import { VendorvehiclesEditComponent } from './vendorvehicles-edit/vendorvehicles-edit.component';
import { VehicleregistrationFormEditComponent } from './fleetanalysisreport/vehicleregistration/vehicleregistration-form-edit/vehicleregistration-form-edit.component';
import { VehicleStatusReportDailyComponent } from './vehiclestatus/vehicle-status-report-daily/vehicle-status-report-daily.component';
import { VehicleWiseStatusReportComponent } from './vehiclestatus/vehicle-wise-status-report/vehicle-wise-status-report.component';
import { DelayIncidentRegisterComponent } from './vehiclestatus/delay-incident-register/delay-incident-register.component';
import { VehiclemastersComponent } from './vehiclemasters/vehiclemasters.component';
import { VehiclemastersListComponent } from './vehiclemasters/vehiclemasters-list/vehiclemasters-list.component';
import { VehiclemastersFormComponent } from './vehiclemasters/vehiclemasters-form/vehiclemasters-form.component';
import { VehicleothersComponent } from './vehicleothers/vehicleothers.component';
import { VehicleothersListComponent } from './vehicleothers/vehicleothers-list/vehicleothers-list.component';
import { VehicleothersFormComponent } from './vehicleothers/vehicleothers-form/vehicleothers-form.component';
import { VehicleapplypassComponent } from './vehicleapplypass/vehicleapplypass.component';
import { VehicleentryexiststatusComponent } from './vehiclestatus/vehicleentryexiststatus/vehicleentryexiststatus.component';
import { VehiclestatusnotavailableComponent } from './vehiclestatus/vehiclestatusnotavailable/vehiclestatusnotavailable.component';
import { OthervehiclestatusComponent } from './vehiclestatus/othervehiclestatus/othervehiclestatus.component';
import { OthervehicledailyreportComponent } from './vehiclestatus/othervehicledailyreport/othervehicledailyreport.component';
import { OthervehiclewisereportComponent } from './vehiclestatus/othervehiclewisereport/othervehiclewisereport.component';
import { DocumentstatusFleetComponent } from './fleetanalysisreport/documentstatus-fleet/documentstatus-fleet.component';
import { StatutorydocumentsComponent } from './fleetanalysisreport/statutorydocuments/statutorydocuments.component';
import { RagvehiclestatuslistComponent } from './rag/ragstatus/ragvehiclestatuslist/ragvehiclestatuslist.component';
import { SparevehicledetailsComponent } from './vehiclestatus/sparevehicledetails/sparevehicledetails.component';
import { RouteMasterComponent } from './route-master/route-master.component';
import { VehiclestatusManualComponent } from './vehiclestatus-manual/vehiclestatus-manual.component';
import { RoutesRevisedComponent } from './routes-revised/routes-revised.component';
import { VehicleentryexiststatusManualComponent } from './vehiclestatus-manual/vehicleentryexiststatus-manual/vehicleentryexiststatus-manual.component';
@NgModule({
  declarations: [GatepassComponent, VendorbusesComponent, VehicleregistrationComponent, PollutioncertificateComponent, VehiclefitnessComponent, VehiclepermitComponent, RoadtaxComponent,
    OfficialComponent,ForeignerComponent,InterviewComponent,OnedayworkComponent, ImportFormComponent, ExportFormComponent, GatepassListComponent, VendorbusesFormComponent, VendorbusesListComponent, VehicleregistrationFormComponent, VehicleregistrationListComponent, PollutioncertificateFormComponent, PollutioncertificateListComponent, VehiclefitnessFormComponent, VehiclefitnessListComponent, VehiclepermitFormComponent, VehiclepermitListComponent, RoadtaxFormComponent, RoadtaxListComponent, MastersComponent, VehicleinspectionComponent, RagstatusComponent, MastersInteriorComponent, MastersMechanicalComponent, MastersExteriorComponent, MastersSparesComponent, MastersLightsComponent, MastersMandatoryComponent, MastersDocumentComponent, VehicleinspectionInteriorComponent, VehicleinspectionMechanicalComponent, VehicleinspectionExteriorComponent, VehicleinspectionSparesComponent, VehicleinspectionLightsComponent, VehicleinspectionMandatoryComponent, VehicleinsuranceComponent, VehicleinsuranceFormComponent, VehicleinsuranceListComponent, InspectionheadersComponent, InspectionheadersFormComponent, InspectionheadersListComponent, InspectionparamatersComponent, InspectionparamatersFormComponent, InspectionparamatersListComponent, ReportComponent, RagvehiclestatusComponent, DetaildocumentreportComponent, VehiclestatusreportComponent, RagstatusvehiclewiseComponent, VendorvehiclesComponent, PollutioncertificateFormEditComponent, RoadtaxFormEditComponent, VehiclefitnessFormEditComponent, VehicleinsuranceFormEditComponent, VehiclepermitFormEditComponent, VendorvehiclesEditComponent, VehicleregistrationFormEditComponent, VehicleStatusReportDailyComponent, VehicleWiseStatusReportComponent, DelayIncidentRegisterComponent, VehiclemastersComponent, VehiclemastersListComponent, VehiclemastersFormComponent, VehicleothersComponent, VehicleothersListComponent, VehicleothersFormComponent, VehicleapplypassComponent, VehicleentryexiststatusComponent, VehiclestatusnotavailableComponent, OthervehiclestatusComponent, OthervehicledailyreportComponent, OthervehiclewisereportComponent, DocumentstatusFleetComponent, StatutorydocumentsComponent, RagvehiclestatuslistComponent,SparevehicledetailsComponent, RouteMasterComponent, VehiclestatusManualComponent, RoutesRevisedComponent, VehicleentryexiststatusManualComponent ],
    exports:[OfficialComponent,ForeignerComponent,InterviewComponent,OnedayworkComponent],
  imports: [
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
      Select2Module
    ],
    providers: [ConfirmationService,MessageService, GatepassService, VendorbusesService, VehicleRegistrationService, VehiclePermitService, VehicleFitnessService, PollutioncertificateService, RoadTaxService,VehicleInsuranceService,RagVehicleparametersServices,RagVehicleinspectionmasterServices,RagInspectionServices,NgbActiveModal]
})
export class VehicleModule { }
