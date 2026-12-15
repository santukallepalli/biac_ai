import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { VehicleOthersModel, VehicleOthersApplyModel } from '../models/vehicleothers.model';
import { VehicleOthersService } from '../services/vehicleothers.services';
import { FirmRegistrationService } from '../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../vendor/models/firmregistration.model';
import { AuthService } from '../../auth.service';
import { VehicleRegistrationModel } from '../models/vehicleregistration.model';
import { VehicleRegistrationService } from '../services/vehicleregistration.service';
import { Router, ActivatedRoute } from '@angular/router';
import { PassServices } from '../../pass/services/passgeneration.services';
import { PassModel, PassListModel, PassGenerationlistModel } from '../../pass/models/passgeneration.model';
import { MessageService } from 'primeng/api';
@Component({
  selector: 'app-vehicleapplypass',
  templateUrl: './vehicleapplypass.component.html',
  styleUrls: ['./vehicleapplypass.component.css']
})
export class VehicleapplypassComponent implements OnInit {

  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  othersdetails: Array<VehicleOthersApplyModel>;
  firmReglst: FirmRegistrationModel[] = [];
  dtTrigger: Subject<any> = new Subject();
  regdetails: Array<VehicleRegistrationModel>;
  vendorId = 0; passlistmodel: PassModel[] = [];
  constructor(private router: Router, private route: ActivatedRoute, private messageService: MessageService, private registrationService: VehicleRegistrationService, private vehicleotherServices: VehicleOthersService, private firmegSerive: FirmRegistrationService, private authService: AuthService, private passservice: PassServices) {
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
          title: 'Vehicle Apply Pass',
          filename: 'VehicleApplyPass',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7]
          },
          text: '<i class="fa fa-file-pdf-o"></i> ',
          orientation: 'landscape',
          titleAttr: 'Pdf'

        }, {
          extend: 'excel',
          title: 'Vehicle Apply Pass',
          filename: 'VehicleApplyPass',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7]
          }, text: '<i class="fa fa-file-excel-o"></i> ',
          titleAttr: 'Excel'
        }]
      };
  }
  retrieveOtherdetails() {
    var unitID = this.authService.getUser().unitId; this.othersdetails = []; this.passlistmodel = [];
    this.vehicleotherServices.getDetailsByVendorId(this.vendorId).subscribe((otherslst: VehicleOthersModel[]) => {
      this.passservice.getpassesByFirmId(String(4), this.vendorId).subscribe((passlst: PassModel[]) => {
        this.passlistmodel = passlst;
        otherslst.forEach(vendordata => {
          var editflag = true, selectshow = false; var passGenerationId = 0;
          for (const passdata of passlst) {
            if (passdata.passId == vendordata.vehicleOthersId && passdata.unitID != unitID && passdata.approvedStatus == 'Approve') {
              selectshow = true;
              passGenerationId = passdata.passGenerationId;
            } else if (passdata.passId == vendordata.vehicleOthersId && passdata.unitID == unitID) {
              selectshow = false;
              break;
            }
          }
          editflag = vendordata.unitID == unitID ? false : true;
          this.othersdetails.push({ passGenerationId: passGenerationId, vehicleOthersId: vendordata.vehicleOthersId, registrationId: vendordata.registrationId, driverName: vendordata.driverName, driverIdentityType: vendordata.driverIdentityType, driverIdentityNo: vendordata.driverIdentityNo, driverPhoneNo: vendordata.driverPhoneNo, optingDriverName: vendordata.optingDriverName, optingDriverIdentityNo: vendordata.optingDriverIdentityNo, unitID: vendordata.unitID, vendorId: vendordata.vendorId, status: vendordata.status, remarks: vendordata.remarks, vehicleFor: vendordata.vehicleFor, optingDriverIdentityType: vendordata.optingDriverIdentityType, optingDriverPhoneNo: vendordata.optingDriverPhoneNo, selected: false, editShow: editflag, showselectOption: selectshow });
        });
      });
    });
  }
  retrieveRegistraiondetails() {
    var unitid = this.authService.getUser().unitId;
    this.registrationService.getDetailsByVendorId(this.vendorId).subscribe((response: any) => {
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
  ApplyPass(pass: PassModel) {
    this.passlistmodel.forEach(data => {
      if (pass.passGenerationId == data.passGenerationId) {
        data.passGenerationId = 0;
        data.submission = "";
        data.approvedStatus = "";
        data.unitID = this.authService.getUser().unitId;
        data.typeOfPass = "New";
        data.unitApproval="";
        this.passservice.GetBarCodebyPassID(data.passId, 4).subscribe((response: any) => {
          data.barCodeId = response + "";
          this.passservice.addPass(data).subscribe((response: any) => {
            this.messageService.add({ severity: 'success', summary: 'Applied successfully', detail: '', sticky: false });
            this.retrieveOtherdetails();
          });
        });
        
      }
    });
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

