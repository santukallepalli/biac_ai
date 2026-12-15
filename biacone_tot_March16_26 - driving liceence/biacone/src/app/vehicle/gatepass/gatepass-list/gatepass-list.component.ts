import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { Vehicle_GatePass } from '../../models/vehicle_gatepass.model';
import { GatepassService } from '../../services/gatepass.service';
@Component({
  selector: 'app-gatepass-list',
  templateUrl: './gatepass-list.component.html',
  styleUrls: ['./gatepass-list.component.css']
})
export class GatepassListComponent implements OnInit {
    driver_name: string;
    fromDate: Date;
    toDate: Date;
    closeResult: string;
    @ViewChild(DataTableDirective, { static: false })
    dtElement: DataTableDirective;

    dtOptions: any = {};
    getPassess: Array<Vehicle_GatePass>;

    dtTrigger: Subject<any> = new Subject();
    constructor(private gatePassService: GatepassService) { }

    ngOnInit() {
        
        this.getPassess = [];
        this.retrieveGatePasses();
        this.gatePassService.gatepassCreatedObservable.subscribe((resp: boolean) => {
            if (resp) {
                this.retrieveGatePasses();
            }
        });
        this.dtOptions = {
            dom: 'Bfrtip',
            searching: true,
            buttons: [
                {
                extend: 'print',
                text: '  <i class="fa fa-print"></i> ',
                titleAttr: 'Print'},

                {
                    extend: 'pdf',
                    title: 'Gate Pass Request',
                    filename: 'Gate_pass_request',
                    exportOptions: {
                        columns: [0, 1, 2, 3, 4]
                    },  text: '<i class="fa fa-file-pdf-o"></i> ',
                    orientation: 'landscape',
                    titleAttr: 'Pdf'

                }, {
                    extend: 'excel',
                    title: 'Gate Pass Request',
                    filename: 'Gate_pass_request',
                    exportOptions: {
                        columns: [0, 1, 2, 3, 4]
                    },
                    text: '<i class="fa fa-file-excel-o"></i> ',
                    titleAttr: 'Excel'
                }]


        };

    }
    retrieveGatePasses() {
        this.gatePassService.getallGatepassRequests().subscribe((response: any) => {
            this.getPassess = response;  
            this.rerender();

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
    editGatepass(gatePassId: number) {
    
        this.gatePassService.editGatepassRequest(gatePassId);
    }
    SearchGatepass() {
     
        this.gatePassService.SearchGatepassRequest(this.driver_name, this.formatDate(this.fromDate)).subscribe((response: any) => {
            this.getPassess = response; 
            this.rerender();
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

    //open(content) {
    //    this.modalService.open(content, { ariaLabelledBy: 'modal-basic-title' }).result.then((result) => {
    //        this.closeResult = `Closed with: ${result}`;
    //    }, (reason) => {
    //        this.closeResult = `Dismissed ${this.getDismissReason(reason)}`;
    //    });
    //}
    //private getDismissReason(reason: any): string {
    //    if (reason === ModalDismissReasons.ESC) {
    //        return 'by pressing ESC';
    //    } else if (reason === ModalDismissReasons.BACKDROP_CLICK) {
    //        return 'by clicking on a backdrop';
    //    } else {
    //        return `with: ${reason}`;
    //    }
    //}

}
