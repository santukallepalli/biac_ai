import { Component, OnInit } from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import { FirmRegistrationService } from '../../vendor/services/firmregistration.service';
import { FirmRegistrationModel, ContractAgencyStaff, MContractRequest, ContractAgency } from '../models/firmregistration.model';
import { AuthService } from '../../auth.service';
import { FirmRegistrationStffService } from '../services/firmregistrationstaff.service';
import { VendorWorkerService } from '../services/vendorworker.services';
import { PassServices } from '../../pass/services/passgeneration.services';
@Component({
  selector: 'app-vendor-workerdetails',
  templateUrl: './vendor-workerdetails.component.html',
  styleUrls: ['./vendor-workerdetails.component.css']
})
export class VendorWorkerdetailsComponent implements OnInit {

  vendorId = 0;vendorName="";noofcount="";noofpassesissued=0;unitID;
  constructor(private router: Router, private route: ActivatedRoute,private vendorworkerservices: VendorWorkerService,private PassService: PassServices, private firmegSerive: FirmRegistrationService, private firmegStaffSerive: FirmRegistrationStffService, private authService: AuthService) {
    this.route.queryParams.subscribe(params => {
      this.vendorId = params["firmregId"];
      this.noofcount=params["noofcount"];
      this.firmegSerive.getfirmregistration(this.vendorId).subscribe((firmregData: FirmRegistrationModel) => {
        this.unitID = this.authService.getUser().unitId;
        this.vendorName=firmregData.firmName;
        // this.firmegStaffSerive.getfirmRegStaffValues(this.unitID, this.vendorId).subscribe((staffData: any) => {
        //   if(staffData!=""){
        //   this.noofcount=staffData[0].noOfWorkers;
        // }
        // });
        this.PassService.getallNamesPass(String(1), Number(this.unitID), Number(this.vendorId)).subscribe((response: any) => {
          this.noofpassesissued=response.length;
        });
      });
    });
  }
  ngOnInit() {
  }
  back() {
    sessionStorage.setItem("FirmId",this.vendorId+"");  
    this.router.navigate(["firmregistration"]);
  }
}
