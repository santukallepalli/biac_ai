import { Component, OnInit } from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import { FirmRegistrationModel } from '../../vendor/models/firmregistration.model';
import { FirmRegistrationService } from '../../vendor/services/firmregistration.service';

@Component({
  selector: 'app-vendorvehicles',
  templateUrl: './vendorvehicles.component.html',
  styleUrls: ['./vendorvehicles.component.css']
})
export class VendorvehiclesComponent implements OnInit {
firmName="";contractId=0;
  constructor(private router: Router, private route: ActivatedRoute,private firmegSerive: FirmRegistrationService) { }

  ngOnInit() {
    this.route.queryParams.subscribe(params => {
      this.contractId=params["firmregId"];
      this.firmegSerive.getfirmregistration(params["firmregId"]).subscribe((firmregData: FirmRegistrationModel) => {
        this.firmName=firmregData.firmName;
      });
  });
  }
  back() {
    sessionStorage.setItem("FirmId",this.contractId+"");
    this.router.navigate(["firmregistration"]);
  }
  
}

