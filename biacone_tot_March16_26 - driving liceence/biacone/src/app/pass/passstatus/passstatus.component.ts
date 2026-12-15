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

@Component({
  selector: 'app-passstatus',
  templateUrl: './passstatus.component.html',
  styleUrls: ['./passstatus.component.css']
})
export class PassstatusComponent implements OnInit {

  organizationUnits: Array<Organization>;
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject(); unitId = ''; status = "All"; remarks = "";
  closeResult: string;
  currentDate = new Date();
  departments: Array<Parameter> = [];
  passgenlist: Array<PassGenerationlistModel> = []; passFor = 0; passgensublist: Array<PassGenerationlistModel> = [];
  subpasslst: PassModel[] = []; PassId = 0; isActive = true; submission = "Not Applied"; rejectedRemarks = "";
  selectedPhoto: File; isselectedPhoto = false; photourl = ""; savebutton = false;
  workerlst: VendorworkerModel[] = []; supervisorlist: VendorSupervisorModel[] = []; driverlst: VendorDriverModel[] = [];
  firmregdetails: FirmRegistrationModel[] = []; vendorId = ''; passGenerationData: any;
  vehicleotherslist: VehicleOthersModel[] = []; fromDate: Date; toDate: Date;
  constructor(private orgService: OrganizationService, private authService: AuthService, private modalService: NgbModal, private PassService: PassServices, private parameterService: ParameterService, private vendorsuperService: VendorSupervisorService, private vendorDriverservices: VendorDriverService, private vendorworkerservices: VendorWorkerService, private firmegSerive: FirmRegistrationService, private messageService: MessageService, private vehicleotherServices: VehicleOthersService) {
    // this.unitId = this.authService.getUser().unitId;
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
        'print',
        {
          extend: 'pdf',
          title: 'Road Tax',
          filename: 'Roadtax',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7]
          }

        }, {
          extend: 'excel',
          title: 'Road Tax',
          filename: 'Roadtax',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7]
          }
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
  GetUnitCode(unitID: number) {
    for (const org of this.organizationUnits) {
      if (org.orgId == unitID) {
        return org.orgCode;
      }
    }
    return "";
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
    if (this.passFor == 4) {
      this.vehicleotherServices.getByUnitIdAndVendorId(Number(this.unitId), Number(this.vendorId)).subscribe((response: VehicleOthersModel[]) => {
        this.vehicleotherslist = response;
        this.PassforChange();
      });
    }
  }
  PassforChange() {
    const fromDate = this.formatDate(this.fromDate);
    const toDate = this.formatDate(this.toDate);
    if (this.status == "All" && this.passFor && fromDate == "NaN-NaN-NaN" && toDate == "NaN-NaN-NaN" && this.unitId) {
      this.PassService.getallNamesPass(String(this.passFor), Number(this.unitId), Number(this.vendorId)).subscribe((response: any) => {
        this.passgenlist = response;
        this.rerender();
      });
    }
    else if (this.status != "All" && this.passFor && fromDate == "NaN-NaN-NaN" && toDate == "NaN-NaN-NaN" && this.unitId) {
      this.PassService.getDetails(String(this.passFor), Number(this.vendorId), this.status, Number(this.unitId)).subscribe((response: any) => {
        this.passgenlist = response;
        this.rerender();
      });
    }
    else if ( this.passFor && fromDate != "NaN-NaN-NaN" && toDate != "NaN-NaN-NaN" && this.unitId) {
      this.PassService.getDetailsByDates(String(this.status),Number(this.vendorId),this.status,Number(this.unitId),fromDate,toDate).subscribe((response: any) => {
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
          return data.driverName;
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
    this.passGenerationData = passgenData;
    this.subpasslst = [];
    this.PassService.getDetailsByPassIdAndVendorId(String(this.passFor), Number(passgenData.passId), Number(this.vendorId)).subscribe((response: PassModel[]) => {
      // response.forEach(data => {
      //   if(data.approvedStatus=='Approve'){
      //     this.subpasslst.push(data);
      //   }
      //});
      this.subpasslst = response;
    });
    this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
      this.closeResult = `Closed with: ${result}`;

    }, (reason) => {
      this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    });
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
  // PassValidStatus(passgenData: PassModel) {
  //   var validfrom = Date.parse(passgenData.passValidFromDate);
  //   var validto = Date.parse(passgenData.passValidToDate);
  //   if (validfrom <= validto) {
  //     return "Active";
  //   } else {
  //     return "InActive"
  //   }
  // }
  PassValidStatus(passgenData: PassModel) {
    var validfrom = Date.parse(passgenData.passValidFromDate);
    var validto = Date.parse(passgenData.passValidToDate);
    if (validto >= Date.parse(Date())) {
      return "Active";
    } else {
      return "InActive"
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

    return [year, month, day].join('-');
  }
}
