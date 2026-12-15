import { Component, OnDestroy, OnInit,ViewChild } from '@angular/core';
import { AuthService } from '../../../auth.service';
import {  VehicleTypesModel } from '../../models/vehicleotherstatus.model';
import { VehicleOthersStatusReportdeileyModel } from '../../models/vehicleothersdileyreport.model';
import { VehicleStatusService } from '../../services/vehiclestatus.service';

import { Parameter } from '../../../admin/models/parameter.model';
 import { forkJoin } from "rxjs"
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { Organization } from 'src/app/admin/models/organization.model';
import { OrganizationService } from 'src/app/admin/organization.service';
@Component({
  selector: 'app-othervehicledailyreport',
  templateUrl: './othervehicledailyreport.component.html',
  styleUrls: ['./othervehicledailyreport.component.css']
})
export class OthervehicledailyreportComponent implements OnInit ,OnDestroy {
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;
  organizationUnits: Array<Organization>;
  dtOptions: any = {};
  vehicleothersdeileylist: VehicleOthersStatusReportdeileyModel[] = [];
  vehicletypelst: VehicleTypesModel[] = [];
  fromDate: Date; entry = "1"; entryval = "IN";unitId="0";
  vehicletype = "0"; submitted = false; totalvehiclecount: number;
  dtTrigger: Subject<any> = new Subject();
  polling: any;unitList = [];
  constructor(private statusServices: VehicleStatusService,private orgService: OrganizationService) {
    this.fromDate = new Date();

  }

  ngOnInit() {
    this.getOrganizationUnitlist();
    this.getvehicetypelst();
    this.polling =  setInterval(() => {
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
          filename: 'OtherVehicleStatus-'+this.formatDate(new Date()),
          text: '<i class="fa fa-file-pdf-o"></i> ',
         // orientation: 'landscape',
          // exportOptions: {
          //   columns: [0, 1, 2, 3, 4, 5, 6, 7]
          // }

        }, {
          extend: 'excel',
          title: 'Other Vehicle Status',
          filename: 'OtherVehicleStatus-'+this.formatDate(new Date()),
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
  entryChange() {
    if (this.entry == "1") {
      this.entryval = "IN";
    } else if (this.entry == "0") {
      this.entryval = "OUT";
    }
    this.getAllData();
  }
  getvehicetypelst() {
    var getVehicletypes=this.statusServices.getvehicleTypes();
    var getunits=   this.orgService.getOrganizationUnits();
    forkJoin([getVehicletypes, getunits]).subscribe((results: any) => {
     // this.vehicletypelst = results[0];
      this.organizationUnits=results[1];
      if (results[0].length > 0) {
        results[0].forEach(item => {
          if (item.vehicleType.toLowerCase() != "bus") {
            this.vehicletypelst.push(item);
          }
        });
        this.vehicletype = this.vehicletypelst[0].vehicleID + "";
      }
      // if(results[1].length>0){
      //   this.unitId = this.organizationUnits[0].orgId+"";
      // }
      this.getAllData();
    });
  }
  getAllData() {
    var fromdateval = this.formatDate(this.fromDate);
    this.submitted = true;
    if (fromdateval != "NaN-NaN-NaN" && this.entry && this.vehicletype && this.unitId) {
      // this.statusServices.getOtherVehicleByDailyStatus(fromdateval,this.vehicletype, Number(this.entry),Number(this.unitId)).subscribe((results: any) => {
      //   this.vehicleothersdeileylist = results;
       
      // });
      this.statusServices.getOtherVehiclesStatus(fromdateval,this.vehicletype, Number(this.entry),Number(this.unitId)).subscribe((results: any) => {
        this.vehicleothersdeileylist = results;
       
      });
    }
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
  getUnitCode(unitId: string) {
    return this.organizationUnits.filter(s => s.orgId ==Number(unitId))[0].orgCode;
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
