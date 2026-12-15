import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { RagVehicleparametersServices } from '../../../services/ragvehicleparameters.services';
import { RagVehicleParameters } from '../../../models/ragvehicleparameters.model';
import { RagVehicleInspectionParameter,RagVehicleInspectionParameterModel } from '../../../models/ragvehicleinspectionparameter.model';
import { RagVehicleInspectionParameterServices } from '../../../services/ragvehicleinspectionparameter.service';

@Component({
  selector: 'app-inspectionparamaters-list',
  templateUrl: './inspectionparamaters-list.component.html',
  styleUrls: ['./inspectionparamaters-list.component.css']
})
export class InspectionparamatersListComponent implements OnInit {
  fromDate: Date;
  toDate: Date;
  closeResult: string;
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  parameterslst: Array<RagVehicleInspectionParameterModel>;

  dtTrigger: Subject<any> = new Subject();
  constructor(private inspectionparameterService: RagVehicleInspectionParameterServices) { }

  ngOnInit() {
      this.parameterslst = [];
      this.retrieveparamaters();
      this.inspectionparameterService.vehicleinspectionparameterCreatedObservable.subscribe((resp: boolean) => {
          if (resp) {
              this.retrieveparamaters();
          }
      });
      this.dtOptions = {
          dom: 'Bfrtip',
          buttons: [
              'print',
              {
                  extend: 'pdf',
                  title: 'Vendor Buses',
                  filename: 'Vendor_Buses',
                  exportOptions: {
                      columns: [0, 1, 2, 3, 4]
                  }

              }, {
                  extend: 'excel',
                  title: 'Vendor Buses',
                  filename: 'Vendor_Buses',
                  exportOptions: {
                      columns: [0, 1, 2, 3, 4]
                  }
              }]


      };

  }
  retrieveparamaters() {
      this.inspectionparameterService.getallParameterslst().subscribe((response: any) => {
          this.parameterslst = response; 
          this.rerender();

      });
  }
  ngOnDestroy(): void {
      // Do not forget to unsubscribe the event
      this.dtTrigger.unsubscribe();
  }
  ngAfterViewInit(): void {
      this.dtTrigger.next();
  }
  rerender(): void {
      this.dtElement.dtInstance.then((dtInstance: DataTables.Api) => {
          // Destroy the table first
          dtInstance.destroy();
          // Call the dtTrigger to rerender again
          this.dtTrigger.next();
      });
  }
  editParameter(ParameterId: number) {
      this.inspectionparameterService.editvehicleinspectionparameterRequest(ParameterId);
  }
  ParamterStatus(parameter: RagVehicleInspectionParameter, status: boolean) {
    parameter.isActive = status;
      this.inspectionparameterService.addvehicleinspectionparameter(parameter).subscribe((response: any) => {
      });
  }

}
