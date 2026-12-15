import { Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { AuthService } from '../../../auth.service';
import { TotalVehiclesOtherStatusModel, VehicleTypesModel, VehiclesOtherStatusModel } from '../../models/vehicleotherstatus.model';
import { VehicleStatusService } from '../../services/vehiclestatus.service';
import { Router, ActivatedRoute } from '@angular/router';
import { DatePipe } from '@angular/common';
import { forkJoin } from "rxjs"
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { Organization } from 'src/app/admin/models/organization.model';
import { OrganizationService } from 'src/app/admin/organization.service';
@Component({
  selector: 'app-othervehiclestatus',
  templateUrl: './othervehiclestatus.component.html',
  styleUrls: ['./othervehiclestatus.component.css']
})
export class OthervehiclestatusComponent implements OnInit, OnDestroy {
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;
  organizationUnits: Array<Organization>;
  dtOptions: any = {};
  totalvehiclestatus: TotalVehiclesOtherStatusModel[] = [];
  vehicletypelst: VehicleTypesModel[] = [];
  vehicleothersstatuslst: VehiclesOtherStatusModel[] = []; fromDate: Date; entry = "1"; entryval = "IN";
  vehicletype = "0"; submitted = false; totalvehiclecount: number;
  dtTrigger: Subject<any> = new Subject();
  unitId = '0'; documentTypelst = []; unitList = [];
  polling: any;
  constructor(private orgService: OrganizationService, private authService: AuthService, private statusServices: VehicleStatusService) {
    this.fromDate = new Date();
    //this.unitId = this.authService.getUser().unitId;
    this.documentTypelst = [{ id: 1, name: 'Insurance' }, { id: 2, name: 'Road Tax' }, { id: 3, name: 'Polution' }, { id: 4, name: 'Vehicle Fitness' }, { id: 5, name: 'Vehicle Permit' }]
  }

  ngOnInit() {
    this.getOrganizationUnitlist();
    this.getvehicetypelst();

    this.polling = setInterval(() => {
      if (this.submitted) {
        this.getAllData();
      }
    }, 5000);

    this.dtOptions = {
      dom: 'Bfrtip',
      searching: true,
      buttons: [
        {
          extend: 'print',
          text: '<i class="fa fa-print"></i> ',

        },
        {
          extend: 'pdf',
          title: 'Other Vehicle Status',
          filename: 'OtherVehicleStatus-' + this.formatDate(new Date()),
          text: '<i class="fa fa-file-pdf-o"></i> ',
          // orientation: 'landscape',
          // exportOptions: {
          //   columns: [0, 1, 2, 3, 4, 5, 6, 7]
          // }

        }, {
          extend: 'excel',
          title: 'Other Vehicle Status',
          filename: 'OtherVehicleStatus-' + this.formatDate(new Date()),
          text: '<i class="fa fa-file-excel-o"></i> '
          // exportOptions: {
          //   columns: [0, 1, 2, 3, 4, 5, 6, 7]
          // }
        }]


    };
  }
  ngOnDestroy(): void {
    // Do not forget to unsubscribe the event
    this.dtTrigger.unsubscribe();
    clearInterval(this.polling);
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
  getOrganizationUnitlist() {
    // console.log('getOrganizationUnits');

    //
    // this.orgService.getOrganizationUnits().subscribe((response: any) => {
    //   this.organizationUnits = response;
    // });
    this.unitList = [
      { "id": 2, "value": "BAI-1" },
      { "id": 3, "value": "BAI-2" },
      { "id": 4, "value": "BAI-3" },
      { "id": 5, "value": "Quantum" },
      { "id": 6, "value": "TEEJAY" },
      { "id": 7, "value": "SEEDS" },
      { "id": 8, "value": "Ribbon" },
      { "id": 9, "value": "BC3" },
      { "id": 10, "value": "Pioneer" },
      { "id": 11, "value": "Vardaman" },
      { "id": 12, "value": "S and S" },
      { "id": 13, "value": "ITL" },
      { "id": 14, "value": "Shr 2 Shr" },
      { "id": 15, "value": "BIAC" },
      { "id": 16, "value": "BIA C" },
      { "id": 17, "value": "Tianyun" },
      { "id": 18, "value": "Econopack" },
      { "id": 20, "value": "BII" },
    ]
  }
  entryChange() {
    if (this.entry == "1") {
      this.entryval = "IN";
    } else if (this.entry == "0") {
      this.entryval = "OUT";
    }
    this.getAllData();
  }
  getvehicetypelst() {
    this.statusServices.getvehicleTypes().subscribe((result: VehicleTypesModel[]) => {
      //this.vehicletypelst = result;
      console.log(result);
      if (result.length > 0) {
        result.forEach(item => {
          if (item.vehicleType.toLowerCase() != "bus") {
            this.vehicletypelst.push(item);
          }
        });
        this.vehicletype = this.vehicletypelst[0].vehicleID + "";
        this.getAllData();
      }
    });
  }
  getUnitCode(unitId: string) {
    return this.organizationUnits.filter(s => s.orgId == Number(unitId))[0].orgCode;
  }
  getAllData() {
    var fromdateval = this.formatDate(this.fromDate);
    this.submitted = false;
    if (fromdateval != "NaN-NaN-NaN" && this.entry && this.vehicletypelst.length > 0) {
      //this.totalvehiclestatus = []; this.vehicleothersstatuslst = [];
      let totalvehicelstatus = this.statusServices.getOthersTotalInAndOut(fromdateval, Number(this.entry), Number(this.unitId));
      let othervehiclestatus = this.statusServices.getOtherVehiclesStatus(fromdateval, this.vehicletype, Number(this.entry), Number(this.unitId));
      forkJoin([totalvehicelstatus, othervehiclestatus]).subscribe((results: any) => {
        this.totalvehiclestatus = results[0];
        this.vehicleothersstatuslst = results[1]; this.totalvehiclecount = 0;
        console.log(results[1]);
        this.submitted = true;
        this.totalvehiclestatus.forEach(item => {
          this.totalvehiclecount += Number(item.inoutCount);
        });
        //this.rerender();
      });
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

    return [day, month, year].join('-');
  }

}
