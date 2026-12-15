import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { RagStatusServices } from '../../../services/ragstatus.service';
import { RagStatusModel, RagStatusTableModel, RagVehStatusDetailsModel } from '../../../models/ragstatus.model'
import { Router, ActivatedRoute } from '@angular/router';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { AuthService } from './../../../../auth.service';
@Component({
  selector: 'app-ragvehiclestatus',
  templateUrl: './ragvehiclestatus.component.html',
  styleUrls: ['./ragvehiclestatus.component.css']
})
export class RagvehiclestatusComponent implements OnInit {
  vendorId = 0;
  vendorName = ""; sub; ragVehiclepersent = 0;
  year = 0; period = "";
  ragvehiclestatuslst: RagVehStatusDetailsModel[] = [];
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: DataTables.Settings = {};

  dtTrigger: Subject<any> = new Subject();

  constructor(private ragstatusService: RagStatusServices, private router: Router, private route: ActivatedRoute,private authService: AuthService
  ) {
    //this.router.navigate(['/ragstatus'])
  }

  ngOnInit() {
    this.sub = this.route.queryParams.subscribe(params => {
      // Defaults to 0 if no query param provided.
      this.vendorId = params["VendorId"];
      this.vendorName = params["VendorName"];
      this.ragVehiclepersent = params["Ragpersent"];
      this.period = params["Period"];
      this.year = params["Year"];
      var UnitId = this.authService.getUser().unitId;
      this.ragstatusService.getRagVehicleStatus(this.vendorId,Number(UnitId)).subscribe((responce: any) => {
        if (responce.Message != "No details") {
          this.ragvehiclestatuslst = responce;
          this.rerender();
        }
      });

    });

  }
  ngOnDestroy(): void {
    // Do not forget to unsubscribe the event
    this.dtTrigger.unsubscribe();
  }
  ngAfterViewInit(): void {
    this.dtTrigger.next();
  }
  rerender(): void {
    this.dtElement.dtInstance.then((dtInstance: DataTables.Api) => {
      // Destroy the table first
      dtInstance.destroy();
      // Call the dtTrigger to rerender again
      this.dtTrigger.next();
    });
  }
  GotoVehiclewiseStatus(ragStatus: RagVehStatusDetailsModel) {
    this.router.navigate(['ragstatusvehiclewise'], { queryParams: {VendorId:this.vendorId,Ragpersent:this.ragVehiclepersent, name: this.vendorName, routeNo: ragStatus.routeNo, unit: ragStatus.unitName, RegNo: ragStatus.registrationNumber, regID: ragStatus.routeID, model: ragStatus.model, year: this.year, period: this.period } });

  }
  Back(){
    this.router.navigate(['ragstatus']);
  }
}
