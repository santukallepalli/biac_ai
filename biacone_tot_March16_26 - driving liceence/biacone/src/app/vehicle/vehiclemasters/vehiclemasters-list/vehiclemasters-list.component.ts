import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VehicleMasterModel } from '../../models/vehiclemasters.model';
import { VehicleMastersService } from '../../services/vehiclemasters.services';
import { MessageService } from 'primeng/api';
import { AuthService } from '../../../auth.service';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';

@Component({
  selector: 'app-vehiclemasters-list',
  templateUrl: './vehiclemasters-list.component.html',
  styleUrls: ['./vehiclemasters-list.component.css']
})
export class VehiclemastersListComponent implements OnInit {
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  vehiclemasterlst: VehicleMasterModel[] = [];
  dtTrigger: Subject<any> = new Subject();
  constructor(private authService: AuthService, private vehiclemasterServices: VehicleMastersService, private messageService: MessageService) {

  }

  ngOnInit() {
    this.vehiclemasterlst = [];
    this.retrievemasterdetails();
    this.vehiclemasterServices.VehicleMastersCreatedObservable.subscribe((resp: boolean) => {
      if (resp) {
        this.retrievemasterdetails();
      }
    });
    this.dtOptions = {
      dom: 'Bfrtip',
      searching: true,
      buttons: [
        'print',
        {
          extend: 'pdf',
          title: 'Vendor Drivers',
          filename: 'vendordrivers',
          exportOptions: {
            columns: [0, 1, 2, 3]
          }

        }, {
          extend: 'excel',
          title: 'Vendor Drivers',
          filename: 'vendordrivers',
          exportOptions: {
            columns: [0, 1, 2, 3]
          }
        }]


    };

  }
  retrievemasterdetails() {
    this.vehiclemasterServices.getallVehicleMasterss().subscribe((masterlst: VehicleMasterModel[]) => {
      this.vehiclemasterlst = masterlst;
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
  updateStatus(masterval:VehicleMasterModel){
    masterval.status=masterval.status==true?false:true;
    this.vehiclemasterServices.addVehicleMasters(masterval).subscribe((response: any) => {
      this.messageService.add({ severity: 'success', summary: 'Status update successfully', detail: '', sticky: false });
    });
  }
  editMaster(masterId:number){
    this.vehiclemasterServices.editVehicleMastersRequest(masterId);
  }
}
