import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { VendorTypeMasterModel } from '../../models/vendortypemaster.model';
import { vendortypemasterService } from '../../services/vendortypemaster.service';
import { MessageService } from 'primeng/api';
import { AuthService } from '../../../auth.service';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
@Component({
  selector: 'app-typemaster-list',
  templateUrl: './typemaster-list.component.html',
  styleUrls: ['./typemaster-list.component.css']
})
export class TypemasterListComponent implements OnInit {
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  vendormasterlst: VendorTypeMasterModel[] = [];
  dtTrigger: Subject<any> = new Subject();
  constructor(private authService: AuthService, private vehiclemasterServices: vendortypemasterService, private messageService: MessageService) {

  }


  ngOnInit() { 
    this.vendormasterlst = [];
    this.retrievemasterdetails();
    this.vehiclemasterServices.vendortypemasterCreatedObservable.subscribe((resp: boolean) => {
      if (resp) {
        this.retrievemasterdetails();
      }
    });
    this.dtOptions = {
      dom: 'Bfrtip',
      searching: true,
      buttons: [
        {
          extend: 'print',
          exportOptions: {
            columns: [0, 1, 2, 3]
          },
          text: '  <i class="fa fa-print"></i> ',
          titleAttr: 'Print'
        },
        {
          extend: 'pdf',
          title: 'Vendor Master Types',
          filename: 'vendormastertypes',
          exportOptions: {
            columns: [0, 1, 2, 3]
          },
          text: '<i class="fa fa-file-pdf-o"></i> ',
          titleAttr: 'Pdf'
        }, {
          extend: 'excel',
          title: 'Vendor Master Types',
          filename: 'vendormastertypes',
          exportOptions: {
            columns: [0, 1, 2, 3]
          },
          text: '<i class="fa fa-file-excel-o"></i> ',
          titleAttr: 'Excel'
        }]


    };

  }
  retrievemasterdetails() {
    this.vehiclemasterServices.getallvendortypemaster().subscribe((masterlst: VendorTypeMasterModel[]) => {
      this.vendormasterlst = masterlst;
      this.rerender();
    });
  }
  updateStatus(masterval:VendorTypeMasterModel){
    masterval.status=masterval.status=='Active'?'InActive':'Active';
    this.vehiclemasterServices.addvendortypemaster(masterval).subscribe((response: any) => {
      this.messageService.add({ severity: 'success', summary: 'Status update successfully', detail: '', sticky: false });
      this.rerender();
    });
  }
  editMaster(masterId:number){
    this.vehiclemasterServices.editvendortypemasterRequest(masterId);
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
}

