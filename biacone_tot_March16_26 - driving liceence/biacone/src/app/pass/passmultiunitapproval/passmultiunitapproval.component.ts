import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VehicleRegistration } from '../../vehicle/models/vehicleregistration.model';

import { VehicleRegistrationService } from '../../vehicle/services/vehicleregistration.service';
import { MessageService } from 'primeng/api';
import { PassServices } from '../services/passgeneration.services';
import { PassModel, PassGenListModel } from '../models/passgeneration.model';
import { Router, ActivatedRoute } from '@angular/router';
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
import { SecurityclearanceService } from '../../vendor/services/securityclearance.service';
import { securityclearanceModel } from '../../vendor/models/securityclearance.model'
@Component({
  selector: 'app-passmultiunitapproval',
  templateUrl: './passmultiunitapproval.component.html',
  styleUrls: ['./passmultiunitapproval.component.css']
})
export class PassmultiunitapprovalComponent implements OnInit {
  PassForm: FormGroup;
  firmregdetails: FirmRegistrationModel[] = [];
  @Input() action: string;
  @Output() visitorType = new EventEmitter();
  @Input() disabled = false;
  submitted = false; requiredmsg = false;

  vehiclereglst: VehicleRegistration[] = []; currentDate = new Date();
  organizationUnits: Array<Organization>; departments: Array<Parameter> = [];
  passlist: Array<PassGenListModel> = [];
  passgenlst: PassModel[] = []; PassId = 0; isActive = true; status = ""; submission = "Not Applied"; rejectedRemarks = "";
  selectedPhoto: File; isselectedPhoto = false; photourl = ""; savebutton = false;
  constructor(private router: Router, private vendorsuperService: VendorSupervisorService, private vendorDriverservices: VendorDriverService, private vendorworkerservices: VendorWorkerService, private route: ActivatedRoute, private parameterService: ParameterService, private fb: FormBuilder, private orgService: OrganizationService, private PassService: PassServices, private registrationService: VehicleRegistrationService, private messageService: MessageService, private authService: AuthService, private firmegSerive: FirmRegistrationService) {
    this.createForm();

  }
  ngOnInit() {
    this.getOrganizationUnitlist();
    this.retrieveRegistraiondetails();
    this.retrievefirmregdetails();
    this.getDepartments();

  }
  onselectedPhoto(event) {
    if (event.target.files.length > 0) {
      this.selectedPhoto = event.target.files[0];
    }
  }
  getpassesList() {
    var passforval = this.PassForm.value.passFor;
    var firmID = this.PassForm.value.vendorId;
    var unitID = this.authService.getUser().unitId; this.passlist = []; this.passgenlst = [];
    if (passforval == 1 && firmID != '') {
      this.vendorworkerservices.getByVendorId(firmID).subscribe((response: VendorworkerModel[]) => {
        this.PassService.getpassesByFirmId(String(passforval), Number(firmID)).subscribe((passes: PassModel[]) => {
          for (const data of response) {
            var passflag = false; var passgenId = 0;
            for (const pa of passes) {
              if (pa.passId == data.contractorWorkerId && pa.approvedStatus == 'Approve' && pa.unitID != unitID) {
                passflag = true;
                this.passgenlst.push(pa); passgenId = pa.passGenerationId;
              }
            }
            if (passflag == true && data.status == 'Active') {
              this.passlist.push({ passGenerationId: passgenId, passId: data.contractorWorkerId, selected: false, name: data.nameOfWorker, village: data.village, vehicleno: data.vehicleNo, Idproof: data.iDProofNo, phoneno: data.contactNo, photo: data.photo, remarks: data.remarks });
            }
          };
        });

        
      });
    } else if (passforval == 2 && firmID != '') {
      this.vendorsuperService.getByVendorId(firmID).subscribe((response: VendorSupervisorModel[]) => {
        this.PassService.getpassesByFirmId(String(passforval), Number(firmID)).subscribe((passes: PassModel[]) => {
          for (const data of response) {
            var passflag = false; var passgenId = 0;
            for (const pa of passes) {
              if (pa.passId == data.contractorSupervisoryId && pa.approvedStatus == 'Approve' && pa.unitID != unitID) {
                passflag = true; passgenId = pa.passGenerationId;
                this.passgenlst.push(pa);
              }
            }
            if (passflag == true && data.status == 'Active') {
              this.passlist.push({ passGenerationId: passgenId, passId: data.contractorSupervisoryId, selected: false, name: data.nameOfSupervisor, village: data.village, vehicleno: data.personalVehicleRegNo, Idproof: data.iDProofNo, phoneno: data.contactNo, photo: data.photo, remarks: data.remarks });
            }
          };
        });
      });
    } else if (passforval == 3 && firmID != '') {
      this.vendorDriverservices.getByVendorId(firmID).subscribe((response: VendorDriverModel[]) => {
        this.PassService.getpassesByFirmId(String(passforval), Number(firmID)).subscribe((passes: PassModel[]) => {
          for (const data of response) {
            var passflag = false; var passgenId = 0;
            for (const pa of passes) {
              if (pa.passId == data.contractorDriverId && pa.approvedStatus == 'Approve' && pa.unitID != unitID) {
                passflag = true; passgenId = pa.passGenerationId;
                this.passgenlst.push(pa);
              }
            }
            if (passflag == true && data.status == 'Active') {
              this.passlist.push({ passGenerationId: passgenId, passId: data.contractorDriverId, selected: false, name: data.driverName, village: data.village, vehicleno: data.vehicleNo, Idproof: data.iDProofNo, phoneno: data.contactNo, photo: data.photo, remarks: data.remarks });
            }
          };
        });
      });
    }
  }
  getperiodOfWork() {
    var months = this.monthDiff(new Date(this.PassForm.value.passValidFromDate), new Date(this.PassForm.value.passValidToDate))
    this.PassForm.get('days').setValue(months);
  }
  monthDiff(date1, date2) {
    var res = Math.abs(date1 - date2) / 1000;
    var days = Math.floor(res / 86400);
    return days;
  }

  getDepartments() {
    this.parameterService.getDepartments().subscribe((response: [any]) => {
      
      this.departments = response;
    });
  }
  createForm() {

    this.PassForm = this.fb.group({
      vendorId: ['', Validators.required],
      passFor: ['', Validators.required],
    });

    if (this.PassForm.valid) {
      this.disabled = true;
    }

  }

  getOrganizationUnitlist() {
    // console.log('getOrganizationUnits');
    this.orgService.getOrganizationUnits().subscribe((response: any) => {
      this.organizationUnits = response;
    });
  }
  retrieveRegistraiondetails() {
    var unitid = this.authService.getUser().unitId;;
    this.registrationService.getDetailsByUnitID(unitid).subscribe((response: any) => {
      this.vehiclereglst = response;

    });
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
  Applypass() {
    if (this.PassForm.valid) {
      var selectedcount = 0, passcount = 0;
      this.passlist.forEach(data => {
        if (data.selected) {
          selectedcount++;
        }
      });
      this.passlist.forEach(data => {
        this.passgenlst.forEach(pass => {
          if (data.selected && data.passGenerationId == pass.passGenerationId) {
            pass.passGenerationId = 0;
            pass.unitID = this.authService.getUser().unitId;
            this.PassService.addPass(pass).subscribe((response: any) => {
              passcount++;
              if (passcount == selectedcount) {
                this.passlist = []; this.savebutton = false;
                this.messageService.add({ severity: 'success', summary: 'Applied successfully', detail: '', sticky: false });
              }
              
            });
          };
        })

      });
    } else {
      this.messageService.add({ severity: 'error', summary: 'Please enter all fields ', detail: '', sticky: false });
    }
  }
  SavePassRequest() {
    if (this.PassForm.valid) {
    }

  }
  ApplyPassRequest() {


  }
  ClearPassRequest() {

  }
  AddPass() {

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

