import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { Vendorbuses } from 'src/app/vehicle/models/Vendorbuses.model';
import { VendorbusesService } from '../../../services/vendorbuses.service';

@Component({
    selector: 'app-vendorbuses-list',
    templateUrl: './vendorbuses-list.component.html',
    styleUrls: ['./vendorbuses-list.component.css']
})
export class VendorbusesListComponent implements OnInit {

    fromDate: Date;
    toDate: Date;
    closeResult: string;
    @ViewChild(DataTableDirective, { static: false })
    dtElement: DataTableDirective;

    dtOptions: any = {};
    getbuses: Array<Vendorbuses>;

    dtTrigger: Subject<any> = new Subject();
    constructor(private vendorBusesService: VendorbusesService) { }

    ngOnInit() {
        this.getbuses = [];
        this.retrieveVendorBuses();
        this.vendorBusesService.vendorBusCreatedObservable.subscribe((resp: boolean) => {
            if (resp) {
                this.retrieveVendorBuses();
            }
        });
        this.dtOptions = {
            dom: 'Bfrtip',
            buttons: [
                'print',
                {
                    extend: 'pdf',
                    title: 'Vendor Buses',
                    filename: 'Vendor_Buses',
                    exportOptions: {
                        columns: [0, 1, 2, 3]
                    }

                }, {
                    extend: 'excel',
                    title: 'Vendor Buses',
                    filename: 'Vendor_Buses',
                    exportOptions: {
                        columns: [0, 1, 2, 3]
                    }
                }]


        };

    }
    retrieveVendorBuses() {
        this.vendorBusesService.getallVendorBusses().subscribe((response: any) => {
            this.getbuses = response; 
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
    editvendroBus(busId: number) {
        this.vendorBusesService.editVendorbusRequest(busId);
    }
    vehicleStatus(bus: Vendorbuses, status: boolean) {
        this.vendorBusesService.updatVehicleStatus(bus.vendorId,status).subscribe((response: any) => {
            bus.isActive = status;
            this.rerender();
        });
    }

}
