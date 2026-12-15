import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { RagVehicleparametersServices } from '../../../services/ragvehicleparameters.services';
import { RagVehicleParameters } from '../../../models/ragvehicleparameters.model';


@Component({
  selector: 'app-inspectionheaders-list',
  templateUrl: './inspectionheaders-list.component.html',
  styleUrls: ['./inspectionheaders-list.component.css']
})
export class InspectionheadersListComponent implements OnInit {
  fromDate: Date;
  toDate: Date;
  closeResult: string;
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  parameterslst: Array<RagVehicleParameters>;

  dtTrigger: Subject<any> = new Subject();
  constructor(private parameterService: RagVehicleparametersServices) { }

  ngOnInit() {
      this.parameterslst = [];
      this.retrieveparamaters();
      this.parameterService.VehicleparametersCreatedObservable.subscribe((resp: boolean) => {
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
      this.parameterService.getallVehicleparameters().subscribe((response: any) => {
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
      this.parameterService.editVehicleparametersRequest(ParameterId);
  }
  ParamterStatus(parameter: RagVehicleParameters, status: boolean) {
    parameter.isActive = status;
      this.parameterService.addVehicleparameters(parameter).subscribe((response: any) => {
      });
  }

}
