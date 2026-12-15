import { Component, OnInit, Input, OnDestroy, Output, EventEmitter, SimpleChanges, OnChanges } from '@angular/core';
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
import { ThrowStmt } from '@angular/compiler';
import { AuthService } from '../../../../auth.service';
import { Location } from '@angular/common';
declare var $: any;
@Component({
  selector: 'app-official',
  templateUrl: './official.component.html',
  styleUrls: ['./official.component.css']
})
export class OfficialComponent implements OnInit, OnChanges {

  @Input() details: Visitor;
  @Input() action: string;

  @Output() visitorType = new EventEmitter();
  visitorForm: FormGroup;
  submitted = false;
  officialEntity: VisitorRequest = new VisitorRequest();
  isMultipleDaysChecked = false;
  isMultipleTimesChecked: boolean;
  startTimeValue: string;
  endTimeValue: string;
  isVipChecked: boolean;
  isnightPermissionChecked: boolean;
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
  minimumDate = new Date();
  maximumDate = new Date(); approvalStatus = ''; rejectedRemarks = '';
  otp: number; visitorData = new Visitor();
  savebutton = false;
  constructor(private location: Location, private fb: FormBuilder, private visitorService: VisitorService, private parameterService: ParameterService,
    private employeeService: EmployeeService, private organizationService: OrganizationService,
    private messageService: MessageService, private spinnerService: Ng4LoadingSpinnerService, private authService: AuthService) {
    this.createForm();
    this.maximumDate.setDate(this.minimumDate.getDate() + 2);
  }
  createForm() {
    this.visitorForm = this.fb.group({
      visitorFullName: ['', [Validators.required, Validators.max(150), Validators.pattern('^[a-zA-Z0-9 .]*$')]],
      phoneNo: ['', [Validators.required, Validators.pattern(/^(?!(\d)\1+$)(?:\(?\+\d{1,3}\)?[- ]?|0)?\d{10}$/)]],
      email: ['', [Validators.email, Validators.pattern('^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,4}$')]],
      comingFrom: ['', [Validators.required, Validators.max(150), Validators.pattern('^[a-zA-Z0-9 ]*$')]],
      visitingCompanyId: ['', Validators.required],
      whomToMeet: ['', Validators.required],
      vehicleNo: [''],
      visitorAddress: ['', [Validators.required, Validators.max(500)]],
      noOfVisitors: [''],
      fromDate: [''],
      toDate: [''],
      startDate: [''],
      endDate: [''],
      checkInTime: [''],
      checkOutTime: [''],
      visitingPurpose: ['', [Validators.required, Validators.max(200)]],
      startTimeOfDay: [''],
      endTimeOfDay: [''],
      //aadharNumber: ['', [Validators.required, Validators.minLength(12), Validators.minLength(12)]],
      gender: ['', Validators.required],
      // fromTime: [''],
      // toTime: [''],
      person1: [''],
      person2: [''],
      person3: [''],
      person4: [''],
      person5: [''],
      isVIP: [''],
      nightPermission: [],
      typeOfVehicle: ['none'],
      idProofType: ['', Validators.required],
      idProofNumber: ['', Validators.required],

    });

    if (this.visitorForm.valid) {
      this.disabled = true;
    }
  }

  ngOnInit() {
    // this.getAllParametersData();
    // this.onChangeOrganization("1");

    this.visitorForm.get('gender').setValue('male');
    const startDateIn = new Date();
    // console.log(startDateIn.toLocaleTimeString());

    this.visitorForm.get('fromDate').setValue(this.formatDate(new Date()));
    this.visitorForm.get('toDate').setValue(this.formatDate(new Date()));
    var newDate = new Date();
    this.visitorForm.get("startTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    this.visitorForm.get("endTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    $("#startTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    $("#endTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    this.orgEmployees = [];
    this.getOrganizationUnits();
    var unitId = this.authService.getUser().unitId;
    if (this.location.path() == "/visitor") {
      this.visitorForm.get('visitingCompanyId').setValue(unitId);
      this.visitorForm.get('visitingCompanyId').disable();
      this.onChangeOrganization(unitId);
    }
    this.visitorForm.get('idProofType').valueChanges.subscribe(val => {
      this.updateValidation(val);
    });

  }

  updateValidation(idProofType: string) {
    const idProofNumberControl = this.visitorForm.get('idProofNumber');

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
        console.log(visitorDetails);

        this.populateVisitorDetails(visitorDetails);
      }

      const action: string = changes.action.currentValue;
      if (action) {
        this.action = action;
      }

    }
  }

  populateVisitorDetails(visitorDetails: Visitor) {

    // console.log('Populate Official work details.....');
    this.visitorData = visitorDetails;
    this.visitorId = visitorDetails.visitorId;
    this.visitorForm.get('visitorFullName').setValue(visitorDetails.visitorFullName);
    this.visitorForm.get('visitorFullName').disable();
    this.visitorForm.get('phoneNo').setValue(visitorDetails.phoneNo);
    this.visitorForm.get('phoneNo').disable();
    this.visitorForm.get('email').setValue(visitorDetails.email);
    this.visitorForm.get('email').disable();
    this.visitorForm.get('gender').setValue(visitorDetails.gender);
    this.visitorForm.get('gender').disable();
    this.visitorForm.get('comingFrom').setValue(visitorDetails.comingFrom);
    this.visitorForm.get('comingFrom').disable();
    this.visitorForm.get('visitingCompanyId').setValue(visitorDetails.visitingDetails[0].visitingCompanyId);
    this.onChangeOrganization(visitorDetails.visitingDetails[0].visitingCompanyId);
    this.visitorForm.get('whomToMeet').setValue(visitorDetails.visitingDetails[0].whomToMeet);
    this.visitorForm.get('visitingPurpose').setValue(visitorDetails.visitingDetails[0].visitingPurpose);
    this.visitorForm.get('visitingPurpose').disable();
    this.visitorForm.get('startDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].startDate);
    this.visitorForm.get('startDate').disable();
    this.visitorForm.get('endDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].endDate);
    this.visitorForm.get('endDate').disable();
    this.visitorForm.get('visitorAddress').setValue(visitorDetails.visitorAddress);
    this.visitorForm.get('visitorAddress').disable();
    this.visitorForm.get('vehicleNo').setValue(visitorDetails.visitingDetails[0].vehicleNo);
    this.visitorForm.get('vehicleNo').disable();
    //this.visitorForm.get('aadharNumber').setValue(visitorDetails.aadharNumber);
    this.visitorForm.get('idProofType').setValue(visitorDetails.idProofType);
    this.visitorForm.get('idProofType').disable();
    this.visitorForm.get('idProofNumber').setValue(visitorDetails.idProofNumber);
    this.visitorForm.get('idProofNumber').disable();
    const startTime = this.convertTime(visitorDetails.visitingDetails[0].visitingSchedule[0].startTimeOfDay);
    const endTime = this.convertTime(visitorDetails.visitingDetails[0].visitingSchedule[0].endTimeOfDay);
    //const startDate = new Date(visitorDetails.visitingDetails[0].visitingSchedule[0].startDate);
    //const endDate = new Date(visitorDetails.visitingDetails[0].visitingSchedule[0].endDate);

    this.visitorForm.get('fromDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].startDate);
    this.visitorForm.get('fromDate').disable();
    this.visitorForm.get('toDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].endDate);
    this.visitorForm.get('nightPermission').setValue(visitorDetails.nightPermission);
    this.visitorForm.get('nightPermission').disable();
    this.visitorForm.get('typeOfVehicle').setValue(visitorDetails.visitingDetails[0].typeOfVehicle);
    this.visitorForm.get('typeOfVehicle').disable();
    this.isnightPermissionChecked = visitorDetails.nightPermission ? true : false;
    const listOfVisitors = visitorDetails.additionalVisitor;
    for (let i = 0; listOfVisitors.length > i; i++) {
      this.visitorForm.get('person' + (i + 1)).setValue(listOfVisitors[i].personName);
      this.visitorForm.get('person' + (i + 1)).disable();

    }


    this.visitorForm.get('startTimeOfDay').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].startTimeOfDay);
    this.visitorForm.get('endTimeOfDay').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].endTimeOfDay);
    this.visitorForm.get('isVIP').setValue(visitorDetails.isVIP);
    this.visitorForm.get('isVIP').disable();
    // this.visitorForm.get('fromTime').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].fromTime);
    // this.visitorForm.get('toTime').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].toTime);
    this.visitorForm.get('noOfVisitors').setValue(visitorDetails.visitingDetails[0].noOfVisitors);
    this.visitorForm.get('noOfVisitors').disable();
    const isMultipleDays = visitorDetails.visitingDetails[0].visitingSchedule[0].isMultipleDays === 'Y' ? true : false;
    this.isMultipleDaysChecked = isMultipleDays;

    this.isMultipleTimesChecked = visitorDetails.visitingDetails[0].visitingSchedule[0].isMultipleTimes === 'Y' ? true : false;
    this.approvalStatus = visitorDetails.approveStatus;
    this.rejectedRemarks = visitorDetails.rejectedRemarks;
    this.otp = visitorDetails.visitingDetails[0].visitingSchedule[0].otp;
    if (this.action === 'edit') {
      this.visitorDetailsId = visitorDetails.visitingDetails[0].visitorDetailsId;
      this.visitorScheduleId = visitorDetails.visitingDetails[0].visitingSchedule[0].visitingScheduleId;

      // this.visitorForm.get('visitorFullName').enable();
      // this.visitorForm.get('phoneNo').enable();
      // this.visitorForm.get('email').enable();
      // this.visitorForm.get('gender').enable();
      // this.visitorForm.get('comingFrom').enable();
      // this.visitorForm.get('vehicleNo').enable();
      // this.visitorForm.get('idProofType').enable();
      // this.visitorForm.get('idProofNumber').enable();
      // this.visitorForm.get('visitorAddress').enable();


    } else {

      // this.visitorForm.get('visitorFullName').disable();
      // this.visitorForm.get('phoneNo').disable();
      // this.visitorForm.get('email').disable();
      // this.visitorForm.get('gender').disable();
      // this.visitorForm.get('comingFrom').disable();
      // this.visitorForm.get('vehicleNo').disable();
      // //this.visitorForm.get('aadharNumber').disable();
      // this.visitorForm.get('idProofType').disable();
      // this.visitorForm.get('idProofNumber').disable();
      // this.visitorForm.get('visitorAddress').disable();

    }
  }

  registerVisitor() {
    // this.spinnerService.show();
    // console.log('Inside register Visitor');
    if (this.visitorForm.valid) {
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
        this.officialEntity.visitingDetails.visitorDetailsId = this.visitorDetailsId;
        this.officialEntity.visitingSchedule.visitingScheduleId = this.visitorScheduleId;
        this.officialEntity.additionalVisitor = this.visitorData.additionalVisitor;
        console.log(this.officialEntity);
        this.visitorService.saveOtherUnitVisitor(this.officialEntity).subscribe((response: any) => {
          this.savebutton = false;
          this.visitorService.notifyVisitorCreated();
          window.scrollTo(0, 0);
          this.addSuccessMessage();
          this.clear();
        });
      } else {
        this.visitorService.registerVisitor(this.officialEntity).subscribe((response: any) => {
          this.savebutton = false;
          this.visitorService.notifyVisitorCreated();
          window.scrollTo(0, 0);
          this.addSuccessMessage();
          this.clear();
        });
      }
    }
    else {
      window.scrollTo(0, 0);
      this.addFailureMessages();
    }
  }

  clear() {
    this.visitorForm.reset();
    this.visitorForm.get('visitorFullName').enable();
    this.visitorForm.get('phoneNo').enable();
    this.visitorForm.get('email').enable();
    this.visitorForm.get('gender').enable();
    this.visitorForm.get('comingFrom').enable();
    this.visitorForm.get('vehicleNo').enable();
    // this.visitorForm.get('aadharNumber').enable();
    this.visitorForm.get('idProofType').enable();
    this.visitorForm.get('idProofNumber').enable();
    this.visitorForm.get('visitorAddress').enable();
    this.visitorForm.get('fromDate').setValue(this.formatDate(new Date()));
    this.visitorForm.get('toDate').setValue(this.formatDate(new Date()));
    this.visitorForm.controls['visitingCompanyId'].setValue('', { onlySelf: true });
    this.visitorForm.controls['whomToMeet'].setValue('', { onlySelf: true });
    this.visitorForm.controls['idProofType'].setValue('', { onlySelf: true });
    var newDate = new Date();
    this.visitorForm.get("startTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    this.visitorForm.get("endTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    $("#startTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    $("#endTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":30");
    this.visitorForm.controls['typeOfVehicle'].setValue('none', { onlySelf: true });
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
    

    this.officialEntity.visitor.visitorFullName = this.visitorForm.get('visitorFullName').value;
    this.officialEntity.visitor.email = this.visitorForm.get('email').value;
    this.officialEntity.visitor.phoneNo = this.visitorForm.get('phoneNo').value;
    this.officialEntity.visitor.comingFrom = this.visitorForm.get('comingFrom').value;
    this.officialEntity.visitingDetails.visitingCompanyId = this.visitorForm.get('visitingCompanyId').value;
    this.officialEntity.visitingDetails.whomToMeet = this.visitorForm.get('whomToMeet').value;
    this.officialEntity.visitingDetails.vehicleNo = this.visitorForm.get('vehicleNo').value;
    this.officialEntity.visitor.visitorAddress = this.visitorForm.get('visitorAddress').value;
    this.officialEntity.visitingDetails.noOfVisitors = this.visitorForm.get('noOfVisitors').value;
    // this.officialEntity.visitor.aadharNumber = this.visitorForm.get('aadharNumber').value;
    this.officialEntity.visitor.idProofType = this.visitorForm.get('idProofType').value;
    this.officialEntity.visitor.idProofNumber = this.visitorForm.get('idProofNumber').value;
    this.officialEntity.visitor.gender = this.visitorForm.get('gender').value;
    this.officialEntity.visitor.approveStatus = this.approvalStatus;
    this.officialEntity.visitor.approveStatus = this.rejectedRemarks;
    this.officialEntity.visitingDetails.visitingPersonId = this.authService.getUser().employeeId;
    let visitorsList = '';
    this.officialEntity.visitingDetails.typeOfVehicle = this.visitorForm.get('typeOfVehicle').value;
    this.officialEntity.visitingDetails.listOfVisitors = visitorsList;
    this.officialEntity.visitingDetails.visitingPurpose = this.visitorForm.get('visitingPurpose').value;
    this.officialEntity.visitingDetails.isMultiplePersonVisiting = (this.isMultipleDaysChecked) ? 'Y' : 'N';
    this.officialEntity.visitingSchedule.isApproved = this.visitorForm.value.isApproved;
    this.officialEntity.visitingSchedule.isMultipleDays = (this.isMultipleDaysChecked) ? 'Y' : 'N';
    this.officialEntity.visitingSchedule.isMultipleTimes = (this.isMultipleTimesChecked) ? 'Y' : 'N';
    this.officialEntity.visitingSchedule.startDate = this.formatDate(this.visitorForm.get('fromDate').value);

    this.officialEntity.visitingSchedule.endDate = this.formatDate(this.visitorForm.get('toDate').value);
    this.officialEntity.visitingSchedule.startTimeOfDay = this.visitorForm.get('startTimeOfDay').value;
    this.officialEntity.visitingSchedule.endTimeOfDay = this.visitorForm.get('endTimeOfDay').value;
    // this.officialEntity.visitingSchedule.fromTime = this.visitorForm.value.fromTime;
    // this.officialEntity.visitingSchedule.toTime = this.visitorForm.value.toTime ;
    this.officialEntity.visitor.isVIP = (this.isVipChecked) ? 'true' : 'false';
    this.officialEntity.visitor.nightPermission = (this.isnightPermissionChecked) ? 'true' : 'false';
    this.officialEntity.visitingSchedule.betweenDays = this.DaysDiff(new Date(this.officialEntity.visitingSchedule.startDate), new Date(this.officialEntity.visitingSchedule.endDate));
    this.officialEntity.visitingDetails.visitorType = '1';
    if (this.visitorForm.get('person1').value) {

      this.officialEntity.additionalVisitor[0].personName = this.visitorForm.get('person1').value;
    }

    if (this.visitorForm.get('person2').value) {
      this.officialEntity.additionalVisitor[1].personName = this.visitorForm.get('person2').value;

    }

    if (this.visitorForm.get('person3').value) {
      this.officialEntity.additionalVisitor[2].personName = this.visitorForm.get('person3').value;

    }

    if (this.visitorForm.get('person4').value) {
      this.officialEntity.additionalVisitor[3].personName = this.visitorForm.get('person4').value;

    }

    if (this.visitorForm.get('person5').value) {
      this.officialEntity.additionalVisitor[4].personName = this.visitorForm.get('person5').value;

    }


    this.officialEntity.visitor.createdBy = '1';
    this.officialEntity.visitor.updatedBy = '1';
  }
  DaysDiff(date1, date2) {
    var Difference_In_Time = date2.getTime() - date1.getTime();
    var Difference_In_Days = Difference_In_Time / (1000 * 3600 * 24);
    return Difference_In_Days + 1;
  }
  multipleDaysChecked(event) {
    if (event.target.checked) {
      this.isMultipleDaysChecked = true;
    } else {
      this.isMultipleDaysChecked = false;
    }
  }

  multipleTimesChecked() {
    this.isMultipleTimesChecked = this.isMultipleTimesChecked ? false : true;
    if (this.isMultipleTimesChecked == true) { this.maximumDate.setDate(this.minimumDate.getDate() + 1); }
    else { this.maximumDate.setDate(this.minimumDate.getDate() + 2); }
    $("#fromdate").attr("max", this.formatDate(this.maximumDate));
    $("#toDate").attr("max", this.formatDate(this.maximumDate));

    //alert(this.maximumDate);
  }

  vipChecked() {
    this.isVipChecked = this.isVipChecked ? false : true;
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

  numberOnly(event): boolean {
    const charCode = (event.which) ? event.which : event.keyCode;
    if (charCode > 31 && (charCode < 48 || charCode > 57)) {
      return false;
    }
    return true;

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
  idprooftypechange() {

  }
}
