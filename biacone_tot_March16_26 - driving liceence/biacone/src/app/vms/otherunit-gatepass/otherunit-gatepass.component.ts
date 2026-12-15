import { Component, OnInit } from '@angular/core';
import { VisitorService } from 'src/app/visitor.service';
import { Visitor } from '../models/visitor.model';

@Component({
  selector: 'app-otherunit-gatepass',
  templateUrl: './otherunit-gatepass.component.html',
  styleUrls: ['./otherunit-gatepass.component.css']
})
export class OtherunitGatepassComponent implements OnInit {
  visitorTypes = [];
  visitorType = 1;
  visitorId: number;
  action: string;
  officialVisitorDetails: Visitor;
  foreignerVisitorDetails: Visitor;
  oneDayVisitorDetails: Visitor;
  interviewVisitorDetails: Visitor;

  constructor(private visitorService: VisitorService) { }

  ngOnInit() {

    this.visitorTypes = [ {
      name: 'Domestic',
      code: 1
    }, {
      name: 'Foreigner',
      code: 2
    }, {
      name: 'Interview',
      code: 3
    }, {
      name: 'Temporary Pass',
      code: 4
    }, {
      name: 'Vehicle Gate Pass',
      code: 5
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