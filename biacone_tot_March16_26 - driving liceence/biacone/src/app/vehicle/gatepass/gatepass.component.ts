import { Component, OnInit } from '@angular/core';
import { VisitorService } from 'src/app/visitor.service';
import { Visitor } from '../../vms/models/visitor.model';
import { Vehicle_GatePass } from '../models/vehicle_gatepass.model';
@Component({
  selector: 'app-gatepass',
  templateUrl: './gatepass.component.html',
  styleUrls: ['./gatepass.component.css']
})
export class GatepassComponent implements OnInit {

  visitorTypes = [];
    visitorType = 1;
  visitorId: number;
  action: string;
  officialVisitorDetails: Visitor;
  foreignerVisitorDetails: Visitor;
  oneDayVisitorDetails: Visitor;
  interviewVisitorDetails: Visitor;
    purposeTypes = [];
    purposeType = 1;

    importVehicleGatepass: Vehicle_GatePass;
    exportVehicleGatepass: Vehicle_GatePass;
    
    constructor(private visitorService: VisitorService) { }

  ngOnInit() {

      this.purposeTypes = [ {
      name: 'Import',
      code: 1
    }, {
      name: 'Export',
      code: 2
    }];

    this.action = 'add';

    this.visitorService.visitorActionObservable.subscribe((visitorAction: any) => {
      if (visitorAction.visitorId) {
        this.visitorId = visitorAction.visitorId;
        this.visitorService.getVisitorDetails(visitorAction.visitorId).subscribe((visitorDetails: Visitor) => {
          this.visitorType = Number(visitorDetails.visitingDetails[0].visitorType);
          if (this.visitorType === 1) {
            this.officialVisitorDetails = visitorDetails;
          } else if (this.visitorType === 2) {
            this.foreignerVisitorDetails = visitorDetails;
          } else if (this.visitorType === 3) {
            this.interviewVisitorDetails = visitorDetails;
          } else if (this.visitorType === 4) {
            this.oneDayVisitorDetails = visitorDetails;
          }
          this.action = visitorAction.action;
        });
      }
    });

  }
    
  changeForm() {
    console.log(this.visitorType);
  }

  visitorTypeChanged(visitorType: number) {
    this.visitorType = visitorType;
  }

}

