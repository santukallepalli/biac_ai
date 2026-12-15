import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { PollutionCertificate, PollutionCertificateModel } from '../../../models/pollutioncertificate.model';
import { PollutioncertificateService } from '../../../services/pollutioncertificate.service';
import { FirmRegistrationService } from '../../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../../auth.service';
import { VehicleRegistrationModel } from '../../../models/vehicleregistration.model';
import { VehicleRegistrationService } from '../../../services/vehicleregistration.service';
import { Router, ActivatedRoute } from '@angular/router';
@Component({
    selector: 'app-pollutioncertificate-list',
    templateUrl: './pollutioncertificate-list.component.html',
    styleUrls: ['./pollutioncertificate-list.component.css']
})
export class PollutioncertificateListComponent implements OnInit {

    @ViewChild(DataTableDirective, { static: false })
    dtElement: DataTableDirective;
    regdetails: Array<VehicleRegistrationModel>;
    dtOptions: any = {};
    pollutiondetails: Array<PollutionCertificateModel>;
    firmReglst: FirmRegistrationModel[] = [];
    dtTrigger: Subject<any> = new Subject(); vendorId = 0;
    constructor(private router: Router, private route: ActivatedRoute, private registrationService: VehicleRegistrationService, private pollutionService: PollutioncertificateService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {
        this.route.queryParams.subscribe(params => {
            this.vendorId = params["firmregId"];
        });
    }

    ngOnInit() {
        this.regdetails = [];
        this.pollutiondetails = [];
        this.retrievePollutiondetails();
        this.getvenodrFirmList();
        this.retrieveRegistraiondetails();
        this.pollutionService.PollutioncertificateCreatedObservable.subscribe((resp: boolean) => {
            if (resp) {
                this.retrievePollutiondetails();
            }
         
        });
        this.registrationService.VehicleregistrationCreatedObservable.subscribe((resp: boolean) => {
            if (resp) {
                this.retrieveRegistraiondetails();
            }
        });
     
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
                    title: 'Pollution Certificates',
                    filename: 'Pollution_Certificates',
                    exportOptions: {
                      //  columns: [0, 1, 2, 3, 4, 5, 6, 7]
                    },text: '<i class="fa fa-file-pdf-o"></i> ',
                    orientation: 'landscape',
                    titleAttr: 'Pdf'

                }, {
                    extend: 'excel',
                    title: 'Pollution Certificates',
                    filename: 'Pollution_Certificates',
                    exportOptions: {
                       // columns: [0, 1, 2, 3, 4, 5, 6, 7]
                    },
                    text: '<i class="fa fa-file-excel-o"></i> ',
                    titleAttr: 'Excel'
                }]


        };

    }
    retrievePollutiondetails() {
        var unitID = this.authService.getUser().unitId;
        this.pollutionService.getallPollutioncertificatebyunitId(unitID).subscribe((response: any) => {
            this.pollutiondetails = [];
            var regdata = response;
            regdata.forEach(element => {
                if (element.vendorId == this.vendorId) {
                    this.pollutiondetails.push(element);
                }
            });
            console.log(this.pollutiondetails);
            this.rerender();

        });
    }
    retrieveRegistraiondetails() {
        var unitid = this.authService.getUser().unitId;;
        this.registrationService.getVechilRegbyVendorId(this.vendorId).subscribe((response: VehicleRegistrationModel[]) => {
            this.regdetails = response;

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
    editRegistraion(PollutionId: number) {
        this.pollutionService.editPollutionRequest(PollutionId);
    }
    vehicleStatus(pollutionData: PollutionCertificateModel, status: boolean) {
        var vehiclStatus = status == true ? false : true;
        this.pollutionService.updatpollutionStatus(pollutionData.vehiclepollutionId, vehiclStatus).subscribe((response: any) => {
            pollutionData.isActive = vehiclStatus;
            this.rerender();
        });
    }
    getvenodrFirmList() {
        this.firmegSerive.getallfirmregistration().subscribe((response: any) => {
            
            this.firmReglst = response;

        });
    }
    GetVendroName(vendorId: number) {
        for (const data of this.firmReglst) {
            if (data.contractorId == vendorId) {
                return data.firmName;
            }
        }
        return '';
    }
    GetVehicleRegNo(RegId: number) {
        for (const data of this.regdetails) {
            if (data.vehicleRegId == RegId) {
                return data.vehicleRegNo;
            }
        }
        return '';
    }

}
