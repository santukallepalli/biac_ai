import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { FirmRegistrationModel } from '../../models/firmregistration.model'
import { FirmRegistrationService } from '../../services/firmregistration.service';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { MessageService } from 'primeng/api';
import { Router, ActivatedRoute } from '@angular/router';
import { Organization } from 'src/app/admin/models/organization.model';
import { OrganizationService } from 'src/app/admin/organization.service';
import { AuthService } from '../../../auth.service';
import { VendorTypeMasterModel } from '../../models/vendortypemaster.model';
import { vendortypemasterService } from '../../services/vendortypemaster.service';
@Component({
  selector: 'app-firm-list',
  templateUrl: './firm-list.component.html',
  styleUrls: ['./firm-list.component.css']
})
export class FirmListComponent implements OnInit {

  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  firmregdetails: Array<FirmRegistrationModel>;

  dtTrigger: Subject<any> = new Subject();
  closeResult: string; firmremark = "";
  organizationUnits: Array<Organization>;
  orgs: Array<Organization> = [];
  vendormasterlst: VendorTypeMasterModel[] = [];
  constructor(private firmegSerive: FirmRegistrationService, private orgService: OrganizationService, private modalService: NgbModal, private messageService: MessageService, private router: Router, private route: ActivatedRoute, private authService: AuthService, private vehiclemasterServices: vendortypemasterService) { }

  ngOnInit() {
    this.firmregdetails = [];
    this.retrievefirmregdetails();
    this.getOrganizationUnits();
    this.retrievemasterdetails();
    this.firmegSerive.firmregistrationCreatedObservable.subscribe((resp: boolean) => {
      if (resp) {
        this.retrievefirmregdetails();
      }
    });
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
          title: 'Firm Registraion Details',
          filename: 'firm_reg',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7, 8]
          },
          text: '<i class="fa fa-file-pdf-o"></i> ',
          orientation: 'landscape',
          titleAttr: 'Pdf'

        }, {
          extend: 'excel',
          title: 'Firm Registraion Details',
          filename: 'firm_reg',
          exportOptions: {
            columns: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20]
          },
          text: '<i class="fa fa-file-excel-o"></i> ',
          titleAttr: 'Excel'
        }]


    };
  }
  retrievefirmregdetails() {
    this.firmegSerive.getallfirmregistration().subscribe((response: any) => {
      this.firmregdetails = response; 
      this.rerender();

    });
  }
  getOrganizationUnits() {
    // console.log('getOrganizationUnits');
    this.orgService.getOrganizationUnits().subscribe((response: any) => {
      this.orgs = response;
    });
  }
  getOrganization(unitId: number): string {
    for (const org of this.orgs) {
      if (org.orgId == unitId) {
        return org.orgCode;
      }
    }
    return '';
  }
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
  editfirm(contractId: number) {
    this.firmegSerive.editfirmregistrationRequest(contractId);
  }
  showRemarks(content, firmreg: FirmRegistrationModel) {
    this.firmremark = firmreg.rejectedRemarks;
    this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
      this.closeResult = `Closed with: ${result}`;

    }, (reason) => {
      this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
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
  GotoApproval(FirmRegId: number) {
    this.router.navigate(['securityapproval'], { queryParams: { firmregId: FirmRegId } });
  }
  GotoSecurityClearence(FirmRegId: number) {
    this.router.navigate(['securityclearence'], { queryParams: { firmregId: FirmRegId } });
  }
  ShowEdit(firmreg: FirmRegistrationModel) {
    var unitID = this.authService.getUser().unitId;
    if (firmreg.unitID == unitID) {
      return true;
    } else if (firmreg.status == "Approve") {
      return true;
    }
    return false;
  }
  retrievemasterdetails() {
    this.vehiclemasterServices.getallvendortypemaster().subscribe((masterlst: VendorTypeMasterModel[]) => {
      masterlst.forEach(item => {
        this.vendormasterlst.push(item);
      });
    });
  }
  GetVendorType(vendorTypeMasterId: number) {
    if (this.firmregdetails.length > 0 && this.vendormasterlst.length > 0) {
      for (const data of this.vendormasterlst) {
        if (data.vendorTypeMasterId == vendorTypeMasterId) {
          return data.vendorType;
        }
      } return "";
    } return "";
  }
}

