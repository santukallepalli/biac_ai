import { Component, OnInit, ViewChild } from '@angular/core';
import { ModalDismissReasons, NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { MessageService } from 'primeng/api';
import { AuthService } from 'src/app/auth.service';
import { Parameter } from 'src/app/admin/models/parameter.model';
import { Router, ActivatedRoute } from '@angular/router';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { RouteMasterService } from '../services/routemaster.service';
import { RevisedroutesModel, RouteMasterModel, RouteTransModel } from '../models/routemaster.model';
import { Organization } from 'src/app/admin/models/organization.model';
import { ParameterService } from 'src/app/admin/parameter.service';
import { OrganizationService } from 'src/app/admin/organization.service';


@Component({
  selector: 'app-routes-revised',
  templateUrl: './routes-revised.component.html',
  styleUrls: ['./routes-revised.component.css']
})
export class RoutesRevisedComponent implements OnInit {

  public modelList = new Array<RouteTransModel>();


  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;
  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject();
  fromDate: Date; toDate: Date; updateMode = false;
  units: Array<Organization> = [];
  selectedDocument: File; documentUpload = "";
  unitId = 0; shift = 1;unitName="";
  constructor(private router: Router, private acroute: ActivatedRoute, private messageService: MessageService, private modalService: NgbModal, private authService: AuthService,
    private _routeService: RouteMasterService, private parameterService: ParameterService, private orgService: OrganizationService) {
    this.fromDate = new Date();
  }

  ngOnInit() {
    this.getUnits();
    this.dtOptions = {
      dom: 'Bfrtip',
      searching: true,
      buttons: [
        {
          extend: 'print',
          text: '  <i class="fa fa-print"></i> ',
          titleAttr: 'Print'
        },
        {
          extend: 'pdf',
          title: 'Revised Routes',
          filename: 'revised_routes' + this.formatDate(new Date()),
          exportOptions: {
            columns: [0, 1, 2]
          },
          text: '<i class="fa fa-file-pdf-o"></i> ',
          orientation: 'landscape',
          titleAttr: 'Pdf'

        }, {
          extend: 'excel',
          title: 'Revised Routes',
          filename: 'revised_routes-' + this.formatDate(new Date()),
          exportOptions: {
            columns: [0, 1, 2]
          },
          text: '<i class="fa fa-file-excel-o"></i> ',
          titleAttr: 'Excel'
        }]
    };
    //this.GetRouteMasterbyUnit();
  }
  GetRouteMasterbyUnit() {
    const formdate = this.formatDate(this.fromDate);
    this.unitName=this.getOrganization(Number(this.unitId));
    this._routeService.GetRouteMasterbyUnit(formdate, Number(this.unitId), this.shift).subscribe((response: any) => {
      this.modelList = response;
      this.rerender();
    });
  }
  SaveRouteRevised(item:RouteTransModel){
    var revisedRoutesModel=new RevisedroutesModel();
    revisedRoutesModel.revisedDate=this.formatDate(this.fromDate);
    revisedRoutesModel.routeID=item.route_ID;
    revisedRoutesModel.unitID=this.unitId;
    revisedRoutesModel.shiftID=this.shift;
    this._routeService.Revisedroutes(revisedRoutesModel).subscribe((response: any) => {
      this.messageService.add({ severity: 'success', summary: "Revised Route successfully", detail: '', sticky: false });
      this.GetRouteMasterbyUnit();
    });
  }
  DeleteRevised(item:RouteTransModel){
    this._routeService.DeleteRevisedDate(item.revisedID).subscribe((response: any) => {
      this.messageService.add({ severity: 'success', summary: "Un-Revised Route successfully", detail: '', sticky: false });
      this.GetRouteMasterbyUnit();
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

    return [day, month, year].join('-');
  }
  rerender(): void {
    this.dtElement.dtInstance.then((dtInstance: DataTables.Api) => {
      // Destroy the table first
      dtInstance.destroy();
      // Call the dtTrigger to rerender again
      this.dtTrigger.next();
    });
  }
  getUnits() {
    this.orgService.getOrganizationUnits().subscribe((response: [any]) => {
      this.units = response;
    });
  }
  getOrganization(unitID: number) {
    for (const org of this.units) {
      if (org.orgId === Number(unitID)) {
        return org.orgCode;
      }
    }
    return '';
  }

  ngAfterViewInit(): void {
    this.dtTrigger.next();
  }
  ngOnDestroy(): void {
    this.dtTrigger.unsubscribe();
  }
  onSelectedDocChange(event) {
    if (event.target.files.length > 0) {
      this.selectedDocument = event.target.files[0];
    }
  }

}


