import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VehicleRegistration } from '../../../vehicle/models/vehicleregistration.model';

import { VehicleRegistrationService } from '../../../vehicle/services/vehicleregistration.service';
import { MessageService } from 'primeng/api';
import { PassServices } from '../../services/passgeneration.services';
import { PassModel, PassListModel } from '../../models/passgeneration.model';
import { Router, ActivatedRoute } from '@angular/router';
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

@Component({
  selector: 'app-passgeneration-form',
  templateUrl: './passgeneration-form.component.html',
  styleUrls: ['./passgeneration-form.component.css']
})
export class PassgenerationFormComponent implements OnInit {

  PassForm: FormGroup;
  firmregdetails: FirmRegistrationModel[] = [];
  @Input() action: string;
  @Output() visitorType = new EventEmitter();
  @Input() disabled = false;
  submitted = false; requiredmsg = false;

  vehiclereglst: VehicleRegistration[] = []; currentDate = new Date();
  organizationUnits: Array<Organization>; departments: Array<Parameter> = [];
  passlist: Array<PassListModel> = [];
  vendorpasslst: PassModel[] = []; PassId = 0; isActive = true; status = ""; submission = "Not Applied"; rejectedRemarks = "";
  selectedPhoto: File; isselectedPhoto = false; photourl = ""; savebutton = false;
  constructor(private vendorsuperService: VendorSupervisorService, private vendorDriverservices: VendorDriverService, private vendorworkerservices: VendorWorkerService, private parameterService: ParameterService, private fb: FormBuilder, private orgService: OrganizationService, private PassService: PassServices, private registrationService: VehicleRegistrationService, private messageService: MessageService, private authService: AuthService, private firmegSerive: FirmRegistrationService, private vehicleotherServices: VehicleOthersService) {
    this.createForm();
    const startDateIn = new Date();
    this.PassForm.get('passValidFromDate').setValue(this.formatDate(startDateIn));
    this.PassForm.get('passValidToDate').setValue(this.formatDate(startDateIn));
    this.PassForm.get('days').setValue(0);
    //this.PassForm.get('passValidFromDate').setValue(this.formatDate(startDateIn));

  }
  ngOnInit() {
    this.getOrganizationUnitlist();
    //this.retrieveRegistraiondetails();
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
    var unitID = this.authService.getUser().unitId; this.passlist = []; this.vendorpasslst = [];
    if (passforval == 1 && firmID != '') {
      this.vendorworkerservices.getByVendorId(firmID).subscribe((response: VendorworkerModel[]) => {
        this.PassService.getDetailsBySubmissionAndPassFor(String(passforval), "", Number(unitID), Number(firmID)).subscribe((passes: PassModel[]) => {
          this.vendorpasslst = passes;
          for (const pa of passes) {
            for (const data of response) {
              if (pa.passId == data.contractorWorkerId) {
                this.passlist.push({ passGenerationId: 0, passId: data.contractorWorkerId, selected: false, name: data.nameOfWorker, village: data.village, vehicleno: data.vehicleNo, Idproof: data.iDProofNo, phoneno: data.contactNo, photo: data.photo, remarks: data.remarks });
              }
            }

          }
        });
      });
      this.vendorworkerservices.getVendorWorkerbyUnitVendorID(unitID, firmID).subscribe((response: VendorworkerModel[]) => {
        this.PassService.getallNamesPass(String(passforval), Number(unitID), Number(firmID)).subscribe((passes: PassModel[]) => {
          for (const data of response) {
            var passflag = true
            for (const pa of passes) {
              if (pa.passId == data.contractorWorkerId) {
                passflag = false;
              }
            }
            if (passflag == true && data.status == 'Active') {
              this.passlist.push({ passGenerationId: 0, passId: data.contractorWorkerId, selected: false, name: data.nameOfWorker, village: data.village, vehicleno: data.vehicleNo, Idproof: data.iDProofNo, phoneno: data.contactNo, photo: data.photo, remarks: data.remarks });
            }
          };
        });


      });
    } else if (passforval == 2 && firmID != '') {
      this.vendorsuperService.getByVendorId(firmID).subscribe((response: VendorSupervisorModel[]) => {
        this.PassService.getDetailsBySubmissionAndPassFor(String(passforval), "", Number(unitID), Number(firmID)).subscribe((passes: PassModel[]) => {
          this.vendorpasslst = passes;
          for (const pa of passes) {
            for (const data of response) {
              if (pa.passId == data.contractorSupervisoryId) {
                this.passlist.push({ passGenerationId: pa.passGenerationId, passId: data.contractorSupervisoryId, selected: false, name: data.nameOfSupervisor, village: data.village, vehicleno: data.personalVehicleRegNo, Idproof: data.iDProofNo, phoneno: data.contactNo, photo: data.photo, remarks: data.remarks });
              }
            }

          }
        });
      });
      this.vendorsuperService.getVendorSupervisorbyUnitVendorID(unitID, firmID).subscribe((response: VendorSupervisorModel[]) => {
        this.PassService.getallNamesPass(String(passforval), Number(unitID), Number(firmID)).subscribe((passes: PassModel[]) => {
          for (const data of response) {
            var passflag = true
            for (const pa of passes) {
              if (pa.passId == data.contractorSupervisoryId) {
                passflag = false;
              }
            }
            if (passflag == true && data.status == 'Active') {
              this.passlist.push({ passGenerationId: 0, passId: data.contractorSupervisoryId, selected: false, name: data.nameOfSupervisor, village: data.village, vehicleno: data.personalVehicleRegNo, Idproof: data.iDProofNo, phoneno: data.contactNo, photo: data.photo, remarks: data.remarks });
            }
          };
        });
      });
    } else if (passforval == 3 && firmID != '') {
      this.vendorDriverservices.getByVendorId(firmID).subscribe((response: VendorDriverModel[]) => {
        this.PassService.getDetailsBySubmissionAndPassFor(String(passforval), "", Number(unitID), Number(firmID)).subscribe((passes: PassModel[]) => {
          this.vendorpasslst = passes;
          for (const pa of passes) {
            for (const data of response) {
              if (pa.passId == data.contractorDriverId) {
                this.passlist.push({ passGenerationId: pa.passGenerationId, passId: data.contractorDriverId, selected: false, name: data.driverName, village: data.village, vehicleno: data.vehicleNo, Idproof: data.iDProofNo, phoneno: data.contactNo, photo: data.photo, remarks: data.remarks });
              }
            }

          }
        });
      });
      this.vendorDriverservices.getVendorDriverbyUnitVendorID(unitID, firmID).subscribe((response: VendorDriverModel[]) => {
        this.PassService.getallNamesPass(String(passforval), Number(unitID), Number(firmID)).subscribe((passes: PassModel[]) => {
          for (const data of response) {
            var passflag = true
            for (const pa of passes) {
              if (pa.passId == data.contractorDriverId) {
                passflag = false;
              }
            }
            if (passflag == true && data.status == 'Active') {
              this.passlist.push({ passGenerationId: 0, passId: data.contractorDriverId, selected: false, name: data.driverName, village: data.village, vehicleno: data.vehicleNo, Idproof: data.iDProofNo, phoneno: data.contactNo, photo: data.photo, remarks: data.remarks });
            }
          };
        });
      });
    } else if (passforval == 4 && firmID != '') {
      this.retrieveRegistraiondetails();
      this.vehicleotherServices.getDetailsByVendorId(firmID).subscribe((response: VehicleOthersModel[]) => {
        console.log(response);
        this.PassService.getDetailsBySubmissionAndPassFor(String(passforval), "", Number(unitID), Number(firmID)).subscribe((passes: PassModel[]) => {
          this.vendorpasslst = passes;
          for (const pa of passes) {
            for (const data of response) {
              if (pa.passId == data.vehicleOthersId) {
                this.passlist.push({ passGenerationId: pa.passGenerationId, passId: data.vehicleOthersId, selected: false, name: data.driverName, village: '', vehicleno: this.getVehicleRegNo(data.registrationId), Idproof: data.driverIdentityNo, phoneno: data.driverPhoneNo, photo: '', remarks: data.remarks });
              }
            }

          }
        });
      });
      this.vehicleotherServices.getByUnitIdAndVendorId(unitID, firmID).subscribe((response: VehicleOthersModel[]) => {
        console.log(response);
        this.PassService.getallNamesPass(String(passforval), Number(unitID), Number(firmID)).subscribe((passes: PassModel[]) => {
          for (const data of response) {  
            var passflag = true
            for (const pa of passes) {
              if (pa.passId == data.vehicleOthersId) {
                passflag = false;
              }
            }
            if (passflag == true && data.status == 'Active') {
              this.passlist.push({ passGenerationId: 0, passId: data.vehicleOthersId, selected: false, name: data.driverName, village: '', vehicleno: this.getVehicleRegNo(data.registrationId), Idproof: data.driverIdentityNo, phoneno: data.driverPhoneNo, photo: '', remarks: data.remarks });
            }
          };
        });
      });
    }
    // else {
    //   this.messageService.add({ severity: 'error', summary: 'Please enter all fields ', detail: '', sticky: false });
    // }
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
  populatelabourData(pasdata: PassModel) {
    this.PassForm.get("vendorId").setValue(pasdata.vendorId);
    this.PassForm.get("letterNo").setValue(this.formatDate(pasdata.letterNo));
    this.PassForm.get("workLocation").setValue(pasdata.workLocation);
    this.PassForm.get("others").setValue(pasdata.others);
    this.PassForm.get("passFor").setValue(pasdata.passFor);
    this.PassForm.get("typeOfPass").setValue(pasdata.typeOfPass);
    this.PassForm.get("passValidFromDate").setValue(pasdata.passValidFromDate);
    this.PassForm.get("passValidToDate").setValue(pasdata.passValidToDate);
    this.PassForm.get("days").setValue(pasdata.days);
    this.PassForm.get("refference").setValue(pasdata.refference);
    this.PassForm.get("department").setValue(pasdata.department);

    // this.isActive = pasdata.isActive;
    // this.status = pasdata.status;
    // this.status = pasdata.status;
    // this.submission = pasdata.submission;
    // this.rejectedRemarks = pasdata.rejectedRemarks;
    // this.sno = 1; this.labourrqestlst = []; this.labourlst = [];
    // this.labourlst.push({ PassId: labourData.PassId, sno: this.sno++, name: labourData.name, village: labourData.village, vehicleNo: labourData.vehicleNo, aadharNumber: labourData.aadharNumber, mobileNo: labourData.mobileNo, photo: labourData.photo, remarks: labourData.remarks })
    //this.labourlst.push({ PassId: 0, sno: this.sno++, name: "", village: "", vehicleNo: "", aadharNumber: "", mobileNo: "", photo: "", remarks: "" })
  }
  getDepartments() {
    this.parameterService.getDepartments().subscribe((response: [any]) => {

      this.departments = response;
    });
  }
  createForm() {

    this.PassForm = this.fb.group({
      // vendorId: ['', Validators.required],
      vendorId: ['', Validators.required],
      //letterNo: ['', Validators.required],
      workLocation: ['', Validators.required],
      //others: ['', Validators.required],
      passFor: ['', Validators.required],
      //typeOfPass: ['', Validators.required],
      passValidFromDate: ['', Validators.required],
      passValidToDate: ['', Validators.required],
      days: ['', Validators.required],
      //refference: ['', Validators.required],
      department: ['', Validators.required],
    });

    if (this.PassForm.valid) {
      this.disabled = true;
    }

  }
  formReset() {
    this.PassForm.reset();
    this.PassForm.get('vendorId').setValue('');
    this.PassForm.get('passFor').setValue('');
    this.PassForm.get('department').setValue('');
    const startDateIn = new Date();
    this.PassForm.get('passValidFromDate').setValue(this.formatDate(startDateIn));
    this.PassForm.get('passValidToDate').setValue(this.formatDate(startDateIn));
    this.PassForm.get('days').setValue(0);
  }
  // VendorchangeFun(){
  //   var firmID = this.PassForm.value.vendorId;
  //   this.Securityclrservice.getsecurityClearance(firmID).subscribe((response: any) => {
  //     
  //     if (response != null) {
  //       this.PassForm.get('letterNo').setValue(response.letterRefferenceNo);
  //     }
  //   });
  // }
  getOrganizationUnitlist() {
    // console.log('getOrganizationUnits');
    this.orgService.getOrganizationUnits().subscribe((response: any) => {
      this.organizationUnits = response;
    });
  }
  retrieveRegistraiondetails() {
    var unitid = this.authService.getUser().unitId;
    var firmID = this.PassForm.value.vendorId; this.vehiclereglst = [];
    this.registrationService.getDetailsByVendorId(firmID).subscribe((response: any) => {
      this.vehiclereglst = response;

    });
  }
  getVehicleRegNo(regId: number) {
    for (const data of this.vehiclereglst) {
      if (regId == data.vehicleRegId) {
        return data.vehicleRegNo;
      }
    }
    return "";
  }
  getVehicletype(vehicletypeId: number) {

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
        if (data.selected) {
          var passdata = new PassModel();
          if (data.passGenerationId == 0) {
            passdata = this.PassForm.value;
          }
          else {
            this.vendorpasslst.forEach(venodrpass => {
              if (venodrpass.passGenerationId == data.passGenerationId) {
                passdata = venodrpass;
                passdata.vendorId = this.PassForm.value.vendorId;
                passdata.passFor = this.PassForm.value.passFor;
                passdata.passValidFromDate = this.PassForm.value.passValidFromDate;
                passdata.passValidToDate = this.PassForm.value.passValidToDate;
                if (passdata.passFor == String(4)) {

                }
                passdata.workLocation = this.PassForm.value.workLocation;
                passdata.days = this.PassForm.value.days;
                passdata.department = this.PassForm.value.department;
              }
            });
          }
          passdata.passGenerationId = data.passGenerationId;
          passdata.approvedStatus = ""; this.savebutton = true;
          passdata.unitID = this.authService.getUser().unitId;
          passdata.submission = "Unit Pending";
          passdata.passId = data.passId;
          passdata.typeOfPass = "New";
          passdata.unitApproval = "";
          this.PassService.addPass(passdata).subscribe((response: any) => {
            passcount++;
            if (passcount == selectedcount) {
              this.passlist = []; this.savebutton = false;
              this.messageService.add({ severity: 'success', summary: 'Applied successfully', detail: '', sticky: false });
            }

          });
        }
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
