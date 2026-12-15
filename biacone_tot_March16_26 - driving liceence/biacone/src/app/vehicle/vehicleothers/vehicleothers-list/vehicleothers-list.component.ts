import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { VehicleOthersModel } from '../../models/vehicleothers.model';
import { VehicleOthersService } from '../../services/vehicleothers.services';
import { FirmRegistrationService } from '../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../auth.service';
import { VehicleRegistrationModel } from '../../models/vehicleregistration.model';
import { VehicleRegistrationService } from '../../services/vehicleregistration.service';
import { Router, ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-vehicleothers-list',
  templateUrl: './vehicleothers-list.component.html',
  styleUrls: ['./vehicleothers-list.component.css']
})
export class VehicleothersListComponent implements OnInit {

  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  othersdetails: Array<VehicleOthersModel>;
  firmReglst: FirmRegistrationModel[] = [];
  dtTrigger: Subject<any> = new Subject();
  regdetails: Array<VehicleRegistrationModel>;
  vendorId = 0;
  constructor(private router: Router, private route: ActivatedRoute, private registrationService: VehicleRegistrationService, private vehicleotherServices: VehicleOthersService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {
    this.route.queryParams.subscribe(params => {
      this.vendorId = params["firmregId"];
    });
  }

  ngOnInit() {
    this.regdetails = [];
    this.othersdetails = [];
    this.retrieveOtherdetails();
    this.getvenodrFirmList();
    this.retrieveRegistraiondetails();
    this.vehicleotherServices.VehicleOthersCreatedObservable.subscribe((resp: boolean) => {
      if (resp) {
        this.retrieveOtherdetails();
      }
    });
    this.registrationService.VehicleregistrationCreatedObservable.subscribe((resp: boolean) => {
      if (resp) {
          this.retrieveRegistraiondetails();
      }
  });

    this.dtOptions = {
      dom: 'Bfrtip',
      searching: true,
      buttons: [
        {
          extend: 'print',
          text: '  <i class="fa fa-print"></i> ',
          titleAttr: 'Print'
      },
        {
          extend: 'pdf',
          title: 'Vehicle Others',
          filename: 'VehicleOthers',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7]
          },
          text: '<i class="fa fa-file-pdf-o"></i> ',
          orientation: 'landscape',
          titleAttr: 'Pdf'

        }, {
          extend: 'excel',
          title: 'Vehicle Others',
          filename: 'VehicleOthers',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7,8,9,10,11]
          }, text: '<i class="fa fa-file-excel-o"></i> ',
          titleAttr: 'Excel'
        }]


    };

  }
  retrieveOtherdetails() {
    var unitID = this.authService.getUser().unitId; 
    this.vehicleotherServices.getByUnitIdAndVendorId(unitID,this.vendorId).subscribe((response: any) => {
      this.othersdetails = [];
      this.othersdetails=response;
      
      this.rerender();

    });
  }
  retrieveRegistraiondetails() {
    var unitid = this.authService.getUser().unitId;
    this.registrationService.getDetailsByUnitID(unitid).subscribe((response: any) => {
      this.regdetails = response;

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
  editOther(OthersId: number) {
    this.vehicleotherServices.editVehicleOthers(OthersId);
  }
  vehicleStatus(vehicleOthers: VehicleOthersModel, status: string) {
    vehicleOthers.status = status == 'Active' ? 'InActive' : 'Active';
    this.vehicleotherServices.addVehicleOthers(vehicleOthers).subscribe((response: any) => {
      this.rerender();

    });
  }
  getvenodrFirmList() {
    this.firmegSerive.getallfirmregistration().subscribe((response: any) => {
      
      this.firmReglst = response;

    });
  }
  GetVendroName(vendorId: number) {
    for (const data of this.firmReglst) {
      if (data.contractorId == vendorId) {
        return data.firmName;
      }
    }
    return '';
  }
  GetVehicleRegNo(RegId: number) {
    for (const data of this.regdetails) {
      if (data.vehicleRegId == RegId) {
        return data.vehicleRegNo;
      }
    }
    return '';
  }
  GetVehicleForName(vehiclefor: string) {

    switch (vehiclefor) {
      case "1":
        return "Worker";
      case "2":
        return "Supervisor"
      case "3":
        return "Driver"
      default:
        return ""
    }

  }
}

