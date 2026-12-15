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
  selector: 'app-passapprovallist',
  templateUrl: './passapprovallist.component.html',
  styleUrls: ['./passapprovallist.component.css']
})
export class PassapprovallistComponent implements OnInit {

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
  vehicleotherslist: VehicleOthersModel[] = []; reglist: VehicleRegistration[] = [];
  constructor(private router: Router, private orgService: OrganizationService, private authService: AuthService, private PassService: PassServices, private parameterService: ParameterService, private vendorsuperService: VendorSupervisorService, private vendorDriverservices: VendorDriverService, private vendorworkerservices: VendorWorkerService, private firmegSerive: FirmRegistrationService, private vehicleotherServices: VehicleOthersService, private vehicleRegService: VehicleRegistrationService) {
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
    if (sessionStorage.getItem("passFor") != null) {
      this.passFor = Number(sessionStorage.getItem("passFor"));
      this.vendorId = sessionStorage.getItem("vendorId");
     sessionStorage.removeItem("passFor");
      sessionStorage.removeItem("vendorId");
      this.vendorlst();
    };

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
      console.log(this.organizationUnits);
      console.log(this.unitId);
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
        //console.log(vendor);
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
      this.vehicleotherServices.getDetailsByVendorId(Number(this.vendorId)).subscribe((response: VehicleOthersModel[]) => {
        this.vehicleotherslist = response;
        this.vehicleRegService.getDetailsByVendorId(Number(this.vendorId)).subscribe((regData: VehicleRegistration[]) => {
          this.reglist = regData;
          this.PassforChange();
        })
      });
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
  PassforChange() {
    if (this.passFor) {
      this.PassService.getDetailsByApprovedStatusAndPassFor(String(this.passFor), 'Approve', Number(this.unitId), Number(this.vendorId)).subscribe((response: any) => {
        this.passgenlist = response.filter(x=>this.PassValidStatus(x)=="Active");
        //console.log(this.passgenlist);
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
    this.parameterService.getDepartments().subscribe((response: any) => {
      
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
  CheckUserStatus(passmodel: any) {

    if (this.passFor == 1) {
      for (const data of this.workerlst) {
        if (data.contractorWorkerId == passmodel.passId) {
          var validstatus=  this.PassValidStatus(passmodel);
          passmodel.selected = data.status == "InActive" || validstatus=="InActive" ? false : true;
          if (passmodel.selected == false) {
            alert("This worker status is InActive");
          }
        }
      }
    }
    else if (this.passFor == 2) {
      for (const data of this.supervisorlist) {
        if (data.contractorSupervisoryId == passmodel.passId) {
          var validstatus=  this.PassValidStatus(passmodel);
          passmodel.selected = data.status == "InActive" || validstatus=="InActive" ? false : true;
          if (passmodel.selected == false) {
            alert("This Supervisor status is InActive");
          }
        }
      }
    }
    else if (this.passFor == 3) {
      for (const data of this.driverlst) {
        if (data.contractorDriverId == passmodel.passId) {
          var validstatus=  this.PassValidStatus(passmodel);
          passmodel.selected = data.status == "InActive" || validstatus=="InActive" ? false : true;
          if (passmodel.selected == false) {
            alert("This Driver status is InActive");
          }
        }
      }
    }
    else if (this.passFor == 4) {
      for (const data of this.vehicleotherslist) {
        if (data.vehicleOthersId == passmodel.passId) {
          for (const vehreg of this.reglist) {
            if (data.registrationId == vehreg.vehicleRegId) {
              var validstatus=  this.PassValidStatus(passmodel);
              passmodel.selected = data.status == "InActive" || validstatus=="InActive" ? false : true;
              if (passmodel.selected == false) {
                alert("This Vehicle status is InActive");
              }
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

  gotopassprint() {
     var selectedids = "";
    this.passgenlist.forEach(data => {
      if (data.selected == true) {
        selectedids += data.passGenerationId + ",";
      }
    });
    if (selectedids) {
      selectedids = selectedids.substring(0, selectedids.length - 1);
      if (this.passFor != 4) {
        this.router.navigate(['passprint'], { queryParams: { passId: selectedids, passFor: this.passFor, vendorId: this.vendorId } });
      }
      else {
        this.router.navigate(['vehiclepassprint'], { queryParams: { passId: selectedids, passFor: this.passFor, vendorId: this.vendorId } });
      }
    }

  }
  
  PassValidStatus(passgenData: any) {
    var validfrom = Date.parse(passgenData.passValidFromDate);
    var validto = Date.parse(passgenData.passValidToDate);
    if (validto >= Date.parse(Date())) {
      return "Active";
    } else {
      return "InActive"
    }
  }

}
