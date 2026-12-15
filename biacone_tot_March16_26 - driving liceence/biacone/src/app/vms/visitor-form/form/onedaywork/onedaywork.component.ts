import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, OnChanges, SimpleChange, SimpleChanges } from '@angular/core';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { VisitorService } from 'src/app/visitor.service';
import { VisitorRequest } from '../../entities/visitorRequest';
import { ParameterService } from 'src/app/admin/parameter.service';
import { Parameter } from 'src/app/admin/models/parameter.model';
import { EmployeeService } from 'src/app/admin/employee.service';
import { Employee } from 'src/app/admin/models/employee.model';
import { OrganizationService } from 'src/app/admin/organization.service';
import { Organization } from 'src/app/admin/models/organization.model';
import { MessageService } from 'primeng/api';
import { ToastModule } from 'primeng/toast';
import { Ng4LoadingSpinnerService } from 'ng4-loading-spinner';
import { Visitor } from 'src/app/vms/models/visitor.model';
import { AuthService } from '../../../../auth.service';
import { Location } from '@angular/common';
declare var $: any;
@Component({
  selector: 'app-onedaywork',
  templateUrl: './onedaywork.component.html',
  styleUrls: ['./onedaywork.component.css']
})
export class OnedayworkComponent implements OnInit, OnChanges {

  @Input() details: Visitor;
  @Input() action: string;

  @Output() visitorType = new EventEmitter();
  onedayWorkvisitorForm: FormGroup;
  submitted = false;
  officialEntity: VisitorRequest = new VisitorRequest();
  isMultipleDaysChecked = false;
  isMultipleTimesChecked: boolean;
  startTimeValue: string;
  endTimeValue: string;
  isVipChecked: boolean;

  @Input() disabled = false;
  uploadedFiles: any[] = [];
  parameters: Array<Parameter>;
  orgEmployees: Array<Employee>;

  visitors: any;
  parentOrganizations: Array<Organization>;
  organizationUnits: Array<Organization>;
  visitorId: number;
  visitorDetailsId: number;
  visitorScheduleId: number;
  minimumDate = new Date();savebutton = false;visitorData = new Visitor();
  maximumDate = new Date(); isnightPermissionChecked: boolean; approvalStatus = ''; rejectedRemarks = '';otp: number;
  constructor(private location: Location,private fb: FormBuilder, private visitorService: VisitorService, private parameterService: ParameterService,
    private employeeService: EmployeeService, private organizationService: OrganizationService,
    private messageService: MessageService, private spinnerService: Ng4LoadingSpinnerService, private authService: AuthService) {
    this.createForm();
    this.maximumDate.setDate(this.minimumDate.getDate() + 1);

  }
  createForm() {
    this.onedayWorkvisitorForm = this.fb.group({
      visitorFullName: ['', [Validators.required, Validators.min(5), Validators.max(150), Validators.pattern('^[a-zA-Z0-9 .]*$')]],
      phoneNo: ['', [Validators.required, Validators.pattern(/^[6-9]\d{9}$/)]],
      // email: ['', [Validators.required, Validators.email,Validators.pattern('^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,4}$')]],
      // comingFrom: ['', [Validators.required, Validators.min(3), Validators.max(150) ]],
      visitingCompanyId: ['', Validators.required],
      whomToMeet: ['', Validators.required],
      vehicleNo: [''],
      // purposeOfVisit : ['', [Validators.required, Validators.min(3), Validators.max(150) ]],
      visitorAddress: ['', [Validators.required, Validators.min(10), Validators.max(500)]],
      // multipleTimes: [''],
      // noOfVisitors : [''],
      fromDate: [''],
      toDate: [''],
      startDate: [''],
      endDate: [''],
      checkInTime: [''],
      checkOutTime: [''],
      visitingPurpose: ['', [Validators.required, Validators.min(5), Validators.max(200)]],
      isMultiplePersonVisiting: [''],
      blockStatus: [''],
      // isMultipleDays: [''],
      isMultipleTimes: [''],
      //isApproved: [''],
      typeOfVehicle: ['none'],
      // person1: [''],
      // person2: [''],
      startTimeOfDay: [''],
      endTimeOfDay: [''],
      //aadharNumber: ['', [Validators.required, Validators.minLength(12), Validators.minLength(12)]],
      gender: ['', Validators.required],
      fromTime: [''],
      toTime: [],
      nightPermission: [],
      idProofType: ['', Validators.required],
      idProofNumber: ['', Validators.required],
    });

    if (this.onedayWorkvisitorForm.valid) {
      this.disabled = true;
    }
  }

  ngOnInit() {
    // this.getAllParametersData();
    // this.onChangeOrganization("1");
    this.onedayWorkvisitorForm.get('gender').setValue('male');
    const startDateIn = new Date();
    // console.log(startDateIn.toLocaleTimeString());
    this.onedayWorkvisitorForm.get('fromDate').setValue(this.formatDate(new Date()));
    this.onedayWorkvisitorForm.get('toDate').setValue(this.formatDate(new Date()));
    var newDate = new Date();
    $("#startTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    $("#endTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    this.onedayWorkvisitorForm.get("startTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    this.onedayWorkvisitorForm.get("endTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    this.orgEmployees = [];
    this.getOrganizationUnits();
    var unitId = this.authService.getUser().unitId;
    if(this.location.path()=="/visitor"){
    this.onedayWorkvisitorForm.get('visitingCompanyId').setValue(unitId);
    this.onedayWorkvisitorForm.get('visitingCompanyId').disable();
    this.onChangeOrganization(unitId);
    }
    this.onedayWorkvisitorForm.get('idProofType').valueChanges.subscribe(val => {
      this.updateValidation(val);
    });
  }
  updateValidation(idProofType: string) {
    const idProofNumberControl = this.onedayWorkvisitorForm.get('idProofNumber');

    if (!idProofNumberControl) return;

    // Clear existing validators
    idProofNumberControl.clearValidators();

    // Apply validation based on idProofType
    switch (idProofType) {
      case 'Aadhar Card':
        idProofNumberControl.setValidators([
          Validators.required,
          Validators.pattern(/^\d{12}$/) // Aadhar: 12-digit numeric
        ]);
        break;

      case 'Pan No':
        idProofNumberControl.setValidators([
          Validators.required,
          Validators.pattern(/^[A-Z]{5}[0-9]{4}[A-Z]{1}$/) // PAN format: ABCDE1234F
        ]);
        break;

      case 'Passport':
        idProofNumberControl.setValidators([
          Validators.required,
          Validators.pattern(/^[A-Z][0-9]{7}$/) // Passport: One letter followed by 7 digits
        ]);
        break;

      case 'Driving License':
        idProofNumberControl.setValidators([
          Validators.required,
          // Validators.pattern(/^[A-Z]{2}[0-9]{2} [0-9]{4} [0-9]{7}$/) // DL format: XX00 0000 0000000
        ]);
        break;

      default:
        idProofNumberControl.setValidators([Validators.required]);
        break;
    }

    // Update validity
    idProofNumberControl.updateValueAndValidity();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes) {
      const visitorDetails: Visitor = changes.details.currentValue;
      if (visitorDetails) {
        this.populateVisitorDetails(visitorDetails);
      }

      const action: string = changes.action.currentValue;
      if (action) {
        this.action = action;
      }
    }
  }
  

  populateVisitorDetails(visitorDetails: Visitor) {

    console.log('Populate Oneday work details.....');
    this.visitorData = visitorDetails;
    this.visitorId = visitorDetails.visitorId;

    this.onedayWorkvisitorForm.get('visitorFullName').setValue(visitorDetails.visitorFullName);
    this.onedayWorkvisitorForm.get('visitorFullName').disable();
    this.onedayWorkvisitorForm.get('phoneNo').setValue(visitorDetails.phoneNo);
    this.onedayWorkvisitorForm.get('phoneNo').disable();
    // this.onedayWorkvisitorForm.get('email').setValue(visitorDetails.email);
    this.onedayWorkvisitorForm.get('gender').setValue(visitorDetails.gender);
    this.onedayWorkvisitorForm.get('gender').disable();
    // this.onedayWorkvisitorForm.get('comingFrom').setValue(visitorDetails.comingFrom);
    this.onedayWorkvisitorForm.get('visitingCompanyId').setValue(visitorDetails.visitingDetails[0].visitingCompanyId);
    this.onChangeOrganization(visitorDetails.visitingDetails[0].visitingCompanyId);
    this.onedayWorkvisitorForm.get('whomToMeet').setValue(visitorDetails.visitingDetails[0].whomToMeet);
    this.onedayWorkvisitorForm.get('visitingPurpose').setValue(visitorDetails.visitingDetails[0].visitingPurpose);
    this.onedayWorkvisitorForm.get('visitingPurpose').disable();
    this.onedayWorkvisitorForm.get('startDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].startDate);
    this.onedayWorkvisitorForm.get('startDate').disable();
    this.onedayWorkvisitorForm.get('endDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].endDate);
    this.onedayWorkvisitorForm.get('visitorAddress').setValue(visitorDetails.visitorAddress);
    this.onedayWorkvisitorForm.get('visitorAddress').disable();
    this.onedayWorkvisitorForm.get('vehicleNo').setValue(visitorDetails.visitingDetails[0].vehicleNo);
    this.onedayWorkvisitorForm.get('vehicleNo').disable();
    // this.onedayWorkvisitorForm.get('aadharNumber').setValue(visitorDetails.aadharNumber);
    this.onedayWorkvisitorForm.get('idProofType').setValue(visitorDetails.idProofType);
    this.onedayWorkvisitorForm.get('idProofType').disable();
    this.onedayWorkvisitorForm.get('idProofNumber').setValue(visitorDetails.idProofNumber);
    this.onedayWorkvisitorForm.get('idProofNumber').disable();
    this.onedayWorkvisitorForm.get('typeOfVehicle').setValue(visitorDetails.visitingDetails[0].typeOfVehicle);
    this.onedayWorkvisitorForm.get('typeOfVehicle').disable();
    const startTime = this.convertTime(visitorDetails.visitingDetails[0].visitingSchedule[0].startTimeOfDay);
    const endTime = this.convertTime(visitorDetails.visitingDetails[0].visitingSchedule[0].endTimeOfDay);
    //const startDate = new Date(visitorDetails.visitingDetails[0].visitingSchedule[0].startDate);
    //const endDate = new Date(visitorDetails.visitingDetails[0].visitingSchedule[0].endDate);
    this.approvalStatus = visitorDetails.approveStatus;
    this.rejectedRemarks = visitorDetails.rejectedRemarks;
    this.onedayWorkvisitorForm.get('fromDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].startDate);
    this.onedayWorkvisitorForm.get('fromDate').disable();
    this.onedayWorkvisitorForm.get('toDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].endDate);

    this.onedayWorkvisitorForm.get('startTimeOfDay').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].startTimeOfDay);
   // this.onedayWorkvisitorForm.get('startTimeOfDay').disable();
    this.onedayWorkvisitorForm.get('endTimeOfDay').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].endTimeOfDay);
   // this.onedayWorkvisitorForm.get('visitorFullName').disable();
    // this.onedayWorkvisitorForm.get('isVIP').setValue(visitorDetails.isVIP);
    // this.onedayWorkvisitorForm.get('fromTime').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].fromTime);
    // this.onedayWorkvisitorForm.get('toTime').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].toTime);
    // this.onedayWorkvisitorForm.get('noOfVisitors').setValue(visitorDetails.visitingDetails[0].noOfVisitors);

    const isMultipleDays = visitorDetails.visitingDetails[0].visitingSchedule[0].isMultipleDays === 'Y' ? true : false;
    this.isMultipleDaysChecked = isMultipleDays;
    this.onedayWorkvisitorForm.get('nightPermission').setValue(visitorDetails.nightPermission);
    this.onedayWorkvisitorForm.get('nightPermission').disable();
    this.isnightPermissionChecked = visitorDetails.nightPermission ? true : false;
    this.isMultipleTimesChecked = visitorDetails.visitingDetails[0].visitingSchedule[0].isMultipleTimes === 'Y' ? true : false;
    this.otp = visitorDetails.visitingDetails[0].visitingSchedule[0].otp;
    if (this.action === 'edit') {
      this.visitorDetailsId = visitorDetails.visitingDetails[0].visitorDetailsId;
      this.visitorScheduleId = visitorDetails.visitingDetails[0].visitingSchedule[0].visitingScheduleId;

      //   this.onedayWorkvisitorForm.get('visitorFullName').enable();
      //   this.onedayWorkvisitorForm.get('phoneNo').enable();
      //   this.onedayWorkvisitorForm.get('gender').enable();
      //   this.onedayWorkvisitorForm.get('vehicleNo').enable();
      //  // this.onedayWorkvisitorForm.get('aadharNumber').enable();
      //  this.onedayWorkvisitorForm.get('idProofType').enable();
      //  this.onedayWorkvisitorForm.get('idProofNumber').enable();
      //   this.onedayWorkvisitorForm.get('visitorAddress').enable();

    } else {

      //   this.onedayWorkvisitorForm.get('visitorFullName').disable();
      //   this.onedayWorkvisitorForm.get('phoneNo').disable();
      //   // this.onedayWorkvisitorForm.get('email').disable();
      //   this.onedayWorkvisitorForm.get('gender').disable();
      //   // this.onedayWorkvisitorForm.get('comingFrom').disable();
      //   this.onedayWorkvisitorForm.get('vehicleNo').disable();
      //  // this.onedayWorkvisitorForm.get('aadharNumber').disable();
      //  this.onedayWorkvisitorForm.get('idProofType').disable();
      //  this.onedayWorkvisitorForm.get('idProofNumber').disable();
      //   this.onedayWorkvisitorForm.get('visitorAddress').disable();

    }

  }


  registerVisitor() {
    // this.spinnerService.show();
    // console.log('Inside register Visitor');
    if (this.onedayWorkvisitorForm.valid) {
      this.mappingFormData();
      this.savebutton = true;
      if (this.action === 'reassign') {
        this.officialEntity.visitor.visitorId = null;
        this.officialEntity.visitor.profilePicture = this.visitorData.profilePicture;
        this.officialEntity.visitor.dob = this.visitorData.dob;
        this.officialEntity.visitor.upload = this.visitorData.upload;
        this.officialEntity.visitor.approveStatus = "";
        this.officialEntity.visitor.approveStatus = "";
        this.officialEntity.visitingSchedule.otp = this.otp;
        this.officialEntity.visitingDetails.visitorDetailsId = this.visitorDetailsId ;
        this.officialEntity.visitingSchedule.visitingScheduleId =this.visitorScheduleId;
        this.visitorService.saveOtherUnitVisitor(this.officialEntity).subscribe((response: any) => {
          this.visitorService.notifyVisitorCreated();
          window.scrollTo(0, 0);this.savebutton = false;
          this.addSuccessMessage();
          this.clear();
        });
      } else {
        this.visitorService.registerVisitor(this.officialEntity).subscribe((response: any) => {
          
          this.visitorService.notifyVisitorCreated();
          window.scrollTo(0, 0);
          this.addSuccessMessage();this.savebutton = false;
          this.clear();
        });
      }
    } else {
      window.scrollTo(0, 0);
      this.addFailureMessages();
    }
  }


  clear() {
    this.onedayWorkvisitorForm.reset();
    this.onedayWorkvisitorForm.get('visitorFullName').enable();
    this.onedayWorkvisitorForm.get('phoneNo').enable();
    this.onedayWorkvisitorForm.get('gender').enable();
    this.onedayWorkvisitorForm.get('vehicleNo').enable();
    // this.onedayWorkvisitorForm.get('aadharNumber').enable();
    this.onedayWorkvisitorForm.get('idProofType').enable();
    this.onedayWorkvisitorForm.get('idProofNumber').enable();
    this.onedayWorkvisitorForm.get('visitorAddress').enable();
    this.onedayWorkvisitorForm.get('fromDate').setValue(this.formatDate(new Date()));
    this.onedayWorkvisitorForm.get('toDate').setValue(this.formatDate(new Date()));
    this.onedayWorkvisitorForm.controls['visitingCompanyId'].setValue('', { onlySelf: true });
    this.onedayWorkvisitorForm.controls['whomToMeet'].setValue('', { onlySelf: true });
    var newDate = new Date();
    this.onedayWorkvisitorForm.get("startTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    this.onedayWorkvisitorForm.get("endTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    $("#startTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    $("#endTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    this.onedayWorkvisitorForm.controls['typeOfVehicle'].setValue('none', { onlySelf: true });
    this.orgEmployees = [];

  }

  addSuccessMessage() {
    this.messageService.add({
      severity: 'success',
      summary: 'Visitor gate pass request generated successfully.', detail: '', sticky: false
    });
  }

  addFailureMessages() {
    this.messageService.add({ severity: 'error', summary: 'You can not process with empty fileds.', detail: '', sticky: false });
  }

  mappingFormData() {
    if (this.visitorId) {
      this.officialEntity.visitor.visitorId = this.visitorId;
    }

    if (this.visitorDetailsId) {
      this.officialEntity.visitingDetails.visitorDetailsId = this.visitorDetailsId;
    }

    if (this.visitorScheduleId) {
      this.officialEntity.visitingSchedule.visitingScheduleId = this.visitorScheduleId;
    }

    if (this.visitorId) {
      this.officialEntity.visitor.visitorId = this.visitorId;
    }
    this.officialEntity.visitor.visitorFullName = this.onedayWorkvisitorForm.get('visitorFullName').value;
    // this.officialEntity.visitor.email = this.onedayWorkvisitorForm.value.email;
    this.officialEntity.visitor.phoneNo = this.onedayWorkvisitorForm.get('phoneNo').value;
    //  this.officialEntity.visitor.comingFrom = this.onedayWorkvisitorForm.value.comingFrom;
    this.officialEntity.visitingDetails.visitingCompanyId = this.onedayWorkvisitorForm.get('visitingCompanyId').value;
    this.officialEntity.visitingDetails.whomToMeet = this.onedayWorkvisitorForm.get('whomToMeet').value;
    this.officialEntity.visitingDetails.vehicleNo = this.onedayWorkvisitorForm.get('vehicleNo').value;
    this.officialEntity.visitor.visitorAddress = this.onedayWorkvisitorForm.get('visitorAddress').value;
    // this.officialEntity.visitingDetails.noOfVisitors = this.onedayWorkvisitorForm.value.noOfVisitors;
    // this.officialEntity.visitingDetails.listOfVisitors = this.onedayWorkvisitorForm.value.person1 + ',' + this.onedayWorkvisitorForm.value.person2;
    this.officialEntity.visitingDetails.visitingPurpose = this.onedayWorkvisitorForm.get('visitingPurpose').value;
    // this.officialEntity.visitingDetails.isMultiplePersonVisiting = (this.isMultipleDaysChecked) ? 'Y' : 'N';
    //this.officialEntity.visitingSchedule.isApproved = this.onedayWorkvisitorForm.value.isApproved;
    // this.officialEntity.visitingSchedule.isMultipleDays = (this.isMultipleTimesChecked) ? 'Y' : 'N';
    this.officialEntity.visitingSchedule.isMultipleTimes = (this.isMultipleTimesChecked) ? 'Y' : 'N';
    this.officialEntity.visitingSchedule.startDate = this.formatDate(this.onedayWorkvisitorForm.get('fromDate').value);
    this.officialEntity.visitingSchedule.endDate = this.formatDate( this.onedayWorkvisitorForm.get('toDate').value);
    this.officialEntity.visitingSchedule.startTimeOfDay = this.onedayWorkvisitorForm.get('startTimeOfDay').value
    this.officialEntity.visitingSchedule.endTimeOfDay = this.onedayWorkvisitorForm.get('endTimeOfDay').value
    // this.officialEntity.visitor.aadharNumber = this.onedayWorkvisitorForm.value.aadharNumber;
    this.officialEntity.visitor.idProofType = this.onedayWorkvisitorForm.get('idProofType').value;
    this.officialEntity.visitor.idProofNumber = this.onedayWorkvisitorForm.get('idProofNumber').value;
    this.officialEntity.visitor.gender = this.onedayWorkvisitorForm.get('gender').value
   
    //  this.officialEntity.visitingSchedule.fromTime = this.onedayWorkvisitorForm.value.fromTime;
    //  this.officialEntity.visitingSchedule.toTime = this.onedayWorkvisitorForm.value.toTime ;
    // this.officialEntity.visitor.isVIP = (this.isVipChecked) ? 'true' : 'false';
    this.officialEntity.visitingDetails.visitorType = '4';
    this.officialEntity.visitor.createdBy = '1';
    this.officialEntity.visitor.updatedBy = '1';
    this.officialEntity.visitingDetails.typeOfVehicle = this.onedayWorkvisitorForm.get('typeOfVehicle').value
    this.officialEntity.visitingDetails.isMultiplePersonVisiting = (this.isMultipleDaysChecked) ? 'Y' : 'N';
    this.officialEntity.visitingDetails.visitingPersonId = this.authService.getUser().employeeId;
    // this.officialEntity.visitingSchedule.isApproved = this.onedayWorkvisitorForm.value.isApproved;
    //  this.officialEntity.visitingSchedule.isMultipleDays = (this.isMultipleDaysChecked) ? 'Y' : 'N';
    this.officialEntity.visitingSchedule.betweenDays = this.DaysDiff(new Date(this.officialEntity.visitingSchedule.startDate), new Date(this.officialEntity.visitingSchedule.endDate));
    this.officialEntity.visitor.nightPermission = (this.isnightPermissionChecked) ? 'true' : 'false';
    this.officialEntity.visitor.approveStatus = this.approvalStatus;
    this.officialEntity.visitor.rejectedRemarks = this.rejectedRemarks;

  }
  DaysDiff(date1, date2) {
    var Difference_In_Time = date2.getTime() - date1.getTime();
    var Difference_In_Days = Difference_In_Time / (1000 * 3600 * 24);
    return Difference_In_Days+1;
  }
  multipleTimesChecked() {
    this.isMultipleTimesChecked = this.isMultipleTimesChecked ? false : true;
    if (this.isMultipleTimesChecked == true) { this.maximumDate.setDate(this.minimumDate.getDate() + 1); }
    else { this.maximumDate.setDate(this.minimumDate.getDate() + 2); }
    $("#fromdate").attr("max", this.formatDate(this.maximumDate));
    $("#toDate").attr("max", this.formatDate(this.maximumDate));

  }
  nightPermissionChecked() {
    this.isnightPermissionChecked = this.isnightPermissionChecked ? false : true;
  }

  getAllParametersData() {
    // console.log('getAllParametersData');
    this.parameterService.retrieveAllParametersData().subscribe((response: any) => {
      this.parameters = response;
    });
  }

  onChangeOrganization(unitId: any) {
    // console.log('Unit Id::::', unitId);
    this.employeeService.retrieveOrganizationEmployees(unitId).subscribe((response: any) => {
      // console.log('Employee:::', response);
      this.orgEmployees = response;
    });
  }


  getVisitors() {
    this.visitorService.getVisitorList().subscribe((response: any) => {
      this.visitors = response;
    });
  }

  getParentOrganizations() {
    // console.log('getParentOrganizations');
    this.organizationService.getParentOrganizations().subscribe((response: any) => {
      this.parentOrganizations = response;
    });
  }

  getOrganizationUnits() {
    // console.log('getOrganizationUnits');
    this.organizationService.getOrganizationUnits().subscribe((response: any) => {
      this.organizationUnits = response;
    });
  }


  onUpload(event) {
    for (const file of event.files) {
      this.uploadedFiles.push(file);
    }
    this.messageService.add({ severity: 'info', summary: 'File Uploaded', detail: '' });
  }

  convertTime(timeStr: string) {

    const dt = new Date();
    if (timeStr) {
      const timeSlices = timeStr.split(':');
      // console.log("this hour " + timeSlices[0]);
      // console.log("this Minit " + timeSlices[1]);
      // console.log("this sec " + timeSlices[2]);
      const hours = timeSlices[0];
      const mins = timeSlices[1];
      const secs = timeSlices[2];

      dt.setHours(Number(hours));
      dt.setMinutes(Number(mins));
      dt.setSeconds(Number(secs));

    }

    return dt;
  }
  AddTimeInDate(timevalue: string) {
    var splittime = timevalue.split(":");
    var newDate = new Date();
    newDate.setHours(parseInt(splittime[0]));
    newDate.setMinutes(parseInt(splittime[1]));
    newDate.setSeconds(parseInt(splittime[2]));
    return newDate;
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
  numberOnly(event): boolean {
    const charCode = (event.which) ? event.which : event.keyCode;
    if (charCode > 31 && (charCode < 48 || charCode > 57)) {
      return false;
    }
    return true;

  }

}
