import { Component, OnInit, ViewChild } from '@angular/core';
import { StatutoryDocReportmodel, StatutoryDetailsmodel, VehicleDetailsReportModel, DocumentStatusModel } from '../../models/fleetreport.model';
import { ReportServices } from '../../services/feeltreport.service';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { VendorbusesService } from '../../services/vendorbuses.service';
import { Vendorbuses } from 'src/app/vehicle/models/Vendorbuses.model';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { Router, ActivatedRoute } from '@angular/router';
@Component({
  selector: 'app-statutorydocuments',
  templateUrl: './statutorydocuments.component.html',
  styleUrls: ['./statutorydocuments.component.css']
})
export class StatutorydocumentsComponent implements OnInit {
  statutorydetailsstatuslst: StatutoryDetailsmodel[] = [];
  statutorydocreportlst: StatutoryDocReportmodel[] = [];
  checkstatutorydocreportlst: StatutoryDocReportmodel[] = [];
  vehicledetailsreportlst: VehicleDetailsReportModel[] = [];
  closeResult: string;
  documentstatuslst: DocumentStatusModel[] = [];
  VendorId = "";
  vendorbuslst: Array<Vendorbuses>;

  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject();

vendorname="";
  constructor(private router: Router, private route: ActivatedRoute, private reportService: ReportServices, private modalService: NgbModal, private vendorbusService: VendorbusesService) {
    this.route.queryParams.subscribe(params => {
      this.VendorId = params["VendorId"];
      this.vehicledetailsreportlst = [];//alert(docreport.VendorID);
      this.reportService.getVehicleDetailsReport(Number(this.VendorId)).subscribe((response: any) => {
        
        if (response.Message != "No details") {
          this.vehicledetailsreportlst = response;
        
          if(this.vehicledetailsreportlst.length>0){
          this.vendorname=this.vehicledetailsreportlst[0].vendorName;
          this.rerender();

          }
          //console.log(this.vehicledetailsreportlst);
        }
      });
    });
    //this.GetDocumentStatus();

  }

  ngOnInit() {
    //this.statutorydetailsstatuslst = [];
    //this.vehicledetailsreportlst = [];
    this.dtOptions = {
      dom: 'Bfrtip',
      searching: true,

      buttons: [
        {
          extend: 'print',
          text:      '  <i class="fa fa-print"></i> ',
          titleAttr: 'Print'
        },
        {
          extend: 'pdf',
          title:  'Statutorydocument Report',
          filename: 'statutorydocument'+'-'+this.formatDate(new Date()),
      
          text: '<i class="fa fa-file-pdf-o"></i> ',
          orientation: 'landscape',
          titleAttr: 'Pdf'

        }, {
          extend: 'excel',
          title:  'Statutorydocument Report',
          filename: 'statutorydocument'+'-'+this.formatDate(new Date()),
         
          text:'<i class="fa fa-file-excel-o"></i> ',
          titleAttr: 'Excel'
        }]

    };
    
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
  formatDate(date) {
    var d = new Date(date),
      month = '' + (d.getMonth() + 1),
      day = '' + d.getDate(),
      year = d.getFullYear();

    if (month.length < 2)
      month = '0' + month;
    if (day.length < 2)
      day = '0' + day;

    return [year, month, day].join('-');
  }
  RoundValue(value: string) {
    return Math.round(Number(value));
  }
  Back(){
    this.router.navigate(['far_report']);
  }
}
