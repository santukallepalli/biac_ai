import { Component, OnInit, ViewChild } from '@angular/core';
import { StatutoryDocReportmodel, StatutoryDetailsmodel, VehicleDetailsReportModel, DocumentStatusModel, FleetVendorsModel } from '../../models/fleetreport.model';
import { ReportServices } from '../../services/feeltreport.service';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';
import { VendorbusesService } from '../../services/vendorbuses.service';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { Organization } from 'src/app/admin/models/organization.model';
import { OrganizationService } from 'src/app/admin/organization.service';
@Component({
  selector: 'app-documentstatus-fleet',
  templateUrl: './documentstatus-fleet.component.html',
  styleUrls: ['./documentstatus-fleet.component.css']
})
export class DocumentstatusFleetComponent implements OnInit {
  statutorydetailsstatuslst: StatutoryDetailsmodel[] = [];
  statutorydocreportlst: StatutoryDocReportmodel[] = [];
  checkstatutorydocreportlst: StatutoryDocReportmodel[] = [];
  vehicledetailsreportlst: VehicleDetailsReportModel[] = [];
  closeResult: string;
  documentstatuslst: DocumentStatusModel[] = [];
  VendorId = ""; expiresDays = ""; documentType = "1"; fromDate = Date; todate = Date;
  vendorbuslst: Array<FleetVendorsModel>;

  @ViewChild(DataTableDirective, { static: false })

  dtElement: DataTableDirective;
  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject();
  unitId = ''; documentTypelst: any; organizationUnits: Array<Organization>;
  constructor(private orgService: OrganizationService, private reportService: ReportServices, private modalService: NgbModal, private vendorbusService: VendorbusesService) {
    this.documentTypelst = [{ id: 1, name: 'Insurance' }, { id: 2, name: 'Road Tax' }, { id: 3, name: 'Polution' }, { id: 4, name: 'Vehicle Fitness' }, { id: 5, name: 'Vehicle Permit' }];
  }
  ngOnInit() {
    this.getVindorbuses();
    this.getOrganizationUnitlist();
  }
  GetDocumentStatus() {

    var url = "";
    url += this.VendorId == "" ? "?VendorId" : "?VendorId=" + this.VendorId;
    url += this.documentType == "" ? "&DocType" : "&DocType=" + this.documentType;
    url += this.expiresDays == "" ? "&ExpDate" : "&ExpDate=" + this.expiresDays;

    //url +=this.formatDate(this.fromDate)=="NaN-NaN-NaN"?"&fromDate":"&fromDate="+this.formatDate(this.fromDate);
    //url +=this.formatDate(this.todate)=="NaN-NaN-NaN"?"&Today":"&Today="+this.formatDate(this.todate);
    this.reportService.getDocumentStatus(url).subscribe((response: any) => {

      this.documentstatuslst = response;


    });
  }
  getVindorbuses() {
    this.vendorbuslst = [];
    this.reportService.getallVendors().subscribe((response: FleetVendorsModel[]) => {
      // response.forEach(item => {
      //   // alert(item.natureOfContractWork.indexOf("BUS"));
      //   if (item.natureOfContractWork.indexOf("BUS") !== -1) {
      //     // alert();
      //     this.vendorbuslst.push(item);
      //   }
      // });
       this.vendorbuslst=response;
      
    });
  }
  getOrganizationUnitlist() {
    // console.log('getOrganizationUnits');
    this.orgService.getOrganizationUnits().subscribe((response: any) => {
      this.organizationUnits = response;
    });
  }
  GetUnitCode(unitID: string) {
    for (const org of this.organizationUnits) {
      if (org.orgId == Number(unitID)) {
        return org.orgCode;
      }
    }
    return "";
  }
  getdocumentType() {
    if (this.documentType != "") {
      const documentid = Number(this.documentType) - 1;
      return this.documentTypelst[documentid].name;
    }
    return "";
  }
}
