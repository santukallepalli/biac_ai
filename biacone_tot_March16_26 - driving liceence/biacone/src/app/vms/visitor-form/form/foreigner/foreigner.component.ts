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
import { Location } from '@angular/common';
declare var $: any;
@Component({
  selector: 'app-foreigner',
  templateUrl: './foreigner.component.html',
  styleUrls: ['./foreigner.component.css']
})
export class ForeignerComponent implements OnInit, OnChanges {

  @Input() details: Visitor;
  @Input() action: string;

  foreignvisitorForm: FormGroup;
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
  isnightPermissionChecked: boolean;
  visitors: any;
  parentOrganizations: Array<Organization>;
  organizationUnits: Array<Organization>;
  visitorId: number;
  visitorDetailsId: number;
  visitorScheduleId: number;
  minimumDate = new Date();
  maximumDate = new Date(); approvalStatus = ''; rejectedRemarks = '';
  selectedVisafile: File; selectedPassportfile: File; selectedcFormfile: File;
  otp: number; savebutton = false; visitorData = new Visitor();
  constructor(private location: Location, private fb: FormBuilder, private visitorService: VisitorService, private parameterService: ParameterService,
    private employeeService: EmployeeService, private organizationService: OrganizationService,
    private messageService: MessageService, private spinnerService: Ng4LoadingSpinnerService, private authService: AuthService) {
    this.createForm();
    this.maximumDate.setDate(this.minimumDate.getDate() + 2);

  }
  createForm() {
    this.foreignvisitorForm = this.fb.group({

      visitorFullName: ['', [Validators.required, Validators.min(5), Validators.max(150), Validators.pattern('^[a-zA-Z0-9 .]*$')]],
      phoneNo: ['', [Validators.required, Validators.pattern(/^(?!(\d)\1+$)(?:\(?\+\d{1,3}\)?[- ]?|0)?\d{10}$/)]],
      email: ['', [Validators.email, Validators.pattern('^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,4}$')]],
      comingFrom: ['', [Validators.required, Validators.min(3), Validators.max(150)]],
      visitingCompanyId: ['', Validators.required],
      whomToMeet: ['', Validators.required],
      vehicleNo: [''],
      visitorAddress: ['', [Validators.required, Validators.min(10), Validators.max(500)]],
      noOfVisitors: [''],
      fromDate: [''],
      toDate: [''],
      //startDate: [''],
      //endDate: [''],
      checkInTime: [''],
      checkOutTime: [''],
      visitingPurpose: ['', [Validators.required, Validators.min(5), Validators.max(200)]],
      startTimeOfDay: [''],
      endTimeOfDay: [''],
      // aadharNumber: ['', [Validators.required]],
      gender: ['', Validators.required],
      // fromTime: [''],
      // toTime: [''],
      person1: [''],
      person2: [''],
      person3: [''],
      person4: [''],
      person5: [''],
      isVIP: [''],
      passportNumber: ['', [Validators.required, Validators.pattern('^[A-Za-z0-9]*$')]],
      visaType: ['', [Validators.required, Validators.pattern('^[A-Za-z0-9]*$')]],
      visaNumber: ['', [Validators.required, Validators.pattern('^[A-Za-z0-9]*$')]],
      nationality: ['', [Validators.required, Validators.min(5), Validators.max(150), Validators.pattern('^[a-zA-Z ]*$')]],
      visa: [''],
      passport: [''],
      cform: [''],
      visafileSource: [''],
      passportfileSource: [''],
      cformfileSource: [''],
      nightPermission: [],
      visaExpiryDate: [],
      multipleEntry: [],
      typeOfVehicle: ['none'],
    });

    if (this.foreignvisitorForm.valid) {
      this.disabled = true;
    }
  }
  onVisaFileChange(event) {
    if (event.target.files.length > 0) {
      const file = event.target.files[0];
      this.selectedVisafile = event.target.files[0];
    }
  }
  onPassportFileChange(event) {
    if (event.target.files.length > 0) {
      this.selectedPassportfile = event.target.files[0];
    }
  }
  oncformFileChange(event) {
    if (event.target.files.length > 0) {
      this.selectedcFormfile = event.target.files[0];
    }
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

  ngOnInit() {
    // this.getAllParametersData();
    // this.onChangeOrganization("1");
    this.foreignvisitorForm.get('gender').setValue('male');
    this.foreignvisitorForm.get('multipleEntry').setValue('false');
    const startDateIn = new Date();
    // console.log(startDateIn.toLocaleTimeString());
    const CheckTimeIn = this.convertTime(startDateIn.toLocaleTimeString());
    this.foreignvisitorForm.get('fromDate').setValue(this.formatDate(new Date()));
    this.foreignvisitorForm.get('toDate').setValue(this.formatDate(new Date()));
    var newDate = new Date();
    this.foreignvisitorForm.get("startTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":15");
    this.foreignvisitorForm.get("endTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":15");
    this.foreignvisitorForm.get("visaExpiryDate").setValue(this.formatDate(new Date()));

    $("#startTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":15");
    $("#endTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":15");
    this.orgEmployees = [];
    this.getOrganizationUnits();
    var unitId = this.authService.getUser().unitId;
    if (this.location.path() == "/visitor") {
      this.foreignvisitorForm.get('visitingCompanyId').setValue(unitId);
      this.foreignvisitorForm.get('visitingCompanyId').disable();
      this.onChangeOrganization(unitId);
    }

  }


  populateVisitorDetails(visitorDetails: Visitor) {

    console.log('Populate Foreigner work details.....');
    this.visitorData = visitorDetails;
    this.visitorId = visitorDetails.visitorId;

    this.foreignvisitorForm.get('visitorFullName').setValue(visitorDetails.visitorFullName);
    this.foreignvisitorForm.get('visitorFullName').disable();
    this.foreignvisitorForm.get('phoneNo').setValue(visitorDetails.phoneNo);
    this.foreignvisitorForm.get('phoneNo').disable();
    this.foreignvisitorForm.get('email').setValue(visitorDetails.email);
    this.foreignvisitorForm.get('email').disable();
    this.foreignvisitorForm.get('gender').setValue(visitorDetails.gender);
    this.foreignvisitorForm.get('gender').disable();
    this.foreignvisitorForm.get('nationality').setValue(visitorDetails.nationality);
    this.foreignvisitorForm.get('nationality').disable();
    this.foreignvisitorForm.get('passportNumber').setValue(visitorDetails.passportNumber);
    this.foreignvisitorForm.get('passportNumber').disable();
    this.foreignvisitorForm.get('visaType').setValue(visitorDetails.visaType);
    this.foreignvisitorForm.get('visaType').disable();
    this.foreignvisitorForm.get('visaNumber').setValue(visitorDetails.visaNumber);
    this.foreignvisitorForm.get('visaNumber').disable();
    this.foreignvisitorForm.get('comingFrom').setValue(visitorDetails.comingFrom);
    this.foreignvisitorForm.get('comingFrom').disable();
    this.foreignvisitorForm.get('visitingCompanyId').setValue(visitorDetails.visitingDetails[0].visitingCompanyId);
    this.onChangeOrganization(visitorDetails.visitingDetails[0].visitingCompanyId);
    this.foreignvisitorForm.get('whomToMeet').setValue(visitorDetails.visitingDetails[0].whomToMeet);
    this.foreignvisitorForm.get('visitingPurpose').setValue(visitorDetails.visitingDetails[0].visitingPurpose);
    this.foreignvisitorForm.get('visitingPurpose').disable();
    //this.foreignvisitorForm.get('startDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].startDate);
    //this.foreignvisitorForm.get('endDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].endDate);

    this.foreignvisitorForm.get('visitorAddress').setValue(visitorDetails.visitorAddress);
    this.foreignvisitorForm.get('visitorAddress').disable();
    this.foreignvisitorForm.get('vehicleNo').setValue(visitorDetails.visitingDetails[0].vehicleNo);
    this.foreignvisitorForm.get('vehicleNo').disable();
    this.foreignvisitorForm.get('nightPermission').setValue(visitorDetails.nightPermission);
    this.foreignvisitorForm.get('nightPermission').disable();
    this.isnightPermissionChecked = visitorDetails.nightPermission ? true : false;
    this.foreignvisitorForm.get('typeOfVehicle').setValue(visitorDetails.visitingDetails[0].typeOfVehicle);
    this.foreignvisitorForm.get('typeOfVehicle').disable();


    // this.foreignvisitorForm.get('aadharNumber').setValue(visitorDetails.aadharNumber);

    //const startTime = this.convertTime(visitorDetails.visitingDetails[0].visitingSchedule[0].startTimeOfDay);
    //const endTime = this.convertTime(visitorDetails.visitingDetails[0].visitingSchedule[0].endTimeOfDay);
    //const startDate = new Date(visitorDetails.visitingDetails[0].visitingSchedule[0].startDate);
    //const endDate = new Date(visitorDetails.visitingDetails[0].visitingSchedule[0].endDate);
    this.foreignvisitorForm.get('fromDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].startDate);
    this.foreignvisitorForm.get('fromDate').disable();
    this.foreignvisitorForm.get('toDate').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].endDate);
    this.foreignvisitorForm.get('startTimeOfDay').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].startTimeOfDay);
    //this.foreignvisitorForm.get('startTimeOfDay').disable();
    this.foreignvisitorForm.get('endTimeOfDay').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].endTimeOfDay);
    //this.foreignvisitorForm.get('endTimeOfDay').disable();
    this.foreignvisitorForm.get('isVIP').setValue(visitorDetails.isVIP);
    this.foreignvisitorForm.get('isVIP').disable();
    // this.foreignvisitorForm.get('fromTime').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].fromTime);
    // this.foreignvisitorForm.get('toTime').setValue(visitorDetails.visitingDetails[0].visitingSchedule[0].toTime);
    this.foreignvisitorForm.get('noOfVisitors').setValue(visitorDetails.visitingDetails[0].noOfVisitors);
    this.foreignvisitorForm.get('noOfVisitors').disable();
    this.foreignvisitorForm.get('visaExpiryDate').setValue(new Date(visitorDetails.visaExpiryDate));
    this.foreignvisitorForm.get('visaExpiryDate').disable();
    this.approvalStatus = visitorDetails.approveStatus;
    this.rejectedRemarks = visitorDetails.rejectedRemarks;
    this.foreignvisitorForm.get('multipleEntry').setValue(visitorDetails.multipleEntry);
    this.foreignvisitorForm.get('multipleEntry').disable();
    const isMultipleDays = visitorDetails.visitingDetails[0].visitingSchedule[0].isMultipleDays === 'Y' ? true : false;
    this.isMultipleDaysChecked = isMultipleDays;
    this.officialEntity.visitor.approveStatus = this.approvalStatus;
    this.officialEntity.visitor.approveStatus = this.rejectedRemarks;
    this.isMultipleTimesChecked = visitorDetails.visitingDetails[0].visitingSchedule[0].isMultipleTimes === 'Y' ? true : false;
    const listOfVisitors = visitorDetails.additionalVisitor;
    for (let i = 0; listOfVisitors.length > i; i++) {
      this.foreignvisitorForm.get('person' + (i + 1)).setValue(listOfVisitors[i].personName);
      this.foreignvisitorForm.get('person' + (i + 1)).disable();

    }
    this.otp = visitorDetails.visitingDetails[0].visitingSchedule[0].otp;
    this.isVipChecked = visitorDetails.isVIP === 'true' ? true : false;
    this.isnightPermissionChecked = visitorDetails.nightPermission;
    if (this.action === 'edit') {
      this.visitorDetailsId = visitorDetails.visitingDetails[0].visitorDetailsId;
      this.visitorScheduleId = visitorDetails.visitingDetails[0].visitingSchedule[0].visitingScheduleId;

      // this.foreignvisitorForm.get('visitorFullName').enable();
      // this.foreignvisitorForm.get('phoneNo').enable();
      // this.foreignvisitorForm.get('email').enable();
      // this.foreignvisitorForm.get('gender').enable();
      // this.foreignvisitorForm.get('comingFrom').enable();
      // this.foreignvisitorForm.get('vehicleNo').enable();
      // this.foreignvisitorForm.get('visitorAddress').enable();

    } else {

      // this.foreignvisitorForm.get('visitorFullName').disable();
      // this.foreignvisitorForm.get('phoneNo').disable();
      // this.foreignvisitorForm.get('email').disable();
      // this.foreignvisitorForm.get('gender').disable();
      // this.foreignvisitorForm.get('comingFrom').disable();
      // this.foreignvisitorForm.get('vehicleNo').disable();
      // // this.foreignvisitorForm.get('aadharNumber').disable();
      // this.foreignvisitorForm.get('visitorAddress').disable();

    }
  }

  registerVisitor() {
    this.spinnerService.show();
    console.log('Inside register Visitor');




    if (this.foreignvisitorForm.valid) {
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
        this.visitorService.saveOtherUnitVisitor(this.officialEntity).subscribe((response: any) => {
          const formData = new FormData();
          if (this.selectedVisafile != undefined) {
            formData.append('visaUrl', this.selectedVisafile, this.selectedVisafile.name);
          } if (this.selectedPassportfile != undefined) {
            formData.append('passportUrl', this.selectedPassportfile, this.selectedPassportfile.name);
          } if (this.selectedcFormfile != undefined) {
            formData.append('cFormUrl', this.selectedcFormfile, this.selectedcFormfile.name);
          } formData.append('visitorId', response.visitorId);
          this.visitorService.foreignvisitoruploaddocument(formData).subscribe((response: any) => {

          });
          this.visitorService.notifyVisitorCreated();
          window.scrollTo(0, 0);
          this.addSuccessMessage(); this.savebutton = false;
          this.clear();
        });
      } else {
        this.visitorService.registerVisitor(this.officialEntity).subscribe((response: any) => {
          const formData = new FormData();
          if (this.selectedVisafile != undefined) {
            formData.append('visaUrl', this.selectedVisafile, this.selectedVisafile.name);
          } if (this.selectedPassportfile != undefined) {
            formData.append('passportUrl', this.selectedPassportfile, this.selectedPassportfile.name);
          } if (this.selectedcFormfile != undefined) {
            formData.append('cFormUrl', this.selectedcFormfile, this.selectedcFormfile.name);
          } formData.append('visitorId', response.visitorId);
          this.visitorService.foreignvisitoruploaddocument(formData).subscribe((response: any) => {

          });
          this.visitorService.notifyVisitorCreated();
          window.scrollTo(0, 0); this.savebutton = false;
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
    this.foreignvisitorForm.reset();
    this.foreignvisitorForm.get('visitorFullName').enable();
    this.foreignvisitorForm.get('phoneNo').enable();
    this.foreignvisitorForm.get('email').enable();
    this.foreignvisitorForm.get('gender').enable();
    this.foreignvisitorForm.get('comingFrom').enable();
    this.foreignvisitorForm.get('vehicleNo').enable();
    this.foreignvisitorForm.get('visitorAddress').enable();
    this.foreignvisitorForm.get('fromDate').setValue(this.formatDate(new Date()));
    this.foreignvisitorForm.get('toDate').setValue(this.formatDate(new Date()));
    this.foreignvisitorForm.get('visaExpiryDate').setValue(this.formatDate(new Date()));
    this.foreignvisitorForm.controls['visitingCompanyId'].setValue('', { onlySelf: true });
    this.foreignvisitorForm.controls['whomToMeet'].setValue('', { onlySelf: true });
    this.foreignvisitorForm.controls['typeOfVehicle'].setValue('none', { onlySelf: true });
    var newDate = new Date();
    this.foreignvisitorForm.get("startTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":15");
    this.foreignvisitorForm.get("endTimeOfDay").setValue(newDate.getHours() + ":" + newDate.getMinutes() + ":15");
    $("#startTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":15");
    $("#endTimeOfDay").val(newDate.getHours() + ":" + newDate.getMinutes() + ":15");
    this.foreignvisitorForm.get('multipleEntry').setValue('false');
    this.orgEmployees = [];
  }

  addSuccessMessage() {
    this.messageService.add({ severity: 'success', summary: 'Visitor gate pass request generated successfully.', detail: '', sticky: false });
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
    this.officialEntity.visitor.visitorFullName = this.foreignvisitorForm.get('visitorFullName').value;
    this.officialEntity.visitor.email = this.foreignvisitorForm.get('email').value;
    this.officialEntity.visitor.phoneNo = this.foreignvisitorForm.get('phoneNo').value;
    this.officialEntity.visitor.comingFrom = this.foreignvisitorForm.get('comingFrom').value;
    this.officialEntity.visitingDetails.visitingCompanyId = this.foreignvisitorForm.get('visitingCompanyId').value;
    this.officialEntity.visitingDetails.whomToMeet = this.foreignvisitorForm.get('whomToMeet').value;
    this.officialEntity.visitingDetails.vehicleNo = this.foreignvisitorForm.get('vehicleNo').value;
    this.officialEntity.visitor.visitorAddress = this.foreignvisitorForm.get('visitorAddress').value;
    this.officialEntity.visitingDetails.noOfVisitors = this.foreignvisitorForm.get('noOfVisitors').value;
    this.officialEntity.visitor.nationality = this.foreignvisitorForm.get('nationality').value;
    this.officialEntity.visitor.visaNumber = this.foreignvisitorForm.get('visaNumber').value;
    this.officialEntity.visitor.passportNumber = this.foreignvisitorForm.get('passportNumber').value;
    this.officialEntity.visitor.visaType = this.foreignvisitorForm.get('visaType').value;
    this.officialEntity.visitingDetails.listOfVisitors = '';
    this.officialEntity.visitingDetails.visitingPurpose = this.foreignvisitorForm.get('visitingPurpose').value;
    this.officialEntity.visitingDetails.isMultiplePersonVisiting = (this.isMultipleDaysChecked) ? 'Y' : 'N';
    //this.officialEntity.visitingSchedule.isApproved = this.foreignvisitorForm.get('isApproved').value;
    this.officialEntity.visitingSchedule.isMultipleDays = (this.isMultipleDaysChecked) ? 'Y' : 'N';
    this.officialEntity.visitingSchedule.isMultipleTimes = (this.isMultipleTimesChecked) ? 'Y' : 'N';
    // this.officialEntity.visitingSchedule.startDate = this.foreignvisitorForm.value.fromDate;
    // this.officialEntity.visitingSchedule.endDate = this.foreignvisitorForm.value.toDate;
    this.officialEntity.visitingSchedule.startDate = this.formatDate(this.foreignvisitorForm.get('fromDate').value);
    this.officialEntity.visitingSchedule.endDate = this.formatDate(this.foreignvisitorForm.get('toDate').value);
    this.officialEntity.visitingDetails.visitingPersonId = this.authService.getUser().employeeId;
    this.officialEntity.visitingDetails.typeOfVehicle = this.foreignvisitorForm.get('typeOfVehicle').value
    // this.officialEntity.visitor.aadharNumber = this.foreignvisitorForm.value.aadharNumber;
    this.officialEntity.visitor.gender = this.foreignvisitorForm.get('gender').value
    this.officialEntity.visitingSchedule.startTimeOfDay = this.foreignvisitorForm.get('startTimeOfDay').value;
    this.officialEntity.visitingSchedule.endTimeOfDay = this.foreignvisitorForm.get('endTimeOfDay').value;
    this.officialEntity.visitingSchedule.betweenDays = this.DaysDiff(new Date(this.officialEntity.visitingSchedule.startDate), new Date(this.officialEntity.visitingSchedule.endDate))
    // this.officialEntity.visitingSchedule.fromTime = this.foreignvisitorForm.value.fromTime;
    // this.officialEntity.visitingSchedule.toTime = this.foreignvisitorForm.value.toTime ;
    this.officialEntity.visitor.isVIP = (this.isVipChecked) ? 'true' : 'false';
    this.officialEntity.visitor.nightPermission = (this.isnightPermissionChecked) ? 'true' : 'false';
    this.officialEntity.visitingDetails.visitorType = "2";
    this.officialEntity.visitor.createdBy = "1";
    this.officialEntity.visitor.updatedBy = "1";
    this.officialEntity.visitor.visaExpiryDate = this.formatDate(this.foreignvisitorForm.get('visaExpiryDate').value);

    this.officialEntity.visitor.multipleEntry = this.foreignvisitorForm.get('multipleEntry').value;


    if (this.foreignvisitorForm.value.person1 && this.foreignvisitorForm.value.person1 !== '') {
      this.officialEntity.additionalVisitor[0].personName = this.foreignvisitorForm.get('person1').value;
    }

    if (this.foreignvisitorForm.value.person2 && this.foreignvisitorForm.value.person2 !== '') {
      this.officialEntity.additionalVisitor[1].personName = this.foreignvisitorForm.get('person2').value;

    }

    if (this.foreignvisitorForm.value.person3 && this.foreignvisitorForm.value.person3 !== '') {
      this.officialEntity.additionalVisitor[2].personName = this.foreignvisitorForm.get('person3').value;

    }

    if (this.foreignvisitorForm.value.person4 && this.foreignvisitorForm.value.person4 !== '') {
      this.officialEntity.additionalVisitor[3].personName = this.foreignvisitorForm.get('person4').value;

    }

    if (this.foreignvisitorForm.value.person5 && this.foreignvisitorForm.value.person5 !== '') {
      this.officialEntity.additionalVisitor[4].personName = this.foreignvisitorForm.get('person5').value;

    }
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
      console.log("this hour " + timeSlices[0]);
      console.log("this Minit " + timeSlices[1]);
      console.log("this sec " + timeSlices[2]);
      const hours = timeSlices[0];
      const mins = timeSlices[1];
      const secs = timeSlices[2];

      dt.setHours(Number(hours));
      dt.setMinutes(Number(mins));
      dt.setSeconds(Number(secs));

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

