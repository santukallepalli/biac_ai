import { Component, OnInit, ViewChild } from '@angular/core';

import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { Router, ActivatedRoute } from '@angular/router';
import { VehicleRegistrationService } from '../../../vehicle/services/vehicleregistration.service';
import { MessageService } from 'primeng/api';
import { PassServices } from '../../services/passgeneration.services';
import { PassModel, PassListModel, PassGenerationlistModel } from '../../models/passgeneration.model';
import { AuthService } from '../../../auth.service';
import { Organization } from 'src/app/admin/models/organization.model';
import { OrganizationService } from 'src/app/admin/organization.service';
import { FirmRegistrationModel } from '../../../vendor/models/firmregistration.model'
import { FirmRegistrationService } from '../../../vendor/services/firmregistration.service';
import { ParameterService } from '../../../admin/parameter.service';
import { Parameter } from '../../../admin/models/parameter.model';
import { VendorDriverModel } from '../../../vendor/models/vendordriver.model';
import { VendorDriverService } from '../../../vendor/services/vendordriver.services';
import { VendorSupervisorModel } from '../../../vendor/models/vendorsupervisor.model';
import { VendorSupervisorService } from '../../../vendor/services/vendorsupervisor.services';
import { VendorworkerModel } from '../../../vendor/models/vendorworker.model';
import { VendorWorkerService } from '../../../vendor/services/vendorworker.services';
import { VehicleOthersModel } from '../../../vehicle/models/vehicleothers.model';
import { VehicleOthersService } from '../../../vehicle/services/vehicleothers.services';
import { VehicleRegistration } from '../../../vehicle/models/vehicleregistration.model';


@Component({
  selector: 'app-passgeneration-list',
  templateUrl: './passgeneration-list.component.html',
  styleUrls: ['./passgeneration-list.component.css']
})
export class PassgenerationListComponent implements OnInit {
  organizationUnits: Array<Organization>;
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject(); unitId = ''; status = "All"; remarks = "";
  closeResult: string;
  currentDate = new Date();
  departments: Array<Parameter> = [];
  vehiclereglst: VehicleRegistration[] = [];
  passgenlist: Array<PassGenerationlistModel> = []; passFor = 0;
  passmodeldata: PassModel;
  vehicleotherslist: VehicleOthersModel[] = [];
  labourpasslst: PassModel[] = []; PassId = 0; isActive = true; submission = "Not Applied"; rejectedRemarks = "";
  selectedPhoto: File; isselectedPhoto = false; photourl = ""; savebutton = false;
  workerlst: VendorworkerModel[] = []; supervisorlist: VendorSupervisorModel[] = []; driverlst: VendorDriverModel[] = [];
  firmregdetails: FirmRegistrationModel[] = [];
  vendorId = ''; reglist: VehicleRegistration[] = []; passfromdate = ""; passtodate = "";
  constructor(private orgService: OrganizationService, private messageService: MessageService, private modalService: NgbModal, private authService: AuthService, private PassService: PassServices, private parameterService: ParameterService, private vendorsuperService: VendorSupervisorService, private vendorDriverservices: VendorDriverService, private vendorworkerservices: VendorWorkerService, private firmegSerive: FirmRegistrationService, private vehicleotherServices: VehicleOthersService, private vehicleRegService: VehicleRegistrationService) {
    this.unitId = this.authService.getUser().unitId;
  }
  ngOnInit() {
    // this.PassforChange();
    this.getOrganizationUnitlist();
    //this.vendorlst();
    this.getDepartments();
    this.retrievefirmregdetails();
    this.PassService.PassCreatedObservable.subscribe((resp: boolean) => {
      if (resp) {
        this.PassforChange();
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

  changeStatusFilter(event) {
    this.status = event.currentTarget.value;
    this.PassforChange();
  }
  vendorlst() {
    if (this.passFor == 1) {
      this.vendorworkerservices.getByVendorId(Number(this.vendorId)).subscribe((vendor: VendorworkerModel[]) => {
        this.workerlst = vendor;
        this.PassforChange();
      });
    }
    if (this.passFor == 2) {
      this.vendorsuperService.getByVendorId(Number(this.vendorId)).subscribe((response: VendorSupervisorModel[]) => {
        this.supervisorlist = response;
        this.PassforChange();
      });
    }
    if (this.passFor == 3) {
      this.vendorDriverservices.getByVendorId(Number(this.vendorId)).subscribe((response: VendorDriverModel[]) => {
        this.driverlst = response;
        this.PassforChange();
      });
    }
    this.vehicleotherServices.getDetailsByVendorId(Number(this.vendorId)).subscribe((response: VehicleOthersModel[]) => {
      this.vehicleotherslist = response;
      this.vehicleRegService.getDetailsByVendorId(Number(this.vendorId)).subscribe((regData: VehicleRegistration[]) => {
        this.reglist = regData;
        this.PassforChange();
      })
    });
  }
  PassforChange() {
    if (this.status == "All" && this.passFor) {
      this.PassService.getallNamesPass(String(this.passFor), Number(this.unitId), Number(this.vendorId)).subscribe((response: any) => {
        this.passgenlist = response;
        this.rerender();
      });
    }
    else if (this.status == "Pending" && this.passFor) {
      this.PassService.getDetailsBySubmissionAndPassFor(String(this.passFor), this.status, Number(this.unitId), Number(this.vendorId)).subscribe((response: any) => {
        this.passgenlist = response;
        this.rerender();
      });
    }
    else if (this.passFor && (this.status == "Approve" || this.status == "Reject")) {
      this.PassService.getDetailsByApprovedStatusAndPassFor(String(this.passFor), this.status, Number(this.unitId), Number(this.vendorId)).subscribe((response: any) => {
        this.passgenlist = response;
        this.rerender();
      });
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
    }
    else if (this.passFor == 4) {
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
  GetpassStatus(passId: number) {
    if (this.passFor == 1) {
      for (const data of this.workerlst) {
        if (data.contractorWorkerId == passId) {
          return data.status === 'Active';
        }
      }
    }
    else if (this.passFor == 2) {
      for (const data of this.supervisorlist) {
        if (data.contractorSupervisoryId == passId) {
          return data.status === 'Active';
        }
      }
    }
    else if (this.passFor == 3) {
      for (const data of this.driverlst) {
        if (data.contractorDriverId == passId) {
          return data.status === 'Active';
        }
      }
    }
    else if (this.passFor == 4) {
      for (const data of this.vehicleotherslist) {
        if (data.vehicleOthersId == passId) {
          for (const vehreg of this.reglist) {
            if (data.registrationId == vehreg.vehicleRegId) {
              return vehreg.isActive;
            }
          }
        }
      }
    }
    else {
      return true;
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
  getDepartmentName(departmentId: number) {
    for (const data of this.departments) {
      if (data.configId == departmentId) {
        return data.configVal;
      }
    }
    return "";
  }
  showRemarks(content, passgenData: any) {
    this.remarks = passgenData.rejectedRemarks;
    this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
      this.closeResult = `Closed with: ${result}`;

    }, (reason) => {
      this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    });
  }
  Renewalpass(content, passgenData: any) {
    this.PassService.GetRenewValidateDates(String(this.passFor), Number(this.vendorId), Number(passgenData.passId), Number(this.unitId)).subscribe((response: any) => {
      if (response) {
        this.passmodeldata = response[0]
        this.passfromdate = response[0].passValidFromDate;
        this.passtodate = response[0].passValidToDate;
        this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
          this.closeResult = `Closed with: ${result}`;
        }, (reason) => {
          this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
        });
      }
    });
  }
  getperiodOfWork() {
    var months = this.monthDiff(new Date(this.passmodeldata.passValidFromDate), new Date(this.passmodeldata.passValidToDate))
    this.passmodeldata.days = String(months);
  }

  monthDiff(date1, date2) {
    var res = Math.abs(date1 - date2) / 1000;
    var days = Math.floor(res / 86400);
    return days;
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
  SaveRenewal() {

    if (this.CheckTodate(this.passmodeldata.passValidFromDate)) {
      this.passmodeldata.submission = "Pending";
      this.passmodeldata.approvedStatus = "";
      this.passmodeldata.passGenerationId = 0
      this.passmodeldata.approvedStatus = ""; this.savebutton = true;
      this.passmodeldata.unitID = this.authService.getUser().unitId;
      this.passmodeldata.submission = "Unit Pending";
      this.passmodeldata.passId = this.passmodeldata.passId;
      this.passmodeldata.typeOfPass = "Renewal";
      this.passmodeldata.unitApproval = "";
      //this.passmodeldata.barCodeId = "";

      this.PassService.GetBarCodebyPassID(this.passmodeldata.passId, this.passFor).subscribe((response: any) => {
        this.passmodeldata.barCodeId = response + "";
        this.PassService.addPass(this.passmodeldata).subscribe((response: any) => {
          this.PassforChange();
          this.modalService.dismissAll();
          // this.messageService.add({ severity: 'success', summary: 'Applied successfully', detail: '', sticky: false });
        });
      },
        err => {
          this.messageService.add({ severity: 'error', summary: 'This Pass not exist', detail: '', sticky: false });
          // check error status code is 500, if so, do some action
        });
    }
    else {
      alert("This Pass already existing in between dates");
    }
  }
  CheckTodate(Selpassdate: string) {

    var currentfromoDate = new Date(this.passfromdate);
    currentfromoDate.setHours(0, 0, 0, 0);
    var currenttoDate = new Date(this.passtodate);
    currenttoDate.setHours(0, 0, 0, 0);
    var selDate = new Date(Selpassdate);
    currenttoDate.setHours(0, 0, 0, 0);
    if (selDate > currenttoDate) {
      return true;
    } else {
      return false;
    }
  }

}

