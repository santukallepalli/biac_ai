import { Component, OnInit, ViewChild } from '@angular/core';
import { ModalDismissReasons, NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { MessageService } from 'primeng/api';
import { AuthService } from 'src/app/auth.service';
import { Parameter } from 'src/app/admin/models/parameter.model';
import { Router, ActivatedRoute } from '@angular/router';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { RouteMasterService } from '../services/routemaster.service';
import { RouteMasterModel } from '../models/routemaster.model';
import { Organization } from 'src/app/admin/models/organization.model';
import { ParameterService } from 'src/app/admin/parameter.service';
import { OrganizationService } from 'src/app/admin/organization.service';

@Component({
  selector: 'app-route-master',
  templateUrl: './route-master.component.html',
  styleUrls: ['./route-master.component.css']
})
export class RouteMasterComponent implements OnInit {

  public model = new RouteMasterModel();
  public modelList = new Array<RouteMasterModel>();


  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;
  dtOptions: any = {};
  dtTrigger: Subject<any> = new Subject();
  fromDate: Date; toDate: Date; updateMode = false;
  units: Array<Organization> = [];
  selectedDocument: File; documentUpload = "";

  constructor(private router: Router, private acroute: ActivatedRoute, private messageService: MessageService, private modalService: NgbModal, private authService: AuthService,
    private _routeService: RouteMasterService, private parameterService: ParameterService, private orgService: OrganizationService) { }

  ngOnInit() {
    this.model.routeID = 0;
    this.model.unitID = 0;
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
          title: 'Digital Signature',
          filename: 'digital_ignature' + this.formatDate(new Date()),
          exportOptions: {
            columns: [0, 1, 2, 3]
          },
          text: '<i class="fa fa-file-pdf-o"></i> ',
          orientation: 'landscape',
          titleAttr: 'Pdf'

        }, {
          extend: 'excel',
          title: 'Digital Signature',
          filename: 'digital_ignature-' + this.formatDate(new Date()),
          exportOptions: {
            columns: [0, 1, 2, 3]
          },
          text: '<i class="fa fa-file-excel-o"></i> ',
          titleAttr: 'Excel'
        }]
    };
    this.GetAllRouteMaster();
  }
  GetAllRouteMaster() {
    this._routeService.GetAllRouteMaster().subscribe((response: any) => {
      this.modelList = response;
      this.rerender();
    });
  }
  GetRouteMaster(Id: number) {
    this._routeService.GetRouteMaster(Id).subscribe((response: any) => {
      this.model = response;
      this.updateMode = true;
    });
  }
  updateStatus(item: RouteMasterModel) {
    item.isactive = item.isactive ? false : true;
    this._routeService.SaveRouteMaster(item).subscribe((response: any) => {
      this.messageService.add({ severity: 'success', summary: "Route Master Status update successfully", detail: '', sticky: false });
      this.ResetAfterSave();
    });
  }
  Save() {
    if (this.model.route_name && this.model.routecode && this.model.unitID != 0) {
      var restrictDublicate = this.model.routeID == 0 ? this.modelList.filter(x => x.routecode.toLowerCase()=== this.model.routecode.toLowerCase() && x.unitID === this.model.unitID) : this.modelList.filter(x => x.routecode.toLowerCase()=== this.model.routecode.toLowerCase() && x.unitID === this.model.unitID && x.routeID !== this.model.routeID);
      if (restrictDublicate.length == 0) {
        this._routeService.SaveRouteMaster(this.model).subscribe((response: any) => {
          const msg = this.model.routeID == 0 ? "Route Master Added Successfully" : "Route Master Update Successfully";
          this.model.isactive = this.model.routeID == 0 ? true : this.model.isactive;
          this.messageService.add({ severity: 'success', summary: msg, detail: '', sticky: false });
          this.ResetAfterSave();
        });
      } else {
        this.messageService.add({ severity: 'error', summary: "Route Code already exist", detail: '', sticky: false });
      }
    }
  }
  Reset() {
    this.model.unitID = 0;
    this.model.route_name = "";
    this.model.routecode = "";
  }

  ResetAfterSave() {
    this.model = new RouteMasterModel();
    this.model.unitID = 0;
    this.updateMode = false;
    this.GetAllRouteMaster();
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
      this.units = response;//console.log(this.units);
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

