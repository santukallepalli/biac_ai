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


@Component({
  selector: 'app-visitorapproval',
  templateUrl: './visitorapproval.component.html',
  styleUrls: ['./visitorapproval.component.css']
})
export class VisitorapprovalComponent implements OnInit {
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
  status = 'REGISTERED';

  searchText: string;
  orgs: Array<Organization> = [];

  orgEmployees: Array<{ org: number, employees: Array<Employee> }> = [];

  entryNumberForFooter: any = 5;
  closeResult: string;
  constructor(private fb: FormBuilder, private visitorService: VisitorService, private orgService: OrganizationService,
    private empService: EmployeeService, private datepipe: DatePipe, private messageService: MessageService, private authService: AuthService, private modalService: NgbModal) {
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
          text:      '  <i class="fa fa-print"></i> ',
        },
        {
          extend: 'pdf',
          title: 'Visitors',
          filename: 'Visitors-'+this.formatDatebyDate(new Date()),
          exportOptions: {
            columns: [1, 2, 3, 4, 5, 6, 7, 8]
          },
          text: '<i class="fa fa-file-pdf-o"></i> ',
          orientation: 'landscape',

        }, {
          extend: 'excel',
          title: 'Visitors',
          filename: 'Visitors-'+this.formatDatebyDate(new Date()),
          exportOptions: {
            columns: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17,18,19,20,21,22,23,24]
          },
          text:'<i class="fa fa-file-excel-o"></i> '
        }]


    };
  }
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
    this.visitorService.getVisitorListByNotApplied(UnitId).subscribe((response: Visitor[]) => {
      this.visitors=[];
      response.forEach(data => {
        if(data.visitingDetails[0].visitingCompanyId==UnitId){
          this.visitors.push(data);
        }
      });
      console.log(this.visitors);
      this.rerender();
    });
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
  retrieveEmployees() {
    this.empService.retrieveAllEmployees().subscribe((response: any) => {
      this.employees = response; 
      this.rerender();

    });
  }
  getEmployeeRequest(visitor: Visitor) {
    if (visitor.visitingDetails[0].visitingPersonId) {
      for (let emp in this.employees) {
        if (this.employees[emp].employeeId == visitor.visitingDetails[0].visitingPersonId) {
          return this.employees[emp].firstName + ' ' + this.employees[emp].lastName;
        }
      }
    }
    return '';
  }
  getvisitortype(visitortype: number){
    if(visitortype==1){
      return "Domestic";
    }else if(visitortype==2){
      return "Foreigner";
    }else if(visitortype==3){
      return "Interview";
    }else if(visitortype==4){
      return "Temporary Pass";
    }else if(visitortype==5){
      return "Vehicle Gate Pass";
    }
return "";
  }
  createVisitorForm() {
    this.visitorForm = this.fb.group({
      visitorFullName: [],
      phoneNo: [],
      email: [],
      companyname: []
    });
  }
  onRadioChange(visitorId: number, visitordata: Visitor) {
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
    } else if (this.action == "cancel") {
      this.CancelVisitor(visitorId, visitordata);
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
      else if (this.action == "cancel") {
        for (const visitor of this.visitors) {
          if (visitor.visitorId === this.selectedVisitorId) {
            this.CancelVisitor(this.selectedVisitorId, visitor);
          }
        }
        
      }
    }
  }
  CancelVisitor(visitorID: number, visitor: Visitor) {
    if (visitor.status == "REGISTERED") {
      this.visitorService.updateVisitorbyAction(visitorID, "CANCEL").subscribe((result: any) => {
        this.messageService.add({ severity: 'success', summary: 'Visitor Cancel Successfully', detail: '' });
      visitor.status="CANCEL";
      });
    }
    else {
      this.messageService.add({ severity: 'error', summary: 'Visitor already ' + visitor.status, detail: '' });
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
            // noOfVisitors : visitor.visitingDetails[0].noOfVisitors,
            idProofNumber:visitor.idProofNumber,
            idProofType:visitor.idProofType,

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
            idProofNumber:visitor.idProofNumber,
            idProofType:visitor.idProofType,
            visaFile:visitor.visaFile,
            visaExpiryDate:visitor.visaExpiryDate,
            passportFile:visitor.passportFile,
            cForm:visitor.cForm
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
            idProofNumber:visitor.idProofNumber,
            idProofType:visitor.idProofType,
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
            idProofNumber:visitor.idProofNumber,
            idProofType:visitor.idProofType,
          }];
          break;
        }
      }
    }
    else if  (visitorType == 5) {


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
            cleanerName : visitor.cleanerName,
            containerNo:visitor.containerNo,
            idProofNumber:visitor.idProofNumber,
            idProofType:visitor.idProofType,
            visitingScheduleId: visitor.visitingDetails[0].visitingSchedule[0].visitingScheduleId,
            mainGateStatus: visitor.visitingDetails[0].visitingSchedule[0].mainGateStatus,
            // noOfVisitors : visitor.visitingDetails[0].noOfVisitors,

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
    if (fromDate != "NaN-NaN-NaN" && toDate != "NaN-NaN-NaN") {
      this.visitorSearch(event)
    }
    else {
      const status = event.currentTarget.value;
      var unitId = this.authService.getUser().unitId;
      this.visitorService.getVisitorListByStatus(status, unitId).subscribe((response: any) => {
        this.visitors = response;
        
        this.rerender();
      });
    }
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
      alert("Please select Dates");
    }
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
      'statusOUT': priority == 'OUT',
      'statusCancel':priority=="CANCEL"
    };

  }
  getlistbyStatus(){
    this.visitorService.getAllVisitorListByStatus(this.status).subscribe((response: any) => {
      
      this.visitors = response;
      this.rerender();
    });
  }
  // updateStatus(visitorDetails: any, visstatus: string) {
  //   this.visitorService.updateVisitorStatusByAction(visitorDetails.visitorId, visstatus, visitorDetails.visitingScheduleId).subscribe((result: any) => {
  //     visitorDetails.status = visstatus;
  //     visitorDetails.toTime = result.visitingDetails[0].visitingSchedule[0].toTime;
  //     //this.messageService.add({ severity: 'success', summary: 'Check '+visstatus+' Successfully', detail: '' });
  //    this.getlistbyStatus();

  //   });
  // }
  // updateAdditionalStatus(Addvisitor: any, visstatus: string) {
  //   this.visitorService.AddupdateVisitorStatusByAction(Addvisitor.additionalVisitorId, visstatus).subscribe((response: any) => {
  //     Addvisitor.status = visstatus; var statusdate = new Date();
  //     Addvisitor.actualCheckOut = statusdate.getHours() + ":" + statusdate.getMinutes() + statusdate.getSeconds();
  //     this.getlistbyStatus();

  //   });

  // }
  
  updateStatus(visitorDetails:any,visstatus:string){
    var statusdate=new Date();
  var checkout=statusdate.getHours() + ":" + statusdate.getMinutes() + statusdate.getSeconds();
    this.visitorService.visitorMainGateCheckOutUpdation(checkout,visitorDetails.visitingScheduleId).subscribe((result: any) => {
      visitorDetails.mainGateStatus=visstatus;
      visitorDetails.toTime=checkout;
      this.visitorService.visitorMainGateStatusUpdation(visitorDetails.visitingScheduleId,visstatus).subscribe((result: any) => {
        this.getlistbyStatus();
      });
    });
  }

  updateAdditionalStatus(Addvisitor:any,visstatus:string){
    var statusdate=new Date();
    var checkout=statusdate.getHours() + ":" + statusdate.getMinutes() + statusdate.getSeconds();
    this.visitorService.AddupdateVisitorStatusByAction(Addvisitor.additionalVisitorId,checkout).subscribe((response: any) => {
      Addvisitor.status=visstatus;
      Addvisitor.actualCheckOut=checkout;
      this.visitorService.additionalVisitorMainGateStatusUpdation(Addvisitor.additionalVisitorId,visstatus).subscribe((response: any) => {
        this.getlistbyStatus();
      });
      
    });
  
  }
  StatusUpdate(visitor:any,status:string){
    this.visitorService.UpdatevisitorApprovalorReject(visitor.visitorId,status,null,visitor.visitingDetails[0].visitingSchedule[0].visitingScheduleId).subscribe((response: any) => {
      this.messageService.add({ severity: 'success', summary: 'Visitor '+status+' Successfully', detail: '' });
      this.getVisitors();
    });
  }

}
