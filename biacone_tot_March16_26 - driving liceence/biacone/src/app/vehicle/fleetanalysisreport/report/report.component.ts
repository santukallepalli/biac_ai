import { Component, OnInit, ViewChild } from '@angular/core';
import { StatutoryDocReportmodel, StatutoryDetailsmodel, VehicleDetailsReportModel, DocumentStatusModel } from '../../models/fleetreport.model';
import { ReportServices } from '../../services/feeltreport.service';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { VendorbusesService } from '../../services/vendorbuses.service';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { Router, ActivatedRoute } from '@angular/router';
import { AuthService } from './../../../auth.service';
import { Vendorbuses } from '../../models/Vendorbuses.model';
@Component({
  selector: 'app-report',
  templateUrl: './report.component.html',
  styleUrls: ['./report.component.css']
})
export class ReportComponent implements OnInit {
  statutorydetailsstatuslst: StatutoryDetailsmodel[] = [];
  statutorydocreportlst: StatutoryDocReportmodel[] = [];
  checkstatutorydocreportlst: StatutoryDocReportmodel[] = [];
  vehicledetailsreportlst: VehicleDetailsReportModel[] = [];
  closeResult: string;
  documentstatuslst: DocumentStatusModel[] = [];
  VendorId = ""; expiresDays = ""; documentType = ""; fromDate = Date; todate = Date; docvendorId = 0;
  vendorbuslst: Array<Vendorbuses>;

  @ViewChild(DataTableDirective, { static: false })

  dtElement: DataTableDirective;
  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject();


  constructor(private router: Router, private reportService: ReportServices, private modalService: NgbModal, private vendorbusService: VendorbusesService, private authService: AuthService) {

    this.getVindorbuses();
    //this.GetDocumentStatus();

  }

  ngOnInit() {
    this.statutorydetailsstatuslst = [];
    this.vehicledetailsreportlst = [];
    this.GetStatutoryDetails();
    this.dtOptions = {
      dom: 'Bfrtip',
      searching: true,
      buttons: [
        'print',
        {
          extend: 'pdf',
          title: 'Documents status',
          filename: 'Documents_status',

        }, {
          extend: 'excel',
          title: 'Documents status',
          filename: 'Documents_status',

        }]


    };
  }
  GetStatutoryDetails() {
    var UnitId = this.authService.getUser().unitId;
    this.reportService.getStatutoryDetails(Number(UnitId)).subscribe((response: any) => {
      this.statutorydetailsstatuslst = response;
    });
  }
  GetDocumentStatus() {

    var url = "";
    url += this.VendorId == "" ? "?VendorId" : "?VendorId=" + this.VendorId;
    url += this.documentType == "" ? "&DocType" : "&DocType=" + this.documentType;
    url += this.expiresDays == "" ? "&ExpDate" : "&ExpDate=" + this.expiresDays;

    url += this.formatDate(this.fromDate) == "NaN-NaN-NaN" ? "&fromDate" : "&fromDate=" + this.formatDate(this.fromDate);
    url += this.formatDate(this.todate) == "NaN-NaN-NaN" ? "&Today" : "&Today=" + this.formatDate(this.todate);
    this.reportService.getDocumentStatus(url).subscribe((response: any) => {
      
      this.documentstatuslst = response;
      console.log(this.documentstatuslst);


    });
  }
  getVindorbuses() {
    this.vendorbusService.getallVendorBusses().subscribe((response: [any]) => {
      this.vendorbuslst = response;
      console.log(this.vendorbuslst);
    });
  }
  Getstdocreport(checked: boolean, vendorId: number) {
    this.checkstatutorydocreportlst = this.statutorydocreportlst;
    var UnitId = this.authService.getUser().unitId;
    if (checked == true) {
      this.reportService.getStatutoryDocReport(vendorId, Number(UnitId)).subscribe((response: any) => {
        if (response.Message != "No details") {

          this.statutorydocreportlst.push(response);
          console.log(this.statutorydocreportlst);
        }

      });
    }
    else {
      //console.log(this.checkstatutorydocreportlst);
      this.statutorydocreportlst = [];
      this.checkstatutorydocreportlst.forEach(item => {
        if (item.vendorID != vendorId) {
          this.statutorydocreportlst.push(item);
        }

      });


    }
  }
  openModal(content, docreport: StatutoryDocReportmodel) {

    // this.reportService.openDocunemtDetilastatus(docreport.VendorID);
    // this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
    //   this.closeResult = `Closed with: ${result}`;

    // }, (reason) => {
    //   this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    // });
    this.vehicledetailsreportlst = [];//alert(docreport.VendorID);
    this.docvendorId = docreport.vendorID;
    this.reportService.getVehicleDetailsReport(docreport.vendorID).subscribe((response: any) => {
      if (response.Message != "No details") {
        this.vehicledetailsreportlst = response;
        // this.rerender();
        this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
          this.closeResult = `Closed with: ${result}`;

        }, (reason) => {
          this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
        });
      }
    });

  }
  private getDismissReason(reason: any): string {
    if (reason === ModalDismissReasons.ESC) {
      return 'by pressing ESC';
    } else if (reason === ModalDismissReasons.BACKDROP_CLICK) {
      return 'by clicking on a backdrop';
    } else {
      return `with: ${reason}`;
    }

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
  GotoStadocumentReport() {
    this.modalService.dismissAll();
    this.router.navigate(['statutorydocumentreport'], { queryParams: { VendorId: this.docvendorId } });
  }
  totalInsureanceAmount(basicPremium: string, taxes: string) {
    return parseInt(basicPremium) + parseInt(taxes);
  }
}
