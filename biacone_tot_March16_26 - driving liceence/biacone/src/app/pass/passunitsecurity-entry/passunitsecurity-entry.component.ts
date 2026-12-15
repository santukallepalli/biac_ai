import { Component, OnInit, ViewChild } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { PassServices } from '../services/passgeneration.services';
import { PassModel, PassListModel, PassGenerationlistModel, PassEntryModel } from '../models/passgeneration.model';
import { AuthService } from '../../auth.service';
import { Organization } from 'src/app/admin/models/organization.model';
import { OrganizationService } from 'src/app/admin/organization.service';
import { FirmRegistrationModel } from '../../vendor/models/firmregistration.model'
import { FirmRegistrationService } from '../../vendor/services/firmregistration.service';
import { ParameterService } from '../../admin/parameter.service';
import { Parameter } from '../../admin/models/parameter.model';

@Component({
  selector: 'app-passunitsecurity-entry',
  templateUrl: './passunitsecurity-entry.component.html',
  styleUrls: ['./passunitsecurity-entry.component.css']
})
export class PassunitsecurityEntryComponent implements OnInit {
  organizationUnits: Array<Organization>;
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject(); unitId = ''; status = "IN"; remarks = "";
  fromDate: Date;
  toDate: Date;
  closeResult: string;
  currentDate = new Date();
  departments: Array<Parameter> = [];
  passentrylist: Array<PassEntryModel> = []; passFor = 1; passForName = "Worker";
  firmregdetails: FirmRegistrationModel[] = [];
  vendorId = '';
  constructor(private orgService: OrganizationService, private PassService: PassServices, private parameterService: ParameterService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {
    this.unitId = this.authService.getUser().unitId;
    this.fromDate = new Date(); this.toDate = new Date();

  }
  ngOnInit() {
    // this.PassforChange();
    this.getOrganizationUnitlist();
    //this.vendorlst();
    this.retrievefirmregdetails();
    this.getDepartments();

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
      this.PassEntrySearch();
    });
  }
  GetUnitCode(unitID: number) {
    for (const org of this.organizationUnits) {
      if (org.orgId == unitID) {
        return org.orgCode;
      }
    }
    return "";
  }




  getDepartments() {
    this.parameterService.getDepartments().subscribe((response: [any]) => {
      
      this.departments = response;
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
  getfirmName(vendorId: number) {
    for (const firm of this.firmregdetails) {
      if (firm.contractorId == Number(vendorId)) {
        return firm.firmName;
      }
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
  changeStatusFilter(event) {
    this.status = event.currentTarget.value;
    this.PassEntrySearch();
  }
  PassforChangeEvent(event) {
    let selectElementText = event.target['options']
    [event.target['options'].selectedIndex].text;
    this.passForName = selectElementText;
    this.PassEntrySearch();
  }
  PassEntrySearch() {
    const fromDate = this.formatDate(this.fromDate);
    const toDate = this.formatDate(this.toDate);
    this.PassService.GetUnitPassEntryDt(String(this.passFor), this.status, fromDate, toDate, Number(this.unitId)).subscribe((response: any) => {
      this.passentrylist = response;
      console.log(this.passentrylist);
      this.rerender();
    });
  }
  PassTime(time: string) {
    if (time) {
      const timesplit = time.replace('.', ':').split(':');
      return timesplit[0] + ':' + timesplit[1];
    }
    return "";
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

