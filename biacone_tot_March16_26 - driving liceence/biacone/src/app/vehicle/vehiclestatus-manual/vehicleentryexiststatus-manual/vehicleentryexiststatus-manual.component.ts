import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { MessageService } from 'primeng/api';
import { Router, ActivatedRoute } from '@angular/router';
import { VehicleEntryExistStatusModel, VehicleStatusNotAvailableModel } from '../../models/mshiftwisevehiclestatusreport.model';
import { VehicleStatusService } from '../../services/vehiclestatus.service';
import { NgbModal, ModalDismissReasons } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-vehicleentryexiststatus-manual',
  templateUrl: './vehicleentryexiststatus-manual.component.html',
  styleUrls: ['./vehicleentryexiststatus-manual.component.css']
})
export class VehicleentryexiststatusManualComponent implements OnInit {
  @ViewChild(DataTableDirective, { static: false })
  dtElement: DataTableDirective;

  dtOptions: any = {};
  vehicleentryexistmodel: VehicleEntryExistStatusModel[] = [];
  fromDate = ""; shift = "1"; entry = "1"; fromtime = "05:00"; totime = "11:00"; shiftval = "A"; entryval = "IN";
  dtTrigger: Subject<any> = new Subject();closeResult: string;EntryexistDataModel=new VehicleEntryExistStatusModel();
  constructor(private router: Router, private route: ActivatedRoute, private statusServices: VehicleStatusService,private modalService: NgbModal,private messageService: MessageService) {
    this.route.queryParams.subscribe(params => {
      // Defaults to 0 if no query param provided.
      this.fromDate = params["fromdate"];
      this.fromtime = params["fromtime"];
      this.totime = params["totime"];
      this.entry = params["entry"];
      this.entryval = this.entry == "1" ? "IN" : "OUT";
      this.statusServices.getEntryExitManually(this.fromDate, this.fromtime, this.totime, Number(this.entry), 500).subscribe((entryexistdata: VehicleEntryExistStatusModel[]) => {
        var vehicleentryunique = [];
        var vehicleentrydistinct = [];
        // for (let i = 0; i < entryexistdata.length; i++) {
        //   if (!vehicleentryunique[entryexistdata[i].vehicleNumber]) {
        //     vehicleentrydistinct.push(entryexistdata[i]);
        //     vehicleentryunique[entryexistdata[i].vehicleNumber] = 1;
        //   }
        // }
        this.vehicleentryexistmodel = entryexistdata;
        this.rerender();
      });
    });
  }

  ngOnInit() {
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
          title: 'Vehicle Entry/Exit Status',
          filename: 'vehicleentryexit',
          text: '<i class="fa fa-file-pdf-o"></i> ',
          orientation: 'landscape',
          titleAttr: 'Pdf'
          // exportOptions: {
          //   columns: [0, 1, 2, 3, 4, 5, 6, 7]
          // }

        }, {
          extend: 'excel',
          title: 'Vehicle Entry/Exit Status',
          filename: 'vehicleentryexit',
          text: '<i class="fa fa-file-excel-o"></i> ',
          titleAttr: 'Excel'
          // exportOptions: {
          //   columns: [0, 1, 2, 3, 4, 5, 6, 7]
          // }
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
  showEditModel(content,entryexistdata:VehicleEntryExistStatusModel){
    this.EntryexistDataModel=entryexistdata;
    this.modalService.open(content, { windowClass: "my-class" }).result.then((result) => {
      this.closeResult = `Closed with: ${result}`;
  
    }, (reason) => {
      this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    });
  };
  private getDismissReason(reason: any): string {
    if (reason === ModalDismissReasons.ESC) {
      return 'by pressing ESC';
    } else if (reason === ModalDismissReasons.BACKDROP_CLICK) {
      return 'by clicking on a backdrop';
    } else {
      return `with: ${reason}`;
    }

  }
  Back(){
    this.router.navigate(['vehicleStatusReport']);
  }
}
