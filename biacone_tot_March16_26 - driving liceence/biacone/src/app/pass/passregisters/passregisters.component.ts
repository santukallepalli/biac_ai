import { Component, OnInit, ViewChild } from '@angular/core';

import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { Router, ActivatedRoute } from '@angular/router';
import { VehicleRegistrationService } from '../../vehicle/services/vehicleregistration.service';
import { MessageService } from 'primeng/api';
import { PassServices } from '../services/passgeneration.services';
import { PassModel, PassListModel, PassGenerationlistModel } from '../models/passgeneration.model';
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
import { VehicleRegistration } from '../../vehicle/models/vehicleregistration.model';
@Component({
  selector: 'app-passregisters',
  templateUrl: './passregisters.component.html',
  styleUrls: ['./passregisters.component.css']
})
export class PassregistersComponent implements OnInit {

  organizationUnits: Array<Organization>;
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject(); unitId = ''; status = "All"; remarks = "";
  closeResult: string;
  currentDate = new Date();
  departments: Array<Parameter> = [];
  passgenlist: Array<PassGenerationlistModel> = []; passFor = 0;
  labourpasslst: PassModel[] = []; PassId = 0; isActive = true; submission = "Not Applied"; rejectedRemarks = "";
  selectedPhoto: File; isselectedPhoto = false; photourl = ""; savebutton = false;
  workerlst: VendorworkerModel[] = []; supervisorlist: VendorSupervisorModel[] = []; driverlst: VendorDriverModel[] = [];
  firmregdetails: FirmRegistrationModel[] = []; vendorId = ''; passGenerationData: any;
  vehicleotherslist:VehicleOthersModel[]=[];reglist: VehicleRegistration[] = [];
  constructor(private orgService: OrganizationService, private authService: AuthService, private modalService: NgbModal, private PassService: PassServices, private parameterService: ParameterService, private vendorsuperService: VendorSupervisorService, private vendorDriverservices: VendorDriverService, private vendorworkerservices: VendorWorkerService, private firmegSerive: FirmRegistrationService, private messageService: MessageService,private vehicleotherServices: VehicleOthersService,private vehicleRegService: VehicleRegistrationService) {
    // this.unitId = this.authService.getUser().unitId;
  }
  ngOnInit() {
    // this.PassforChange();
    this.getOrganizationUnitlist();
    this.vendorlst();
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
    this.vendorworkerservices.getallVendorWorker().subscribe((vendor: VendorworkerModel[]) => {
      this.workerlst = vendor;
      // this.PassforChange();
    });
    this.vendorsuperService.getallVendorSupervisor().subscribe((response: VendorSupervisorModel[]) => {
      this.supervisorlist = response;
      //  this.PassforChange();
    });
    this.vendorDriverservices.getallVendorDriver().subscribe((response: VendorDriverModel[]) => {
      this.driverlst = response;
      // this.PassforChange();
    });
    this.vehicleotherServices.getallVehicleOthers().subscribe((response: VehicleOthersModel[]) => {
      this.vehicleotherslist = response;
      this.vehicleRegService.getallVehicleregistrations().subscribe((regData: VehicleRegistration[]) => {
        this.reglist = regData;console.log(regData);
        this.PassforChange();
      })
      // this.PassforChange();
    });
  }
  PassforChange() {
    if (this.status == "All" && this.passFor) {
      if (this.vendorId && this.unitId == "") {
        this.PassService.getByPassFor(String(this.passFor), Number(this.vendorId)).subscribe((response: any) => {
          this.passgenlist = response.filter(x=>this.PassValidStatus(x)=="Active");
          this.rerender();
        });
      } else if (this.vendorId && this.unitId) {
        this.PassService.getallNamesPass(String(this.passFor), Number(this.unitId), Number(this.vendorId)).subscribe((response: any) => {
          this.passgenlist = response.filter(x=>this.PassValidStatus(x)=="Active");
          this.rerender();
        });
      } else {
        this.PassService.getDetailsByPassFor(String(this.passFor)).subscribe((response: any) => {
          this.passgenlist = response.filter(x=>this.PassValidStatus(x)=="Active");
          this.rerender();
        });
      }
    }
    else if (this.status == "Pending" && this.passFor) {
      if (this.vendorId && this.unitId == "") {
        this.PassService.getDetailsByVendorIdSubmission(String(this.passFor), 'Security Pending', Number(this.vendorId)).subscribe((response: any) => {
          this.passgenlist = response.filter(x=>this.PassValidStatus(x)=="Active");
          this.rerender();
        });
      } else if (this.vendorId && this.unitId) {
        this.PassService.getDetailsBySubmissionAndPassFor(String(this.passFor), 'Security Pending', Number(this.unitId), Number(this.vendorId)).subscribe((response: any) => {
          this.passgenlist = response.filter(x=>this.PassValidStatus(x)=="Active");
          this.rerender();
        });
      } else {
        this.PassService.getDetailsByPassForSubmission(String(this.passFor), 'Security Pending').subscribe((response: any) => {
          this.passgenlist = response.filter(x=>this.PassValidStatus(x)=="Active");
          this.rerender();
        });
      }

    }
    else if (this.passFor && (this.status == "Approve" || this.status == "Reject")) {
      if (this.vendorId && this.unitId == "") {
        this.PassService.getDetailsByApprovedStatusAndVendorId(String(this.passFor), this.status, Number(this.vendorId)).subscribe((response: any) => {
          this.passgenlist = response.filter(x=>this.PassValidStatus(x)=="Active");
          this.rerender();
        });
      } else if (this.vendorId && this.unitId) {
        this.PassService.getDetailsByApprovedStatusAndPassFor(String(this.passFor), this.status, Number(this.unitId), Number(this.vendorId)).subscribe((response: any) => {
          this.passgenlist = response.filter(x=>this.PassValidStatus(x)=="Active");
          this.rerender();
        });
      } else {
        this.PassService.getDetailsByPassForStatus(String(this.passFor), this.status).subscribe((response: any) => {
          this.passgenlist = response.filter(x=>this.PassValidStatus(x)=="Active");
          this.rerender();
        });
      }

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
  GetUnitCode(unitID: number) {
    for (const org of this.organizationUnits) {
      if (org.orgId == unitID) {
        return org.orgCode;
      }
    }
    return "";
  }
  getDepartmentName(departmentId: number) {
    for (const data of this.departments) {
      if (data.configId == departmentId) {
        return data.configVal;
      }
    }
    return "";
  }
  StatusUpdate(passgenData: any, status: string) {
    this.passGenerationData = passgenData;
    if (status == "Approve") {
      passgenData.approvedStatus = status;
      passgenData.submission = "Submitted";
      if (passgenData.barCodeId == null || passgenData.barCodeId == "") {
        passgenData.barCodeId = this.getRandombarCode(6);
      }
      this.PassService.addPass(passgenData).subscribe((response: any) => {
        this.vendorlst();
        this.messageService.add({ severity: 'success', summary: 'Approved successfully.', detail: '', sticky: false });
      });
    }
  }
  StatusReject(content, passgenData: any) {
    this.passGenerationData = passgenData;
    this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
      this.closeResult = `Closed with: ${result}`;

    }, (reason) => {
      this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    });
  }
  getRandombarCode(length) {
    var randomChars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
    var result = '';
    for (var i = 0; i < length; i++) {
      result += randomChars.charAt(Math.floor(Math.random() * randomChars.length));
    }
    return result;
  }
  RejectReason() {
    if (this.remarks) {
      this.passGenerationData.approvedStatus = 'Reject';
      this.passGenerationData.submission = "Submitted";
      this.passGenerationData.rejectedRemarks = this.remarks;
      this.PassService.addPass(this.passGenerationData).subscribe((response: any) => {
        this.remarks = "";
        this.modalService.dismissAll();
        this.vendorlst();
        this.messageService.add({ severity: 'success', summary: 'Rejected successfully.', detail: '', sticky: false });
      });
    } else {
      this.messageService.add({ severity: 'error', summary: 'Please enter remarks', detail: '', sticky: false });
    }
  }
  getDetails(content, passgenData: PassModel) {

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
  getfirmName(){
    for (const firm of this.firmregdetails) {
      if (firm.contractorId == Number(this.vendorId)) {
        return firm.firmName; 
      }
    }
  }
}



