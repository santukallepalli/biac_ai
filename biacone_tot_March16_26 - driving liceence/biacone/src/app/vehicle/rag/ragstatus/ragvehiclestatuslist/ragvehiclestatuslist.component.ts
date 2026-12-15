import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { RagStatusServices } from '../../../services/ragstatus.service';
import { RagStatusModel, RagStatusTableModel, RagVehStatusDetailsModel } from '../../../models/ragstatus.model'
import { Router, ActivatedRoute } from '@angular/router';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { AuthService } from './../../../../auth.service';

@Component({
  selector: 'app-ragvehiclestatuslist',
  templateUrl: './ragvehiclestatuslist.component.html',
  styleUrls: ['./ragvehiclestatuslist.component.css']
})
export class RagvehiclestatuslistComponent implements OnInit {
  vendorId = 0;
  vendorName = ""; sub; ragVehiclepersent = 0;
  year = 0; period = "";
  ragvehiclestatuslst: RagVehStatusDetailsModel[] = [];
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: DataTables.Settings = {};
ragFor:string;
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
this.ragFor=  params["ragFor"];
    
      console.log(this.ragvehiclestatuslst);
    });
    this.ragvehiclestatuslst=JSON.parse(sessionStorage.getItem('vehiclestatusList'));
    //this.rerender();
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
  GotoVehiclewiseStatus(ragStatus: any) {
    this.router.navigate(['ragstatusvehiclewise'], { queryParams: {VendorId:this.vendorId,ragFor:this.ragFor, Ragpersent:this.ragVehiclepersent, name: this.vendorName,  unit: ragStatus.unitName, RegNo: ragStatus.vehicleRegNo, regID: ragStatus.vegregID, model: ragStatus.manfacture, year: this.year, period: this.period } });

  }
  Back(){
    this.router.navigate(['ragstatus']);
  }
}

