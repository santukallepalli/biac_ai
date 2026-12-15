import { Component, OnInit } from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import { FirmRegistrationService } from '../../services/firmregistration.service';
import { FormGroup, FormBuilder, Validators } from '@angular/forms';
import { SecurityclearanceService } from '../../services/securityclearance.service';
import { securityclearanceModel } from '../../models/securityclearance.model'
import { MessageService } from 'primeng/api';
@Component({
  selector: 'app-securityclearence',
  templateUrl: './securityclearence.component.html',
  styleUrls: ['./securityclearence.component.css']
})
export class SecurityclearenceComponent implements OnInit {
  formRegId = 0;
  securityform: FormGroup; formdata = new FormData();
  selectedFilecOfCertificateFile: File; iscOfCertificate = false;
  selectedFilecompanysProfile: File; iscompanysProfile = false;
  selectedFilecOfValidContract: File; iscOfValidContract = false;
  selectedcOfFilepfAndEsi: File; ispfAndEsi = false;
  selectedFileotherSecurity: File; isotherSecurity = false;
  letterRefNo = ""; selDate = new Date(); minimumDate = new Date(); securityId = 0;
  applyflag = false; savebutton = false; securityClr = new securityclearanceModel();
  constructor(private fb: FormBuilder, private router: Router, private route: ActivatedRoute, private firmegSerive: FirmRegistrationService, private Securityclrservice: SecurityclearanceService, private messageService: MessageService) { }

  ngOnInit() {
    this.route.queryParams.subscribe(params => {
      // Defaults to 0 if no query param provided.
      this.formRegId = params["firmregId"];
      this.getClearence();
      //this.createForm();
    });
  }
  getClearence() {
    this.Securityclrservice.getsecurityClearance(this.formRegId).subscribe((response: any) => {
      
      if (response != null) {
        this.securityClr = response;
        this.securityId = response.securityClearanceId;
        this.letterRefNo = response.letterRefferenceNo;
        this.selDate = response.date;
        this.iscOfCertificate = response.copyOfCertificate ? true : false;
        this.iscompanysProfile = response.companysProfile ? true : false;
        this.iscOfValidContract = response.copyOfValidContract ? true : false;
        this.ispfAndEsi = response.pfAndESIpaying ? true : false;
        this.isotherSecurity = response.anyOtherSecurityClearance ? true : false;
        console.log(this.iscOfCertificate);
        this.applyflag = true; this.savebutton = false;
      }
      
    });
  }

  oncertificatecopyChange(event) {
    if (event.target.files.length > 0) {
      this.selectedFilecOfCertificateFile = event.target.files[0];
    }
  }
  oncompanyprofileChange(event) {
    if (event.target.files.length > 0) {
      this.selectedFilecompanysProfile = event.target.files[0];
    }
  }
  onvalidaggrementFileChange(event) {
    if (event.target.files.length > 0) {
      this.selectedFilecOfValidContract = event.target.files[0];

    }
  }
  onpfandesidocumentChange(event) {
    if (event.target.files.length > 0) {
      this.selectedcOfFilepfAndEsi = event.target.files[0];

    }
  }
  onothersecurityFileChange(event) {
    if (event.target.files.length > 0) {
      this.selectedFileotherSecurity = event.target.files[0];

    }
  }
  back() {
    this.router.navigate(["firmregistration"]);
  }
  GotoSecurityApproval() {
    if (this.applyflag) {
      this.firmegSerive.updateSubmission(this.formRegId, "Pending").subscribe((status: any) => {
        this.firmegSerive.updateStatusandRemarks(this.formRegId, "", "").subscribe((response: any) => {
          this.messageService.add({ severity: 'success', summary: 'Applied successfully.', detail: '', sticky: false });
        });

      });
      this.firmegSerive.securitySubmissionUpdate(this.formRegId, "Pending").subscribe((status: any) => {
      });
      this.firmegSerive.safteyclearanceSubmissionUpdate(this.formRegId, "Pending").subscribe((status: any) => {
      });
      this.firmegSerive.hodAdminApprovalSubmissionUpdate(this.formRegId, "Pending").subscribe((status: any) => {
      });
    } else {
      this.messageService.add({ severity: 'error', summary: 'please save the record for Security Clearence', detail: '', sticky: false });
    }
    // this.router.navigate(['securityapproval'], { queryParams: { firmregId: this.formRegId } });
  }
  UpdateStatus() {
    //const formData = new FormData();
    //formData.append('file', this.securityform.get('certificatecopySource').value);
    if (this.letterRefNo != "") {
      const uploadImageData = new FormData(); var uploadflag = false;
      uploadImageData.append('contractorId', this.formRegId + "");
      if (this.selectedFilecOfCertificateFile != undefined) {
        uploadImageData.append('cOfCertificate', this.selectedFilecOfCertificateFile, this.selectedFilecOfCertificateFile.name);
      } else {
        // uploadImageData.append('cOfCertificate', null);
      }
      if (this.selectedFilecompanysProfile != undefined) {
        uploadImageData.append('companysProfile', this.selectedFilecompanysProfile, this.selectedFilecompanysProfile.name);
      } else {
        //uploadImageData.append('companysProfile', null);
      }
      if (this.selectedFilecOfValidContract != undefined) {
        uploadImageData.append('cOfValidContract', this.selectedFilecOfValidContract, this.selectedFilecOfValidContract.name);
      } else {
        //uploadImageData.append('cOfValidContract', null);
      }
      if (this.selectedcOfFilepfAndEsi != undefined) {
        uploadImageData.append('pfAndEsi', this.selectedcOfFilepfAndEsi, this.selectedcOfFilepfAndEsi.name);
      } else {
        //uploadImageData.append('pfAndEsi', null);
      }

      if (this.selectedFileotherSecurity != undefined) {
        uploadImageData.append('otherSecurity', this.selectedFileotherSecurity, this.selectedFileotherSecurity.name);
      } else {
        //uploadImageData.append('otherSecurity', null);
      }
      if(this.selectedFilecOfCertificateFile != undefined && this.selectedFilecompanysProfile != undefined && this.selectedFilecOfValidContract != undefined &&this.selectedcOfFilepfAndEsi != undefined && this.selectedFileotherSecurity != undefined){
      this.savebutton = true;
      const securitymodel = new securityclearanceModel();
      securitymodel.securityClearanceId = this.securityId;
      securitymodel.contractorId = this.formRegId;
      securitymodel.letterRefferenceNo = this.letterRefNo;
      securitymodel.date = this.formatDate(this.selDate);
      this.firmegSerive.updateSubmission(this.formRegId, "Not Applied").subscribe((status: any) => {
        this.firmegSerive.updateStatusandRemarks(this.formRegId, "", "").subscribe((response: any) => {
          // this.messageService.add({ severity: 'success', summary: 'Applied successfully.', detail: '', sticky: false });
        });
        this.firmegSerive.securitySubmissionUpdate(this.formRegId, "Not Applied").subscribe((status: any) => {
        });
        this.firmegSerive.safteyclearanceSubmissionUpdate(this.formRegId, "Not Applied").subscribe((status: any) => {
        });
        this.firmegSerive.hodAdminApprovalSubmissionUpdate(this.formRegId, "Not Applied").subscribe((status: any) => {
        });
      });
      this.Securityclrservice.addssecurityClearance(securitymodel).subscribe((response: any) => {
        
        this.applyflag = true;
        this.Securityclrservice.uploadMultipleFiles(uploadImageData).subscribe((result: any) => {
          this.messageService.add({ severity: 'success', summary: 'Saved successfully.', detail: '', sticky: false });
          this.getClearence();
        });

      });
    }else{
      this.messageService.add({ severity: 'error', summary: 'please upload all documents', detail: '', sticky: false });
    }
  }
    else {
      this.messageService.add({ severity: 'error', summary: 'please enter the Letter Ref No', detail: '', sticky: false });
    }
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
