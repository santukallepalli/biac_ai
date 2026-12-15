import { Component, OnInit, ViewChild } from '@angular/core';
import { VehicleDetailsReportModel } from '../../../models/fleetreport.model';
import { ReportServices } from '../../../services/feeltreport.service';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
@Component({
  selector: 'app-detaildocumentreport',
  templateUrl: './detaildocumentreport.component.html',
  styleUrls: ['./detaildocumentreport.component.css']
})
export class DetaildocumentreportComponent implements OnInit {
  vehicledetailsreportlst: VehicleDetailsReportModel[] = [];
  @ViewChild(DataTableDirective, { static: false })

  dtElement: DataTableDirective;
  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject();
  
  constructor(private reportService: ReportServices,private modalService: NgbModal) { 
    
  }

  ngOnInit() {
    this.vehicledetailsreportlst = [];
    this.reportService.documentdetailpopupActionObservable.subscribe((Id: number)=> {
      if (Id) {
        this.reportService.getVehicleDetailsReport(Id).subscribe((response: any) => {

          if (response.Message != "No details") {
            this.vehicledetailsreportlst = response.VehicleRptDt;
            console.log(this.vehicledetailsreportlst);
            //this.rerender();
          }
        });
      }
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
  closeModal() {this.modalService.dismissAll() }

  private getDismissReason(reason: any): string {
    if (reason === ModalDismissReasons.ESC) {
      return 'by pressing ESC';
    } else if (reason === ModalDismissReasons.BACKDROP_CLICK) {
      return 'by clicking on a backdrop';
    } else {
      return `with: ${reason}`;
    }
    
  }

}
