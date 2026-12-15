import { Component, OnInit, ViewChild, ViewChildren } from '@angular/core';

import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { Router, ActivatedRoute } from '@angular/router';
import { VehicleRegistrationService } from '../../vehicle/services/vehicleregistration.service';
import { MessageService } from 'primeng/api';
import { PassServices } from '../services/passgeneration.services';
import { PassModel, PassListModel, PassGenerationlistModel, PassGenerationScheduleModel, PassTransactionModel, PassBarCodeModel } from '../models/passgeneration.model';
import { AuthService } from '../../auth.service';
import { Organization } from 'src/app/admin/models/organization.model';
import { OrganizationService } from 'src/app/admin/organization.service';
import { FirmRegistrationModel } from '../../vendor/models/firmregistration.model'
import { FirmRegistrationService } from '../../vendor/services/firmregistration.service';
import { ParameterService } from '../../admin/parameter.service';
import { Parameter } from '../../admin/models/parameter.model';
import { VendorDriverModel } from '../../vendor/models/vendordriver.model';
import { VendorDriverService } from '../../vendor/services/vendordriver.services';
import { VendorSupervisorModel } from '../../vendor/models/vendorsupervisor.model';
import { VendorSupervisorService } from '../../vendor/services/vendorsupervisor.services';
import { VendorworkerModel } from '../../vendor/models/vendorworker.model';
import { VendorWorkerService } from '../../vendor/services/vendorworker.services';
import { VehicleOthersModel } from '../../vehicle/models/vehicleothers.model';
import { VehicleOthersService } from '../../vehicle/services/vehicleothers.services';
import { VehicleRegistrationModel } from '../../vehicle/models/vehicleregistration.model';
import { VehicleRegistration } from '../../vehicle/models/vehicleregistration.model';

@Component({
  selector: 'app-passunitsecurity-barcode',
  templateUrl: './passunitsecurity-barcode.component.html',
  styleUrls: ['./passunitsecurity-barcode.component.css']
})
export class PassunitsecurityBarcodeComponent implements OnInit {

  organizationUnits: Array<Organization>;
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject(); unitId = ''; status = "All"; remarks = "";
  closeResult: string;
  currentDate = new Date();
  departments: Array<Parameter> = [];
  passgenlist: Array<PassBarCodeModel> = []; passFor = 0;
  labourpasslst: PassModel[] = []; PassId = 0; isActive = true; submission = "Not Applied"; rejectedRemarks = "";
  selectedPhoto: File; isselectedPhoto = false; photourl = ""; savebutton = false;
  workerlst: VendorworkerModel[] = []; supervisorlist: VendorSupervisorModel[] = []; driverlst: VendorDriverModel[] = [];
  firmregdetails: FirmRegistrationModel[] = []; vendorId = ''; passGenerationData = new PassBarCodeModel(); idproofNo = ""; vehicleNo = "";
  username = ""; photo = ""; designation = "";
  passGenSheduleModel = new PassGenerationScheduleModel();
  vehicleotherslist: VehicleOthersModel[] = [];
  regdetails: Array<VehicleRegistrationModel>; reglist: VehicleRegistration[] = [];
  passBarCode: string = "";
  @ViewChildren('barcode') vc;
  constructor(private orgService: OrganizationService, private authService: AuthService, private modalService: NgbModal, private PassService: PassServices, private parameterService: ParameterService, private vendorsuperService: VendorSupervisorService, private vendorDriverservices: VendorDriverService, private vendorworkerservices: VendorWorkerService, private firmegSerive: FirmRegistrationService, private messageService: MessageService, private vehicleotherServices: VehicleOthersService, private vehicleRegService: VehicleRegistrationService) {
    this.unitId = this.authService.getUser().unitId;
  }
  ngOnInit() {
    // this.PassforChange();
    this.getOrganizationUnitlist();
    //this.vendorlst();
    this.getDepartments();
    this.retrievefirmregdetails();
    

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
          title: 'Passes',
          filename: 'Passes',
          exportOptions: {
            // columns: [0, 1, 2, 3, 4, 5, 6, 7]
          },
          text: '<i class="fa fa-file-pdf-o"></i> ',
          orientation: 'landscape',
          titleAttr: 'Pdf'

        }, {
          extend: 'excel',
          title: 'Passes',
          filename: 'Passes',
          exportOptions: {
            // columns: [0, 1, 2, 3, 4, 5, 6, 7]
          },
          text: '<i class="fa fa-file-excel-o"></i> ',
          titleAttr: 'Excel'
        }]


    };
  }
  // retrivelabourrqestlst() {
  //   this.PassService.getallNamesPass(String(this.passFor)).subscribe((response: any) => {
  //     this.passgenlist = response;
  //     this.rerender();

  //   });
  // }
  ngOnDestroy(): void {
    // Do not forget to unsubscribe the event
    this.dtTrigger.unsubscribe();
  }
  ngAfterViewInit(): void {
    this.vc.first.nativeElement.focus();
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
    this.orgService.getOrganizationUnits().subscribe((response: any) => {
      this.organizationUnits = response;
    });
  }

  
  PassforChange() {
    if (this.passBarCode.length>1) {
      this.PassService.GetPassforBarCode(null, this.passBarCode).subscribe((response: any) => {
        this.passgenlist = response;
        this.rerender();
      });
    }
    else{
      this.passgenlist = [];
    }
  }
  retrievefirmregdetails() {
    this.firmegSerive.getallfirmregistration().subscribe((response: FirmRegistrationModel[]) => {
      response.forEach(data => {
        if (data.status == 'Approve') {
          this.firmregdetails.push(data);
        }
      });

    });
  }
  getDepartments() {
    this.parameterService.getDepartments().subscribe((response: [any]) => {
      
      this.departments = response;
    });
  }
  GetpassUsername(passId: number) {

    if (this.passFor == 1) {
      for (const data of this.workerlst) {
        if (data.contractorWorkerId == passId) {
          return data.nameOfWorker;
        }
      }
    }
    else if (this.passFor == 2) {
      for (const data of this.supervisorlist) {
        if (data.contractorSupervisoryId == passId) {
          return data.nameOfSupervisor;
        }
      }
    }
    else if (this.passFor == 3) {
      for (const data of this.driverlst) {
        if (data.contractorDriverId == passId) {
          return data.driverName;
        }
      }
    } else if (this.passFor == 4) {
      for (const data of this.vehicleotherslist) {
        if (data.vehicleOthersId == passId) {
          for (const vehreg of this.reglist) {
            if (data.registrationId == vehreg.vehicleRegId) {
              return vehreg.vehicleRegNo;
            }
          }
        }
      }
    }
    else {
      return "";
    }
  }
  getDepartmentName(departmentId: number) {
    for (const data of this.departments) {
      if (data.configId == departmentId) {
        return data.configVal;
      }
    }
    return "";
  }

  showdetails(content, passgenData: any) {
    this.passGenerationData = passgenData;
    this.GetpassUser(); this.passGenSheduleModel = new PassGenerationScheduleModel();
    this.PassService.getPassGenerationSchedule(this.passGenerationData.passGenerationId).subscribe((response: PassGenerationScheduleModel[]) => {
      if (response.length > 0) {
        this.passGenSheduleModel = response[0];
      }
      this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
        this.closeResult = `Closed with: ${result}`;

      }, (reason) => {
        this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
      });
    });

  }
  splittimefun(timeval: string) {
    var time = "";
    if (timeval != null && timeval != "") {

      var splittotime = timeval.split(":");
      time = splittotime[0] + ":" + splittotime[1];
    }
    return time;
  }
  getfirmRegName(firmID: number) {
    for (const firmval of this.firmregdetails) {
      if (firmval.contractorId == firmID) {
        return firmval.firmName;
      }
    }
    return "";
  }
  GetpassUser() {
    this.username = this.passGenerationData.name; this.photo = this.passGenerationData.photo;
    this.idproofNo = this.passGenerationData.iDProofNo;
    this.vehicleNo = this.passGenerationData.vehicleNo;
    this.designation = "";
  }
  getVehicleNo(RegId: number) {
    for (const regData of this.reglist) {
      if (regData.vehicleRegId == RegId) {
        return regData.vehicleRegNo;
      }
    }
    return "";
  }
  private getDismissReason(reason: any): string {
    if (reason === ModalDismissReasons.ESC) {
      return 'by pressing ESC';
    } else if (reason === ModalDismissReasons.BACKDROP_CLICK) {
      return 'by clicking on a backdrop';
    } else {
      return `with: ${reason}`;
    }

  }
  getOrganization(OrgId: number): string {

    for (const org of this.organizationUnits) {
      if (org.orgId == OrgId) {
        return org.orgCode;
      }
    }
    return '';
  }
  unitStatusUpdate(passId: number, passGenerationScheduleId: number, unitStatus: string) {
    this.PassService.unitStatusUpdate(passGenerationScheduleId, unitStatus).subscribe((response: any) => {
      const Passtrans = new PassTransactionModel();
      var statusdate = new Date();
      Passtrans.passTransactionId = 0;
      Passtrans.passId = passId;
      Passtrans.date = new Date() + "";
      Passtrans.unitCheckInAndCheckOut = statusdate.getHours() + ":" + statusdate.getMinutes() + ":" + statusdate.getSeconds();
      Passtrans.unitStatus = unitStatus;
      Passtrans.unitID = Number(this.unitId);
      this.PassService.SavePassTransaction(Passtrans).subscribe((response: any) => {
        this.savebutton = false;
      });
    });
  }
  unitCheckInUpdate(passGenShe: PassGenerationScheduleModel) {
    var statusdate = new Date(); this.savebutton = true;
    passGenShe.unitCheckIn = statusdate.getHours() + ":" + statusdate.getMinutes();
    this.PassService.unitCheckInUpdate(passGenShe.passGenerationScheduleId, passGenShe.unitCheckIn).subscribe((response: any) => {
      this.unitStatusUpdate(passGenShe.passGenerationId, passGenShe.passGenerationScheduleId, 'IN')
    });
  }
  unitCheckOut(passGenShe: PassGenerationScheduleModel) {
    var statusdate = new Date(); this.savebutton = true;
    passGenShe.unitCheckOut = statusdate.getHours() + ":" + statusdate.getMinutes();
    this.PassService.unitCheckOut(passGenShe.passGenerationScheduleId, passGenShe.unitCheckOut).subscribe((response: any) => {
      this.unitStatusUpdate(passGenShe.passGenerationId, passGenShe.passGenerationScheduleId, 'OUT')
    });
  }
  PassValidStatus(passgenData: PassModel) {
    var validfrom = Date.parse(passgenData.passValidFromDate);
    var validto = Date.parse(passgenData.passValidToDate);
    if (validto >= Date.parse(Date())) {
      return "Active";
    } else {
      return "InActive"
    }
  }
  GetpassRemarks(passId: number) {
    if (this.passFor == 1) {
      for (const data of this.workerlst) {
        if (data.contractorWorkerId == passId) {
          return data.remarks;
        }
      }
    }
    else if (this.passFor == 2) {
      for (const data of this.supervisorlist) {
        if (data.contractorSupervisoryId == passId) {
          return data.remarks;
        }
      }
    }
    else if (this.passFor == 3) {
      for (const data of this.driverlst) {
        if (data.contractorDriverId == passId) {
          return data.remarks;
        }
      }
    }
    else if (this.passFor == 4) {
      for (const data of this.vehicleotherslist) {
        if (data.vehicleOthersId == passId) {
          for (const vehreg of this.reglist) {
            if (data.registrationId == vehreg.vehicleRegId) {
              return data.remarks;
            }
          }
        }
      }
    }
    else {
      return "";
    }
  }
  getfirmName() {
    for (const firm of this.firmregdetails) {
      if (firm.contractorId == Number(this.vendorId)) {
        return firm.firmName;
      }
    }
  }
  modelClose() {
    this.modalService.dismissAll();
    this.vc.first.nativeElement.focus();
  }
}
