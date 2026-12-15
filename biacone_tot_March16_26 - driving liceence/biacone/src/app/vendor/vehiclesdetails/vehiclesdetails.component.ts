import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { VehicleDetailsModel } from '../models/firmregistration.model'
import { FirmRegistrationService } from '../services/firmregistration.service';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { MessageService } from 'primeng/api';
import { Router, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../auth.service';
import { VehicleRegistrationService } from 'src/app/vehicle/services/vehicleregistration.service';
import { VehicleRegistrationModel } from 'src/app/vehicle/models/vehicleregistration.model';
import { Organization } from 'src/app/admin/models/organization.model';
import { OrganizationService } from 'src/app/admin/organization.service';
import { VehicleMasterModel } from 'src/app/vehicle/models/vehiclemasters.model';
import { VehicleMastersService } from 'src/app/vehicle/services/vehiclemasters.services';
@Component({
  selector: 'app-vehiclesdetails',
  templateUrl: './vehiclesdetails.component.html',
  styleUrls: ['./vehiclesdetails.component.css']
})
export class VehiclesdetailsComponent implements OnInit {

  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;
  vehiclemasterlst: VehicleMasterModel[] = [];
  dtOptions: any = {};
  regdetails: Array<VehicleRegistrationModel>;
  vehiclelst: VehicleDetailsModel[] = [];
  dtTrigger: Subject<any> = new Subject(); organizationUnits: Organization[] = []; unitID: number;
  constructor(private orgService: OrganizationService, private registrationService: VehicleRegistrationService, private firmegSerive: FirmRegistrationService, private authService: AuthService, private router: Router, private vehiclemasterServices: VehicleMastersService) {

  }

  ngOnInit() {
    this.getOrganizationUnitlist();
    this.getVehicleDetails();
    this.retrieveRegistraiondetails();
    this.regdetails = [];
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
          title: 'Vendor Vehicles',
          filename: 'VendorVehicles',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
          },
          text: '<i class="fa fa-file-pdf-o"></i> ',
          orientation: 'landscape',
          titleAttr: 'Pdf'


        }, {
          extend: 'excel',
          title: 'Vendor Vehicles',
          filename: 'VendorVehicles',
          // exportOptions: {
          //   columns: [0, 1, 2, 3, 4, 5, 6, 7,8,9,10]
          // },
          text: '<i class="fa fa-file-excel-o"></i> ',
          titleAttr: 'Excel'
        }]


    };
  }
  getOrganizationUnitlist() {
    // console.log('getOrganizationUnits');
    this.orgService.getOrganizationUnits().subscribe((response: any) => {
      this.organizationUnits = response;
    });
  }
  getVehicleDetails() {
    this.unitID = this.authService.getUser().unitId;
    this.firmegSerive.getallvehicleDetails(this.unitID, this.authService.getUser().roleId).subscribe((response: any) => {
      this.vehiclelst = response;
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
  editfirm(FirmID: number) {
    this.router.navigate(['vehicledetailsedit'], { queryParams: { firmregId: FirmID } });
  }
  retrieveRegistraiondetails() {
    var unitid = this.authService.getUser().unitId;;
    this.registrationService.getDetailsByUnitID(unitid).subscribe((response: any) => {
      this.regdetails = response;
    });
  }
  vehicleStatus(RegistraionData: VehicleDetailsModel, status: string) {
    var vehiclStatus = status == "0" ? true : false;
    this.registrationService.updatVehicleStatus(Number(RegistraionData.vehicleRegId), vehiclStatus).subscribe((response: any) => {
      RegistraionData.status = status == "0" ? "1" : "0";
      this.rerender();

    });
  }
  GetTypeofVehicle(regId: number) {
    for (const data of this.regdetails) {
      if (data.vehicleRegId == regId) {
        return data.vehicleType;
      }
    }
    return '';
  }

  GetRegValidity(regId: number) {
    for (const data of this.regdetails) {
      if (data.vehicleRegId == regId) {
        return data.manufactureDate;
      }
    }
    return '';
  }
  GetUnitCode(unitId: number) {
    for (const org of this.organizationUnits) {
      if (org.orgId == unitId) {
        return org.orgCode;
      }
    }
    return "";
  }
  // VehicletypeMaters() {
  //   this.vehiclemasterServices.getallVehicleMasterss().subscribe((masterlst: VehicleMasterModel[]) => {
  //     masterlst.forEach(data => {
  //       if (data.status == true) {
  //         this.vehiclemasterlst.push(data);
  //       }
  //     });

  //   });
  // }
  // GetVehicleTypeName(TypeID: number) {
  //   for (const data of this.vehiclemasterlst) {
  //     if (data.vehicleTypeID == TypeID) {
  //       return data.vehicleType;
  //     }
  //   }
  //   return '';
  // }
}
