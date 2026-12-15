import { Component, OnInit } from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import { FirmRegistrationModel } from '../../vendor/models/firmregistration.model';
import { FirmRegistrationService } from '../../vendor/services/firmregistration.service';
@Component({
  selector: 'app-vendorvehicles-edit',
  templateUrl: './vendorvehicles-edit.component.html',
  styleUrls: ['./vendorvehicles-edit.component.css']
})
export class VendorvehiclesEditComponent implements OnInit {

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
    this.router.navigate(["vehicledetails"]);
  }
}