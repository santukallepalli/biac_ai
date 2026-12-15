import { Component, OnInit } from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import { FirmRegistrationService } from '../../vendor/services/firmregistration.service';
import { FirmRegistrationModel, ContractAgencyStaff, MContractRequest, ContractAgency } from '../models/firmregistration.model';
import { AuthService } from '../../auth.service';
import { FirmRegistrationStffService } from '../services/firmregistrationstaff.service';
import { VendorDriverService } from '../services/vendordriver.services';
import { PassServices } from '../../pass/services/passgeneration.services';

@Component({
  selector: 'app-vendor-driverdetails',
  templateUrl: './vendor-driverdetails.component.html',
  styleUrls: ['./vendor-driverdetails.component.css']
})
export class VendorDriverdetailsComponent implements OnInit {
  vendorId = 0;vendorName="";noofcount="";noofpassesissued=0;unitID;
  constructor(private router: Router, private route: ActivatedRoute,private PassService: PassServices,private vendorDriverservices: VendorDriverService, private firmegSerive: FirmRegistrationService, private firmegStaffSerive: FirmRegistrationStffService, private authService: AuthService) {
    this.route.queryParams.subscribe(params => {
      this.vendorId = params["firmregId"];
      this.noofcount=params["noofcount"];
      this.firmegSerive.getfirmregistration(this.vendorId).subscribe((firmregData: FirmRegistrationModel) => {
        this.unitID = this.authService.getUser().unitId;
        this.vendorName=firmregData.firmName;
        // this.firmegStaffSerive.getfirmRegStaffValues(this.unitID, this.vendorId).subscribe((staffData: any) => {
        //   if(staffData!=undefined){
        //   this.noofcount=staffData[0].noOfContractDrivers;
        //   }
        // });
        this.PassService.getallNamesPass(String(3), Number(this.unitID), Number(this.vendorId)).subscribe((response: any) => {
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