import { Component, OnInit } from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import { FirmRegistrationService } from '../../services/firmregistration.service';
import { SecurityclearanceService } from '../../services/securityclearance.service';
import { securityclearanceModel } from '../../models/securityclearance.model'
import { FirmRegistrationModel } from '../../models/firmregistration.model';
import { OrganizationService } from 'src/app/admin/organization.service';
import { AuthService } from '../../../auth.service';
import { MessageService } from 'primeng/api';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
@Component({
  selector: 'app-security-approval',
  templateUrl: './security-approval.component.html',
  styleUrls: ['./security-approval.component.css']
})
export class SecurityApprovalComponent implements OnInit {
  firmRegmodel = new FirmRegistrationModel(); currdate = ""; closeResult: string; approvaltitle = "";
  formRegId = 0; status = "Approve"; remarks = ""; securityClr = new securityclearanceModel(); unitCode = ""; clearanceDate = "";
  iscOfCertificate = false; iscompanysProfile = false; iscOfValidContract = false; ispfAndEsi = false; isotherSecurity = false; approvalby = "";
  constructor(private modalService: NgbModal, private router: Router, private route: ActivatedRoute, private firmegSerive: FirmRegistrationService, private Securityclrservice: SecurityclearanceService, private authService: AuthService, private orgService: OrganizationService, private messageService: MessageService) {

    this.currdate = this.formatDate(new Date());
  }

  ngOnInit() {
    this.route.queryParams.subscribe(params => {
      // Defaults to 0 if no query param provided.
      this.formRegId = params["firmregId"];
      this.approvalby = params["approvalby"];
      this.approvaltitle = this.approvalby == "security" ? "Security Approval" : this.approvalby == "saftey" ? "Safety Approval" : "Admin-HOD Approval";
      this.Securityclrservice.getsecurityClearance(this.formRegId).subscribe((response: any) => {
        this.securityClr = response;
        this.clearanceDate = this.formatDate(response.date);
        this.iscOfCertificate = response.copyOfCertificate ? true : false;
        this.iscompanysProfile = response.companysProfile ? true : false;
        this.iscOfValidContract = response.copyOfValidContract ? true : false;
        this.ispfAndEsi = response.pfAndESIpaying ? true : false;
        this.isotherSecurity = response.anyOtherSecurityClearance ? true : false;
        
      });
      this.firmegSerive.getfirmregistration(this.formRegId).subscribe((response: any) => {
        this.firmRegmodel = response;
      });
    });
    var UnitId = this.authService.getUser().unitId;
    this.orgService.getOrganization(UnitId).subscribe((response: any) => {
      this.unitCode = response.orgCode;
    });

  }
  ShowInstructions(content) {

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
  back() {
    this.router.navigate(['securityclearencestatus']);
  }
  updateStatus() {

    var submissionstatus = "Submitted";
    if (this.approvalby == "security") {
      this.firmegSerive.securitySubmissionUpdate(this.formRegId, this.status).subscribe((status: any) => {
        this.messageService.add({ severity: 'success', summary: 'Submitted successfully.', detail: '', sticky: false });
        if (this.status == 'Reject') {
          this.Approvalstatus(this.status);
        }
        else {
          this.Approvalstatus('');
        }
      });

    } else if (this.approvalby == "saftey") {
      this.firmegSerive.safteyclearanceSubmissionUpdate(this.formRegId, this.status).subscribe((status: any) => {
        this.messageService.add({ severity: 'success', summary: 'Submitted successfully.', detail: '', sticky: false });
        if (this.status == 'Reject') {
          this.Approvalstatus(this.status);
        }
        else {
          this.Approvalstatus('');
        }
      });
    } else if (this.approvalby == "admin") {
      this.firmegSerive.hodAdminApprovalSubmissionUpdate(this.formRegId, this.status).subscribe((status: any) => {
        this.Approvalstatus(this.status);
      });
      this.firmegSerive.updateSubmission(this.formRegId, submissionstatus).subscribe((status: any) => {
        this.messageService.add({ severity: 'success', summary: 'Submitted successfully.', detail: '', sticky: false });
      });
    }

  }
  Approvalstatus(statusval: string) {
    this.firmegSerive.updateStatusandRemarks(this.formRegId, statusval, this.remarks).subscribe((response: any) => {
    });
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

    return [day, month, year].join('-');
  }
}
