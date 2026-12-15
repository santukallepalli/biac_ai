import { Component, OnInit, Input, OnDestroy, SimpleChanges, OnChanges } from '@angular/core';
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
declare var $: any;
import { Location } from '@angular/common';
@Component({
  selector: 'app-interview',
  templateUrl: './interview.component.html',
  styleUrls: ['./interview.component.css']
})
export class InterviewComponent implements OnInit, OnChanges {

  @Input() details: Visitor;
  @Input() action: string;

  interViewvisitorForm: FormGroup;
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
  minimumDate = new Date();
  maximumDate = new Date();savebutton = false;
  isnightPermissionChecked: boolean; approvalStatus = ''; rejectedRemarks = '';
  selectedDocument: File; documentUpload = "";otp:number;visitorData = new Visitor();
  constructor(private location: Location,private fb: FormBuilder, private visitorService: VisitorService, private parameterService: ParameterService,
    private employeeService: EmployeeService, private organizationService: OrganizationService,
    private messageService: MessageService, private spinnerService: Ng4LoadingSpinnerService, private authService: AuthService) {
    this.createForm();
    this.maximumDate.setDate(this.minimumDate.getDate() + 2);

  }
  createForm() {
    this.interViewvisitorForm = this.fb.group({
      visitorFullName: ['', [Validators.required, Validators.min(5), Validators.max(150), Validators.pattern('^[a-zA-Z0-9 .]*$')]],
      phoneNo: ['', [Validators.required, Validators.pattern(/^(?!(\d)\1+$)(?:\(?\+\d{1,3}\)?[- ]?|0)?\d{10}$/)]],
      email: ['', [Validators.email, Validators.pattern('^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,4}$')]],
      visitingCompanyId: ['', Validators.required],
      vehicleNo: [''],
      visitorAddress: ['', [Validators.required, Validators.min(10), Validators.max(500)]],
      fromDate: [''],
      comingFrom:[''],
      toDate: [''],
      startDate: [''],
      endDate: [''],
      checkInTime: [''],
      checkOutTime: [''],
      visitingPurpose: ['', [Validators.required, Validators.min(5), Validators.max(200)]],
      startTimeOfDay: [''],
      endTimeOfDay: [''],
      //aadharNumber: ['', [Validators.required, Validators.minLength(12), Validators.minLength(12)]],
      gender: ['', Validators.required],
      fromTime: [''],
      toTime: [''],
      nightPermission: [],
      whomToMeet: ['', Validators.required],
      typeOfVehicle: ['none'],
      idProofType: ['', Validators.required],
      idProofNumber: ['', Validators.required],


    });

    if (this.interViewvisitorForm.valid) {
      this.disabled = true;
    }
  }
  onSelectedDocChange(event) {
    if (event.target.files.length > 0) {
      this.selectedDocument = event.target.files[0];
    }
  }
  ngOnInit() {
    // this.getAllParametersData();
    // this.onChangeOrganization("1");
    this.interViewvisitorForm.get('gender').setValue('male');
    const startDateIn = new Date();
    // console.log(startDateIn.toLocaleTimeString());
    this.interViewvisitorForm.get('fromDate').setValue(this.formatDate(new Date()));
    this.interViewvisitorForm.get('toDate').setValue(this.formatDate(new Date()));
    var newDate = new Date();
    $("#startTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":20");
    $("#endTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":20");
    this.interViewvisitorForm.get("startTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":20");
    this.interViewvisitorForm.get("endTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":20");
    this.orgEmployees = [];
    this.getOrganizationUnits();
    var unitId = this.authService.getUser().unitId;
    if(this.location.path()=="/visitor"){
    this.interViewvisitorForm.get('visitingCompanyId').setValue(unitId);
    this.interViewvisitorForm.get('visitingCompanyId').disable();
    this.onChangeOrganization(unitId);
    }
    this.interViewvisitorForm.get('idProofType').valueChanges.subscribe(val => {
      this.updateValidation(val);
    });
  }
  updateValidation(idProofType: string) {
    const idProofNumberControl = this.interViewvisitorForm.get('idProofNumber');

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

    console.log('Populate Interview work details.....');
    this.visitorData = visitorDetails;
    this.visitorId = visitorDetails.visitorId;

    this.interViewvisitorForm.get('visitorFullName').setValue(visitorDetails.visitorFullName);
    this.interViewvisitorForm.get('visitorFullName').disable();
    this.interViewvisitorForm.get('phoneNo').setValue(visitorDetails.phoneNo);
    this.interViewvisitorForm.get('phoneNo').disable();
    this.interViewvisitorForm.get('email').setValue(visitorDetails.email);
    this.interViewvisitorForm.get('email').disable();
    this.interViewvisitorForm.get('gender').setValue(visitorDetails.gender);
    this.interViewvisitorForm.get('gender').disable();
    this.interViewvisitorForm.get('comingFrom').setValue(visitorDetails.comingFrom);
    this.interViewvisitorForm.get('visitingCompanyId').setValue(visitorDetails.visitingDetails[0].visitingCompanyId);
    this.onChangeOrganization(visitorDetails.visitingDetails[0].visitingCompanyId);
    this.interViewvisitorForm.get('whomToMeet').setValue(visitorDetails.visitingDetails[0].whomToMeet);
    this.interViewvisitorForm.get('visitingPurpose').setValue(visitorDetails.visitingDetails[0].visitingPurpose);
    this.interViewvisitorForm.get('visitingPurpose').disable();
    this.interViewvisitorForm.get('startDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].startDate);
    this.interViewvisitorForm.get('startDate').disable();
    this.interViewvisitorForm.get('endDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].endDate);
    this.interViewvisitorForm.get('endDate').disable();
    this.interViewvisitorForm.get('visitorAddress').setValue(visitorDetails.visitorAddress);
    this.interViewvisitorForm.get('visitorAddress').disable();
    this.interViewvisitorForm.get('vehicleNo').setValue(visitorDetails.visitingDetails[0].vehicleNo);
    this.interViewvisitorForm.get('vehicleNo').disable();
    // this.interViewvisitorForm.get('aadharNumber').setValue(visitorDetails.aadharNumber);
    this.interViewvisitorForm.get('idProofType').setValue(visitorDetails.idProofType);
    this.interViewvisitorForm.get('idProofType').disable();
    this.interViewvisitorForm.get('idProofNumber').setValue(visitorDetails.idProofNumber);
    this.interViewvisitorForm.get('idProofNumber').disable();
    const startTime = this.convertTime(visitorDetails.visitingDetails[0].visitingSchedule[0].startTimeOfDay);
    const endTime = this.convertTime(visitorDetails.visitingDetails[0].visitingSchedule[0].endTimeOfDay);
    //const startDate = new Date(visitorDetails.visitingDetails[0].visitingSchedule[0].startDate);
    //const endDate = new Date(visitorDetails.visitingDetails[0].visitingSchedule[0].endDate);

    this.interViewvisitorForm.get('fromDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].startDate);
    this.interViewvisitorForm.get('fromDate').disable();
    this.interViewvisitorForm.get('toDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].endDate);
    //this.interViewvisitorForm.get('toDate').disable();
    this.interViewvisitorForm.get('startTimeOfDay').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].startTimeOfDay);
    //this.interViewvisitorForm.get('startTimeOfDay').disable();
    this.interViewvisitorForm.get('endTimeOfDay').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].endTimeOfDay);
  
    // this.interViewvisitorForm.get('isVIP').setValue(visitorDetails.isVIP);
    this.interViewvisitorForm.get('fromTime').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].fromTime);
    this.interViewvisitorForm.get('toTime').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].toTime);
    // this.interViewvisitorForm.get('noOfVisitors').setValue(visitorDetails.visitingDetails[0].noOfVisitors);
    this.interViewvisitorForm.get('nightPermission').setValue(visitorDetails.nightPermission);
    this.interViewvisitorForm.get('nightPermission').disable();
    this.interViewvisitorForm.get('typeOfVehicle').setValue(visitorDetails.visitingDetails[0].typeOfVehicle);
    this.interViewvisitorForm.get('typeOfVehicle').disable();
    this.isnightPermissionChecked = visitorDetails.nightPermission ? true : false;
    const isMultipleDays = visitorDetails.visitingDetails[0].visitingSchedule[0].isMultipleDays === 'Y' ? true : false;
    this.isMultipleDaysChecked = isMultipleDays;
    //this.interViewvisitorForm.get('isMultipleDaysChecked').setValue(this.isMultipleDaysChecked);
    this.approvalStatus = visitorDetails.approveStatus;
    this.rejectedRemarks = visitorDetails.rejectedRemarks;
    this.isMultipleTimesChecked = visitorDetails.visitingDetails[0].visitingSchedule[0].isMultipleTimes === 'Y' ? true : false;
    this.documentUpload = visitorDetails.interViewDoc;
    this.otp=visitorDetails.visitingDetails[0].visitingSchedule[0].otp;
    if (this.action === 'edit') {
      this.visitorDetailsId = visitorDetails.visitingDetails[0].visitorDetailsId;
      this.visitorScheduleId = visitorDetails.visitingDetails[0].visitingSchedule[0].visitingScheduleId;

      // this.interViewvisitorForm.get('visitorFullName').enable();
      // this.interViewvisitorForm.get('phoneNo').enable();
      // this.interViewvisitorForm.get('email').enable();
      // this.interViewvisitorForm.get('gender').enable();
      // //this.interViewvisitorForm.get('comingFrom').enable();
      // this.interViewvisitorForm.get('vehicleNo').enable();
      // // this.interViewvisitorForm.get('aadharNumber').enable();
      // this.interViewvisitorForm.get('idProofType').enable();
      // this.interViewvisitorForm.get('idProofNumber').enable();
      // this.interViewvisitorForm.get('visitorAddress').enable();
    } else {

      // this.interViewvisitorForm.get('visitorFullName').disable();
      // this.interViewvisitorForm.get('phoneNo').disable();
      // this.interViewvisitorForm.get('email').disable();
      // this.interViewvisitorForm.get('gender').disable();
      // //this.interViewvisitorForm.get('comingFrom').disable();
      // this.interViewvisitorForm.get('vehicleNo').disable();
      // // this.interViewvisitorForm.get('aadharNumber').disable();
      // this.interViewvisitorForm.get('idProofType').disable();
      // this.interViewvisitorForm.get('idProofNumber').disable();
      // this.interViewvisitorForm.get('visitorAddress').disable();

    }


  }
  registerVisitor() {
    if (this.interViewvisitorForm.valid) {
      this.mappingFormData();
      this.officialEntity.visitor.interviewDoc=this.documentUpload;this.savebutton = true;
      if (this.action === 'reassign') {
        this.officialEntity.visitor.visitorId = null;
        this.officialEntity.visitor.profilePicture = this.visitorData.profilePicture;
        this.officialEntity.visitor.dob = this.visitorData.dob;
        this.officialEntity.visitor.upload = this.visitorData.upload;
        this.officialEntity.visitor.approveStatus = "";
        this.officialEntity.visitor.approveStatus = "";
        this.officialEntity.visitingSchedule.otp = this.otp;
        this.officialEntity.visitingDetails.visitorDetailsId = this.visitorDetailsId;
        this.officialEntity.visitingSchedule.visitingScheduleId =this.visitorScheduleId;
        this.visitorService.saveOtherUnitVisitor(this.officialEntity).subscribe((response: any) => {
          const uploadImageData = new FormData();
          uploadImageData.append('visitorId', response.visitorId);
          if (this.selectedDocument != undefined || this.selectedDocument != null) {
            uploadImageData.append('documentUploadUrl', this.selectedDocument, this.selectedDocument.name);
            this.visitorService.uploadInterViewDocument(uploadImageData).subscribe((response: any) => {
              this.visitorService.notifyVisitorCreated();
              this.addSuccessMessage();this.savebutton = false;
              window.scrollTo(0, 0);
              this.clear();
            });
          }
          else {
            this.visitorService.notifyVisitorCreated();
            this.addSuccessMessage();this.savebutton = false;
            window.scrollTo(0, 0);
            this.clear();
          }
        });
      } else {
        this.visitorService.registerVisitor(this.officialEntity).subscribe((response: any) => {
          const uploadImageData = new FormData();
          uploadImageData.append('visitorId', response.visitorId);
          if (this.selectedDocument != undefined || this.selectedDocument != null) {
            uploadImageData.append('documentUploadUrl', this.selectedDocument, this.selectedDocument.name);
            this.visitorService.uploadInterViewDocument(uploadImageData).subscribe((response: any) => {
              this.visitorService.notifyVisitorCreated();
              this.addSuccessMessage();
              window.scrollTo(0, 0);
              this.clear();this.savebutton = false;
            });
          }
          else {
            this.visitorService.notifyVisitorCreated();
            this.addSuccessMessage();this.savebutton = false;
            window.scrollTo(0, 0);
            this.clear();
          }

        });
      }
    } else {
      window.scrollTo(0, 0);
      this.addFailureMessages();
    }
  }

  clear() {
    this.interViewvisitorForm.reset();
    this.interViewvisitorForm.get('visitorFullName').enable();
    this.interViewvisitorForm.get('phoneNo').enable();
    this.interViewvisitorForm.get('email').enable();
    this.interViewvisitorForm.get('gender').enable();
    this.interViewvisitorForm.get('comingFrom').enable();
    this.interViewvisitorForm.get('vehicleNo').enable();
    // this.interViewvisitorForm.get('aadharNumber').enable();
    this.interViewvisitorForm.get('idProofType').enable();
    this.interViewvisitorForm.get('idProofNumber').enable();
    this.interViewvisitorForm.get('visitorAddress').enable();
    this.interViewvisitorForm.get('fromDate').setValue(this.formatDate(new Date()));
    this.interViewvisitorForm.get('toDate').setValue(this.formatDate(new Date()));
    this.interViewvisitorForm.controls['visitingCompanyId'].setValue('', { onlySelf: true });
    this.interViewvisitorForm.controls['whomToMeet'].setValue('', { onlySelf: true });
    var newDate = new Date();
    this.interViewvisitorForm.get("startTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":20");
    this.interViewvisitorForm.get("endTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":20");
    $("#startTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":20");
    $("#endTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":20");
    this.interViewvisitorForm.controls['typeOfVehicle'].setValue('none', { onlySelf: true });
    this.orgEmployees = [];
    this.selectedDocument = null;
  }

  addSuccessMessage() {
    this.messageService.add({
      severity: 'success', summary: 'Visitor gate pass request generated successfully.',
      detail: '', sticky: false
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
    this.officialEntity.visitor.visitorFullName = this.interViewvisitorForm.get('visitorFullName').value;
    this.officialEntity.visitor.email = this.interViewvisitorForm.get('email').value;
    this.officialEntity.visitor.phoneNo = this.interViewvisitorForm.get('phoneNo').value;
    this.officialEntity.visitor.comingFrom = this.interViewvisitorForm.value.comingFrom;
    this.officialEntity.visitingDetails.visitingCompanyId = this.interViewvisitorForm.get('visitingCompanyId').value;
    this.officialEntity.visitingDetails.whomToMeet = this.interViewvisitorForm.get('whomToMeet').value;
    this.officialEntity.visitingDetails.vehicleNo = this.interViewvisitorForm.get('vehicleNo').value;
    this.officialEntity.visitor.visitorAddress = this.interViewvisitorForm.get('visitorAddress').value;
    // this.officialEntity.visitingDetails.noOfVisitors = this.interViewvisitorForm.value.noOfVisitors;
    // this.officialEntity.visitingDetails.listOfVisitors = this.interViewvisitorForm.value.person1 + ',' + this.interViewvisitorForm.value.person2;
    this.officialEntity.visitingDetails.visitingPurpose = this.interViewvisitorForm.get('visitingPurpose').value;
    this.officialEntity.visitingDetails.isMultiplePersonVisiting = (this.isMultipleDaysChecked) ? 'Y' : 'N';
    this.officialEntity.visitingDetails.visitingPersonId = this.authService.getUser().employeeId;
    // this.officialEntity.visitingSchedule.isApproved = this.interViewvisitorForm.value.isApproved;
    this.officialEntity.visitingSchedule.isMultipleDays = (this.isMultipleDaysChecked) ? 'Y' : 'N';
    this.officialEntity.visitingSchedule.isMultipleTimes = (this.isMultipleTimesChecked) ? 'Y' : 'N';
    // this.officialEntity.visitingSchedule.startDate = this.formatDate(this.interViewvisitorForm.value.fromDate);
    // this.officialEntity.visitingSchedule.endDate = this.formatDate(this.interViewvisitorForm.value.toDate);
    this.officialEntity.visitingSchedule.startDate = this.formatDate(this.interViewvisitorForm.get('fromDate').value);
    this.officialEntity.visitingSchedule.endDate = this.formatDate(this.interViewvisitorForm.get('toDate').value);
    
    this.officialEntity.visitingSchedule.startTimeOfDay = this.interViewvisitorForm.get('startTimeOfDay').value;
    this.officialEntity.visitingSchedule.endTimeOfDay = this.interViewvisitorForm.get('endTimeOfDay').value;
    //this.officialEntity.visitor.aadharNumber = this.interViewvisitorForm.value.aadharNumber;
    this.officialEntity.visitor.idProofType = this.interViewvisitorForm.get('idProofType').value;
    this.officialEntity.visitor.idProofNumber = this.interViewvisitorForm.get('idProofNumber').value;
    this.officialEntity.visitingDetails.typeOfVehicle = this.interViewvisitorForm.get('typeOfVehicle').value;
    this.officialEntity.visitor.gender = this.interViewvisitorForm.get('gender').value;
    this.officialEntity.visitingSchedule.fromTime = this.interViewvisitorForm.get('fromTime').value;
    this.officialEntity.visitingSchedule.toTime = this.interViewvisitorForm.get('toTime').value;
    this.officialEntity.visitingSchedule.betweenDays = this.DaysDiff(new Date(this.officialEntity.visitingSchedule.startDate), new Date(this.officialEntity.visitingSchedule.endDate));
    // this.officialEntity.visitor.isVIP = (this.isVipChecked) ? 'true' : 'false';
    this.officialEntity.visitingDetails.visitorType = "3";
    this.officialEntity.visitor.createdBy = "1";
    this.officialEntity.visitor.updatedBy = "1";
    this.officialEntity.visitor.nightPermission = (this.isnightPermissionChecked) ? 'true' : 'false';
    this.officialEntity.visitor.approveStatus = this.approvalStatus;
    this.officialEntity.visitor.approveStatus = this.rejectedRemarks;
  }


  multipleDaysChecked(event) {
    if (event.target.checked) {
      this.isMultipleDaysChecked = true;
    } else {
      this.isMultipleDaysChecked = false;
    }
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
      const hours = timeSlices[0];
      const mins = timeSlices[1];
      const secs = timeSlices[2];

      dt.setHours(Number(hours));
      dt.setMinutes(Number(mins));
      dt.setSeconds(Number(secs));

    }
    return dt;
  }
  convertDate(DateStr: string) {
    const dt = new Date();
    if (DateStr) {
      const timeSlices = DateStr.split('-');
      const year = timeSlices[0];
      const Month = timeSlices[1];
      const date = timeSlices[2];

      dt.setDate(Number(date));
      dt.setMonth(Number(Month));
      dt.setFullYear(Number(year));

    }
    return dt;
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
}
