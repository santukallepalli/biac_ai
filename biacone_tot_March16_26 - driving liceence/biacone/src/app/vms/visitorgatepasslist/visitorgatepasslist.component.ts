import { Component, OnInit, ViewChild, ElementRef, OnDestroy, AfterViewInit } from '@angular/core';
import { VisitorService } from '../../visitor.service';
import { Observable, Subject, BehaviorSubject } from 'rxjs';
import { Visitor } from '../models/visitor.model';
import { DataTableDirective } from 'angular-datatables';
import { OrganizationService } from 'src/app/admin/organization.service';
import { EmployeeService } from 'src/app/admin/employee.service';
import { Employee } from 'src/app/admin/models/employee.model';
import { Organization } from 'src/app/admin/models/organization.model';
import { SelectItem } from 'primeng/api';
import { FormGroup, FormBuilder } from '@angular/forms';
import { VisitingDetails } from '../models/visitingDetails.model';
import { Output, EventEmitter } from '@angular/core';
import { DatePipe } from '@angular/common'
import { MessageService } from 'primeng/api';
import { AuthService } from '../../auth.service';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { VisitorTransactionService } from '../../visitortransaction.service';
import { VisitorGateTransactionModel, VisitorUnitTransactionModel, AdditionalVisitorGateTransactionModel, AdditionalVisitorUnitTransactionModel, MVisitorTransactionModel } from '../models/visitingTransaction.model';
@Component({
  selector: 'app-visitorgatepasslist',
  templateUrl: './visitorgatepasslist.component.html',
  styleUrls: ['./visitorgatepasslist.component.css']
})
export class VisitorgatepasslistComponent implements OnInit {

  showOfficialForm: boolean;
  showForeignerForm: boolean;
  showInterviewForm: boolean;
  showOnedayForm: boolean;
  showBlockreason: boolean
  showPhotopopup: boolean;
  visitorForm: FormGroup;
  visitorFormDetails = [];
  selectedVisitorId: number;
  action = '';
  visitorprofilePicture = '';
  savebutton = false;
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject();
  reasonInput = '';
  employees: Array<Employee>;
  public visitors: Array<Visitor>;

  fromDate: Date;
  toDate: Date;
  statusList: [];
  status = 'IN';

  searchText: string;
  orgs: Array<Organization> = [];

  visitortransactionlst: Array<MVisitorTransactionModel> = [];
  addvisitortransactionlst: Array<MVisitorTransactionModel> = [];
  orgEmployees: Array<{ org: number, employees: Array<Employee> }> = [];
  isExpanded = false; addisExpand = false;
  remarks = '';
  entryNumberForFooter: any = 5;
  closeResult: string;
  constructor(private fb: FormBuilder, private visitorService: VisitorService, private orgService: OrganizationService,
    private empService: EmployeeService, private datepipe: DatePipe, private messageService: MessageService, private authService: AuthService, private modalService: NgbModal, private visitorTransacService: VisitorTransactionService) {
    this.createVisitorForm();
    this.retrieveEmployees();
    this.visitorService.visitorCreatedObservable.subscribe((resp: boolean) => {
      if (resp) {
        this.getVisitors();
      }
    });
  }

  ngOnInit() {
    this.visitors = [];
    this.visitorFormDetails = [];
    this.getOrganizationUnits();
    this.getVisitors();
    this.dtOptions = {
      dom: 'Bfrtip',
      searching: true,
      buttons: [
        {
          extend: 'print',
          text: '  <i class="fa fa-print"></i> ',
          titleAttr: 'Print',
          exportOptions: {
            columns: [1, 2, 3, 4, 5, 6, 7, 8, 22]
          },
        },
        {
          extend: 'pdf',
          title: 'Visitors',
          filename: 'Visitors-' + this.formatDatebyDate(new Date()),
          exportOptions: {
            columns: [1, 2, 3, 4, 5, 6, 7, 8, 22]
          },
          text: '<i class="fa fa-file-pdf-o"></i> ',
          orientation: 'landscape',
          titleAttr: 'Pdf'

        }, {
          extend: 'excel',
          title: 'Visitors',
          filename: 'Visitors-' + this.formatDatebyDate(new Date()),
          exportOptions: {
            columns: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35,36,37,38]
          },
          text: '<i class="fa fa-file-excel-o"></i> ',
          titleAttr: 'Excel'
        }]


    };
  }

  rerender(): void {
    this.dtElement.dtInstance.then((dtInstance: DataTables.Api) => {
      // Destroy the table first
      dtInstance.destroy();
      // Call the dtTrigger to rerender again
      this.dtTrigger.next();
    });
  }

  ngAfterViewInit(): void {
    this.dtTrigger.next();
  }

  getVisitors() {
    var UnitId = this.authService.getUser().unitId;
    // this.visitorService.getVisitorListByStatus('REGISTERED', UnitId).subscribe((response: any) => {
    //   this.visitors = response;
    //   console.log('Visitors count::::', this.visitors.length);
    //   this.rerender();
    // });
    this.visitorSearch('');
  }

  onSearchChange(searchValue: string): void {

  }

  ngOnDestroy(): void {
    this.dtTrigger.unsubscribe();
  }

  getOrganizationUnits() {
    // console.log('getOrganizationUnits');
    this.orgService.getOrganizationUnits().subscribe((response: any) => {
      this.orgs = response;
      for (const org of this.orgs) {
        this.getEmployees(org.orgId);
      }
    });
  }

  getEmployees(unitId: number) {
    this.empService.retrieveOrganizationEmployees(unitId).subscribe((response: any) => {
      this.orgEmployees.push({ org: unitId, employees: response });
    });
  }

  getOrganization(visitor: Visitor): string {

    for (const org of this.orgs) {
      if (visitor.visitingDetails) {
        if (org.orgId == visitor.visitingDetails[0].visitingCompanyId) {
          return org.orgCode;
        }
      } else {
        console.log('VisitorId : ' + visitor.visitorId);
      }
    }
    return '';
  }

  getEmployee(visitor: Visitor) {
    for (const orgEmp of this.orgEmployees) {
      if (visitor.visitingDetails) {
        if (orgEmp.org == visitor.visitingDetails[0].visitingCompanyId) {
          for (const emp of orgEmp.employees) {
            if (emp.employeeId == visitor.visitingDetails[0].whomToMeet) {
              return emp.firstName + ' ' + emp.lastName;
            }
          }
        }
      }
    }
    return '';
  }
  getvisitortype(visitortype: number) {
    if (visitortype == 1) {
      return "Domestic";
    } else if (visitortype == 2) {
      return "Foreigner";
    } else if (visitortype == 3) {
      return "Interview";
    } else if (visitortype == 4) {
      return "Temporary Pass";
    } else if (visitortype == 5) {
      return "Vehicle Gate Pass";
    }
    return "";
  }
  retrieveEmployees() {
    this.empService.retrieveAllEmployees().subscribe((response: any) => {
      this.employees = response; 
      // this.rerender();

    });
  }
  getEmployeeRequest(visitor: Visitor) {
    if (visitor.visitingDetails[0].visitingPersonId) {
      for (const emp of this.employees) {
        if (emp.employeeId == visitor.visitingDetails[0].visitingPersonId) {
          return emp.firstName + ' ' + emp.lastName;
        }

      }
    }
    return '';
  }
  createVisitorForm() {
    this.visitorForm = this.fb.group({
      visitorFullName: [],
      phoneNo: [],
      email: [],
      companyname: []
    });
  }
  onRadioChange(visitorId: number) {
    this.selectedVisitorId = visitorId;
    if (this.action === 'edit') {
      this.visitorService.editVisitor(visitorId, this.action);
    } else if (this.action === 'reassign') {
      this.visitorService.editVisitor(visitorId, this.action);
    } else if (this.action === 'block') {
      this.showBlockreason = true; this.reasonInput = '';
      //this.visitorService.blockVisitor(visitorId).subscribe((result: any) => {
      //  alert('Visitor blocked successfully');
      //});
    }
  }

  performAction() {
    if (this.selectedVisitorId) {
      if (this.action === 'edit') {
        this.visitorService.editVisitor(this.selectedVisitorId, this.action);
      } else if (this.action === 'reassign') {
        this.visitorService.editVisitor(this.selectedVisitorId, this.action);
      } else if (this.action === 'block') {
        this.visitorService.blockVisitor(this.selectedVisitorId).subscribe((result: any) => {
          alert('Visitor blocked successfully');
        });
      }
    }
  }
  Photopopup(profilePicture) {
    this.showPhotopopup = true;
    this.visitorprofilePicture = profilePicture;
  }
  dialogPhotopopupclose() {
    this.showPhotopopup = false;
  }

  blockReasonSubmit() {
    // alert(this.reasonInput);
    //alert(this.selectedVisitorId);
    this.showBlockreason = false;
  }
  Photopopupmodal(content, profilePicture) {

    this.visitorprofilePicture = profilePicture;
    this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
      this.closeResult = `Closed with: ${result}`;

    }, (reason) => {
      this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    });

  }
  splittimefun(timeval: string) {
    var time = "";
    if (timeval != null && timeval != "") {

      var splittotime = timeval.split(":");
      time = splittotime[0] + ":" + splittotime[1];
    }
    return time;
  }
  openViewForm(content, visitorId: number, visitorType: number) {
    this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
      this.closeResult = `Closed with: ${result}`;

    }, (reason) => {
      this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    });
    this.isExpanded = false; this.visitortransactionlst = []; this.addvisitortransactionlst = []; this, this.addisExpand = false;
    this.visitorService.GetVisitorTransactions(visitorId, 3).subscribe((visitortrans: any) => {
      this.visitortransactionlst = visitortrans;
      console.log(visitortrans);
      this.visitorService.GetVisitorTransactions(visitorId, 4).subscribe((addvisitortrans: any) => {
        this.addvisitortransactionlst = addvisitortrans;
      });
    });
    if (visitorType == 1) {


      this.showOfficialForm = true;
      this.showForeignerForm = false;
      this.showInterviewForm = false;
      this.showOnedayForm = false;
      console.log('hi its Official:::');
      for (const visitor of this.visitors) {
        // console.log(this.visitors);
        if (visitor.visitorId === visitorId) {
          const unitName = this.getOrganization(visitor);
          const employeeName = this.getEmployee(visitor);
          this.visitorFormDetails = [{
            visitorType: 'Domestic',
            visitorFullName: visitor.visitorFullName,
            phoneNo: visitor.phoneNo,
            email: visitor.email,
            comingFrom: visitor.comingFrom,
            unit: unitName,
            whomToMeet: employeeName,
            vehicleNo: visitor.visitingDetails[0].vehicleNo,
            purposeOfVisit: visitor.visitingDetails[0].visitingPurpose,
            address: visitor.visitorAddress,
            aadharNumber: visitor.aadharNumber,
            startTimeOfDay: visitor.visitingDetails[0].visitingSchedule[0].startTimeOfDay,
            endTimeOfDay: visitor.visitingDetails[0].visitingSchedule[0].endTimeOfDay,
            startDate: visitor.visitingDetails[0].visitingSchedule[0].startDate,
            endDate: visitor.visitingDetails[0].visitingSchedule[0].endDate,
            gender: visitor.gender,
            isVIP: visitor.isVIP,
            profilePicture: visitor.profilePicture,
            otp: visitor.visitingDetails[0].visitingSchedule[0].otp,
            fromTime: visitor.visitingDetails[0].visitingSchedule[0].fromTime,
            toTime: visitor.visitingDetails[0].visitingSchedule[0].toTime,
            additionalVisitor: visitor.additionalVisitor,
            visitorId: visitor.visitorId,
            status: visitor.status,
            visitingScheduleId: visitor.visitingDetails[0].visitingSchedule[0].visitingScheduleId,
            typeofVehicle: visitor.visitingDetails[0].typeOfVehicle,
            mainGateStatus: visitor.visitingDetails[0].visitingSchedule[0].mainGateStatus,
            unitCheckIn: visitor.visitingDetails[0].visitingSchedule[0].unitCheckIn,
            unitCheckOut: visitor.visitingDetails[0].visitingSchedule[0].unitCheckOut,
            remarks: visitor.visitingDetails[0].visitingSchedule[0].remarks,
            // noOfVisitors : visitor.visitingDetails[0].noOfVisitors,
            idProofNumber: visitor.idProofNumber,
            idProofType: visitor.idProofType,

          }];
          break;
        }
      }
    } else if (visitorType == 2) {

      this.showForeignerForm = true;
      this.showOfficialForm = false;
      this.showInterviewForm = false;
      this.showOnedayForm = false;

      // console.log('hi its Foreigner:::', visitorId);
      for (const visitor of this.visitors) {
        console.log(this.visitors);
        if (visitor.visitorId === visitorId) {
          const unitName = this.getOrganization(visitor);
          const employeeName = this.getEmployee(visitor);
          this.visitorFormDetails = [{
            visitorType: 'Foreigner',
            visitorFullName: visitor.visitorFullName,
            phoneNo: visitor.phoneNo,
            email: visitor.email,
            comingFrom: visitor.comingFrom,
            unit: unitName,
            whomToMeet: employeeName,
            vehicleNo: visitor.visitingDetails[0].vehicleNo,
            purposeOfVisit: visitor.visitingDetails[0].visitingPurpose,
            address: visitor.visitorAddress,
            nationality: visitor.nationality,
            visaType: visitor.visaType,
            passportNumber: visitor.passportNumber,
            visaNumber: visitor.visaNumber,
            startTimeOfDay: visitor.visitingDetails[0].visitingSchedule[0].startTimeOfDay,
            endTimeOfDay: visitor.visitingDetails[0].visitingSchedule[0].endTimeOfDay,
            startDate: visitor.visitingDetails[0].visitingSchedule[0].startDate,
            endDate: visitor.visitingDetails[0].visitingSchedule[0].endDate,
            gender: visitor.gender,
            isVIP: visitor.isVIP,
            noOfVisitors: visitor.visitingDetails[0].noOfVisitors,
            profilePicture: visitor.profilePicture,
            otp: visitor.visitingDetails[0].visitingSchedule[0].otp,
            fromTime: visitor.visitingDetails[0].visitingSchedule[0].fromTime,
            toTime: visitor.visitingDetails[0].visitingSchedule[0].toTime,
            additionalVisitor: visitor.additionalVisitor,
            visitorId: visitor.visitorId,
            status: visitor.status,
            visitingScheduleId: visitor.visitingDetails[0].visitingSchedule[0].visitingScheduleId,
            typeofVehicle: visitor.visitingDetails[0].typeOfVehicle,
            mainGateStatus: visitor.visitingDetails[0].visitingSchedule[0].mainGateStatus,
            idProofNumber: visitor.idProofNumber,
            idProofType: visitor.idProofType,
            visaFile: visitor.visaFile,
            visaExpiryDate: visitor.visaExpiryDate,
            passportFile: visitor.passportFile,
            cForm: visitor.cForm,
            unitCheckIn: visitor.visitingDetails[0].visitingSchedule[0].unitCheckIn,
            unitCheckOut: visitor.visitingDetails[0].visitingSchedule[0].unitCheckOut,
            remarks: visitor.visitingDetails[0].visitingSchedule[0].remarks,
          }];
          break;
        }
      }
    } else if (visitorType == 3) {

      this.showForeignerForm = false;
      this.showOfficialForm = false;
      this.showInterviewForm = true;
      this.showOnedayForm = false;

      // console.log('hi its Interview:::', visitorId);
      for (const visitor of this.visitors) {
        // console.log(this.visitors);
        if (visitor.visitorId === visitorId) {
          const unitName = this.getOrganization(visitor);
          const employeeName = this.getEmployee(visitor);

          this.visitorFormDetails = [{
            visitorType: 'Interview',
            visitorFullName: visitor.visitorFullName,
            phoneNo: visitor.phoneNo,
            email: visitor.email,
            comingFrom: visitor.comingFrom,
            unit: unitName,
            whomToMeet: employeeName,
            vehicleNo: visitor.visitingDetails[0].vehicleNo,
            purposeOfVisit: visitor.visitingDetails[0].visitingPurpose,
            address: visitor.visitorAddress,
            aadharNumber: visitor.aadharNumber,
            startTimeOfDay: visitor.visitingDetails[0].visitingSchedule[0].startTimeOfDay,
            endTimeOfDay: visitor.visitingDetails[0].visitingSchedule[0].endTimeOfDay,
            startDate: visitor.visitingDetails[0].visitingSchedule[0].startDate,
            endDate: visitor.visitingDetails[0].visitingSchedule[0].endDate,
            gender: visitor.gender,
            profilePicture: visitor.profilePicture,
            otp: visitor.visitingDetails[0].visitingSchedule[0].otp,
            fromTime: visitor.visitingDetails[0].visitingSchedule[0].fromTime,
            toTime: visitor.visitingDetails[0].visitingSchedule[0].toTime,
            visitorId: visitor.visitorId,
            status: visitor.status,
            visitingScheduleId: visitor.visitingDetails[0].visitingSchedule[0].visitingScheduleId,
            typeofVehicle: visitor.visitingDetails[0].typeOfVehicle,
            mainGateStatus: visitor.visitingDetails[0].visitingSchedule[0].mainGateStatus,
            interdocument: visitor.interViewDoc,
            idProofNumber: visitor.idProofNumber,
            idProofType: visitor.idProofType,
            unitCheckIn: visitor.visitingDetails[0].visitingSchedule[0].unitCheckIn,
            unitCheckOut: visitor.visitingDetails[0].visitingSchedule[0].unitCheckOut,
            remarks: visitor.visitingDetails[0].visitingSchedule[0].remarks,
          }];
          break;
        }
      }
    } else if (visitorType == 4) {

      this.showInterviewForm = false;
      this.showForeignerForm = false;
      this.showOfficialForm = false;
      this.showOnedayForm = true;

      // console.log('hi its Oneday:::', visitorId);
      for (const visitor of this.visitors) {
        // console.log(this.visitors);
        if (visitor.visitorId === visitorId) {

          const unitName = this.getOrganization(visitor);
          const employeeName = this.getEmployee(visitor);

          this.visitorFormDetails = [{
            visitorType: 'Temporary Pass',
            visitorFullName: visitor.visitorFullName,
            phoneNo: visitor.phoneNo,
            // email : visitor.email,
            comingFrom: visitor.comingFrom,
            unit: unitName,
            whomToMeet: employeeName,
            vehicleNo: visitor.visitingDetails[0].vehicleNo,
            purposeOfVisit: visitor.visitingDetails[0].visitingPurpose,
            address: visitor.visitorAddress,
            aadharNumber: visitor.aadharNumber,
            typeofVehicle: visitor.visitingDetails[0].typeOfVehicle,
            startTimeOfDay: visitor.visitingDetails[0].visitingSchedule[0].startTimeOfDay,
            endTimeOfDay: visitor.visitingDetails[0].visitingSchedule[0].endTimeOfDay,
            startDate: visitor.visitingDetails[0].visitingSchedule[0].startDate,
            endDate: visitor.visitingDetails[0].visitingSchedule[0].endDate,
            gender: visitor.gender,
            profilePicture: visitor.profilePicture,
            otp: visitor.visitingDetails[0].visitingSchedule[0].otp,
            fromTime: visitor.visitingDetails[0].visitingSchedule[0].fromTime,
            toTime: visitor.visitingDetails[0].visitingSchedule[0].toTime,
            visitorId: visitor.visitorId,
            status: visitor.status,
            visitingScheduleId: visitor.visitingDetails[0].visitingSchedule[0].visitingScheduleId,
            mainGateStatus: visitor.visitingDetails[0].visitingSchedule[0].mainGateStatus,
            idProofNumber: visitor.idProofNumber,
            idProofType: visitor.idProofType,
            unitCheckIn: visitor.visitingDetails[0].visitingSchedule[0].unitCheckIn,
            unitCheckOut: visitor.visitingDetails[0].visitingSchedule[0].unitCheckOut,
            remarks: visitor.visitingDetails[0].visitingSchedule[0].remarks,
          }];
          break;
        }
      }
    }
    else if (visitorType == 5) {


      this.showOfficialForm = true;
      this.showForeignerForm = false;
      this.showInterviewForm = false;
      this.showOnedayForm = false;
      console.log('its Vehicle Gate Pass:::');
      for (const visitor of this.visitors) {
        // console.log(this.visitors);
        if (visitor.visitorId === visitorId) {

          const unitName = this.getOrganization(visitor);
          const employeeName = this.getEmployee(visitor);

          this.visitorFormDetails = [{
            visitorType: 'Vehicle Gate Pass',
            visitorFullName: visitor.visitorFullName,
            phoneNo: visitor.phoneNo,
            email: visitor.email,
            comingFrom: visitor.comingFrom,
            unit: unitName,
            whomToMeet: employeeName,
            vehicleNo: visitor.visitingDetails[0].vehicleNo,
            purposeOfVisit: visitor.visitingDetails[0].visitingPurpose,
            address: visitor.visitorAddress,
            aadharNumber: visitor.aadharNumber,
            startTimeOfDay: visitor.visitingDetails[0].visitingSchedule[0].startTimeOfDay,
            endTimeOfDay: visitor.visitingDetails[0].visitingSchedule[0].endTimeOfDay,
            startDate: visitor.visitingDetails[0].visitingSchedule[0].startDate,
            endDate: visitor.visitingDetails[0].visitingSchedule[0].endDate,
            gender: visitor.gender,
            isVIP: visitor.isVIP,
            profilePicture: visitor.profilePicture,
            otp: visitor.visitingDetails[0].visitingSchedule[0].otp,
            fromTime: visitor.visitingDetails[0].visitingSchedule[0].fromTime,
            toTime: visitor.visitingDetails[0].visitingSchedule[0].toTime,
            additionalVisitor: visitor.additionalVisitor,
            visitorId: visitor.visitorId,
            status: visitor.status,
            cleanerName: visitor.cleanerName,
            containerNo: visitor.containerNo,
            idProofNumber: visitor.idProofNumber,
            idProofType: visitor.idProofType,
            visitingScheduleId: visitor.visitingDetails[0].visitingSchedule[0].visitingScheduleId,
            mainGateStatus: visitor.visitingDetails[0].visitingSchedule[0].mainGateStatus,
            // noOfVisitors : visitor.visitingDetails[0].noOfVisitors,
            unitCheckIn: visitor.visitingDetails[0].visitingSchedule[0].unitCheckIn,
            unitCheckOut: visitor.visitingDetails[0].visitingSchedule[0].unitCheckOut,
            remarks: visitor.visitingDetails[0].visitingSchedule[0].remarks,

          }];
          break;
        }
      }
    }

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
  changeStatusFilter(event) {
    const fromDate = this.formatDate(this.fromDate);
    const toDate = this.formatDate(this.toDate);
    this.status = event.currentTarget.value;
    this.visitorSearch(event);
    // if (fromDate != "NaN-NaN-NaN" && toDate != "NaN-NaN-NaN") {
    //   this.visitorSearch(event)
    // }
    // else {
    //   const status = event.currentTarget.value;
    //   var unitId = this.authService.getUser().unitId;
    //   this.visitorService.getVisitorListByStatus(status, unitId).subscribe((response: any) => {
    //     this.visitors = response;
    //     
    //     this.rerender();
    //   });
    // }
  }

  visitorSearch(event) {
    const fromDate = this.formatDate(this.fromDate);
    const toDate = this.formatDate(this.toDate);
    if (fromDate != "NaN-NaN-NaN" && toDate != "NaN-NaN-NaN") {
      var unitId = this.authService.getUser().unitId;
      this.visitorService.visitorSearch(this.status, fromDate, toDate, unitId).subscribe((response: any) => {
        this.visitors = response;

        this.rerender();
      });
    }
    else {
      var unitId = this.authService.getUser().unitId;
      const fromDate = this.formatDate(new Date());
      const toDate = this.formatDate(new Date());
      this.visitorService.visitorSearch(this.status, fromDate, toDate, unitId).subscribe((response: any) => {
        this.visitors = response;
        this.rerender();
      });
    }
  }
  GetVisitoraterUpdateSatus() {
    const fromDate = this.formatDate(this.fromDate);
    const toDate = this.formatDate(this.toDate);
    this.fromDate = new Date("NaN-NaN-NaN"); this.toDate = new Date("NaN-NaN-NaN");
    this.visitorSearch('');
    // if (fromDate != "NaN-NaN-NaN" && toDate != "NaN-NaN-NaN") {
    //   var unitId = this.authService.getUser().unitId;
    //   this.visitorService.visitorSearch(this.status, fromDate, toDate, unitId).subscribe((response: any) => {
    //     this.visitors = response;

    //     this.rerender();
    //   });
    // }
    // else {
    //   var unitId = this.authService.getUser().unitId;
    //   this.visitorService.getVisitorListByStatus(this.status, unitId).subscribe((response: any) => {
    //     this.visitors = response;
    //     
    //     this.rerender();
    //   });
    // }
  }


  dialogclose() {
    this.showForeignerForm = false;
    this.showInterviewForm = false;
    this.showOfficialForm = false;
    this.showOnedayForm = false;
    this.showPhotopopup = false;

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
  getClass(priority) {

    return {
      'statusRegistred': priority == 'REGISTERED',
      'statusIN': priority == 'IN',
      'statusOUT': priority == 'OUT'
    };

  }

  // updateStatus(visitorDetails:any,visstatus:string){
  //   this.visitorService.updateVisitorStatusByAction(visitorDetails.visitorId,visstatus,visitorDetails.visitingScheduleId).subscribe((result: any) => {
  //     visitorDetails.status=visstatus;
  //     visitorDetails.toTime=result.visitingDetails[0].visitingSchedule[0].toTime;
  //     this. GetVisitoraterUpdateSatus();

  //   });
  // }

  updateStatusOut(visitorDetails: any, visstatus: string) {
    var statusdate = new Date();
    const visitorTrans = new VisitorUnitTransactionModel();
    visitorTrans.date = this.formatDate(new Date());
    visitorTrans.unitCheckInAndCheckOut = visstatus;
    visitorTrans.unitSStatus = visstatus;
    visitorTrans.unitID = this.authService.getUser().unitId;
    visitorTrans.visitorId = visitorDetails.visitorId;
    visitorTrans.visitorId = visitorDetails.visitorId;
    visitorTrans.visitingScheduleId = visitorDetails.visitingScheduleId; this.savebutton = true;
    var checkout = statusdate.getHours() + ":" + statusdate.getMinutes() + ":" + statusdate.getSeconds();
    var checkout = statusdate.getHours() + ":" + statusdate.getMinutes() + ":" + statusdate.getSeconds();
    this.visitorService.visitorUnitCheckOutStatusUpdation(visitorDetails.visitingScheduleId, checkout).subscribe((result: any) => {
      this.visitorTransacService.UnitMaingatetransaction(visitorTrans).subscribe((response: any) => {
        visitorDetails.unitStatus = visstatus;
        visitorDetails.unitCheckOut = checkout;
        this.messageService.add({ severity: 'success', summary: 'Check ' + visstatus + ' Successfully', detail: '' }); this.savebutton = false;
        this.visitorSearch('');

      });

    });
  }
  updateStatusIn(visitorDetails: any, visstatus: string) {
    var statusdate = new Date();
    const visitorTrans = new VisitorUnitTransactionModel();
    visitorTrans.date = this.formatDate(new Date());
    visitorTrans.unitCheckInAndCheckOut = visstatus;
    visitorTrans.unitSStatus = visstatus;
    visitorTrans.unitID = this.authService.getUser().unitId;
    visitorTrans.visitorId = visitorDetails.visitorId;
    visitorTrans.visitorId = visitorDetails.visitorId;
    visitorTrans.visitingScheduleId = visitorDetails.visitingScheduleId; this.savebutton = true;
    var checkIn = statusdate.getHours() + ":" + statusdate.getMinutes() + ":" + statusdate.getSeconds();
    var checkout = statusdate.getHours() + ":" + statusdate.getMinutes() + ":" + statusdate.getSeconds();
    this.visitorService.visitorUnitCheckInStatusUpdation(visitorDetails.visitingScheduleId, checkIn, visitorDetails.remarks).subscribe((result: any) => {
      this.visitorTransacService.UnitMaingatetransaction(visitorTrans).subscribe((response: any) => {
        visitorDetails.unitStatus = visstatus;
        visitorDetails.unitCheckIn = checkIn; this.savebutton = false;
        this.messageService.add({ severity: 'success', summary: 'Check ' + visstatus + ' Successfully', detail: '' });
        this.visitorSearch('');
      });
    });

  }
  updateAdditionalStatusOut(Addvisitor: any, visstatus: string, visitorId: number) {
    var statusdate = new Date();
    const addVisitorTrans = new AdditionalVisitorUnitTransactionModel();
    addVisitorTrans.unitID = this.authService.getUser().unitId;
    addVisitorTrans.additionalVisitorId = Addvisitor.additionalVisitorId;
    addVisitorTrans.date = this.formatDate(new Date());
    addVisitorTrans.unitCheckInAndCheckOut = visstatus;
    addVisitorTrans.unitStatus = visstatus;
    addVisitorTrans.visitorId = visitorId;
    addVisitorTrans.additionalVisitorUnitTransactionId = 0;
    this.savebutton = true;
    var checkout = statusdate.getHours() + ":" + statusdate.getMinutes() + ":" + statusdate.getSeconds();
    this.visitorService.additionalVisitorUnitCheckOutUpdation(Addvisitor.additionalVisitorId, checkout).subscribe((result: any) => {
      this.visitorTransacService.addUnitMaingatetransaction(addVisitorTrans).subscribe((response: any) => {
        Addvisitor.unitStatus = visstatus;
        Addvisitor.unitCheckOut = checkout;
        this.savebutton = false;
        this.messageService.add({ severity: 'success', summary: 'Check ' + visstatus + ' Successfully', detail: '' });
        this.visitorSearch('');
      });
    });

  }
  updateAdditionalStatusIn(Addvisitor: any, visstatus: string, visitorId: number) {
    var statusdate = new Date();
    const addVisitorTrans = new AdditionalVisitorUnitTransactionModel();
    addVisitorTrans.unitID = this.authService.getUser().unitId;
    addVisitorTrans.additionalVisitorId = Addvisitor.additionalVisitorId;
    addVisitorTrans.date = this.formatDate(new Date());
    addVisitorTrans.unitCheckInAndCheckOut = visstatus;
    addVisitorTrans.unitStatus = visstatus;
    addVisitorTrans.visitorId = visitorId;
    addVisitorTrans.additionalVisitorUnitTransactionId = 0;
    this.savebutton = true;
    var checkin = statusdate.getHours() + ":" + statusdate.getMinutes() + ":" + statusdate.getSeconds();
    this.visitorService.additionalVisitorUnitCheckInUpdation(Addvisitor.additionalVisitorId, checkin, Addvisitor.remarks).subscribe((result: any) => {
      this.visitorTransacService.addUnitMaingatetransaction(addVisitorTrans).subscribe((response: any) => {
        Addvisitor.unitStatus = visstatus;
        Addvisitor.unitCheckIn = checkin;
        this.savebutton = false;
        this.messageService.add({ severity: 'success', summary: 'Check ' + visstatus + ' Successfully', detail: '' });
        this.visitorSearch('');
      });
    });

  }

  // updateStatusOut(visitorDetails:any,visstatus:string){
  //   var statusdate=new Date();
  // var checkout=statusdate.getHours() + ":" + statusdate.getMinutes() +":" +  statusdate.getSeconds();
  //   this.visitorService.visitorUnitCheckOutStatusUpdation(visitorDetails.visitingScheduleId,checkout).subscribe((result: any) => {
  //     visitorDetails.unitStatus=visstatus;
  //     visitorDetails.unitCheckOut=checkout;
  //     this.visitorService.visitorunitStatusUpdation(visitorDetails.visitingScheduleId,visstatus).subscribe((result: any) => {
  //       this. GetVisitoraterUpdateSatus();
  //     });

  //   });
  // }
  // updateStatusIn(visitorDetails:any,visstatus:string){
  //   var statusdate=new Date();
  // var checkIn=statusdate.getHours() + ":" + statusdate.getMinutes() +":" +  statusdate.getSeconds();
  //   this.visitorService.visitorUnitCheckInStatusUpdation(visitorDetails.visitingScheduleId,checkIn).subscribe((result: any) => {
  //     visitorDetails.unitStatus=visstatus;
  //     visitorDetails.unitCheckIn=checkIn;
  //     this.visitorService.visitorunitStatusUpdation(visitorDetails.visitingScheduleId,visstatus).subscribe((result: any) => {
  //       this. GetVisitoraterUpdateSatus();
  //     });

  //   });
  // }
  //   updateAdditionalStatus(Addvisitor:any,visstatus:string){
  //     this.visitorService.AddupdateVisitorStatusByAction(Addvisitor.additionalVisitorId,visstatus).subscribe((response: any) => {
  //       Addvisitor.status=visstatus;var statusdate=new Date();
  //       Addvisitor.actualCheckOut=statusdate.getHours() + ":" + statusdate.getMinutes() + statusdate.getSeconds();
  //       this. GetVisitoraterUpdateSatus();

  //     });

  // }

  // updateAdditionalStatusOut(Addvisitor: any, visstatus: string) {
  //   var statusdate = new Date();
  //   var checkout = statusdate.getHours() + ":" + statusdate.getMinutes() + ":" + statusdate.getSeconds();
  //   this.visitorService.additionalVisitorUnitCheckOutUpdation(Addvisitor.additionalVisitorId, checkout).subscribe((response: any) => {
  //     Addvisitor.unitStatus = visstatus;
  //     Addvisitor.unitCheckOut = checkout;
  //     this.visitorService.additionalVisitorUnitStatusUpdation(Addvisitor.additionalVisitorId, visstatus).subscribe((response: any) => {
  //       this.GetVisitoraterUpdateSatus();
  //     });

  //   });

  // }
  // updateAdditionalStatusIn(Addvisitor: any, visstatus: string) {
  //   var statusdate = new Date();
  //   var checkin = statusdate.getHours() + ":" + statusdate.getMinutes() + ":" + statusdate.getSeconds();
  //   this.visitorService.additionalVisitorUnitCheckInUpdation(Addvisitor.additionalVisitorId, checkin).subscribe((response: any) => {
  //     Addvisitor.unitStatus = visstatus;
  //     Addvisitor.unitCheckIn = checkin;
  //     this.visitorService.additionalVisitorUnitStatusUpdation(Addvisitor.additionalVisitorId, visstatus).subscribe((response: any) => {
  //       this.GetVisitoraterUpdateSatus();
  //     });

  //   });

  // }
  formatDatebyDate(date) {
    var d = new Date(date),
      month = '' + (d.getMonth() + 1),
      day = '' + d.getDate(),
      year = d.getFullYear();

    if (month.length < 2)
      month = '0' + month;
    if (day.length < 2)
      day = '0' + day;

    return [day, month, year].join('-');
  }
  officelexpand() {
    this.isExpanded = !this.isExpanded;
  }
  addExpandVal() {
    this.addisExpand = !this.addisExpand;
  }
}
