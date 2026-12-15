import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../auth.service';
import { Router, ActivatedRoute } from '@angular/router';
import { ParameterService } from '../../admin/parameter.service';
import { Parameter } from '../../admin/models/parameter.model';
import { PassServices } from '../services/passgeneration.services';
import { PassModel, PassListModel, PassGenerationlistModel, PassPrintModel } from '../models/passgeneration.model';
import { Organization } from 'src/app/admin/models/organization.model';
import { OrganizationService } from 'src/app/admin/organization.service';
import { VendorDriverModel } from '../../vendor/models/vendordriver.model';
import { VendorDriverService } from '../../vendor/services/vendordriver.services';
import { VendorSupervisorModel } from '../../vendor/models/vendorsupervisor.model';
import { VendorSupervisorService } from '../../vendor/services/vendorsupervisor.services';
import { VendorworkerModel } from '../../vendor/models/vendorworker.model';
import { VendorWorkerService } from '../../vendor/services/vendorworker.services';
import { FirmRegistrationModel } from '../../vendor/models/firmregistration.model'
import { FirmRegistrationService } from '../../vendor/services/firmregistration.service';
@Component({
  selector: 'app-passprint',
  templateUrl: './passprint.component.html',
  styleUrls: ['./passprint.component.css']
})
export class PassprintComponent implements OnInit {
  passprintlst: Array<PassPrintModel> = [];
  value = ""; passGenId = ""; passData = new PassModel(); unticode = ""; name = ""; photo = ""; passFor = 0; vendorname = ""; designation = "";
  idproofNo = ""; vehicleNo = ""; vendorId = 0;

  constructor(private router: Router, private route: ActivatedRoute, private orgService: OrganizationService, private PassService: PassServices, private vendorsuperService: VendorSupervisorService, private vendorDriverservices: VendorDriverService, private vendorworkerservices: VendorWorkerService, private firmegSerive: FirmRegistrationService) {

    this.route.queryParams.subscribe(params => {
      this.passGenId = params["passId"];
      this.passFor = params["passFor"];
      this.vendorId = params["vendorId"];
      this.getVendor(params["vendorId"]);
      var ids = this.passGenId.split(',');
      for (var i = 0; i < ids.length; i++) {
        this.PassService.getPassgenId(Number(ids[i])).subscribe((response: PassModel) => {
          const PassPrint = new PassPrintModel();
          this.passData = response;
          // this.value = this.passData.barCodeId;
          PassPrint.passValidFromDate = response.passValidFromDate;
          PassPrint.passValidToDate = response.passValidToDate;
          PassPrint.value = response.barCodeId;
          console.log(PassPrint.value);
          PassPrint.passGenerationId = response.passGenerationId;
          var passId = response.passId;
          // this.getOrganizationUnitlist(this.passData.unitID);
          this.orgService.getOrganization(response.unitID).subscribe((orgresult: any) => {
            //this.unticode = orgresult.orgCode;
            PassPrint.unticode = orgresult.orgCode;

            if (this.passFor == 1) {
              this.vendorworkerservices.getVendorWorker(passId).subscribe((userresult: VendorworkerModel) => {
                PassPrint.name = userresult.nameOfWorker;
                PassPrint.photo = userresult.photo;
                PassPrint.idproofNo = userresult.iDProofNo;
                PassPrint.vehicleNo = userresult.vehicleNo;
                PassPrint.designation = userresult.designation;
                this.passprintlst.push(PassPrint);
              });
            }
            else if (this.passFor == 2) {
              this.vendorsuperService.getVendorSupervisor(passId).subscribe((userresult: VendorSupervisorModel) => {
                PassPrint.name = userresult.nameOfSupervisor;
                PassPrint.photo = userresult.photo;
                PassPrint.idproofNo = userresult.iDProofNo;
                PassPrint.vehicleNo = userresult.personalVehicleRegNo;
                PassPrint.designation = userresult.designation;
                this.passprintlst.push(PassPrint);
              });
            }
            else if (this.passFor == 3) {
              this.vendorDriverservices.getVendorDriver(passId).subscribe((userresult: VendorDriverModel) => {
                PassPrint.name = userresult.driverName;
                PassPrint.photo = userresult.photo;
                PassPrint.idproofNo = userresult.iDProofNo;
                PassPrint.vehicleNo = userresult.vehicleNo;
                PassPrint.designation = userresult.designation;
                this.passprintlst.push(PassPrint);
              });
            }
          });

          //this.getUserDetails(this.passData.passId);

        });
      }
    });
  }

  ngOnInit() {
  }
  getOrganizationUnitlist(OrgId: number) {
    // console.log('getOrganizationUnits');
    this.orgService.getOrganization(OrgId).subscribe((response: any) => {
      this.unticode = response.orgCode;
    });
  }
  getVendor(id: number) {
    this.firmegSerive.getfirmregistration(id).subscribe((response: FirmRegistrationModel) => {
      this.vendorname = response.shortName ? response.shortName : response.firmName;
    });
  }
  getUserDetails(id: number) {
    if (this.passFor == 1) {
      this.vendorworkerservices.getVendorWorker(id).subscribe((response: VendorworkerModel) => {
        this.name = response.nameOfWorker;
        this.photo = response.photo;
        this.idproofNo = response.iDProofNo;
        this.vehicleNo = response.vehicleNo;
        this.designation = response.designation;
      });
    }
    if (this.passFor == 2) {
      this.vendorsuperService.getVendorSupervisor(id).subscribe((response: VendorSupervisorModel) => {
        this.name = response.nameOfSupervisor;
        this.photo = response.photo;
        this.idproofNo = response.iDProofNo;
        this.vehicleNo = response.personalVehicleRegNo;
        this.designation = response.designation;
      });
    }
    if (this.passFor == 3) {
      this.vendorDriverservices.getVendorDriver(id).subscribe((response: VendorDriverModel) => {
        this.name = response.driverName;
        this.photo = response.photo;
        this.idproofNo = response.iDProofNo;
        this.vehicleNo = response.vehicleNo;
        this.designation = response.designation;
      });
    }
  }
  back() {
    sessionStorage.setItem("passFor", this.passFor + "");
    sessionStorage.setItem("vendorId", this.vendorId + "");
    this.router.navigate(["passapprovallist"]);
  }
  Print() {
    // let printContents, popupWin;
    // printContents = document.getElementById('print-section').innerHTML;
    // popupWin = window.open();
    // popupWin.document.open();
    // popupWin.document.write(`
    //       <html>
    //         <head>
    //           <link rel="stylesheet" type="text/css" href="passprint.component.css">
    //         </head>
    //         <body onload="window.print();window.close()">${printContents}</body>
    //       </html>`
    // );
    // popupWin.document.close();

    $("#pagetitle").css("display", "none");
    $(".printPageButton").css("display", "none");
    $(".copyright").css("display", "none");
    $(".breakprint").css("height", "300px");
    window.print();
    $("#pagetitle").css("display", "block");
    $(".printPageButton").css("display", "block");
    $(".copyright").css("display", "block");
    $(".breakprint").css("height", "0px");

  }
  checkDevion(value: number) {
    value++;
    if (value % 3 == 0) {
      return true;
    } else {
      return false;
    }

  }
}
