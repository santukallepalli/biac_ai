import { Component, OnInit } from '@angular/core';
import { RagStatusServices } from '../../../services/ragstatus.service';
import { RagStatusModel, RagStatusTableModel, RagVehStatusDetailsModel } from '../../../models/ragstatus.model'
import { Ragstatusparamaterwisemodel, Ragstatusparamatersmodel, RagstatusparamaterStatusmodel } from '../../../models/ragstatusparamaterwise.model'
import { Router, ActivatedRoute } from '@angular/router';
import { element } from 'protractor';

@Component({
  selector: 'app-ragstatusvehiclewise',
  templateUrl: './ragstatusvehiclewise.component.html',
  styleUrls: ['./ragstatusvehiclewise.component.css']
})
export class RagstatusvehiclewiseComponent implements OnInit {
  venodrId = ""; vendorName = ""; routeNo = ""; unitName = ""; RegNo = ""; RegID = 0; Model = ""; Year = 0; Period = ""; Ragpersent = 0;
  ragvehstatuslst: RagstatusparamaterStatusmodel[] = [];
  ragvehstatusparameterlst: Ragstatusparamatersmodel[] = [];
  ragvehwisestatuslst: Ragstatusparamaterwisemodel[] = []; ragvehicleshow = false;
  ragFor:string;
  constructor(private ragstatusService: RagStatusServices, private router: Router, private route: ActivatedRoute) { }

  ngOnInit() {
    this.route.queryParams.subscribe(params => {
      // Defaults to 0 if no query param provided.
      this.vendorName = params["name"];
      this.routeNo = params["routeNo"];
      this.unitName = params["unit"];
      this.RegNo = params["RegNo"];
      this.RegID = params["regID"];
      this.Model = params["model"];
      this.Year = params["year"];
      this.Period = params["period"];
      this.venodrId = params["VendorId"];
      this.Ragpersent = params["Ragpersent"];
      this.ragFor=  params["ragFor"];
      this.GetRagStatusVehicleWise();

    })
  }
  GetRagStatusVehicleWise() {
    this.ragvehstatuslst = []; this.ragvehstatusparameterlst = []; this.ragvehwisestatuslst = [];
    this.ragstatusService.getRagStatusVehicleWise(this.Year, this.Period, this.RegID).subscribe((responce: any) => {
      var ragvehstatuslstrsult = responce;
      //console.log(responce);
      ragvehstatuslstrsult.forEach(element => {
        this.ragstatusService.getRagStatusParamaterWise(this.Year, this.Period, this.RegID, element.parameterId).subscribe((result: any) => {
          var ragstatuswise = new Ragstatusparamaterwisemodel();
          ragstatuswise.parameterheadId = element.parameterId;
          ragstatuswise.parameterheadName = element.parameterName;
          ragstatuswise.ragstatusParameter = result; var _totalPoints = 0, _obtainedPoints = 0, _notapplicablepoints = 0;
          ragstatuswise.ragstatusParameter.forEach(val => {
            _totalPoints += val.maxScore;
            _obtainedPoints += val.obtained;
            if (val.notApplicable == true) {
              _notapplicablepoints += val.obtained;
            }
          });
          var RagVehiclestatus = new RagstatusparamaterStatusmodel();
          RagVehiclestatus.obtainedPoints = _obtainedPoints; RagVehiclestatus.parameterId = element.parameterId;
          RagVehiclestatus.parameterName = element.parameterName; RagVehiclestatus.totalPoints = _totalPoints;
          var ragcalvalue = _obtainedPoints/(_totalPoints - _notapplicablepoints) * 100;
          RagVehiclestatus.ragPresentage=Math.round(ragcalvalue);
          this.ragvehstatuslst.push(RagVehiclestatus);
//console.log(RagVehiclestatus);
          if (result.length > 0) { this.ragvehicleshow = true };
          this.ragvehwisestatuslst.push(ragstatuswise);
          //console.log(ragstatuswise);
        });
      });

    });
  }
  CheckRagPresentage(raghead: RagstatusparamaterStatusmodel) {
    raghead.obtainedPoints = raghead.obtainedPoints == null ? 0 : raghead.obtainedPoints;
    raghead.totalPoints = raghead.totalPoints == null ? 0 : raghead.totalPoints;
    raghead.ragPresentage = raghead.ragPresentage == null ? 0 : raghead.ragPresentage;

  }
  Back() {
    this.router.navigate(['ragvehiclestatuslist'], { queryParams: { VendorId: this.venodrId,ragFor:this.ragFor, VendorName: this.vendorName, Ragpersent: this.Ragpersent, Year: this.Year, Period: this.Period } });


  }
}
