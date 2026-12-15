import { Component, OnInit, ViewChild, ElementRef, OnDestroy, AfterViewInit } from '@angular/core';
import { Visitor } from '../models/visitor.model';
import { Subject } from 'rxjs';
import { DataTableDirective } from 'angular-datatables';
import { VisitingDetails } from '../models/visitingDetails.model';
import { VisitorService } from 'src/app/visitor.service';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { MessageService } from 'primeng/api';
import { AuthService } from '../../auth.service';
import { OrganizationService } from 'src/app/admin/organization.service';
import { EmployeeService } from 'src/app/admin/employee.service';
import { Employee } from 'src/app/admin/models/employee.model';
import { Organization } from 'src/app/admin/models/organization.model';
@Component({
  selector: 'app-visitor-greylist',
  templateUrl: './visitor-greylist.component.html',
  styleUrls: ['./visitor-greylist.component.css']
})
export class VisitorGreylistComponent implements OnInit, OnDestroy, AfterViewInit {
  showOfficialForm: boolean;
  showForeignerForm: boolean;
  showInterviewForm: boolean;
  showOnedayForm: boolean;
  showBlockreason: boolean
  showPhotopopup: boolean;
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;
  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject();

  visitors: Array<Visitor>;
  visitor: Visitor;
  visitingDetails: VisitingDetails;

  display = false;
  display1 = false;

  reasonInput: string;
  visitorId: number; closeResult: string;
  visitorDetailsId: number;
  @ViewChild('bloclreasonmodel', { static: false }) bloclreasonmodel: ElementRef;
  employees: Array<Employee>;
  orgs: Array<Organization> = [];
  visitorFormDetails = [];
  orgEmployees: Array<{ org: number, employees: Array<Employee> }> = [];
  constructor(private visitorService: VisitorService, private modalService: NgbModal,private orgService: OrganizationService,
    private empService: EmployeeService, private messageService: MessageService,private authService: AuthService) { }

  ngOnInit() {
    this.retrieveEmployees();
    this.getOrganizationUnits();
    this.getVisitorGreyList();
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
          title: 'Visitors',
          filename: 'Visitors-' + this.formatDatebyDate(new Date()),
          exportOptions: {
            columns: [1, 2, 3, 4, 5, 6, 7, 8,20]
          },
          text: '<i class="fa fa-file-pdf-o"></i> ',
          orientation: 'landscape',
          titleAttr: 'Pdf'

        }, {
          extend: 'excel',
          title: 'Visitors',
          filename: 'Visitors-' + this.formatDatebyDate(new Date()),
          exportOptions: {
            columns: [1, 2, 3, 4, 5, 6, 7, 8,9,10,11,12,13,14,15,16,17,18,19,20,21,22]
          },
          text: '<i class="fa fa-file-excel-o"></i> ',
          titleAttr: 'Excel'
        }]


    };
  }

  ngOnDestroy() {
    this.dtTrigger.unsubscribe();
  }

  ngAfterViewInit(): void {
    this.dtTrigger.next();
  }

  getVisitorGreyList() {
    var UnitId = this.authService.getUser().unitId;
    this.visitorService.getVisitorListByStatus('Blocked', UnitId).subscribe((response: any) => {
      this.visitors = response;
     // console.log('Visitors count::::', this.visitors.length);
      this.rerender();
    });
    // this.visitorService.getVisitorGreyList().subscribe((response: Array<Visitor>) => {
    //   this.visitors = response;
    //   this.rerender();
    // });
  }

  openReasonDialog(visitorId: number) {
    this.reasonInput = '';
    this.display1 = true;
    this.visitorId = visitorId;
    this.reasonInput = '';

    this.modalService.open(this.bloclreasonmodel, { windowClass: "my-class" }).result.then((result) => {
      this.closeResult = `Closed with: ${result}`;

    }, (reason) => {
      this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    });
  }

  viewVisitorDetails(visitorId: number) {
    this.visitorService.getVisitorDetails(visitorId).subscribe((response: Visitor) => {
      this.visitor = response;
      console.log(this.visitor);
    });
    this.display = true;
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
  blockReasonSubmit() {
    for (const visitor of this.visitors) {
      if (visitor.visitorId === this.visitorId) {
        for (const vd of visitor.visitingDetails) {
          this.visitorDetailsId = vd.visitorDetailsId;
          var visitordetailsId = visitor.visitingDetails[0].visitorDetailsId;
          this.visitorService.updateVisitorStatus(visitordetailsId, this.reasonInput).subscribe((result: any) => {
            this.visitorService.updateVisitorbyAction(this.visitorId,"REGISTERED").subscribe((result: any) => {
              this.messageService.add({ severity: 'success', summary: 'Visitor blocked successfully', detail: '' });
              this.modalService.dismissAll();
              visitor.status = "Blocked";
              this.getVisitorGreyList();
              //alert('Visitor blocked successfully');
            });
          });
        }
      }
    }

    // this.visitorService.updateVisitorStatus(this.visitorDetailsId, reason)
    // .subscribe((response: VisitingDetails) => {
    //   this.visitingDetails = response;
    //   this.display1 = false;
    //   this.getVisitorGreyList();

    // });

  }

  rerender(): void {
    this.dtElement.dtInstance.then((dtInstance: DataTables.Api) => {
      // Destroy the table first
      dtInstance.destroy();
      // Call the dtTrigger to rerender again
      this.dtTrigger.next();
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
            mainGateStatus:visitor.visitingDetails[0].visitingSchedule[0].mainGateStatus,
            // noOfVisitors : visitor.visitingDetails[0].noOfVisitors,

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
            mainGateStatus:visitor.visitingDetails[0].visitingSchedule[0].mainGateStatus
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
            mainGateStatus:visitor.visitingDetails[0].visitingSchedule[0].mainGateStatus,
            interdocument:visitor.interViewDoc,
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
            mainGateStatus:visitor.visitingDetails[0].visitingSchedule[0].mainGateStatus
          }];
          break;
        }
      }
    }

  }
  splittimefun(timeval: string) {
    var time = "";
    if (timeval != null && timeval != "") {

      var splittotime = timeval.split(":");
      time = splittotime[0] + ":" + splittotime[1];
    }
    return time;
  }
  getClass(priority) {

    return {
      'statusRegistred': priority == 'REGISTERED',
      'statusIN': priority == 'IN',
      'statusOUT': priority == 'OUT'
    };

  }
}
